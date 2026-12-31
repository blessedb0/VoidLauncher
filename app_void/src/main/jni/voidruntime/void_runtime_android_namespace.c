#define _GNU_SOURCE

#include "void_runtime_android_namespace.h"

#include <elf.h>
#include <pthread.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#if defined(__ANDROID__)
#include <android/dlext.h>
#include <dlfcn.h>
#include <stdbool.h>
#include <errno.h>
#include <fcntl.h>
#include <limits.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <sys/syscall.h>
#include <sys/types.h>
#include <unistd.h>
#ifndef PATH_MAX
#define PATH_MAX 4096
#endif
#ifndef MFD_CLOEXEC
#define MFD_CLOEXEC 0x0001U
#endif
#endif

/*
 * Namespace creation is deliberately isolated behind this VOID-owned API.
 * Android does not expose a stable public NDK function for creating arbitrary
 * isolated namespaces, so the implementation resolves the platform linker
 * entry points at runtime and fails closed when they are unavailable.
 *
 * The shared/isolated flags and platform namespace link set preserve the
 * integration contract required by the pinned Android renderer stack. The
 * upstream MojoExec MIT license remains in the repository for its retained
 * compatibility backend.
 */

#if defined(__ANDROID__)
typedef struct android_namespace_t *(*void_android_create_namespace_fn)(
    const char *name,
    const char *library_path,
    const char *default_library_path,
    uint64_t type,
    const char *permitted_path,
    struct android_namespace_t *parent);

typedef bool (*void_android_link_namespaces_fn)(
    struct android_namespace_t *from,
    struct android_namespace_t *to,
    const char *shared_libraries);

static pthread_mutex_t g_namespace_api_mutex = PTHREAD_MUTEX_INITIALIZER;
static void *g_namespace_api_library;
static void_android_create_namespace_fn g_create_namespace;
static void_android_link_namespaces_fn g_link_namespaces;

static void set_error(char *error, size_t capacity, const char *message)
{
    if (error != NULL && capacity != 0)
        (void) snprintf(error, capacity, "%s", message != NULL ? message : "");
}

static int resolve_namespace_api(char *error, size_t capacity)
{
    if (pthread_mutex_lock(&g_namespace_api_mutex) != 0) {
        set_error(error, capacity, "could not lock Android namespace resolver");
        return 0;
    }

    if (g_create_namespace != NULL && g_link_namespaces != NULL) {
        (void) pthread_mutex_unlock(&g_namespace_api_mutex);
        return 1;
    }

    /* Prefer already-exported linker APIs before opening the private helper DSO. */
    void *global_create_symbol = dlsym(RTLD_DEFAULT, "android_create_namespace");
    void *global_link_symbol = dlsym(RTLD_DEFAULT, "android_link_namespaces");
    void_android_create_namespace_fn global_create_fn = NULL;
    void_android_link_namespaces_fn global_link_fn = NULL;
    if (sizeof(global_create_fn) == sizeof(global_create_symbol))
        memcpy(&global_create_fn, &global_create_symbol, sizeof(global_create_fn));
    if (sizeof(global_link_fn) == sizeof(global_link_symbol))
        memcpy(&global_link_fn, &global_link_symbol, sizeof(global_link_fn));
    if (global_create_fn != NULL && global_link_fn != NULL) {
        g_create_namespace = global_create_fn;
        g_link_namespaces = global_link_fn;
        (void) pthread_mutex_unlock(&g_namespace_api_mutex);
        return 1;
    }

    if (g_create_namespace == NULL || g_link_namespaces == NULL) {
        void *library = dlopen("libdl_android.so", RTLD_NOW | RTLD_LOCAL);
        if (library == NULL) {
            const char *diagnostic = dlerror();
            set_error(error, capacity,
                      diagnostic != NULL ? diagnostic : "libdl_android.so is unavailable");
        }

        if (library == NULL) {
            const char *system_path = sizeof(void *) == 8
                ? "/system/lib64/libdl_android.so"
                : "/system/lib/libdl_android.so";
            library = dlopen(system_path, RTLD_NOW | RTLD_LOCAL);
            if (library == NULL) {
                const char *diagnostic = dlerror();
                set_error(error, capacity,
                          diagnostic != NULL ? diagnostic : "Android linker API could not be loaded");
            }
        }

        if (library != NULL) {
            void *create_symbol = dlsym(library, "android_create_namespace");
            void *link_symbol = dlsym(library, "android_link_namespaces");
            void_android_create_namespace_fn create_fn = NULL;
            void_android_link_namespaces_fn link_fn = NULL;
            if (sizeof(create_fn) == sizeof(create_symbol))
                memcpy(&create_fn, &create_symbol, sizeof(create_fn));
            if (sizeof(link_fn) == sizeof(link_symbol))
                memcpy(&link_fn, &link_symbol, sizeof(link_fn));
            if (create_fn == NULL || link_fn == NULL) {
                set_error(error, capacity, "Android linker namespace symbols are unavailable");
                (void) dlclose(library);
            } else {
                g_namespace_api_library = library;
                g_create_namespace = create_fn;
                g_link_namespaces = link_fn;
            }
        }
    }

    const int available = g_create_namespace != NULL && g_link_namespaces != NULL;
    (void) pthread_mutex_unlock(&g_namespace_api_mutex);
    return available;
}
#endif


static void set_elf_error(char *error, size_t capacity, const char *message)
{
    if (error != NULL && capacity != 0)
        (void) snprintf(error, capacity, "%s", message != NULL ? message : "");
}

static int elf_range_valid(size_t image_size, uint64_t offset, uint64_t length)
{
    return offset <= (uint64_t) image_size &&
           length <= (uint64_t) image_size - offset;
}

static int valid_private_soname(const char *name)
{
    if (name == NULL || name[0] == '\0')
        return 0;
    for (const unsigned char *p = (const unsigned char *) name; *p; ++p) {
        if (*p < 0x21 || *p > 0x7e || *p == '/' || *p == '\\')
            return 0;
    }
    return 1;
}

#if defined(ELFCLASS64)
static int patch_elf64_soname(unsigned char *image, size_t image_size,
                              const char *replacement, size_t *out_offset,
                              char *error, size_t error_capacity)
{
    Elf64_Ehdr header;
    if (image_size < sizeof(header)) {
        set_elf_error(error, error_capacity, "ELF64 image is shorter than its header");
        return 0;
    }
    memcpy(&header, image, sizeof(header));
    if (header.e_type != ET_DYN || header.e_phentsize < sizeof(Elf64_Phdr) ||
        header.e_phnum == 0 ||
        !elf_range_valid(image_size, header.e_phoff,
                         (uint64_t) header.e_phentsize * header.e_phnum)) {
        set_elf_error(error, error_capacity, "ELF64 program-header table is invalid");
        return 0;
    }

    uint64_t dynamic_offset = 0, dynamic_size = 0;
    for (uint16_t i = 0; i < header.e_phnum; ++i) {
        Elf64_Phdr phdr;
        memcpy(&phdr, image + header.e_phoff + (uint64_t) i * header.e_phentsize,
               sizeof(phdr));
        if (phdr.p_type == PT_DYNAMIC) {
            dynamic_offset = phdr.p_offset;
            dynamic_size = phdr.p_filesz;
            break;
        }
    }
    if (dynamic_size == 0 ||
        !elf_range_valid(image_size, dynamic_offset, dynamic_size)) {
        set_elf_error(error, error_capacity, "ELF64 dynamic segment is missing or invalid");
        return 0;
    }

    uint64_t string_table_address = 0, string_table_size = 0;
    uint64_t soname_index = UINT64_MAX;
    for (uint64_t offset = 0; offset + sizeof(Elf64_Dyn) <= dynamic_size;
         offset += sizeof(Elf64_Dyn)) {
        Elf64_Dyn entry;
        memcpy(&entry, image + dynamic_offset + offset, sizeof(entry));
        if (entry.d_tag == DT_NULL)
            break;
        if (entry.d_tag == DT_STRTAB)
            string_table_address = entry.d_un.d_ptr;
        else if (entry.d_tag == DT_STRSZ)
            string_table_size = entry.d_un.d_val;
        else if (entry.d_tag == DT_SONAME)
            soname_index = entry.d_un.d_val;
    }
    if (string_table_address == 0 || string_table_size == 0 ||
        soname_index == UINT64_MAX || soname_index >= string_table_size) {
        set_elf_error(error, error_capacity, "ELF64 dynamic string table or SONAME is missing");
        return 0;
    }

    uint64_t string_table_offset = UINT64_MAX;
    for (uint16_t i = 0; i < header.e_phnum; ++i) {
        Elf64_Phdr phdr;
        memcpy(&phdr, image + header.e_phoff + (uint64_t) i * header.e_phentsize,
               sizeof(phdr));
        if (phdr.p_type != PT_LOAD || string_table_address < phdr.p_vaddr ||
            !elf_range_valid(image_size, phdr.p_offset, phdr.p_filesz))
            continue;
        const uint64_t delta = string_table_address - phdr.p_vaddr;
        if (delta <= phdr.p_filesz && string_table_size <= phdr.p_filesz - delta) {
            string_table_offset = phdr.p_offset + delta;
            break;
        }
    }
    if (string_table_offset == UINT64_MAX ||
        !elf_range_valid(image_size, string_table_offset, string_table_size)) {
        set_elf_error(error, error_capacity, "ELF64 string table is outside a loadable segment");
        return 0;
    }

    const uint64_t soname_offset = string_table_offset + soname_index;
    const size_t available = (size_t) (string_table_size - soname_index);
    const char *old_soname = (const char *) image + soname_offset;
    const char *terminator = memchr(old_soname, '\0', available);
    if (terminator == NULL) {
        set_elf_error(error, error_capacity, "ELF64 SONAME is not terminated");
        return 0;
    }
    const size_t old_length = (size_t) (terminator - old_soname);
    const size_t new_length = strlen(replacement);
    if (old_length != new_length) {
        set_elf_error(error, error_capacity,
                      "replacement SONAME must match the original SONAME byte length");
        return 0;
    }

    memcpy(image + soname_offset, replacement, new_length);
    if (out_offset != NULL)
        *out_offset = (size_t) soname_offset;
    return 1;
}
#endif

#if defined(ELFCLASS32)
static int patch_elf32_soname(unsigned char *image, size_t image_size,
                              const char *replacement, size_t *out_offset,
                              char *error, size_t error_capacity)
{
    Elf32_Ehdr header;
    if (image_size < sizeof(header)) {
        set_elf_error(error, error_capacity, "ELF32 image is shorter than its header");
        return 0;
    }
    memcpy(&header, image, sizeof(header));
    if (header.e_type != ET_DYN || header.e_phentsize < sizeof(Elf32_Phdr) ||
        header.e_phnum == 0 ||
        !elf_range_valid(image_size, header.e_phoff,
                         (uint64_t) header.e_phentsize * header.e_phnum)) {
        set_elf_error(error, error_capacity, "ELF32 program-header table is invalid");
        return 0;
    }

    uint64_t dynamic_offset = 0, dynamic_size = 0;
    for (uint16_t i = 0; i < header.e_phnum; ++i) {
        Elf32_Phdr phdr;
        memcpy(&phdr, image + header.e_phoff + (uint64_t) i * header.e_phentsize,
               sizeof(phdr));
        if (phdr.p_type == PT_DYNAMIC) {
            dynamic_offset = phdr.p_offset;
            dynamic_size = phdr.p_filesz;
            break;
        }
    }
    if (dynamic_size == 0 ||
        !elf_range_valid(image_size, dynamic_offset, dynamic_size)) {
        set_elf_error(error, error_capacity, "ELF32 dynamic segment is missing or invalid");
        return 0;
    }

    uint64_t string_table_address = 0, string_table_size = 0;
    uint64_t soname_index = UINT64_MAX;
    for (uint64_t offset = 0; offset + sizeof(Elf32_Dyn) <= dynamic_size;
         offset += sizeof(Elf32_Dyn)) {
        Elf32_Dyn entry;
        memcpy(&entry, image + dynamic_offset + offset, sizeof(entry));
        if (entry.d_tag == DT_NULL)
            break;
        if (entry.d_tag == DT_STRTAB)
            string_table_address = entry.d_un.d_ptr;
        else if (entry.d_tag == DT_STRSZ)
            string_table_size = entry.d_un.d_val;
        else if (entry.d_tag == DT_SONAME)
            soname_index = entry.d_un.d_val;
    }
    if (string_table_address == 0 || string_table_size == 0 ||
        soname_index == UINT64_MAX || soname_index >= string_table_size) {
        set_elf_error(error, error_capacity, "ELF32 dynamic string table or SONAME is missing");
        return 0;
    }

    uint64_t string_table_offset = UINT64_MAX;
    for (uint16_t i = 0; i < header.e_phnum; ++i) {
        Elf32_Phdr phdr;
        memcpy(&phdr, image + header.e_phoff + (uint64_t) i * header.e_phentsize,
               sizeof(phdr));
        if (phdr.p_type != PT_LOAD || string_table_address < phdr.p_vaddr)
            continue;
        const uint64_t delta = string_table_address - phdr.p_vaddr;
        if (delta <= phdr.p_filesz && string_table_size <= phdr.p_filesz - delta) {
            string_table_offset = phdr.p_offset + delta;
            break;
        }
    }
    if (string_table_offset == UINT64_MAX ||
        !elf_range_valid(image_size, string_table_offset, string_table_size)) {
        set_elf_error(error, error_capacity, "ELF32 string table is outside a loadable segment");
        return 0;
    }

    const uint64_t soname_offset = string_table_offset + soname_index;
    const size_t available = (size_t) (string_table_size - soname_index);
    const char *old_soname = (const char *) image + soname_offset;
    const char *terminator = memchr(old_soname, '\0', available);
    if (terminator == NULL) {
        set_elf_error(error, error_capacity, "ELF32 SONAME is not terminated");
        return 0;
    }
    const size_t old_length = (size_t) (terminator - old_soname);
    const size_t new_length = strlen(replacement);
    if (old_length != new_length) {
        set_elf_error(error, error_capacity,
                      "replacement SONAME must match the original SONAME byte length");
        return 0;
    }

    memcpy(image + soname_offset, replacement, new_length);
    if (out_offset != NULL)
        *out_offset = (size_t) soname_offset;
    return 1;
}
#endif

int void_runtime_android_namespace_patch_elf_soname(
    void *image,
    size_t image_size,
    const char *replacement_soname,
    size_t *out_soname_offset,
    char *error,
    size_t error_capacity)
{
    if (out_soname_offset != NULL)
        *out_soname_offset = 0;
    if (image == NULL || image_size < EI_NIDENT ||
        !valid_private_soname(replacement_soname)) {
        set_elf_error(error, error_capacity, "invalid ELF image or replacement SONAME");
        return 0;
    }

    unsigned char *bytes = (unsigned char *) image;
    if (memcmp(bytes, ELFMAG, SELFMAG) != 0 || bytes[EI_DATA] != ELFDATA2LSB) {
        set_elf_error(error, error_capacity, "unsupported ELF magic or byte order");
        return 0;
    }

    if (bytes[EI_CLASS] == ELFCLASS64) {
#if defined(ELFCLASS64)
        return patch_elf64_soname(bytes, image_size, replacement_soname,
                                  out_soname_offset, error, error_capacity);
#else
        set_elf_error(error, error_capacity, "ELF64 image is unsupported by this build");
        return 0;
#endif
    }
    if (bytes[EI_CLASS] == ELFCLASS32) {
#if defined(ELFCLASS32)
        return patch_elf32_soname(bytes, image_size, replacement_soname,
                                  out_soname_offset, error, error_capacity);
#else
        set_elf_error(error, error_capacity, "ELF32 image is unsupported by this build");
        return 0;
#endif
    }
    set_elf_error(error, error_capacity, "unsupported ELF class");
    return 0;
}

#if defined(__ANDROID__)
static int create_unique_module_fd(const char *cache_directory,
                                   char *error, size_t error_capacity)
{
    int fd = -1;
#ifdef __NR_memfd_create
    fd = (int) syscall(__NR_memfd_create, "void-runtime-vulkan", MFD_CLOEXEC);
    if (fd >= 0)
        return fd;
#endif
    if (cache_directory == NULL || cache_directory[0] == '\0') {
        set_error(error, error_capacity,
                  "memfd_create failed and no writable cache directory was supplied");
        return -1;
    }

    char template_path[PATH_MAX];
    const int written = snprintf(template_path, sizeof(template_path),
                                 "%s/void-runtime-vulkan-XXXXXX", cache_directory);
    if (written <= 0 || (size_t) written >= sizeof(template_path)) {
        set_error(error, error_capacity, "Vulkan temporary path exceeds capacity");
        return -1;
    }
    fd = mkstemp(template_path);
    if (fd < 0) {
        set_error(error, error_capacity, "could not create temporary Vulkan loader file");
        return -1;
    }
    (void) unlink(template_path);
    (void) fcntl(fd, F_SETFD, FD_CLOEXEC);
    return fd;
}
#endif

void *void_runtime_android_namespace_dlopen_unique(
    struct android_namespace_t *name_space,
    const char *cache_directory,
    const char *replacement_soname,
    int flags,
    char *error,
    size_t error_capacity)
{
#if defined(__ANDROID__)
    if (name_space == NULL || !valid_private_soname(replacement_soname)) {
        set_error(error, error_capacity, "namespace and valid private SONAME are required");
        return NULL;
    }

    const char *source_path = sizeof(void *) == 8
        ? "/system/lib64/libvulkan.so"
        : "/system/lib/libvulkan.so";
    int source_fd = open(source_path, O_RDONLY | O_CLOEXEC);
    if (source_fd < 0) {
        set_error(error, error_capacity, "could not open the Android system Vulkan loader");
        return NULL;
    }

    struct stat source_stat;
    if (fstat(source_fd, &source_stat) != 0 || source_stat.st_size <= 0 ||
        (uint64_t) source_stat.st_size > (uint64_t) SIZE_MAX) {
        set_error(error, error_capacity, "system Vulkan loader file size is invalid");
        (void) close(source_fd);
        return NULL;
    }
    const size_t image_size = (size_t) source_stat.st_size;

    int module_fd = create_unique_module_fd(cache_directory, error, error_capacity);
    if (module_fd < 0) {
        (void) close(source_fd);
        return NULL;
    }
    if (ftruncate(module_fd, source_stat.st_size) != 0) {
        set_error(error, error_capacity, "could not size temporary Vulkan loader file");
        (void) close(module_fd);
        (void) close(source_fd);
        return NULL;
    }

    void *image = mmap(NULL, image_size, PROT_READ | PROT_WRITE, MAP_SHARED, module_fd, 0);
    if (image == MAP_FAILED) {
        set_error(error, error_capacity, "could not map temporary Vulkan loader file");
        (void) close(module_fd);
        (void) close(source_fd);
        return NULL;
    }

    size_t copied = 0;
    while (copied < image_size) {
        const ssize_t count = pread(source_fd, (char *) image + copied,
                                    image_size - copied, (off_t) copied);
        if (count < 0 && errno == EINTR)
            continue;
        if (count <= 0) {
            set_error(error, error_capacity, "could not copy system Vulkan loader image");
            (void) munmap(image, image_size);
            (void) close(module_fd);
            (void) close(source_fd);
            return NULL;
        }
        copied += (size_t) count;
    }
    (void) close(source_fd);

    if (!void_runtime_android_namespace_patch_elf_soname(
            image, image_size, replacement_soname, NULL, error, error_capacity)) {
        (void) munmap(image, image_size);
        (void) close(module_fd);
        return NULL;
    }
    if (msync(image, image_size, MS_SYNC) != 0) {
        set_error(error, error_capacity, "could not flush private Vulkan loader image");
        (void) munmap(image, image_size);
        (void) close(module_fd);
        return NULL;
    }
    (void) munmap(image, image_size);

    android_dlextinfo extension;
    memset(&extension, 0, sizeof(extension));
    extension.flags = ANDROID_DLEXT_USE_NAMESPACE | ANDROID_DLEXT_USE_LIBRARY_FD;
    extension.library_fd = module_fd;
    extension.library_namespace = name_space;
    /* dlerror() is sticky until read; discard any earlier failure before this load. */
    (void) dlerror();
    void *handle = android_dlopen_ext(replacement_soname, flags, &extension);
    if (handle == NULL) {
        const char *diagnostic = dlerror();
        set_error(error, error_capacity,
                  diagnostic != NULL ? diagnostic : "android_dlopen_ext failed for private Vulkan loader");
    }
    (void) close(module_fd);
    return handle;
#else
    (void) name_space;
    (void) cache_directory;
    (void) replacement_soname;
    (void) flags;
    set_elf_error(error, error_capacity,
                  "unique Android Vulkan loading is unavailable on this platform");
    return NULL;
#endif
}

struct android_namespace_t *void_runtime_android_namespace_create(
    const char *name,
    const char *library_search_path,
    char *error,
    size_t error_capacity)
{
#if defined(__ANDROID__)
    if (name == NULL || name[0] == '\0' ||
        library_search_path == NULL || library_search_path[0] == '\0') {
        set_error(error, error_capacity, "namespace name and library search path are required");
        return NULL;
    }
    if (!resolve_namespace_api(error, error_capacity))
        return NULL;

    const char *default_library_path = sizeof(void *) == 8
        ? "/system/lib64:/vendor/lib64:/system_ext/lib64"
        : "/system/lib:/vendor/lib:/system_ext/lib";
    const char *permitted_path = "/system/:/system_ext/:/data/:/vendor/:/apex/";

    /* TYPE_SHARED | TYPE_ISOLATED; namespace objects live for the process lifetime. */
    struct android_namespace_t *created = g_create_namespace(
        name, library_search_path, default_library_path, 3u,
        permitted_path, NULL);
    if (created == NULL) {
        set_error(error, error_capacity, "android_create_namespace returned null");
        return NULL;
    }

    /* Keep Android's linker and native-loader support libraries reachable. */
    if (!g_link_namespaces(created, NULL, "ld-android.so")) {
        set_error(error, error_capacity, "could not link ld-android.so into isolated namespace");
        return NULL;
    }
    (void) g_link_namespaces(created, NULL, "libnativeloader.so");
    (void) g_link_namespaces(created, NULL, "libnativeloader_lazy.so");
    return created;
#else
    (void) name;
    (void) library_search_path;
    if (error != NULL && error_capacity != 0)
        (void) snprintf(error, error_capacity, "%s",
                        "isolated Android linker namespaces are unavailable on this platform");
    return NULL;
#endif
}

void *void_runtime_android_namespace_dlopen(
    struct android_namespace_t *name_space,
    const char *library_path,
    int flags)
{
#if defined(__ANDROID__)
    if (name_space == NULL || library_path == NULL || library_path[0] == '\0')
        return NULL;

    android_dlextinfo extension;
    memset(&extension, 0, sizeof(extension));
    extension.flags = ANDROID_DLEXT_USE_NAMESPACE;
    extension.library_namespace = name_space;
    /* Ensure a null handle is paired with this call's diagnostic, not stale dlerror state. */
    (void) dlerror();
    return android_dlopen_ext(library_path, flags, &extension);
#else
    (void) name_space;
    (void) library_path;
    (void) flags;
    return NULL;
#endif
}
