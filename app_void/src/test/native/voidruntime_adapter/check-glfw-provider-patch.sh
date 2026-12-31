#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
GLFW="$ROOT/glfw"
PATCHES="$ROOT/app_void/src/main/jni/patches"

git -C "$ROOT" submodule update --init glfw


if [ -n "$(git -C "$GLFW" status --porcelain)" ]; then
    echo "GLFW submodule is not clean before patch validation" >&2
    exit 1
fi

# Reproduce the small direct CMake edit that precedes the existing GLES-client patch.
python3 - "$GLFW/src/egl_context.c" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
source = path.read_text()
marker = '#include "void_runtime_affinity.h" /* VOID_RUNTIME_AFFINITY_HEADER */\n'
if marker not in source:
    anchor = '#include "mojoexec.h"\n'
    if anchor not in source:
        raise SystemExit("GLFW EGL source no longer has the reviewed MojoExec include anchor")
    source = source.replace(anchor, anchor + marker, 1)
    path.write_text(source)
PY

echo "Applying VOID EGL swap instrumentation (twice to verify idempotency)"
cmake -P "$PATCHES/apply-glfw-egl-swap-counter.cmake"
git -C "$GLFW" diff --check
grep -q "VOID_NATIVE_FPS_COUNTER" "$GLFW/src/egl_context.c"
grep -q "VOID_NATIVE_FPS_SUCCESS_GATE" "$GLFW/src/egl_context.c"
cmake -P "$PATCHES/apply-glfw-egl-swap-counter.cmake"
git -C "$GLFW" diff --check

echo "Checking existing VOID GLES client patch"
git -C "$GLFW" apply --check "$PATCHES/glfw-void-gles-client-loader.patch"
echo "Applying existing VOID GLES client patch"
git -C "$GLFW" apply "$PATCHES/glfw-void-gles-client-loader.patch"

echo "Applying VOID provider integration with the production CMake script"
cmake -P "$PATCHES/apply-glfw-provider-loader.cmake"
git -C "$GLFW" diff --check
grep -q "VOID_PROVIDER_VULKAN_ACQUIRE" "$GLFW/src/android_init.c"
grep -q "VOID_PROVIDER_EGL_RELEASE" "$GLFW/src/egl_context.c"
grep -q "VOID_PROVIDER_EGL_SONAME_PREFIX" "$GLFW/src/egl_context.c"
grep -q "VOID_PROVIDER_VULKAN_RELEASE" "$GLFW/src/vulkan.c"
grep -q "VOID_EGL_COMPAT_FALLBACK_DIAGNOSTIC" "$GLFW/src/android_init.c"
grep -q "VOID_VULKAN_COMPAT_FALLBACK_DIAGNOSTIC" "$GLFW/src/android_init.c"

# The production CMake script is invoked by each ABI configure against one
# shared GLFW worktree. A second invocation must be a strict no-op.
FIRST_PROVIDER_DIFF=$(git -C "$GLFW" diff --binary | sha256sum | cut -d ' ' -f 1)
cmake -P "$PATCHES/apply-glfw-provider-loader.cmake"
git -C "$GLFW" diff --check
SECOND_PROVIDER_DIFF=$(git -C "$GLFW" diff --binary | sha256sum | cut -d ' ' -f 1)
[ "$FIRST_PROVIDER_DIFF" = "$SECOND_PROVIDER_DIFF" ] || {
    echo "GLFW provider integration is not idempotent" >&2
    exit 1
}

echo "VOID GLFW provider patch applies cleanly and is idempotent after the existing GLES integration."
