#include "void_runtime_android_namespace.h"

#include <assert.h>
#include <elf.h>
#include <stdint.h>
#include <dlfcn.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static unsigned char *read_file(const char *path, size_t *out_size)
{
    FILE *file = fopen(path, "rb");
    assert(file != NULL);
    assert(fseek(file, 0, SEEK_END) == 0);
    const long length = ftell(file);
    assert(length > 0);
    assert(fseek(file, 0, SEEK_SET) == 0);
    unsigned char *data = (unsigned char *) malloc((size_t) length);
    assert(data != NULL);
    assert(fread(data, 1, (size_t) length, file) == (size_t) length);
    assert(fclose(file) == 0);
    *out_size = (size_t) length;
    return data;
}

static void assert_rejected_image(const unsigned char *source, size_t image_size,
                                   size_t supplied_size)
{
    unsigned char *copy = (unsigned char *) malloc(image_size);
    assert(copy != NULL);
    memcpy(copy, source, image_size);
    char error[192] = {0};
    assert(!void_runtime_android_namespace_patch_elf_soname(
        copy, supplied_size, "libvoidvk.so", NULL, error, sizeof(error)));
    assert(error[0] != '\\0');
    free(copy);
}

static void assert_rejects_malformed_elf(const unsigned char *source, size_t image_size)
{
    assert_rejected_image(source, image_size, EI_NIDENT - 1u);

    unsigned char *copy = (unsigned char *) malloc(image_size);
    assert(copy != NULL);
    memcpy(copy, source, image_size);
    copy[0] = 0;
    char error[192] = {0};
    assert(!void_runtime_android_namespace_patch_elf_soname(
        copy, image_size, "libvoidvk.so", NULL, error, sizeof(error)));
    assert(error[0] != '\\0');

    memcpy(copy, source, image_size);
    copy[EI_DATA] = ELFDATA2MSB;
    memset(error, 0, sizeof(error));
    assert(!void_runtime_android_namespace_patch_elf_soname(
        copy, image_size, "libvoidvk.so", NULL, error, sizeof(error)));
    assert(strstr(error, "byte order") != NULL);

    memcpy(copy, source, image_size);
    copy[EI_CLASS] = 0;
    memset(error, 0, sizeof(error));
    assert(!void_runtime_android_namespace_patch_elf_soname(
        copy, image_size, "libvoidvk.so", NULL, error, sizeof(error)));
    assert(error[0] != '\\0');

    memcpy(copy, source, image_size);
    if (copy[EI_CLASS] == ELFCLASS64) {
        Elf64_Ehdr header;
        assert(image_size >= sizeof(header));
        memcpy(&header, copy, sizeof(header));
        assert(header.e_phentsize >= sizeof(Elf64_Phdr));
        for (uint16_t i = 0; i < header.e_phnum; ++i) {
            Elf64_Phdr phdr;
            const uint64_t offset = header.e_phoff + (uint64_t) i * header.e_phentsize;
            assert(offset <= image_size && sizeof(phdr) <= image_size - (size_t) offset);
            memcpy(&phdr, copy + offset, sizeof(phdr));
            if (phdr.p_type == PT_DYNAMIC) {
                phdr.p_offset = UINT64_MAX;
                memcpy(copy + offset, &phdr, sizeof(phdr));
                break;
            }
        }
    } else {
        Elf32_Ehdr header;
        assert(copy[EI_CLASS] == ELFCLASS32);
        assert(image_size >= sizeof(header));
        memcpy(&header, copy, sizeof(header));
        assert(header.e_phentsize >= sizeof(Elf32_Phdr));
        for (uint16_t i = 0; i < header.e_phnum; ++i) {
            Elf32_Phdr phdr;
            const uint64_t offset = header.e_phoff + (uint64_t) i * header.e_phentsize;
            assert(offset <= image_size && sizeof(phdr) <= image_size - (size_t) offset);
            memcpy(&phdr, copy + offset, sizeof(phdr));
            if (phdr.p_type == PT_DYNAMIC) {
                phdr.p_offset = UINT32_MAX;
                memcpy(copy + offset, &phdr, sizeof(phdr));
                break;
            }
        }
    }
    memset(error, 0, sizeof(error));
    assert(!void_runtime_android_namespace_patch_elf_soname(
        copy, image_size, "libvoidvk.so", NULL, error, sizeof(error)));
    assert(error[0] != '\\0');
    free(copy);
}

int main(int argc, char **argv)
{
    assert(argc == 2);
    char error[192] = {0};
    struct android_namespace_t *name_space =
        void_runtime_android_namespace_create("void-test", "/data/local/tmp",
                                             error, sizeof(error));
#if defined(__ANDROID__)
    /* Android behavior is validated by the integrated device build and runtime. */
    (void) name_space;
#else
    assert(name_space == NULL);
    assert(error[0] != '\0');
    assert(strstr(error, "unavailable") != NULL);
    assert(void_runtime_android_namespace_dlopen_unique(
               NULL, NULL, "libvoidvk.so", RTLD_NOW, error, sizeof(error)) == NULL);
    assert(strstr(error, "unavailable") != NULL);
#endif

    size_t image_size = 0;
    unsigned char *image = read_file(argv[1], &image_size);
    assert_rejects_malformed_elf(image, image_size);

    unsigned char *original = (unsigned char *) malloc(image_size);
    assert(original != NULL);
    memcpy(original, image, image_size);

    size_t soname_offset = 0;
    memset(error, 0, sizeof(error));
    assert(void_runtime_android_namespace_patch_elf_soname(
        image, image_size, "libvoidvk.so", &soname_offset, error, sizeof(error)));
    assert(soname_offset < image_size);
    assert(strcmp((const char *) image + soname_offset, "libvoidvk.so") == 0);

    memset(error, 0, sizeof(error));
    assert(!void_runtime_android_namespace_patch_elf_soname(
        original, image_size, "libvoidvulkan.so", NULL, error, sizeof(error)));
    assert(strstr(error, "length") != NULL);
    assert(strcmp((const char *) original + soname_offset, "libvulkan.so") == 0);

    free(original);
    free(image);
    puts("void_runtime_android_namespace_test: platform and ELF SONAME tests passed");
    return 0;
}
