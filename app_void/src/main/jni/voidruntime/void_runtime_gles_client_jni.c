#include "void_runtime_gles_client.h"
#include "void_runtime_paths.h"
#include "void_runtime_loader_api.h"

#include <dlfcn.h>
#include <jni.h>

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_configureEglLibrary(
        JNIEnv *env, jclass clazz, jstring library_path, jboolean isolated_namespace)
{
    (void) clazz;
    if (library_path == NULL)
        return JNI_FALSE;

    const char *path = (*env)->GetStringUTFChars(env, library_path, NULL);
    if (path == NULL)
        return JNI_FALSE;

    const int configured = void_runtime_set_egl_config(path, isolated_namespace == JNI_TRUE);
    (*env)->ReleaseStringUTFChars(env, library_path, path);
    return configured ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_prepareGlesClient(
        JNIEnv *env, jclass clazz, jstring library_path)
{
    (void) clazz;
    if (library_path == NULL)
        return JNI_FALSE;

    const char *path = (*env)->GetStringUTFChars(env, library_path, NULL);
    if (path == NULL)
        return JNI_FALSE;

    const int loaded = void_runtime_prepare_gles_client(path);
    (*env)->ReleaseStringUTFChars(env, library_path, path);
    return loaded ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_prepareIsolatedGlesClient(
        JNIEnv *env, jclass clazz, jstring library_path)
{
    (void) clazz;
    if (library_path == NULL || !void_runtime_egl_uses_isolated_namespace())
        return JNI_FALSE;

    const char *path = (*env)->GetStringUTFChars(env, library_path, NULL);
    if (path == NULL)
        return JNI_FALSE;

    const int loaded = void_runtime_prepare_isolated_gles_client(path);
    (*env)->ReleaseStringUTFChars(env, library_path, path);
    return loaded ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_prepareIsolatedEgl(
        JNIEnv *env, jclass clazz)
{
    (void) env;
    (void) clazz;
    if (!void_runtime_egl_uses_isolated_namespace())
        return JNI_FALSE;

    char error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
    void *handle = void_runtime_loader_open_egl(error, sizeof(error));
    if (handle == NULL)
        return JNI_FALSE;

    (void) dlclose(handle);
    return JNI_TRUE;
}
