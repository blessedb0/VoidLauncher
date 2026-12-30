# VOID Laucher — Agent 8 Graphics Independence & Performance Engineering

Updated: 2026-12-30
Repository: `blessedb0/VoidLauncher`
Required branch: `void-launcher`
Mission state: IN PROGRESS

## Scope and ownership

Agent 8 owns graphics integration review, EGL/GLFW/SDL compatibility analysis, graphics performance instrumentation and reproducible benchmark methodology. Mesa source builds and primary Mesa/native implementation remain Agent 1's responsibility. Android Activity/Surface lifecycle remains coordinated with Agent 7; runtime loading contracts with Agent 6; cross-agent validation with Agent 4. No renderer selection, Minecraft graphics option, application version, or release was changed in this checkpoint.

## Initial repository audit

- Repository metadata confirms the default branch is `void-launcher`; the connected GitHub identity has push access.
- Initial audit used remote GitHub reads. No local clone, local `git status`, local NDK/Gradle build, emulator, or physical-device session was available in this execution.
- Read `docs/NATIVE_INDEPENDENCE_MAP.md`, `docs/MESA_VOID_MIGRATION.md`, `docs/INDEPENDENCE_STATUS.md`, `docs/AGENT_4_PROGRESS.md`, `docs/AGENT_5_PROGRESS.md`, `docs/AGENT_2_PROGRESS.md`, and the native CMake integration. `docs/AGENT_1_PROGRESS.md` is absent at the audited branch state; Agent 1's current protected implementation handoff must be located before changing Mesa/renderer implementation.
- Confirmed `app_void/src/main/jni/CMakeLists.txt` pins GLFW, MojoExec and SDL revisions, applies guarded VOID integrations, builds `voidruntime` as a shared library, and links GLFW to it.
- Confirmed the existing native swap-rate instrumentation is opt-in (`VOID_ENABLE_FPS_COUNTER=OFF` by default) and labels its output as EGL swaps/s, not displayed FPS.
- Confirmed Mesa 26.3.2 candidate packaging has static ABI/ELF/alignment evidence, but the migration document explicitly says the candidate has not yet passed integrated APK, device, or Minecraft validation. Production renderer wiring must remain unchanged until those gates pass.
- Confirmed remaining graphics ownership boundaries: GLFW and MojoExec are still MojoLauncher-hosted submodules; SDL is official upstream with a VOID patch; MojoExec still provides parts of the EGL/Vulkan loading path. These are not safe to remove as cleanup.

## First implementation — successful EGL swap accounting

### Finding

The opt-in GLFW instrumentation previously incremented its counter after calling `eglSwapBuffers` without checking the returned `EGLBoolean`. Failed swap attempts could therefore be included in the reported swap rate.

### Change

- In `app_void/src/main/jni/CMakeLists.txt`, the profiling build now stores the result of `eglSwapBuffers` and enters the counter block only when the result is `EGL_TRUE`.
- The non-profiling preprocessor branch retains the original `eglSwapBuffers(...)` call without timing or counter work.
- CMake now verifies both the counter marker and the successful-swap gate marker after patch injection, so an incomplete source transformation fails configuration.
- No renderer, EGL config, context attribute, surface lifecycle, Minecraft option, or default build profiling setting was changed.

Commit: `a92a88afefd2c82f168c3d2ac2494aecf80bc99d`
File: `app_void/src/main/jni/CMakeLists.txt`

### Validation status

- Remote source transformation and guarded anchors: checked before write.
- GitHub file update: accepted and committed.
- CMake configure, native compile, Android APK build, device test and runtime metric observation: NOT RUN in this checkpoint.
- GitHub Actions native provider host-test run [52865364931](https://github.com/blessedb0/VoidLauncher/actions/runs/52865364931), attached to the CMake implementation commit, was observed as **queued** (not a pass) at the latest poll. The Android and Mesa candidate runs attached to that same commit were observed as cancelled after subsequent branch activity; they provide no validation evidence.
- The branch continued advancing with unrelated runtime-redaction documentation commits after Agent 8's implementation. Those commits were preserved; no attempt was made to reset or rebase the shared branch.
- The metric remains EGL swap successes per second. It is not presented-frame FPS, GPU time, frame time, 1% low, or a benchmark result.

## Known blockers and coordination

1. Locate Agent 1's current handoff/progress record and coordinate before Mesa, EGL provider, or renderer-loader implementation changes.
2. Agent 4's latest checkpoint must be refreshed against the current branch head; its recorded HEAD/workflow statuses are historical.
3. Await and inspect CI triggered by the native CMake change. A passing compile is not evidence of Minecraft rendering correctness.
4. Coordinate GLFW/Surface lifecycle changes with Agent 7 and runtime loader changes with Agent 6.
5. Device benchmark requires a fixed scene, device/Android/ABI/renderer/driver/Minecraft/modpack/resolution/configuration, warm-up, sample duration, and repeated runs. Keep the user's visual settings unchanged.

## Next engineering steps

- Verify the latest CI run for the CMake change and inspect native configure/build logs.
- Add a dedicated native test for the swap-counter instrumentation transformation or extract the instrumentation into a VOID-owned, testable patch script without making GLFW's build graph fragile.
- Trace GLFW's actual EGL swap call sites and error propagation; do not treat a successful EGL swap as proof of display presentation.
- Review EGL provider lease lifecycle, error paths, and thread ownership against Agent 6/7 contracts.
- Build a reproducible benchmark protocol and instrumentation matrix separating swap rate, CPU frame submission time, GPU timing availability, stutter and thermal state.
- Continue only with evidence-backed changes that preserve all existing renderers and graphics quality.

## Change safety

No force push, branch creation, reset, release, app version change, Minecraft graphics setting change, or deletion of third-party dependencies was performed.
