#include "void_runtime_loader_api.h"
#include "void_runtime_paths.h"
#include "void_runtime_vulkan_config.h"
#include "void_runtime_vulkan_loader.h"

#include <assert.h>
#include <dlfcn.h>
#include <stdio.h>
#include <string.h>

static int g_fail_system_vulkan_load;

extern void *__real_dlopen(const char *filename, int flags);

void *__wrap_dlopen(const char *filename, int flags)
{
    if (g_fail_system_vulkan_load && filename != NULL &&
        strcmp(filename, "libvulkan.so") == 0)
        return __real_dlopen("void_missing_vulkan_test.so", flags);
    return __real_dlopen(filename, flags);
}

static void assert_module_symbol(void *module)
{
    assert(module != NULL);
    assert(dlsym(module, "void_test_graphics_loader_symbol") != NULL);
    assert(dlclose(module) == 0);
}

int main(int argc, char **argv)
{
    assert(argc == 2);
    void_runtime_set_native_library_dir("/tmp");
    assert(void_runtime_set_egl_config(argv[1], 0));

    char error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
    assert_module_symbol(void_runtime_loader_open_egl(error, sizeof(error)));
    strcpy(error, "stale diagnostic");
    assert_module_symbol(void_runtime_loader_open_vulkan(error, sizeof(error)));
    assert(error[0] == '\0');
    strcpy(error, "stale diagnostic");
    assert_module_symbol(void_runtime_vulkan_acquire_handle(RTLD_LOCAL | RTLD_NOW,
                                                            error, sizeof(error)));
    assert(error[0] == '\0');

    /* Both public and direct system-loader failures replace stale diagnostics. */
    g_fail_system_vulkan_load = 1;
    strcpy(error, "stale diagnostic");
    assert(void_runtime_loader_open_vulkan(error, sizeof(error)) == NULL);
    assert(error[0] != '\0');
    assert(strcmp(error, "stale diagnostic") != 0);
    strcpy(error, "stale diagnostic");
    assert(void_runtime_vulkan_acquire_handle(RTLD_LOCAL | RTLD_NOW,
                                              error, sizeof(error)) == NULL);
    assert(error[0] != '\0');
    assert(strcmp(error, "stale diagnostic") != 0);
    g_fail_system_vulkan_load = 0;

    /* A system Vulkan acquisition under isolated EGL must not poison the next renderer. */
    assert(void_runtime_set_egl_config(argv[1], 1));
    assert_module_symbol(void_runtime_loader_open_vulkan(error, sizeof(error)));
    void *isolated = void_runtime_loader_open_egl(error, sizeof(error));
    assert(isolated == NULL);
    assert(error[0] != '\0');

    /* The app-namespace adapter must be recreated for the next renderer configuration. */
    assert(void_runtime_set_egl_config(argv[1], 0));
    assert_module_symbol(void_runtime_loader_open_egl(error, sizeof(error)));

    /* Unsupported custom-driver mode must fail closed and leave system mode usable. */
    void_runtime_set_vulkan_driver_config("libvulkan_custom.so", "/tmp");
    assert(void_runtime_loader_open_vulkan(error, sizeof(error)) == NULL);
    assert(!void_runtime_vulkan_preload_driver(error, sizeof(error)));
    assert(error[0] != '\0');
    assert(void_runtime_vulkan_acquire_handle(RTLD_LOCAL | RTLD_NOW,
                                              error, sizeof(error)) == NULL);
    void_runtime_set_vulkan_driver_config(NULL, NULL);
    void_runtime_set_qgl_config_path(NULL);
    assert_module_symbol(void_runtime_loader_open_vulkan(error, sizeof(error)));
    assert_module_symbol(void_runtime_vulkan_acquire_handle(RTLD_LOCAL | RTLD_NOW,
                                                            error, sizeof(error)));

    puts("void_runtime_loader_api_test: all tests passed");
    return 0;
}
