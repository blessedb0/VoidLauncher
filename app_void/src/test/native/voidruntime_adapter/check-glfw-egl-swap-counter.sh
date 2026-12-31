#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/../../../../.." && pwd)
PATCH="$ROOT/app_void/src/main/jni/patches/apply-glfw-egl-swap-counter.cmake"
TMP_DIR=$(mktemp -d)
trap 'rm -rf "$TMP_DIR"' EXIT HUP INT TERM

TEST_ROOT="$TMP_DIR/repo"
JNI="$TEST_ROOT/app_void/src/main/jni"
mkdir -p "$JNI/patches" "$TEST_ROOT/glfw/src"
cp "$PATCH" "$JNI/patches/apply-glfw-egl-swap-counter.cmake"
ln -s ../../../../glfw "$JNI/glfw"

cat > "$TEST_ROOT/glfw/src/egl_context.c" <<'C'
#include <assert.h>
#include <stdio.h>
#include <time.h>

typedef int EGLBoolean;
#define EGL_TRUE 1

static int swap_index;
static const EGLBoolean swap_results[] = { EGL_TRUE, 0, EGL_TRUE };
static struct { struct { void *display; } egl; } _glfw;
static struct { struct { struct { void *surface; } egl; } context; } test_window;
#define window (&test_window)

EGLBoolean eglSwapBuffers(void *display, void *surface)
{
    (void) display;
    (void) surface;
    return swap_results[swap_index++];
}

int clock_gettime(clockid_t clock_id, struct timespec *value)
{
    static long long elapsed_ns;
    (void) clock_id;
    elapsed_ns += 2400000000LL;
    value->tv_sec = (time_t) (elapsed_ns / 1000000000LL);
    value->tv_nsec = (long) (elapsed_ns % 1000000000LL);
    return 0;
}

void glfwSwap(void)
{
    eglSwapBuffers(_glfw.egl.display, window->context.egl.surface);
}

int main(void)
{
    glfwSwap();
    glfwSwap();
    glfwSwap();
    return 0;
}
C

echo "Applying production EGL swap patch to a clean fixture"
cmake -P "$JNI/patches/apply-glfw-egl-swap-counter.cmake"
FIRST_HASH=$(sha256sum "$TEST_ROOT/glfw/src/egl_context.c" | cut -d ' ' -f 1)
cmake -P "$JNI/patches/apply-glfw-egl-swap-counter.cmake"
SECOND_HASH=$(sha256sum "$TEST_ROOT/glfw/src/egl_context.c" | cut -d ' ' -f 1)
[ "$FIRST_HASH" = "$SECOND_HASH" ] || {
    echo "EGL swap instrumentation is not idempotent" >&2
    exit 1
}

CC=${CC:-cc}
CFLAGS="-std=c11 -Wall -Wextra -Werror -pedantic -D_POSIX_C_SOURCE=200809L"
"$CC" $CFLAGS "$TEST_ROOT/glfw/src/egl_context.c" -o "$TMP_DIR/no-profiler"
"$TMP_DIR/no-profiler"

"$CC" $CFLAGS -DVOID_ENABLE_FPS_COUNTER=1 "$TEST_ROOT/glfw/src/egl_context.c" -o "$TMP_DIR/profiler"
OUTPUT=$("$TMP_DIR/profiler" 2>&1)
printf '%s\n' "$OUTPUT"
printf '%s\n' "$OUTPUT" | grep -q '\[VOID FPS\] 0.8 EGL swaps/s' || {
    echo "Profiler did not count successful EGL swaps across a 32-bit-long overflow interval" >&2
    exit 1
}

echo "VOID EGL swap instrumentation: idempotency, normal-build and successful-swap tests passed."
