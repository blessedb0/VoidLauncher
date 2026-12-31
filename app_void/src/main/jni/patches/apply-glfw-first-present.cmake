# VOID-owned one-shot notification after GLFW's first successful EGL presentation.
# Run after apply-glfw-egl-swap-counter.cmake, which provides the success-gated
# profiling branch and the uninstrumented normal-build branch.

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
    string(REGEX MATCHALL "if \\(void_fps_swap_succeeded == EGL_TRUE\\) \\{ /\\* VOID_NATIVE_FPS_SUCCESS_GATE \\*/" VOID_FIRST_PRESENT_PROFILE_ANCHORS "${VOID_GLFW_FIRST_PRESENT_CONTENT}")
    list(LENGTH VOID_FIRST_PRESENT_PROFILE_ANCHORS VOID_FIRST_PRESENT_PROFILE_ANCHOR_COUNT)
    if(NOT VOID_FIRST_PRESENT_PROFILE_ANCHOR_COUNT EQUAL 1)
        message(FATAL_ERROR "VOID first-presentation hook: expected exactly one profiling success gate")
    endif()

    string(REGEX MATCHALL "#else[\n ]+eglSwapBuffers\\(_glfw\\.egl\\.display, window->context\\.egl\\.surface\\);[\n ]+#endif" VOID_FIRST_PRESENT_NORMAL_ANCHORS "${VOID_GLFW_FIRST_PRESENT_CONTENT}")
    list(LENGTH VOID_FIRST_PRESENT_NORMAL_ANCHORS VOID_FIRST_PRESENT_NORMAL_ANCHOR_COUNT)
    if(NOT VOID_FIRST_PRESENT_NORMAL_ANCHOR_COUNT EQUAL 1)
        message(FATAL_ERROR "VOID first-presentation hook: expected exactly one normal-build EGL swap branch")
    endif()

    string(REGEX MATCHALL "#include \\<assert\\.h\\>" VOID_FIRST_PRESENT_INCLUDE_ANCHORS "${VOID_GLFW_FIRST_PRESENT_CONTENT}")
    list(LENGTH VOID_FIRST_PRESENT_INCLUDE_ANCHORS VOID_FIRST_PRESENT_INCLUDE_COUNT)
    if(NOT VOID_FIRST_PRESENT_INCLUDE_COUNT EQUAL 1)
        message(FATAL_ERROR "VOID first-presentation hook: expected exactly one assert.h include")
    endif()

    string(REPLACE
        "#include <assert.h>"
        [=[#include <assert.h>
#include "void_runtime_first_present.h" /* VOID_FIRST_PRESENT_HEADER */]=]
        VOID_GLFW_FIRST_PRESENT_CONTENT
        "${VOID_GLFW_FIRST_PRESENT_CONTENT}")

    string(REPLACE
        "if (void_fps_swap_succeeded == EGL_TRUE) { /* VOID_NATIVE_FPS_SUCCESS_GATE */"
        [=[if (void_fps_swap_succeeded == EGL_TRUE) { /* VOID_NATIVE_FPS_SUCCESS_GATE */
        void_runtime_first_present_notify(); /* VOID_FIRST_PRESENT_PROFILE_CALLBACK */]=]
        VOID_GLFW_FIRST_PRESENT_CONTENT
        "${VOID_GLFW_FIRST_PRESENT_CONTENT}")

    string(REPLACE
        [=[#else
    eglSwapBuffers(_glfw.egl.display, window->context.egl.surface);
#endif]=]
        [=[#else
    if (eglSwapBuffers(_glfw.egl.display, window->context.egl.surface) == EGL_TRUE) {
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
