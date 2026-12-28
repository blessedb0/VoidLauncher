#include "void_runtime_gles_client.h"
#include "void_runtime_paths.h"

#include <assert.h>
#include <stdio.h>
#include <string.h>

int main(int argc, char **argv)
{
    assert(argc == 2);
    const char *renderer_path = argv[1];

    assert(strcmp(void_runtime_get_egl_library_path(), "libEGL.so") == 0);
    assert(void_runtime_egl_uses_isolated_namespace() == 0);
    assert(void_runtime_prepare_gles_client(renderer_path) == 1);
    assert(void_runtime_acquire_gles_client_handle() != NULL);
    assert(strcmp(void_runtime_get_egl_library_path(), renderer_path) == 0);
    assert(void_runtime_egl_uses_isolated_namespace() == 0);

    /* Repeated setup must preserve the selected combined EGL/GLES renderer DSO. */
    assert(void_runtime_prepare_gles_client(renderer_path) == 1);
    assert(strcmp(void_runtime_get_egl_library_path(), renderer_path) == 0);

    puts("void_runtime_gles_client_test: selected renderer provides EGL and GLES");
    return 0;
}
