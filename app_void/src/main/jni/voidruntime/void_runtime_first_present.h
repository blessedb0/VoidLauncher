#ifndef VOID_RUNTIME_FIRST_PRESENT_H
#define VOID_RUNTIME_FIRST_PRESENT_H

/*
 * Called by the GLFW EGL swap path after a successful presentation.
 * The implementation delivers at most one callback for the active game session.
 */
void void_runtime_first_present_notify(void);

#endif
