# SDL's pinned CMake export list still names the removed MojoExec target.
# SDL's own shared library remains built and exported; only that stale export
# dependency is removed. Runtime integration is provided by VOID separately.
get_filename_component(VOID_JNI_ROOT "${CMAKE_CURRENT_LIST_DIR}/.." ABSOLUTE)
set(VOID_SDL_BUILD_FILE "${VOID_JNI_ROOT}/sdl/CMakeLists.txt")
file(READ "${VOID_SDL_BUILD_FILE}" VOID_SDL_BUILD)
set(VOID_SDL_BUILD_ORIGINAL "${VOID_SDL_BUILD}")

if(NOT VOID_SDL_BUILD MATCHES "VOID_SDL_ANDROID_EXPORT_BOUNDARY")
    string(REPLACE
        [=[export(TARGETS SDL3-shared mojoexec NAMESPACE "SDL3::" FILE "SDL3sharedTargets.cmake")]=]
        [=[export(TARGETS SDL3-shared NAMESPACE "SDL3::" FILE "SDL3sharedTargets.cmake")
# VOID_SDL_ANDROID_EXPORT_BOUNDARY: MojoExec is not an SDL export dependency.]=]
        VOID_SDL_BUILD
        "${VOID_SDL_BUILD}")
endif()

if(NOT VOID_SDL_BUILD MATCHES "VOID_SDL_ANDROID_EXPORT_BOUNDARY" OR
   VOID_SDL_BUILD MATCHES "export\\(TARGETS SDL3-shared mojoexec")
    message(FATAL_ERROR "VOID SDL build boundary did not remove the stale MojoExec export target")
endif()

if(NOT "${VOID_SDL_BUILD}" STREQUAL "${VOID_SDL_BUILD_ORIGINAL}")
    file(WRITE "${VOID_SDL_BUILD_FILE}" "${VOID_SDL_BUILD}")
endif()
message(STATUS "VOID: SDL3 shared target export is independent from MojoExec")
