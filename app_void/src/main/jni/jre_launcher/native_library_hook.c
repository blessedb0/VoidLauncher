#include <jni.h>
#include <stdbool.h>
#include <dlfcn.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include <jvm_hooks/jvm_hooks.h>
#include "elf_hinter.h"
#include "load_stages.h"
#include "utils.h"

#define TAG __FILE_NAME__
#include <log.h>

extern bool apiRequiresHints(void);

static char* additional_natives_dir = NULL;
static char* replacements = NULL;
static void* libjava_handle = NULL;

typedef jboolean (*NativeLibraries_load)(
        JNIEnv*, jclass, jobject, jstring, jboolean, jboolean);
typedef jboolean (*j17_NativeLibraries_load)(
        JNIEnv*, jclass, jobject, jstring, jboolean, jboolean, jboolean);
typedef void (*ClassLoader_NativeLibrary_load)(
        JNIEnv*, jobject, jstring, jboolean);

static union {
    NativeLibraries_load j21;
    j17_NativeLibraries_load j17;
    ClassLoader_NativeLibrary_load j8;
    void* generic;
} original_func;

static void library_preload_hook(JNIEnv *env, const char* name) {
    if(env == NULL || name == NULL) return;
    const char* filename = strrchr(name, '/');
    filename = filename == NULL ? name : filename + 1;
    if(strcmp(filename, "liblwjgl.so") == 0) {
        LOGI("Running LWJGL preload hooks...");
        installLwjglDlopenHook(env);
        installEMUIIteratorMititgation(env);
    }
}

static jstring library_redirect_hook(JNIEnv *env, jstring original_name,
                                     const char* name) {
    if(env == NULL || original_name == NULL || name == NULL ||
       additional_natives_dir == NULL || replacements == NULL) return original_name;

    const char* base = strrchr(name, '/');
    base = base == NULL ? name : base + 1;
    if(base[0] == '\0' || strstr(replacements, base) == NULL) return original_name;

    const size_t directory_length = strlen(additional_natives_dir);
    const size_t base_length = strlen(base);
    if(directory_length > SIZE_MAX - base_length - 2) return original_name;
    const size_t required = directory_length + 1 + base_length + 1;
    char* path = malloc(required);
    if(path == NULL) return original_name;

    const int written = snprintf(path, required, "%s/%s", additional_natives_dir, base);
    if(written < 0 || (size_t)written >= required) {
        free(path);
        return original_name;
    }

    LOGI("Redirecting library load: %s -> %s", name, path);
    jstring redirected = (*env)->NewStringUTF(env, path);
    free(path);
    return redirected;
}

#define NATIVES_HOOK(CALLTHROUGH, RESULT, RESULT_RETURN, FAILURE_RETURN) \
do { \
    if(env == NULL || name == NULL) { FAILURE_RETURN; } \
    const char *name_n = (*env)->GetStringUTFChars(env, name, NULL); \
    if(name_n == NULL) { FAILURE_RETURN; } \
    library_preload_hook(env, name_n); \
    jstring original_name = name; \
    name = library_redirect_hook(env, original_name, name_n); \
    if(name == NULL || (*env)->ExceptionCheck(env)) { \
        (*env)->ReleaseStringUTFChars(env, original_name, name_n); \
        FAILURE_RETURN; \
    } \
    const bool hints_required = apiRequiresHints(); \
    hinter_t hinter = {0}; \
    if(hints_required) hinter_process(&hinter, name_n); \
    (*env)->ReleaseStringUTFChars(env, original_name, name_n); \
    RESULT CALLTHROUGH; \
    if(hints_required) hinter_free(&hinter); \
    if(name != original_name) (*env)->DeleteLocalRef(env, name); \
    RESULT_RETURN; \
} while(0)

static jboolean hook_NativeLibraries_load(
        JNIEnv *env, jclass cls, jobject lib, jstring name,
        jboolean isBuiltin, jboolean throwExceptionIfFail) {
    if(original_func.j21 == NULL) return JNI_FALSE;
    NATIVES_HOOK(original_func.j21(env, cls, lib, name, isBuiltin, throwExceptionIfFail),
                 jboolean result =, return result;, return JNI_FALSE);
}

static jboolean hook_j17_NativeLibraries_load(
        JNIEnv *env, jclass cls, jobject lib, jstring name,
        jboolean isBuiltin, jboolean isJNI, jboolean throwExceptionIfFail) {
    if(original_func.j17 == NULL) return JNI_FALSE;
    NATIVES_HOOK(original_func.j17(env, cls, lib, name, isBuiltin, isJNI, throwExceptionIfFail),
                 jboolean result =, return result;, return JNI_FALSE);
}

static void hook_ClassLoader_NativeLibrary_load(
        JNIEnv *env, jobject self, jstring name, jboolean isBuiltin) {
    if(original_func.j8 == NULL) return;
    NATIVES_HOOK(original_func.j8(env, self, name, isBuiltin),
                 , return;, return);
}

static bool testMethod(JNIEnv *vm_env, jclass hook_class, const char* signature,
                       JNINativeMethod* hook_method) {
    jmethodID method = (*vm_env)->GetStaticMethodID(
            vm_env, hook_class, hook_method->name, signature);
    if(method != NULL) {
        hook_method->signature = signature;
        return true;
    }
    if((*vm_env)->ExceptionCheck(vm_env)) (*vm_env)->ExceptionClear(vm_env);
    return false;
}

bool installClassLoaderHooks(JNIEnv *env, JNIEnv* vm_env) {
    if(env == NULL || vm_env == NULL) return false;

    libjava_handle = dlopen("libjava.so", RTLD_NOW | RTLD_NOLOAD);
    if(libjava_handle == NULL) {
        throwException(env, STAGE_FIND_HOOKS_NATIVE, JNI_ERR,
                       "Failed to find libjava.so after VM startup");
        return false;
    }

    jclass hook_class = (*vm_env)->FindClass(
            vm_env, "java/lang/ClassLoader$NativeLibrary");
    JNINativeMethod hook_method = {0};
    if(hook_class != NULL) {
        hook_method.name = "load";
        hook_method.signature = "(Ljava/lang/String;Z)V";
        hook_method.fnPtr = (void*)&hook_ClassLoader_NativeLibrary_load;
        original_func.j8 = dlsym(
                libjava_handle, "Java_java_lang_ClassLoader_00024NativeLibrary_load");
        if(original_func.j8 == NULL) goto missing_original;
    } else {
        if((*vm_env)->ExceptionCheck(vm_env)) (*vm_env)->ExceptionClear(vm_env);
        hook_class = (*vm_env)->FindClass(
                vm_env, "jdk/internal/loader/NativeLibraries");
        if(hook_class == NULL || (*vm_env)->ExceptionCheck(vm_env)) goto missing_target;

        hook_method.name = "load";
        original_func.generic = dlsym(
                libjava_handle, "Java_jdk_internal_loader_NativeLibraries_load");
        if(original_func.generic == NULL) goto missing_original;

        if(testMethod(vm_env, hook_class,
                "(Ljdk/internal/loader/NativeLibraries$NativeLibraryImpl;Ljava/lang/String;ZZZ)Z",
                &hook_method)) {
            hook_method.fnPtr = (void*)&hook_j17_NativeLibraries_load;
        } else if(testMethod(vm_env, hook_class,
                "(Ljdk/internal/loader/NativeLibraries$NativeLibraryImpl;Ljava/lang/String;ZZ)Z",
                &hook_method)) {
            hook_method.fnPtr = (void*)&hook_NativeLibraries_load;
        } else {
            goto missing_target;
        }
    }

    const jint result = (*vm_env)->RegisterNatives(vm_env, hook_class, &hook_method, 1);
    (*vm_env)->DeleteLocalRef(vm_env, hook_class);
    if(result != JNI_OK || (*vm_env)->ExceptionCheck(vm_env)) {
        if((*vm_env)->ExceptionCheck(vm_env)) {
            (*vm_env)->ExceptionDescribe(vm_env);
            (*vm_env)->ExceptionClear(vm_env);
        }
        throwException(env, STAGE_INSERT_HOOKS, result,
                       "Cannot register native library loading hook");
        return false;
    }
    return true;

missing_original:
    if(hook_class != NULL) (*vm_env)->DeleteLocalRef(vm_env, hook_class);
    if(libjava_handle != NULL) {
        dlclose(libjava_handle);
        libjava_handle = NULL;
    }
    throwException(env, STAGE_FIND_HOOKS_NATIVE, JNI_ERR,
                   "Original Java native-library loading entry point was not found");
    return false;

missing_target:
    if(hook_class != NULL) (*vm_env)->DeleteLocalRef(vm_env, hook_class);
    if((*vm_env)->ExceptionCheck(vm_env)) (*vm_env)->ExceptionClear(vm_env);
    if(libjava_handle != NULL) {
        dlclose(libjava_handle);
        libjava_handle = NULL;
    }
    throwException(env, STAGE_FIND_HOOKS, JNI_ERR,
                   "Compatible Java native-library loading method was not found");
    return false;
}

JNIEXPORT void JNICALL
Java_git_artdeell_mojo_utils_JREUtils_setLibraryOverrides(
        JNIEnv *env, jclass clazz, jstring base_path, jstring libs) {
    (void)clazz;
    if(env == NULL || base_path == NULL || libs == NULL) return;

    char* new_directory = NULL;
    char* new_replacements = NULL;
    save_jvm_string(env, base_path, &new_directory);
    if((*env)->ExceptionCheck(env) || new_directory == NULL) {
        free(new_directory);
        return;
    }
    save_jvm_string(env, libs, &new_replacements);
    if((*env)->ExceptionCheck(env) || new_replacements == NULL) {
        free(new_directory);
        free(new_replacements);
        return;
    }

    free(additional_natives_dir);
    free(replacements);
    additional_natives_dir = new_directory;
    replacements = new_replacements;
}


void releaseClassLoaderHooks(void) {
    memset(&original_func, 0, sizeof(original_func));
    if(libjava_handle != NULL) {
        (void)dlclose(libjava_handle);
        libjava_handle = NULL;
    }
}
