#include <android/dlext.h>

#include <assert.h>
#include <stdint.h>
#include <stdio.h>
#include <string.h>

typedef void *(*test_dlopen_fn)(const char *, int, const android_dlextinfo *, const void *);
typedef struct android_namespace_t *(*test_namespace_fn)(const char *);

void void_runtime_linkerhook_set_handles(void *, void *, void *);
void *android_dlopen_ext(const char *, int, const android_dlextinfo *);
void *android_load_sphal_library(const char *, int);
uint64_t atrace_get_enabled_tags(void);

static void *const driver_handle = (void *) (uintptr_t) 0x1234;
static void *const ordinary_handle = (void *) (uintptr_t) 0x5678;
static struct android_namespace_t *const sphal_namespace =
    (struct android_namespace_t *) (uintptr_t) 0x9876;
static int real_dlopen_calls;
static int namespace_calls;
static int received_flags;
static struct android_namespace_t *received_namespace;
static const void *received_caller;

static void *fake_platform_dlopen(const char *filename, int flags,
                                  const android_dlextinfo *extension,
                                  const void *caller_address)
{
    (void) filename;
    (void) flags;
    ++real_dlopen_calls;
    received_flags = extension != NULL ? (int) extension->flags : 0;
    received_namespace = extension != NULL ? extension->library_namespace : NULL;
    received_caller = caller_address;
    return ordinary_handle;
}

static struct android_namespace_t *fake_get_namespace(const char *name)
{
    ++namespace_calls;
    return strcmp(name, "sphal") == 0 ? sphal_namespace : NULL;
}

int main(void)
{
    test_dlopen_fn dlopen_fn = fake_platform_dlopen;
    test_namespace_fn namespace_fn = fake_get_namespace;
    void *dlopen_address = NULL;
    void *namespace_address = NULL;
    memcpy(&dlopen_address, &dlopen_fn, sizeof(dlopen_address));
    memcpy(&namespace_address, &namespace_fn, sizeof(namespace_address));

    void_runtime_linkerhook_set_handles(driver_handle, dlopen_address, namespace_address);

    assert(android_dlopen_ext("libvulkan.so", 2, NULL) == driver_handle);
    assert(real_dlopen_calls == 0);

    assert(android_dlopen_ext("libc.so", 2, NULL) == ordinary_handle);
    assert(real_dlopen_calls == 1);
    assert(received_caller != NULL);

    assert(android_load_sphal_library("vulkan.adreno.so", 2) == driver_handle);
    assert(namespace_calls == 0);

    assert(android_load_sphal_library("libvendorcodec.so", 2) == ordinary_handle);
    assert(namespace_calls == 1);
    assert(received_flags == ANDROID_DLEXT_USE_NAMESPACE);
    assert(received_namespace == sphal_namespace);
    void *(*hook_fn)(const char *, int, const android_dlextinfo *) = android_dlopen_ext;
    void *expected_caller = NULL;
    assert(sizeof(expected_caller) == sizeof(hook_fn));
    memcpy(&expected_caller, &hook_fn, sizeof(expected_caller));
    assert(received_caller == expected_caller);
    assert(atrace_get_enabled_tags() == 0);

    puts("void_runtime_vulkan_hook_test: all tests passed");
    return 0;
}
