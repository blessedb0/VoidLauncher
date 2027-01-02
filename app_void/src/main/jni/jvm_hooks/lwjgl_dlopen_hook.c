//
// Created by maks on 06.01.2025.
//

#include "jvm_hooks.h"

#include <android/api-level.h>

#include <dlfcn.h>
#include <stdio.h>
#include "void_runtime_loader_api.h"
#include "void_runtime_vulkan_loader.h"
#include "void_runtime_vulkan_config.h"
#include "void_runtime_gles_client.h"
#include <string.h>
#include <stdlib.h>

#define TAG __FILE_NAME__
#include <log.h>


/**
 * Basically a verbatim implementation of ndlopen(), found at
 * https://github.com/PojavLauncherTeam/lwjgl3/blob/3.3.1/modules/lwjgl/core/src/generated/c/linux/org_lwjgl_system_linux_DynamicLinkLoader.c#L11
 * but with our own additions for stuff like vulkanmod.
 */
static jlong ndlopen_bugfix(__attribute__((unused)) JNIEnv *env,
                     __attribute__((unused)) jclass class,
                     jlong filename_ptr,
                     jint jmode) {
    const char* filename = (const char*) filename_ptr;

    // LWJGL may pass a null native pointer when a library name could not be
    // resolved upstream. Reject it here instead of dereferencing it in strstr/dlopen.
    if (filename == NULL) {
        LOGE("LWJGL dlopen hook received a null library name");
        return 0;
    }

    // Prefer VOID-owned providers and fail closed when they cannot initialize.
    // An EGL handle is not ABI-compatible with the GLES/Vulkan handles LWJGL expects.
    if(strstr(filename, "libvulkan.so") == filename) {
        char error[VOID_RUNTIME_LOADER_ERROR_CAPACITY] = {0};
        void *handle = void_runtime_has_custom_vulkan_driver()
                ? void_runtime_vulkan_acquire_handle((int) jmode, error, sizeof(error))
                : void_runtime_loader_open_vulkan(error, sizeof(error));
        if (handle != NULL) {
            printf("LWJGL linkerhook: opened Vulkan through VOID runtime\\n");
            return (jlong) handle;
        }
        printf("LWJGL linkerhook: VOID Vulkan provider unavailable (%s); refusing legacy MojoExec fallback\\n",
               error);
        return 0;
    }
    // libGLMojo is the GLES client wrapper, not the underlying EGL provider.
    if(strstr(filename, "libGLVoid.so") == filename) {
        void *handle = void_runtime_acquire_gles_client_handle();
        if (handle != NULL) {
            printf("LWJGL linkerhook: opened GLES client through VOID runtime\\n");
            return (jlong) handle;
        }
        printf("LWJGL linkerhook: VOID GLES client unavailable; refusing incompatible EGL-handle fallback\\n");
        return 0;
    }

    // This hook also serves the task of mitigating a bug: the idea is that since, on Android 10 and
    // earlier, the linker doesn't really do namespace nesting.
    // It is not a problem as most of the libraries are in the launcher path, but when you try to run
    // VulkanMod which loads shaderc outside of the default jni libs directory through this method,
    // it can't load it because the path is not in the allowed paths for the anonymous namesapce.
    // This method fixes the issue by being in the launcher runtime library, and thus being in the classloader namespace

    int mode = (int)jmode;
    return (jlong) dlopen(filename, mode);
}

/**
 * Install the LWJGL dlopen hook. This allows us to mitigate linker bugs and add custom library overrides.
 */
void installLwjglDlopenHook(JNIEnv *env) {
    LOGI("Installing LWJGL dlopen() hook");
    jclass dynamicLinkLoader = (*env)->FindClass(env, "org/lwjgl/system/linux/DynamicLinkLoader");
    if(dynamicLinkLoader == NULL) {
        LOGE("Failed to find the target class");
        (*env)->ExceptionClear(env);
        return;
    }
    JNINativeMethod ndlopenMethod[] = {
            {"ndlopen", "(JI)J", &ndlopen_bugfix}
    };
    if((*env)->RegisterNatives(env, dynamicLinkLoader, ndlopenMethod, 1) != 0) {
        LOGE("Failed to register the hooked method");
        (*env)->ExceptionClear(env);
    }
}