#include "void_runtime_loader_api.h"

#include "void_glfw_loader_adapter.h"
#include "void_runtime_paths.h"
#include "void_runtime_android_namespace.h"
#include "void_runtime_vulkan_config.h"

#include <dlfcn.h>
#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define VOID_RUNTIME_EGL_PATH_CAPACITY 1024u

static pthread_mutex_t g_loader_api_mutex = PTHREAD_MUTEX_INITIALIZER;
static void_glfw_loader_adapter_t *g_loader_api_adapter;
static char g_loader_api_egl_path[VOID_RUNTIME_EGL_PATH_CAPACITY];
static struct android_namespace_t *g_loader_api_isolated_egl_namespace;

static void set_api_error(char *error, size_t capacity, const char *message)
{
    if (error != NULL && capacity != 0)
        (void) snprintf(error, capacity, "%s", message != NULL ? message : "");
}

static int resolve_egl_path(char *error, size_t error_capacity)
{
    const char *egl_path = void_runtime_get_egl_library_path();
    const char *egl_environment_path = getenv("LIBGL_EGL");
    if ((egl_path == NULL || egl_path[0] == '\0' ||
         strcmp(egl_path, "libEGL.so") == 0) &&
        egl_environment_path != NULL && egl_environment_path[0] != '\0') {
        egl_path = egl_environment_path;
    }
    if (egl_path == NULL || egl_path[0] == '\0')
        egl_path = "libEGL.so";
    if (strlen(egl_path) >= sizeof(g_loader_api_egl_path)) {
        set_api_error(error, error_capacity,
                      "configured EGL path exceeds VOID loader capacity");
        return 0;
    }
    (void) snprintf(g_loader_api_egl_path, sizeof(g_loader_api_egl_path), "%s", egl_path);
    return 1;
}

/* Caller must hold g_loader_api_mutex. */
static struct android_namespace_t *ensure_isolated_egl_namespace(
        char *error, size_t error_capacity)
{
    if (!resolve_egl_path(error, error_capacity))
        return NULL;

    const char *native_library_dir = void_runtime_get_native_library_dir();
    if (native_library_dir == NULL || native_library_dir[0] == '\0') {
        set_api_error(error, error_capacity,
                      "native library directory is required for isolated EGL/GLES");
        return NULL;
    }

    if (g_loader_api_isolated_egl_namespace == NULL) {
        g_loader_api_isolated_egl_namespace =
            void_runtime_android_namespace_create(
                "void-runtime-isolated-egl", native_library_dir,
                error, error_capacity);
    }
    return g_loader_api_isolated_egl_namespace;
}



static int reset_adapter(char *error, size_t error_capacity)
{
    if (g_loader_api_adapter == NULL)
        return 1;

    char shutdown_error[VOID_GLFW_LOADER_ERROR_CAPACITY] = {0};
    void_glfw_loader_result_t result =
        void_glfw_loader_adapter_shutdown(g_loader_api_adapter,
                                          shutdown_error, sizeof(shutdown_error));
    if (result != VOID_GLFW_LOADER_OK) {
        set_api_error(error, error_capacity,
                      shutdown_error[0] != '\0' ? shutdown_error :
                      void_glfw_loader_result_string(result));
        return 0;
    }

    result = void_glfw_loader_adapter_destroy(g_loader_api_adapter);
    if (result != VOID_GLFW_LOADER_OK) {
        set_api_error(error, error_capacity, void_glfw_loader_result_string(result));
        return 0;
    }
    g_loader_api_adapter = NULL;
    return 1;
}

static void_glfw_loader_result_t ensure_adapter(char *error, size_t error_capacity)
{
    if (g_loader_api_adapter != NULL)
        return VOID_GLFW_LOADER_OK;

    void_glfw_loader_result_t result =
        void_glfw_loader_adapter_create(&g_loader_api_adapter);
    if (result != VOID_GLFW_LOADER_OK) {
        set_api_error(error, error_capacity, void_glfw_loader_result_string(result));
        g_loader_api_adapter = NULL;
        return result;
    }

    if (!resolve_egl_path(error, error_capacity)) {
        (void) void_glfw_loader_adapter_destroy(g_loader_api_adapter);
        g_loader_api_adapter = NULL;
        return VOID_GLFW_LOADER_ERROR_INVALID_ARGUMENT;
    }

    const int custom_vulkan = void_runtime_has_custom_vulkan_driver();
    const void_runtime_vulkan_config_t vulkan = void_runtime_get_vulkan_config();
    void_glfw_loader_config_t config;
    memset(&config, 0, sizeof(config));
    config.struct_size = sizeof(config);
    config.egl_mode = void_runtime_egl_uses_isolated_namespace()
        ? VOID_GLFW_EGL_ISOLATED_NAMESPACE
        : VOID_GLFW_EGL_APP_NAMESPACE;
    config.vulkan_mode = custom_vulkan
        ? VOID_GLFW_VULKAN_CUSTOM_ISOLATED_DRIVER
        : VOID_GLFW_VULKAN_SYSTEM_LOADER;
    config.egl_library_path = g_loader_api_egl_path;
    config.vulkan_driver_library = custom_vulkan ? vulkan.driver_library : NULL;
    config.vulkan_driver_search_path = custom_vulkan ? vulkan.driver_search_path : NULL;
    config.qgl_config_path = custom_vulkan ? vulkan.qgl_config_path : NULL;

    result = void_glfw_loader_adapter_configure(g_loader_api_adapter, &config);
    if (result == VOID_GLFW_LOADER_OK)
        result = void_glfw_loader_adapter_initialize(g_loader_api_adapter);
    if (result != VOID_GLFW_LOADER_OK) {
        set_api_error(error, error_capacity, void_glfw_loader_result_string(result));
        (void) void_glfw_loader_adapter_destroy(g_loader_api_adapter);
        g_loader_api_adapter = NULL;
        g_loader_api_egl_path[0] = '\0';
    }
    return result;
}

/*
 * These functions return caller-owned dlopen references. The provider lease is
 * released after duplicating the module reference, so SDL may safely dlclose()
 * the returned handle without invalidating the provider or another caller.
 */
void *void_runtime_loader_open_egl(char *error, size_t error_capacity)
{
    if (pthread_mutex_lock(&g_loader_api_mutex) != 0) {
        set_api_error(error, error_capacity, "could not lock VOID loader API");
        return NULL;
    }

    if (void_runtime_egl_uses_isolated_namespace()) {
        struct android_namespace_t *isolated_namespace =
            ensure_isolated_egl_namespace(error, error_capacity);
        if (isolated_namespace == NULL) {
            (void) pthread_mutex_unlock(&g_loader_api_mutex);
            return NULL;
        }
        void *isolated_module = void_runtime_android_namespace_dlopen(
            isolated_namespace, g_loader_api_egl_path,
            RTLD_NOW | RTLD_LOCAL);
        if (isolated_module == NULL) {
            const char *diagnostic = dlerror();
            set_api_error(error, error_capacity,
                          diagnostic != NULL ? diagnostic : "isolated EGL load failed");
        }
        (void) pthread_mutex_unlock(&g_loader_api_mutex);
        return isolated_module;
    }

    void_glfw_loader_result_t result = ensure_adapter(error, error_capacity);
    if (result != VOID_GLFW_LOADER_OK) {
        (void) pthread_mutex_unlock(&g_loader_api_mutex);
        return NULL;
    }

    void *borrowed_module = NULL;
    void_glfw_loader_lease_t *lease = NULL;
    result = void_glfw_loader_acquire_egl(
        g_loader_api_adapter, &borrowed_module, &lease, error, error_capacity);
    if (result != VOID_GLFW_LOADER_OK) {
        (void) reset_adapter(NULL, 0);
        (void) pthread_mutex_unlock(&g_loader_api_mutex);
        return NULL;
    }

    void *owned_module = dlopen(g_loader_api_egl_path, RTLD_NOW | RTLD_LOCAL);
    const char *dl_error = owned_module == NULL ? dlerror() : NULL;
    char release_error[VOID_GLFW_LOADER_ERROR_CAPACITY] = {0};
    void_glfw_loader_result_t release_result =
        void_glfw_loader_release(g_loader_api_adapter, lease,
                                 release_error, sizeof(release_error));
    if (owned_module == NULL) {
        set_api_error(error, error_capacity,
                      dl_error != NULL ? dl_error : "dlopen failed for configured EGL library");
    } else if (release_result != VOID_GLFW_LOADER_OK) {
        (void) dlclose(owned_module);
        set_api_error(error, error_capacity,
                      release_error[0] != '\0' ? release_error : "failed to release temporary EGL provider lease");
        owned_module = NULL;
    }

    if (release_result == VOID_GLFW_LOADER_OK) {
        char reset_error[VOID_GLFW_LOADER_ERROR_CAPACITY] = {0};
        if (!reset_adapter(reset_error, sizeof(reset_error))) {
            if (owned_module != NULL)
                (void) dlclose(owned_module);
            set_api_error(error, error_capacity,
                          reset_error[0] != '\0' ? reset_error : "failed to reset VOID EGL adapter");
            owned_module = NULL;
        }
    } else {
        owned_module = NULL;
    }

    (void) pthread_mutex_unlock(&g_loader_api_mutex);
    return owned_module;
}

void *void_runtime_loader_open_isolated_client(const char *library_path,
                                               char *error, size_t error_capacity)
{
    if (library_path == NULL || library_path[0] == '\0') {
        set_api_error(error, error_capacity, "isolated GLES client path is empty");
        return NULL;
    }
    if (!void_runtime_egl_uses_isolated_namespace()) {
        set_api_error(error, error_capacity,
                      "isolated GLES client requested while isolated EGL is disabled");
        return NULL;
    }
    if (pthread_mutex_lock(&g_loader_api_mutex) != 0) {
        set_api_error(error, error_capacity, "could not lock VOID loader API");
        return NULL;
    }

    struct android_namespace_t *isolated_namespace =
        ensure_isolated_egl_namespace(error, error_capacity);
    void *handle = isolated_namespace != NULL
        ? void_runtime_android_namespace_dlopen(
              isolated_namespace, library_path, RTLD_NOW | RTLD_LOCAL)
        : NULL;
    if (handle == NULL && error != NULL && error_capacity != 0 && error[0] == '\0') {
        const char *diagnostic = dlerror();
        set_api_error(error, error_capacity,
                      diagnostic != NULL ? diagnostic : "isolated GLES client load failed");
    }

    (void) pthread_mutex_unlock(&g_loader_api_mutex);
    return handle;
}

void *void_runtime_loader_open_vulkan(char *error, size_t error_capacity)
{
    if (pthread_mutex_lock(&g_loader_api_mutex) != 0) {
        set_api_error(error, error_capacity, "could not lock VOID loader API");
        return NULL;
    }

    void_glfw_loader_result_t result = ensure_adapter(error, error_capacity);
    if (result != VOID_GLFW_LOADER_OK) {
        (void) pthread_mutex_unlock(&g_loader_api_mutex);
        return NULL;
    }

    void *borrowed_module = NULL;
    void_glfw_loader_lease_t *lease = NULL;
    result = void_glfw_loader_acquire_vulkan(
        g_loader_api_adapter, &borrowed_module, &lease, error, error_capacity);
    if (result != VOID_GLFW_LOADER_OK) {
        (void) reset_adapter(NULL, 0);
        (void) pthread_mutex_unlock(&g_loader_api_mutex);
        return NULL;
    }

    void *owned_module = dlopen("libvulkan.so", RTLD_NOW | RTLD_LOCAL);
    const char *dl_error = owned_module == NULL ? dlerror() : NULL;
    char release_error[VOID_GLFW_LOADER_ERROR_CAPACITY] = {0};
    void_glfw_loader_result_t release_result =
        void_glfw_loader_release(g_loader_api_adapter, lease,
                                 release_error, sizeof(release_error));
    if (owned_module == NULL) {
        set_api_error(error, error_capacity,
                      dl_error != NULL ? dl_error : "dlopen failed for system Vulkan loader");
    } else if (release_result != VOID_GLFW_LOADER_OK) {
        (void) dlclose(owned_module);
        set_api_error(error, error_capacity,
                      release_error[0] != '\0' ? release_error : "failed to release temporary Vulkan provider lease");
        owned_module = NULL;
    }

    if (release_result == VOID_GLFW_LOADER_OK) {
        char reset_error[VOID_GLFW_LOADER_ERROR_CAPACITY] = {0};
        if (!reset_adapter(reset_error, sizeof(reset_error))) {
            if (owned_module != NULL)
                (void) dlclose(owned_module);
            set_api_error(error, error_capacity,
                          reset_error[0] != '\0' ? reset_error : "failed to reset VOID Vulkan adapter");
            owned_module = NULL;
        }
    } else {
        owned_module = NULL;
    }

    (void) pthread_mutex_unlock(&g_loader_api_mutex);
    return owned_module;
}
