#include "void_runtime_vulkan_config.h"
#include "void_runtime_vulkan_loader.h"

#include <jni.h>

JNIEXPORT void JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_configureCustomVulkanDriver(
        JNIEnv *env, jclass clazz, jstring library_name, jstring library_search_path)
{
    (void) clazz;
    const char *library = library_name ? (*env)->GetStringUTFChars(env, library_name, NULL) : NULL;
    if (library_name != NULL && library == NULL)
        return;
    const char *search_path = library_search_path
            ? (*env)->GetStringUTFChars(env, library_search_path, NULL) : NULL;
    if (library_search_path != NULL && search_path == NULL) {
        if (library != NULL)
            (*env)->ReleaseStringUTFChars(env, library_name, library);
        return;
    }

    /* NULL Java arguments intentionally clear stale driver configuration. */
    void_runtime_set_vulkan_driver_config(library, search_path);

    if (library != NULL)
        (*env)->ReleaseStringUTFChars(env, library_name, library);
    if (search_path != NULL)
        (*env)->ReleaseStringUTFChars(env, library_search_path, search_path);
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_setQglConfigPath(
        JNIEnv *env, jclass clazz, jstring config_path)
{
    (void) clazz;
    const char *path = config_path ? (*env)->GetStringUTFChars(env, config_path, NULL) : NULL;
    if (config_path != NULL && path == NULL)
        return;
    void_runtime_set_qgl_config_path(path);
    if (path != NULL)
        (*env)->ReleaseStringUTFChars(env, config_path, path);
}

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_prepareVulkanDriver(
        JNIEnv *env, jclass clazz)
{
    (void) env;
    (void) clazz;
    if (!void_runtime_has_custom_vulkan_driver())
        return JNI_FALSE;

    char error[192] = {0};
    return void_runtime_vulkan_preload_driver(error, sizeof(error))
            ? JNI_TRUE : JNI_FALSE;
}
