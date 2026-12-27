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

set(_void_sdl_java "${CMAKE_CURRENT_LIST_DIR}/../../../../sdl/jni_bindings/src/main/java/git/mojo/sdl/SDLControllerManager.java")
set(_void_sdl_android_c "${CMAKE_CURRENT_LIST_DIR}/../../../../sdl/src/core/android/SDL_android.c")
set(_void_sdl_android_h "${CMAKE_CURRENT_LIST_DIR}/../../../../sdl/src/core/android/SDL_android.h")
set(_void_sdl_joystick_c "${CMAKE_CURRENT_LIST_DIR}/../../../../sdl/src/joystick/android/SDL_sysjoystick.c")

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
[=[    if (!midDetectDevices || !midJoystickSetLED || !midJoystickSetSensorsEnabled || !midJoystickOpen) /* VOID_GAMEPAD_OPEN_CALLBACK */]=]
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

message(STATUS "VOID: SDL Android controller callback integration applied")
