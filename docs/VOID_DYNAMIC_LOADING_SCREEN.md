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
