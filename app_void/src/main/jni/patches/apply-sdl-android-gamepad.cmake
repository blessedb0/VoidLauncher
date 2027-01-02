# Apply VOID's Android controller callback integration to the pinned SDL source.
# This uses exact, guarded source transformations rather than a fragile unified diff.
function(void_replace_once input_var old_text new_text label)
    set(_content "${${input_var}}")
    string(FIND "${_content}" "${old_text}" _position)
    if(_position LESS 0)
        message(FATAL_ERROR "VOID SDL integration: expected source anchor not found: ${label}")
    endif()
    string(REPLACE "${old_text}" "${new_text}" _content "${_content}")
    set(${input_var} "${_content}" PARENT_SCOPE)
endfunction()

set(_void_sdl_java "${CMAKE_CURRENT_LIST_DIR}/../sdl/jni_bindings/src/main/java/git/mojo/sdl/SDLControllerManager.java")
set(_void_sdl_android_c "${CMAKE_CURRENT_LIST_DIR}/../sdl/src/core/android/SDL_android.c")
set(_void_sdl_android_h "${CMAKE_CURRENT_LIST_DIR}/../sdl/src/core/android/SDL_android.h")
set(_void_sdl_joystick_c "${CMAKE_CURRENT_LIST_DIR}/../sdl/src/joystick/android/SDL_sysjoystick.c")
set(_void_sdl_egl_c "${CMAKE_CURRENT_LIST_DIR}/../sdl/src/video/SDL_egl.c")
set(_void_sdl_androidgl_c "${CMAKE_CURRENT_LIST_DIR}/../sdl/src/video/android/SDL_androidgl.c")
set(_void_sdl_androidvulkan_c "${CMAKE_CURRENT_LIST_DIR}/../sdl/src/video/android/SDL_androidvulkan.c")

file(READ "${_void_sdl_java}" _java)
if(NOT _java MATCHES "VOID_GAMEPAD_OPEN_CALLBACK")
    void_replace_once(_java
[=[    static void detectDevices() {
        if(!mControllerEnabled){
            mControllerEnabled = true;
            if(mEnabledCallback != null) mEnabledCallback.run();
        }
        mJoystickHandler.detectDevices();
    }]=]
[=[    static void detectDevices() {
        if(!mControllerEnabled){
            mControllerEnabled = true;
        }
        mJoystickHandler.detectDevices();
    }]=]
        "SDLControllerManager.detectDevices")
    void_replace_once(_java
[=[    static void hapticStop(int device_id)
    {
        if (mHapticHandler != null) {
            mHapticHandler.stop(device_id);
        }
    }]=]
[=[    static void hapticStop(int device_id)
    {
        if (mHapticHandler != null) {
            mHapticHandler.stop(device_id);
        }
    }

    /**
     * Called by SDL when a physical joystick is opened. Merely initializing
     * the controller subsystem must not disable the launcher's touch controls.
     */
    static void joystickOpen() { /* VOID_GAMEPAD_OPEN_CALLBACK */
        if (mEnabledCallback != null) mEnabledCallback.run();
    }]=]
        "SDLControllerManager.joystickOpen")
    file(WRITE "${_void_sdl_java}" "${_java}")
endif()

file(READ "${_void_sdl_android_c}" _android_c)
if(NOT _android_c MATCHES "VOID_GAMEPAD_OPEN_CALLBACK")
    void_replace_once(_android_c
[=[static jmethodID midJoystickSetSensorsEnabled;]=]
[=[static jmethodID midJoystickSetSensorsEnabled;
static jmethodID midJoystickOpen; /* VOID_GAMEPAD_OPEN_CALLBACK */]=]
        "SDL_android.c method declaration")
    void_replace_once(_android_c
[=[    midJoystickSetSensorsEnabled = (*env)->GetStaticMethodID(env, mControllerManagerClass,
                                              "joystickSetSensorsEnabled", "(IZ)V");]=]
[=[    midJoystickSetSensorsEnabled = (*env)->GetStaticMethodID(env, mControllerManagerClass,
                                              "joystickSetSensorsEnabled", "(IZ)V");
    midJoystickOpen = (*env)->GetStaticMethodID(env, mControllerManagerClass, "joystickOpen", "()V");]=]
        "SDL_android.c method lookup")
    void_replace_once(_android_c
[=[    if (!midDetectDevices || !midJoystickSetLED || !midJoystickSetSensorsEnabled]=]
[=[    if (!midDetectDevices || !midJoystickSetLED || !midJoystickSetSensorsEnabled || !midJoystickOpen /* VOID_GAMEPAD_OPEN_CALLBACK */]=]
        "SDL_android.c callback validation")
    void_replace_once(_android_c
[=[void Android_JNI_JoystickSetSensorsEnabled(int device_id, bool enabled)
{
    JNIEnv *env = Android_JNI_GetEnv();
    (*env)->CallStaticVoidMethod(env, mControllerManagerClass, midJoystickSetSensorsEnabled, device_id, (enabled == 1));
}]=]
[=[void Android_JNI_JoystickSetSensorsEnabled(int device_id, bool enabled)
{
    JNIEnv *env = Android_JNI_GetEnv();
    (*env)->CallStaticVoidMethod(env, mControllerManagerClass, midJoystickSetSensorsEnabled, device_id, (enabled == 1));
}

void Android_JNI_JoystickOpen(void)
{
    JNIEnv *env = Android_JNI_GetEnv();
    (*env)->CallStaticVoidMethod(env, mControllerManagerClass, midJoystickOpen);
}]=]
        "SDL_android.c JNI callback")
    file(WRITE "${_void_sdl_android_c}" "${_android_c}")
endif()

file(READ "${_void_sdl_android_h}" _android_h)
if(NOT _android_h MATCHES "VOID_GAMEPAD_OPEN_CALLBACK")
    void_replace_once(_android_h
[=[void Android_JNI_JoystickSetSensorsEnabled(int device_id, bool enabled);]=]
[=[void Android_JNI_JoystickSetSensorsEnabled(int device_id, bool enabled);
void Android_JNI_JoystickOpen(void); /* VOID_GAMEPAD_OPEN_CALLBACK */]=]
        "SDL_android.h prototype")
    file(WRITE "${_void_sdl_android_h}" "${_android_h}")
endif()

file(READ "${_void_sdl_joystick_c}" _joystick_c)
if(NOT _joystick_c MATCHES "VOID_GAMEPAD_OPEN_CALLBACK")
    void_replace_once(_joystick_c
[=[static bool ANDROID_JoystickOpen(SDL_Joystick *joystick, int device_index)
{]=]
[=[static bool ANDROID_JoystickOpen(SDL_Joystick *joystick, int device_index)
{
    Android_JNI_JoystickOpen(); /* VOID_GAMEPAD_OPEN_CALLBACK */]=]
        "SDL_sysjoystick.c open callback")
    file(WRITE "${_void_sdl_joystick_c}" "${_joystick_c}")
endif()

file(READ "${_void_sdl_egl_c}" _egl_c)
if(NOT _egl_c MATCHES "VOID_EGL_LOADER_HEADER")
    void_replace_once(_egl_c
[=[#include <mojoexec.h>]=]
[=[#include "void_runtime_loader_api.h" /* VOID_EGL_LOADER_HEADER */
#include "void_runtime_paths.h" /* VOID_EGL_NAMESPACE_POLICY */
static bool VOID_SDL_EGL_ForceGLESContext(void)
{
    const char *value = SDL_getenv("VOID_FORCE_GLES_CONTEXT");
    return value != NULL && SDL_strcmp(value, "1") == 0;
}

static int VOID_SDL_EGL_RequestedGLESVersion(void)
{
    const char *value = SDL_getenv("VOID_GLES_VERSION");
    return value != NULL ? SDL_atoi(value) : 0;
}]=]
        "SDL_egl.c MojoExec header")

    void_replace_once(_egl_c
[=[    egl_dll_handle = mojoexec_acq_egl_handle();
    if (egl_dll_handle) {
        opengl_dll_handle = egl_dll_handle; // In mojoexec case egl handle = opengl handle
        SDL_Log("acquired EGL handle from mojoexec = %p\n", egl_dll_handle);
    }]=]
[=[    if (void_runtime_egl_uses_isolated_namespace()) {
        /* The selected EGL policy is provided exclusively by VOID. */
        char void_egl_error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
        egl_dll_handle = void_runtime_loader_open_egl(void_egl_error, sizeof(void_egl_error));
        if (!egl_dll_handle) {
            SDL_LogError(SDL_LOG_CATEGORY_VIDEO,
                         "VOID isolated EGL provider unavailable: %s", void_egl_error);
            /* No legacy fallback: the selected EGL policy must be honored by VOID. */
        }
        if (egl_dll_handle) {
            opengl_dll_handle = egl_dll_handle;
            SDL_Log("acquired isolated EGL handle = %p\n", egl_dll_handle);
        }
    } else {
        char void_egl_error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
        egl_dll_handle = void_runtime_loader_open_egl(void_egl_error, sizeof(void_egl_error));
        if (egl_dll_handle) {
            opengl_dll_handle = void_runtime_loader_open_egl(void_egl_error, sizeof(void_egl_error));
            if (opengl_dll_handle == NULL) {
                SDL_UnloadObject(egl_dll_handle);
                egl_dll_handle = NULL;
                SDL_LogError(SDL_LOG_CATEGORY_VIDEO,
                             "VOID runtime could not acquire a second EGL reference: %s",
                             void_egl_error);
            } else {
                SDL_Log("acquired EGL and OpenGL handles from VOID runtime = %p\n", egl_dll_handle);
            }
        } else {
            SDL_LogError(SDL_LOG_CATEGORY_VIDEO,
                         "VOID runtime EGL provider unavailable: %s",
                         void_egl_error);
        }
    }]=]
        "SDL_egl.c EGL handle acquisition")

    string(REPLACE
        "mojoexec_renderspec.force_gles_context"
        "VOID_SDL_EGL_ForceGLESContext()"
        _egl_c "${_egl_c}")
    string(REPLACE
        "mojoexec_renderspec.override_major_version"
        "VOID_SDL_EGL_RequestedGLESVersion()"
        _egl_c "${_egl_c}")

    if(_egl_c MATCHES "[Mm][Oo][Jj][Oo][Ee][Xx][Ee][Cc]")
        message(FATAL_ERROR "VOID SDL EGL migration left an active MojoExec reference")
    endif()
    file(WRITE "${_void_sdl_egl_c}" "${_egl_c}")
endif()

file(READ "${_void_sdl_androidgl_c}" _androidgl_c)
if(NOT _androidgl_c MATCHES "VOID_BIGCORE_AFFINITY")
    void_replace_once(_androidgl_c
[=[#include "mojoexec.h"]=]
[=[#include "void_runtime_affinity.h" /* VOID_BIGCORE_AFFINITY */]=]
        "SDL_androidgl.c MojoExec header")
    void_replace_once(_androidgl_c
[=[mojoexec_make_bigcore_affine();]=]
[=[void_runtime_make_big_core_affine();]=]
        "SDL_androidgl.c big-core affinity")

    if(_androidgl_c MATCHES "mojoexec")
        message(FATAL_ERROR "VOID SDL Android GL migration left an active MojoExec reference")
    endif()
    file(WRITE "${_void_sdl_androidgl_c}" "${_androidgl_c}")
endif()

file(READ "${_void_sdl_androidvulkan_c}" _androidvulkan_c)
if(NOT _androidvulkan_c MATCHES "VOID_VULKAN_LOADER_HEADER")
    void_replace_once(_androidvulkan_c
[=[#include <mojoexec.h>]=]
[=[#include <dlfcn.h> /* RTLD_LOCAL / RTLD_NOW */
#include "void_runtime_loader_api.h" /* VOID_VULKAN_LOADER_HEADER */
#include "void_runtime_vulkan_config.h" /* VOID_VULKAN_MODE_POLICY */
#include "void_runtime_vulkan_loader.h"]=]
        "SDL_androidvulkan.c MojoExec header")
    void_replace_once(_androidvulkan_c
[=[    _this->vulkan_config.loader_handle = mojoexec_acq_vulkan_handle();
    SDL_Log("acquired vulkan handle from mojoexec = %p\n", _this->vulkan_config.loader_handle);

    if (!_this->vulkan_config.loader_handle) {
        return false;
    }]=]
[=[    if (void_runtime_has_custom_vulkan_driver()) {
        char void_vulkan_error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
        _this->vulkan_config.loader_handle = void_runtime_vulkan_acquire_handle(
            RTLD_LOCAL | RTLD_NOW, void_vulkan_error, sizeof(void_vulkan_error));
        if (!_this->vulkan_config.loader_handle) {
            SDL_LogError(SDL_LOG_CATEGORY_VIDEO,
                         "VOID custom Vulkan provider unavailable: %s",
                         void_vulkan_error);
            /* No legacy fallback: failed custom-driver loading is reported to the caller. */
        }
        SDL_Log("acquired custom Vulkan handle = %p\n",
                _this->vulkan_config.loader_handle);
    } else {
        char void_vulkan_error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
        _this->vulkan_config.loader_handle =
            void_runtime_loader_open_vulkan(void_vulkan_error, sizeof(void_vulkan_error));
        if (_this->vulkan_config.loader_handle) {
            SDL_Log("acquired system Vulkan handle from VOID runtime = %p\n",
                    _this->vulkan_config.loader_handle);
        } else {
            SDL_LogError(SDL_LOG_CATEGORY_VIDEO,
                         "VOID system Vulkan loader unavailable: %s", void_vulkan_error);
            if (path != NULL && path[0] != '\0') {
                _this->vulkan_config.loader_handle = SDL_LoadObject(path);
            } else {
                _this->vulkan_config.loader_handle = SDL_LoadObject("libvulkan.so");
            }
        }
    }
    if (!_this->vulkan_config.loader_handle) {
        return false;
    }]=]
        "SDL_androidvulkan.c Vulkan loader acquisition")

    if(_androidvulkan_c MATCHES "[Mm][Oo][Jj][Oo][Ee][Xx][Ee][Cc]")
        message(FATAL_ERROR "VOID SDL Vulkan migration left an active MojoExec reference")
    endif()
    file(WRITE "${_void_sdl_androidvulkan_c}" "${_androidvulkan_c}")
endif()

message(STATUS "VOID: SDL Android controller, EGL, Vulkan and affinity integrations applied")
