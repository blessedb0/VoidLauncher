#include "void_runtime_gles_client.h"
#include "void_runtime_paths.h"
#include "void_runtime_loader_api.h"

#include <dlfcn.h>
#include <pthread.h>
#include <stdlib.h>
#include <string.h>

#if defined(__ANDROID__)
#include <android/log.h>
#define VOID_GLES_LOG_ERROR(...) \
    ((void) __android_log_print(ANDROID_LOG_ERROR, "VoidRuntimeGLES", __VA_ARGS__))
#else
#include <stdio.h>
#define VOID_GLES_LOG_ERROR(...) ((void) fprintf(stderr, __VA_ARGS__))
#endif

static pthread_mutex_t g_gles_client_mutex = PTHREAD_MUTEX_INITIALIZER;
static char *g_gles_client_path = NULL;
static void *g_gles_client_handle = NULL;
static int g_gles_client_isolated_namespace = 0;

int void_runtime_prepare_gles_client(const char *library_path)
{
    if (library_path == NULL || library_path[0] == '\0') {
        VOID_GLES_LOG_ERROR("Rejected an empty GLES renderer library path");
        return 0;
    }

    pthread_mutex_lock(&g_gles_client_mutex);

    if (g_gles_client_handle != NULL && g_gles_client_path != NULL &&
        strcmp(g_gles_client_path, library_path) == 0 &&
        !g_gles_client_isolated_namespace) {
        const int configured = void_runtime_set_egl_config(g_gles_client_path, 0);
        pthread_mutex_unlock(&g_gles_client_mutex);
        if (!configured)
            VOID_GLES_LOG_ERROR("Unable to restore EGL dispatch path for %s", library_path);
        return configured;
    }

    char *path_snapshot = strdup(library_path);
    if (path_snapshot == NULL) {
        pthread_mutex_unlock(&g_gles_client_mutex);
        VOID_GLES_LOG_ERROR("Out of memory copying GLES renderer path");
        return 0;
    }

    /*
     * Retain handles for process lifetime. GLFW may keep function pointers
     * resolved from this client after renderer setup has returned.
     */
    void *handle = dlopen(path_snapshot, RTLD_LOCAL | RTLD_NOW);
    if (handle == NULL) {
        const char *diagnostic = dlerror();
        VOID_GLES_LOG_ERROR("dlopen failed for GLES renderer %s: %s",
                            path_snapshot, diagnostic != NULL ? diagnostic : "unknown error");
        free(path_snapshot);
        pthread_mutex_unlock(&g_gles_client_mutex);
        return 0;
    }

    /* GL4ES/LTW expose the EGL dispatch and GLES client APIs from this DSO. */
    if (!void_runtime_set_egl_config(path_snapshot, 0)) {
        VOID_GLES_LOG_ERROR("Unable to publish EGL dispatch path for %s", path_snapshot);
        (void) dlclose(handle);
        free(path_snapshot);
        pthread_mutex_unlock(&g_gles_client_mutex);
        return 0;
    }

    /* Replace the process-owned reference only after the new DSO is ready. */
    void *previous_handle = g_gles_client_handle;
    char *previous_path = g_gles_client_path;
    g_gles_client_path = path_snapshot;
    g_gles_client_handle = handle;
    g_gles_client_isolated_namespace = 0;
    if (previous_handle != NULL)
        (void) dlclose(previous_handle);
    free(previous_path);

    pthread_mutex_unlock(&g_gles_client_mutex);
    return 1;
}

int void_runtime_prepare_isolated_gles_client(const char *library_path)
{
    if (library_path == NULL || library_path[0] == '\0') {
        VOID_GLES_LOG_ERROR("Rejected an empty isolated GLES client library path");
        return 0;
    }
    if (!void_runtime_egl_uses_isolated_namespace()) {
        VOID_GLES_LOG_ERROR("Isolated GLES client requested without isolated EGL policy");
        return 0;
    }

    pthread_mutex_lock(&g_gles_client_mutex);
    if (g_gles_client_handle != NULL && g_gles_client_path != NULL &&
        strcmp(g_gles_client_path, library_path) == 0 &&
        g_gles_client_isolated_namespace) {
        pthread_mutex_unlock(&g_gles_client_mutex);
        return 1;
    }

    char *path_snapshot = strdup(library_path);
    if (path_snapshot == NULL) {
        pthread_mutex_unlock(&g_gles_client_mutex);
        VOID_GLES_LOG_ERROR("Out of memory copying isolated GLES client path");
        return 0;
    }

    char error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
    void *handle = void_runtime_loader_open_isolated_client(
        path_snapshot, error, sizeof(error));
    if (handle == NULL) {
        VOID_GLES_LOG_ERROR("Isolated GLES client load failed for %s: %s",
                            path_snapshot,
                            error[0] != '\0' ? error : "unknown loader error");
        free(path_snapshot);
        pthread_mutex_unlock(&g_gles_client_mutex);
        return 0;
    }

    void *previous_handle = g_gles_client_handle;
    char *previous_path = g_gles_client_path;
    g_gles_client_path = path_snapshot;
    g_gles_client_handle = handle;
    g_gles_client_isolated_namespace = 1;
    if (previous_handle != NULL)
        (void) dlclose(previous_handle);
    free(previous_path);

    pthread_mutex_unlock(&g_gles_client_mutex);
    return 1;
}

void *void_runtime_acquire_gles_client_handle(void)
{
    pthread_mutex_lock(&g_gles_client_mutex);
    if (g_gles_client_handle == NULL || g_gles_client_path == NULL) {
        pthread_mutex_unlock(&g_gles_client_mutex);
        VOID_GLES_LOG_ERROR("GLES client handle requested before renderer preparation");
        return NULL;
    }

    /*
     * GLFW releases window->context.egl.client with _glfwPlatformFreeModule().
     * Acquire a distinct dlopen reference for that caller; the process-owned
     * reference above must remain valid across context destruction/recreation.
     */
    void *handle;
    if (g_gles_client_isolated_namespace) {
        char error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
        handle = void_runtime_loader_open_isolated_client(
            g_gles_client_path, error, sizeof(error));
        if (handle == NULL)
            VOID_GLES_LOG_ERROR("Unable to acquire isolated GLES client reference for %s: %s",
                                g_gles_client_path,
                                error[0] != '\0' ? error : "unknown loader error");
    } else {
        handle = dlopen(g_gles_client_path, RTLD_LOCAL | RTLD_NOW);
        if (handle == NULL) {
            const char *diagnostic = dlerror();
            VOID_GLES_LOG_ERROR("Unable to acquire GLES client reference for %s: %s",
                                g_gles_client_path,
                                diagnostic != NULL ? diagnostic : "unknown error");
        }
    }
    pthread_mutex_unlock(&g_gles_client_mutex);
    return handle;
}
