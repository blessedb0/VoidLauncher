#include "void_runtime_gles_client.h"
#include "void_runtime_paths.h"

#include <assert.h>
#include <dlfcn.h>
#include <stdio.h>
#include <string.h>

typedef int (*graphics_symbol_fn)(void);

int main(int argc, char **argv)
{
    assert(argc == 3);
    const char *renderer_path = argv[1];
    const char *replacement_renderer_path = argv[2];

    assert(void_runtime_set_egl_config("libEGL-provider-test.so", 0) == 1);
    assert(strcmp(void_runtime_get_egl_library_path(), "libEGL-provider-test.so") == 0);
    assert(void_runtime_egl_uses_isolated_namespace() == 0);
    assert(void_runtime_prepare_gles_client(renderer_path) == 1);
    /* Preparing the GLES client must not replace the separately selected EGL provider. */
    assert(strcmp(void_runtime_get_egl_library_path(), "libEGL-provider-test.so") == 0);
    assert(void_runtime_egl_uses_isolated_namespace() == 0);

    /* Simulate GLFW acquiring a client module and releasing it on context teardown. */
    void *first_client = void_runtime_acquire_gles_client_handle();
    assert(first_client != NULL);
    assert(dlsym(first_client, "void_test_graphics_loader_symbol") != NULL);
    void *symbol_address = dlsym(first_client, "void_test_graphics_loader_symbol");
    assert(symbol_address != NULL);
    graphics_symbol_fn retained_symbol = NULL;
    assert(sizeof(retained_symbol) == sizeof(symbol_address));
    memcpy(&retained_symbol, &symbol_address, sizeof(retained_symbol));
    assert(dlclose(first_client) == 0);

    /*
     * Switching renderer paths must not unload the old DSO: function pointers
     * resolved by an earlier LWJGL context can remain reachable in the process.
     */
    assert(void_runtime_prepare_gles_client(replacement_renderer_path) == 1);
    assert(retained_symbol() == 7);

    /* The active process-owned reference must survive and permit a later context. */
    assert(void_runtime_prepare_gles_client(replacement_renderer_path) == 1);
    assert(strcmp(void_runtime_get_egl_library_path(), "libEGL-provider-test.so") == 0);
    void *second_client = void_runtime_acquire_gles_client_handle();
    assert(second_client != NULL);
    assert(dlsym(second_client, "void_test_graphics_loader_symbol") != NULL);
    assert(dlclose(second_client) == 0);

    /* Host builds must fail closed when an isolated Android namespace is requested. */
    assert(void_runtime_set_egl_config("libEGL-isolated-test.so", 1) == 1);
    assert(void_runtime_prepare_isolated_gles_client(renderer_path) == 0);
    assert(void_runtime_egl_uses_isolated_namespace() == 1);
    assert(strcmp(void_runtime_get_egl_library_path(), "libEGL-isolated-test.so") == 0);

    puts("void_runtime_gles_client_test: client references survive recreation and isolated mode fails closed on host");
    return 0;
}
