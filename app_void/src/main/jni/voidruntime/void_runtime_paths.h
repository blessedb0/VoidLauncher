#ifndef VOID_RUNTIME_PATHS_H
#define VOID_RUNTIME_PATHS_H

#ifdef __cplusplus
extern "C" {
#endif

/* Process-wide native-library search path used while creating the primary linker namespace. */
void void_runtime_set_native_library_dir(const char *path);
const char *void_runtime_get_native_library_dir(void);

/* EGL bootstrap configuration copied from the legacy Java entry point. */
void void_runtime_set_egl_config(const char *library_path, int isolated_namespace);
const char *void_runtime_get_egl_library_path(void);
int void_runtime_egl_uses_isolated_namespace(void);

#ifdef __cplusplus
}
#endif

#endif /* VOID_RUNTIME_PATHS_H */
