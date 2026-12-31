#include "void_runtime_first_present.h"

#include <jni.h>
#include <pthread.h>

static void *notify_on_worker(void *unused)
{
    (void) unused;
    void_runtime_first_present_notify();
    return NULL;
}

JNIEXPORT void JNICALL
Java_git_artdeell_voidruntime_VoidRuntimeBridge_notifyFromWorker(
        JNIEnv *env, jclass clazz)
{
    (void) env;
    (void) clazz;
    pthread_t worker;
    if (pthread_create(&worker, NULL, notify_on_worker, NULL) != 0)
        return;
    (void) pthread_join(worker, NULL);
}
