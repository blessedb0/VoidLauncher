# VOID Dynamic Loading Screen

Status: MINECRAFT-INSPIRED VISUAL LAYER IMPLEMENTED; FIRST-PRESENTATION CALLBACK INTEGRATED; DEVICE VALIDATION PENDING

## Current implementation

The existing game Activity already hosts the loading overlay in `activity_basemain.xml`. The overlay has been restyled as a monochrome VOID identity layer without replacing the game SurfaceView/TextureView or adding another window.

- Brand: VOID.
- Product label: Minecraft Java Edition.
- Tagline: Entering the void.
- Loading indicator: Android indeterminate ProgressBar; no fabricated percentage.
- Status copy: Preparing environment.
- Background: monochrome Minecraft-style block-world landscape (stepped terrain, distant block mountains and sparse blocky trees) in the existing local vector resource `drawable/void_loading_city.xml`; the historical resource name is retained to avoid a needless resource migration.
- Atmosphere: `VoidMinecraftLoadingAtmosphere`, a lightweight Android View that animates three slow fog banks and sparse square ambient particles over the block-world background. It uses the existing Activity window and Canvas; no second Surface, video, native renderer, or per-frame JNI call is added.
- Motion cadence: approximately 20 updates per second while visible; animation pauses when the view/window is hidden or detached.
- Existing view IDs `main_loading_screen`, `main_loading_screen_progress`, `main_loading_screen_text`, and `main_loading_screen_warning` are preserved for compatibility with the current Activity.

The static world artwork is vector-based and offline. Fog and particles are drawn locally on the UI Canvas; the overlay does not use a looping video or a separate rendering surface.

## Lifecycle facts and remaining issue

The previous backend-type dismissal heuristic has been removed. The Activity now waits for a generation-matched callback emitted after GLFW's first successful EGL buffer swap. The Android host Surface callback still only starts the game bootstrap; it does not dismiss the overlay.

This is a renderer presentation milestone, not a guarantee that every pixel of Minecraft's first frame is visually correct. The Android 15 emulator and supported renderer/device matrix must confirm that the first successful swap corresponds to the visible game window for each supported EGL-backed path. A failed swap, EGL initialization, context creation, or `eglMakeCurrent` cannot dismiss the overlay.

The callback is scoped to the active Activity generation, uses a weak native reference, and posts the UI change to the main thread. Teardown invalidates the matching generation. If the Activity is paused when the callback arrives, the delivered state is retained until resume.

## State reporting

The screen uses an indeterminate indicator and conservative initial copy. It does not display a fabricated numeric percentage or claim that JVM, graphics, or window stages are complete. The animated Minecraft atmosphere remains visible until the matching game session reports its first successful EGL presentation event. Detailed per-stage text transitions remain outside the current implementation.

## Validation

- Source review: layout, vector world artwork, custom atmosphere View, Activity generation checks and native callback inspected remotely.
- Native host tests: first-presentation patch and JNI session/callback tests passed in the recorded Agent 9 workflows.
- Android resource/AAPT compilation for the latest visual update: PENDING integrated Android workflow.
- APK installation and Android 15 emulator launch: NOT VERIFIED for this visual update.
- Physical-device Minecraft first-frame handoff: NOT VERIFIED.
- Failure-path dismissal and Activity/session lifecycle: source-integrated; device validation remains pending.

## Remaining integration requirements

1. Validate the first successful EGL presentation event against visible Minecraft output for each supported renderer and Android device family.
2. Exercise surface recreation and Activity pause/resume while the first-frame event is pending.
3. Verify launch failures and renderer initialization failures terminate the loading state without leaving an invisible overlay over the game.
4. Validate slow startup, graphics failure, normal launch, orientation changes and all supported surface providers.
5. Confirm the fog/particle view stops invalidating after the loading overlay is removed and does not continue consuming UI time after the game appears.


## First-presentation event contract — implemented in the VOID branch

The branch now implements this contract through the VOID runtime JNI bridge and an idempotent GLFW EGL swap patch.

- `VoidGameActivity` registers a new native game-session generation before initializing the GLFW surface. The native side emits one event for that generation only after a successful `eglSwapBuffers` on the current GLFW Android window surface. A failed swap never emits readiness.
- The event is one-shot. After delivery, the render hot path performs only an atomic pending-state read; it does not allocate, log, attach to JNI, or dispatch Java on subsequent frames. The first callback does not wait for UI work.
- The event carries a monotonically increasing Activity/game-session generation so Java ignores callbacks from a destroyed or superseded Activity.
- The JNI bridge uses the process JavaVM and a weak Activity reference. Render-thread attachment is paired with detachment, and Java UI mutation is posted to the main thread.
- Java accepts the event only for the active session and while the Activity is not finishing/destroyed. If presentation occurs before the Activity is resumed, it retains the delivered state and dismisses the overlay from the resume lifecycle.
- A new Activity/game-window session receives a new generation and requires its own successful presentation.
- Launch failure and Activity teardown remain separate terminal paths. They must dismiss/replace the overlay and release references without waiting for a first-frame event that can no longer arrive.
- A successful EGL swap is the native presentation milestone for the active game session. Java lifecycle/session checks reject callbacks from stale Activities. Device testing must still confirm that each supported renderer's first successful swap is the visible Minecraft window; do not treat EGL initialization, context creation, eglMakeCurrent, attempted swap, or process liveness as readiness.

### Native integration and validation boundary

The independent `apply-glfw-first-present.cmake` patch runs after the existing EGL profiler patch. It captures the successful swap result in normal builds and reuses the profiler's existing success gate when profiling is enabled. The patch is marker-checked and idempotent, and it is covered by `check-glfw-first-present-patch.sh`. The GLFW target already links against `voidruntime`, so the callback does not introduce a new runtime dependency.

The native host patch test passed in workflow `52972722032` for commit `453d5adb3bb8ba199ee722a2d40c4b42490b3540`. The integrated Android build that compiles the new JNI bridge and exercises a real Minecraft frame is still required. The emulator preview fixture validates the visual layer, not actual game rendering.


### Failure and shrinker safeguards

- If native first-frame callback registration fails, VoidGameActivity fails closed and returns to the launcher instead of starting a session whose loading overlay can never be dismissed.
- If game startup throws before the first successful swap, the loading layer transitions to an explicit startup-failure status before the error dialog is presented.
- The Java callback method is annotated with AndroidX Keep so R8 cannot rename or remove the method that the native bridge resolves by name.
- Activity teardown clears the matching native session; stale teardown cannot clear a newer generation.
