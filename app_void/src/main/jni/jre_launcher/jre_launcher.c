//
// Created by maks on 20.09.2025.
//

#include <jni.h>
#include <dlfcn.h>
#include <string.h>
#include <stdio.h>
#include <stdlib.h>
#include <limits.h>
#include <pthread.h>
#include <unistd.h>
#include <signal.h>
#include <linux/futex.h>
#include "../jvm_hooks/jvm_hooks.h"
#include "utils.h"
#include "load_stages.h"
#include "elf_hinter.h"

#define TAG __FILE_NAME__
#include "log.h"


typedef jint (*JNI_CreateJavaVM_t)(JavaVM** p_vm, JNIEnv** p_env, void* vm_args);

typedef struct {
    void* handle;
    JNI_CreateJavaVM_t JNI_CreateJavaVM;
    JNIEnv *vm_env;
    JavaVM *vm;
} java_vm_t;

static pthread_mutex_t g_vm_lifecycle_mutex = PTHREAD_MUTEX_INITIALIZER;
static bool g_vm_lifecycle_active;
static bool g_vm_shutdown_failed;

static bool beginVmLifecycle(JNIEnv *env) {
    pthread_mutex_lock(&g_vm_lifecycle_mutex);
    const bool already_active = g_vm_lifecycle_active;
    const bool shutdown_failed = g_vm_shutdown_failed;
    if (!already_active && !shutdown_failed) g_vm_lifecycle_active = true;
    pthread_mutex_unlock(&g_vm_lifecycle_mutex);

    if (shutdown_failed) {
        throwException(env, STAGE_RUN_MAIN, JNI_ERR,
                "A previous Java VM did not shut down cleanly. Restart VOID before launching again.");
        return false;
    }
    if (already_active) {
        throwException(env, STAGE_RUN_MAIN, JNI_ERR,
                "A Java VM launch is already active in this process.");
        return false;
    }
    return true;
}

static void endVmLifecycle(void) {
    pthread_mutex_lock(&g_vm_lifecycle_mutex);
    g_vm_lifecycle_active = false;
    pthread_mutex_unlock(&g_vm_lifecycle_mutex);
}

static void markVmShutdownFailed(void) {
    pthread_mutex_lock(&g_vm_lifecycle_mutex);
    g_vm_shutdown_failed = true;
    pthread_mutex_unlock(&g_vm_lifecycle_mutex);
}

extern void setup_abort_wait();
extern _Noreturn void abort_call(int code, bool is_signal);

// Android 7+ requires the hinter to provide proper library load paths.
static pthread_once_t g_hinter_api_once = PTHREAD_ONCE_INIT;
static bool g_hinter_api_required;

static void detectHinterApiRequirement(void) {
    g_hinter_api_required = android_get_device_api_level() >= 24;
}

bool apiRequiresHints(void) {
    (void)pthread_once(&g_hinter_api_once, detectHinterApiRequirement);
    return g_hinter_api_required;
}

void throwException(JNIEnv *env, jint loadStage, jint errorCode, const char* errorInfo) {
    if(env == NULL || (*env)->ExceptionCheck(env)) return;

    jclass loadException = (*env)->FindClass(
            env, "git/artdeell/voidlauncher/errors/VoidRuntimeLoadException");
    if(loadException == NULL || (*env)->ExceptionCheck(env)) return;

    jmethodID constructor = (*env)->GetMethodID(
            env, loadException, "<init>", "(Ljava/lang/String;II)V");
    if(constructor == NULL || (*env)->ExceptionCheck(env)) {
        (*env)->DeleteLocalRef(env, loadException);
        return;
    }

    if(errorInfo == NULL) errorInfo = "unspecified";
    jstring infoString = (*env)->NewStringUTF(env, errorInfo);
    if(infoString == NULL || (*env)->ExceptionCheck(env)) {
        (*env)->DeleteLocalRef(env, loadException);
        return;
    }

    jthrowable throwable = (*env)->NewObject(
            env, loadException, constructor, infoString, loadStage, errorCode);
    (*env)->DeleteLocalRef(env, infoString);
    (*env)->DeleteLocalRef(env, loadException);
    if(throwable == NULL || (*env)->ExceptionCheck(env)) return;

    (*env)->Throw(env, throwable);
    (*env)->DeleteLocalRef(env, throwable);
}

_Noreturn static void vm_exit(int code) {
    abort_call(code, false);
}

_Noreturn static void vm_abort() {
    abort_call(0, true);
}

static bool loadJavaVM(java_vm_t* java_vm, const char* jvm_path,
                         char* error_buffer, size_t error_buffer_size) {
    java_vm->handle = dlopen(jvm_path, RTLD_NOW | RTLD_GLOBAL);
    if(java_vm->handle == NULL) {
        const char* error = dlerror();
        snprintf(error_buffer, error_buffer_size, "%s",
                 error != NULL ? error : "dlopen failed without diagnostic");
        return false;
    }

    dlerror();
    java_vm->JNI_CreateJavaVM = (JNI_CreateJavaVM_t)dlsym(
            java_vm->handle, "JNI_CreateJavaVM");
    const char* error = dlerror();
    if(error != NULL || java_vm->JNI_CreateJavaVM == NULL) {
        snprintf(error_buffer, error_buffer_size, "%s",
                 error != NULL ? error : "JNI_CreateJavaVM symbol is missing");
        dlclose(java_vm->handle);
        java_vm->handle = NULL;
        java_vm->JNI_CreateJavaVM = NULL;
        return false;
    }
    return true;
}

typedef struct {
    hinter_t awt;
    hinter_t nio;
    hinter_t instrument;
} vm_hinter_t;

// Some preloaded libs are still required. The main one is awt_headless, we must force Android to
// discover the correct version of libawt_xawt first.
// Separate hooks for agents are required because loading agents requires libinstrument which can't be loaded
// through our class loader hooks.
void vm_hinter_setup(vm_hinter_t* hinter, bool hasJavaAgents) {
    if(!apiRequiresHints()) return;
    hinter_process(&hinter->awt, "libawt_headless.so");
    hinter_process(&hinter->nio, "libnio.so");
    if(hasJavaAgents) {
        hinter_process(&hinter->instrument, "libinstrument.so");
    }
}

void vm_hinter_free(vm_hinter_t* hinter, bool hasJavaAgents) {
    if(!apiRequiresHints()) return;
    hinter_free(&hinter->awt);
    hinter_free(&hinter->nio);
    if(hasJavaAgents) {
        hinter_free(&hinter->instrument);
    }
}

static bool initializeJavaVM(java_vm_t* java_vm, JNIEnv *env, jstring* vmpath,
                              heap_str_array* vmargs, bool hasJavaAgents) {
    char fail_msg[512] = "Unspecified JVM initialization failure";
    JavaVMOption* javaVmOptions = NULL;

    memset(java_vm, 0, sizeof(*java_vm));
    if(vmargs == NULL) {
        throwException(env, STAGE_CREATE_RUNTIME, JNI_ERR, "JVM argument transfer returned NULL");
        return false;
    }

    const char* jvm_path = (*env)->GetStringUTFChars(env, *vmpath, NULL);
    if(jvm_path == NULL) {
        hstr_free(vmargs);
        return false; // Preserve the pending JNI exception.
    }

    const bool loaded = loadJavaVM(java_vm, jvm_path, fail_msg, sizeof(fail_msg));
    (*env)->ReleaseStringUTFChars(env, *vmpath, jvm_path);
    if(!loaded) {
        hstr_free(vmargs);
        throwException(env, STAGE_LOAD_RUNTIME, JNI_ERR, fail_msg);
        return false;
    }

    if(vmargs->length < 0 || vmargs->length > INT_MAX - 2) {
        snprintf(fail_msg, sizeof(fail_msg), "Invalid JVM argument count: %d", vmargs->length);
        goto fail;
    }

    const jint userArgsCount = vmargs->length;
    const jint javaVmArgsCount = userArgsCount + 2; // for exit and abort hooks
    javaVmOptions = calloc((size_t)javaVmArgsCount, sizeof(*javaVmOptions));
    if(javaVmOptions == NULL) {
        snprintf(fail_msg, sizeof(fail_msg), "Unable to allocate JVM option table");
        goto fail;
    }

    LOGI("Preparing %d JVM arguments", userArgsCount);
    for(jint i = 0; i < userArgsCount; i++) {
        const char* arg = vmargs->strings[i];
        if(arg == NULL) {
            snprintf(fail_msg, sizeof(fail_msg), "JVM argument %d is NULL", i);
            goto fail;
        }
        // JVM properties can carry credentials; never emit raw argument values to logs.
        javaVmOptions[i].optionString = (char*)arg;
    }

    javaVmOptions[userArgsCount].optionString = "exit";
    javaVmOptions[userArgsCount].extraInfo = vm_exit;
    javaVmOptions[userArgsCount + 1].optionString = "abort";
    javaVmOptions[userArgsCount + 1].extraInfo = vm_abort;

    JavaVMInitArgs initArgs;
    memset(&initArgs, 0, sizeof(initArgs));
    initArgs.nOptions = javaVmArgsCount;
    initArgs.options = javaVmOptions;
    initArgs.ignoreUnrecognized = JNI_TRUE;
    initArgs.version = JNI_VERSION_1_6;

    vm_hinter_t vh = {0};
    vm_hinter_setup(&vh, hasJavaAgents);
    const jint result = java_vm->JNI_CreateJavaVM(
            &java_vm->vm, &java_vm->vm_env, &initArgs);
    vm_hinter_free(&vh, hasJavaAgents);

    free(javaVmOptions);
    hstr_free(vmargs);
    if(result < 0) {
        if(java_vm->handle != NULL) {
            dlclose(java_vm->handle);
            java_vm->handle = NULL;
        }
        java_vm->JNI_CreateJavaVM = NULL;
        java_vm->vm = NULL;
        java_vm->vm_env = NULL;
        throwException(env, STAGE_CREATE_RUNTIME, result, NULL);
        return false;
    }
    return true;

    fail:
    free(javaVmOptions);
    hstr_free(vmargs);
    if(java_vm->handle != NULL) {
        dlclose(java_vm->handle);
        java_vm->handle = NULL;
    }
    java_vm->JNI_CreateJavaVM = NULL;
    throwException(env, STAGE_CREATE_RUNTIME, JNI_ERR, fail_msg);
    return false;
}

static void describeAndClearVmException(JNIEnv *vm_env) {
    if(vm_env != NULL && (*vm_env)->ExceptionCheck(vm_env)) {
        (*vm_env)->ExceptionDescribe(vm_env);
        (*vm_env)->ExceptionClear(vm_env);
    }
}

static bool executeMain(JNIEnv* vm_env, const char* mainClass, jobjectArray vm_appArgs) {
    if(mainClass == NULL || vm_appArgs == NULL) return false;

    const size_t classNameLen = strlen(mainClass) + 1;
    char* mainClassSlashed = malloc(classNameLen);
    if(mainClassSlashed == NULL) return false;
    for(size_t i = 0; i < classNameLen; i++) {
        const char nameChar = mainClass[i];
        mainClassSlashed[i] = nameChar == '.' ? '/' : nameChar;
    }

    jclass mainClassObj = (*vm_env)->FindClass(vm_env, mainClassSlashed);
    free(mainClassSlashed);
    if(mainClassObj == NULL || (*vm_env)->ExceptionCheck(vm_env)) {
        describeAndClearVmException(vm_env);
        if(mainClassObj != NULL) (*vm_env)->DeleteLocalRef(vm_env, mainClassObj);
        return false;
    }

    jmethodID mainMethod = (*vm_env)->GetStaticMethodID(
            vm_env, mainClassObj, "main", "([Ljava/lang/String;)V");
    if(mainMethod == NULL || (*vm_env)->ExceptionCheck(vm_env)) {
        describeAndClearVmException(vm_env);
        (*vm_env)->DeleteLocalRef(vm_env, mainClassObj);
        return false;
    }

    (*vm_env)->CallStaticVoidMethod(vm_env, mainClassObj, mainMethod, vm_appArgs);
    const bool success = !(*vm_env)->ExceptionCheck(vm_env);
    if(!success) describeAndClearVmException(vm_env);
    (*vm_env)->DeleteLocalRef(vm_env, mainClassObj);
    return success;
}

static void restoreSignalHandlers(void);

/*
 * Destroy the embedded VM exactly once. If the VM refuses to shut down, retain
 * its shared-library handle: unloading code still used by a live VM is unsafe.
 */
static jint unloadJavaVM(java_vm_t* java_vm) {
    if(java_vm == NULL || java_vm->handle == NULL) return JNI_ERR;

    jint result = JNI_OK;
    if(java_vm->vm != NULL) {
        result = (*java_vm->vm)->DestroyJavaVM(java_vm->vm);
        if(result != JNI_OK) {
            LOGE("DestroyJavaVM failed (%d); retaining JVM library handle", result);
            markVmShutdownFailed();
            return result;
        }
        java_vm->vm = NULL;
        java_vm->vm_env = NULL;
    }

    releaseClassLoaderHooks();
    releaseExecHooks();
    restoreSignalHandlers();
    dlclose(java_vm->handle);
    java_vm->handle = NULL;
    java_vm->JNI_CreateJavaVM = NULL;
    return JNI_OK;
}

static struct sigaction g_original_signal_actions[NSIG];
static bool g_original_signal_action_valid[NSIG];
static bool g_signal_handlers_prepared;
static pthread_mutex_t g_signal_handlers_mutex = PTHREAD_MUTEX_INITIALIZER;

static void prepareSignalHandlers(void) {
    pthread_mutex_lock(&g_signal_handlers_mutex);
    if(g_signal_handlers_prepared) {
        pthread_mutex_unlock(&g_signal_handlers_mutex);
        return;
    }

    memset(g_original_signal_action_valid, 0, sizeof(g_original_signal_action_valid));
    for(int sigid = SIGHUP; sigid < NSIG; sigid++) {
        struct sigaction original_action;
        if(sigaction(sigid, NULL, &original_action) != 0) continue;

        struct sigaction clean_action;
        memset(&clean_action, 0, sizeof(clean_action));
        clean_action.sa_handler = sigid == SIGSEGV ? SIG_IGN : SIG_DFL;
        sigemptyset(&clean_action.sa_mask);

        if(sigaction(sigid, &clean_action, NULL) == 0) {
            g_original_signal_actions[sigid] = original_action;
            g_original_signal_action_valid[sigid] = true;
        }
    }
    g_signal_handlers_prepared = true;
    pthread_mutex_unlock(&g_signal_handlers_mutex);
}

static void restoreSignalHandlers(void) {
    pthread_mutex_lock(&g_signal_handlers_mutex);
    if(!g_signal_handlers_prepared) {
        pthread_mutex_unlock(&g_signal_handlers_mutex);
        return;
    }

    for(int sigid = SIGHUP; sigid < NSIG; sigid++) {
        if(g_original_signal_action_valid[sigid]) {
            (void)sigaction(sigid, &g_original_signal_actions[sigid], NULL);
            g_original_signal_action_valid[sigid] = false;
        }
    }
    g_signal_handlers_prepared = false;
    pthread_mutex_unlock(&g_signal_handlers_mutex);
}

extern bool installClassLoaderHooks(JNIEnv *env, JNIEnv* vm_env);

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidlauncher_runtime_VoidJvmController_nativeLoadJVM(JNIEnv *env, jclass clazz, jstring vmpath, jlong vmArgsL, jstring mainClass, jlong appArgsL, jboolean hasJavaAgents) {
    heap_str_array* vmArgs = (heap_str_array*)vmArgsL;
    heap_str_array* appArgs = (heap_str_array*)appArgsL;
    java_vm_t java_vm = {0};

    if(appArgs == NULL) {
        throwException(env, STAGE_RUN_MAIN, JNI_ERR, "Application argument transfer returned NULL");
        if(vmArgs != NULL) hstr_free(vmArgs);
        return JNI_FALSE;
    }
    if (!beginVmLifecycle(env)) {
        hstr_free(vmArgs);
        hstr_free(appArgs);
        return JNI_FALSE;
    }

    setup_abort_wait();
    prepareSignalHandlers();
    if(!initializeJavaVM(&java_vm, env, &vmpath, vmArgs, hasJavaAgents)) {
        restoreSignalHandlers();
        hstr_free(appArgs);
        endVmLifecycle();
        return JNI_FALSE;
    }

    JNIEnv *vm_env = java_vm.vm_env;
    if(!installClassLoaderHooks(env, vm_env)) {
        hstr_free(appArgs);
        unloadJavaVM(&java_vm);
        endVmLifecycle();
        return JNI_FALSE;
    }

    hookExec(vm_env);

    jobjectArray vm_appArgs = hstr_to_jni(vm_env, appArgs, true);
    if(vm_appArgs == NULL || (*vm_env)->ExceptionCheck(vm_env)) {
        describeAndClearVmException(vm_env);
        unloadJavaVM(&java_vm);
        throwException(env, STAGE_RUN_MAIN, JNI_ERR, "Failed to convert application arguments");
        endVmLifecycle();
        return JNI_FALSE;
    }

    const char* mainClassNameBuf = (*env)->GetStringUTFChars(env, mainClass, NULL);
    if(mainClassNameBuf == NULL) {
        unloadJavaVM(&java_vm);
        endVmLifecycle();
        return JNI_FALSE; // Preserve the pending JNI exception.
    }
    const size_t mainClassLen = strlen(mainClassNameBuf) + 1;
    char* mainClassName = malloc(mainClassLen);
    if(mainClassName != NULL) memcpy(mainClassName, mainClassNameBuf, mainClassLen);
    (*env)->ReleaseStringUTFChars(env, mainClass, mainClassNameBuf);
    if(mainClassName == NULL) {
        unloadJavaVM(&java_vm);
        throwException(env, STAGE_RUN_MAIN, JNI_ERR, "Unable to allocate main class name");
        endVmLifecycle();
        return JNI_FALSE;
    }

    const bool main_result = executeMain(vm_env, mainClassName, vm_appArgs);
    free(mainClassName);
    (*vm_env)->DeleteLocalRef(vm_env, vm_appArgs);

    // DestroyJavaVM must be called while this thread is still attached.
    const jint destroy_result = unloadJavaVM(&java_vm);
    if(destroy_result != JNI_OK) {
        throwException(env, STAGE_RUN_MAIN, destroy_result,
                       "Failed to destroy the embedded Java VM");
        endVmLifecycle();
        return JNI_FALSE;
    }

    if(!main_result) {
        throwException(env, STAGE_RUN_MAIN, JNI_ERR,
                       "Failed to start the main class. Check latestlog.txt");
        endVmLifecycle();
        return JNI_FALSE;
    }
    endVmLifecycle();
    return JNI_TRUE;
    // If the main method exits
}

JNIEXPORT jlong JNICALL
Java_git_artdeell_voidlauncher_runtime_VoidJvmController_nativeTransferArguments(JNIEnv *env, jclass clazz,
                                                                      jobjectArray args) {
    return (jlong) hstr_from_jni(env, args);
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidlauncher_runtime_VoidJvmController_nativeFreeArguments(JNIEnv *env, jclass clazz,
                                                                 jlong argsL) {
    hstr_free((heap_str_array*)argsL);
}