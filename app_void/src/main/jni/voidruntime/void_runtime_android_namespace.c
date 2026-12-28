#define _GNU_SOURCE

#include "void_runtime_android_namespace.h"

#include <pthread.h>
#include <stdio.h>
#include <string.h>

#if defined(__ANDROID__)
#include <android/dlext.h>
#include <dlfcn.h>
#include <stdbool.h>
#include <stdint.h>
#endif

/*
 * Namespace creation is deliberately isolated behind this VOID-owned API.
 * Android does not expose a stable public NDK function for creating arbitrary
 * isolated namespaces, so the implementation resolves the platform linker
 * entry points at runtime and fails closed when they are unavailable.
 *
 * The shared/isolated flags and platform namespace link set preserve the
 * integration contract required by the pinned Android renderer stack. The
 * upstream MojoExec MIT license remains in the repository for its retained
 * compatibility backend.
 */

#if defined(__ANDROID__)
typedef struct android_namespace_t *(*void_android_create_namespace_fn)(
    const char *name,
    const char *library_path,
    const char *default_library_path,
    uint64_t type,
    const char *permitted_path,
    struct android_namespace_t *parent);

typedef bool (*void_android_link_namespaces_fn)(
    struct android_namespace_t *from,
    struct android_namespace_t *to,
    const char *shared_libraries);

static pthread_mutex_t g_namespace_api_mutex = PTHREAD_MUTEX_INITIALIZER;
static void *g_namespace_api_library;
static void_android_create_namespace_fn g_create_namespace;
static void_android_link_namespaces_fn g_link_namespaces;

static void set_error(char *error, size_t capacity, const char *message)
{
    if (error != NULL && capacity != 0)
        (void) snprintf(error, capacity, "%s", message != NULL ? message : "");
}

static int resolve_namespace_api(char *error, size_t capacity)
{
    if (pthread_mutex_lock(&g_namespace_api_mutex) != 0) {
        set_error(error, capacity, "could not lock Android namespace resolver");
        return 0;
    }

    if (g_create_namespace != NULL && g_link_namespaces != NULL) {
        (void) pthread_mutex_unlock(&g_namespace_api_mutex);
        return 1;
    }

    if (g_create_namespace == NULL || g_link_namespaces == NULL) {
        void *library = dlopen("libdl_android.so", RTLD_NOW | RTLD_LOCAL);
        if (library == NULL) {
            const char *diagnostic = dlerror();
            set_error(error, capacity,
                      diagnostic != NULL ? diagnostic : "libdl_android.so is unavailable");
        }

        if (library == NULL) {
            const char *system_path = sizeof(void *) == 8
                ? "/system/lib64/libdl_android.so"
                : "/system/lib/libdl_android.so";
            library = dlopen(system_path, RTLD_NOW | RTLD_LOCAL);
            if (library == NULL) {
                const char *diagnostic = dlerror();
                set_error(error, capacity,
                          diagnostic != NULL ? diagnostic : "Android linker API could not be loaded");
            }
        }

        if (library != NULL) {
            void *create_symbol = dlsym(library, "android_create_namespace");
            void *link_symbol = dlsym(library, "android_link_namespaces");
            void_android_create_namespace_fn create_fn = NULL;
            void_android_link_namespaces_fn link_fn = NULL;
            if (sizeof(create_fn) == sizeof(create_symbol))
                memcpy(&create_fn, &create_symbol, sizeof(create_fn));
            if (sizeof(link_fn) == sizeof(link_symbol))
                memcpy(&link_fn, &link_symbol, sizeof(link_fn));
            if (create_fn == NULL || link_fn == NULL) {
                set_error(error, capacity, "Android linker namespace symbols are unavailable");
                (void) dlclose(library);
            } else {
                g_namespace_api_library = library;
                g_create_namespace = create_fn;
                g_link_namespaces = link_fn;
            }
        }
    }

    const int available = g_create_namespace != NULL && g_link_namespaces != NULL;
    (void) pthread_mutex_unlock(&g_namespace_api_mutex);
    return available;
}
#endif

struct android_namespace_t *void_runtime_android_namespace_create(
    const char *name,
    const char *library_search_path,
    char *error,
    size_t error_capacity)
{
#if defined(__ANDROID__)
    if (name == NULL || name[0] == '\0' ||
        library_search_path == NULL || library_search_path[0] == '\0') {
        set_error(error, error_capacity, "namespace name and library search path are required");
        return NULL;
    }
    if (!resolve_namespace_api(error, error_capacity))
        return NULL;

    const char *default_library_path = sizeof(void *) == 8
        ? "/system/lib64:/vendor/lib64:/system_ext/lib64"
        : "/system/lib:/vendor/lib:/system_ext/lib";
    const char *permitted_path = "/system/:/system_ext/:/data/:/vendor/:/apex/";

    /* TYPE_SHARED | TYPE_ISOLATED; namespace objects live for the process lifetime. */
    struct android_namespace_t *created = g_create_namespace(
        name, library_search_path, default_library_path, 3u,
        permitted_path, NULL);
    if (created == NULL) {
        set_error(error, error_capacity, "android_create_namespace returned null");
        return NULL;
    }

    /* Keep Android's linker and native-loader support libraries reachable. */
    if (!g_link_namespaces(created, NULL, "ld-android.so")) {
        set_error(error, error_capacity, "could not link ld-android.so into isolated namespace");
        return NULL;
    }
    (void) g_link_namespaces(created, NULL, "libnativeloader.so");
    (void) g_link_namespaces(created, NULL, "libnativeloader_lazy.so");
    return created;
#else
    (void) name;
    (void) library_search_path;
    if (error != NULL && error_capacity != 0)
        (void) snprintf(error, error_capacity, "%s",
                        "isolated Android linker namespaces are unavailable on this platform");
    return NULL;
#endif
}

void *void_runtime_android_namespace_dlopen(
    struct android_namespace_t *name_space,
    const char *library_path,
    int flags)
{
#if defined(__ANDROID__)
    if (name_space == NULL || library_path == NULL || library_path[0] == '\0')
        return NULL;

    android_dlextinfo extension;
    memset(&extension, 0, sizeof(extension));
    extension.flags = ANDROID_DLEXT_USE_NAMESPACE;
    extension.library_namespace = name_space;
    return android_dlopen_ext(library_path, flags, &extension);
#else
    (void) name_space;
    (void) library_path;
    (void) flags;
    return NULL;
#endif
}
