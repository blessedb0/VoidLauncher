#include "void_runtime_gles_client.h"
#include "void_runtime_paths.h"

#include <assert.h>
#include <stdio.h>
#include <string.h>

int main(int argc, char **argv)
{
    assert(argc == 3);
    const char *egl_path = argv[1];
    const char *gles_client_path = argv[2];
    assert(strcmp(egl_path, gles_client_path) != 0);

    assert(void_runtime_set_egl_config(egl_path, 0) == 1);
    assert(strcmp(void_runtime_get_egl_library_path(), egl_path) == 0);
    assert(void_runtime_egl_uses_isolated_namespace() == 0);

    assert(void_runtime_prepare_gles_client(gles_client_path) == 1);
    assert(void_runtime_acquire_gles_client_handle() != NULL);

    /* Loading GL4ES/LTW as the context's GLES client must not change the EGL DSO. */
    assert(strcmp(void_runtime_get_egl_library_path(), egl_path) == 0);
    assert(void_runtime_egl_uses_isolated_namespace() == 0);

    assert(void_runtime_prepare_gles_client(gles_client_path) == 1);
    assert(strcmp(void_runtime_get_egl_library_path(), egl_path) == 0);

    puts("void_runtime_gles_client_test: EGL and GLES client paths remain independent");
    return 0;
}
