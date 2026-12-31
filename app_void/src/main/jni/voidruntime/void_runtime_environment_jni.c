#include <jni.h>
#include <dlfcn.h>
#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include "void_runtime_library_overrides.h"
#include <unistd.h>

typedef void (*void_android_update_ld_library_path_fn)(const char*);

static void throw_linker_error(JNIEnv *env, const char *message) {
    if(env == NULL || (*env)->ExceptionCheck(env)) return;
    jclass error_class = (*env)->FindClass(env, "java/lang/UnsatisfiedLinkError");
    if(error_class == NULL || (*env)->ExceptionCheck(env)) return;
    (*env)->ThrowNew(env, error_class,
                     message != NULL ? message : "Android linker path update is unavailable");
    (*env)->DeleteLocalRef(env, error_class);
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_updateLdLibraryPath(
        JNIEnv *env, jclass clazz, jstring library_path) {
    (void) clazz;
    if(env == NULL || library_path == NULL) {
        throw_linker_error(env, "A non-null native library path is required");
        return;
    }

    const char *path = (*env)->GetStringUTFChars(env, library_path, NULL);
    if(path == NULL) return;

    void *libdl_handle = dlopen("libdl.so", RTLD_NOW | RTLD_LOCAL);
    if(libdl_handle == NULL) {
        const char *diagnostic = dlerror();
        char error[512];
        (void) snprintf(error, sizeof(error), "Unable to open libdl.so: %s",
                        diagnostic != NULL ? diagnostic : "no loader diagnostic");
        (*env)->ReleaseStringUTFChars(env, library_path, path);
        throw_linker_error(env, error);
        return;
    }

    (void) dlerror();
    void *symbol = dlsym(libdl_handle, "android_update_LD_LIBRARY_PATH");
    const char *diagnostic = dlerror();
    if(symbol == NULL || diagnostic != NULL) {
        (void) dlerror();
        symbol = dlsym(libdl_handle, "__loader_android_update_LD_LIBRARY_PATH");
        diagnostic = dlerror();
    }

    void_android_update_ld_library_path_fn update_path = NULL;
    if(symbol != NULL && diagnostic == NULL &&
       sizeof(update_path) == sizeof(symbol)) {
        memcpy(&update_path, &symbol, sizeof(update_path));
    }

    if(update_path == NULL) {
        char error[512];
        (void) snprintf(error, sizeof(error),
                        "Android linker path update symbol is unavailable: %s",
                        diagnostic != NULL ? diagnostic : "symbol not exported");
        (void) dlclose(libdl_handle);
        (*env)->ReleaseStringUTFChars(env, library_path, path);
        throw_linker_error(env, error);
        return;
    }

    update_path(path);
    (*env)->ReleaseStringUTFChars(env, library_path, path);
    (void) dlclose(libdl_handle);
}


JNIEXPORT jint JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_changeWorkingDirectory(
        JNIEnv *env, jclass clazz, jstring directory) {
    (void) clazz;
    if(env == NULL || directory == NULL) return -1;

    const char *path = (*env)->GetStringUTFChars(env, directory, NULL);
    if(path == NULL) return -1;

    const int result = chdir(path);
    (*env)->ReleaseStringUTFChars(env, directory, path);
    return result;
}


static void throw_out_of_memory(JNIEnv *env) {
    if(env == NULL || (*env)->ExceptionCheck(env)) return;
    jclass error_class = (*env)->FindClass(env, "java/lang/OutOfMemoryError");
    if(error_class == NULL || (*env)->ExceptionCheck(env)) return;
    (*env)->ThrowNew(env, error_class, "Unable to store native library override configuration");
    (*env)->DeleteLocalRef(env, error_class);
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_setLibraryOverrides(
        JNIEnv *env, jclass clazz, jstring directory, jstring libraries) {
    (void) clazz;
    if(env == NULL || directory == NULL || libraries == NULL) return;

    const char *directory_utf = (*env)->GetStringUTFChars(env, directory, NULL);
    if(directory_utf == NULL) return;
    const char *libraries_utf = (*env)->GetStringUTFChars(env, libraries, NULL);
    if(libraries_utf == NULL) {
        (*env)->ReleaseStringUTFChars(env, directory, directory_utf);
        return;
    }

    const bool stored = void_runtime_set_library_overrides(directory_utf, libraries_utf);
    (*env)->ReleaseStringUTFChars(env, libraries, libraries_utf);
    (*env)->ReleaseStringUTFChars(env, directory, directory_utf);
    if(!stored) throw_out_of_memory(env);
}
