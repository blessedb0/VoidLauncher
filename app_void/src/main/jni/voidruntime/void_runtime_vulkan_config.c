#include "void_runtime_vulkan_config.h"

#include <pthread.h>
#include <stdlib.h>
#include <string.h>

static pthread_mutex_t g_vulkan_config_mutex = PTHREAD_MUTEX_INITIALIZER;
static char *g_driver_library = NULL;
static char *g_driver_search_path = NULL;
static char *g_qgl_config_path = NULL;

static char *replace_snapshot(char *current, const char *value)
{
    /*
     * NULL explicitly clears the active configuration. Do not free the previous
     * snapshot: a loader operation may still be reading a pointer returned by
     * void_runtime_get_vulkan_config().
     */
    if (value == NULL)
        return NULL;

    char *copy = strdup(value);
    if (copy == NULL)
        return current;
    if (current != NULL && strcmp(current, copy) == 0) {
        free(copy);
        return current;
    }

    /* Retain superseded snapshots for the lifetime of the process. */
    return copy;
}

void void_runtime_set_vulkan_driver_config(const char *library_name, const char *library_search_path)
{
    pthread_mutex_lock(&g_vulkan_config_mutex);
    g_driver_library = replace_snapshot(g_driver_library, library_name);
    g_driver_search_path = replace_snapshot(g_driver_search_path, library_search_path);
    pthread_mutex_unlock(&g_vulkan_config_mutex);
}

void void_runtime_set_qgl_config_path(const char *config_path)
{
    pthread_mutex_lock(&g_vulkan_config_mutex);
    g_qgl_config_path = replace_snapshot(g_qgl_config_path, config_path);
    pthread_mutex_unlock(&g_vulkan_config_mutex);
}

void_runtime_vulkan_config_t void_runtime_get_vulkan_config(void)
{
    void_runtime_vulkan_config_t config;
    pthread_mutex_lock(&g_vulkan_config_mutex);
    config.driver_library = g_driver_library;
    config.driver_search_path = g_driver_search_path;
    config.qgl_config_path = g_qgl_config_path;
    pthread_mutex_unlock(&g_vulkan_config_mutex);
    return config;
}


int void_runtime_has_custom_vulkan_driver(void)
{
    const void_runtime_vulkan_config_t config = void_runtime_get_vulkan_config();
    return config.driver_library != NULL && config.driver_library[0] != '\0';
}
