#include <assert.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "void_runtime_library_overrides.h"

static void expect_path(const char *requested, const char *expected) {
    char *resolved = void_runtime_resolve_library_override(requested);
    assert(resolved != NULL);
    assert(strcmp(resolved, expected) == 0);
    free(resolved);
}

int main(void) {
    assert(void_runtime_resolve_library_override("libmissing.so") == NULL);
    assert(!void_runtime_set_library_overrides(NULL, "libfoo.so"));
    assert(!void_runtime_set_library_overrides("/tmp/void", NULL));

    assert(void_runtime_set_library_overrides(
            "/tmp/void-native-a", "libfoo.so,libbar.so;libbaz.so"));
    expect_path("libfoo.so", "/tmp/void-native-a/libfoo.so");
    expect_path("/system/lib64/libbar.so", "/tmp/void-native-a/libbar.so");
    expect_path("libbaz.so", "/tmp/void-native-a/libbaz.so");

    assert(void_runtime_resolve_library_override("libfoo.so.backup") == NULL);
    assert(void_runtime_resolve_library_override("libfoobar.so") == NULL);
    assert(void_runtime_resolve_library_override("libmissing.so") == NULL);

    assert(void_runtime_set_library_overrides(
            "/tmp/void-native-b", "libfoo.so"));
    expect_path("libfoo.so", "/tmp/void-native-b/libfoo.so");
    assert(void_runtime_resolve_library_override("libbar.so") == NULL);

    assert(void_runtime_set_library_overrides("/tmp/void-native-empty", ""));
    assert(void_runtime_resolve_library_override("libfoo.so") == NULL);

    puts("VOID native library override tests passed");
    return 0;
}
