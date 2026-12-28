#define _GNU_SOURCE

#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef FILE *(*void_fopen_fn)(const char *filename, const char *mode);

static pthread_mutex_t g_fopen_mutex = PTHREAD_MUTEX_INITIALIZER;
static char *g_qgl_config_path;
static void_fopen_fn g_platform_fopen;

/*
 * Configure a QGL config redirect without taking ownership of the caller's
 * path or function pointer.
 */
__attribute__((visibility("default"), used))
void void_runtime_fopenhook_configure(const char *config_path, void *platform_fopen)
{
    void_fopen_fn fopen_fn = NULL;
    if (sizeof(fopen_fn) == sizeof(platform_fopen))
        memcpy(&fopen_fn, &platform_fopen, sizeof(fopen_fn));
    char *path_copy = config_path != NULL ? strdup(config_path) : NULL;

    (void) pthread_mutex_lock(&g_fopen_mutex);
    char *old_path = g_qgl_config_path;
    g_qgl_config_path = path_copy;
    g_platform_fopen = fopen_fn;
    (void) pthread_mutex_unlock(&g_fopen_mutex);
    free(old_path);
}

/* Symbol interposition point for Qualcomm's qgl_config.txt lookup. */
__attribute__((visibility("default"), used))
FILE *fopen(const char *filename, const char *mode)
{
    char *redirect_path = NULL;
    void_fopen_fn platform_fopen;
    (void) pthread_mutex_lock(&g_fopen_mutex);
    platform_fopen = g_platform_fopen;
    if (g_qgl_config_path != NULL && filename != NULL &&
        strstr(filename, "qgl_config.txt") != NULL) {
        redirect_path = strdup(g_qgl_config_path);
    }
    (void) pthread_mutex_unlock(&g_fopen_mutex);

    if (platform_fopen == NULL) {
        free(redirect_path);
        return NULL;
    }
    FILE *result = platform_fopen(redirect_path != NULL ? redirect_path : filename, mode);
    free(redirect_path);
    return result;
}
