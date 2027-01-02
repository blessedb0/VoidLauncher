# VOID Dynamic Loading Screen

Status: MINECRAFT-INSPIRED VISUAL UPDATE IMPLEMENTED IN SOURCE; INTEGRATED BUILD AND DEVICE VALIDATION PENDING

## Product behavior

The loading experience appears only after the user presses **Jogar**, inside the game Activity while the Minecraft Java runtime starts. It is not a Home screen, welcome screen, or persistent in-game overlay.

The overlay remains above the game surface until the active game session reports its first successful GLFW EGL buffer swap. The callback is generation-scoped; stale sessions cannot dismiss a newer overlay. If callback registration is unavailable, the optional overlay is disabled rather than becoming a Minecraft launch prerequisite.

## Approved visual direction

The reference video is used only as visual inspiration. The VOID implementation is original and silent:

- A dark Minecraft-style taiga/forest scene, built as a local vector resource.
- A distant cyan-blue crystal as the focal light, drawn by the existing Android Canvas view.
- Sparse square particles and very subtle drifting fog.
- Deep blacks and restrained cool-blue highlights; no city, skyline, neon signage or realistic urban scene.
- VOID / Minecraft Java Edition labels and an indeterminate indicator; no fabricated percentages, timers or simulated completion stages.

## Implementation

- app_void/src/main/res/drawable/void_loading_world.xml provides the static, offline forest composition.
- VoidMinecraftLoadingAtmosphere draws the pulsing crystal, cached radial glow, fog banks and 26 deterministic square particles.
- The effect reuses the existing Activity window and Canvas. It creates no extra Surface, video decoder, native render context or animation thread.
- Paint objects, paths and gradients are reused; gradients are created on size changes, not per frame.
- Animation invalidation is limited to the visible overlay and stops when the view is hidden or detached.
- activity_basemain.xml retains the existing view IDs and layering above VoidGameView.
- Existing first-successful-frame JNI handoff and launch-failure dismissal paths are preserved.

## Performance constraints

The loading visual must never block or serialize JVM, renderer, native library loading or game-window creation. The animation is decorative and must not become a prerequisite for launch. No Minecraft graphics settings are changed.

## Validation boundary

Source changes were written to branch void-launcher in:
- app_void/src/main/res/drawable/void_loading_world.xml
- app_void/src/main/java/git/artdeell/voidlauncher/game/ui/VoidMinecraftLoadingAtmosphere.java

The following are **not yet verified for this visual update**:
- Android resource/AAPT and Java compilation on the integrated candidate SHA.
- APK build and installation.
- Visual rendering on Android 15 / RMX3834.
- GPU/UI-thread impact during real JVM startup.
- First-frame handoff across supported renderers and surface recreation.
- Failure-path and Activity pause/resume behavior on device.

Do not mark the feature device-validated based on source inspection or a successful build alone. The actual Minecraft first frame remains the required handoff milestone.
