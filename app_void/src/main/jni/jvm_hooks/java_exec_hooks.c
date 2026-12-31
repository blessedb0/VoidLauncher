#include "jvm_hooks.h"

#include <libgen.h>
#include <limits.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <dlfcn.h>

#include "utils.h"

static void* g_libjava_handle = NULL;
static jint (*orig_ProcessImpl_forkAndExec)(
        JNIEnv *env, jobject process, jint mode, jbyteArray helperpath,
        jbyteArray prog, jbyteArray argBlock, jint argc, jbyteArray envBlock,
        jint envc, jbyteArray dir, jintArray std_fds, jboolean redirectErrorStream);

/* Turn a C string into a Java byte array, including its trailing NUL byte. */
static jbyteArray stringToBytes(JNIEnv *env, const char* string) {
    if(env == NULL || string == NULL) return NULL;

    const size_t length = strlen(string);
    if(length >= (size_t)INT_MAX) return NULL;

    jbyteArray result = (*env)->NewByteArray(env, (jsize)(length + 1));
    if(result == NULL || (*env)->ExceptionCheck(env)) return NULL;

    (*env)->SetByteArrayRegion(env, result, 0, (jsize)(length + 1),
                               (const jbyte*)string);
    if((*env)->ExceptionCheck(env)) {
        (*env)->DeleteLocalRef(env, result);
        return NULL;
    }
    return result;
}

/* Copy a Java byte array into a bounded, NUL-terminated native string. */
static char* byteArrayToCString(JNIEnv *env, jbyteArray source) {
    if(env == NULL || source == NULL) return NULL;

    const jsize length = (*env)->GetArrayLength(env, source);
    if((*env)->ExceptionCheck(env) || length < 0 ||
       (size_t)length >= SIZE_MAX) return NULL;

    char* copy = malloc((size_t)length + 1);
    if(copy == NULL) return NULL;

    if(length > 0) {
        (*env)->GetByteArrayRegion(env, source, 0, length, (jbyte*)copy);
        if((*env)->ExceptionCheck(env)) {
            free(copy);
            return NULL;
        }
    }
    copy[length] = '\0';
    return copy;
}

/*
 * Replace the process environment block with LD_LIBRARY_PATH and PATH entries
 * for the selected executable. This preserves the existing compatibility
 * behavior while ensuring all size arithmetic and JNI allocations are checked.
 */
static jboolean replaceLibPathInEnvBlock(
        JNIEnv *env, jbyteArray* envBlock, jint* envc, const char* directory) {
    static int env_block_replacement_warning = 0;
    if(env == NULL || envBlock == NULL || envc == NULL || directory == NULL)
        return JNI_FALSE;

    if(*envBlock != NULL &&
       __atomic_exchange_n(&env_block_replacement_warning, 1, __ATOMIC_RELAXED) == 0) {
        printf("exec_hooks WARN: replacing the child environment block with PATH and LD_LIBRARY_PATH only\\n");
    }

    const size_t directory_length = strlen(directory);
    const size_t ld_prefix_length = sizeof("LD_LIBRARY_PATH=") - 1;
    const size_t path_prefix_length = sizeof("PATH=") - 1;
    const size_t fixed_length = ld_prefix_length + path_prefix_length + 2;
    if(directory_length > (SIZE_MAX - fixed_length) / 2) return JNI_FALSE;

    const size_t required = fixed_length + (directory_length * 2);
    if(required > (size_t)INT_MAX) return JNI_FALSE;

    char* buffer = malloc(required);
    if(buffer == NULL) return JNI_FALSE;

    size_t offset = 0;
    memcpy(buffer + offset, "LD_LIBRARY_PATH=", ld_prefix_length);
    offset += ld_prefix_length;
    memcpy(buffer + offset, directory, directory_length);
    offset += directory_length;
    buffer[offset++] = '\0';
    memcpy(buffer + offset, "PATH=", path_prefix_length);
    offset += path_prefix_length;
    memcpy(buffer + offset, directory, directory_length);
    offset += directory_length;
    buffer[offset++] = '\0';

    jbyteArray replacement = (*env)->NewByteArray(env, (jsize)required);
    if(replacement == NULL || (*env)->ExceptionCheck(env)) {
        free(buffer);
        return JNI_FALSE;
    }

    (*env)->SetByteArrayRegion(env, replacement, 0, (jsize)required,
                               (const jbyte*)buffer);
    free(buffer);
    if((*env)->ExceptionCheck(env)) {
        (*env)->DeleteLocalRef(env, replacement);
        return JNI_FALSE;
    }

    *envBlock = replacement;
    *envc = 2;
    return JNI_TRUE;
}

/*
 * Hooked version of java.lang.UNIXProcess.forkAndExec(), used for Android URL
 * dispatch and the optional FFmpeg executable override.
 */
static jint hooked_ProcessImpl_forkAndExec(
        JNIEnv *env, jobject process, jint mode, jbyteArray helperpath,
        jbyteArray prog, jbyteArray argBlock, jint argc, jbyteArray envBlock,
        jint envc, jbyteArray dir, jintArray std_fds, jboolean redirectErrorStream) {
    if(env == NULL || prog == NULL || orig_ProcessImpl_forkAndExec == NULL)
        return -1;

    char* program_path = byteArrayToCString(env, prog);
    if(program_path == NULL) return -1;

    const char* program_basename = basename(program_path);
    if(strcmp(program_basename, "xdg-open") == 0) {
        char* arguments = byteArrayToCString(env, argBlock);
        if(arguments == NULL) {
            free(program_path);
            return -1;
        }
        openLink(arguments);
        free(arguments);
        free(program_path);
        return 0;
    }

    jbyteArray replacement_program = NULL;
    jbyteArray replacement_environment = NULL;
    if(strcmp(program_basename, "ffmpeg") == 0) {
        const char* configured_path = getenv("POJAV_FFMPEG_PATH");
        if(configured_path != NULL && configured_path[0] != '\0') {
            char* path_copy = strdup(configured_path);
            if(path_copy == NULL) {
                free(program_path);
                return -1;
            }

            const char* directory = dirname(path_copy);
            if(replaceLibPathInEnvBlock(
                    env, &replacement_environment, &envc, directory)) {
                replacement_program = stringToBytes(env, configured_path);
                if(replacement_program != NULL) {
                    envBlock = replacement_environment;
                    prog = replacement_program;
                } else {
                    (*env)->DeleteLocalRef(env, replacement_environment);
                    replacement_environment = NULL;
                    if((*env)->ExceptionCheck(env)) {
                        free(path_copy);
                        free(program_path);
                        return -1;
                    }
                }
            } else if((*env)->ExceptionCheck(env)) {
                free(path_copy);
                free(program_path);
                return -1;
            }
            free(path_copy);
        }
    }

    const jint result = orig_ProcessImpl_forkAndExec(
            env, process, mode, helperpath, prog, argBlock, argc,
            envBlock, envc, dir, std_fds, redirectErrorStream);

    if(replacement_program != NULL) (*env)->DeleteLocalRef(env, replacement_program);
    if(replacement_environment != NULL)
        (*env)->DeleteLocalRef(env, replacement_environment);
    free(program_path);
    return result;
}

// Hook forkAndExec in the Java runtime for custom executable overriding.
void hookExec(JNIEnv *env) {
    if(env == NULL) return;

    g_libjava_handle = dlopen("libjava.so", RTLD_NOW | RTLD_NOLOAD);
    if(g_libjava_handle == NULL) {
        printf("Failed to register forkAndExec: libjava not found\\n");
        return;
    }

    orig_ProcessImpl_forkAndExec = dlsym(
            g_libjava_handle, "Java_java_lang_UNIXProcess_forkAndExec");
    const char* class_name = "java/lang/UNIXProcess";
    if(orig_ProcessImpl_forkAndExec == NULL) {
        orig_ProcessImpl_forkAndExec = dlsym(
                g_libjava_handle, "Java_java_lang_ProcessImpl_forkAndExec");
        class_name = "java/lang/ProcessImpl";
    }

    if(orig_ProcessImpl_forkAndExec == NULL) {
        printf("Failed to register forkAndExec: original JNI entry point not found\\n");
        releaseExecHooks();
        return;
    }

    jclass hookClass = (*env)->FindClass(env, class_name);
    if(hookClass == NULL || (*env)->ExceptionCheck(env)) {
        (*env)->ExceptionDescribe(env);
        (*env)->ExceptionClear(env);
        releaseExecHooks();
        return;
    }

    JNINativeMethod methods[] = {
        {"forkAndExec", "(I[B[B[BI[BI[B[IZ)I",
         (void *)&hooked_ProcessImpl_forkAndExec}
    };
    const jint result = (*env)->RegisterNatives(env, hookClass, methods, 1);
    if(result != JNI_OK || (*env)->ExceptionCheck(env)) {
        (*env)->ExceptionDescribe(env);
        (*env)->ExceptionClear(env);
        printf("Failed to register forkAndExec hook: %d\\n", result);
        (*env)->DeleteLocalRef(env, hookClass);
        releaseExecHooks();
        return;
    }

    printf("Registered forkAndExec\\n");
    (*env)->DeleteLocalRef(env, hookClass);
}

void releaseExecHooks(void) {
    orig_ProcessImpl_forkAndExec = NULL;
    if(g_libjava_handle != NULL) {
        (void)dlclose(g_libjava_handle);
        g_libjava_handle = NULL;
    }
}
