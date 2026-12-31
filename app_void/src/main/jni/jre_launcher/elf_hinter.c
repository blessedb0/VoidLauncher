#include <dlfcn.h>
#include <elf.h>
#include <elf_defs.h>
#include <errno.h>
#include <fcntl.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <unistd.h>

#include "elf_hinter.h"
#include "void_runtime_library_overrides.h"

#define TAG __FILE_NAME__
#include <log.h>

#define HINTER_MAX_ELF_SIZE (256U * 1024U * 1024U)

static bool range_valid(size_t size, uint64_t offset, uint64_t length) {
    return offset <= (uint64_t)size && length <= (uint64_t)size - offset;
}

static bool read_image(const char *path, unsigned char **out, size_t *out_size) {
    if(path == NULL || out == NULL || out_size == NULL) return false;
    *out = NULL;
    *out_size = 0;

    const int fd = open(path, O_RDONLY | O_CLOEXEC);
    if(fd < 0) return false;

    struct stat st;
    if(fstat(fd, &st) != 0 || st.st_size < (off_t)sizeof(ELF_EHDR) ||
       (uint64_t)st.st_size > HINTER_MAX_ELF_SIZE) {
        close(fd);
        return false;
    }

    const size_t size = (size_t)st.st_size;
    unsigned char *data = malloc(size);
    if(data == NULL) {
        close(fd);
        return false;
    }

    size_t done = 0;
    while(done < size) {
        const ssize_t count = read(fd, data + done, size - done);
        if(count < 0 && errno == EINTR) continue;
        if(count <= 0) {
            free(data);
            close(fd);
            return false;
        }
        done += (size_t)count;
    }

    close(fd);
    *out = data;
    *out_size = size;
    return true;
}

static bool lookup_path(char out[PATH_MAX], const char *directory,
                        size_t directory_length, const char *name) {
    const size_t name_length = strlen(name);
    if(directory_length > PATH_MAX - 2 ||
       name_length > PATH_MAX - directory_length - 2) return false;

    memcpy(out, directory, directory_length);
    out[directory_length] = '/';
    memcpy(out + directory_length + 1, name, name_length + 1);
    return access(out, F_OK) == 0;
}

static bool lookup_lib(const char *name, char out[PATH_MAX]) {
    if(name == NULL || name[0] == '\0') return false;

    if(name[0] == '/') {
        const size_t length = strlen(name);
        if(length >= PATH_MAX) return false;
        memcpy(out, name, length + 1);
        return access(out, F_OK) == 0;
    }

    char *override_path = void_runtime_resolve_library_override(name);
    if(override_path != NULL) {
        const size_t override_length = strlen(override_path);
        const bool valid = override_length < PATH_MAX;
        if(valid) memcpy(out, override_path, override_length + 1);
        free(override_path);
        if(valid) return access(out, F_OK) == 0;
    }

    const char *paths = getenv("LD_LIBRARY_PATH");
    if(paths == NULL) return false;

    const char *part = paths;
    for(;;) {
        const char *end = strchr(part, ':');
        const size_t length = end != NULL
                ? (size_t)(end - part) : strlen(part);
        if(length > 0 && lookup_path(out, part, length, name)) return true;
        if(end == NULL) break;
        part = end + 1;
    }
    return false;
}

static bool process_inner(hinter_t *hinter, const char *name);

static bool scan_dependencies(const char *path, hinter_t *hinter) {
    unsigned char *image = NULL;
    size_t image_size = 0;
    if(!read_image(path, &image, &image_size)) {
        LOGW("Hinter could not read ELF image: %s", path);
        return false;
    }

    ELF_EHDR header;
    memcpy(&header, image, sizeof(header));
    if(memcmp(header.e_ident, ELFMAG, SELFMAG) != 0 ||
       header.e_ident[EI_CLASS] != P_ELFCLASS ||
       header.e_ident[EI_DATA] != ELFDATA2LSB ||
       header.e_shnum == 0 ||
       header.e_shentsize < sizeof(ELF_SHDR) ||
       !range_valid(image_size, header.e_shoff,
                    (uint64_t)header.e_shentsize * header.e_shnum)) {
        LOGW("Hinter rejected invalid ELF section table: %s", path);
        free(image);
        return false;
    }

    bool found_dynamic = false;
    for(ELF_HALF i = 0; i < header.e_shnum; ++i) {
        const uint64_t section_offset =
                header.e_shoff + (uint64_t)i * header.e_shentsize;
        ELF_SHDR section;
        memcpy(&section, image + section_offset, sizeof(section));
        if(section.sh_type != SHT_DYNAMIC) continue;

        found_dynamic = true;
        if(section.sh_entsize < sizeof(ELF_DYN) || section.sh_entsize == 0 ||
           section.sh_entsize > section.sh_size ||
           section.sh_size % section.sh_entsize != 0 ||
           !range_valid(image_size, section.sh_offset, section.sh_size) ||
           section.sh_link >= header.e_shnum) {
            found_dynamic = false;
            break;
        }

        const uint64_t strings_offset =
                header.e_shoff + (uint64_t)section.sh_link * header.e_shentsize;
        ELF_SHDR strings_section;
        memcpy(&strings_section, image + strings_offset, sizeof(strings_section));
        if(!range_valid(image_size, strings_section.sh_offset, strings_section.sh_size)) {
            found_dynamic = false;
            break;
        }

        const char *strings = (const char *)(image + strings_section.sh_offset);
        for(uint64_t offset = 0;
            offset + sizeof(ELF_DYN) <= section.sh_size;
            offset += section.sh_entsize) {
            ELF_DYN entry;
            memcpy(&entry, image + section.sh_offset + offset, sizeof(entry));
            if(entry.d_tag == DT_NULL) break;
            if(entry.d_tag != DT_NEEDED) continue;

            const uint64_t name_offset = entry.d_un.d_val;
            if(name_offset >= strings_section.sh_size) {
                found_dynamic = false;
                break;
            }

            const char *dependency = strings + name_offset;
            const size_t remaining =
                    (size_t)(strings_section.sh_size - name_offset);
            if(dependency[0] == '\0' ||
               memchr(dependency, '\0', remaining) == NULL ||
               !process_inner(hinter, dependency)) {
                found_dynamic = false;
                break;
            }
        }
        if(!found_dynamic) break;
    }

    free(image);
    return found_dynamic;
}

static bool process_inner(hinter_t *hinter, const char *name) {
    if(hinter == NULL || name == NULL || name[0] == '\0') return false;

    for(int i = 0; i < hinter->visiting_top; ++i) {
        if(strcmp(hinter->visiting[i], name) == 0) return true;
    }
    if(hinter->visiting_top >= HINTER_MAX_LIBRARIES ||
       hinter->stack_top >= HINTER_MAX_LIBRARIES) {
        LOGW("Hinter dependency limit reached: %s", name);
        return false;
    }

    hinter->visiting[hinter->visiting_top++] = name;
    bool success = false;

    void *already_loaded = dlopen(name, RTLD_NOW | RTLD_NOLOAD);
    if(already_loaded != NULL) {
        (void)dlclose(already_loaded);
        success = true;
        goto done;
    }

    char path[PATH_MAX];
    if(!lookup_lib(name, path)) {
        LOGW("Hinter lookup failed: %s", name);
        goto done;
    }
    if(!scan_dependencies(path, hinter)) {
        LOGW("Hinter dependency scan failed: %s", path);
        goto done;
    }

    void *handle = dlopen(path, RTLD_NOW | RTLD_GLOBAL);
    if(handle == NULL) {
        LOGW("Hinter load failed for %s: %s", path, dlerror());
        goto done;
    }
    hinter->popstack[hinter->stack_top++] = handle;
    success = true;

done:
    --hinter->visiting_top;
    return success;
}

void hinter_process(hinter_t *hinter, const char *lib) {
    if(hinter == NULL) return;
    hinter->stack_top = 0;
    hinter->visiting_top = 0;
    (void)process_inner(hinter, lib);
}

void hinter_free(hinter_t *hinter) {
    if(hinter == NULL) return;
    while(hinter->stack_top > 0) {
        void *handle = hinter->popstack[--hinter->stack_top];
        hinter->popstack[hinter->stack_top] = NULL;
        if(handle != NULL) (void)dlclose(handle);
    }
    hinter->visiting_top = 0;
}
