#include <jni.h>
#include <dlfcn.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <string.h>
#include <stdint.h>

#include "log.h"

#include "utils.h"

#include <limits.h>

#define HSTR_MAX_ARGUMENT_COUNT 65536
#define HSTR_MAX_ARGUMENT_STRING_BYTES (4U * 1024U * 1024U)
#define HSTR_MAX_ARGUMENT_TOTAL_BYTES (16U * 1024U * 1024U)

_Static_assert(HSTR_MAX_ARGUMENT_COUNT <= INT_MAX,
        "JNI argument count limit must fit in jint");
_Static_assert(HSTR_MAX_ARGUMENT_STRING_BYTES <= HSTR_MAX_ARGUMENT_TOTAL_BYTES,
        "Per-argument JNI limit must fit within the aggregate limit");

static inline void hstr_free_part(heap_str_array* arr, jint start, jint end) {
    if(arr == NULL) return;
    for(jint f = start; f < end; f++) {
        free((void*)arr->strings[f]);
    }
    free(arr);
}

heap_str_array* hstr_from_jni(JNIEnv *env, jobjectArray jstringArray) {
    if(env == NULL || jstringArray == NULL) return NULL;

    const jint num_entries = (*env)->GetArrayLength(env, jstringArray);
    if((*env)->ExceptionCheck(env) || num_entries < 0) return NULL;
    if(num_entries > HSTR_MAX_ARGUMENT_COUNT) {
        LOGW("Refusing to transfer %d JVM/application arguments (limit %d)",
             num_entries, HSTR_MAX_ARGUMENT_COUNT);
        return NULL;
    }
    if((size_t)num_entries >
       (SIZE_MAX - sizeof(heap_str_array)) / sizeof(((heap_str_array*)0)->strings[0])) {
        return NULL;
    }

    const size_t allocation_size =
            sizeof(heap_str_array) + (size_t)num_entries * sizeof(((heap_str_array*)0)->strings[0]);
    heap_str_array* ret_array = malloc(allocation_size);
    if(ret_array == NULL) return NULL;
    ret_array->length = 0;

    if((*env)->PushLocalFrame(env, 8) < 0) {
        free(ret_array);
        return NULL;
    }

    size_t total_argument_bytes = 0;
    for(jint i = 0; i < num_entries; i++) {
        jstring entry = (*env)->GetObjectArrayElement(env, jstringArray, i);
        if(entry == NULL || (*env)->ExceptionCheck(env)) goto fail;

        const jsize entry_length = (*env)->GetStringUTFLength(env, entry);
        if((*env)->ExceptionCheck(env)) {
            (*env)->DeleteLocalRef(env, entry);
            goto fail;
        }
        if(entry_length < 0
                || (size_t)entry_length > HSTR_MAX_ARGUMENT_STRING_BYTES
                || (size_t)entry_length > HSTR_MAX_ARGUMENT_TOTAL_BYTES - total_argument_bytes) {
            LOGW("Refusing to transfer JVM/application argument %d: native argument size limit exceeded", i);
            (*env)->DeleteLocalRef(env, entry);
            goto fail;
        }

        const char* str_content = (*env)->GetStringUTFChars(env, entry, NULL);
        if(str_content == NULL) goto fail;

        char* str_copy = strdup(str_content);
        (*env)->ReleaseStringUTFChars(env, entry, str_content);
        (*env)->DeleteLocalRef(env, entry);
        if(str_copy == NULL) goto fail;

        ret_array->strings[i] = str_copy;
        ret_array->length = i + 1;
        total_argument_bytes += (size_t)entry_length;
    }

    (*env)->PopLocalFrame(env, NULL);
    LOGI("Transferred %d JVM/application arguments into native ownership", ret_array->length);
    return ret_array;

    fail:
    (*env)->PopLocalFrame(env, NULL);
    hstr_free(ret_array);
    return NULL;
}

jobjectArray hstr_to_jni(JNIEnv *env, heap_str_array* array, bool autofree) {
    if(env == NULL || array == NULL) return NULL;
    if(array->length < 0) {
        if(autofree) hstr_free(array);
        return NULL;
    }

    jclass class_String = (*env)->FindClass(env, "java/lang/String");
    if(class_String == NULL || (*env)->ExceptionCheck(env)) {
        if(autofree) hstr_free(array);
        return NULL;
    }

    jobjectArray dstArray = (*env)->NewObjectArray(env, array->length, class_String, NULL);
    (*env)->DeleteLocalRef(env, class_String);
    if(dstArray == NULL || (*env)->ExceptionCheck(env)) {
        if(autofree) hstr_free(array);
        return NULL;
    }

    if((*env)->PushLocalFrame(env, 8) < 0) {
        (*env)->DeleteLocalRef(env, dstArray);
        if(autofree) hstr_free(array);
        return NULL;
    }

    for(jint i = 0; i < array->length; i++) {
        const char* str = array->strings[i];
        if(str == NULL) continue;

        jstring new_str = (*env)->NewStringUTF(env, str);
        if(new_str == NULL || (*env)->ExceptionCheck(env)) goto fail;
        (*env)->SetObjectArrayElement(env, dstArray, i, new_str);
        if((*env)->ExceptionCheck(env)) goto fail;
        (*env)->DeleteLocalRef(env, new_str);

        if(autofree) {
            free((void*)str);
            array->strings[i] = NULL;
        }
    }

    if(autofree) free(array);
    (*env)->PopLocalFrame(env, NULL);
    return dstArray;

    fail:
    (*env)->PopLocalFrame(env, NULL);
    (*env)->DeleteLocalRef(env, dstArray);
    if(autofree) hstr_free(array);
    return NULL;
}

void hstr_free(heap_str_array* arr) {
    if(arr != NULL) hstr_free_part(arr, 0, arr->length);
}

JNIEXPORT void JNICALL
Java_git_artdeell_mojo_utils_JREUtils_setLdLibraryPath(
        JNIEnv *env, jclass clazz, jstring ldLibraryPath) {
    (void) clazz;
    if(env == NULL) return;

    // Compatibility adapter only: the linker-path implementation is owned by VOID.
    jclass bridge = (*env)->FindClass(env, "git/artdeell/voidruntime/VoidRuntimeBridge");
    if(bridge == NULL || (*env)->ExceptionCheck(env)) return;

    jmethodID update_method = (*env)->GetStaticMethodID(
            env, bridge, "updateLdLibraryPath", "(Ljava/lang/String;)V");
    if(update_method == NULL || (*env)->ExceptionCheck(env)) {
        (*env)->DeleteLocalRef(env, bridge);
        return;
    }

    (*env)->CallStaticVoidMethod(env, bridge, update_method, ldLibraryPath);
    (*env)->DeleteLocalRef(env, bridge);
}


JNIEXPORT jint JNICALL
Java_git_artdeell_mojo_utils_JREUtils_chdir(
        JNIEnv *env, jclass clazz, jstring nameStr) {
    (void) clazz;
    if(env == NULL) return -1;

    // Compatibility adapter; working-directory ownership now lives in VOID.
    jclass bridge = (*env)->FindClass(env, "git/artdeell/voidruntime/VoidRuntimeBridge");
    if(bridge == NULL || (*env)->ExceptionCheck(env)) return -1;

    jmethodID method = (*env)->GetStaticMethodID(
            env, bridge, "changeWorkingDirectory", "(Ljava/lang/String;)I");
    if(method == NULL || (*env)->ExceptionCheck(env)) {
        (*env)->DeleteLocalRef(env, bridge);
        return -1;
    }

    const jint result = (*env)->CallStaticIntMethod(env, bridge, method, nameStr);
    (*env)->DeleteLocalRef(env, bridge);
    return result;
}

JNIEXPORT void JNICALL
Java_git_artdeell_mojo_utils_JREUtils_setLibraryOverrides(
        JNIEnv *env, jclass clazz, jstring base_path, jstring libraries) {
    (void) clazz;
    if(env == NULL) return;

    // Compatibility adapter; override configuration is owned by VOID.
    jclass bridge = (*env)->FindClass(env, "git/artdeell/voidruntime/VoidRuntimeBridge");
    if(bridge == NULL || (*env)->ExceptionCheck(env)) return;

    jmethodID method = (*env)->GetStaticMethodID(
            env, bridge, "setLibraryOverrides",
            "(Ljava/lang/String;Ljava/lang/String;)V");
    if(method == NULL || (*env)->ExceptionCheck(env)) {
        (*env)->DeleteLocalRef(env, bridge);
        return;
    }

    (*env)->CallStaticVoidMethod(env, bridge, method, base_path, libraries);
    (*env)->DeleteLocalRef(env, bridge);
}

JNIEnv* get_attached_env(JavaVM* jvm) {
    JNIEnv *jvm_env = NULL;
    jint env_result = (*jvm)->GetEnv(jvm, (void**)&jvm_env, JNI_VERSION_1_4);
    if(env_result == JNI_EDETACHED) {
        env_result = (*jvm)->AttachCurrentThreadAsDaemon(jvm, &jvm_env, NULL);
    }
    if(env_result != JNI_OK) {
        printf("get_attached_env failed: %i\n", env_result);
        return NULL;
    }
    return jvm_env;
}

void save_jvm_string(JNIEnv* env, jstring src, char** dst) {
    if(env == NULL || src == NULL || dst == NULL) return;

    const char* source = (*env)->GetStringUTFChars(env, src, NULL);
    if(source == NULL) return;

    char* copy = strdup(source);
    (*env)->ReleaseStringUTFChars(env, src, source);
    if(copy == NULL) return;

    *dst = copy;
}
