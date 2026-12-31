#include "void_runtime_first_present.h"

#include <jni.h>
#include <pthread.h>
#include <stdbool.h>
#include <stdatomic.h>
#include <stdint.h>

static pthread_mutex_t g_first_present_mutex = PTHREAD_MUTEX_INITIALIZER;
static JavaVM *g_first_present_vm;
static jweak g_first_present_activity;
static jmethodID g_first_present_method;
static jlong g_first_present_generation;
static jlong g_next_generation;
static atomic_bool g_first_present_pending = ATOMIC_VAR_INIT(false);

JNIEXPORT jlong JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_beginGameSession(
        JNIEnv *env, jclass clazz, jobject activity)
{
    (void) clazz;
    if (env == NULL || activity == NULL)
        return 0;

    JavaVM *vm = NULL;
    if ((*env)->GetJavaVM(env, &vm) != JNI_OK || vm == NULL)
        return 0;

    jclass activity_class = (*env)->GetObjectClass(env, activity);
    if (activity_class == NULL || (*env)->ExceptionCheck(env)) {
        if ((*env)->ExceptionCheck(env))
            (*env)->ExceptionClear(env);
        return 0;
    }

    jmethodID callback = (*env)->GetMethodID(
            env, activity_class, "onVoidFirstFrameFromNative", "(J)V");
    (*env)->DeleteLocalRef(env, activity_class);
    if (callback == NULL || (*env)->ExceptionCheck(env)) {
        if ((*env)->ExceptionCheck(env))
            (*env)->ExceptionClear(env);
        return 0;
    }

    jweak weak_activity = (*env)->NewWeakGlobalRef(env, activity);
    if (weak_activity == NULL || (*env)->ExceptionCheck(env)) {
        if (weak_activity != NULL)
            (*env)->DeleteWeakGlobalRef(env, weak_activity);
        if ((*env)->ExceptionCheck(env))
            (*env)->ExceptionClear(env);
        return 0;
    }

    if (pthread_mutex_lock(&g_first_present_mutex) != 0) {
        (*env)->DeleteWeakGlobalRef(env, weak_activity);
        return 0;
    }

    jweak previous_activity = g_first_present_activity;
    if (g_next_generation <= 0 || g_next_generation >= INT64_MAX)
        g_next_generation = 1;
    else
        ++g_next_generation;

    g_first_present_vm = vm;
    g_first_present_activity = weak_activity;
    g_first_present_method = callback;
    g_first_present_generation = g_next_generation;
    atomic_store_explicit(&g_first_present_pending, true, memory_order_release);
    const jlong generation = g_first_present_generation;

    (void) pthread_mutex_unlock(&g_first_present_mutex);
    if (previous_activity != NULL)
        (*env)->DeleteWeakGlobalRef(env, previous_activity);
    return generation;
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_endGameSession(
        JNIEnv *env, jclass clazz, jlong generation)
{
    (void) clazz;
    if (env == NULL || generation <= 0)
        return;
    if (pthread_mutex_lock(&g_first_present_mutex) != 0)
        return;

    jweak activity = NULL;
    if (generation == g_first_present_generation) {
        activity = g_first_present_activity;
        g_first_present_activity = NULL;
        g_first_present_method = NULL;
        atomic_store_explicit(&g_first_present_pending, false, memory_order_release);
    }
    (void) pthread_mutex_unlock(&g_first_present_mutex);

    if (activity != NULL)
        (*env)->DeleteWeakGlobalRef(env, activity);
}

void void_runtime_first_present_notify(void)
{
    /* After the one-shot callback, keep the render hot path to one atomic load. */
    if (!atomic_load_explicit(&g_first_present_pending, memory_order_acquire))
        return;
    if (pthread_mutex_lock(&g_first_present_mutex) != 0)
        return;
    if (!atomic_load_explicit(&g_first_present_pending, memory_order_relaxed) ||
            g_first_present_vm == NULL ||
            g_first_present_activity == NULL || g_first_present_method == NULL) {
        (void) pthread_mutex_unlock(&g_first_present_mutex);
        return;
    }

    JavaVM *vm = g_first_present_vm;
    (void) pthread_mutex_unlock(&g_first_present_mutex);

    JNIEnv *env = NULL;
    bool attached_here = false;
    jint env_status = (*vm)->GetEnv(vm, (void **) &env, JNI_VERSION_1_6);
    if (env_status == JNI_EDETACHED) {
#if defined(__ANDROID__)
        if ((*vm)->AttachCurrentThread(vm, &env, NULL) != JNI_OK)
            return;
#else
        if ((*vm)->AttachCurrentThread(vm, (void **) &env, NULL) != JNI_OK)
            return;
#endif
        attached_here = true;
    } else if (env_status != JNI_OK || env == NULL) {
        return;
    }

    if (pthread_mutex_lock(&g_first_present_mutex) != 0) {
        if (attached_here)
            (void) (*vm)->DetachCurrentThread(vm);
        return;
    }

    jobject activity = NULL;
    jweak expired_activity = NULL;
    jmethodID callback = NULL;
    jlong generation = 0;
    if (atomic_load_explicit(&g_first_present_pending, memory_order_relaxed) &&
            g_first_present_vm == vm &&
            g_first_present_activity != NULL && g_first_present_method != NULL) {
        activity = (*env)->NewLocalRef(env, g_first_present_activity);
        if (activity != NULL && !(*env)->ExceptionCheck(env)) {
            callback = g_first_present_method;
            generation = g_first_present_generation;
            atomic_store_explicit(&g_first_present_pending, false, memory_order_release);
        } else if (activity == NULL && !(*env)->ExceptionCheck(env)) {
            /* The weak Activity was collected; release the JNI weak reference. */
            expired_activity = g_first_present_activity;
            g_first_present_activity = NULL;
            g_first_present_method = NULL;
            atomic_store_explicit(&g_first_present_pending, false, memory_order_release);
        }
    }
    (void) pthread_mutex_unlock(&g_first_present_mutex);

    if ((*env)->ExceptionCheck(env))
        (*env)->ExceptionClear(env);
    if (expired_activity != NULL)
        (*env)->DeleteWeakGlobalRef(env, expired_activity);

    if (activity != NULL && callback != NULL) {
        (*env)->CallVoidMethod(env, activity, callback, generation);
        const bool callback_failed = (*env)->ExceptionCheck(env) == JNI_TRUE;
        if (callback_failed) {
            (*env)->ExceptionClear(env);
            if (pthread_mutex_lock(&g_first_present_mutex) == 0) {
                if (g_first_present_generation == generation &&
                        g_first_present_activity != NULL)
                    atomic_store_explicit(&g_first_present_pending, true, memory_order_release);
                (void) pthread_mutex_unlock(&g_first_present_mutex);
            }
        }
        (*env)->DeleteLocalRef(env, activity);
    }

    if (attached_here)
        (void) (*vm)->DetachCurrentThread(vm);
}
