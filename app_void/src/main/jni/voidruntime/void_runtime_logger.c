#include <jni.h>
#include <errno.h>
#include <fcntl.h>
#include <pthread.h>
#include <stdbool.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#define VOID_LOG_TAG "VoidNativeLogger"

static pthread_mutex_t g_logger_mutex = PTHREAD_MUTEX_INITIALIZER;
static JavaVM *g_logger_vm;
static jobject g_log_listener;
static jmethodID g_log_listener_method;
static int g_latest_log_fd = -1;
static bool g_logger_thread_started;

static bool should_record(const char *text) {
    return text != NULL && strstr(text, "Session ID is") == NULL;
}

static bool write_all(int fd, const char *data, size_t length) {
    size_t written = 0;
    while (written < length) {
        ssize_t count = write(fd, data + written, length - written);
        if (count < 0 && errno == EINTR) continue;
        if (count <= 0) return false;
        written += (size_t)count;
    }
    return true;
}

static void record_bytes(const char *data, size_t length) {
    if (data == NULL || length == 0) return;
    pthread_mutex_lock(&g_logger_mutex);
    if (g_latest_log_fd >= 0) {
        (void)write_all(g_latest_log_fd, data, length);
    }
    pthread_mutex_unlock(&g_logger_mutex);
}

static void notify_listener(JNIEnv *env, const char *text) {
    if (env == NULL || text == NULL) return;

    pthread_mutex_lock(&g_logger_mutex);
    jobject listener = g_log_listener != NULL
            ? (*env)->NewLocalRef(env, g_log_listener) : NULL;
    jmethodID method = g_log_listener_method;
    pthread_mutex_unlock(&g_logger_mutex);

    if ((*env)->ExceptionCheck(env)) {
        (*env)->ExceptionClear(env);
        if (listener != NULL) (*env)->DeleteLocalRef(env, listener);
        return;
    }
    if (listener == NULL || method == NULL) return;

    jstring message = (*env)->NewStringUTF(env, text);
    if (message != NULL && !(*env)->ExceptionCheck(env)) {
        (*env)->CallVoidMethod(env, listener, method, message);
    }
    if ((*env)->ExceptionCheck(env)) (*env)->ExceptionClear(env);
    if (message != NULL) (*env)->DeleteLocalRef(env, message);
    (*env)->DeleteLocalRef(env, listener);
}

static void *logger_thread(void *argument) {
    const int read_fd = (int)(intptr_t)argument;
    JNIEnv *env = NULL;
    bool attached_here = false;
    if (g_logger_vm != NULL) {
        jint state = (*g_logger_vm)->GetEnv(
                g_logger_vm, (void **)&env, JNI_VERSION_1_6);
        if (state == JNI_EDETACHED
                && (*g_logger_vm)->AttachCurrentThreadAsDaemon(
                        g_logger_vm, &env, NULL) == JNI_OK) {
            attached_here = true;
        } else if (state != JNI_OK) {
            env = NULL;
        }
    }

    char buffer[2048];
    ssize_t count;
    while (true) {
        count = read(read_fd, buffer, sizeof(buffer) - 1);
        if (count < 0 && errno == EINTR) continue;
        if (count <= 0) break;

        buffer[count] = '\0';
        bool record = should_record(buffer);
        if (record) record_bytes(buffer, (size_t)count);

        if (record && env != NULL) {
            if (count > 0 && buffer[count - 1] == '\n') {
                buffer[count - 1] = '\0';
            }
            notify_listener(env, buffer);
        }
    }

    close(read_fd);
    if (attached_here) (*g_logger_vm)->DetachCurrentThread(g_logger_vm);
    return NULL;
}

static void throw_io_exception(JNIEnv *env, const char *message) {
    if (env == NULL || (*env)->ExceptionCheck(env)) return;
    jclass exception_class = (*env)->FindClass(env, "java/io/IOException");
    if (exception_class == NULL || (*env)->ExceptionCheck(env)) return;
    (*env)->ThrowNew(env, exception_class,
            message != NULL ? message : "VOID logger initialization failed");
    (*env)->DeleteLocalRef(env, exception_class);
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidlauncher_diagnostics_VoidLogger_begin(
        JNIEnv *env, jclass clazz, jstring log_path) {
    (void)clazz;
    if (env == NULL || log_path == NULL) return;

    const char *path = (*env)->GetStringUTFChars(env, log_path, NULL);
    if (path == NULL) return;
    int new_fd = open(path, O_WRONLY | O_CREAT | O_TRUNC | O_CLOEXEC, 0600);
    (*env)->ReleaseStringUTFChars(env, log_path, path);
    if (new_fd < 0) {
        char message[256];
        snprintf(message, sizeof(message), "Unable to open launcher log: %s",
                strerror(errno));
        throw_io_exception(env, message);
        return;
    }

    JavaVM *vm = NULL;
    if ((*env)->GetJavaVM(env, &vm) != JNI_OK || vm == NULL) {
        close(new_fd);
        throw_io_exception(env, "Unable to obtain Java VM for VOID logger");
        return;
    }

    pthread_mutex_lock(&g_logger_mutex);
    if (!g_logger_thread_started) {
        int descriptors[2] = {-1, -1};
        int saved_stdout = -1;
        int saved_stderr = -1;
        if (pipe(descriptors) != 0) goto pipe_failure;
        (void)fcntl(descriptors[0], F_SETFD, FD_CLOEXEC);
        (void)fcntl(descriptors[1], F_SETFD, FD_CLOEXEC);

        saved_stdout = dup(STDOUT_FILENO);
        saved_stderr = dup(STDERR_FILENO);
        if (saved_stdout < 0 || saved_stderr < 0
                || dup2(descriptors[1], STDOUT_FILENO) < 0
                || dup2(descriptors[1], STDERR_FILENO) < 0) {
            if (saved_stdout >= 0) (void)dup2(saved_stdout, STDOUT_FILENO);
            if (saved_stderr >= 0) (void)dup2(saved_stderr, STDERR_FILENO);
            if (saved_stdout >= 0) close(saved_stdout);
            if (saved_stderr >= 0) close(saved_stderr);
            close(descriptors[0]);
            close(descriptors[1]);
            goto pipe_failure;
        }

        g_logger_vm = vm;
        pthread_t thread;
        int result = pthread_create(
                &thread, NULL, logger_thread, (void *)(intptr_t)descriptors[0]);
        if (result != 0) {
            (void)dup2(saved_stdout, STDOUT_FILENO);
            (void)dup2(saved_stderr, STDERR_FILENO);
            close(saved_stdout);
            close(saved_stderr);
            close(descriptors[0]);
            close(descriptors[1]);
            g_logger_vm = NULL;
            errno = result;
            goto pipe_failure;
        }

        (void)pthread_detach(thread);
        close(saved_stdout);
        close(saved_stderr);
        close(descriptors[1]);
        g_logger_thread_started = true;
    }

    int old_fd = g_latest_log_fd;
    g_latest_log_fd = new_fd;
    pthread_mutex_unlock(&g_logger_mutex);
    if (old_fd >= 0) close(old_fd);
    return;

pipe_failure:
    {
        int error = errno;
        pthread_mutex_unlock(&g_logger_mutex);
        close(new_fd);
        char message[256];
        snprintf(message, sizeof(message), "Unable to initialize VOID log pipe: %s",
                strerror(error));
        throw_io_exception(env, message);
    }
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidlauncher_diagnostics_VoidLogger_append(
        JNIEnv *env, jclass clazz, jstring message) {
    (void)clazz;
    if (env == NULL || message == NULL) return;

    const char *text = (*env)->GetStringUTFChars(env, message, NULL);
    if (text == NULL) return;
    const jsize length = (*env)->GetStringUTFLength(env, message);
    if (length < 0 || (size_t)length > SIZE_MAX - 2) {
        (*env)->ReleaseStringUTFChars(env, message, text);
        return;
    }

    bool record = should_record(text);
    if (record) {
        char *line = malloc((size_t)length + 1);
        if (line != NULL) {
            memcpy(line, text, (size_t)length);
            line[length] = '\n';
            record_bytes(line, (size_t)length + 1);
            free(line);
            notify_listener(env, text);
        }
    }
    (*env)->ReleaseStringUTFChars(env, message, text);
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidlauncher_diagnostics_VoidLogger_setListener(
        JNIEnv *env, jclass clazz, jobject listener) {
    (void)clazz;
    if (env == NULL) return;

    jobject new_listener = NULL;
    jmethodID new_method = NULL;
    if (listener != NULL) {
        jclass listener_class = (*env)->GetObjectClass(env, listener);
        if (listener_class == NULL || (*env)->ExceptionCheck(env)) return;
        new_method = (*env)->GetMethodID(
                env, listener_class, "onEventLogged", "(Ljava/lang/String;)V");
        if (new_method != NULL && !(*env)->ExceptionCheck(env)) {
            new_listener = (*env)->NewGlobalRef(env, listener);
        }
        (*env)->DeleteLocalRef(env, listener_class);
        if (new_listener == NULL || (*env)->ExceptionCheck(env)) {
            if (new_listener != NULL) (*env)->DeleteGlobalRef(env, new_listener);
            return;
        }
    }

    pthread_mutex_lock(&g_logger_mutex);
    jobject old_listener = g_log_listener;
    g_log_listener = new_listener;
    g_log_listener_method = new_method;
    pthread_mutex_unlock(&g_logger_mutex);
    if (old_listener != NULL) (*env)->DeleteGlobalRef(env, old_listener);
}
