#ifndef VOID_RUNTIME_LOADER_API_H
#define VOID_RUNTIME_LOADER_API_H

#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

#define VOID_RUNTIME_LOADER_ERROR_CAPACITY 192u

/*
 * Return caller-owned native module references. Each successful call must be
 * paired with dlclose() by the caller. The provider validates the selected
 * VOID runtime mode before a caller-owned reference is returned.
 */
void *void_runtime_loader_open_egl(char *error, size_t error_capacity);
/* Load a GLES client into the same isolated namespace used by the EGL provider. */
void *void_runtime_loader_open_isolated_client(const char *library_path,
                                               char *error, size_t error_capacity);
void *void_runtime_loader_open_vulkan(char *error, size_t error_capacity);

#ifdef __cplusplus
}
#endif

#endif /* VOID_RUNTIME_LOADER_API_H */
