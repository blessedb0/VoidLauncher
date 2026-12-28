#ifndef VOID_RUNTIME_ANDROID_NAMESPACE_H
#define VOID_RUNTIME_ANDROID_NAMESPACE_H

#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

struct android_namespace_t;

/*
 * Creates an isolated Android linker namespace using the platform's linker
 * namespace API. The returned namespace is process-owned and has no destroy
 * operation; callers must keep it for the process lifetime.
 */
struct android_namespace_t *void_runtime_android_namespace_create(
    const char *name,
    const char *library_search_path,
    char *error,
    size_t error_capacity);

/*
 * Patch a loaded ELF image's DT_SONAME in place. The replacement must have
 * exactly the same byte length as the original SONAME.
 */
int void_runtime_android_namespace_patch_elf_soname(
    void *image,
    size_t image_size,
    const char *replacement_soname,
    size_t *out_soname_offset,
    char *error,
    size_t error_capacity);

/*
 * Load a system Vulkan loader copy with a private SONAME in the supplied
 * namespace. The source is Android's system libvulkan.so; the returned handle
 * is caller-owned and must be released with dlclose().
 */
void *void_runtime_android_namespace_dlopen_unique(
    struct android_namespace_t *name_space,
    const char *cache_directory,
    const char *replacement_soname,
    int flags,
    char *error,
    size_t error_capacity);

/* Load a module in a namespace returned by either VOID or the compatibility backend. */
void *void_runtime_android_namespace_dlopen(
    struct android_namespace_t *name_space,
    const char *library_path,
    int flags);

#ifdef __cplusplus
}
#endif

#endif /* VOID_RUNTIME_ANDROID_NAMESPACE_H */
