#pragma once

#include <stdbool.h>

/*
 * Stores and resolves optional native-library overrides owned by VOID.
 * Returned paths are heap allocations and must be released with free().
 */
bool void_runtime_set_library_overrides(const char *directory, const char *libraries);
char *void_runtime_resolve_library_override(const char *requested_name);
