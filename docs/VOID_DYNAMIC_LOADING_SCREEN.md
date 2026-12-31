# VOID Dynamic Loading Screen

Status: VISUAL LAYER IMPLEMENTED; LIFECYCLE INTEGRATION NOT COMPLETE

## Current implementation

The existing game Activity already hosts the loading overlay in `activity_basemain.xml`. The overlay has been restyled as a monochrome VOID identity layer without replacing the game SurfaceView/TextureView or adding another window.

- Brand: VOID.
- Product label: Minecraft Java Edition.
- Tagline: Entering the void.
- Loading indicator: Android indeterminate ProgressBar; no fabricated percentage.
- Status copy: Preparing environment.
- Background: local vector city artwork in `drawable/void_loading_city.xml`, rendered as an ImageView and darkened by a translucent overlay.
- Existing view IDs `main_loading_screen`, `main_loading_screen_progress`, `main_loading_screen_text`, and `main_loading_screen_warning` are preserved for compatibility with the current Activity.

The artwork is vector-based, offline, and does not use a looping video or a separate rendering surface.

## Lifecycle facts and unresolved issue

The current Activity dismisses the overlay in `onPostResume()` when `PLATFORM` is no longer a `DummyBackend`. That condition is not evidence that Minecraft has presented a visible frame. The Android host Surface callback also precedes JVM and Minecraft window initialization.

The loading layer must not be declared complete until a first-visible-frame/presentation event is exposed from the actual GLFW/SDL renderer path and delivered to the Activity. A successful EGL swap alone must be evaluated carefully: it can be an attempted or off-screen presentation and is not automatically proof that the Android game surface is visibly displaying Minecraft.

Agent 9 has not changed the dismissal condition or renderer-owned CMake/GLFW code. Those integration points require coordinated ownership with Agents 1, 7 and 8. The current legacy dismissal behavior remains in place to avoid leaving the game covered indefinitely.

## State reporting

The screen currently uses an indeterminate indicator and a conservative initial state. It does not display a numeric percentage or claim that JVM, graphics, or window stages are complete. Per-stage text transitions are pending verified lifecycle callbacks.

## Validation

- Source review: layout and drawable changes inspected remotely.
- Android resource/AAPT compilation: NOT RUN.
- APK installation: NOT RUN.
- Physical-device rendering: NOT RUN.
- Real first-frame handoff: NOT IMPLEMENTED / NOT VERIFIED.
- Failure-path dismissal and resource lifecycle: NOT VERIFIED.

## Next integration requirements

1. Agree on a renderer-neutral first-visible-frame callback with Agents 1 and 8.
2. Deliver that event to the Activity without blocking the render thread or introducing JNI calls per frame.
3. Replace the current backend-type dismissal only after the event is available across supported renderer paths.
4. Feed only confirmed runtime milestones to the status label.
5. Validate slow startup, graphics failure, normal launch, orientation changes and all supported surface providers.


## Proposed first-presentation event contract

This is an integration contract for the renderer/Activity owners; it is not implemented by the current branch.

- The native side emits one event per game-window generation, only after the renderer's first successful presentation on the current GLFW Android window surface. A failed swap must never emit readiness.
- The event is one-shot and must not run a Java/JNI callback on every frame. The render thread must not wait for UI work.
- The event carries a monotonically increasing game-window/session generation so Java can ignore callbacks from a destroyed or superseded surface.
- The JNI bridge uses the process JavaVM and a weak/cleared Activity reference or an existing lifecycle-safe callback owner. Any thread attachment is paired correctly; Java UI mutation is posted to the main thread.
- Java accepts the event only for the active session, and only while the Activity is not finishing/destroyed. If presentation occurs before the Activity is resumed, retain the event for that same generation and consume it when the Activity is resumed.
- Surface recreation invalidates readiness from the previous generation. A new generation requires its own successful presentation.
- Launch failure and Activity teardown remain separate terminal paths. They must dismiss/replace the overlay and release references without waiting for a first-frame event that can no longer arrive.
- A successful EGL swap is the native presentation milestone; Java lifecycle/session checks establish that it belongs to the current visible game session. Do not treat EGL initialization, context creation, eglMakeCurrent, attempted swap, or process liveness as readiness.

### Current native integration constraint

The current VOID GLFW swap instrumentation stores the EGLBoolean result only inside the opt-in FPS profiling branch. Normal builds still call eglSwapBuffers and discard its result. A production first-presentation signal therefore needs a narrowly scoped renderer-owner change that captures the return value without adding per-frame clock reads, logging, allocation, or JNI traffic. Keep the existing profiling option and its timing overhead isolated from normal builds.
