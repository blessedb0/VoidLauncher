
cmake_minimum_required(VERSION 3.22.1)

# Initialize the Android toolchain and C/C++ languages before declaring any native
# targets. Declaring voidruntime before project() made CMake treat SHARED as STATIC
# on the Android Gradle invocation, so libvoidruntime.so was never packaged.
project("VoidLauncher" LANGUAGES C CXX)

# Keep per-frame FPS instrumentation out of normal builds. Enable explicitly for profiling.
option(VOID_ENABLE_FPS_COUNTER "Enable native EGL swap-rate logging for profiling" OFF)

# Optimize native hot paths in debug APKs without removing debug symbols.
# This covers GLFW/EGL, SDL and JNI bridge code used while Minecraft is running.
add_compile_options("$<$<CONFIG:Debug>:-O2>") # VOID_DEBUG_NATIVE_OPTIMIZATION

# Will be useful to speedup builds on Github Actions
find_program(CCACHE_PROGRAM ccache NO_CACHE)
if(CCACHE_PROGRAM)
	set(CMAKE_C_COMPILER_LAUNCHER "${CCACHE_PROGRAM}")
	set(CMAKE_CXX_COMPILER_LAUNCHER "${CCACHE_PROGRAM}")
	message(STATUS "Using ccache: ${CCACHE_PROGRAM}")
endif()

# Verify the exact native dependency revisions before applying VOID's source
# integrations. This prevents silently patching an unexpected upstream layout.
function(void_require_submodule_revision submodule_path expected_revision)
    execute_process(
        COMMAND git -C "${CMAKE_CURRENT_LIST_DIR}/${submodule_path}" rev-parse HEAD
        RESULT_VARIABLE revision_result
        OUTPUT_VARIABLE actual_revision
        OUTPUT_STRIP_TRAILING_WHITESPACE
        ERROR_QUIET
    )
    if(NOT revision_result EQUAL 0)
        message(FATAL_ERROR
            "VOID native dependency check: cannot read git revision for '${submodule_path}'. "
            "Initialize repository submodules before configuring CMake.")
    endif()
    if(NOT actual_revision STREQUAL expected_revision)
        message(FATAL_ERROR
            "VOID native dependency check: '${submodule_path}' is at ${actual_revision}, "
            "but this integration was reviewed for ${expected_revision}. "
            "Review and update the native integration before changing this pin.")
    endif()
    message(STATUS "VOID native dependency verified: ${submodule_path} @ ${actual_revision}")
endfunction()

void_require_submodule_revision("glfw" "7a6c6ceb51f20cd0db84dec2914ac1a0237051f6")
void_require_submodule_revision("sdl" "c63845bd49c5a7667d1de0f6134f85ed1ccc8889")

# ------ VOID-owned native runtime and isolated compatibility adapters ------

# VOID-owned CPU affinity bridge. The existing launcher preference controls this;
# the bridge only applies affinity when GLFW makes the EGL context current.
# The VOID runtime owns the loader, namespace, display and Vulkan interfaces.
add_library(voidruntime SHARED
        voidruntime/void_runtime_affinity.c
        voidruntime/void_runtime_gles_client.c
        voidruntime/void_runtime_gles_client_jni.c
        voidruntime/void_runtime_display.c
        voidruntime/void_runtime_display_jni.c
        voidruntime/void_runtime_paths.c
        voidruntime/void_runtime_paths_jni.c
        voidruntime/void_runtime_environment_jni.c
        voidruntime/void_runtime_library_overrides.c
        voidruntime/void_runtime_vulkan_config.c
        voidruntime/void_runtime_vulkan_config_jni.c
        voidruntime/void_runtime_android_namespace.c
        voidruntime/void_runtime_provider.c
        voidruntime/void_runtime_loader_backend.c
        voidruntime/void_glfw_loader_adapter.c
        voidruntime/void_runtime_loader_api.c
        voidruntime/void_runtime_vulkan_loader.c
        voidruntime/void_runtime_logger.c
        voidruntime/void_runtime_first_present_jni.c
        utils.c
)

# VOID runtime emits Android Logcat diagnostics directly.
target_link_libraries(voidruntime PRIVATE log)

get_target_property(VOID_RUNTIME_TARGET_TYPE voidruntime TYPE)
if(NOT VOID_RUNTIME_TARGET_TYPE STREQUAL "SHARED_LIBRARY")
    message(FATAL_ERROR
        "VOID runtime packaging invariant failed: expected SHARED_LIBRARY, got '${VOID_RUNTIME_TARGET_TYPE}'. "
        "Initialize project() before declaring the voidruntime target.")
endif()
message(STATUS "VOID runtime packaging invariant: libvoidruntime.so is a SHARED_LIBRARY target")

# VOID-owned Vulkan and QGL interposition libraries. They are loaded dynamically
# inside the configured Android linker namespace and must not become DT_NEEDED
# dependencies of the launcher process.
add_library(voidlinkerhook SHARED voidruntime/void_runtime_vulkan_hook.c)
target_link_options(voidlinkerhook PRIVATE "-Wl,-z,global")

if(CMAKE_ANDROID_ARCH_ABI STREQUAL "arm64-v8a")
    add_library(voidfopenhook SHARED voidruntime/void_runtime_fopen_hook.c)
    target_link_options(voidfopenhook PRIVATE "-Wl,-z,global")
endif()

# Keep dynamically loaded hook DSOs in the default native build graph.
add_dependencies(voidruntime voidlinkerhook)
if(TARGET voidfopenhook)
    add_dependencies(voidruntime voidfopenhook)
endif()

# No MojoExec target is part of the Android build graph.



# Gradle may configure GLFW once per Android ABI concurrently. All VOID source
# rewrites below target the same checked-out GLFW submodule, so serialize them
# for the full configure process to prevent lost updates between ABI builds.
set(VOID_GLFW_PATCH_LOCK "${CMAKE_CURRENT_LIST_DIR}/.void-glfw-patch.lock")
file(LOCK "${VOID_GLFW_PATCH_LOCK}" GUARD PROCESS TIMEOUT 120 RESULT_VARIABLE VOID_GLFW_LOCK_RESULT)
if(NOT VOID_GLFW_LOCK_RESULT EQUAL 0)
    message(FATAL_ERROR "Timed out acquiring the shared GLFW patch lock: ${VOID_GLFW_LOCK_RESULT}")
endif()

# Give Minecraft's F3 display entry the actual VOID monitor identity.
# The Android backend exposes one synthetic monitor; its name is read by
# GLFW's glfwGetMonitorName(), which Minecraft displays beside the resolution.
set(VOID_GLFW_ANDROID_MONITOR_SOURCE "${CMAKE_CURRENT_LIST_DIR}/glfw/src/android_monitor.c")
file(READ "${VOID_GLFW_ANDROID_MONITOR_SOURCE}" VOID_GLFW_ANDROID_MONITOR_CONTENT)
set(VOID_GLFW_ANDROID_MONITOR_ORIGINAL "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
if(NOT VOID_GLFW_ANDROID_MONITOR_CONTENT MATCHES "VOID_ANDROID_MONITOR_NAME")
    string(REPLACE
        "\"Android SuperNoop 0\""
        "\"Void Laucher\" /* VOID_ANDROID_MONITOR_NAME */"
        VOID_GLFW_ANDROID_MONITOR_CONTENT
        "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
endif()
if(NOT VOID_GLFW_ANDROID_MONITOR_CONTENT MATCHES "VOID_ANDROID_MONITOR_NAME")
    message(FATAL_ERROR "VOID F3 identity fix: failed to set the Android monitor name")
endif()
if(NOT "${VOID_GLFW_ANDROID_MONITOR_CONTENT}" STREQUAL "${VOID_GLFW_ANDROID_MONITOR_ORIGINAL}")
    file(WRITE "${VOID_GLFW_ANDROID_MONITOR_SOURCE}" "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
endif()
message(STATUS "VOID: GLFW Android monitor name set to Void Laucher")


# Move display mode metadata out of MojoExec. GLFW's synthetic Android monitor
# reads this small VOID-owned state block; it is not a graphics setting and
# does not change the requested Minecraft window dimensions.
set(VOID_GLFW_ANDROID_MONITOR_SOURCE "${CMAKE_CURRENT_LIST_DIR}/glfw/src/android_monitor.c")
file(READ "${VOID_GLFW_ANDROID_MONITOR_SOURCE}" VOID_GLFW_ANDROID_MONITOR_CONTENT)
set(VOID_GLFW_ANDROID_MONITOR_ORIGINAL "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
if(NOT VOID_GLFW_ANDROID_MONITOR_CONTENT MATCHES "VOID_DISPLAY_PARAMS_HEADER")
    string(REPLACE
        [=[#include <mojoexec.h>]=]
        [=[#include "void_runtime_display.h" /* VOID_DISPLAY_PARAMS_HEADER */]=]
        VOID_GLFW_ANDROID_MONITOR_CONTENT
        "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
endif()
if(NOT VOID_GLFW_ANDROID_MONITOR_CONTENT MATCHES "VOID_DISPLAY_PARAMS_HEADER")
    message(FATAL_ERROR "VOID display bridge: failed to replace GLFW MojoExec header dependency")
endif()
if(NOT VOID_GLFW_ANDROID_MONITOR_CONTENT MATCHES "VOID_DISPLAY_PARAMS_READ")
    string(REPLACE
        [=[    mode.width = mojoexec_renderspec.disp_width;
    mode.height = mojoexec_renderspec.disp_height;]=]
        [=[    const void_runtime_display_params_t display = void_runtime_get_display_params();
    mode.width = display.width;
    mode.height = display.height; /* VOID_DISPLAY_PARAMS_READ */]=]
        VOID_GLFW_ANDROID_MONITOR_CONTENT
        "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
    string(REPLACE
        "    mode.refreshRate = (int) mojoexec_renderspec.disp_hz;"
        "    mode.refreshRate = (int) display.refresh_rate;"
        VOID_GLFW_ANDROID_MONITOR_CONTENT
        "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
endif()
if(NOT VOID_GLFW_ANDROID_MONITOR_CONTENT MATCHES "VOID_DISPLAY_PARAMS_READ")
    message(FATAL_ERROR "VOID display bridge: failed to migrate GLFW monitor dimensions")
endif()
if(NOT "${VOID_GLFW_ANDROID_MONITOR_CONTENT}" STREQUAL "${VOID_GLFW_ANDROID_MONITOR_ORIGINAL}")
    file(WRITE "${VOID_GLFW_ANDROID_MONITOR_SOURCE}" "${VOID_GLFW_ANDROID_MONITOR_CONTENT}")
endif()
message(STATUS "VOID: GLFW Android monitor metadata now comes from voidruntime")

# ------   GLFW   ------

# LTW uses a translated EGL renderable marker for GLES 3. Keep this rewrite
# idempotent because Gradle configures the shared submodule once per ABI.
set(VOID_GLFW_EGL_SOURCE "${CMAKE_CURRENT_LIST_DIR}/glfw/src/egl_context.c")
file(READ "${VOID_GLFW_EGL_SOURCE}" VOID_GLFW_EGL_CONTENT)
set(VOID_GLFW_EGL_ORIGINAL "${VOID_GLFW_EGL_CONTENT}")
if(NOT VOID_GLFW_EGL_CONTENT MATCHES "VOID_LTW_GLES3_CONFIG")
    string(REPLACE
        "apiBit = EGL_OPENGL_ES2_BIT;"
        "if (ctxconfig->major >= 3) {
            apiBit = EGL_OPENGL_BIT; // LTW-translated GLES 3 config [VOID_LTW_GLES3_CONFIG]
        } else {
            apiBit = EGL_OPENGL_ES2_BIT;
        }"
        VOID_GLFW_EGL_CONTENT
        "${VOID_GLFW_EGL_CONTENT}")
endif()
if(NOT VOID_GLFW_EGL_CONTENT MATCHES "VOID_LTW_GLES3_CONFIG")
    message(FATAL_ERROR "VOID EGL fix: failed to select the LTW GLES 3 EGL config")
endif()
if(NOT "${VOID_GLFW_EGL_CONTENT}" STREQUAL "${VOID_GLFW_EGL_ORIGINAL}")
    file(WRITE "${VOID_GLFW_EGL_SOURCE}" "${VOID_GLFW_EGL_CONTENT}")
endif()
message(STATUS "VOID: GLFW selects LTW's translated GLES 3 renderable marker")

# Apply the testable, idempotent VOID EGL swap instrumentation against pinned GLFW.
include("${CMAKE_CURRENT_LIST_DIR}/patches/apply-glfw-egl-swap-counter.cmake")
include("${CMAKE_CURRENT_LIST_DIR}/patches/apply-glfw-first-present.cmake")

# GLFW normally omits desktop OpenGL context flags for an ES client. LTW's
# context bridge checks the forward-compatible bit before accepting GL 3.0.
# Emit that bit only when the Android backend explicitly marks a forced GLES
# context as forward-compatible; GLES 2 / GL4ES remains unchanged.
set(VOID_GLFW_EGL_CONTEXT_SOURCE "${CMAKE_CURRENT_LIST_DIR}/glfw/src/egl_context.c")
file(READ "${VOID_GLFW_EGL_CONTEXT_SOURCE}" VOID_GLFW_EGL_CONTEXT_CONTENT)
set(VOID_GLFW_EGL_CONTEXT_ORIGINAL "${VOID_GLFW_EGL_CONTEXT_CONTENT}")

# Move optional big-core affinity out of MojoExec and into the VOID bridge.
if(NOT VOID_GLFW_EGL_CONTEXT_CONTENT MATCHES "VOID_RUNTIME_AFFINITY_HEADER")
    string(REPLACE
        [=[#include "mojoexec.h"]=]
        [=[#include "mojoexec.h"
#include "void_runtime_affinity.h" /* VOID_RUNTIME_AFFINITY_HEADER */]=]
        VOID_GLFW_EGL_CONTEXT_CONTENT
        "${VOID_GLFW_EGL_CONTEXT_CONTENT}")
endif()
if(NOT VOID_GLFW_EGL_CONTEXT_CONTENT MATCHES "VOID_RUNTIME_AFFINITY_CALL")
    string(REPLACE
        "mojoexec_make_bigcore_affine();"
        "void_runtime_make_big_core_affine(); /* VOID_RUNTIME_AFFINITY_CALL */"
        VOID_GLFW_EGL_CONTEXT_CONTENT
        "${VOID_GLFW_EGL_CONTEXT_CONTENT}")
endif()
if(NOT VOID_GLFW_EGL_CONTEXT_CONTENT MATCHES "VOID_RUNTIME_AFFINITY_HEADER" OR
   NOT VOID_GLFW_EGL_CONTEXT_CONTENT MATCHES "VOID_RUNTIME_AFFINITY_CALL")
    message(FATAL_ERROR "VOID runtime bridge: failed to redirect GLFW CPU-affinity hook")
endif()
if(NOT VOID_GLFW_EGL_CONTEXT_CONTENT MATCHES "VOID_LTW_GLES_FC_CONTEXT")
    string(REPLACE
        "        if (ctxconfig->client == GLFW_OPENGL_API)"
        "        /* VOID_LTW_GLES_FC_CONTEXT: LTW requires FC for GL 3.0. */\n        if (ctxconfig->client == GLFW_OPENGL_API ||\n            (ctxconfig->client == GLFW_OPENGL_ES_API && ctxconfig->forward))"
        VOID_GLFW_EGL_CONTEXT_CONTENT
        "${VOID_GLFW_EGL_CONTEXT_CONTENT}")
endif()
if(NOT VOID_GLFW_EGL_CONTEXT_CONTENT MATCHES "VOID_LTW_GLES_FC_CONTEXT")
    message(FATAL_ERROR "VOID EGL fix: failed to emit forward-compatible attributes for LTW GLES")
endif()
if(NOT "${VOID_GLFW_EGL_CONTEXT_CONTENT}" STREQUAL "${VOID_GLFW_EGL_CONTEXT_ORIGINAL}")
    file(WRITE "${VOID_GLFW_EGL_CONTEXT_SOURCE}" "${VOID_GLFW_EGL_CONTEXT_CONTENT}")
endif()
message(STATUS "VOID: GLFW passes LTW's GLES 3 forward-compatible context flag")

# Apply a VOID-maintained patch that removes GLFW's dependency on MojoExec
# render-spec fields for GLES context selection. GameRenderer exports these
# process-wide variables before maybeSetupRenderer() is called.
set(VOID_GLFW_GLES_PATCH_FILE "${CMAKE_CURRENT_LIST_DIR}/patches/glfw-gles-env.patch")
execute_process(
    COMMAND git -C "${CMAKE_CURRENT_LIST_DIR}/glfw" apply --reverse --check "${VOID_GLFW_GLES_PATCH_FILE}"
    RESULT_VARIABLE VOID_GLFW_GLES_PATCH_ALREADY_APPLIED
    OUTPUT_QUIET
    ERROR_QUIET
)
if(NOT VOID_GLFW_GLES_PATCH_ALREADY_APPLIED EQUAL 0)
    execute_process(
        COMMAND git -C "${CMAKE_CURRENT_LIST_DIR}/glfw" apply --check "${VOID_GLFW_GLES_PATCH_FILE}"
        RESULT_VARIABLE VOID_GLFW_GLES_PATCH_CHECK
        OUTPUT_QUIET
        ERROR_QUIET
    )
    if(NOT VOID_GLFW_GLES_PATCH_CHECK EQUAL 0)
        message(FATAL_ERROR "VOID GLFW GLES patch does not apply to the pinned Android backend")
    endif()
    execute_process(
        COMMAND git -C "${CMAKE_CURRENT_LIST_DIR}/glfw" apply "${VOID_GLFW_GLES_PATCH_FILE}"
        RESULT_VARIABLE VOID_GLFW_GLES_PATCH_RESULT
    )
    if(NOT VOID_GLFW_GLES_PATCH_RESULT EQUAL 0)
        message(FATAL_ERROR "Failed to apply VOID GLFW GLES context patch")
    endif()
endif()
message(STATUS "VOID: GLFW GLES context selection uses VOID process configuration")



# Connect GLFW to the VOID provider only after all existing GLES adaptations are in place.
include("${CMAKE_CURRENT_LIST_DIR}/patches/apply-glfw-provider-loader.cmake")
include("${CMAKE_CURRENT_LIST_DIR}/patches/apply-glfw-build-boundary.cmake")

# All shared GLFW source transformations are complete before target generation.
file(LOCK "${VOID_GLFW_PATCH_LOCK}" RELEASE)



set(GLFW_BUILD_WAYLAND  OFF CACHE BOOL "" FORCE)
set(GLFW_BUILD_X11      OFF CACHE BOOL "" FORCE)
set(GLFW_BUILD_ANDROID  ON  CACHE BOOL "" FORCE)
set(GLFW_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(GLFW_BUILD_TESTS    OFF CACHE BOOL "" FORCE)
set(GLFW_INSTALL        OFF CACHE BOOL "" FORCE)
set(BUILD_SHARED_LIBS   ON  CACHE BOOL "" FORCE)

add_subdirectory(glfw)
target_include_directories(glfw PRIVATE "${CMAKE_CURRENT_LIST_DIR}/voidruntime")
target_link_libraries(glfw PRIVATE voidruntime)

target_compile_options(glfw PRIVATE -Wno-nullability-completeness)

if(VOID_ENABLE_FPS_COUNTER)
    target_compile_definitions(glfw PRIVATE VOID_ENABLE_FPS_COUNTER=1)
    message(STATUS "VOID: native EGL swap-rate profiling enabled (adds per-frame timing overhead)")
else()
    message(STATUS "VOID: native EGL swap-rate profiling disabled")
endif()

# ------   SDL   ------

set(SDL_SHARED       ON CACHE BOOL "" FORCE)
set(SDL_VIDEO        ON CACHE BOOL "" FORCE)
set(SDL_AUDIO		 ON CACHE BOOL "" FORCE)
set(SDL_STATIC       OFF CACHE BOOL "" FORCE)
set(SDL_CAMERA		 OFF CACHE BOOL "" FORCE)
set(SDL_TESTS		 OFF CACHE BOOL "" FORCE)
set(SDL_EXAMPLES	 OFF CACHE BOOL "" FORCE)
set(SDL3_MAINPROJECT OFF CACHE BOOL "" FORCE)
# Apply VOID-owned Android controller callback integration to pinned upstream SDL.
# The guarded script checks exact anchors and is safe across repeated CMake configure passes.
include("${CMAKE_CURRENT_LIST_DIR}/patches/apply-sdl-android-gamepad.cmake")
include("${CMAKE_CURRENT_LIST_DIR}/patches/apply-sdl-build-boundary.cmake")

add_subdirectory(sdl)

# SDL exports SDL3-shared but not its internal runtime dependencies. Link generated
# library paths to avoid adding undeclared target dependencies to SDL's export set.
target_include_directories(SDL3-shared PRIVATE "${CMAKE_CURRENT_LIST_DIR}/voidruntime")
add_dependencies(SDL3-shared voidruntime)
target_link_libraries(SDL3-shared PRIVATE "$<TARGET_FILE:voidruntime>")
# SDL Android EGL/Vulkan now use the VOID runtime provider directly.

# ----------------------

add_library(mojort SHARED
        jvm_hooks/emui_iterator_fix_hook.c
        jvm_hooks/java_exec_hooks.c
        jvm_hooks/lwjgl_dlopen_hook.c
        jre_launcher/jre_launcher.c
        jre_launcher/native_library_hook.c
        jre_launcher/elf_hinter.c
        jre_launcher/abort_wait.c
        minibridge.c
)

target_include_directories(mojort PRIVATE .)
target_include_directories(mojort PRIVATE "${CMAKE_CURRENT_LIST_DIR}/voidruntime")
target_link_libraries(mojort PRIVATE log voidruntime)

add_library(voidawt SHARED
		awt/awt.c
		awt/awt_window.c
		awt/awt_util.c
		awt/awt_input.c
		awt/awt_clipboard.c
        awt/awt_mapper.c
)

target_link_libraries(voidawt PRIVATE android log)

add_library(awt_headless SHARED 
	awt_xawt/dummy.c
)

add_library(awt_xawt SHARED
        awt_xawt/xawt_fake.c
)
target_link_libraries(awt_xawt PRIVATE awt_headless)