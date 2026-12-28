#include <stdio.h>

#include <assert.h>
#include <stdint.h>
#include <string.h>

typedef FILE *(*test_fopen_fn)(const char *, const char *);
void void_runtime_fopenhook_configure(const char *, void *);
FILE *fopen(const char *, const char *);

static const char *received_path;
static const char *received_mode;
static FILE *const fake_file = (FILE *) (uintptr_t) 0x4321;

static FILE *fake_platform_fopen(const char *path, const char *mode)
{
    received_path = path;
    received_mode = mode;
    return fake_file;
}

int main(void)
{
    test_fopen_fn fopen_fn = fake_platform_fopen;
    void *fopen_address = NULL;
    memcpy(&fopen_address, &fopen_fn, sizeof(fopen_address));
    void_runtime_fopenhook_configure("/data/user/0/void/files/qgl_config.txt",
                                    fopen_address);

    assert(fopen("/system/etc/qgl_config.txt", "r") == fake_file);
    assert(strcmp(received_path, "/data/user/0/void/files/qgl_config.txt") == 0);
    assert(strcmp(received_mode, "r") == 0);

    assert(fopen("/system/etc/other.conf", "rb") == fake_file);
    assert(strcmp(received_path, "/system/etc/other.conf") == 0);
    assert(strcmp(received_mode, "rb") == 0);

    puts("void_runtime_fopen_hook_test: all tests passed");
    return 0;
}
