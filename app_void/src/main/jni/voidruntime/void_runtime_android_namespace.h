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

/* Load a module in a namespace returned by either VOID or the compatibility backend. */
void *void_runtime_android_namespace_dlopen(
    struct android_namespace_t *name_space,
    const char *library_path,
    int flags);

#ifdef __cplusplus
}
#endif

#endif /* VOID_RUNTIME_ANDROID_NAMESPACE_H */
