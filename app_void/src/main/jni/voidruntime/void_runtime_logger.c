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
static int g_saved_stdout_fd = -1;
static int g_saved_stderr_fd = -1;
static bool g_logger_thread_started;

#define VOID_LOG_MAX_LINE_BYTES 8192

static bool should_record(const char *text, size_t length) {
    static const char session_marker[] = "Session ID is";
    const size_t marker_length = sizeof(session_marker) - 1;
    if (text == NULL) return false;
    if (length < marker_length) return true;
    for (size_t i = 0; i <= length - marker_length; i++) {
        if (memcmp(text + i, session_marker, marker_length) == 0) return false;
    }
    return true;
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


static void record_line(JNIEnv *env, const char *line, size_t length,
                        bool include_newline) {
    if (line == NULL || length > VOID_LOG_MAX_LINE_BYTES
            || !should_record(line, length)) return;

    pthread_mutex_lock(&g_logger_mutex);
    if (g_latest_log_fd >= 0) {
        if (length > 0) (void)write_all(g_latest_log_fd, line, length);
        if (include_newline) (void)write_all(g_latest_log_fd, "\n", 1);
    }
    const bool has_listener = g_log_listener != NULL && g_log_listener_method != NULL;
    pthread_mutex_unlock(&g_logger_mutex);

    if (env != NULL && has_listener) {
        char *copy = malloc(length + 1);
        if (copy == NULL) return;
        if (length > 0) memcpy(copy, line, length);
        copy[length] = '\0';
        notify_listener(env, copy);
        free(copy);
    }
}

static void restore_process_stdio_after_reader_exit(void) {
    pthread_mutex_lock(&g_logger_mutex);
    if(g_logger_thread_started) {
        if(g_saved_stdout_fd >= 0) {
            (void)dup2(g_saved_stdout_fd, STDOUT_FILENO);
            close(g_saved_stdout_fd);
            g_saved_stdout_fd = -1;
        }
        if(g_saved_stderr_fd >= 0) {
            (void)dup2(g_saved_stderr_fd, STDERR_FILENO);
            close(g_saved_stderr_fd);
            g_saved_stderr_fd = -1;
        }
        g_logger_thread_started = false;
    }
    pthread_mutex_unlock(&g_logger_mutex);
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
    char line[VOID_LOG_MAX_LINE_BYTES];
    size_t line_length = 0;
    bool line_overflow = false;
    ssize_t count;
    while (true) {
        count = read(read_fd, buffer, sizeof(buffer));
        if (count < 0 && errno == EINTR) continue;
        if (count <= 0) break;

        for (ssize_t i = 0; i < count; i++) {
            const char value = buffer[i];
            if (value == '\n') {
                if (!line_overflow) record_line(env, line, line_length, true);
                line_length = 0;
                line_overflow = false;
            } else if (!line_overflow) {
                if (line_length < sizeof(line)) {
                    line[line_length++] = value;
                } else {
                    // Drop an oversized line as a whole so a sensitive marker
                    // after the retained prefix cannot leak into the crash log.
                    line_overflow = true;
                }
            }
        }
    }

    if (!line_overflow && line_length > 0) {
        record_line(env, line, line_length, false);
    }
    close(read_fd);
    restore_process_stdio_after_reader_exit();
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
        (void)fflush(stdout);
        (void)fflush(stderr);
        (void)setvbuf(stdout, NULL, _IOLBF, 0);
        (void)setvbuf(stderr, NULL, _IONBF, 0);
        int descriptors[2] = {-1, -1};
        int saved_stdout = -1;
        int saved_stderr = -1;
        if (pipe(descriptors) != 0) goto pipe_failure;
        if (fcntl(descriptors[0], F_SETFD, FD_CLOEXEC) < 0
                || fcntl(descriptors[1], F_SETFD, FD_CLOEXEC) < 0) {
            close(descriptors[0]);
            close(descriptors[1]);
            goto pipe_failure;
        }

        saved_stdout = dup(STDOUT_FILENO);
        saved_stderr = dup(STDERR_FILENO);
        if (saved_stdout < 0 || saved_stderr < 0
                || fcntl(saved_stdout, F_SETFD, FD_CLOEXEC) < 0
                || fcntl(saved_stderr, F_SETFD, FD_CLOEXEC) < 0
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
        g_saved_stdout_fd = saved_stdout;
        g_saved_stderr_fd = saved_stderr;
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
    if (length < 0) {
        (*env)->ReleaseStringUTFChars(env, message, text);
        return;
    }

    size_t offset = 0;
    const size_t total_length = (size_t)length;
    if (total_length == 0) {
        record_line(env, "", 0, true);
    }
    while (offset < total_length) {
        const char *line = text + offset;
        const char *newline = memchr(line, '\n', total_length - offset);
        const size_t line_length = newline != NULL
                ? (size_t)(newline - line) : total_length - offset;
        record_line(env, line, line_length, true);
        offset += line_length + (newline != NULL ? 1 : 0);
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
