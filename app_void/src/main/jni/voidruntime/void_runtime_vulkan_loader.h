#ifndef VOID_RUNTIME_VULKAN_LOADER_H
#define VOID_RUNTIME_VULKAN_LOADER_H

#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

/* Preload the configured custom driver and install VOID-owned Android loader hooks. */
int void_runtime_vulkan_preload_driver(char *error, size_t error_capacity);

/* Return a caller-owned Vulkan loader reference, or NULL if the configured custom path failed. */
void *void_runtime_vulkan_acquire_handle(int flags, char *error, size_t error_capacity);

#ifdef __cplusplus
}
#endif

#endif /* VOID_RUNTIME_VULKAN_LOADER_H */
