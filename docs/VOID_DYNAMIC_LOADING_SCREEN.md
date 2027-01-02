# VOID Dynamic Loading Screen

Status: OPTIONAL MUTED VIDEO PLAYER INTEGRATED; CREATOR-AUTHORIZED VIDEO ASSET AND DEVICE VALIDATION PENDING

## Product behavior

The loading experience appears only after the user presses **Jogar**, inside the game Activity while the Minecraft Java runtime starts. It is not a Home screen, welcome screen, or persistent in-game overlay.

The overlay remains above the game surface until the active game session reports its first successful GLFW EGL buffer swap. The callback is generation-scoped; stale sessions cannot dismiss a newer overlay. If callback registration is unavailable, the optional overlay is disabled rather than becoming a Minecraft launch prerequisite.

## Video integration contract

The user has chosen to use the creator's actual video, subject to obtaining permission and the original file from its creator. The video is not committed or redistributed until that permission and asset are supplied.

- Expected authorized asset: `app_void/src/main/assets/void/loading/void_loading.mp4`.
- `VoidLoadingVideoView` loads that optional asset from the APK assets and plays it muted (`volume = 0`) in a loop while Minecraft starts.
- The video view is layered over the static fallback artwork and below the existing dark tint, atmosphere effects and text.
- If the MP4 is absent or cannot be decoded, playback fails open: the video view stays transparent and the existing static VOID artwork remains visible.
- The view uses the Android TextureView/MediaPlayer path; it does not start a separate game renderer or block JVM bootstrap.
- The whole loading overlay is removed by the existing generation-scoped first-successful-frame callback. The video is therefore gone with the overlay as soon as Minecraft presents its first real frame.
- No audio, progress percentage, fake timer or simulated completion is permitted.

## Implementation

- `app_void/src/main/res/drawable/void_loading_world.xml` remains the offline fallback composition until the authorized video asset is added.
- `VoidMinecraftLoadingAtmosphere` draws the pulsing crystal, cached radial glow, fog banks and 26 deterministic square particles over the fallback/video layer.
- `VoidLoadingVideoView` is an optional muted video layer; it remains transparent when the authorized MP4 is not present.
- Video decode is asynchronous (`prepareAsync`); it does not wait on or gate JVM startup.
- Paint objects, paths and gradients are reused; gradients are created on size changes, not per frame.
- Animation invalidation is limited to the visible overlay and stops when the view is hidden or detached.
- activity_basemain.xml retains the existing view IDs and layering above VoidGameView.
- Existing first-successful-frame JNI handoff and launch-failure dismissal paths are preserved.

## Performance constraints

The loading visual must never block or serialize JVM, renderer, native library loading or game-window creation. The animation is decorative and must not become a prerequisite for launch. No Minecraft graphics settings are changed.

## Validation boundary

Source changes were written to branch void-launcher in:
- `app_void/src/main/res/drawable/void_loading_world.xml`
- `app_void/src/main/java/git/artdeell/voidlauncher/game/ui/VoidMinecraftLoadingAtmosphere.java`
- `app_void/src/main/java/git/artdeell/voidlauncher/game/ui/VoidLoadingVideoView.java`
- `app_void/src/main/res/layout/activity_basemain.xml`

The following are **not yet verified for this visual update**:
- Android resource/AAPT and Java compilation on the integrated candidate SHA.
- APK build and installation.
- Visual rendering on Android 15 / RMX3834.
- Actual authorized video asset integration, video codec compatibility and GPU/UI-thread impact during real JVM startup.
- First-frame handoff across supported renderers and surface recreation.
- Failure-path and Activity pause/resume behavior on device.

Do not mark the feature device-validated based on source inspection or a successful build alone. The actual Minecraft first frame remains the required handoff milestone.
