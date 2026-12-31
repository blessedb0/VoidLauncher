# VOID-owned one-shot notification after GLFW's first successful EGL presentation.
# Run after apply-glfw-egl-swap-counter.cmake, which provides the profiling
# success gate and the uninstrumented normal-build branch.

set(VOID_GLFW_FIRST_PRESENT_SOURCE "${CMAKE_CURRENT_LIST_DIR}/../glfw/src/egl_context.c")
if(NOT EXISTS "${VOID_GLFW_FIRST_PRESENT_SOURCE}")
    message(FATAL_ERROR "VOID first-presentation hook: pinned GLFW egl_context.c is missing")
endif()

file(READ "${VOID_GLFW_FIRST_PRESENT_SOURCE}" VOID_GLFW_FIRST_PRESENT_CONTENT)
set(VOID_FIRST_PRESENT_HEADER_MARKER "VOID_FIRST_PRESENT_HEADER")
set(VOID_FIRST_PRESENT_PROFILE_MARKER "VOID_FIRST_PRESENT_PROFILE_CALLBACK")
set(VOID_FIRST_PRESENT_NORMAL_MARKER "VOID_FIRST_PRESENT_NORMAL_CALLBACK")

string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_HEADER_MARKER}" VOID_FIRST_PRESENT_HEADER_POSITION)
string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_PROFILE_MARKER}" VOID_FIRST_PRESENT_PROFILE_POSITION)
string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_NORMAL_MARKER}" VOID_FIRST_PRESENT_NORMAL_POSITION)

if(NOT VOID_FIRST_PRESENT_HEADER_POSITION EQUAL -1 OR
   NOT VOID_FIRST_PRESENT_PROFILE_POSITION EQUAL -1 OR
   NOT VOID_FIRST_PRESENT_NORMAL_POSITION EQUAL -1)
    if(VOID_FIRST_PRESENT_HEADER_POSITION EQUAL -1 OR
       VOID_FIRST_PRESENT_PROFILE_POSITION EQUAL -1 OR
       VOID_FIRST_PRESENT_NORMAL_POSITION EQUAL -1)
        message(FATAL_ERROR "VOID first-presentation hook: partial/stale marker set; refusing to modify GLFW source")
    endif()
    message(STATUS "VOID: first successful EGL presentation callback already applied")
else()
    set(VOID_FIRST_PRESENT_PROFILE_ANCHOR
        "if (void_fps_swap_succeeded != 0) { /* VOID_NATIVE_FPS_SUCCESS_GATE */")
    set(VOID_FIRST_PRESENT_NORMAL_ANCHOR [=[#else
    eglSwapBuffers(_glfw.egl.display, window->context.egl.surface);
#endif]=])
    set(VOID_FIRST_PRESENT_INCLUDE_ANCHOR "#include <assert.h>")

    string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_PROFILE_ANCHOR}" VOID_FIRST_PRESENT_PROFILE_POSITION)
    string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_NORMAL_ANCHOR}" VOID_FIRST_PRESENT_NORMAL_POSITION)
    string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_INCLUDE_ANCHOR}" VOID_FIRST_PRESENT_INCLUDE_POSITION)

    if(VOID_FIRST_PRESENT_PROFILE_POSITION EQUAL -1 OR
       VOID_FIRST_PRESENT_NORMAL_POSITION EQUAL -1 OR
       VOID_FIRST_PRESENT_INCLUDE_POSITION EQUAL -1)
        message(FATAL_ERROR "VOID first-presentation hook: expected GLFW EGL swap anchors were not found exactly")
    endif()

    string(REPLACE
        "${VOID_FIRST_PRESENT_INCLUDE_ANCHOR}"
        [=[#include <assert.h>
#include "void_runtime_first_present.h" /* VOID_FIRST_PRESENT_HEADER */]=]
        VOID_GLFW_FIRST_PRESENT_CONTENT
        "${VOID_GLFW_FIRST_PRESENT_CONTENT}")

    string(REPLACE
        "${VOID_FIRST_PRESENT_PROFILE_ANCHOR}"
        [=[if (void_fps_swap_succeeded != 0) { /* VOID_NATIVE_FPS_SUCCESS_GATE */
        void_runtime_first_present_notify(); /* VOID_FIRST_PRESENT_PROFILE_CALLBACK */]=]
        VOID_GLFW_FIRST_PRESENT_CONTENT
        "${VOID_GLFW_FIRST_PRESENT_CONTENT}")

    string(REPLACE
        "${VOID_FIRST_PRESENT_NORMAL_ANCHOR}"
        [=[#else
    if (eglSwapBuffers(_glfw.egl.display, window->context.egl.surface) != 0) {
        void_runtime_first_present_notify(); /* VOID_FIRST_PRESENT_NORMAL_CALLBACK */
    }
#endif]=]
        VOID_GLFW_FIRST_PRESENT_CONTENT
        "${VOID_GLFW_FIRST_PRESENT_CONTENT}")

    string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_HEADER_MARKER}" VOID_FIRST_PRESENT_HEADER_POSITION)
    string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_PROFILE_MARKER}" VOID_FIRST_PRESENT_PROFILE_POSITION)
    string(FIND "${VOID_GLFW_FIRST_PRESENT_CONTENT}" "${VOID_FIRST_PRESENT_NORMAL_MARKER}" VOID_FIRST_PRESENT_NORMAL_POSITION)
    if(VOID_FIRST_PRESENT_HEADER_POSITION EQUAL -1 OR
       VOID_FIRST_PRESENT_PROFILE_POSITION EQUAL -1 OR
       VOID_FIRST_PRESENT_NORMAL_POSITION EQUAL -1)
        message(FATAL_ERROR "VOID first-presentation hook: source anchors changed or replacement was incomplete")
    endif()

    file(WRITE "${VOID_GLFW_FIRST_PRESENT_SOURCE}" "${VOID_GLFW_FIRST_PRESENT_CONTENT}")
    message(STATUS "VOID: first successful EGL swap now notifies the active game session once")
endif()
