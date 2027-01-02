
> **Correção de direção do produto (2027-01-01):** a tela dinâmica oficial é exibida após o toque em **Jogar**, durante o bootstrap real do Minecraft Java, com visual inspirado no Minecraft, partículas e efeitos ambientais, até a janela real assumir. A antiga proposta de cidade noturna/futurista/brutalista foi rejeitada e não representa a identidade aprovada do VOID. Fonte obrigatória: `docs/DYNAMIC_LOADING_SCREEN_SPEC.md`. Essa correção de documentação não afirma que a implementação visual ou o fluxo já foram validados no dispositivo.

# VOID Independence Status

Updated: 2026-12-31

## Current estimate: 40.1% (provisional weighted engineering estimate)

This score measures demonstrated VOID ownership of the implementation and delivery chain. It is not a measure of whether Minecraft currently launches, a legal certification, or a GitHub metric.

### Scoring method

Use a weighted average rather than an unweighted mean. UI branding is deliberately limited to 10% so that a custom interface cannot conceal inherited runtime, native, identity or supply-chain dependencies.

| Area | Weight | Completion estimate | Weighted contribution |
|---|---:|---:|---:|
| Product identity and UI | 10% | 88% | 8.80 |
| Java application layer | 20% | 68% | 13.60 |
| Android package identity | 10% | 10% | 1.00 |
| Native layer | 20% | 10% | 2.00 |
| Build and runtime supply chain | 15% | 16% | 2.40 |
| Licensing and provenance | 10% | 48% | 4.80 |
| Verification and release process | 15% | 50% | 7.50 |
| **Total** | **100%** |  | **40.10%** |

Formula: sum(area completion × area weight). The 50% verification estimate is the only subscore raised in this recalculation: the current integrated candidate completed full and no-runtime APK builds plus manifest/version/signature/Mesa payload validation and checksums. Android 15 install/upgrade was still in progress at the latest observation; launcher navigation, instance selection, JVM startup, Minecraft first frame and physical-device regressions remain unverified. No extra credit is awarded for documentation-only commits.

The underlying area estimates originate from the last detailed domain audit and remain provisional until each owner completes a fresh source-level audit. This weighted recalculation replaces the former unweighted/undocumented 36% headline; it must not be interpreted as proof that 40.1% of the runtime is independent.

### Current source and validation boundary

- Required branch: `void-launcher`.
- Latest launch-path code batch: `48d5dc1f8fb7b9626ec0da683d85ec3cc49bdb52` (optional first-frame overlay logging), preceded by the Play handoff and auth-policy changes in `da13d4ac0fdd0161287b107f2dfb8d2aa4730e6c`. Integrated validation for the latest batch is queued; do not infer device behavior from source changes.
- Previous integrated Android candidate: source SHA `f8b1dd63ff2aa9f0428f39b9d0c71098228f594f`, workflow run [53040951788](https://github.com/blessedb0/VoidLauncher/actions/runs/53040951788). The NoBlocklist correction is now on source commit `ce0cd0d871cfd0a7fa4fd87b72cf57fdf97036e2`; Java run [53044048387](https://github.com/blessedb0/VoidLauncher/actions/runs/53044048387) is IN_PROGRESS and integrated Android run [53044048463](https://github.com/blessedb0/VoidLauncher/actions/runs/53044048463) is PENDING. The previous candidate's results do not validate the correction SHA.
- Run 53040951788 passed the Java utility-test step, full APK build, no-runtime APK build, manifest/version/signature/Mesa payload validation, checksum generation and APK uploads. Android 15 install/upgrade was `IN_PROGRESS` at last inspection. Recheck the run before relying on this status.
- Full Java evidence: run [53030794355](https://github.com/blessedb0/VoidLauncher/actions/runs/53030794355), source SHA `c26e0cda34a2e693ea290209e4d9cf364582626c`, inspected JUnit artifact: 69 suites, 331 tests, zero failures/errors/skipped. This is a different source SHA from the Android candidate.
- Native provider/adapter host evidence is recorded on older source SHA `7598016c3ac3ac7380054d66ff137e2fe61f83f5`; it is not a native host-test pass for the current candidate SHA.

### VOID 1.4.5 functional readiness — separate metric

The previous candidate SHA `f8b1dd63` had **4 of 10 release gates passed (40% gate coverage)**, one gate in progress and five not yet validated. This is a checklist count, not a probability that the game will work. The new correction SHA `ce0cd0d` is not yet a validated release candidate; its Java test run is in progress and its integrated Android run is pending.

| Gate | Current evidence | Status |
|---|---|---|
| Java unit-test step | Passed in Android run 53040951788; separate 331-test full-suite evidence is on older SHA c26e0cda | PASS, scope/count to confirm |
| Integrated full APK | Built on candidate SHA f8b1dd63 | PASS |
| No-runtime APK | Built on candidate SHA f8b1dd63 | PASS |
| Manifest/version/signature/Mesa payload and checksums | Validation step and checksum generation passed on run 53040951788 | PASS |
| Native provider host tests on candidate SHA | Latest recorded pass is on older SHA 7598016c | NOT VALIDATED on candidate |
| Android 15 install/upgrade | Run 53040951788 was still executing this step | IN PROGRESS |
| Launcher cold start and critical navigation | No successful current-candidate hierarchy/screenshot evidence | NOT VALIDATED |
| Instance selection, persistence and Play path | ERR-003 and the new ERR-015/016 launch-path fixes require end-to-end device validation; ERR-013 resolver scope is fixed by unit tests | NOT VALIDATED |
| Runtime/JVM bootstrap and real Minecraft window/first frame | No end-to-end game launch evidence | NOT VALIDATED |
| Physical RMX3834 regression (Android 15) | No current physical-device run | NOT RUN |

**Release decision: NOT READY.** A successful APK build is not a functional Minecraft launch. Do not publish 1.4.5, change version metadata, create a tag, or replace an existing release until the required gates pass on the exact candidate SHA and the maintainer authorizes publication.

### Newly re-confirmed blockers

- ERR-013 is fixed for the VOID resolver/unit-test scope: `mergeGameArguments()` now creates a missing parent arguments container/game array and preserves child game arguments; the three regression cases passed in Java workflow 53086943400. Installed Forge/Fabric profile and actual Minecraft Play validation remain open.
- The stale NoBlocklist `-javaagent` invocation was removed from `VoidGameRunner` in commit `ce0cd0d871cfd0a7fa4fd87b72cf57fdf97036e2`. The preference default was confirmed as true when unset; the legacy preference/UI and the conflicting asset-extraction report still need review. Java and Android validation of the correction are pending.
- `.gitmodules` still points GLFW and MojoExec to MojoLauncher; `settings.gradle` still includes `:mojoexec:jni_bindings`.
- `app_void/build.gradle` still declares namespace `git.artdeell.mojo`, application ID `git.artdeell.mjlaunch`, and a MojoLauncher Java 8 runtime archive URL.
- Agent 2's current report says the legacy `mojort` native library remains loaded for compatibility symbols. Map every caller and symbol before removing it.
- ERR-001/002 AWT/renderer source fixes remain unverified on Android 15; source inspection alone does not close them.

The 100% definition below remains unchanged: independent identity, native integrations, reproducible runtime/build supply chain, no required Mojo infrastructure, license compliance, clean clone build, full install/update/login/instance/renderer/controls/Minecraft regression, and accurate provenance disclosure.

## VOID UI, instance and authentication ownership — 2026-12-26

- Migrated authentication/account classes into `git.artdeell.voidlauncher.auth`: account model/store, auth type, background-login contract, Microsoft/Ely.by login implementations, login listener and OAuth token model. Updated the account spinner, launcher activity, game activity and game runner callers.
- Migrated authentication UI, instance editor/profile selector, instance adapters and per-instance content manager into VOID packages.
- Migrated the ten modloader installation-screen classes into `git.artdeell.voidlauncher.instances.install.ui`; the profile selector now opens the VOID-owned Fabric/Forge/OptiFine/Quilt/BTA/NeoForge variants.
- Replaced the generic account widget with `VoidAccountSpinner` and the version/profile widget with `VoidInstanceSpinner`; updated portrait and landscape XML references.
- The instance JSON format, account data paths, login protocol behavior and underlying Mojo utility dependencies were intentionally preserved. These moves establish VOID ownership boundaries but do not claim that every underlying service has been rewritten independently.
- Validation: `VOID Java Unit Tests` run [51903977246](https://github.com/blessedb0/VoidLauncher/actions/runs/51903977246) passed on commit `0eab97a7fef28f0cf591e2cb95d52bfa190cfe81`.
- No integrated APK/NDK build, physical-device test, benchmark or release was performed in this batch.

## Direct VOID authentication and launch contracts — 2026-12-26

- Added `VoidAuthenticationHost` and routed OAuth completion, local-account creation and auth-method selection directly through the launcher activity.
- Removed the login/account-refresh event-bus listeners from `VoidAccountSpinner`; it now exposes direct methods for authorization results, local account creation and account reload.
- The home Play action now calls `launchSelectedInstance()` directly through `VoidHomeHost`. The old `ExtraCore` launch listener remains only as a compatibility adapter for any legacy callers.
- Java unit-test workflow [51904396391](https://github.com/blessedb0/VoidLauncher/actions/runs/51904396391) passed the direct authentication contract; workflow [51904553289](https://github.com/blessedb0/VoidLauncher/actions/runs/51904553289) passed the direct launch-path refactor.
- No integrated APK/NDK build, physical-device regression, benchmark or release was performed.

## VOID file-selector result contract — 2026-12-26

- Added `VoidFileSelectorFragment` under the VOID files UI namespace.
- Migrated `VoidInstanceEditorFragment` from consuming `ExtraCore.FILE_SELECTOR` to the Fragment Result API.
- Kept the historical `FileSelectorFragment` class as a compatibility facade and dual-published the legacy event so un-migrated callers continue to work.
- Validation: Java workflow [51907237587](https://github.com/blessedb0/VoidLauncher/actions/runs/51907237587) passed `:app_void:testFullDebugUnitTest` on commit `ba29b4c4983765cba97ed6a17afde144827ed7d9`.
- No integrated APK/NDK build or device test was performed.

## VOID lifecycle-based instance refresh — 2026-12-26

- Removed `ExtraCore`/global refresh-listener coupling from `VoidInstanceSpinner`.
- Profile data reloads when the spinner attaches and when `VoidHomeFragment` resumes, so returning from the instance editor/install flow refreshes the visible list through Android lifecycle events.
- Java unit-test workflow [51904764089](https://github.com/blessedb0/VoidLauncher/actions/runs/51904764089) passed on commit `3b222e475328c60109f05b82cb45dc7366c8baa6`.
- No integrated APK/NDK build, physical-device regression, benchmark or release was performed.

## Confirmed remaining coupling

- Git submodules: `glfw` and `mojoexec` still use MojoLauncher URLs. `sdl` now points to `libsdl-org/SDL` at a pinned official revision with a VOID-maintained Android gamepad patch. `NoBlocklist` was removed from the tree and build graph.
- Gradle/CI artifacts: the Java 8 runtime archive and LTW AAR still resolve from MojoLauncher infrastructure. Cacio Java 8/17 are built from pinned PojavLauncherTeam source; OpenAL is built from official OpenAL Soft/Oboe source; Mesa is built by the VOID pipeline. The two PojavLauncherTeam portrait SDP/SSP resource artifacts no longer resolve through Gradle; their landscape fallback dimensions are now local resources with the Intuit MIT notice preserved.
- Android identifiers: `namespace git.artdeell.mojo`, `applicationId git.artdeell.mjlaunch`, legacy Java package and provider authorities.
- Legacy game storage fallback: `/games/PojavLauncher`, which needs a safe data migration strategy.
- Runtime distribution implementation is owned by `VoidRuntimeUpdateCoordinator`, `VoidRuntimeDownloader` and `VoidRuntimeSignatureVerifier`; the old `NewJREUtil` and `SignatureCheckUtil` entry points were removed after the caller audit. The feed and signing certificate remain MojoLauncher-hosted.

## Completed separation work (not yet equivalent to full independence)

- VOID-specific application entry point is used by the manifest.
- Removed the obsolete `MojoApplication` compatibility bridge and corrected the executor reference to `VoidApplication`.
- Updated the application log tag to `Void Laucher`.
- Added native submodule revision guards to avoid silently applying reviewed integration assumptions to unexpected source revisions.
- Added provenance, Android identity, package visibility and dependency migration audits.
- Removed the non-essential NoBlocklist submodule and all known Gradle/settings/CMake references; normal Minecraft server blocklist behavior is restored.
- Made the native EGL swap-rate counter opt-in (`VOID_ENABLE_FPS_COUNTER=OFF` by default), avoiding its per-frame timing overhead in normal builds.
- Moved the optional big-core CPU-affinity control used by GLFW from MojoExec into the VOID-owned `libvoidruntime.so`; the existing user preference remains unchanged. This source migration has not yet passed a full build/device test.
- Migrated task-progress state and listener dispatch into `git.artdeell.voidlauncher.progress.VoidProgressManager`; the old `ProgressKeeper`, listener and downloader-wrapper compatibility classes were removed after migrating their final active consumer.
- Replaced stale `MojoApplication.sExecutorService` references across 24 Java source files with the existing `VoidApplication.sExecutorService`, restoring the executor call sites to the VOID application owner.
- Migrated the AWT activity, view, backend and JNI bridge into `git.blessed.voidlauncher.awt`; the native target/library is now `voidawt` / `libvoidawt.so`.
- Replaced Mojo JitPack Cacio dependencies with local Gradle builds from pinned PojavLauncherTeam Cacio Java 8 and Java 17+ sources, including a guarded compatibility patch for the optional internal `IgnorePaintEvent` class.
- Replaced the Mojo-hosted OpenAL AAR with a local OpenAL Soft/Oboe source build; the candidate APK audit confirmed all four ABI libraries and license assets.
- Switched Mesa acquisition to the VOID-controlled Mesa 26.3.2 artifact and removed the obsolete MojoExec link from the official SDL target. Integrated Android validation is pending.

## VOID settings and launcher-surface ownership — 2026-12-26

- Moved the five settings fragments into `git.artdeell.voidlauncher.ui.preferences.screens`.
- Moved the custom seek-bar and part-file-cache preferences into `git.artdeell.voidlauncher.ui.preferences.widgets`; updated all six preference XML screens to instantiate the VOID classes.
- Moved the home and store fragments into `git.artdeell.voidlauncher.ui.home` and `git.artdeell.voidlauncher.store.ui`, updating the activity, layouts, local-login and profile-selection callers.
- Added `VoidHomeHost`; the home fragment now delegates launch and account-refresh actions to its host rather than calling `ExtraCore` itself. The activity retains the compatibility adapter while the broader event bus migration remains future work.
- Updated `MineButton` to preserve explicitly declared per-screen VOID backgrounds and text colors, using a dark monochrome default only when no screen-specific treatment exists.
- `VoidMiscPreferences` now uses the VOID permission-host contract instead of depending directly on `LauncherActivity`.
- Validation: GitHub Actions run 51901797249 passed ` :app_void:testFullDebugUnitTest` on commit `c15de4d4be9a2cc6c4bd39ae4afa89dbb556e93f`. This is Java unit-test/compile validation only; no integrated APK build, NDK build, physical-device test or release was performed.

## VOID provider and signed-runtime security integration — 2026-12-26

The Agent 2/3 native provider work has been adapted and connected to the existing Android GLFW build path:

- Added VOID-owned provider and loader-backend implementations plus the GLFW loader adapter and opaque per-acquisition leases under app_void/src/main/jni/voidruntime.
- The adapter keeps EGL app-namespace and Vulkan system-loader modes explicit, rejects unsupported isolated modes, and retains lease tombstones until adapter destruction so duplicate releases can be rejected safely.
- The Android GLFW integration now acquires/releases EGL and Vulkan through the VOID adapter. Explicit isolated EGL and custom Vulkan driver requests continue through the established MojoExec path; no silent fallback is introduced.
- The root CMake target compiles the provider/backend/adapter into libvoidruntime.so, links dl, and applies the guarded integration script only after the existing GLES patches.
- Added native host tests for provider/adapter lifecycle, pointer reuse with unique leases, duplicate release, fail-closed modes and concurrency. The CI patch-check script also initializes the pinned GLFW submodule, applies the existing GLES adaptation, runs the production CMake integration script and checks the resulting diff.

Agent 1's runtime-security primitives are also integrated:
- Added strict VOID runtime manifest parsing and detached RSA signature authentication.
- Added monotonic release-sequence policy and a persistent, atomic sequence store that commits only after the install callback succeeds.
- Reused the existing Apache Commons Codec dependency for Base64 on the app's minimum Android API level rather than relying on java.util.Base64.

Validation:
- GitHub Actions run 51898542659 completed successfully: native provider/adapter host tests and the GLFW integration script both passed, including git diff --check.
- GitHub Actions run 51897911136 completed successfully: gradle :app_void:testFullDebugUnitTest passed, including the manifest, authenticator, sequence policy/store and runtime-manager concurrency tests.
- Android build run 51898433950 stopped at the pre-existing Mesa artifact retrieval step before CMake/NDK configuration. Therefore the GLFW integration is host-validated and wired into CMake, but is not yet Android-compiled or device-tested.
- The active runtime updater has deliberately not switched to the new manifest path: VOID still needs its own published runtime feed, production signing key and artifact pipeline. The existing Mojo feed/certificate remain in use until that replacement is available.

The overall estimate moves from 29% to 30%. The native layer moves from 5% to 9%, the Java application layer from 46% to 48%, and verification from 35% to 38%. These are conservative source-and-host-validation estimates, not proof of a working Android APK. No release was created.

## AWT, Cacio, OpenAL, Mesa and SDL migration — 2026-12-28

- AWT Java classes now live under `git.blessed.voidlauncher.awt`; manifest, layout references, Java callers and JNI export names were updated. CMake now builds the VOID-owned `voidawt` target as `libvoidawt.so`.
- Cacio Java 8 and Java 17+ no longer use MojoLauncher JitPack coordinates. The repository builds directly from pinned `PojavLauncherTeam/caciocavallo@9ba6264d8c5d8d78060159256c1523fa8721b840` and `PojavLauncherTeam/caciocavallo17@d4553e56890cb0fedd76807725d468d054eb7df8` submodules. The build patches the AWT library name to `libvoidawt.so` and handles the optional `sun.awt.event.IgnorePaintEvent` type without a hard compile-time dependency.
- Java unit tests passed on run [52226407696](https://github.com/blessedb0/VoidLauncher/actions/runs/52226407696). Native provider host tests passed on run [52226917253](https://github.com/blessedb0/VoidLauncher/actions/runs/52226917253).
- OpenAL Soft/Oboe are built locally from pinned official source; a prior candidate APK audit confirmed all four ABI libraries and corresponding license assets. In-game audio remains untested.
- Mesa 26.3.2 is now acquired from the VOID-controlled build pipeline (run `52063206568`, pinned SHA-256 in `.github/workflows/android.yml`), not from MojoLauncher. Its static packaging/ELF audit is documented in `MESA_VOID_MIGRATION.md`; device runtime validation remains pending.
- SDL remains pinned to official `libsdl-org/SDL`; the obsolete SDL-to-MojoExec include/link was removed from the app CMake target. The integrated Android build is the validation gate for this removal.
- Full Android APK build run [52226917264](https://github.com/blessedb0/VoidLauncher/actions/runs/52226917264) and Mesa integration candidate run [52226917255](https://github.com/blessedb0/VoidLauncher/actions/runs/52226917255) are in progress on the current branch. No physical-device AWT, audio, renderer or Minecraft launch test has been completed. No release was created.

## Definition of 100%

Do not mark the project 100% independent until all of the following are true:

1. The app's own Java/Kotlin namespace, Android ID strategy and provider authorities are intentionally VOID-owned and migrated without data loss.
2. Native integrations are implemented and maintained by VOID, or are cleanly consumed as independent third-party upstreams with no Mojo-hosted code dependency.
3. Build and runtime artifacts are sourced from reproducible, documented and license-compliant pipelines controlled by VOID where appropriate.
4. No active build, runtime update, download, or required feature depends on MojoLauncher infrastructure.
5. All third-party notices and source/license obligations are satisfied; no unlicensed code is copied or relabeled.
6. A clean clone including submodules can build from scratch, and the resulting APK passes install/upgrade, login, instance, renderer, store, controls and Minecraft launch regression tests.
7. The repository's description, documentation and release notes accurately disclose project history and third-party origins.

See [the detailed external dependency inventory](EXTERNAL_DEPENDENCIES.md) for the full source and build supply-chain map.\n\n## Next highest-value engineering step

The Java-managed runtime implementation is now VOID-owned, but its active feed and signing trust root are still Mojo-hosted. The next high-value step is to build a reproducible VOID-controlled runtime distribution and signing pipeline, while separately rebuilding the packaged Java 8 artifact. In parallel, complete a clean Android/NDK build and device regression before counting source-only native migrations.


## Update after SDL and affinity migration (2026-12-25)

The SDL submodule now resolves to official `libsdl-org/SDL` at commit `c63845bd49c5a7667d1de0f6134f85ed1ccc8889`, not the MojoLauncher downstream. A small, reviewable VOID patch preserves Android physical-gamepad activation without disabling emulated touch controls during subsystem initialization. The SDL target no longer links directly to MojoExec.

The optional CPU-affinity control was also moved into the VOID-owned `libvoidruntime.so`; the existing preference is preserved and is not forced on. These source changes have not yet passed a full APK build or device regression test, so the percentage increase is modest and provisional.


## Detailed native dependency audit (2026-12-25)

The exact MojoExec API and GLFW fork history are now documented in:
- [MojoExec API map](MOJOEXEC_API_MAP.md)
- [GLFW migration analysis](GLFW_MIGRATION_ANALYSIS.md)

The pinned MojoExec Java binding declares seven native methods. Only the affinity control has been moved to VOID-owned code. Six JNI methods and the C ABI remain active: EGL preparation, display parameters, native library path, custom Vulkan driver configuration, QGL config path and Vulkan preload. The native library also provides Android linker namespace handling and custom Vulkan loader/driver isolation. It is therefore a functional runtime dependency, not just a branding artifact.

The GLFW submodule is a heavily adapted Android fork, not stock GLFW with a small Mojo patch. Its history includes Android surface/window lifecycle, input, gamepad, keyboard/IME, clipboard, Vulkan and EGL behavior. The current final commit adds the MojoExec affinity hook, but earlier commits carry required platform integration. A direct switch to upstream GLFW is unsafe until these changes are reconstructed and tested as a VOID-maintained patch series.

No additional code migration was made during this pass; changing the submodule or deleting MojoExec without a replacement would risk breaking game startup and renderers. The independence estimate remains 23% pending functional implementation and validation.


## Display metadata decoupled from MojoExec (2026-12-25; unvalidated)

The app-level display metadata path has been moved to the VOID-owned runtime bridge. `GameView` calls `VoidRuntimeBridge.setDisplayParams`; GLFW's Android synthetic monitor reads the values from a mutex-protected VOID native state object. This removes one Java-to-MojoExec setter call and one GLFW read dependency on MojoExec's render-spec struct. The forced-GLES state has moved to VOID process configuration. The remaining MojoExec EGL/Vulkan loader functions and native linker integrations are still active. The change has not yet passed a clean build or device test, so the overall independence estimate remains 23% pending validation.


## Additional native decoupling: GLES context specification (2026-12-25; unvalidated)

GLFW's Android window backend now receives forced GLES selection/version through VOID process configuration instead of MojoExec's render-spec structure. The ordering is confirmed in the Java caller: renderer environment setup runs before native renderer initialization. This removes the GLFW context-selection dependency on two MojoExec state fields and removes a CMake-time source rewrite inside the MojoExec submodule. The migration is source-level only; the 23% estimate is unchanged until integrated build and device validation.


## Native state migration update (2026-12-25; unvalidated)

The next implementation batch moved more MojoExec-owned state into VOID without removing the loader prematurely:

- Native-library path storage now lives in `void_runtime_paths.c`; `GameRenderer` calls `VoidRuntimeBridge.setNativeLibraryDir`, and MojoExec's namespace helper reads the VOID provider.
- The MojoExec render-spec struct/global is removed from the patched build. GLFW gets GLES selection from VOID environment and display metrics from VOID display state.
- The MojoExec target no longer compiles `affinity.c`; compatibility JNI setters forward to VOID display, path and affinity APIs.
- MojoExec remains for EGL/Vulkan loading, custom driver isolation, QGL config and preload operations.

No build or device test has run. Keep the independence estimate at **23%** until a clean build and renderer regression tests validate these changes.


## Vulkan configuration migration (2026-12-25; unvalidated)

The app-facing Vulkan configuration setters moved from MojoExec into `void_runtime_vulkan_config`. `GameRenderer` now calls the VOID bridge for custom driver library/search path and QGL config path. The patched MojoExec loader reads VOID-owned snapshots, while legacy JNI methods forward into the same provider. The private Vulkan loader SONAME is now `libvoidvulkan.so`.

The remaining app-facing MojoExec Java calls are EGL preparation and Vulkan preload; GLFW still calls the native EGL/Vulkan handle functions. The loader and linker-hook implementation itself is not yet independent. No build or device validation has run; keep the independence estimate at **23%**.


## Vulkan config state and release-safety update (2026-12-25; unvalidated)

Custom Vulkan driver configuration and QGL path are now stored in `void_runtime_vulkan_config`; `GameRenderer` calls the VOID bridge, and patched MojoExec loader code reads VOID snapshots. Only EGL preparation and Vulkan preload remain active MojoExec Java calls. The underlying loader remains third-party.

The Android workflow now has a `publish_release` boolean input that defaults to `false`. Building and uploading workflow artifacts no longer refreshes release metadata or creates a prerelease unless that input is explicitly enabled. No build or device test has run; independence remains **23%**.


## CI validation status — 2026-12-25

A build-only GitHub Actions run (`51836753091`) was started against code HEAD `d30f92e16fa6ca40a4f92084e1d1bb93aad963b6`. It stopped at the Mesa artifact download because the workflow attempted to fetch a prebuilt AAR from `MojoLauncher/mesa-unified2` and no `MESA_ACTIONS` token was configured. Compilation did not begin. This is a CI artifact-hosting dependency, not evidence that Mesa itself is Mojo-owned. No manual action is required from the user at this point: the planned migration is to build the required Mesa components from official source using a VOID-maintained Android NDK/Meson pipeline. Do not remove the existing artifact step until the replacement matches its ABI, libraries, SONAMEs and runtime behavior. See `MESA_VOID_MIGRATION.md`. No APK was produced and no release was created. Independence remains **23%** pending source migration, a clean build and Android tests.


## Distribution identity finding and loader separation (2026-12-25)

The developer reports an Uptodown submission rejection stating that the APK files matched an existing MojoLauncher app. The exact automated reason/report was not provided, so this is treated as a distribution-identity warning rather than proof of a specific matching algorithm. The current APK still has legacy Android identity values (`namespace git.artdeell.mojo`, `applicationId git.artdeell.mjlaunch`, and matching provider authorities), plus Mojo-specific native targets and packages. These are now high-priority identity and implementation migrations; do not attempt to bypass duplicate detection with superficial binary edits. Replace the app namespace/package identity deliberately, preserve required third-party notices, and document the impact on upgrades before changing the application ID.

Two additional source-level loader separations are now present but unvalidated: (1) the VOID GLES client handle is wired into both GLFW Android loader hooks, with MojoExec fallback only for isolated-namespace providers; (2) the system Vulkan preference bypasses MojoExec and uses GLFW's standard Android `libvulkan.so` loader, while custom Vulkan drivers retain the existing isolated namespace path. These do not change the 23% estimate until a clean Android build and device regression test pass.

## Java application ownership migration (2026-12-25; unit tests passed)

A concrete Java ownership migration was completed on `void-launcher`:

- Added `VoidProgressManager`, `VoidProgressListener` and `VoidTaskCountListener` under `git.artdeell.voidlauncher.progress`. Active task state, progress snapshots, listener dispatch, task counts and wait-until-idle behavior now live in VOID-owned code.
- Replaced the final `ProgressKeeper` call in `AccountSpinner` with `VoidProgressManager.waitUntilDone`; removed `ProgressKeeper`, `ProgressListener`, `TaskCountListener` and the unused legacy `DownloaderProgressWrapper` after a full app source/test caller audit.
- Updated 24 Java source files to use `VoidApplication.sExecutorService` rather than the removed `MojoApplication` class. This fixes the compile break left by the incomplete application-class migration without reintroducing a Mojo compatibility class.
- Added four focused `VoidProgressManagerTest` cases covering task lifecycle, late listener snapshots, task-count listener removal and wait-until-idle behavior.
- GitHub Actions run `51842956660` completed successfully on commit `9e267975c394f3cf9482f98d7ebd53de434aa06d`: `gradle :app_void:testFullDebugUnitTest` passed, including compilation of the app Java sources and unit-test sources.

The Java application layer estimate increases from 25% to 28%; the overall engineering estimate increases from 23% to 24%. This is a limited increase because most of the Java tree, Android identity, native runtime and external supply chain remain inherited. No APK assembly, renderer test or Android device test was run. The new CI workflow is test-only and does not publish releases.


## VOID-owned Java runtime subsystem migration — 2026-12-25

The runtime-management core has been migrated from the legacy package into git.artdeell.voidlauncher.runtime:

- VoidRuntimeManager owns runtime discovery, metadata parsing, Java-version selection, cache invalidation, install/removal, Java 8 pack conversion and archive extraction. `MultiRTUtils` and the unused `multirt.Runtime` adapter were removed after confirming no external source callers.
- VoidArchivePathPolicy validates runtime names, tar entry paths and symbolic-link targets against the canonical staging root. Paths that traverse outside the install directory are rejected.
- Runtime replacement now uses a sibling staging directory and backup. Extraction, Java 8 pack conversion, release metadata validation and final AWT compatibility preparation happen before activation. If preparation or activation fails, the previous runtime is preserved/restored rather than being replaced by a partially prepared directory.
- VoidRuntimeUpdateCoordinator owns the Java 17/21/25 runtime selection and update lifecycle; its public entry point is `updateRuntimeIfNeeded`, called directly by `MoJsonDownloader`. `NewJREUtil` was removed.
- VoidRuntimeSignatureVerifier owns the existing RSA/SHA-256 signature bundle decoding and verification. `SignatureCheckUtil` was removed after confirming there were no active callers.
- VoidRuntimeDownloader owns HTTPS runtime metadata/archive transport, timeout handling, bounded metadata responses, cancellation and progress reporting. The runtime coordinator no longer uses the old general-purpose DownloadUtils transport.
- Added unit tests for archive path traversal and symlink rejection, runtime metadata/selection/cache behavior, signed archive verification, malformed signature bundles, and rejection of insecure/non-HTTP runtime feed schemes.

Validation:
- 51844579434 — runtime manager/extraction migration passed.
- 51844943980 — update coordinator/signature verifier migration passed.
- 51845195273 — dedicated HTTPS runtime downloader migration passed.
- 51845432003 — final runtime pre-activation preparation/rollback correction passed.
- These workflows run gradle :app_void:testFullDebugUnitTest. They compile Java application/test sources and execute unit tests. They do not build an APK, run the CMake/NDK toolchain, or validate the launcher on an Android device.

The runtime implementation moved to VOID, but distribution is not yet independent: Java 17/21/25 archives still come from https://mojolauncher.github.io/jre-download/ and are verified against the existing MojoLauncher public certificate in cert.pem. The packaged Java 8 runtime also remains sourced from the MojoLauncher OpenJDK-build release. Do not count these feed/key/archive sources as migrated.

The Java application-layer estimate increases from 28% to 38%. The overall engineering estimate increases conservatively from 24% to 27%. This remains far below 80% overall: Android package identity, most UI/application code, MojoExec/GLFW, build artifacts, runtime distribution and device-level verification remain open.


## Runtime and progress consumer migration — 2026-12-25

The VOID-owned Java runtime and progress subsystems are now used directly by the launcher's active execution and UI paths, rather than only being available behind legacy adapters.

- GameRunner selects and validates runtimes through VoidRuntimeManager; JavaRunner starts the JVM from the VOID runtime descriptor and runtime root.
- AWTActivity selects runtimes for executable JAR files through the VOID manager.
- Tools uses VOID APIs for selected-runtime validation and imported runtime installation/preparation.
- The runtime list, instance editor and runtime spinner now use VoidRuntimeDescriptor and VoidRuntimeManager directly.
- The mod-store task UI, launcher progress layout and download progress wrapper now subscribe to or submit progress through VoidProgressManager and its VOID listener contracts.
- Legacy `MultiRTUtils`, `Runtime`, `NewJREUtil`, `SignatureCheckUtil`, `ProgressKeeper`, progress listener interfaces and `DownloaderProgressWrapper` were removed on 2026-12-25 after repository-wide Java/test call-site audits. The active runtime-management UI classes remain under their existing `multirt` package and use VOID runtime descriptors directly.
- Changed 13 Java consumers/adapters across runtime execution, runtime management UI, and task progress. The migration preserves existing runtime directory names and the <Default> selection behavior.

Validation:
- GitHub Actions run 51851008036, commit f683a66f9a695bd4d0a5c31f332977da218cd9e2, completed successfully.
- The exact task gradle :app_void:testFullDebugUnitTest completed with BUILD SUCCESSFUL; Java app sources and unit tests compiled and the unit tests passed.
- This was not an APK assembly, Android NDK/CMake build, or device test. Runtime launch, archive import on Android and store progress behavior still require device regression.

The Java application-layer estimate increases from 38% to **42%** because the runtime/progress implementations are now connected directly to more production call paths. The overall estimate increases conservatively from 27% to **28%**. This is not 40% overall and does not establish Uptodown acceptance. Android package identity, native execution/loading, inherited application packages, Mojo-hosted runtime artifacts and device-level validation remain substantial blockers.


## VOID network transport and file-integrity migration — 2026-12-25

The launcher now has a shared VOID-owned network layer in `git.artdeell.voidlauncher.net`:

- `VoidHttpDownloader` owns generic HTTP/HTTPS transfers, monitored downloads, cancellation, parent-directory creation, content-length queries, HTTP metadata reads and injector availability pings.
- Runtime-specific downloads delegate to this common layer through `VoidRuntimeDownloader`. Runtime metadata requires HTTPS, is bounded to 1 MiB, and runtime archives use the HTTPS-only monitored transfer path, including a final redirect-scheme check.
- `VoidDownloadFeedback` is now the only download progress callback contract. The nested `Tools.DownloaderFeedback` interface and old `DownloaderProgressWrapper` adapter were removed after all call sites migrated.
- `DownloadUtils` remains as a source-compatible facade for other legacy callers, but its core HTTP transport delegates to `VoidHttpDownloader`.
- `VoidFileIntegrity` now owns SHA-1 file verification and the existing five-attempt download/recheck policy. Its implementation uses Java security APIs directly and does not rely on the legacy `HashUtils` implementation.
- Runtime installer, modpack installer and Minecraft version/asset metadata download paths now call `VoidFileIntegrity` directly. `DownloadUtils.ensureSha1` remains as a deprecated compatibility facade that converts the VOID verification exception to the existing `VerificationException` type.

Tests cover local HTTP text/file downloads, progress callbacks, invalid/non-HTTP schemes, runtime HTTPS enforcement, SHA-1 known vectors, uppercase hex, malformed checksums, retry count, checksum success and the no-checksum compatibility rule.

Validation:
- GitHub Actions run **51857080829**, commit `4fc4c15826d7bf3a15445548d35d0d67513c8e30`, completed successfully.
- `gradle :app_void:testFullDebugUnitTest` reported `BUILD SUCCESSFUL`.
- This validates Java application/test compilation and unit tests only. It is not an APK assembly, Android NDK/CMake build, or device test.

The Java application-layer estimate increases from 42% to **45%**. The overall engineering estimate increases conservatively from 28% to **29%**. The runtime distribution source and signing trust root are still MojoLauncher-hosted, and the remainder of the native layer, Android identity and many Java packages are still inherited. Do not claim 40% overall or Uptodown acceptance.


## Pojav portrait SDP/SSP dependency removal — 2026-12-25

- Audited all 351 Java source files and 228 app XML resources for static `_Nsdp` / `_Nssp` references. The uses were limited to Android dimensions and text-size resources; no Java classes or runtime APIs from either artifact were used.
- Confirmed the four manifest-declared launcher activities use `sensorLandscape`.
- Inspected the exact pinned PojavLauncherTeam source commits. Their generated resource tables mark the `values/` set as the default fallback used in landscape: `_Nsdp = Ndp`, `_minusNsdp = -Ndp`, and `_Nssp = Nsp`. The responsive `values-sw...dp-port` resource sets apply only in portrait.
- Replaced both JitPack dependencies with the local resource table `app_void/src/main/res/values/void_scalable_dimensions.xml`, preserving the entire positive SDP, negative SDP and positive SSP fallback resource-key ranges. Existing XML and Java call sites remain unchanged, so the landscape values remain equivalent.
- Preserved the upstream Intuit MIT license notice in `app_void/src/main/assets/licenses/LICENSE-intuit-sdp-ssp`.
- Expanded the Java unit-test workflow path filters to include app Gradle changes, resources, manifest and license notices, so this type of change is validated by CI.
- Validation: GitHub Actions run **51859529480**, on commit `00342578464868e64fc7d767ed76f036712f292b`, completed successfully; `gradle :app_void:testFullDebugUnitTest` reported `BUILD SUCCESSFUL`. This validates Java compilation and Android resource processing used by the unit-test task. No APK assembly, CMake/NDK build or Android device test was performed.
- Overall independence estimate remains **29%**, Java application layer **45%** until the resource merge and Java compile validation complete; the larger inherited native/runtime/build dependencies dominate the remaining score.


## Legacy compatibility adapter removal — 2026-12-25

The final active progress consumer, `AccountSpinner`, now waits through `VoidProgressManager.waitUntilDone`. A full audit of the 351 application Java sources and 9 Java test sources found no remaining direct callers of the deprecated runtime/progress entry points.

Removed from the active source tree:
- `NewJREUtil`, `SignatureCheckUtil`, `MultiRTUtils` and its unused `multirt.Runtime` adapter.
- `ProgressKeeper`, `ProgressListener`, `TaskCountListener` and the unused `DownloaderProgressWrapper`.
- The deprecated nested `Tools.DownloaderFeedback` contract and the corresponding old `DownloadUtils.downloadFileMonitored` overload.

The active runtime UI classes (`MultiRTConfigDialog`, `RTRecyclerViewAdapter`, `RTSpinnerAdapter`) remain intact and use `VoidRuntimeDescriptor` / `VoidRuntimeManager` directly. The existing `DownloadUtils` class remains as a compatibility facade for unrelated cache/network call sites; the unused SHA-1 wrapper is still present pending a separate full audit of the legacy download pipeline.

The runtime updater's public entry point is now `VoidRuntimeUpdateCoordinator.updateRuntimeIfNeeded`, called directly by `MoJsonDownloader`.

The overall estimate remains **29%**, and the Java application-layer estimate is now **46%** after the runtime/progress compatibility adapters were removed and their direct callers were migrated. This reduces legacy API surface but does not replace the still-inherited native, application and distribution systems.


## Transactional download publishing and truncated-response detection — 2026-12-26

The VOID-owned `VoidHttpDownloader` now writes file transfers to temporary sibling files and publishes them only after the transfer completes. The destination is never opened for truncation before the network response has been accepted.

- Generic file downloads and monitored downloads use a temporary file in the destination directory.
- The temporary file is flushed and synchronized before publication.
- Publication uses a same-directory rename; if replacement is not supported, the implementation preserves the previous destination in a backup and restores it if publishing fails.
- HTTP Content-Length is checked against the number of bytes actually received for generic transfers, bounded HTTPS metadata and monitored downloads. Truncated responses fail before publication.
- Temporary files are cleaned after failures; an existing valid runtime/archive remains untouched.
- Tests cover HTTP error responses, truncated responses, monitored transfer failure, destination preservation and temporary-file cleanup.

Validation:
- GitHub Actions run **51874547414**, commit `7f79e28c0f9c3a01f301807c2ac5794e9a16d497`, completed successfully.
- `gradle :app_void:testFullDebugUnitTest` reported `BUILD SUCCESSFUL`.
- This validates Java compilation and unit tests only. It is not an APK assembly, Android NDK/CMake build, or device test.

This reliability improvement does not materially change the independence score: it strengthens an already VOID-owned subsystem. The overall estimate remains **29%**; the Java application-layer estimate is now **46%**, reflecting the removal of unused legacy runtime/progress compatibility APIs after a full caller audit. The build/runtime supply-chain subscore is **6%** after removing the two PojavLauncherTeam dimension artifacts. Large native, Android identity and runtime distribution dependencies remain.


## VOID visual identity and Java ownership batch — 2026-12-26

The launcher presentation and shared settings layer received a coordinated ownership pass on `void-launcher`:

- Renamed both orientation variants of `activity_mojo_ui.xml` to `activity_void_launcher.xml` and updated the activity resource reference.
- Standardized shared monochrome surface, outline, muted-text and ripple tokens; refined the launcher wordmark and landscape subtitle.
- Added a selected/ripple navigation selector, accessibility descriptions and consistent icon/label selection styling.
- Extracted `VoidNavigationController` and `VoidPreferenceListDecorator` into the VOID namespace.
- Moved the shared settings base to `VoidPreferenceFragment`, introduced `VoidPreferenceHost`, and moved the back preference to `VoidBackButtonPreference`.
- Migrated all five settings child fragments and all six preference XML screens. The back action now calls the VOID host contract rather than publishing the legacy Mojo ExtraCore back event.
- The account spinner's transparent background was explicitly preserved; it is not part of the sidebar ripple treatment.

Validation:
- UI/resource/navigation batch: runs **51899331643**, **51899454803** and **51899486028** completed successfully.
- Preference-host migration: run **51899883131** completed successfully.
- Back-action migration: run **51900111778** completed successfully after removing a stale listener-cleanup reference.
- Run **51899734959** failed because the miscellaneous settings fragment still called the removed `getLauncherActivity()` helper. The fragment was migrated to `VoidPreferenceHost` and `requireActivity()`; run 51899883131 then passed.
- Run **51900021248** failed because one old `mBackPreferenceListener` cleanup reference remained after removing the listener. That reference was removed in commit `16fec7e77c98e2e285b942c876be083fa2a191a1`; run 51900111778 passed on the corrected commit.
- These workflows compile the application Java sources/resources and run unit tests. They are **not** a full APK assembly, native NDK build, emulator test or physical-device regression.

The engineering estimate moves from 30% to **31%**: product identity/UI from 80% to **82%**, and the Java application layer from 48% to **50%**. The score remains conservative because package identity, most Java business logic, native execution, runtime artifacts and the external build supply chain are still coupled to inherited components. No release was created.


## Integrated APK validation candidate — 2026-12-28

- Branch: `void-launcher`; source commit: `02f2595a39c936a151cbaa2e91e1def8b21a4e88`.
- Android workflow run [52221366466](https://github.com/blessedb0/VoidLauncher/actions/runs/52221366466) generated the full-runtime APK with the VOID Mesa 26.3.2 AAR.
- The Gradle utility unit-test step passed. APK manifest/version checks, signature verification, ZIP alignment, required JNI exports for all four packaged ABIs, and the Mesa APK structural audit passed.
- The full APK artifact was uploaded as `app-debug` (artifact ID `18021126058`). The no-runtime artifact is separate and is not the recommended installation for normal use.
- At the time of this update, the Android 15 emulator install/upgrade step was still running. No Minecraft process launch, renderer initialization on physical ARM64 hardware, or in-game regression was performed by this workflow.
- This build is a test artifact, not release 1.4.5. No release was published or replaced.
- The independence estimate remains **34%**. A successful APK build does not remove the active MojoExec, Mojo-hosted GLFW, runtime feed/signing, or other supply-chain dependencies listed above.

## CI build-frequency correction — 2026-12-28

The Android integrated-build workflow no longer triggers on every Java source-only commit. Java-only changes are covered by the dedicated JVM test workflow; the integrated APK workflow is reserved for native, packaging, resource, and workflow changes, or an explicit manual dispatch after a coherent batch. This avoids queuing a full multi-ABI APK build for each small Java UI or logic commit. The Android workflow itself still triggers one validation run when its configuration changes.


## Vulkan driver configuration lifecycle fix — 2026-12-28

A source audit found that the VOID-owned Vulkan configuration store treated a Java `null` argument as “keep the previous value.” Because the native configuration is process-wide, a game session that selected a custom Turnip driver could leave that driver configured when a later session selected the system Vulkan loader. A stale QGL override path could also survive after its file disappeared.

The fix now gives `NULL` explicit reset semantics while retaining superseded immutable snapshots so concurrent loader readers do not observe freed memory. The JNI bridge distinguishes an intentional Java `null` from a failed `GetStringUTFChars` conversion. Game startup clears the custom driver and QGL path when the system Vulkan option is selected; the custom-driver setup always refreshes or clears the QGL path.

A new host test verifies set/reset behavior, `void_runtime_has_custom_vulkan_driver()`, and the lifetime of prior snapshots. GitHub Actions native provider test run [52222318487](https://github.com/blessedb0/VoidLauncher/actions/runs/52222318487) passed, including the new Vulkan configuration test and the existing provider, GLES-client and GLFW adapter tests. Java unit tests and the integrated Android build for commit `4a61bbcffee87bcad4ad63c792af2239a1dd5b6b` were still running when this entry was written. No physical-device Minecraft launch has been verified.


## OpenAL dependency migration — 2026-12-28

The app's MojoLauncher OpenAL AAR dependency was replaced with the VOID-local `:openal_android` Gradle module. The module compiles OpenAL Soft 1.24.3 and Oboe directly from pinned upstream commits and packages their required license notices. CI also trims unrelated Oboe demo/test files before Gradle wrapper validation.

Evidence:
- Java unit tests passed in run [52222948125](https://github.com/blessedb0/VoidLauncher/actions/runs/52222948125).
- Mesa integration candidate APK build and Mesa audit passed in run [52222948139](https://github.com/blessedb0/VoidLauncher/actions/runs/52222948139).
- Manual inspection confirmed `libopenal.so` for all four configured ABIs and the generated OpenAL Soft, pffft, fmt and Oboe license assets in the candidate APK.
- Minecraft audio playback and physical-device behavior remain untested; the main Android workflow [52222948178](https://github.com/blessedb0/VoidLauncher/actions/runs/52222948178) was still running.

The overall independence estimate remains **34%** until a broader inventory and validation pass can justify a revised figure. This migration removes the Mojo-hosted OpenAL AAR wrapper; it does not remove other Mojo dependencies.


## Renderer bootstrap ownership milestone — 2026-12-30

The active Mesa/Zink renderer setup has moved into `VoidMesaRenderSpec`; the old `MesaRenderSpec` class is retained as a compatibility facade. Zink and Legacy Zink use the VOID Vulkan preload API. EGL and GLES client loading are now modeled separately, including a new VOID API that loads the GLES client in the same isolated Android linker namespace as the EGL provider. GLFW receives a caller-owned client reference, and LWJGL's `libGLMojo.so` mapping now requests that client rather than reusing the EGL provider handle.

The review also identified and guarded a legacy edge case: an unset MojoExec EGL path could make `dlopen(NULL)` return the main executable. The patched compatibility helper now rejects an empty path. MojoExec remains a fallback for renderer paths that fail VOID initialization; it has not been removed.

Validation: native provider host tests run `52781900899` passed; Java unit tests run `52782384099` passed. Integrated Android and Mesa candidate builds for commit `94ad8731` were still running when this note was written. Physical-device Minecraft and renderer validation remains outstanding.


## Agent 2 — account, instance and process-memory ownership follow-up (2026-12-30)

The VOID Java application layer now owns additional active implementations that previously depended on inherited helper code:

- Account persistence uses bounded UTF-8 reads, same-directory synced temporary writes with atomic publication, canonical storage-boundary checks and recovery-file filtering. The existing account JSON schema and preference key remain unchanged.
- Instance persistence applies a 4 MiB metadata bound, atomic metadata publication, canonical directory/metadata containment, safe name-prefix handling and selection cleanup on deletion. The legacy `mojo_instance.json` schema and `currentInstance` preference remain unchanged.
- `VoidInstanceSetter` is now the primary instance-creation callback contract. The old `InstanceSetter` is retained as a deprecated adapter.
- Process-map parsing, largest-address-gap analysis and Android memory measurements are implemented under `git.artdeell.voidlauncher.memory`. The old Mojo-package classes remain compatibility adapters, while `Tools` delegates its active measurements to the VOID implementation.

These are bounded implementation migrations, not completion of the Android Java package migration. `Tools` remains a large inherited compatibility hub; the account and instance model types still include legacy package ownership; MojoExec/GLFW and runtime distribution dependencies remain. GitHub Actions for this batch had not completed in the last observed state, and no physical-device behavior is claimed validated. Independence remains incomplete; no percentage increase is assigned before CI and broader call-site verification.


## Runtime Java VM discovery and profile selection moved to VOID (2026-12-30)

The active runtime-management path no longer imports the legacy `JavaRunner` class for VM-library discovery. `VoidJavaVmLocator` now owns the server/client, generic/architecture-specific and legacy x86 alias resolution. The former `JavaRunner.findVmPath` API remains only as a deprecated delegating adapter.

Profile runtime override validation is now owned by `VoidRuntimeManager.resolveSelectedRuntime`; the legacy `Tools.getSelectedRuntime` method delegates to it. Invalid/missing overrides and a missing runtime root resolve to the configured default rather than dereferencing invalid metadata.

This does not replace the inherited JNI JVM bootstrap. `JavaRunner` still owns the existing JNI entry points and depends on legacy startup utilities; moving that class requires a coordinated native symbol/caller migration. The runtime distribution feeds, signing trust roots and Java 8 package source are also unchanged. CI was queued and device runtime validation remains outstanding.


## JVM argument parsing moved to VOID (2026-12-30)

The active JVM-argument parser is now `VoidJavaArgumentParser` in the VOID runtime package. The old `JREUtils.parseJavaArguments` entry point delegates to it as a deprecated adapter. The new implementation preserves the launcher's existing argument-family handling and adds correct single-occurrence removal so repeated identical options survive parsing. Unit coverage has been added; CI is still pending.

This is a focused Java runtime migration. `JREUtils` remains responsible for environment setup and native methods, and `JavaRunner` still owns the JNI JVM bootstrap contract.


## Instance model implementation moved into VOID namespace (2026-12-30)

`VoidDisplayInstance` and `VoidInstance` now contain the active instance model implementation: persisted fields, storage attachment, sanitization, icon handling, launch-argument selection and repository-backed writes. The former Mojo-package `DisplayInstance` and `Instance` classes are deprecated adapters, preserving the old type hierarchy and Gson metadata field names for existing installations. `VoidInstanceIconProvider` now consumes VOID model types directly.

The migration is deliberately compatibility-preserving rather than a package-wide rename. The VOID model still uses the legacy display adapter in its inheritance chain and still reads path/preference values through `Tools` and `LauncherPreferences`. CI/device validation is pending, so the migration is not yet considered fully validated.


## VOID-native instance repository and UI contracts (2026-12-30)

The VOID instance repository now offers VOID-native model APIs and returns `VoidDisplayInstance` for display discovery. Core VOID UI and installer consumers have been migrated to `VoidInstance` / `VoidDisplayInstance`. The deprecated `git.artdeell.mojo.instances.Instance`, `DisplayInstance`, `InstanceSetter` and `Instances` APIs remain as compatibility adapters; the static facade converts display models explicitly to preserve its public type. Persistence filenames, JSON field names and preference keys remain unchanged.

Remaining legacy coupling is explicit: the VOID model temporarily extends the legacy display adapter, the repository deserializes persisted full instances through the legacy `Instance` adapter, and a subset of install workflows still calls inherited `Tools`, `R` and mod-installer utilities. This is an incremental ownership migration, not zero-inheritance completion. GitHub Actions remains queued/pending and device validation is outstanding.


## JVM launch configuration separated from JNI bridge (2026-12-30)

The active Java launch path now delegates pure argument construction to VOID-owned classes: `VoidJavaArgumentBuilder`, `VoidJavaArgumentPreprocessor` and `VoidCacioArguments`. These own default JVM properties, user override handling, module/unsupported-flag normalization, Java-agent detection, Java 8 boot classpath assembly, Java 17+ Cacio module access and the legacy x86 workaround. `JavaRunner` retains only compatibility delegation for these operations and continues to own the JNI JVM startup entry points.

Historic `mojo.path.game` and `mojo.path.account` JVM property keys remain for existing mod/runtime compatibility. The native JVM bootstrap, environment setup and JNI library identifiers are still inherited integration points. Unit tests were added but GitHub Actions remained queued/pending; no validation pass is claimed.


## JVM environment path construction moved to VOID (2026-12-30)

`VoidRuntimeEnvironment` now owns the ordered JVM native-library search path and immutable environment map. `JavaRunner` retains only the Android `Os.setenv` calls and the existing `JREUtils.setLdLibraryPath` native bridge. Pure runtime helper sources were separately compiled with Java 8 source/target compatibility and exercised with a local smoke harness; this is not a full Android build. GitHub Actions remains queued/pending and device-level runtime validation is still outstanding.


## Text, file I/O and storage resolution ownership (2026-12-30)

`VoidText` now owns common text helpers, and `VoidFileIO` owns UTF-8 text and byte-stream operations. Legacy `Tools` APIs delegate to these VOID implementations; the VOID instance model and adapter no longer import `Tools` for string validation. `VoidApplication` resolves account/cache paths directly and uses `VoidStoragePaths` as the primary game-root resolver, retaining the old configured path only as a compatibility fallback when storage is unavailable.

The broader `Tools` class remains a large compatibility hub and still owns UI, storage bootstrap, error reporting, download and miscellaneous utility entry points. These focused migrations do not represent complete removal of the legacy namespace. CI is queued and device validation remains outstanding.


## Display and preference utility ownership (2026-12-30)

`VoidDisplayUnits` now owns density conversion and even-pixel resolution scaling, with the old `Tools` methods retained as adapters. `VoidLauncherPreferences` now consumes VOID-owned architecture, device-memory, JVM argument parsing and file-I/O helpers directly rather than calling the legacy `Architecture`, `Tools` memory/file methods or `JREUtils` argument parser. Preference loading still uses `Tools.initStorageConstants` and legacy resource/constants, so the preferences/storage bootstrap is not yet independent.


## Runtime path and launcher utility ownership expanded (2026-12-30)

`VoidRuntimePaths` now owns game-home and derived `.minecraft` paths, runtime/account/cache/data paths, resolver configuration and native-library location. `Tools.initEarlyConstants` / `initStorageConstants` only populate legacy static fields from this VOID-owned resolver. `JavaRunner` no longer reads `Tools` path globals and now uses `VoidRuntimePaths` and `VoidCollections`; `VoidLauncherPreferences` resolves runtime storage directly. Asset extraction, exception formatting and collection cleanup also have VOID-owned implementations with legacy `Tools` delegates.

The remaining `Tools` compatibility surface still includes storage checks/UI bootstrap, notifications, display access, file navigation, miscellaneous platform helpers and references to legacy Android resources. `JavaRunner` still depends on `JREUtils` for native library path setup and on the Mojo `Logger` native bridge. No 100% independence claim is made; GitHub CI/device validation remains outstanding.


## VOID storage bootstrap and runtime consumer migration (2026-12-30)

The runtime launch path no longer reads `Tools` storage globals. `VoidRuntimePaths` is the source for game, account, runtime, cache, resolver and native-library paths, and its `GameLayout` owns all derived Minecraft subdirectories. `Tools.initEarlyConstants` / `initStorageConstants` are now deprecated adapters that publish those VOID-resolved values into legacy static fields for callers not yet migrated. `VoidLauncherPreferences` and `VoidApplication` use VOID path resolution for their own storage decisions; the redundant early Tools initialization call was removed.

Remaining compatibility work includes the static `Tools` fields used by legacy UI/installer code, the `Tools.initStorageConstants` bridge, `Tools.DEVICE_ARCHITECTURE`, and Mojo resource/activity dependencies. CI/device validation remains pending.


## Additional utility and identity implementation ownership (2026-12-30)

`VoidAppInfo` owns the app name and project homepage; the old `Tools` constants delegate to it and no longer point to Mojo. `VoidMimeTypeResolver`, `VoidReferences` and `VoidDeviceCapabilities` own MIME detection, weak-reference access and gyro capability checks, with compatibility delegates retained in `Tools`. `VoidApplication` no longer uses the legacy storage check, redundant early-storage initialization or `fullyExit` helper for its own lifecycle.

`Tools` remains a large legacy UI/platform compatibility class, and `VoidApplication` still assigns `Tools.DEVICE_ARCHITECTURE` for remaining consumers. Package/namespace migration and JNI/native bridge ownership are still open. CI and device validation remain pending.


## Application and asset lifecycle migrated into VOID (2026-12-30)

`VoidApplication` now has no `git.artdeell.mojo` imports. Its repositories, storage decisions, crash reporting, asset runtime extraction, locale configuration and context lifecycle use VOID-owned implementations. `VoidAssetManager`, `VoidContextExecutor`, `VoidMainThread`, `VoidLocaleManager`, `VoidCrashReporter`, `VoidFatalErrorActivity` and `VoidFiles` own these implementations; legacy `AsyncAssetManager`, `ContextExecutor`, `LocaleUtils`, `FatalErrorActivity` and `FileUtils` remain adapters for callers not yet migrated.

Remaining app-level inherited dependencies are now concentrated in the launcher Activity/UI, resource namespace (`R`), generated build metadata (`BuildConfig`), runtime/native bridge (`JavaRunner`, `JREUtils`, Logger), instance model compatibility hierarchy and several Mojo screens/services. The asset unpacker still uses the existing `ProgressLayout` component. This is a major ownership migration, not 100% independence. GitHub CI and device validation remain pending.


## Play-path contract and performance follow-up — 2027-01-01

- Compared the active launch handoff against the working 1.3.5 implementation. The downloader-to-Activity intent contract and the separate `:launcher`/`:game` process split remain aligned with 1.3.5.
- Found one concrete root mismatch in the new compatibility path: a version-date resolver was given the instance data directory instead of global `.minecraft`. Corrected it to use the same global metadata root as the other version checks (ERR-015).
- Removed the fatal dependency between Minecraft launch and the optional first-frame callback; the callback now controls only the dynamic overlay (ERR-016).
- Added stage transitions and cinematic depth to the loading UI without reducing Minecraft graphics settings or changing render distance/lighting/texture quality.
- Added a VOID-owned auth-injector fallback policy and reduced only the remaining optional network wait to 500 ms. A timeout preserves the configured provider; it no longer silently changes account type.
- Added monotonic Play-to-first-frame timing logs. Actual device timings are still required before claiming a launch-time improvement.
- The attempted native-extraction CRC shortcut was reverted because same-size cached libraries could be stale after an archive update. Existing CRC validation remains intact.
- Current branch: `void-launcher`; latest source commit at this note: `48d5dc1f8fb7b9626ec0da683d85ec3cc49bdb52`.
- Current validation runs: Android run 53196936481 and Mesa integration run 53196936490 are pending; Java run 53196936477 is pending. Verify exact run results before considering this batch validated.


## Independence continuation — 2027-01-02

Latest repository state rechecked after the native dependency audit:

- Branch: `void-launcher`.
- Current documentation-only HEAD: `9b3c60ac470fd68d9a3d36d68880134cd9cb0fda`.
- The preceding code candidate remains `f375aa7349a63cdc9dfc03e7d921fa80a906c1bb`.
- No native/runtime code was changed in the documentation commits; no independence percentage or 1.4.5 readiness gate is credited for them.

### New confirmed source-level findings

1. The active GLFW JNI Android library has a direct Gradle API dependency on
   `:mojoexec:jni_bindings` in its own `jni_bindings/build.gradle`.
2. GLFW's pinned native CMake target hard-requires and links the `mojoexec`
   target. The pinned Android initialization source contains EGL/Vulkan
   acquisition functions that were originally direct MojoExec callers.
3. VOID's current provider patch redirects the ordinary GLFW EGL/Vulkan
   acquisition and lifecycle through the VOID adapter, but preserves
   MojoExec fallback calls for explicit isolated EGL/System ANGLE and custom
   Vulkan. The Gradle API edge is a separate migration item and has not been
   proven safe to remove.
4. GLFW's pinned commit is based on a MojoLauncher-specific merge history.
   Its parent SHA was not found in the official `glfw/glfw` repository, so
   the fork cannot yet be replaced by changing only the submodule URL. A
   release/tag-level official source baseline and full file delta must be
   established first.
5. CMake currently mutates the pinned GLFW and MojoExec submodule working
   trees during configuration. The exact mutation points, patch files,
   hard links and clean-checkout migration gates are now recorded in
   `docs/NATIVE_INDEPENDENCE_MAP.md`.

### CI #1433 status at this update

Workflow [53221222128](https://github.com/blessedb0/VoidLauncher/actions/runs/53221222128)
still reports `in_progress` for source SHA
`f375aa7349a63cdc9dfc03e7d921fa80a906c1bb`. Its active step is
`Build full VOID APK with VOID Mesa enabled`. The API's last update time
remains `2027-01-02T00:12:25Z`; the workflow job-log endpoint returned
BlobNotFound, so no fresh progress or failure evidence is available. This
run does not include the subsequent documentation commits and does not
validate them as an Android build.

### Next implementation batch

- Complete the official GLFW 3.5.0 source baseline and fork-delta comparison.
- Extract the remaining required Android behavior into clean, pinned VOID
  patch files; add preimage/postimage and repeatability tests.
- Trace whether the GLFW JNI module truly needs the transitive MojoExec
  Gradle API edge before removing it.
- Retire native MojoExec links only after the VOID isolated EGL and custom
  Vulkan paths pass Android device validation.

The provisional weighted estimate above is intentionally unchanged. This
continuation improves the accuracy of the dependency map; it does not turn
source inspection or documentation into validated runtime independence.


### GLFW baseline clarification — 2027-01-02

The official GLFW release investigation refined the fork migration plan:
- The current MojoLauncher fork reports GLFW 3.5.0.
- The official project states 3.5.0 was an erroneous tag and the first actual 3.5 release is 3.5.1; official commit:
  `d9d6f0f1f967807ffade6598ea9a631ebaf37a56`.
- The official 3.5.1 tree does not contain the Android backend files that the
  MojoLauncher fork supplies. It is a common-core baseline, not a drop-in
  Android replacement.
- The migration therefore needs a VOID-owned/maintained Android backend or a
  clearly attributed downstream backend, with surface, input, EGL, monitor,
  GLES and Vulkan integration validated before changing the submodule.

References: official GLFW release notes
(https://www.glfw.org/docs/latest/news.html), official 3.5.1 commit
(https://github.com/glfw/glfw/commit/d9d6f0f1f967807ffade6598ea9a631ebaf37a56),
and issue #2758
(https://github.com/glfw/glfw/issues/2758).

This is source provenance research only; it does not change the provisional
independence estimate or functional release gates.


## Android 15 CI recheck — 2027-01-02 (#1433/#1434)

- Documentation HEAD before this entry: `8e56935d1a2dad5b8bd7ff182f80d0aaf9995e40`; no native/runtime code changed in the QA documentation update.
- Android workflow #1433 completed successfully on code SHA `f375aa7349a63cdc9dfc03e7d921fa80a906c1bb`. It validates APK construction, packaged native payload contracts, install/upgrade, launcher home visibility and the debug loading preview. It does not exercise Play, JVM startup, renderer initialization in the Minecraft process, or the first Minecraft frame; no independence percentage is credited for this run.
- Workflow #1434 is building code SHA `5375c0a809ce560d7379667dd2fa90abd90e4759`, which includes the home-screen UI selector correction. Its last observed state during this entry is still `in_progress`; inspect its final job result before recording a pass or failure.
- The active Android source audit confirms `JREUtils` now statically loads only `voidruntime`, while `VoidJvmController` loads `voidruntime`, `mojort`, and `voidawt` immediately before JVM startup. `mojort` remains a native compatibility dependency; removal is blocked on complete symbol/caller mapping and Android validation.
- GLFW remains a separate independence blocker: the pinned Android fork contains backend code absent from official GLFW 3.5.1. Replacing the submodule without a maintained VOID Android backend would remove required Android surface/input/EGL integration.
- Functional 1.4.5 readiness remains unproven until a real Minecraft instance passes the full Play → downloader → game Activity → surface → renderer → JVM → first-frame path on Android 15, followed by physical RMX3834 validation.


### JREUtils compatibility boundary — 2027-01-02

The deprecated Java compatibility class no longer owns JNI entry points or eagerly initializes a native library. Its working-directory, linker-path and library-override methods now delegate to `VoidRuntimeBridge`, whose native implementations are present in `libvoidruntime.so`.

Regression test `JREUtilsCompatibilityAdapterTest` verifies class initialization without native-library loading and prevents the three compatibility methods from becoming JNI-native declarations again. The Java unit-test step passed on exact test SHA `7c8c4f4b593e00a0557441d40f36e987b9672465`; workflow finalization and Android integration validation remain separate gates.

This is a targeted removal of one legacy JNI boundary, not completion of JVM independence. `mojort` still supplies JVM lifecycle hooks/loader functions and remains linked to MojoExec; `voidawt` remains the current AWT implementation. Do not remove either until their symbol/caller map and runtime replacement tests are complete.


### Android workflow selector correction — 2027-01-02

The completed Android workflow #1434 failed only at its launcher UI smoke assertion. Its evidence artifact shows a live, resumed `VoidLauncherActivity` at the account-authentication gate, with stable account and navigation controls. The smoke test incorrectly required resource IDs that were absent from the current screen. The loading-preview activity and screenshot checks succeeded.

Commit `927c044bf836349342e67a2cc346300b339644a6` updates the UI assertion to accept either the authenticated Play control or the local-account authentication control, checks stable navigation/account IDs, removes retired JREUtils JNI exports from the runtime ELF checklist, and adds the JREUtils adapter source to the Android workflow path filter. Await the new integrated workflow result; no Minecraft JVM/renderer/first-frame pass is implied.


### MojoExec build removal — 2027-01-02

The Android native build no longer configures, patches, compiles, or registers the MojoExec source submodule. GLFW and SDL already route EGL/Vulkan acquisition and CPU-affinity operations through the VOID runtime adapters; the Android workflow now checks that the MojoExec target and submodule do not reappear. The VOID-owned voidruntime, voidlinkerhook, and voidfopenhook targets remain in the build.

This removes the MojoExec build-time dependency, not every inherited identifier or every former-launcher dependency in the application. The git.artdeell Java namespace, Mojo-derived platform classes, mojort naming, and upstream GLFW fork remain separate migration work. The full Android build and device matrix must pass before declaring the runtime migration complete.

 
### GLFW Gradle dependency boundary — 2027-01-02

The pinned GLFW Android Java bindings still declared `:mojoexec:jni_bindings` as an API dependency even though their Java sources do not import or reference MojoExec classes. Root `settings.gradle` now removes that stale project edge with an idempotent `beforeProject` patch before Gradle evaluates `:glfw:jni_bindings`. The patch fails closed if the pinned upstream build file changes unexpectedly. This keeps GLFW's required Java bindings while removing its unnecessary MojoExec Gradle dependency.

### GLFW native build edge removal — 2027-01-02

The latest Android and Mesa candidate CI runs exposed one remaining active MojoExec edge outside the root CMake file: the pinned GLFW Android backend's own src/CMakeLists.txt rejected configuration unless a mojoexec target existed, then linked that target into glfw. Added an idempotent, fail-closed CMake patch that preserves GLFW's Android backend and its android/log platform links, removes only the obsolete MojoExec target check/link, and leaves glfw linked to the VOID-owned voidruntime target. The root runtime boundary guard now verifies that this patch is wired into configuration.

The failure was reproduced from exact HEAD 50baab01aebf8ea5985f941565385e0e52d37116 in Android and Mesa CI: CMake stopped at upstream glfw/src/CMakeLists.txt:185 with 'MojoExec is a required dependency'. Java unit tests and native host tests passed on that SHA. The next integrated Android/Mesa run must confirm the new patch applies and all ABIs configure/build; this is not yet a Minecraft launch fix.
### SDL stale MojoExec export removal — 2027-01-02

The integrated Mesa candidate build progressed past the GLFW Android dependency after the previous fix, then failed during SDL CMake configuration at upstream SDL CMakeLists.txt:4499: export(TARGETS SDL3-shared mojoexec ...) named a target no longer present in the build. The pinned SDL CMake file contains this as its only MojoExec reference. Added a fail-closed, idempotent CMake patch before add_subdirectory(sdl) that removes only mojoexec from SDL3-shared's generated export set. SDL3-shared remains built and exported, and its separate VOID runtime linkage remains unchanged. The runtime boundary CI guard now verifies this patch is installed.

This corrects the next confirmed native build blocker. It does not yet prove all native sources are free of MojoExec symbols or that Minecraft launches.
### VOID platform implementation namespace migration — 2027-01-02

The platform frontend implementation now resides in git.blessed.voidlauncher.platform.Platform. The historical git.artdeell.mojo.game.platform.Platform remains as a deprecated subclass facade so existing backend and upstream source references share the same inherited static platform state while migration proceeds. VoidRuntimeBridge now routes key, mouse, scroll and cursor operations to the VOID class directly. The VOID implementation also calls VoidMainThread and VoidContextExecutor instead of the legacy Mojo Tools and ContextExecutor wrappers.

Added a Java regression test for the compatibility facade's inherited fields/methods and a build-boundary guard that rejects reintroduction of legacy platform dispatch references. The initial test run exposed a missing explicit import in the test; that was corrected in commit 71b2810. The exact-SHA rerun and integrated Android build are pending. Backend implementations, SDL/GLFW adapters and their package dependencies remain to be migrated; the old facade is intentionally not removed yet.
### VOID runtime Android log linkage — 2027-01-02

The Mesa candidate build now passes GLFW and SDL CMake configuration and compiles the VOID runtime, but the final link fails on unresolved __android_log_print. The native runtime uses Android Logcat diagnostics and had not linked the NDK log library. Added the explicit target dependency target_link_libraries(voidruntime PRIVATE log) and a CI guard. This is the next confirmed build fix; Android/Mesa integrated rebuilds are required before calling the APK buildable.
### GLFW Vulkan provider header include path — 2027-01-02

The latest Android CI run advanced through CMake configuration and then failed compiling pinned GLFW src/vulkan.c because apply-glfw-provider-loader.cmake injects #include "void_runtime_vulkan_config.h" but the glfw target did not include the VOID runtime header directory. Added the target-scoped include directory to GLFW after add_subdirectory(glfw), preserving private include visibility. Added a CI boundary assertion for this include path. No source fallback or MojoExec implementation was restored.

### Blessed concurrency ownership migration — 2027-01-02

Commit `57104a0` moved the main-thread dispatcher, context-aware executor and task interfaces into first-party implementations under `git.blessed.voidlauncher.concurrent`. The VOID platform frontend and `VoidApplication` now consume that namespace. This follow-up replaces the former package implementations with deprecated forwarding adapters, preserving compatibility for unmigrated callers while making the new implementation authoritative. The Blessed executor owns weak-reference access directly and no longer depends on the old `VoidReferences` helper. The build-boundary script now asserts the new package declarations and rejects legacy concurrency imports in the migrated entry points.

Validation pending: the new source and compatibility adapters must pass the Java and integrated Android workflows on the exact commit. This batch does not remove MojoExec, the old platform/backend tree, or the separate `mojort`/AWT runtime.


### First-party JNI runtime library identity — 2027-01-02

The launcher-owned JNI hook/runtime target previously emitted `libmojort.so` and was loaded by `VoidJvmController` under the historical `mojort` name. The target and Java load contract now use `voidrt` / `libvoidrt.so`. The source files and their provenance have not been rewritten or re-licensed by this rename; inherited hook implementations still require a separate source-level provenance and replacement audit. The runtime boundary CI guard now rejects the old binary name in active CMake and Java source and requires the new target/load contract. This change requires a full Android build and ABI/package verification before deployment.
