#define _GNU_SOURCE

#include "void_runtime_vulkan_loader.h"

#include "void_runtime_android_namespace.h"
#include "void_runtime_paths.h"
#include "void_runtime_vulkan_config.h"

#include <dlfcn.h>
#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#if defined(__ANDROID__)
#include <android/api-level.h>
#include <android/dlext.h>
#include <limits.h>
#ifndef PATH_MAX
#define PATH_MAX 4096
#endif
#endif

#if defined(__ANDROID__)
static pthread_mutex_t g_vulkan_loader_mutex = PTHREAD_MUTEX_INITIALIZER;
static struct android_namespace_t *g_primary_namespace;
static struct android_namespace_t *g_driver_namespace;
static void *g_driver_handle;
static void *g_linker_hook_handle;
static void *g_fopen_hook_handle;
static void *g_dl_android_handle;
static void *g_libdl_handle;
static void *g_vulkan_loader_base_handle;
static char *g_driver_library_snapshot;
static char *g_driver_path_snapshot;
static char *g_driver_namespace_path;
static char *g_qgl_path_snapshot;
static int g_custom_driver_loaded;
#endif

static void set_vulkan_error(char *error, size_t capacity, const char *message)
{
    if (error != NULL && capacity != 0)
        (void) snprintf(error, capacity, "%s", message != NULL ? message : "");
}

static void clear_vulkan_error(char *error, size_t capacity)
{
    if (error != NULL && capacity != 0)
        error[0] = '\0';
}

#if defined(__ANDROID__)
static void *load_namespace_library(struct android_namespace_t *name_space,
                                    const char *library, int flags,
                                    char *error, size_t error_capacity)
{
    void *handle = void_runtime_android_namespace_dlopen(name_space, library, flags);
    if (handle == NULL) {
        const char *diagnostic = dlerror();
        set_vulkan_error(error, error_capacity,
                         diagnostic != NULL ? diagnostic : "Android namespace library load failed");
    }
    return handle;
}

static int configure_qgl_hook(struct android_namespace_t *driver_namespace,
                              const char *config_path,
                              char *error, size_t error_capacity)
{
#if defined(__aarch64__)
    if (config_path == NULL || config_path[0] == '\0')
        return 1;

    const char *native_library_dir = void_runtime_get_native_library_dir();
    if (native_library_dir == NULL || native_library_dir[0] == '\0') {
        set_vulkan_error(error, error_capacity,
                         "native library directory is required for the QGL hook");
        return 0;
    }

    char hook_path[PATH_MAX];
    const int path_length = snprintf(hook_path, sizeof(hook_path),
                                     "%s/libvoidfopenhook.so", native_library_dir);
    if (path_length <= 0 || (size_t) path_length >= sizeof(hook_path)) {
        set_vulkan_error(error, error_capacity, "QGL hook path exceeds capacity");
        return 0;
    }

    g_fopen_hook_handle = load_namespace_library(
        driver_namespace, hook_path, RTLD_GLOBAL | RTLD_NOW, error, error_capacity);
    if (g_fopen_hook_handle == NULL)
        return 0;

    void *configure_symbol = dlsym(g_fopen_hook_handle, "void_runtime_fopenhook_configure");
    void (*configure_hook)(const char *, void *) = NULL;
    if (sizeof(configure_hook) == sizeof(configure_symbol))
        memcpy(&configure_hook, &configure_symbol, sizeof(configure_hook));
    if (configure_hook == NULL) {
        set_vulkan_error(error, error_capacity, "VOID QGL hook configuration symbol is missing");
        return 0;
    }

    FILE *(*platform_fopen)(const char *, const char *) = fopen;
    void *platform_fopen_pointer = NULL;
    if (sizeof(platform_fopen_pointer) == sizeof(platform_fopen))
        memcpy(&platform_fopen_pointer, &platform_fopen, sizeof(platform_fopen_pointer));
    configure_hook(config_path, platform_fopen_pointer);
    return 1;
#else
    (void) driver_namespace;
    (void) config_path;
    (void) error;
    (void) error_capacity;
    return 1;
#endif
}

static int configure_vulkan_linker_hook(void *driver_handle,
                                        void *platform_dlopen_symbol,
                                        char *error, size_t error_capacity)
{
    if (g_dl_android_handle == NULL || platform_dlopen_symbol == NULL) {
        set_vulkan_error(error, error_capacity,
                         "platform namespace and dlopen callbacks are required");
        return 0;
    }

    g_linker_hook_handle = load_namespace_library(
        g_primary_namespace, "libvoidlinkerhook.so",
        RTLD_LOCAL | RTLD_NOW, error, error_capacity);
    if (g_linker_hook_handle == NULL)
        return 0;

    void *get_namespace_symbol =
        dlsym(g_dl_android_handle, "android_get_exported_namespace");
    if (get_namespace_symbol == NULL) {
        set_vulkan_error(error, error_capacity,
                         "android_get_exported_namespace is unavailable");
        return 0;
    }

    void *set_handles_symbol =
        dlsym(g_linker_hook_handle, "void_runtime_linkerhook_set_handles");
    void (*set_handles)(void *, void *, void *) = NULL;
    if (sizeof(set_handles) == sizeof(set_handles_symbol))
        memcpy(&set_handles, &set_handles_symbol, sizeof(set_handles));
    if (set_handles == NULL) {
        set_vulkan_error(error, error_capacity,
                         "VOID Vulkan hook configuration symbol is missing");
        return 0;
    }

    /* Configure the interposition hook only after its callbacks are ready. */
    set_handles(driver_handle, platform_dlopen_symbol, get_namespace_symbol);
    return 1;
}
#endif

int void_runtime_vulkan_preload_driver(char *error, size_t error_capacity)
{
    clear_vulkan_error(error, error_capacity);
#if defined(__ANDROID__)
    const void_runtime_vulkan_config_t config = void_runtime_get_vulkan_config();
    if (config.driver_library == NULL || config.driver_library[0] == '\0') {
        set_vulkan_error(error, error_capacity, "no custom Vulkan driver is configured");
        return 0;
    }

    if (pthread_mutex_lock(&g_vulkan_loader_mutex) != 0) {
        set_vulkan_error(error, error_capacity, "could not lock VOID Vulkan loader");
        return 0;
    }

    if (g_custom_driver_loaded) {
        const int same_config =
            g_driver_library_snapshot != NULL &&
            strcmp(g_driver_library_snapshot, config.driver_library) == 0 &&
            strcmp(g_driver_path_snapshot != NULL ? g_driver_path_snapshot : "",
                   config.driver_search_path != NULL ? config.driver_search_path : "") == 0 &&
            strcmp(g_qgl_path_snapshot != NULL ? g_qgl_path_snapshot : "",
                   config.qgl_config_path != NULL ? config.qgl_config_path : "") == 0;
        if (!same_config)
            set_vulkan_error(error, error_capacity,
                             "custom Vulkan driver is already initialized; restart to switch drivers");
        (void) pthread_mutex_unlock(&g_vulkan_loader_mutex);
        return same_config;
    }

    if (android_get_device_api_level() < 28) {
        set_vulkan_error(error, error_capacity,
                         "custom Vulkan drivers require Android API level 28 or newer");
        (void) pthread_mutex_unlock(&g_vulkan_loader_mutex);
        return 0;
    }

    const char *native_library_dir = void_runtime_get_native_library_dir();
    if (native_library_dir == NULL || native_library_dir[0] == '\0') {
        set_vulkan_error(error, error_capacity,
                         "native library directory is required for the primary Vulkan namespace");
        (void) pthread_mutex_unlock(&g_vulkan_loader_mutex);
        return 0;
    }

    char *library_snapshot = strdup(config.driver_library);
    char *path_snapshot = strdup(config.driver_search_path != NULL ? config.driver_search_path : "");
    char *qgl_snapshot = strdup(config.qgl_config_path != NULL ? config.qgl_config_path : "");
    if (library_snapshot == NULL || path_snapshot == NULL || qgl_snapshot == NULL) {
        free(library_snapshot);
        free(path_snapshot);
        free(qgl_snapshot);
        set_vulkan_error(error, error_capacity, "could not snapshot custom Vulkan driver configuration");
        (void) pthread_mutex_unlock(&g_vulkan_loader_mutex);
        return 0;
    }

    if (g_primary_namespace == NULL) {
        g_primary_namespace = void_runtime_android_namespace_create(
            "void-runtime-primary", native_library_dir, error, error_capacity);
        if (g_primary_namespace == NULL)
            goto fail;
    }

    struct android_namespace_t *driver_namespace = g_primary_namespace;
    if (config.driver_search_path != NULL && config.driver_search_path[0] != '\0') {
        if (g_driver_namespace == NULL) {
            /*
             * Allocate the immutable path snapshot before creating the
             * process-lifetime namespace. If allocation fails afterward,
             * the namespace would survive without enough state to validate
             * whether a later configuration may safely reuse it.
             */
            char *namespace_path_snapshot = strdup(config.driver_search_path);
            if (namespace_path_snapshot == NULL) {
                set_vulkan_error(error, error_capacity,
                                 "could not snapshot custom Vulkan namespace path");
                goto fail;
            }
            g_driver_namespace = void_runtime_android_namespace_create(
                "void-runtime-vulkan-driver", config.driver_search_path,
                error, error_capacity);
            if (g_driver_namespace == NULL) {
                free(namespace_path_snapshot);
                goto fail;
            }
            g_driver_namespace_path = namespace_path_snapshot;
        } else if (g_driver_namespace_path == NULL ||
                   strcmp(g_driver_namespace_path, config.driver_search_path) != 0) {
            set_vulkan_error(error, error_capacity,
                             "custom Vulkan namespace path cannot change within a process");
            goto fail;
        }
        driver_namespace = g_driver_namespace;
    }

    if (!configure_qgl_hook(driver_namespace, config.qgl_config_path,
                            error, error_capacity))
        goto fail;

    g_driver_handle = load_namespace_library(
        driver_namespace, config.driver_library, RTLD_LOCAL | RTLD_NOW,
        error, error_capacity);
    if (g_driver_handle == NULL)
        goto fail;

    /* Resolve the real platform callbacks before the VOID interposition DSO is loaded. */
    g_dl_android_handle = load_namespace_library(
        g_primary_namespace, "libdl_android.so",
        RTLD_LOCAL | RTLD_LAZY, error, error_capacity);
    if (g_dl_android_handle == NULL)
        goto fail;
    g_libdl_handle = dlopen("libdl.so", RTLD_LOCAL | RTLD_NOW);
    if (g_libdl_handle == NULL) {
        set_vulkan_error(error, error_capacity, "could not open Android libdl");
        goto fail;
    }
    void *platform_dlopen_symbol = dlsym(g_libdl_handle, "android_dlopen_ext");
    if (platform_dlopen_symbol == NULL) {
        set_vulkan_error(error, error_capacity,
                         "Android public dlopen extension entry point is unavailable");
        goto fail;
    }

    /*
     * Install interposition before loading the unique system Vulkan loader so
     * its relocations resolve to the configured VOID hook.
     */
    if (!configure_vulkan_linker_hook(g_driver_handle, platform_dlopen_symbol,
                                      error, error_capacity))
        goto fail;

    const char *cache_directory = getenv("TMPDIR");
    g_vulkan_loader_base_handle = void_runtime_android_namespace_dlopen_unique(
        g_primary_namespace, cache_directory, "libvoidvk.so",
        RTLD_LOCAL | RTLD_NOW, error, error_capacity);
    if (g_vulkan_loader_base_handle == NULL)
        goto fail;

    g_driver_library_snapshot = library_snapshot;
    g_driver_path_snapshot = path_snapshot;
    g_qgl_path_snapshot = qgl_snapshot;
    g_custom_driver_loaded = 1;
    (void) pthread_mutex_unlock(&g_vulkan_loader_mutex);
    return 1;

fail:
    if (g_libdl_handle != NULL) {
        (void) dlclose(g_libdl_handle);
        g_libdl_handle = NULL;
    }
    if (g_dl_android_handle != NULL) {
        (void) dlclose(g_dl_android_handle);
        g_dl_android_handle = NULL;
    }
    if (g_linker_hook_handle != NULL) {
        (void) dlclose(g_linker_hook_handle);
        g_linker_hook_handle = NULL;
    }
    if (g_fopen_hook_handle != NULL) {
        (void) dlclose(g_fopen_hook_handle);
        g_fopen_hook_handle = NULL;
    }
    if (g_vulkan_loader_base_handle != NULL) {
        (void) dlclose(g_vulkan_loader_base_handle);
        g_vulkan_loader_base_handle = NULL;
    }
    if (g_driver_handle != NULL) {
        (void) dlclose(g_driver_handle);
        g_driver_handle = NULL;
    }
    free(library_snapshot);
    free(path_snapshot);
    free(qgl_snapshot);
    (void) pthread_mutex_unlock(&g_vulkan_loader_mutex);
    return 0;
#else
    set_vulkan_error(error, error_capacity,
                     "custom Vulkan driver loading is available only on Android");
    return 0;
#endif
}

void *void_runtime_vulkan_acquire_handle(int flags, char *error, size_t error_capacity)
{
    clear_vulkan_error(error, error_capacity);
    if (!void_runtime_has_custom_vulkan_driver()) {
        void *system_handle = dlopen("libvulkan.so", flags);
        if (system_handle == NULL) {
            const char *diagnostic = dlerror();
            set_vulkan_error(error, error_capacity,
                             diagnostic != NULL ? diagnostic :
                             "could not acquire system Vulkan loader");
        }
        return system_handle;
    }

    if (!void_runtime_vulkan_preload_driver(error, error_capacity))
        return NULL;

    struct android_namespace_t *name_space;
#if defined(__ANDROID__)
    if (pthread_mutex_lock(&g_vulkan_loader_mutex) != 0) {
        set_vulkan_error(error, error_capacity,
                         "could not lock VOID Vulkan loader while acquiring its handle");
        return NULL;
    }
    name_space = g_primary_namespace;
    (void) pthread_mutex_unlock(&g_vulkan_loader_mutex);
#else
    name_space = NULL;
#endif
    if (name_space == NULL) {
        set_vulkan_error(error, error_capacity, "VOID primary Vulkan namespace is unavailable");
        return NULL;
    }

    void *handle = void_runtime_android_namespace_dlopen(name_space, "libvoidvk.so", flags);
    if (handle == NULL) {
        const char *diagnostic = dlerror();
        set_vulkan_error(error, error_capacity,
                         diagnostic != NULL ? diagnostic : "could not acquire VOID Vulkan loader reference");
    }
    return handle;
}
