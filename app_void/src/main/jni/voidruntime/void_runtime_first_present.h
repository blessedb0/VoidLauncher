#ifndef VOID_RUNTIME_FIRST_PRESENT_H
#define VOID_RUNTIME_FIRST_PRESENT_H

/*
 * Called by the GLFW EGL swap path only after eglSwapBuffers succeeds.
 * The implementation delivers at most one callback for the active game session.
 * Repeated post-presentation calls return after one atomic pending-state read.
 */
#if defined(__GNUC__)
__attribute__((visibility("default")))
#endif
void void_runtime_first_present_notify(void);

#endif
