#include "void_runtime_library_overrides.h"

#include <pthread.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static pthread_mutex_t g_overrides_mutex = PTHREAD_MUTEX_INITIALIZER;
static char *g_override_directory;
static char *g_override_libraries;

bool void_runtime_set_library_overrides(const char *directory, const char *libraries) {
    if(directory == NULL || libraries == NULL) return false;

    char *new_directory = strdup(directory);
    char *new_libraries = strdup(libraries);
    if(new_directory == NULL || new_libraries == NULL) {
        free(new_directory);
        free(new_libraries);
        return false;
    }

    if(pthread_mutex_lock(&g_overrides_mutex) != 0) {
        free(new_directory);
        free(new_libraries);
        return false;
    }

    char *old_directory = g_override_directory;
    char *old_libraries = g_override_libraries;
    g_override_directory = new_directory;
    g_override_libraries = new_libraries;
    (void)pthread_mutex_unlock(&g_overrides_mutex);

    free(old_directory);
    free(old_libraries);
    return true;
}

static bool is_override_token(const char *list, const char *base_name) {
    const size_t base_length = strlen(base_name);
    const char *cursor = list;

    while(*cursor != '\0') {
        while(*cursor == ' ' || *cursor == '\t' || *cursor == '\r' ||
              *cursor == '\n' || *cursor == ',' || *cursor == ';' || *cursor == ':') {
            ++cursor;
        }
        const char *start = cursor;
        while(*cursor != '\0' && *cursor != ' ' && *cursor != '\t' &&
              *cursor != '\r' && *cursor != '\n' && *cursor != ',' &&
              *cursor != ';' && *cursor != ':') {
            ++cursor;
        }
        const size_t token_length = (size_t)(cursor - start);
        if(token_length == base_length &&
           memcmp(start, base_name, base_length) == 0) return true;
    }
    return false;
}

char *void_runtime_resolve_library_override(const char *requested_name) {
    if(requested_name == NULL || requested_name[0] == '\0') return NULL;

    const char *base_name = strrchr(requested_name, '/');
    base_name = base_name == NULL ? requested_name : base_name + 1;
    if(base_name[0] == '\0') return NULL;

    if(pthread_mutex_lock(&g_overrides_mutex) != 0) return NULL;
    char *directory = g_override_directory != NULL ? strdup(g_override_directory) : NULL;
    char *libraries = g_override_libraries != NULL ? strdup(g_override_libraries) : NULL;
    (void)pthread_mutex_unlock(&g_overrides_mutex);

    if(directory == NULL || libraries == NULL) {
        free(directory);
        free(libraries);
        return NULL;
    }

    if(!is_override_token(libraries, base_name)) {
        free(directory);
        free(libraries);
        return NULL;
    }

    const size_t directory_length = strlen(directory);
    const size_t base_length = strlen(base_name);
    if(base_length > SIZE_MAX - 2 ||
       directory_length > SIZE_MAX - base_length - 2) {
        free(directory);
        free(libraries);
        return NULL;
    }

    const size_t capacity = directory_length + base_length + 2;
    char *resolved_path = malloc(capacity);
    if(resolved_path != NULL) {
        const int written = snprintf(
                resolved_path, capacity, "%s/%s", directory, base_name);
        if(written < 0 || (size_t)written >= capacity) {
            free(resolved_path);
            resolved_path = NULL;
        }
    }

    free(directory);
    free(libraries);
    return resolved_path;
}
