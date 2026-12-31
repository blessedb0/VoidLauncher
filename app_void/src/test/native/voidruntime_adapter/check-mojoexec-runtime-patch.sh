#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
MOJOEXEC="$ROOT/mojoexec"
PATCH="$ROOT/app_void/src/main/jni/patches/mojoexec-void-runtime-bridge.patch"
MMAP_PATCH="$ROOT/app_void/src/main/jni/patches/mojoexec-nsbypass-mmap.patch"

git -C "$ROOT" submodule update --init mojoexec
if [ -n "$(git -C "$MOJOEXEC" status --porcelain)" ]; then
    echo "MojoExec submodule is not clean before patch validation" >&2
    exit 1
fi

echo "Checking VOID runtime bridge patch against the pinned MojoExec source"
if ! git -C "$MOJOEXEC" apply --check --ignore-space-change --ignore-whitespace --unidiff-zero "$PATCH"; then
    echo "VOID MojoExec patch does not apply to the pinned source revision" >&2
    exit 1
fi
if ! git -C "$MOJOEXEC" apply --ignore-space-change --ignore-whitespace --unidiff-zero "$PATCH"; then
    echo "Failed to apply VOID MojoExec patch" >&2
    exit 1
fi
echo "Checking and applying the isolated mmap failure correction"
if ! git -C "$MOJOEXEC" apply --check "$MMAP_PATCH"; then
    echo "VOID nsbypass MAP_FAILED patch does not apply to the pinned source" >&2
    exit 1
fi
if ! git -C "$MOJOEXEC" apply "$MMAP_PATCH"; then
    echo "Failed to apply VOID nsbypass MAP_FAILED patch" >&2
    exit 1
fi
if ! grep -q "target == MAP_FAILED" "$MOJOEXEC/driver_helper/nsbypass.c"; then
    echo "MAP_FAILED guard missing from patched nsbypass.c" >&2
    exit 1
fi

if ! git -C "$MOJOEXEC" diff --check; then
    echo "VOID MojoExec patch introduces whitespace errors" >&2
    exit 1
fi

require_contains() {
    file=$1
    pattern=$2
    if ! grep -q "$pattern" "$file"; then
        echo "Expected marker not found in $file: $pattern" >&2
        exit 1
    fi
}

require_contains "$MOJOEXEC/mojoexec.c" "void_runtime_android_namespace_dlopen"
require_contains "$MOJOEXEC/mojoexec.c" "native_egl_path == NULL"
require_contains "$MOJOEXEC/utils.c" "void_runtime_android_namespace_create"
require_contains "$MOJOEXEC/vulkan_loader.c" "void_runtime_android_namespace_create"
require_contains "$MOJOEXEC/vulkan_loader.c" "linker_ns_dlopen_unique"
require_contains "$MOJOEXEC/vulkan_loader.c" "void_runtime_android_namespace_dlopen_unique"
require_contains "$MOJOEXEC/vulkan_loader.c" '"libvoidlinkerhook.so"'
require_contains "$MOJOEXEC/vulkan_loader.c" '"void_runtime_linkerhook_set_handles"'
require_contains "$MOJOEXEC/vulkan_loader.c" "libvoidfopenhook.so"
require_contains "$MOJOEXEC/vulkan_loader.c" '"void_runtime_fopenhook_configure"'
if grep -q 'add_library(linkerhook' "$MOJOEXEC/CMakeLists.txt"; then
    echo "Legacy MojoExec linkerhook target is still enabled" >&2
    exit 1
fi
if grep -q 'add_library(fopenhook' "$MOJOEXEC/CMakeLists.txt"; then
    echo "Legacy MojoExec fopenhook target is still enabled" >&2
    exit 1
fi
require_contains "$ROOT/app_void/src/main/jni/CMakeLists.txt" 'add_library(voidlinkerhook'
require_contains "$ROOT/app_void/src/main/jni/CMakeLists.txt" 'add_library(voidfopenhook'
require_contains "$MOJOEXEC/vulkan_loader.c" '"libvoidvk.so"'
if grep -q '"libvoidvulkan.so"' "$MOJOEXEC/vulkan_loader.c"; then
    echo "Private Vulkan SONAME exceeds the source SONAME length" >&2
    exit 1
fi
SOURCE_SONAME=libvulkan.so
VOID_SONAME=libvoidvk.so
[ "${#SOURCE_SONAME}" -eq "${#VOID_SONAME}" ]

echo "VOID namespace integration applies cleanly and keeps the unique Vulkan SONAME compatibility path explicit."
