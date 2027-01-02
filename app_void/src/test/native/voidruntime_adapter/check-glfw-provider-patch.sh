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

echo "Applying VOID GLES environment patch against pinned GLFW"
git -C "$GLFW" apply --check "$PATCHES/glfw-gles-env.patch"
git -C "$GLFW" apply "$PATCHES/glfw-gles-env.patch"

# Reproduce the direct CMake edits that precede the provider integration.
python3 - "$GLFW/src/egl_context.c" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
source = path.read_text()
changed = False
marker = '#include "void_runtime_affinity.h" /* VOID_RUNTIME_AFFINITY_HEADER */\n'
if marker not in source:
    anchor = '#include "mojoexec.h"\n'
    if anchor not in source:
        raise SystemExit("GLFW EGL source no longer has the reviewed MojoExec include anchor")
    source = source.replace(anchor, anchor + marker, 1)
    changed = True

legacy_affinity = 'mojoexec_make_bigcore_affine();'
void_affinity = 'void_runtime_make_big_core_affine(); /* VOID_RUNTIME_AFFINITY_CALL */'
if legacy_affinity in source:
    source = source.replace(legacy_affinity, void_affinity, 1)
    changed = True
elif void_affinity not in source:
    raise SystemExit("GLFW EGL source no longer has the reviewed affinity call anchor")

if changed:
    path.write_text(source)
PY

echo "Applying VOID EGL swap instrumentation (twice to verify idempotency)"
cmake -P "$PATCHES/apply-glfw-egl-swap-counter.cmake"
git -C "$GLFW" diff --check
grep -q "VOID_NATIVE_FPS_COUNTER" "$GLFW/src/egl_context.c"
grep -q "VOID_NATIVE_FPS_SUCCESS_GATE" "$GLFW/src/egl_context.c"
cmake -P "$PATCHES/apply-glfw-egl-swap-counter.cmake"
git -C "$GLFW" diff --check

echo "Applying VOID provider integration with the production CMake script"
cmake -P "$PATCHES/apply-glfw-provider-loader.cmake"
git -C "$GLFW" diff --check
grep -q "VOID_PROVIDER_VULKAN_ACQUIRE" "$GLFW/src/android_init.c"
grep -q "VOID_PROVIDER_EGL_RELEASE" "$GLFW/src/egl_context.c"
grep -q "VOID_PROVIDER_EGL_SONAME_PREFIX" "$GLFW/src/egl_context.c"
grep -q "VOID_PROVIDER_LEGACY_HEADER_REMOVED" "$GLFW/src/egl_context.c"
if grep -in "mojoexec" "$GLFW/src/egl_context.c"; then
    echo "GLFW EGL context still depends on MojoExec after VOID provider migration" >&2
    exit 1
fi
if grep -in "mojoexec" "$GLFW/src/android_window.c" "$GLFW/src/vulkan.c"; then
    echo "GLFW Android window/Vulkan source retains an unexpected MojoExec dependency" >&2
    exit 1
fi
grep -q "VOID_PROVIDER_VULKAN_RELEASE" "$GLFW/src/vulkan.c"
if grep -in "mojoexec" "$GLFW/src/android_init.c"; then
    echo "GLFW Android initialization still references MojoExec" >&2
    exit 1
fi

if grep -in "mojoexec" "$GLFW/src/egl_context.c" "$GLFW/src/vulkan.c"; then
    echo "GLFW graphics backends still reference MojoExec" >&2
    exit 1
fi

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
