# Remove the pinned GLFW Android backend final MojoExec target edge.
# Preserve GLFW Android and platform links; VOID runtime supplies loader symbols.
get_filename_component(VOID_JNI_ROOT "${CMAKE_CURRENT_LIST_DIR}/.." ABSOLUTE)
set(VOID_GLFW_BUILD_FILE "${VOID_JNI_ROOT}/glfw/src/CMakeLists.txt")
file(READ "${VOID_GLFW_BUILD_FILE}" VOID_GLFW_BUILD)
set(VOID_GLFW_BUILD_ORIGINAL "${VOID_GLFW_BUILD}")

if(NOT VOID_GLFW_BUILD MATCHES "VOID_GLFW_ANDROID_BUILD_BOUNDARY")
    string(REPLACE
        [=[if (GLFW_BUILD_ANDROID)
    if (NOT TARGET mojoexec)
        message(FATAL_ERROR "MojoExec is a required dependency! Make sure you have added it beforeincluding this")
    endif ()
    target_link_libraries(glfw PRIVATE android log mojoexec)
endif ()]=]
        [=[if (GLFW_BUILD_ANDROID)
    target_link_libraries(glfw PRIVATE android log)
endif ()
# VOID_GLFW_ANDROID_BUILD_BOUNDARY: loader symbols are supplied by voidruntime.]=]
        VOID_GLFW_BUILD
        "${VOID_GLFW_BUILD}")
endif()

if(NOT VOID_GLFW_BUILD MATCHES "VOID_GLFW_ANDROID_BUILD_BOUNDARY" OR
   VOID_GLFW_BUILD MATCHES "target_link_libraries\\(glfw PRIVATE android log mojoexec\\)" OR
   VOID_GLFW_BUILD MATCHES "MojoExec is a required dependency")
    message(FATAL_ERROR "VOID GLFW build boundary did not remove the pinned MojoExec target requirement")
endif()

if(NOT "${VOID_GLFW_BUILD}" STREQUAL "${VOID_GLFW_BUILD_ORIGINAL}")
    file(WRITE "${VOID_GLFW_BUILD_FILE}" "${VOID_GLFW_BUILD}")
endif()
message(STATUS "VOID: GLFW Android backend links platform libraries; runtime loader is provided by voidruntime")
