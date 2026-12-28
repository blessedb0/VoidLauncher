#define _GNU_SOURCE

#include <android/dlext.h>
#include <pthread.h>
#include <stdint.h>
#include <stdio.h>
#include <string.h>

struct android_namespace_t;

typedef void *(*void_android_dlopen_ext_fn)(
    const char *filename,
    int flags,
    const android_dlextinfo *extension,
    const void *caller_address);

typedef struct android_namespace_t *(*void_android_get_namespace_fn)(const char *name);
typedef void *(*void_android_dlopen_ext_hook_fn)(
    const char *filename, int flags, const android_dlextinfo *extension);

static const void *get_hook_caller_address(void)
{
    void_android_dlopen_ext_hook_fn hook = android_dlopen_ext;
    void *address = NULL;
    if (sizeof(address) == sizeof(hook))
        memcpy(&address, &hook, sizeof(address));
    return address;
}

static pthread_mutex_t g_hook_mutex = PTHREAD_MUTEX_INITIALIZER;
static void *g_custom_driver_handle;
static void_android_dlopen_ext_fn g_platform_dlopen_ext;
static void_android_get_namespace_fn g_get_exported_namespace;

static int is_vulkan_driver_name(const char *filename)
{
    return filename != NULL && strstr(filename, "vulkan.") != NULL;
}

/*
 * Installs the custom driver and platform loader entry points before the
 * Android Vulkan loader starts resolving its HAL driver.
 */
__attribute__((visibility("default"), used))
void void_runtime_linkerhook_set_handles(
    void *driver_handle,
    void *android_dlopen_ext,
    void *android_get_exported_namespace)
{
    void_android_dlopen_ext_fn dlopen_fn = NULL;
    void_android_get_namespace_fn namespace_fn = NULL;
    if (sizeof(dlopen_fn) == sizeof(android_dlopen_ext))
        memcpy(&dlopen_fn, &android_dlopen_ext, sizeof(dlopen_fn));
    if (sizeof(namespace_fn) == sizeof(android_get_exported_namespace))
        memcpy(&namespace_fn, &android_get_exported_namespace, sizeof(namespace_fn));

    (void) pthread_mutex_lock(&g_hook_mutex);
    g_custom_driver_handle = driver_handle;
    g_platform_dlopen_ext = dlopen_fn;
    g_get_exported_namespace = namespace_fn;
    (void) pthread_mutex_unlock(&g_hook_mutex);
}

/* Symbol interposition point used by Android's Vulkan loader. */
__attribute__((visibility("default"), used))
void *android_dlopen_ext(
    const char *filename,
    int flags,
    const android_dlextinfo *extension)
{
    void *driver_handle;
    void_android_dlopen_ext_fn platform_dlopen;
    (void) pthread_mutex_lock(&g_hook_mutex);
    driver_handle = g_custom_driver_handle;
    platform_dlopen = g_platform_dlopen_ext;
    (void) pthread_mutex_unlock(&g_hook_mutex);

    if (is_vulkan_driver_name(filename))
        return driver_handle;
    if (platform_dlopen == NULL)
        return NULL;
    return platform_dlopen(filename, flags, extension, get_hook_caller_address());
}

/* Older Android loader path that resolves SP-HAL libraries by namespace. */
__attribute__((visibility("default"), used))
void *android_load_sphal_library(const char *filename, int flags)
{
    void *driver_handle;
    void_android_dlopen_ext_fn platform_dlopen;
    void_android_get_namespace_fn get_namespace;
    (void) pthread_mutex_lock(&g_hook_mutex);
    driver_handle = g_custom_driver_handle;
    platform_dlopen = g_platform_dlopen_ext;
    get_namespace = g_get_exported_namespace;
    (void) pthread_mutex_unlock(&g_hook_mutex);

    if (is_vulkan_driver_name(filename))
        return driver_handle;
    if (platform_dlopen == NULL || get_namespace == NULL)
        return NULL;

    static const char *const namespace_names[] = {"sphal", "vendor", "default"};
    struct android_namespace_t *target_namespace = NULL;
    for (size_t i = 0; i < sizeof(namespace_names) / sizeof(namespace_names[0]); ++i) {
        target_namespace = get_namespace(namespace_names[i]);
        if (target_namespace != NULL)
            break;
    }
    if (target_namespace == NULL)
        return NULL;

    android_dlextinfo extension = {0};
    extension.flags = ANDROID_DLEXT_USE_NAMESPACE;
    extension.library_namespace = target_namespace;
    return platform_dlopen(filename, flags, &extension,
                           (const void *) &android_dlopen_ext);
}

/* The Android Vulkan loader probes this tracing hook on older releases. */
__attribute__((visibility("default"), used))
uint64_t atrace_get_enabled_tags(void)
{
    return 0;
}
