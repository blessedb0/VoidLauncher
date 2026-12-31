#include "void_runtime_vulkan_config.h"
#include "void_runtime_vulkan_loader.h"

#include <dlfcn.h>
#include <pthread.h>
#include <stdlib.h>
#include <string.h>
#if defined(__ANDROID__)
#include <android/log.h>
#endif

static pthread_mutex_t g_vulkan_preload_mutex = PTHREAD_MUTEX_INITIALIZER;
static void *g_preloaded_system_vulkan = NULL;
static void *g_preloaded_custom_vulkan = NULL;
static char *g_preloaded_custom_library = NULL;
static char *g_preloaded_custom_path = NULL;
static char *g_preloaded_custom_qgl_path = NULL;
static int g_driver_config_update_failed;
static int g_qgl_config_update_failed;

static void log_vulkan_preload_error(const char *message)
{
#if defined(__ANDROID__)
    __android_log_print(ANDROID_LOG_ERROR, "VoidRuntimeVulkan", "%s", message);
#else
    (void) message;
#endif
}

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

    /* Serialize configuration publication with Vulkan preload. */
    int updated = 0;
    if (pthread_mutex_lock(&g_vulkan_preload_mutex) == 0) {
        updated = void_runtime_set_vulkan_driver_config(library, search_path);
        g_driver_config_update_failed = !updated;
        (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
    }
    if (!updated)
        log_vulkan_preload_error("could not atomically update Vulkan driver configuration; Vulkan preload is blocked until a successful update");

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
    int updated = 0;
    if (pthread_mutex_lock(&g_vulkan_preload_mutex) == 0) {
        updated = void_runtime_set_qgl_config_path(path);
        g_qgl_config_update_failed = !updated;
        (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
    }
    if (!updated)
        log_vulkan_preload_error("could not update QGL configuration path; Vulkan preload is blocked until a successful update");
    if (path != NULL)
        (*env)->ReleaseStringUTFChars(env, config_path, path);
}

JNIEXPORT jboolean JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_preloadVulkan(
        JNIEnv *env, jclass clazz)
{
    (void) env;
    (void) clazz;

    if (pthread_mutex_lock(&g_vulkan_preload_mutex) != 0) {
        log_vulkan_preload_error("could not lock Vulkan preload state");
        return JNI_FALSE;
    }

    if (g_driver_config_update_failed || g_qgl_config_update_failed) {
        (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
        log_vulkan_preload_error("Vulkan preload refused because the selected driver configuration could not be committed");
        return JNI_FALSE;
    }

    const void_runtime_vulkan_config_t config = void_runtime_get_vulkan_config();
    const int custom_driver =
        config.driver_library != NULL && config.driver_library[0] != '\0';
    const char *library = custom_driver ? config.driver_library : "";
    const char *search_path =
        custom_driver && config.driver_search_path != NULL
            ? config.driver_search_path : "";
    const char *qgl_path =
        custom_driver && config.qgl_config_path != NULL
            ? config.qgl_config_path : "";

    if (custom_driver && g_preloaded_custom_vulkan != NULL) {
        const int same_config =
            g_preloaded_custom_library != NULL &&
            g_preloaded_custom_path != NULL &&
            g_preloaded_custom_qgl_path != NULL &&
            strcmp(g_preloaded_custom_library, library) == 0 &&
            strcmp(g_preloaded_custom_path, search_path) == 0 &&
            strcmp(g_preloaded_custom_qgl_path, qgl_path) == 0;
        (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
        if (!same_config)
            log_vulkan_preload_error(
                "custom Vulkan driver cannot change after it has been loaded; restart the process");
        return same_config ? JNI_TRUE : JNI_FALSE;
    }

    if (!custom_driver && g_preloaded_system_vulkan != NULL) {
        (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
        return JNI_TRUE;
    }

    char error[192] = {0};
    void *handle = void_runtime_vulkan_acquire_handle(
        RTLD_LOCAL | RTLD_NOW, error, sizeof(error));
    if (handle == NULL) {
        (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
        log_vulkan_preload_error(error[0] != '\0' ? error :
                                 "selected Vulkan loader could not be opened");
        return JNI_FALSE;
    }

    if (custom_driver) {
        char *library_copy = strdup(library);
        char *path_copy = strdup(search_path);
        char *qgl_copy = strdup(qgl_path);
        if (library_copy == NULL || path_copy == NULL || qgl_copy == NULL) {
            free(library_copy);
            free(path_copy);
            free(qgl_copy);
            (void) dlclose(handle);
            (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
            log_vulkan_preload_error("could not retain custom Vulkan configuration");
            return JNI_FALSE;
        }
        g_preloaded_custom_library = library_copy;
        g_preloaded_custom_path = path_copy;
        g_preloaded_custom_qgl_path = qgl_copy;
        g_preloaded_custom_vulkan = handle;
    } else {
        g_preloaded_system_vulkan = handle;
    }

    (void) pthread_mutex_unlock(&g_vulkan_preload_mutex);
    return JNI_TRUE;
}
