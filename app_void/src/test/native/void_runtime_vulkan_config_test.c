#include "void_runtime_vulkan_config.h"

#include <assert.h>
#include <stdio.h>
#include <string.h>

int main(void)
{
    void_runtime_vulkan_config_t config = void_runtime_get_vulkan_config();
    assert(config.driver_library == NULL);
    assert(config.driver_search_path == NULL);
    assert(config.qgl_config_path == NULL);
    assert(void_runtime_has_custom_vulkan_driver() == 0);

    assert(void_runtime_set_vulkan_driver_config("libvulkan_turnip.so", "/vendor/lib64") == 1);
    assert(void_runtime_set_qgl_config_path("/data/local/tmp/qgl_config.txt") == 1);
    /* Re-publishing the same immutable values is a successful no-op. */
    assert(void_runtime_set_vulkan_driver_config("libvulkan_turnip.so", "/vendor/lib64") == 1);
    assert(void_runtime_set_qgl_config_path("/data/local/tmp/qgl_config.txt") == 1);
    const void_runtime_vulkan_config_t previous = void_runtime_get_vulkan_config();
    assert(strcmp(previous.driver_library, "libvulkan_turnip.so") == 0);
    assert(strcmp(previous.driver_search_path, "/vendor/lib64") == 0);
    assert(strcmp(previous.qgl_config_path, "/data/local/tmp/qgl_config.txt") == 0);
    assert(void_runtime_has_custom_vulkan_driver() == 1);

    /* NULL is an explicit reset, not a request to retain the previous driver. */
    assert(void_runtime_set_vulkan_driver_config(NULL, NULL) == 1);
    assert(void_runtime_set_qgl_config_path(NULL) == 1);
    config = void_runtime_get_vulkan_config();
    assert(config.driver_library == NULL);
    assert(config.driver_search_path == NULL);
    assert(config.qgl_config_path == NULL);
    assert(void_runtime_has_custom_vulkan_driver() == 0);

    /* Readers holding the previous immutable snapshot remain safe after reset. */
    assert(strcmp(previous.driver_library, "libvulkan_turnip.so") == 0);
    assert(strcmp(previous.driver_search_path, "/vendor/lib64") == 0);
    assert(strcmp(previous.qgl_config_path, "/data/local/tmp/qgl_config.txt") == 0);

    assert(void_runtime_set_vulkan_driver_config("libvulkan_turnip.so", NULL) == 1);
    config = void_runtime_get_vulkan_config();
    assert(strcmp(config.driver_library, "libvulkan_turnip.so") == 0);
    assert(config.driver_search_path == NULL);
    assert(void_runtime_has_custom_vulkan_driver() == 1);

    puts("void_runtime_vulkan_config_test: reset and immutable snapshots passed");
    return 0;
}
