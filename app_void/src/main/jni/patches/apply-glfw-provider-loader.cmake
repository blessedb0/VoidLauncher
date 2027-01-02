# VOID-owned EGL/Vulkan loader integration for the pinned GLFW source.
# This script is included by the Android CMake build after existing GLES adaptations.
get_filename_component(VOID_JNI_ROOT "${CMAKE_CURRENT_LIST_DIR}/.." ABSOLUTE)
set(VOID_GLFW_SOURCE_DIR "${VOID_JNI_ROOT}/glfw/src")

set(VOID_ANDROID_INIT_FILE "${VOID_GLFW_SOURCE_DIR}/android_init.c")
file(READ "${VOID_ANDROID_INIT_FILE}" VOID_ANDROID_INIT)
set(VOID_ANDROID_INIT_ORIGINAL "${VOID_ANDROID_INIT}")
if(NOT VOID_ANDROID_INIT MATCHES "VOID_PROVIDER_ADAPTER_HEADER")
    string(REPLACE
        [=[#include <mojoexec.h>]=]
        [=[#include <mojoexec.h>
#include <stdbool.h>
#include "void_glfw_loader_adapter.h" /* VOID_PROVIDER_ADAPTER_HEADER */]=]
        VOID_ANDROID_INIT
        "${VOID_ANDROID_INIT}")
endif()
# The VOID bridge replaces both MojoExec acquisition call sites; remove its header too.
string(REPLACE [=[#include <mojoexec.h>]=] [=[/* VOID_PROVIDER_LEGACY_HEADER_REMOVED */]=]
       VOID_ANDROID_INIT "${VOID_ANDROID_INIT}")
if(NOT VOID_ANDROID_INIT MATCHES "initializeVoidGraphicsLoader")
    file(READ "${CMAKE_CURRENT_LIST_DIR}/void_glfw_android_loader_bridge.inc" VOID_ANDROID_BRIDGE)
    string(REPLACE
        [=[//////////////////////////////////////////////////////////////////////////
//////                       GLFW platform API                      //////
//////////////////////////////////////////////////////////////////////////]=]
        "${VOID_ANDROID_BRIDGE}
//////////////////////////////////////////////////////////////////////////
//////                       GLFW platform API                      //////
//////////////////////////////////////////////////////////////////////////"
        VOID_ANDROID_INIT
        "${VOID_ANDROID_INIT}")
endif()
string(REPLACE
    [=[return mojoexec_acq_vulkan_handle();]=]
    [=[return void_glfw_acquire_vulkan_handle(); /* VOID_PROVIDER_VULKAN_ACQUIRE */]=]
    VOID_ANDROID_INIT
    "${VOID_ANDROID_INIT}")
string(REPLACE
    [=[return mojoexec_acq_egl_handle();]=]
    [=[return void_glfw_acquire_egl_handle(); /* VOID_PROVIDER_EGL_ACQUIRE */]=]
    VOID_ANDROID_INIT
    "${VOID_ANDROID_INIT}")

if(VOID_ANDROID_INIT MATCHES "mojoexec")
    message(FATAL_ERROR "VOID provider: unexpected MojoExec reference remains in GLFW Android init source")
endif()

string(REPLACE
    [=[    _glfwPollMonitorsAndroid();
    android_notify_init();
    return android_init_window();]=]
    [=[    _glfwPollMonitorsAndroid();
    android_notify_init();
    if (!initializeVoidGraphicsLoader())
        return GLFW_FALSE;
    if (!android_init_window()) {
        terminateVoidGraphicsLoader();
        return GLFW_FALSE;
    }
    return GLFW_TRUE; /* VOID_PROVIDER_ANDROID_INIT */]=]
    VOID_ANDROID_INIT
    "${VOID_ANDROID_INIT}")
string(REPLACE
    [=[    _glfwTerminateEGL();
}]=]
    [=[    _glfwTerminateEGL();
    terminateVoidGraphicsLoader(); /* VOID_PROVIDER_ANDROID_TERMINATE */
}]=]
    VOID_ANDROID_INIT
    "${VOID_ANDROID_INIT}")
set(VOID_ANDROID_MARKERS_OK TRUE)
foreach(VOID_MARKER IN ITEMS
        "VOID_PROVIDER_ADAPTER_HEADER"
        "VOID_PROVIDER_LEGACY_HEADER_REMOVED"
        "initializeVoidGraphicsLoader"
        "VOID_PROVIDER_VULKAN_ACQUIRE"
        "VOID_PROVIDER_EGL_ACQUIRE"
        "VOID_PROVIDER_ANDROID_INIT"
        "VOID_PROVIDER_ANDROID_TERMINATE")
    if(NOT VOID_ANDROID_INIT MATCHES "${VOID_MARKER}")
        message(STATUS "VOID provider missing Android marker: ${VOID_MARKER}")
        set(VOID_ANDROID_MARKERS_OK FALSE)
    endif()
endforeach()
if(NOT VOID_ANDROID_MARKERS_OK)
    message(FATAL_ERROR "VOID provider: Android GLFW loader integration failed to match pinned source")
endif()
if(NOT "${VOID_ANDROID_INIT}" STREQUAL "${VOID_ANDROID_INIT_ORIGINAL}")
    file(WRITE "${VOID_ANDROID_INIT_FILE}" "${VOID_ANDROID_INIT}")
endif()

set(VOID_EGL_CONTEXT_FILE "${VOID_GLFW_SOURCE_DIR}/egl_context.c")
file(READ "${VOID_EGL_CONTEXT_FILE}" VOID_EGL_CONTEXT)
set(VOID_EGL_CONTEXT_ORIGINAL "${VOID_EGL_CONTEXT}")
if(NOT VOID_EGL_CONTEXT MATCHES "VOID_PROVIDER_GLES_CLIENT_HEADER")
    string(REPLACE
        [=[#include "mojoexec.h"]=]
        [=[#include "mojoexec.h"
#include "void_runtime_gles_client.h" /* VOID_PROVIDER_GLES_CLIENT_HEADER */]=]
        VOID_EGL_CONTEXT
        "${VOID_EGL_CONTEXT}")
endif()
string(REPLACE
    [=[window->context.egl.client = mojoexec_acq_egl_handle();]=]
    [=[window->context.egl.client = void_runtime_acquire_gles_client_handle(); /* VOID_PROVIDER_GLES_CLIENT_ACQUIRE */]=]
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
string(REPLACE
    [=[        // As a last resort try getting client handle from MojoExec
        // It might appear as a real client library]=]
    [=[        // As a last resort retry the VOID-selected GLES client.
        // The renderer may expose a separate client DSO.]=]
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
string(REPLACE
    [=[            fprintf(stderr, "acquired client handle through mojoexec : %p\n", window->context.egl.client);]=]
    [=[            fprintf(stderr, "acquired client handle through VOID runtime: %p\n", window->context.egl.client);]=]
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
string(REPLACE
    [=[#include "mojoexec.h"]=]
    [=[/* VOID_PROVIDER_LEGACY_HEADER_REMOVED */]=]
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
string(REPLACE
    "MojoExec"
    "VOID runtime"
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
string(REPLACE
    "mojoexec"
    "voidruntime"
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
string(REGEX REPLACE
    "[Mm][Oo][Jj][Oo][Ee][Xx][Ee][Cc]"
    "VOID runtime"
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
if(NOT VOID_EGL_CONTEXT MATCHES "VOID_PROVIDER_RELEASE_EGL_DECL")
    string(REPLACE
        [=[#include "void_runtime_gles_client.h"]=]
        [=[#include "void_runtime_gles_client.h"
extern void _glfwReleaseEglAndroid(void* module); /* VOID_PROVIDER_RELEASE_EGL_DECL */]=]
        VOID_EGL_CONTEXT
        "${VOID_EGL_CONTEXT}")
endif()
string(REPLACE
    [=[#if defined(__ANDROID__)
    _glfw.egl.handle = _glfwLoadEglAndroid();
    i = 0;
    if(!_glfw.egl.handle)
#endif
        for (i = 0; sonames[i]; i++) {
            _glfw.egl.handle = _glfwPlatformLoadModule(sonames[i]);
            if (_glfw.egl.handle)
                break;
        }]=]
    [=[#if defined(__ANDROID__)
    /* VOID_PROVIDER_EGL_SONAME_PREFIX: loadEGL reads sonames[i] after this block. */
    i = 0;
    _glfw.egl.handle = _glfwLoadEglAndroid();
    if (!_glfw.egl.handle)
        return GLFW_FALSE; /* VOID_PROVIDER_EGL_NO_FALLBACK */
#else
    for (i = 0; sonames[i]; i++) {
        _glfw.egl.handle = _glfwPlatformLoadModule(sonames[i]);
        if (_glfw.egl.handle)
            break;
    }
#endif]=]
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
if(NOT VOID_EGL_CONTEXT MATCHES "VOID_PROVIDER_EGL_RELEASE")
string(REPLACE
    [=[        _glfwPlatformFreeModule(_glfw.egl.handle);
        _glfw.egl.handle = NULL;]=]
    [=[#if defined(__ANDROID__)
        if (_glfw.egl.handle)
            _glfwReleaseEglAndroid(_glfw.egl.handle); /* VOID_PROVIDER_EGL_RELEASE */
#else
        _glfwPlatformFreeModule(_glfw.egl.handle);
#endif
        _glfw.egl.handle = NULL;]=]
    VOID_EGL_CONTEXT
    "${VOID_EGL_CONTEXT}")
endif()
set(VOID_EGL_MARKERS_OK TRUE)
foreach(VOID_MARKER IN ITEMS
        "VOID_PROVIDER_GLES_CLIENT_HEADER"
        "VOID_PROVIDER_GLES_CLIENT_ACQUIRE"
        "VOID_PROVIDER_LEGACY_HEADER_REMOVED"
        "VOID_PROVIDER_RELEASE_EGL_DECL"
        "VOID_PROVIDER_EGL_RELEASE"
        "VOID_PROVIDER_EGL_NO_FALLBACK"
        "VOID_PROVIDER_EGL_SONAME_PREFIX")
    if(NOT VOID_EGL_CONTEXT MATCHES "${VOID_MARKER}")
        message(STATUS "VOID provider missing EGL marker: ${VOID_MARKER}")
        set(VOID_EGL_MARKERS_OK FALSE)
    endif()
endforeach()
if(NOT VOID_EGL_MARKERS_OK)
    message(FATAL_ERROR "VOID provider: EGL loader integration failed to match pinned source")
endif()
if(VOID_EGL_CONTEXT MATCHES "mojoexec")
    message(FATAL_ERROR "VOID provider: unexpected MojoExec reference remains in GLFW EGL context source")
endif()
if(NOT "${VOID_EGL_CONTEXT}" STREQUAL "${VOID_EGL_CONTEXT_ORIGINAL}")
    file(WRITE "${VOID_EGL_CONTEXT_FILE}" "${VOID_EGL_CONTEXT}")
endif()

set(VOID_VULKAN_FILE "${VOID_GLFW_SOURCE_DIR}/vulkan.c")
file(READ "${VOID_VULKAN_FILE}" VOID_VULKAN)
set(VOID_VULKAN_ORIGINAL "${VOID_VULKAN}")
if(NOT VOID_VULKAN MATCHES "VOID_PROVIDER_RELEASE_VULKAN_DECL")
    string(REPLACE
        [=[#include "internal.h"]=]
        [=[#include "internal.h"
#if defined(__ANDROID__)
#include "void_runtime_vulkan_config.h"
extern void _glfwReleaseVulkanDriverAndroid(void* module); /* VOID_PROVIDER_RELEASE_VULKAN_DECL */
#endif]=]
        VOID_VULKAN
        "${VOID_VULKAN}")
endif()
string(REPLACE
    [=[#elif defined(__ANDROID__)
        // Use the custom Vulkan loader
        _glfw.vk.handle = _glfwLoadVulkanDriverAndroid();
        if(_glfw.vk.handle == NULL)
            _glfw.vk.handle = _glfwPlatformLoadModule("libvulkan.so");]=]
    [=[#elif defined(__ANDROID__)
        _glfw.vk.handle = _glfwLoadVulkanDriverAndroid();
        if (_glfw.vk.handle == NULL)
            return GLFW_FALSE; /* VOID_PROVIDER_VULKAN_NO_FALLBACK */]=]
    VOID_VULKAN
    "${VOID_VULKAN}")
if(NOT VOID_VULKAN MATCHES "VOID_PROVIDER_VULKAN_RELEASE")
string(REPLACE
    [=[    _glfwPlatformFreeModule(_glfw.vk.handle);]=]
    [=[#if defined(__ANDROID__)
    if (_glfw.vk.handle)
        _glfwReleaseVulkanDriverAndroid(_glfw.vk.handle); /* VOID_PROVIDER_VULKAN_RELEASE */
#else
    _glfwPlatformFreeModule(_glfw.vk.handle);
#endif]=]
    VOID_VULKAN
    "${VOID_VULKAN}")
endif()
if(NOT VOID_VULKAN MATCHES "VOID_PROVIDER_RELEASE_VULKAN_DECL" OR
   NOT VOID_VULKAN MATCHES "VOID_PROVIDER_VULKAN_RELEASE" OR
   NOT VOID_VULKAN MATCHES "VOID_PROVIDER_VULKAN_NO_FALLBACK")
    message(FATAL_ERROR "VOID provider: Vulkan loader integration failed to match pinned source")
endif()
if(NOT "${VOID_VULKAN}" STREQUAL "${VOID_VULKAN_ORIGINAL}")
    file(WRITE "${VOID_VULKAN_FILE}" "${VOID_VULKAN}")
endif()
message(STATUS "VOID: GLFW EGL/Vulkan and isolated paths use VOID providers without legacy fallbacks")

# VOID integration script is kept idempotent against the pinned GLFW source.

# Loader call sites use VOID adapter helpers to avoid brittle whole-function rewrites.
