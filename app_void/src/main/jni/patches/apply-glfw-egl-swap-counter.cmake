# VOID-owned, idempotent instrumentation for successful EGL buffer swaps.
cmake_policy(SET CMP0007 NEW)
# Included by the Android CMake build and executed directly by native host tests.

set(VOID_GLFW_EGL_SWAP_SOURCE "${CMAKE_CURRENT_LIST_DIR}/../glfw/src/egl_context.c")
if(NOT EXISTS "${VOID_GLFW_EGL_SWAP_SOURCE}")
    message(FATAL_ERROR "VOID EGL swap instrumentation: pinned GLFW egl_context.c is missing")
endif()

file(READ "${VOID_GLFW_EGL_SWAP_SOURCE}" VOID_GLFW_EGL_SWAP_CONTENT)

set(VOID_FPS_COUNTER_MARKER "VOID_NATIVE_FPS_COUNTER")
set(VOID_FPS_SUCCESS_MARKER "VOID_NATIVE_FPS_SUCCESS_GATE")

string(FIND "${VOID_GLFW_EGL_SWAP_CONTENT}" "${VOID_FPS_COUNTER_MARKER}" VOID_FPS_COUNTER_POSITION)
string(FIND "${VOID_GLFW_EGL_SWAP_CONTENT}" "${VOID_FPS_SUCCESS_MARKER}" VOID_FPS_SUCCESS_POSITION)

if(NOT VOID_FPS_COUNTER_POSITION EQUAL -1 OR NOT VOID_FPS_SUCCESS_POSITION EQUAL -1)
    if(VOID_FPS_COUNTER_POSITION EQUAL -1 OR VOID_FPS_SUCCESS_POSITION EQUAL -1)
        message(FATAL_ERROR "VOID EGL swap instrumentation: partial/stale marker set; refusing to modify GLFW source")
    endif()
    message(STATUS "VOID: successful EGL swap instrumentation already applied")
else()
    string(REGEX MATCHALL "#include <assert\\.h>" VOID_FPS_ASSERT_INCLUDES "${VOID_GLFW_EGL_SWAP_CONTENT}")
    list(LENGTH VOID_FPS_ASSERT_INCLUDES VOID_FPS_ASSERT_INCLUDE_COUNT)
    if(NOT VOID_FPS_ASSERT_INCLUDE_COUNT EQUAL 1)
        message(FATAL_ERROR
            "VOID EGL swap instrumentation: expected exactly one '#include <assert.h>', found ${VOID_FPS_ASSERT_INCLUDE_COUNT}")
    endif()

    string(REGEX MATCHALL "eglSwapBuffers\\(_glfw\\.egl\\.display, window->context\\.egl\\.surface\\)" VOID_FPS_SWAP_CALLS "${VOID_GLFW_EGL_SWAP_CONTENT}")
    list(LENGTH VOID_FPS_SWAP_CALLS VOID_FPS_SWAP_CALL_COUNT)
    if(NOT VOID_FPS_SWAP_CALL_COUNT EQUAL 1)
        message(FATAL_ERROR
            "VOID EGL swap instrumentation: expected exactly one GLFW EGL swap call, found ${VOID_FPS_SWAP_CALL_COUNT}")
    endif()

    string(REPLACE
        "#include <assert.h>"
        [=[#include <assert.h>
#if defined(VOID_ENABLE_FPS_COUNTER)
#include <stdint.h>
#include <time.h>
#endif]=]
        VOID_GLFW_EGL_SWAP_CONTENT
        "${VOID_GLFW_EGL_SWAP_CONTENT}")

    string(REPLACE
        "    eglSwapBuffers(_glfw.egl.display, window->context.egl.surface);"
        [=[#if defined(VOID_ENABLE_FPS_COUNTER)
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
            const int64_t void_fps_elapsed_ns =
                ((int64_t) void_fps_now.tv_sec - (int64_t) void_fps_window_start.tv_sec) *
                    INT64_C(1000000000) +
                ((int64_t) void_fps_now.tv_nsec - (int64_t) void_fps_window_start.tv_nsec);
            if (void_fps_elapsed_ns >= 1000000000L) {
                const double void_fps_value =
                    (double) void_fps_frames * 1000000000.0 /
                    (double) void_fps_elapsed_ns;
                fprintf(stderr, "[VOID FPS] %.1f EGL swaps/s\n", void_fps_value);
                void_fps_frames = 0;
                void_fps_window_start = void_fps_now;
            }
        }
    }
    } /* VOID_NATIVE_FPS_SUCCESS_GATE_END */
#endif]=]
        VOID_GLFW_EGL_SWAP_CONTENT
        "${VOID_GLFW_EGL_SWAP_CONTENT}")

    string(FIND "${VOID_GLFW_EGL_SWAP_CONTENT}" "${VOID_FPS_COUNTER_MARKER}" VOID_FPS_COUNTER_POSITION)
    string(FIND "${VOID_GLFW_EGL_SWAP_CONTENT}" "${VOID_FPS_SUCCESS_MARKER}" VOID_FPS_SUCCESS_POSITION)
    if(VOID_FPS_COUNTER_POSITION EQUAL -1 OR VOID_FPS_SUCCESS_POSITION EQUAL -1)
        message(FATAL_ERROR "VOID EGL swap instrumentation: source anchors changed or replacement was incomplete")
    endif()

    file(WRITE "${VOID_GLFW_EGL_SWAP_SOURCE}" "${VOID_GLFW_EGL_SWAP_CONTENT}")
    message(STATUS "VOID: GLFW counts only successful EGL swaps when profiling is enabled")
endif()
