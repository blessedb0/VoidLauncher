#include "void_runtime_vulkan_config.h"

#include <pthread.h>
#include <stdlib.h>
#include <string.h>

static pthread_mutex_t g_vulkan_config_mutex = PTHREAD_MUTEX_INITIALIZER;
static char *g_driver_library = NULL;
static char *g_driver_search_path = NULL;
static char *g_qgl_config_path = NULL;

/*
 * Publish driver library and search path as one immutable snapshot pair.
 * Allocate both before taking the lock so an allocation failure cannot leave
 * a new library paired with an old search path. Superseded snapshots remain
 * alive because readers may still hold pointers returned by the getter.
 */
int void_runtime_set_vulkan_driver_config(const char *library_name,
                                          const char *library_search_path)
{
    char *library_copy = library_name != NULL ? strdup(library_name) : NULL;
    char *path_copy = library_search_path != NULL ? strdup(library_search_path) : NULL;
    if ((library_name != NULL && library_copy == NULL) ||
        (library_search_path != NULL && path_copy == NULL)) {
        free(library_copy);
        free(path_copy);
        return 0;
    }

    if (pthread_mutex_lock(&g_vulkan_config_mutex) != 0) {
        free(library_copy);
        free(path_copy);
        return 0;
    }

    const int unchanged =
        ((g_driver_library == NULL && library_copy == NULL) ||
         (g_driver_library != NULL && library_copy != NULL &&
          strcmp(g_driver_library, library_copy) == 0)) &&
        ((g_driver_search_path == NULL && path_copy == NULL) ||
         (g_driver_search_path != NULL && path_copy != NULL &&
          strcmp(g_driver_search_path, path_copy) == 0));
    if (unchanged) {
        (void) pthread_mutex_unlock(&g_vulkan_config_mutex);
        free(library_copy);
        free(path_copy);
        return 1;
    }

    g_driver_library = library_copy;
    g_driver_search_path = path_copy;
    (void) pthread_mutex_unlock(&g_vulkan_config_mutex);
    return 1;
}

/* NULL explicitly clears the QGL path; old snapshots remain reader-safe. */
int void_runtime_set_qgl_config_path(const char *config_path)
{
    char *path_copy = config_path != NULL ? strdup(config_path) : NULL;
    if (config_path != NULL && path_copy == NULL)
        return 0;

    if (pthread_mutex_lock(&g_vulkan_config_mutex) != 0) {
        free(path_copy);
        return 0;
    }

    if ((g_qgl_config_path == NULL && path_copy == NULL) ||
        (g_qgl_config_path != NULL && path_copy != NULL &&
         strcmp(g_qgl_config_path, path_copy) == 0)) {
        (void) pthread_mutex_unlock(&g_vulkan_config_mutex);
        free(path_copy);
        return 1;
    }

    g_qgl_config_path = path_copy;
    (void) pthread_mutex_unlock(&g_vulkan_config_mutex);
    return 1;
}

void_runtime_vulkan_config_t void_runtime_get_vulkan_config(void)
{
    void_runtime_vulkan_config_t config;
    (void) pthread_mutex_lock(&g_vulkan_config_mutex);
    config.driver_library = g_driver_library;
    config.driver_search_path = g_driver_search_path;
    config.qgl_config_path = g_qgl_config_path;
    (void) pthread_mutex_unlock(&g_vulkan_config_mutex);
    return config;
}

int void_runtime_has_custom_vulkan_driver(void)
{
    const void_runtime_vulkan_config_t config = void_runtime_get_vulkan_config();
    return config.driver_library != NULL && config.driver_library[0] != '\0';
}
