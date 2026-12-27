#include "void_runtime_paths.h"

#include <pthread.h>
#include <stdlib.h>
#include <string.h>

static pthread_mutex_t g_native_library_dir_mutex = PTHREAD_MUTEX_INITIALIZER;
static char *g_native_library_dir = NULL;

void void_runtime_set_native_library_dir(const char *path)
{
    if (path == NULL || path[0] == '\0')
        return;

    char *copy = strdup(path);
    if (copy == NULL)
        return;

    pthread_mutex_lock(&g_native_library_dir_mutex);
    if (g_native_library_dir != NULL && strcmp(g_native_library_dir, copy) == 0) {
        pthread_mutex_unlock(&g_native_library_dir_mutex);
        free(copy);
        return;
    }

    /*
     * Keep prior snapshots alive: Android's linker may retain the path pointer
     * while creating a namespace. Replacements are rare (renderer changes),
     * and the active namespace is cached after successful creation.
     */
    g_native_library_dir = copy;
    pthread_mutex_unlock(&g_native_library_dir_mutex);
}

const char *void_runtime_get_native_library_dir(void)
{
    const char *path;
    pthread_mutex_lock(&g_native_library_dir_mutex);
    path = g_native_library_dir;
    pthread_mutex_unlock(&g_native_library_dir_mutex);
    return path;
}

static pthread_mutex_t g_egl_config_mutex = PTHREAD_MUTEX_INITIALIZER;
static char *g_egl_library_path = NULL;
static int g_egl_isolated_namespace = 0;

int void_runtime_set_egl_config(const char *library_path, int isolated_namespace)
{
    const char *effective_path =
        (library_path != NULL && library_path[0] != '\0') ? library_path : "libEGL.so";
    if (effective_path[0] == '\0')
        return 0;
    char *copy = strdup(effective_path);
    if (copy == NULL)
        return 0;
    pthread_mutex_lock(&g_egl_config_mutex);
    if (g_egl_library_path != NULL && strcmp(g_egl_library_path, copy) == 0 &&
        g_egl_isolated_namespace == (isolated_namespace != 0)) {
        pthread_mutex_unlock(&g_egl_config_mutex);
        free(copy);
        return 1;
    }
    g_egl_library_path = copy; /* Keep old snapshots alive for in-flight loader calls. */
    g_egl_isolated_namespace = isolated_namespace != 0;
    pthread_mutex_unlock(&g_egl_config_mutex);
    return 1;
}

const char *void_runtime_get_egl_library_path(void)
{
    const char *path;
    pthread_mutex_lock(&g_egl_config_mutex);
    path = g_egl_library_path != NULL ? g_egl_library_path : "libEGL.so";
    pthread_mutex_unlock(&g_egl_config_mutex);
    return path;
}

int void_runtime_egl_uses_isolated_namespace(void)
{
    int isolated;
    pthread_mutex_lock(&g_egl_config_mutex);
    isolated = g_egl_isolated_namespace;
    pthread_mutex_unlock(&g_egl_config_mutex);
    return isolated;
}
