#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
TMP_DIR=$(mktemp -d)
trap 'rm -rf "$TMP_DIR"' EXIT HUP INT TERM

mkdir -p "$TMP_DIR/patches" "$TMP_DIR/glfw/src"
cp "$ROOT/app_void/src/main/jni/patches/apply-glfw-first-present.cmake" "$TMP_DIR/patches/"

cat > "$TMP_DIR/glfw/src/egl_context.c" <<'EOF'
#include <assert.h>
#if defined(VOID_ENABLE_FPS_COUNTER)
#include <stdint.h>
#include <time.h>
#endif

void swapBuffersEGL(void)
{
#if defined(VOID_ENABLE_FPS_COUNTER)
    const EGLBoolean void_fps_swap_succeeded =
        eglSwapBuffers(_glfw.egl.display, window->context.egl.surface);
    if (void_fps_swap_succeeded == EGL_TRUE) { /* VOID_NATIVE_FPS_SUCCESS_GATE */
#else
    eglSwapBuffers(_glfw.egl.display, window->context.egl.surface);
#endif
#if defined(VOID_ENABLE_FPS_COUNTER)
    /* VOID_NATIVE_FPS_COUNTER: profiling-only; no per-frame clock call in normal builds. */
    {
        static struct timespec void_fps_window_start = {0, 0};
        static unsigned long void_fps_frames = 0;
        struct timespec void_fps_now;
        if (clock_gettime(CLOCK_MONOTONIC, &void_fps_now) == 0) {
            ++void_fps_frames;
        }
    }
    } /* VOID_NATIVE_FPS_SUCCESS_GATE_END */
#endif
}
EOF

cmake -P "$TMP_DIR/patches/apply-glfw-first-present.cmake"
SOURCE="$TMP_DIR/glfw/src/egl_context.c"
test "$(grep -c 'VOID_FIRST_PRESENT_HEADER' "$SOURCE")" -eq 1
test "$(grep -c 'VOID_FIRST_PRESENT_PROFILE_CALLBACK' "$SOURCE")" -eq 1
test "$(grep -c 'VOID_FIRST_PRESENT_NORMAL_CALLBACK' "$SOURCE")" -eq 1
test "$(grep -c 'void_runtime_first_present_notify();' "$SOURCE")" -eq 2

FIRST_HASH=$(sha256sum "$SOURCE" | awk '{print $1}')
cmake -P "$TMP_DIR/patches/apply-glfw-first-present.cmake"
SECOND_HASH=$(sha256sum "$SOURCE" | awk '{print $1}')
test "$FIRST_HASH" = "$SECOND_HASH"

echo "VOID first-presentation patch is success-gated and idempotent"
