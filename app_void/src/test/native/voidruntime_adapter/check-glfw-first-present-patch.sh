#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
TMP_DIR=$(mktemp -d)
trap 'rm -rf "$TMP_DIR"' EXIT HUP INT TERM

mkdir -p "$TMP_DIR/patches" "$TMP_DIR/glfw/src"
cp "$ROOT/app_void/src/main/jni/patches/apply-glfw-first-present.cmake" "$TMP_DIR/patches/"

cat > "$TMP_DIR/void_runtime_first_present.h" <<'EOF'
#ifndef VOID_RUNTIME_FIRST_PRESENT_H
#define VOID_RUNTIME_FIRST_PRESENT_H
void void_runtime_first_present_notify(void);
#endif
EOF

cat > "$TMP_DIR/glfw/src/egl_context.c" <<'EOF'
#include <assert.h>
#include <stdio.h>
#if defined(VOID_ENABLE_FPS_COUNTER)
#include <stdint.h>
#include <time.h>
#endif

typedef int EGLBoolean;
#define EGL_TRUE 1
typedef struct { struct { void *surface; } egl; } FakeContext;
typedef struct { FakeContext context; } FakeWindow;
static FakeWindow g_window;
static FakeWindow *window = &g_window;
static struct { struct { void *display; } egl; } _glfw;
static EGLBoolean eglSwapBuffers(void *display, void *surface)
{
    (void) display;
    (void) surface;
    return EGL_TRUE;
}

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
            if (void_fps_window_start.tv_sec == 0 &&
                void_fps_window_start.tv_nsec == 0) {
                void_fps_window_start = void_fps_now;
            }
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

CC=${CC:-cc}
CFLAGS="-std=c11 -Wall -Wextra -Werror -pedantic -D_POSIX_C_SOURCE=200809L -I$TMP_DIR"
"$CC" $CFLAGS -c "$SOURCE" -o "$TMP_DIR/normal-build.o"
"$CC" $CFLAGS -DVOID_ENABLE_FPS_COUNTER=1 -c "$SOURCE" -o "$TMP_DIR/profiling-build.o"

echo "VOID first-presentation patch is success-gated, compiles in both modes and is idempotent"
