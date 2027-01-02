#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
SDL="$ROOT/sdl"
PATCHES="$ROOT/app_void/src/main/jni/patches"

git -C "$ROOT" submodule update --init sdl

if [ -n "$(git -C "$SDL" status --porcelain)" ]; then
    echo "SDL submodule is not clean before patch validation" >&2
    exit 1
fi

echo "Applying VOID SDL integration to the pinned SDL source"
cmake -P "$PATCHES/apply-sdl-android-gamepad.cmake"
git -C "$SDL" diff --check

grep -q "VOID_EGL_NAMESPACE_POLICY" "$SDL/src/video/SDL_egl.c"
grep -q "void_runtime_egl_uses_isolated_namespace" "$SDL/src/video/SDL_egl.c"
grep -q "void_runtime_loader_open_egl" "$SDL/src/video/SDL_egl.c"
grep -q "VOID_VULKAN_MODE_POLICY" "$SDL/src/video/android/SDL_androidvulkan.c"
grep -q "void_runtime_has_custom_vulkan_driver" "$SDL/src/video/android/SDL_androidvulkan.c"
grep -q "void_runtime_loader_open_vulkan" "$SDL/src/video/android/SDL_androidvulkan.c"
grep -q "void_runtime_vulkan_acquire_handle" "$SDL/src/video/android/SDL_androidvulkan.c"
if grep -q "mojoexec" "$SDL/src/video/android/SDL_androidgl.c"; then
    echo "SDL Android GL affinity still references MojoExec" >&2
    exit 1
fi

if grep -qi "mojoexec" "$SDL/src/video/SDL_egl.c"; then
    echo "SDL EGL backend still references MojoExec" >&2
    exit 1
fi
if grep -qi "mojoexec" "$SDL/src/video/android/SDL_androidvulkan.c"; then
    echo "SDL Vulkan backend still references MojoExec" >&2
    exit 1
fi

echo "VOID SDL EGL and Vulkan backends use VOID providers without MojoExec fallbacks."
