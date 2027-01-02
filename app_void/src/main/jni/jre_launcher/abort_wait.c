#include <stdint.h>
#include <unistd.h>
#include <linux/futex.h>
#include <sys/syscall.h>
#include <pthread.h>
#include <stdbool.h>
#include <jni.h>
#include <stdlib.h>
#include <errno.h>
#include <signal.h>
#include <android/log.h>

#define VOID_EXIT_LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "VOID-EXIT", __VA_ARGS__)
#define VOID_EXIT_LOGW(...) __android_log_print(ANDROID_LOG_WARN, "VOID-EXIT", __VA_ARGS__)
#define VOID_EXIT_LOGI(...) __android_log_print(ANDROID_LOG_INFO, "VOID-EXIT", __VA_ARGS__)

static uint32_t futex_word = 1;
static uint32_t abort_caller_wait_word = 0;
static bool abort_wait_started = false;
static pthread_mutex_t abort_wait_setup_mutex = PTHREAD_MUTEX_INITIALIZER;
static bool exit_in_progress = false;
static pthread_mutex_t vm_exit_mutex = PTHREAD_MUTEX_INITIALIZER;

static struct {
    int code;
    bool is_signal;
} abort_info = {0, false};

static struct {
    JavaVM *vm;
    jmethodID exit_method;
    jclass exit_class;
    jobject context;
} vm_exit_data = {NULL, NULL, NULL, NULL};

_Noreturn static void callExit(void) {
    pthread_mutex_lock(&vm_exit_mutex);

    JavaVM *vm = vm_exit_data.vm;
    jclass exit_class = vm_exit_data.exit_class;
    jmethodID exit_method = vm_exit_data.exit_method;
    jobject context = vm_exit_data.context;
    const int code = __atomic_load_n(&abort_info.code, __ATOMIC_RELAXED);
    const bool is_signal = __atomic_load_n(&abort_info.is_signal, __ATOMIC_RELAXED);

    VOID_EXIT_LOGW("JVM exit hook dispatched: code=%d signal=%d", code, is_signal ? 1 : 0);
    if(vm == NULL || exit_class == NULL || exit_method == NULL || context == NULL) {
        VOID_EXIT_LOGE("Exit callback unavailable; vm=%d class=%d method=%d context=%d; using _exit",
                vm != NULL, exit_class != NULL, exit_method != NULL, context != NULL);
        pthread_mutex_unlock(&vm_exit_mutex);
        _exit(code);
    }

    JNIEnv *env = NULL;
    jint result = (*vm)->GetEnv(vm, (void**)&env, JNI_VERSION_1_6);
    if(result == JNI_EDETACHED) {
        result = (*vm)->AttachCurrentThread(vm, (void **)&env, NULL);
    }
    if(result != JNI_OK || env == NULL) {
        VOID_EXIT_LOGE("Unable to attach exit worker to JVM: GetEnv/AttachCurrentThread result=%d",
                result);
        pthread_mutex_unlock(&vm_exit_mutex);
        _exit(code);
    }

    (*env)->CallStaticVoidMethod(
            env, exit_class, exit_method, context, code, is_signal);
    if((*env)->ExceptionCheck(env)) {
        VOID_EXIT_LOGE("Java exit callback threw; describing and clearing the pending exception");
        (*env)->ExceptionDescribe(env);
        (*env)->ExceptionClear(env);
    } else {
        VOID_EXIT_LOGI("Java exit callback returned to native exit worker");
    }
    pthread_mutex_unlock(&vm_exit_mutex);

    // The Java exit callback normally terminates the process. Keep a native
    // fallback so a failed callback cannot leave the launcher permanently hung.
    _exit(code);
}

static void* abort_wait(void* unused) {
    (void)unused;
    while(__atomic_load_n(&futex_word, __ATOMIC_ACQUIRE) != 0) {
        const long result = syscall(
                SYS_futex, &futex_word, FUTEX_WAIT, 1, NULL, NULL, 0);
        if(result == -1 && errno != EINTR && errno != EAGAIN) {
            VOID_EXIT_LOGE("Native exit worker futex wait failed: errno=%d", errno);
            _exit(127);
        }
    }
    callExit();
    return NULL;
}

bool setup_abort_wait(void) {
    pthread_mutex_lock(&abort_wait_setup_mutex);
    if(__atomic_load_n(&abort_wait_started, __ATOMIC_ACQUIRE)) {
        pthread_mutex_unlock(&abort_wait_setup_mutex);
        return true;
    }

    pthread_t thread;
    const int result = pthread_create(&thread, NULL, abort_wait, NULL);
    if(result != 0) {
        VOID_EXIT_LOGE("Unable to start native exit worker: pthread_create result=%d", result);
        pthread_mutex_unlock(&abort_wait_setup_mutex);
        return false;
    }

    __atomic_store_n(&abort_wait_started, true, __ATOMIC_RELEASE);
    const int detach_result = pthread_detach(thread);
    if(detach_result != 0) {
        VOID_EXIT_LOGW("Unable to detach native exit worker: pthread_detach result=%d",
                detach_result);
    }
    VOID_EXIT_LOGI("Native JVM exit worker started successfully");
    pthread_mutex_unlock(&abort_wait_setup_mutex);
    return true;
}

_Noreturn void abort_call(int code, bool is_signal) {
    if(__atomic_exchange_n(&exit_in_progress, true, __ATOMIC_ACQ_REL)) {
        // System.exit() from the Java exit callback can re-enter this hook.
        // The second invocation must terminate instead of waiting on itself.
        VOID_EXIT_LOGW("Reentrant JVM exit hook; terminating through _exit(code=%d)", code);
        _exit(code);
    }

    __atomic_store_n(&abort_info.code, code, __ATOMIC_RELAXED);
    __atomic_store_n(&abort_info.is_signal, is_signal, __ATOMIC_RELAXED);
    __atomic_store_n(&futex_word, 0, __ATOMIC_RELEASE);

    if(!__atomic_load_n(&abort_wait_started, __ATOMIC_ACQUIRE)) {
        VOID_EXIT_LOGE("JVM exit requested without a native exit worker; using _exit(code=%d)", code);
        _exit(code);
    }

    const long wake_result = syscall(
            SYS_futex, &futex_word, FUTEX_WAKE, 1, NULL, NULL, 0);
    if(wake_result < 0) {
        const int wake_errno = errno;
        VOID_EXIT_LOGE("Unable to wake native JVM exit worker: errno=%d; using _exit(code=%d)",
                wake_errno, code);
        _exit(code);
    }

    // Do not return into a JVM whose exit/abort hook has already fired.
    while(true) {
        (void)syscall(SYS_futex, &abort_caller_wait_word,
                      FUTEX_WAIT, 0, NULL, NULL, 0);
    }
}

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidlauncher_runtime_VoidJvmController_nativeSetupExit(
        JNIEnv *env, jclass clazz, jobject context) {
    (void)clazz;
    if(env == NULL || context == NULL) {
        VOID_EXIT_LOGE("Cannot register native exit callback: env/context is null");
        return JNI_FALSE;
    }

    JavaVM *vm = NULL;
    const jint vm_result = (*env)->GetJavaVM(env, &vm);
    if(vm_result != JNI_OK || vm == NULL) {
        VOID_EXIT_LOGE("Cannot register native exit callback: GetJavaVM result=%d", vm_result);
        return JNI_FALSE;
    }

    jclass local_class = (*env)->FindClass(
            env, "git/artdeell/voidlauncher/ui/VoidExitActivity");
    if(local_class == NULL || (*env)->ExceptionCheck(env)) {
        VOID_EXIT_LOGE("Cannot resolve VoidExitActivity for native exit callback");
        return JNI_FALSE;
    }

    jmethodID method = (*env)->GetStaticMethodID(
            env, local_class, "showExitMessage",
            "(Landroid/content/Context;IZ)V");
    if(method == NULL || (*env)->ExceptionCheck(env)) {
        VOID_EXIT_LOGE("Cannot resolve VoidExitActivity.showExitMessage(Context,int,boolean)");
        (*env)->DeleteLocalRef(env, local_class);
        return JNI_FALSE;
    }

    jclass global_class = (jclass)(*env)->NewGlobalRef(env, local_class);
    jobject global_context = (*env)->NewGlobalRef(env, context);
    (*env)->DeleteLocalRef(env, local_class);
    if(global_class == NULL || global_context == NULL || (*env)->ExceptionCheck(env)) {
        VOID_EXIT_LOGE("Unable to create global JNI references for native exit callback");
        if(global_class != NULL) (*env)->DeleteGlobalRef(env, global_class);
        if(global_context != NULL) (*env)->DeleteGlobalRef(env, global_context);
        return JNI_FALSE;
    }

    pthread_mutex_lock(&vm_exit_mutex);
    jclass old_class = vm_exit_data.exit_class;
    jobject old_context = vm_exit_data.context;
    vm_exit_data.vm = vm;
    vm_exit_data.exit_class = global_class;
    vm_exit_data.exit_method = method;
    vm_exit_data.context = global_context;
    pthread_mutex_unlock(&vm_exit_mutex);

    if(old_class != NULL) (*env)->DeleteGlobalRef(env, old_class);
    if(old_context != NULL) (*env)->DeleteGlobalRef(env, old_context);
    VOID_EXIT_LOGI("Native JVM exit callback registered successfully");
    return JNI_TRUE;
}
