#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
MOJOEXEC="$ROOT/mojoexec"
PATCH="$ROOT/app_void/src/main/jni/patches/mojoexec-void-runtime-bridge.patch"

git -C "$ROOT" submodule update --init mojoexec
if [ -n "$(git -C "$MOJOEXEC" status --porcelain)" ]; then
    echo "MojoExec submodule is not clean before patch validation" >&2
    exit 1
fi

echo "Checking VOID runtime bridge patch against the pinned MojoExec source"
git -C "$MOJOEXEC" apply --check --ignore-space-change --ignore-whitespace --unidiff-zero "$PATCH"
git -C "$MOJOEXEC" apply --ignore-space-change --ignore-whitespace --unidiff-zero "$PATCH"
git -C "$MOJOEXEC" diff --check
grep -q "void_runtime_android_namespace_dlopen" "$MOJOEXEC/mojoexec.c"
grep -q "void_runtime_android_namespace_create" "$MOJOEXEC/utils.c"
grep -q "void_runtime_android_namespace_create" "$MOJOEXEC/vulkan_loader.c"
grep -q "linker_ns_dlopen_unique" "$MOJOEXEC/vulkan_loader.c"
grep -q "void_runtime_android_namespace_dlopen_unique" "$MOJOEXEC/vulkan_loader.c"
grep -q '"libvoidlinkerhook.so"' "$MOJOEXEC/vulkan_loader.c"
grep -q '"void_runtime_linkerhook_set_handles"' "$MOJOEXEC/vulkan_loader.c"
grep -q '"libvoidfopenhook.so"' "$MOJOEXEC/vulkan_loader.c"
grep -q '"void_runtime_fopenhook_configure"' "$MOJOEXEC/vulkan_loader.c"
if grep -q 'add_library(linkerhook' "$MOJOEXEC/CMakeLists.txt"; then
    echo "Legacy MojoExec linkerhook target is still enabled" >&2
    exit 1
fi
if grep -q 'add_library(fopenhook' "$MOJOEXEC/CMakeLists.txt"; then
    echo "Legacy MojoExec fopenhook target is still enabled" >&2
    exit 1
fi
grep -q 'add_library(voidlinkerhook' "$ROOT/app_void/src/main/jni/CMakeLists.txt"
grep -q 'add_library(voidfopenhook' "$ROOT/app_void/src/main/jni/CMakeLists.txt"
grep -q '"libvoidvk.so"' "$MOJOEXEC/vulkan_loader.c"
if grep -q '"libvoidvulkan.so"' "$MOJOEXEC/vulkan_loader.c"; then
    echo "Private Vulkan SONAME exceeds the source SONAME length" >&2
    exit 1
fi
SOURCE_SONAME=libvulkan.so
VOID_SONAME=libvoidvk.so
[ "${#SOURCE_SONAME}" -eq "${#VOID_SONAME}" ]

echo "VOID namespace integration applies cleanly and keeps the unique Vulkan SONAME compatibility path explicit."
