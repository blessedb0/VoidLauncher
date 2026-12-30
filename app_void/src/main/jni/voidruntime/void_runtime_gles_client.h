#ifndef VOID_RUNTIME_GLES_CLIENT_H
#define VOID_RUNTIME_GLES_CLIENT_H

#ifdef __cplusplus
extern "C" {
#endif

/* Load the selected GLES client in the app linker namespace and retain its handle. */
int void_runtime_prepare_gles_client(const char *library_path);
/* Load the client into the same isolated namespace as the selected EGL provider. */
int void_runtime_prepare_isolated_gles_client(const char *library_path);

/*
 * Acquire a caller-owned dlopen reference to the selected GLES client, or NULL
 * if VOID has not loaded one. The caller must release the reference with
 * dlclose() (GLFW uses _glfwPlatformFreeModule()).
 */
void *void_runtime_acquire_gles_client_handle(void);

#ifdef __cplusplus
}
#endif

#endif /* VOID_RUNTIME_GLES_CLIENT_H */
