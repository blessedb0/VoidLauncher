# VOID Laucher — Agent 9 Progress

Updated: 2026-12-31
Repository: `blessedb0/VoidLauncher`
Required branch: `void-launcher`
Mission state: IN PROGRESS — audit checkpoint

## Repository and concurrency checkpoint

- Confirmed the required branch `void-launcher` exists.
- Read-only inspection of the live branch was performed through GitHub.
- Latest observed commit at the start of this checkpoint: `f2787e00a1b5dc42f3eb7b5bbfe6356f877b4603` (`Remove PRIVACY_POLICY_ru.md`, 2026-12-31 02:28:53Z).
- Immediately preceding commits include privacy-policy edits. These are unrelated to Agent 9 and were left untouched.
- No parallel branch was created. No force update, reset, release, APK publication, or application-version change was made.
- `docs/AGENT_1_PROGRESS.md` is absent at this branch state. Agent 1's current implementation handoff is represented in native source and `docs/MOJOEXEC_API_MAP.md`; protected Mesa/renderer files remain out of scope until a direct handoff is available.
- Agent 2, 4, 6, 7 and 8 records were inspected. Agent 1 remains owner of primary Mesa/native renderer implementation; Agent 2 owns Android architecture/integration; Agent 5 owns execution/QA; Agent 6 owns JVM startup; Agent 8 owns graphics integration/performance review.
- GitHub's remote file API was used; there is no local checkout or local working tree in this execution environment. Consequently, local Gradle/CMake builds, emulator execution, Logcat and physical-device testing are unavailable here.

## Mission A — VOIDExec audit

### Architecture already present

The live CMake graph defines `libvoidruntime.so` from VOID-owned modules, including:

- `void_runtime_android_namespace.c`
- `void_runtime_loader_api.c`
- `void_runtime_gles_client.c`
- `void_runtime_vulkan_loader.c`
- `void_runtime_vulkan_config.c`
- `void_runtime_paths.c`
- `void_runtime_affinity.c`
- `void_runtime_provider.c`
- `void_runtime_loader_backend.c`
- `void_glfw_loader_adapter.c`
- VOID JNI bridge sources for display, paths, environment and Vulkan configuration.

CMake also builds `libvoidlinkerhook.so` and, on arm64, `libvoidfopenhook.so`. Java exposes these capabilities through `git.artdeell.voidruntime.VoidRuntimeBridge`.

This is meaningful VOID-owned implementation, not merely renamed MojoExec code. However, the build still adds the MojoExec subdirectory and links it to `voidruntime`; GLFW/SDL/LWJGL retain compatibility call paths. The submodule and its compatibility APIs remain active.

### Component migration matrix

| Component | Existing VOID implementation / evidence | Current status | Remaining gate |
|---|---|---|---|
| Android linker namespaces | `void_runtime_android_namespace.c`; runtime symbol resolution; namespace creation/linking; fail-closed errors | IMPLEMENTED; NOT device-validated | Android/OEM/API-level matrix; private linker API availability and namespace semantics |
| EGL loader | `void_runtime_loader_api.c`, GLFW adapter and isolated namespace path | PARTIAL / compatibility retained | Validate app and isolated providers, independent handle lifetime, System ANGLE and all renderer paths |
| GLES client | `void_runtime_gles_client.c`; isolated client loader and JNI preparation | IMPLEMENTED; NOT device-validated | System ANGLE, LTW, GL4ES, Mesa and external ANGLE runtime matrix |
| Vulkan system loader | VOID loader API routes system loader acquisition | IMPLEMENTED; NOT device-validated | Android build and renderer/device validation |
| Custom Vulkan driver | `void_runtime_vulkan_loader.c`; isolated driver namespace, unique `libvoidvk.so`, hooks | PARTIAL / compatibility retained | Turnip/Zink and custom-driver device validation; verify all caller fallbacks |
| Driver namespace | VOID namespace provider | IMPLEMENTED; NOT device-validated | Android/OEM compatibility and failure-path tests |
| Linker hook | `libvoidlinkerhook.so`, `void_runtime_vulkan_hook.c` | IMPLEMENTED; NOT device-validated | ARM64 Android symbol/interposition and real driver validation |
| QGL / fopen hook | `libvoidfopenhook.so` on arm64; VOID config callback | IMPLEMENTED; NOT device-validated | Adreno/QGL real-device validation; ensure failure cleanup |
| JNI bridge | `VoidRuntimeBridge` and VOID native JNI modules | PARTIAL | Audit all remaining MojoExec JNI consumers and prove no legacy JNI method is required |
| CPU affinity | `void_runtime_affinity.c`, opt-in state, GLFW/SDL call-site migration | IMPLEMENTED; NOT device-validated | Verify sysfs restrictions, thread scope and unsupported-device behavior |
| Native library paths | `void_runtime_paths.c` and JNI | IMPLEMENTED | Verify all runtime consumers and path lifetime across session changes |
| Handle/reference lifecycle | Caller-owned loader references and provider leases in loader API | PARTIAL | Full repeated-session, failed-init and shutdown stress tests |
| Build integration | CMake target and pinned-source patch integration | PARTIAL | Remove active MojoExec build/link only after compatibility call sites are migrated and validated |

### Verified compatibility boundary

The source documentation and current integration show these remaining MojoExec-dependent routes:

1. Isolated EGL/GLES compatibility acquisition when the VOID provider path fails or a provider still relies on the legacy namespace route.
2. Custom Vulkan compatibility orchestration/fallback where VOID loading fails.
3. GLFW/LWJGL loader fallback functions still reference the MojoExec acquisition API.
4. CMake still calls `add_subdirectory(mojoexec)`, links the compatibility target and applies version-pinned patches to its source.
5. Legacy JNI adapters remain part of the pinned MojoExec interface.

These are functional dependencies, not cosmetic strings. They must not be removed until every consumer has a validated VOID route. The pinned upstream source is MIT-licensed according to the existing audit; retain its notices while any code remains or is adapted.

### Immediate technical risks to resolve

- The namespace implementation resolves Android linker namespace symbols dynamically. Its private/platform-dependent behavior must be treated as capability-gated and tested across API/OEM variants; host tests cannot establish Android namespace correctness.
- The custom Vulkan path has process-lifetime state and currently rejects changing an already-loaded driver configuration without restarting. This contract must be surfaced clearly to callers and validated for failed initialization/cleanup.
- The loader API and its adapter/namespace objects have different ownership lifetimes. Repeated launch, failed acquisition, failed adapter reset and process shutdown require dedicated stress tests.
- Existing documentation records native host tests for selected cases, but no physical Android renderer matrix is established by the inspected records.

## Mission B — Dynamic Loading Experience audit

The initial audit below records the pre-integration state. It is superseded by the first-frame implementation record near the end of this document.

The exact Android launcher/GameActivity/renderer source paths and current window-readiness callback have not yet been established from the available remote file lookups. A decorative Activity or timer-driven progress screen would violate the mission contract, so no such implementation was added.

Required integration contract before implementation:

1. Start presentation from the actual user-triggered launch transaction, after the launcher has accepted the start request.
2. Feed state updates from real milestones emitted by the existing runtime/JVM/native pipeline; do not infer completion from elapsed time.
3. Treat graphics initialization, EGL surface creation and GLFW library loading as intermediate milestones only.
4. Close the VOID loading presentation only from a verified signal that the Minecraft window has become visible/presenting frames, coordinated with Agent 1/6/7/8.
5. Preserve existing Activity/Surface ownership and avoid creating a second game surface or replacing GLFW/SDL.
6. Route launch failure through the existing fatal-error/launch-failure path, with deterministic dismissal and resource cleanup.
7. Keep the visual scene as a local, low-memory asset and render it outside the Minecraft graphics pipeline.

The actual Minecraft-window-ready signal is the critical unresolved contract. A JVM-start callback, process-alive check, EGL initialization callback or first attempted swap is not automatically equivalent to a visible Minecraft window. The final signal must be proven against the current GLFW/SDL presentation lifecycle.

## Validation ledger

| Level | Mission A | Mission B |
|---|---|---|
| 1 — Static source review | PARTIAL — CMake, loader API, namespace loader, Vulkan loader and Java bridge inspected | NOT STARTED — launch Activity and surface handoff source path unresolved |
| 2 — Unit tests | Existing host-test coverage is documented by prior agents; not executed in this checkpoint | NOT STARTED |
| 3 — Native host tests | Prior Agent 1/API-map records report selected tests passing; not rerun here | NOT STARTED |
| 4 — Android build | NOT RUN | NOT RUN |
| 5 — APK install | NOT RUN | NOT RUN |
| 6 — App launch | NOT RUN | NOT RUN |
| 7 — JVM launch | NOT RUN | NOT RUN |
| 8 — Graphics initialization | NOT RUN on device | NOT RUN |
| 9 — Minecraft window visible | NOT VERIFIED | NOT VERIFIED |
| 10 — Physical device | NOT RUN | NOT RUN |

## Files changed

- `docs/AGENT_9_PROGRESS.md` — this audit and evidence checkpoint.

No application source, CMake, submodule pointer, renderer implementation, Gradle configuration, workflow, version, release or APK was modified.

## Next execution targets

1. Obtain the current Agent 1 handoff and confirm the protected renderer integration boundary.
2. Complete the remaining MojoExec consumer inventory in GLFW, SDL, LWJGL and JNI, then map each call site to a specific VOID API or a documented compatibility dependency.
3. Inspect the full VOID loader/namespace/Vulkan cleanup paths and extend the existing native host tests for repeated-session, failure and reference-lifetime behavior.
4. Locate the actual game-launch Activity/service and the GLFW/SDL first-visible-frame lifecycle; define a cross-owner callback contract with Agents 1, 6, 7 and 8.
5. Implement the loading experience only after the readiness event is verified; then run the integrated Android workflow and device tests through Agent 5.
6. Keep both missions IN PROGRESS until the required runtime evidence exists.


## Mission B — confirmed launch/surface lifecycle (continued audit)

The exact launch path has now been located:

- `VoidLauncherActivity.launchSelectedInstance()` starts the existing version/download preparation and eventually opens `VoidGameActivity`.
- `VoidGameActivity.initLayout()` installs `VoidGameView.SurfaceReadyListener`.
- `VoidGameView.start()` creates the configured SurfaceView/TextureView provider.
- `VoidGameView.onSurfaceAvailable()` updates the legacy platform surface and calls `realStart()` for a new session.
- `VoidGameView.realStart()` refreshes display dimensions and starts the JVM launch callback on a dedicated thread.
- `VoidGameActivity.runCraft()` enters `VoidGameRunner.launchGame()`; that call prepares renderer/JVM execution and blocks for the game session.
- `activity_basemain.xml` currently contains a generic translucent black overlay with an indeterminate ProgressBar and two text labels.
- `VoidGameActivity.onPostResume()` currently removes that overlay when `PLATFORM` is no longer a `DummyBackend`.

### Confirmed defect in the loading contract

The existing dismissal condition is not a reliable Minecraft-window-ready event. A non-dummy platform backend is not proof that Minecraft has produced and presented a visible frame. Similarly, `VoidGameView.onSurfaceAvailable()` only proves that Android supplied the host Surface; it occurs before JVM launch and before Minecraft's GLFW window is ready.

Therefore the current loading overlay can be dismissed at a lifecycle/backend transition that is earlier than the required first visible Minecraft frame. The existing UI is also generic and does not satisfy the requested VOID cinematic identity.

### Ownership-safe implementation boundary

The correct completion signal belongs at the renderer/window presentation boundary (GLFW/SDL/EGL successful first presentation), then must be forwarded to the game Activity through a narrow VOID callback. This must be coordinated with Agent 1 (native GLFW/renderer owner), Agent 8 (graphics lifecycle/performance) and Agent 7 (Activity lifecycle). Agent 9 should own the overlay UI and state model, but must not patch their protected native or Activity lifecycle code without a reviewed handoff.

No code change was made to this boundary in this checkpoint because changing the native presentation hook without the current Agent 1/8 handoff could overwrite concurrent work or misidentify a renderer-specific event.



## Updated implementation record — 2026-12-31

The VOID loading visual layer is present in the live branch:
- `activity_basemain.xml` preserves existing view IDs and now renders VOID branding, an indeterminate indicator and local monochrome city artwork.
- `drawable/void_loading_city.xml` is a local vector backdrop sized for landscape composition.
- `docs/VOID_DYNAMIC_LOADING_SCREEN.md` documents the lifecycle boundary.

At the time of this earlier audit snapshot, the Activity still used the `DummyBackend` heuristic. That behavior has since been removed and replaced by the first-successful-EGL-presentation callback described in the later implementation record. Android/game-frame validation remains pending.

VOIDExec architecture findings:
- The existing provider and GLFW adapter contracts are implemented in source.
- The generic loader backend supports only app-namespace EGL and system Vulkan; it explicitly rejects isolated EGL and custom Vulkan.
- Isolated EGL and custom Vulkan currently use separate VOID loading paths.
- The Android CMake graph still builds MojoExec as a compatibility target; `mojort` and `SDL3-shared` link against it, while MojoExec links against `voidruntime`. `voidruntime` itself does not link against MojoExec. MojoExec independence is NOT MET.
- Android/device validation is unavailable in this remote GitHub-only execution environment. No build, APK install, device launch, renderer matrix or physical-device result is claimed.

Detailed architecture, API and migration matrix:
- `docs/VOIDEXEC_ARCHITECTURE.md`
- `docs/VOIDEXEC_API.md`
- `docs/VOIDEXEC_MIGRATION_MATRIX.md`

No protected Mesa implementation, commercial version, release, APK, branch or other agent-owned renderer source was changed.


## Follow-up implementation — Vulkan diagnostic determinism

Updated: 2026-12-31.

- Static review found the lower-level Vulkan entry points did not reset a caller-provided diagnostic buffer before execution. The public loader wrapper cleared it, but direct callers of `void_runtime_vulkan_preload_driver` or `void_runtime_vulkan_acquire_handle` could still observe stale text after a successful operation.
- Added bounded-buffer clearing at entry to both Vulkan functions. Null buffers and zero capacity remain valid; return values remain authoritative.
- Extended `void_runtime_loader_api_test.c` to seed stale diagnostic text and assert it is empty after successful system Vulkan acquisition through both the wrapper and lower-level API.
- Updated `docs/VOIDEXEC_API.md` with the direct Vulkan diagnostic contract.
- Source commit: `3c8dd86eae56a0240f796d86775da79694f68c11`.
- Test commit: `fee66a1025c54f8cb2afa17d890f6e90f838f27e`.
- Documentation commit: `2bda4af5e5cd06e9f26255ecb600894747ff70a8`.
- Native host workflow is expected to run from the test-source push. Its result is not yet claimed here.
- This change does not alter renderer selection, Android namespace fallback behavior, graphics settings, version, release, or APK packaging.

Mission A remains IN PROGRESS: the diagnostic fixes do not remove the remaining MojoExec compatibility dependencies. Mission B now has an implemented first-successful-EGL-presentation signal; integrated Android and real Minecraft-frame validation remain pending.


## Follow-up implementation — Vulkan namespace allocation failure safety

Updated: 2026-12-31.

- A second failure-path review found that the custom Vulkan driver namespace was created before allocating its process-lifetime path snapshot. If that allocation failed, the Android namespace remained alive but the loader had no trustworthy record of the path it represented; every retry then rejected the existing namespace because its snapshot was null.
- The path snapshot is now allocated before namespace creation. If allocation fails, no namespace is created. If namespace creation fails, the temporary snapshot is freed. Once creation succeeds, the snapshot is committed alongside the process-lifetime namespace.
- Source commit: `eec1f63c754ea16f18ed168a271e2dbe1e0c8d20`.
- This is a static failure-path correction. The host test suite excludes Android-only namespace execution, so this exact allocation-failure path is not host-tested. The Android NDK build and device custom-driver path remain separate validation gates.
- No namespace fallback, renderer behavior, graphics setting, app version, release, APK or protected renderer source was changed.


## Validation result — Vulkan diagnostics and native runtime suite

Updated: 2026-12-31.

- Native host workflow `52896585033` passed on test commit `fee66a1025c54f8cb2afa17d890f6e90f838f27e`. It compiled and ran the loader API test containing stale-diagnostic reset assertions for both the public Vulkan wrapper and direct Vulkan handle acquisition.
- Native host workflow `52896838123` passed on source commit `eec1f63c754ea16f18ed168a271e2dbe1e0c8d20`. All provider/adapter tests, GLFW provider patch validation, EGL swap instrumentation, SDL compatibility patch validation and pinned MojoExec namespace patch validation passed.
- These are host-side C tests and source-patch checks. They do not execute Android-only linker namespace creation, QGL interception, custom Vulkan driver loading, Android NDK packaging, or physical-device renderer startup.


## Follow-up implementation — Vulkan acquisition diagnostics

- The direct system Vulkan acquisition path previously returned a null handle from `dlopen("libvulkan.so")` without copying `dlerror()` into the caller's diagnostic buffer. The wrapper filled a generic message, but direct callers did not receive the platform diagnostic.
- The custom-driver path also ignored a mutex-lock failure when reading the initialized primary namespace. It now fails closed with a bounded diagnostic instead of reading shared state without the lock.
- Added the system-loader failure diagnostic and explicit lock failure handling.
- Source commit: `b3d747b727c93131da557ad01a3b953d2909a437`.
- API documentation commit: `3cc51439f96226ee290ce620809e64e0157edc33`.
- These branches require Android/runtime or injected failure testing; the existing host suite exercises successful system loading and non-Android custom-driver rejection, not Android mutex failure.


### Follow-up native validation — system Vulkan error path

- Native host workflow `52896987239` passed on source commit `b3d747b727c93131da557ad01a3b953d2909a437`.
- The full native provider/adapter suite and all pinned GLFW, EGL instrumentation, SDL and MojoExec compatibility patch checks passed.
- The host fixture exercises the normal system Vulkan success path and the non-Android custom-driver fail-closed path. It does not force an actual system `dlopen` failure or Android mutex failure; those two newly improved diagnostics remain source-reviewed rather than fault-injection-tested.


## Host fault-injection coverage — system Vulkan loader failure

- Extended `void_runtime_loader_api_test.c` with a linker-wrapped `dlopen` seam. The fixture redirects only the direct `libvulkan.so` acquisition to a deliberately missing test library while leaving other module loads unchanged.
- The test seeds the diagnostic buffer with stale text, forces the system Vulkan load to fail, and asserts that the call returns null with a new non-empty diagnostic rather than stale text.
- Test source commit: `2fd75908bf1859d8456cd81b1c4e073ea0279618`.
- Host test link-script commit: `cf727f5bfff5498836ef5472f24afb4f8b41ecc5`.
- The new fault-injection case awaits the native host workflow; no result is claimed until that run completes.


### Host fault-injection result

- The first test-only push `2fd75908` exposed a fixture integration issue: the test's `__real_dlopen` wrapper had not yet been linked with GNU ld's `--wrap=dlopen` option. The failure was in the test harness link command, not in the runtime source.
- Added `-Wl,--wrap=dlopen` to the native host-test command in commit `cf727f5bfff5498836ef5472f24afb4f8b41ecc5`.
- The complete native workflow `52897276599` then passed, including compilation and execution of the injected system Vulkan failure case and all provider/adapter, GLFW, EGL, SDL and MojoExec patch checks.
- Updated the migration matrix in commits `564b2db07b54604e1ee4ac7bc75987faf80cf70`, `9e1bea987febfcee7ff1c0e7d23eef13913e1bef` and `d9c3e62c03a499702ede01298521dd9560ba330a` to identify the remaining GLFW, SDL, LWJGL and JVM compatibility consumers and preserve their ownership boundaries.


## Extended Vulkan failure regression

- Expanded the host fault-injection test to exercise both `void_runtime_loader_open_vulkan()` and the direct `void_runtime_vulkan_acquire_handle()` when the system loader fails.
- Each path starts with a stale diagnostic string and must return null with a fresh non-empty error.
- Test commit: `be2396f16bd35a87a6bb1f7f606d3a4f9fab3c17`.
- The earlier complete native workflow passed the direct-call case; this additional wrapper assertion awaits its own workflow result.


## Dynamic loading handoff contract refinement

- Added a concrete proposed first-presentation event contract to `docs/VOID_DYNAMIC_LOADING_SCREEN.md`: one-shot per-window generation, successful current-window presentation, stale-session rejection, render-thread nonblocking delivery, UI-thread dispatch, and independent launch-failure/teardown paths.
- Recorded a source-level integration constraint: current GLFW instrumentation captures the `eglSwapBuffers` result only when opt-in FPS profiling is enabled; normal builds discard it. A future first-frame callback must capture success in normal builds without adding per-frame timing or JNI overhead.
- Documentation commits: `0339ca37d93bf27b615532059a73fec7551076fe` and `59aa8490ad76fd1416d4fef74288ca554336357a`.
- No renderer-owned GLFW patch, Activity dismissal logic, or JNI callback was changed; Agent 1/8/7 ownership coordination remains required.


### Final Vulkan diagnostic regression result

- Native host workflow `52897406868` passed on test commit `be2396f16bd35a87a6bb1f7f606d3a4f9fab3c17`.
- The host suite compiled and ran the added injected failure assertions for both the public Vulkan loader API and the direct system Vulkan handle API, then passed all provider/adapter and pinned integration checks.
- The earlier intermediate run `52897265908` failed only because it executed between the test-source and linker-wrap script commits; the corrected combined harness passed in `52897276599`, and the expanded wrapper/direct assertions passed in `52897406868`.


## Integrated Mesa candidate build evidence

- Mesa integration candidate workflow `52896560637` completed successfully on source SHA `3c8dd86eae56a0240f796d86775da79694f68c11`.
- Java unit tests passed, the launcher APK was built with the VOID Mesa candidate, the AAR payload audit passed, and the candidate APK/audit artifacts were uploaded.
- This validates the integrated Android APK build and payload audit at that source revision. It does not validate the later Vulkan namespace allocation/diagnostic changes (`eec1f63`, `b3d747b`), Android emulator install, JVM launch, Minecraft first frame, or physical-device rendering.
- No release was published by this candidate workflow.


## Dependency graph documentation correction

- Rechecked the live `app_void/src/main/jni/CMakeLists.txt` target edges and corrected the architecture/progress documentation: `mojort` and `SDL3-shared` link to the MojoExec compatibility target; MojoExec itself links to `voidruntime`; `voidruntime` does not link back to MojoExec.
- The MojoExec subdirectory, pinned-source patching and compatibility target remain active, so overall independence is still incomplete.
- Documentation commits: `def66f0de291e6288c9d0c0da0d406ea93eab9d3` and `2b2bc4e73dbce526c7fe2d8c00a3ad543caf4595`.


## First-frame presentation integration — implementation committed

Updated: 2026-12-31.

- Added void_runtime_first_present_jni.c and its public C header. The JNI bridge registers the active VoidGameActivity using a weak global reference and a monotonically increasing session generation; teardown clears only the matching generation.
- Added VoidRuntimeBridge.beginGameSession() / endGameSession() and a generation-checked onVoidFirstFrameFromNative() callback in VoidGameActivity.
- Removed the old onPostResume() heuristic that dismissed the overlay merely because PLATFORM was no longer a DummyBackend.
- The overlay now dismisses only after the successful first EGL presentation event, and only when the matching Activity is resumed. Duplicate lifecycle callbacks are guarded; view removal is safe if its parent has already detached.
- Added a separate idempotent CMake patch, apply-glfw-first-present.cmake, after the existing swap instrumentation. Both normal and profiling builds notify only after a successful eglSwapBuffers; the callback is delivered once per game session. After delivery, the native hot path is reduced to one atomic pending-state read.
- The GLFW target already links voidruntime; no new DSO dependency was introduced.
- Added check-glfw-first-present-patch.sh and wired it into the native provider workflow. Host patch validation passed in run 52972722032 on commit 453d5adb3bb8ba199ee722a2d40c4b42490b3540.
- Implementation commits include d12630f, 0dc122f, 6a5ba6f, fbb7a52, 2d1f659, dded53e, 9f4b212, c46dfb0, and 15c9897.

### Remaining validation

- The Android NDK build must compile the JNI bridge and the patched GLFW source in all configured ABIs.
- An actual Minecraft launch must confirm the first successful GLFW EGL swap is the first visible game frame for the supported renderer paths. The debug loading-preview Activity is only a UI fixture and does not prove game-frame timing.
- Android 15 emulator QA previously reached the debug loading-preview Activity, but uiautomator dump timed out because Android's first-use immersive-mode confirmation dialog covered the preview. The workflow now marks immersive confirmations as acknowledged before launching the preview; this fix awaits a fresh integrated run.
- No APK, release, renderer-device test, or Minecraft first-frame success is claimed yet.


## Android namespace loader diagnostic isolation

- Cleared the thread-local dlerror state immediately before both Android namespace load entry points: normal android_dlopen_ext and the private unique Vulkan-loader load. A failed load now reports the diagnostic generated by that exact attempt instead of a stale earlier linker error.
- The native provider workflow for the change is pending; Android-only behavior is not yet device-tested.
- Source commit: 7edfe4df3e05656fff22fc7a63c36c415851026d.

## First-presentation patch compile coverage

- Extended the host fixture to compile the transformed GLFW swap function in both normal and VOID_ENABLE_FPS_COUNTER modes, in addition to verifying success gating and second-application idempotency.
- The first expanded fixture run exposed an unused test-fixture variable under -Werror; the fixture now exercises the variable just as the real profiler does.
- Corrected test commit: 0e1d7f4d9218ca1cbb4537614677398a762fb316. The rerun is pending; no pass is claimed yet.


### First-presentation patch host validation — passed

- Native provider workflow `52973368077` completed successfully on commit `0e1d7f4d9218ca1cbb4537614677398a762fb316`.
- The first-presentation fixture now verifies the success-gated call sites, applies the patch twice with an unchanged source hash, and compiles the transformed GLFW function in both normal and FPS-profiling configurations with `-Wall -Wextra -Werror -pedantic`.
- Earlier fixture failures (`52973309865`, `52973331390`) were limited to an unused local profiler-state variable in the test fixture. The corrected fixture uses that state and the complete native workflow passes.
- This is host patch/compile validation only. The JNI bridge and Android-specific CMake integration still require the pending integrated Android build, and a real Minecraft first frame remains unverified.


### First-presentation JNI host regression — passed

- Added a real JVM/JNI host harness that loads the production first-presentation JNI source, creates a detached native worker thread, and verifies that the worker attaches to the JVM and delivers the callback.
- The regression verifies one-shot delivery, increasing session generations, stale teardown rejection, and suppression after matching session teardown.
- Native provider workflow `52973903115` completed all steps successfully, including provider/adapter tests, GLFW provider patch validation, EGL swap patch compilation, first-presentation patch compilation in normal and profiling modes, the JNI worker-thread/session test, SDL compatibility patch validation, and the MojoExec namespace patch validation.
- The test validates JNI lifecycle and callback delivery on a host JVM. It does not replace Android NDK compilation or real Minecraft/device presentation validation.
- JNI test commits: `697c6f1bba5374743f93ee278fff3512d30a0a6f` and workflow integration `28b2e1efcae74c20e3c8ebc86f8206350d0c94a8`.


### First-frame callback hardening

- Marked the Activity callback with AndroidX Keep so R8 cannot strip or rename the JNI-resolved method.
- Callback registration failure now aborts the game Activity with a clear toast instead of allowing a permanent loading overlay.
- Renderer/bootstrap exceptions now transition the loading layer to a startup-failure status before the error dialog is presented.
- Added native weak-reference cleanup when the Activity is collected, preventing repeated JNI retries after the callback target no longer exists.
- Added overflow-safe session generation rollover. The Android-specific AttachCurrentThread signature is selected under __ANDROID__, while host JVM builds use the host JNI C signature.


- Added explicit default symbol visibility to the first-presentation C API declaration so the shared GLFW target can resolve the callback even if runtime visibility defaults change.
- Added AndroidX Keep to both JNI entry points on VoidRuntimeBridge as well as the Activity callback, protecting the native symbol names and Java callback method from R8 shrinking/obfuscation.


### Native callback cleanup validation

- Native provider workflow `52974275093` passed on commit `3df4781fc10e16aa328f5a4071ecf226f289802b`, including the production JNI source host test, one-shot delivery, session replacement, stale teardown and worker-thread attach/detach.
- The JNI bridge class itself is now annotated Keep as well as its native entry points, preserving the class name required by exported JNI symbol lookup.
- The current Android build remains the required gate for NDK-specific compilation and APK symbol audit.


### Emulator loading-preview QA reliability

- The previous emulator fixture used UIAutomator's idle wait to inspect an Activity with an indeterminate progress animation and immersive mode. This made the test depend on system UI idle detection rather than the actual preview contract.
- The debug preview now emits a unique readiness log only after verifying the loading overlay, progress indicator and z-order. The workflow checks that marker, the resumed Activity and a valid landscape screenshot.
- Replaced the blocking `am start -W` path with a nonblocking Activity start plus a bounded 15-second resumed-Activity poll. The workflow also acknowledges Android's first-use immersive-mode confirmation before the preview starts.
- This workflow correction is committed but still awaits a fresh Android 15 emulator run. The older in-flight run uses the previous script and has not yet produced a final result.


### Android 15 emulator image adjustment

- The previous Android 15 emulator evidence showed system-server and Google Play Services startup timeouts under QEMU TCG, followed by an `am start -W` timeout even though the preview Activity process became visible.
- The emulator QA now uses the lean AOSP `default` system image instead of `google_apis`; the launcher loading-preview check does not require Google Play Services. This reduces unrelated background services and avoids making the test depend on UI idle state.
- The new nonblocking Activity start/resume poll and logcat readiness marker remain in place. A fresh run is still required to confirm the emulator can boot and complete the screenshot check on the hosted runner.


### Full JVM unit-test gate restored

- The integrated Android workflow initially stopped before APK compilation because `ControlData` eagerly built an Android display-dependent `ArrayMap` during class initialization, even when a saved controls model was only being deserialized.
- Removed eager initialization of the expression/conversion helpers. They are now created on first actual layout evaluation, which avoids Android display access during pure model parsing and removes unnecessary startup work.
- Added `VoidControlDataLazyInitializationTest` to lock in the behavior.
- Full `VOID Java Unit Tests` workflow `52976344742` passed on the commit containing the regression test. The prior Android workflow failure on `ControlData` initialization is therefore addressed; the current isolated Android build is validating the complete native/Java APK integration.


### EGL swap success-gate portability correction

- The first integrated Android build reached the real pinned GLFW compile and exposed that `EGL_TRUE` is not declared in this GLFW translation unit. The first-presentation patch's normal branch therefore failed to compile.
- Replaced the new callback's success comparison with the EGLBoolean contract `result != 0`, and aligned the profiling-only success gate with the same portable comparison. Updated both host fixtures to compile without defining `EGL_TRUE`, so the regression catches this class of issue.
- Native provider workflow `52977557672` passed after the correction, including the normal/profiling GLFW patch compilation, JNI worker-thread/session test and all provider/adapter compatibility checks.
- A fresh integrated Android APK build (`52977557762`) is now running against the corrected patch. No APK or device validation is claimed until it completes.
