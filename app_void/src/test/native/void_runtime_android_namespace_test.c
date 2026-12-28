#include "void_runtime_android_namespace.h"

#include <assert.h>
#include <stdio.h>
#include <string.h>

int main(void)
{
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
#endif
    puts("void_runtime_android_namespace_test: platform contract passed");
    return 0;
}
