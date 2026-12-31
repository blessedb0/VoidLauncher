# VOID Laucher — Agent 5 Execution Engineer

Updated: 2026-12-30 19:22 -03:00
Repository: `blessedb0/VoidLauncher`
Required branch: `void-launcher`
Mission state: IN PROGRESS — execution infrastructure blocked in this session

## Scope and evidence policy

Agent 5 owns execution infrastructure, build/install/launch testing, diagnostics, safe fixes outside protected Agent 1/2/3 implementation areas, regression and this progress record. This document distinguishes remote GitHub inspection from commands actually run in the execution container. No local clone, Gradle build, emulator boot, ADB install, app launch, screenshot, or Minecraft session is claimed unless explicitly recorded below.

## Checkpoint 1 — live repository recognition

### Repository and branch

- GitHub repository confirmed: `blessedb0/VoidLauncher`.
- Repository default branch: `void-launcher`.
- The required branch exists; branch search returned only `void-launcher` for the requested branch name.
- Live branch HEAD at inspection: `90105b0875aa2c1f124d481ba0d59c99072741c6`.
- HEAD message: `docs(qa): record JVM hook failure cleanup leak`.
- The latest 12 commits are documentation/QA records for Agent 4, including source-review findings for runtime, native JVM lifecycle, SDL/Mojort integration, CI saturation, and related launch risks. No source fix is implied by those documentation commits.
- Repository permissions expose push/admin, but no branch, release, version, tag, or source change was made by Agent 5 in this checkpoint.

### Project guidance and agent ownership

Read from the live branch:
- `AGENTS.md`
- `CLAUDE.md`
- `docs/AGENT_2_PROGRESS.md`
- `docs/AGENT_3_PROGRESS.md`
- `docs/AGENT_4_PROGRESS.md`

Ownership boundaries confirmed:
- Agent 1: VOID Mesa and native renderer integration (EGL/GLES/Vulkan/GLFW/renderer paths).
- Agent 2: Android application architecture, runtime/JVM, identity, build supply chain and integration.
- Agent 3: Controls/input migration and integration.
- Agent 4: integration QA/reliability findings and cross-agent handoffs.
- Agent 5: execution environment, external test harness, build/install/launch evidence, diagnostics and fixes outside protected implementation areas.

No Agent 1/2/3 protected implementation files were edited.

## Build graph and toolchain discovered remotely

Live configuration inspected:
- Root project name: `Void Laucher`.
- Android application module: `:app_void`.
- Gradle wrapper distribution: Gradle `8.14.5`.
- Android Gradle Plugin: `8.11.1`.
- Android compile SDK: `36`.
- Android NDK: `29.0.14206865`.
- Android namespace: `git.artdeell.mojo` (transitional; do not rename as an Agent 5 test fix).
- Application ID: `git.artdeell.mjlaunch`; debug suffix `.debug`.
- Product flavors: `full` and `noruntime`.
- Native build: CMake at `app_void/src/main/jni/CMakeLists.txt`.
- Included modules: `:forge_installer`, `:glfw:jni_bindings`, `:mojoexec:jni_bindings`, `:sdl:jni_bindings`, `:openal_android`, `:caciocavallo8`, `:caciocavallo17`.
- App compile source/target compatibility: Java 8.
- Integrated Android workflow sets up JDK 8 for Cacio Java 8 and JDK 17 for the Android build; its pinned LTW source sub-build uses JDK 11, NDK `28.2.13676358` and CMake `3.22.1`.
- Full APK includes the Java 8 runtime fetched from the upstream rolling asset with a SHA-256 pin. This is still a network dependency and remains subject to Agent 2's provenance/redistribution gate.
- The Android workflow checks out submodules, builds LTW from pinned source, obtains the Mesa candidate AAR, runs `:app_void:testFullDebugUnitTest`, builds `:app_void:assembleFullDebug` and `:app_void:assembleNoruntimeDebug`, then validates package/signature/alignment/native exports.

## CI and emulator capability observed

Current workflow: `.github/workflows/android.yml`.

The workflow includes an Android Emulator step using:
- API level 35 / Android 15
- `google_apis`
- `x86_64`
- Pixel 2 profile
- SwiftShader indirect GPU
- QEMU TCG forced through `ANDROID_I_WANT_MY_TCG=yes`
- Linux hardware acceleration disabled
- 1200-second emulator boot timeout

Important limitation: the current emulator script installs a prior APK and installs the new APK as an upgrade, then verifies PackageManager path. It does not launch the VOID Activity, assert that the UI is visible, collect application Logcat, capture a screenshot, or exercise Minecraft. Therefore this existing step is an install/upgrade smoke test, not proof of app launch or functional execution.

Actions snapshot at inspection:
- Current branch HEAD is `90105b0875aa2c1f124d481ba0d59c99072741c6`.
- The newest visible Java, Mesa and Android workflow runs are tied to older HEAD `660f1fe1f5f93b0edd5c8ec6a54f6b74ff6791e4`, not current HEAD.
- Java workflow run `52843170874` was queued.
- Mesa integration run `52843170872` was pending.
- Android workflow run `52843170864` was pending.
- Several immediately preceding runs were cancelled as newer commits arrived. Cancellation is not a build failure and not a pass.
- No Actions result at the live HEAD was observed. The latest documentation-only commits did not match the Android workflow's source/build path filters, so the pending older run cannot be represented as a build of HEAD.

## Execution container capability check

Commands actually run in the current container:
- `command -v git` → `/usr/bin/git`.
- `command -v java` → `/usr/bin/java`.
- `command -v gradle` → unavailable.
- `command -v adb` → unavailable.
- `command -v emulator` → unavailable.
- `git ls-remote https://github.com/blessedb0/VoidLauncher.git refs/heads/void-launcher` → failed before connecting: DNS could not resolve `github.com`.

Consequences:
- There is no checked-out working tree in this execution environment.
- No Android SDK/Build Tools/NDK/ADB/Emulator installation was found on PATH.
- The container cannot resolve GitHub, so it cannot clone the repository or download the Gradle wrapper/dependencies.
- The current session cannot compile, install, boot an emulator, launch the app, capture Logcat/screenshots, or run Minecraft locally.
- Remote GitHub file inspection is available, but it is not a substitute for a build or emulator execution.

## Open high-priority owner handoffs from Agent 4

These are source-review findings recorded by Agent 4, not defects reproduced by Agent 5:
1. Agent 2 runtime: `Os.setenv()` checked `ErrnoException` reportedly not handled in `VoidRuntimeEnvironment.setGameEnvironment()` — potential Java compile blocker. Verify against current source and Android compiler once build infrastructure is available.
2. Agent 2 runtime: possible incomplete cleanup if class-loader hook installation fails after JVM creation.
3. Agent 2 native runtime: JVM destroy appears to be called twice on normal return; FUTEX_WAKE argument appears to request zero waiters; executable basename buffer appears one byte too small; environment-block formatting can read past a fixed stack buffer.
4. Agent 2 game launch: automatic render-distance persistence mutation conflicts with the project requirement not to modify Minecraft graphics settings.
5. Agent 2 diagnostics: custom environment values reportedly logged verbatim; redact values and test with a sentinel secret.
6. Agent 1 renderer: renderer environment values reportedly logged verbatim.
7. Agent 2 game activity: Agent 4 previously recorded unresolved executor type calls as a compile blocker; re-check current source before action.

All remain unverified by Agent 5 until source re-check and reproducible tests. Protected owner code is not changed by this agent.

## Confirmed

- Repository, default branch and required branch confirmed remotely.
- Live HEAD recorded.
- Project guidance and Agent 2/3/4 progress records inspected.
- Gradle/AGP/SDK/NDK/module configuration inspected remotely.
- Existing Android workflow's emulator configuration and actual test scope inspected.
- Local environment lacks Gradle, ADB and Android Emulator executables.
- Direct GitHub clone access fails due DNS/network resolution.

## Failed

- Local `git ls-remote` failed: `Could not resolve host: github.com`.
- No local build/install/launch was possible because the required SDK/build/emulator tools are absent and network access is unavailable.

## Corrected and validated

- None. No code or configuration changes were made in this checkpoint.

## Corrected, not yet validated

- None.

## Blocked by infrastructure

- Local clone/checkout and source-level grep across the complete tree.
- Gradle wrapper/dependency download and Android/NDK compilation.
- ADB installation and emulator startup.
- Activity launch, Logcat, screenshots, interactive UI/control testing.
- Runtime/JVM, renderer/EGL and Minecraft execution.

## Not tested

- All build, install, launch, functional, runtime, renderer, Minecraft and regression levels.

## Exact next technical actions

1. Obtain an execution runner with network access and Android SDK/NDK/CMake/ADB/Emulator installed, or a repository-controlled GitHub Actions runner that can access the repository and emulator images.
2. Fetch the live `void-launcher` HEAD `90105b0875aa2c1f124d481ba0d59c99072741c6` and verify a clean working tree before running Gradle.
3. Run `./gradlew :app_void:testFullDebugUnitTest`, then `./gradlew :app_void:assembleFullDebug -PvoidMesaCandidate=true` using the workflow's required pinned source artifacts and toolchain. Preserve full logs and exact commit SHA.
4. Extend the existing emulator test (coordinating with Agent 2 because the Android workflow is shared) to launch the debug package's actual launcher Activity, assert the process and resumed Activity remain alive, collect filtered Logcat, and capture a screenshot. Do not call install/upgrade a launch test.
5. Reproduce and route each Agent 4 finding to its protected owner; independently implement host-side tests/harnesses outside protected code where useful.
6. Continue through runtime and renderer/Minecraft only when the emulator/device and licensed test account/runtime conditions permit.

No Release, tag, version number, APK artifact, branch, or protected implementation was changed by Agent 5.


## Checkpoint 2 — revalidation of Agent 4 source findings

The following source files were fetched again from the live branch after the initial checkpoint. These findings are now confirmed at source level, but none has been reproduced by a native/Android test because the execution environment remains unavailable.

### Agent 2 — Java environment compile and diagnostic exposure

File: `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java`  
Blob: `a2c14f26812658ba49a79963ae22c9897c4e6b51`

- `setGameEnvironment()` declares `throws IOException`, but invokes `Os.setenv()` and catches only `NullPointerException`. The Android API's checked `ErrnoException` is not handled or declared. Treat as a likely Java compile blocker until the Android compiler confirms it. Agent 2 owns the file; Agent 5 did not edit it.
- The same method appends every environment entry as `key=value` to `VoidLogger`. Since entries include user-provided `custom_env.txt`, arbitrary secrets may be disclosed in game logs. Source-level behavior is confirmed; actual secret exposure depends on user configuration. Agent 2 owns the fix.

### Agent 2 — JVM lifecycle and abort synchronization

File: `app_void/src/main/jni/jre_launcher/jre_launcher.c`  
Blob: `e30e7678de8585c776671fbd4c85c1c7a2036c84`

- After successful `initializeJavaVM()`, a false result from `installClassLoaderHooks()` frees app arguments and returns without destroying the VM or closing the runtime library handle.
- On the normal path, `DestroyJavaVM()` is called directly, then `unloadJavaVM()` calls `DestroyJavaVM()` a second time before `dlclose()`.
- These are source-confirmed lifecycle defects/risk points. Runtime impact and safe cleanup semantics still require targeted tests on supported Java runtimes. Agent 2 owns the file.

File: `app_void/src/main/jni/jre_launcher/abort_wait.c`  
Blob: `3ffe36940694214f9b9af4eadf343533be1bd73e`

- `abort_call()` invokes `syscall(SYS_futex, &futex_word, FUTEX_WAKE, NULL)`; for this syscall the wake-count argument is zero, so it does not request waking the waiter. This is a source-confirmed synchronization defect. A host-side futex test is still required. Agent 2 owns the runtime implementation.

### Agent 2 — native ProcessImpl hook memory safety and environment preservation

File: `app_void/src/main/jni/jvm_hooks/java_exec_hooks.c`  
Blob: `ae9adf7f6369212013513b7cf408460bd1c95b77`

- `prog_basename` is allocated with `basename_len` bytes, then `basename_len + 1` bytes are copied, including the NUL terminator. This is a one-byte stack overwrite.
- `replaceLibPathInEnvBlock()` uses the required length returned by `snprintf()` to copy from a fixed 1024-byte stack buffer. If the formatted value is longer than the buffer, the subsequent JNI copy reads beyond that buffer.
- The same helper explicitly replaces the complete environment block with only `LD_LIBRARY_PATH` and `PATH`, discarding unrelated entries. This is a source-confirmed compatibility regression.
- Agent 2 owns the native runtime files. Agent 5 did not edit them.

### Validation status

- Source re-fetch: confirmed for the four files and exact blob SHAs listed above.
- Compile reproduction: blocked; no Gradle/Android SDK/compiler in the container.
- Native reproduction: blocked; no NDK/native test runner is configured.
- Android/JVM runtime reproduction: blocked; no emulator or ADB.
- Fixes: none applied by Agent 5 because these are protected Agent 2 files.
- These are not counted as reproduced runtime failures and must remain open until owner fixes plus regression tests exist.


## Checkpoint 3 — emulator launch coverage added

- Updated the existing Android 15 emulator step in `.github/workflows/android.yml` to go beyond PackageManager install/upgrade validation.
- The emulator job now clears Logcat, invokes the launcher package through Android's launcher intent, waits for startup, captures ActivityManager state, asserts the launcher process `git.artdeell.mjlaunch.debug:launcher` exists, captures process-filtered Logcat and a screenshot, and fails on key startup exceptions (`FATAL EXCEPTION`, `UnsatisfiedLinkError`, `NoClassDefFoundError`, `ActivityNotFoundException`).
- Added an always-run artifact upload for emulator launch evidence. This does not publish a Release or alter the app version.
- CI changes are on `void-launcher`. The first run for commit `c29d9166107b0aaf5db0f33c4647f1f6eaa71117` was cancelled when the follow-up CI correction commit arrived; cancellation is not a test result. The follow-up commit is `0543f6a49e35654aa3514aac698ff8ccc790020b`; its workflow run has not yet appeared in the Actions API snapshot.

## Additional source-level launch-path issue for Agent 2

- Manifest declares `git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity`, but launcher entry `TestStorageActivity` explicitly starts `git.artdeell.mojo.LauncherActivity`.
- `git.artdeell.mojo.LauncherActivity` is a compatibility subclass of `VoidLauncherActivity`, but no declaration for that class or an activity-alias appears in the fetched `app_void/src/main/AndroidManifest.xml`.
- This appears to make the storage bootstrap fail with `ActivityNotFoundException` on the normal launcher path. The new emulator launch assertion is designed to catch this. Agent 2 owns the manifest/Android architecture; Agent 5 did not modify the protected manifest or activity code.
- Confirmation still requires the Android build and emulator run. The source discrepancy is not being represented as an observed crash.

## Current CI validation

- Agent 5 launch-evidence harness committed in the required branch.
- Build and emulator run for the latest commit: not yet available in the Actions API at checkpoint time.
- The run for the immediately preceding CI harness commit was cancelled by the next push due to workflow concurrency policy; no build result is inferred from it.


## Checkpoint 4 — branch and CI queue revalidation

- Current branch HEAD re-read from GitHub: `09f5a51dd90d578765a3db763a74d5eb952b3ce0` (commit message: `docs(qa): flag installer sandbox trust bypass`).
- The Agent 5 Android launch-harness run remains queued: run `52852830447`, head `0543f6a49e35654aa3514aac698ff8ccc790020b`, job `build` queued with no runner assigned and no steps started. It is not a build pass or failure.
- The branch has advanced beyond the commit attached to that run. Therefore the queued run does not validate the current HEAD.
- The Android workflow source currently retains the install/upgrade + launcher-intent + ActivityManager/process + filtered Logcat + screenshot checks. Evidence upload is guarded with `if: always()`.
- The workflow's existing Android test still does not launch Minecraft, validate a real-device ARM64 EGL/Vulkan path, or interactively exercise controls.
- The workflow is a large shared integration pipeline with Agent 1/2/3 dependencies and release-gated steps. Agent 5 has not changed protected application/native code or altered release/version behavior.
- No Android runner was assigned at the latest poll. The local container remains without Gradle, ADB, emulator, Android SDK/NDK and network access; no local execution is claimed.
- CI queue contention remains an infrastructure blocker. No evidence supports declaring the integrated build or launcher test successful.


## Checkpoint 5 — explicit Activity navigation integration guard

- Added `.github/scripts/check_activity_references.py`, a standard-library Python static check that resolves explicit Java `new Intent(..., Activity.class)` targets against the app source declarations and Android manifest registrations.
- Added the check to the Android workflow immediately after checkout and added its path to the workflow trigger filters.
- The checker supports the module's Groovy `namespace '...'` syntax and expands relative manifest Activity names using that namespace.
- The check is intentionally a validation gate, not an automatic manifest edit. It will identify stale or undeclared Activity targets for Agent 2 to resolve while preserving ownership of Android navigation and manifest implementation.
- The check has not yet run on a GitHub runner. Latest observed Android workflow runs remain queued; no static-check, compile, APK, emulator or launch result is claimed.
- Agent 5 did not edit the manifest, Java Activity implementations, renderer, runtime/JVM or controls implementation.


## Checkpoint 6 — isolated checker behavior tests

- Ran an isolated temporary-repository test of the Activity-reference parser with a Groovy `namespace 'demo'` declaration and relative/qualified manifest Activity names.
- Positive case: a source-backed explicit Activity target declared in the manifest passed.
- Negative case: an explicit target absent from source and manifest was rejected with both missing-source and undeclared-manifest diagnostics.
- These are synthetic parser tests only. The checker has not yet been executed against the complete live application tree because no repository checkout is available in the local container.
- Current branch HEAD at this checkpoint: `ee42df85b606a84504be451231bdcdf056c9a54d`.
- Android workflow run `52857417150` for checker integration remains `queued`; job state: `queued`. No result is inferred while no runner has started.


## Checkpoint 7 — emulator failure evidence hardening

- Reworked the emulator smoke-test command so install/launch failures no longer short-circuit evidence collection.
- The emulator step now attempts to preserve PackageManager output, ActivityManager state, PID output, full Logcat, PID-filtered Logcat, screenshot and screenshot errors before evaluating final assertions.
- The final gate requires successful upgrade and launcher invocation, a live `:launcher` process, a non-empty screenshot, a resumed-Activity record naming `VoidLauncherActivity`, and no fatal startup/linkage/class-resolution exceptions in full Logcat.
- Corrected carriage-return normalization for the PID output.
- The change is limited to CI test orchestration; no app implementation, renderer/runtime/controls code, version, release or APK was modified.
- Branch HEAD at this checkpoint: `936225332456289674ee99123a8ccea782ea51d8`.
- Latest Android Actions snapshot: `52857711403` queued @ `936225332456`; `52857679145` completed/cancelled @ `eb3a587d6732`; `52857417150` completed/cancelled @ `c107f5c0d8c5`; `52857335982` completed/cancelled @ `f790b958632b`; `52852830447` completed/cancelled @ `0543f6a49e35`; `52852724139` completed/cancelled @ `c29d9166107b`; `52843170874` queued @ `660f1fe1f5f9`; `52843170872` pending @ `660f1fe1f5f9`. No run has supplied a build or emulator result yet.


## Checkpoint 8 — targeted explicit-intent cross-check

- Re-fetched the launcher bootstrap, installer, notification, application and navigation source files from the live branch.
- Confirmed that the bootstrap and installer completion notification still reference the compatibility `git.artdeell.mojo.LauncherActivity`, while the manifest registers `git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity` and does not register the compatibility Activity.
- Confirmed the other explicit Activity targets in the reviewed files (`MissingStorageActivity`, `AWTActivity`, `VoidFatalErrorActivity`, `VoidCustomControlsActivity`, and `VoidLauncherActivity`) have corresponding manifest registrations.
- This is a targeted source cross-check, not execution of the complete checker across all 474 Java files and not a runtime reproduction. Agent 2 retains ownership of the manifest/navigation correction.


## Checkpoint 9 — Mesa candidate dependency provenance recheck

- Re-queried the pinned Mesa candidate workflow run `52063206568`.
- GitHub reports the upstream Mesa candidate workflow completed with conclusion `success`; all four ABI build jobs and the final AAR assembly/inspection job completed successfully.
- The `void-mesa-upstream-26.3.2-candidate` artifact exists, is not expired, and is scheduled to expire on 2027-01-26.
- This confirms the Android workflow's referenced candidate artifact is present and its producing workflow passed. It does not independently reproduce the artifact SHA-256 check or prove runtime rendering on a device; the Android workflow still performs its own checksum verification.


## Checkpoint 10 — corrected emulator-test placement in Android workflow

- Final workflow review found the failure-evidence command had been inserted into the preceding APK-validation step, before the Android emulator action had booted. That placement would call ADB too early and fail the integrated job.
- Removed the misplaced ADB/install/launch command from APK validation. That step now only downloads and inspects the previous release APK, compares package IDs and version codes, and validates native payloads.
- Moved the diagnostic install/launch command into the Android 15 emulator runner script, where ADB is available. It collects full Logcat, PID-filtered Logcat, ActivityManager state, process ID and screenshot before evaluating startup assertions.
- Re-read the resulting workflow from GitHub and confirmed the ADB script is nested under the emulator-runner action and the prior-release checks remain in the normal build job.
- This fixes a CI orchestration defect introduced during Agent 5's earlier diagnostic enhancement. It does not establish a successful run; run `52861573429` is queued for commit `de22a4958fdeaf7f891024c1d468106ef5ab95f1`.
- Current branch HEAD before this documentation update: `8e9d11cb61df57851f3296dcb37078685d358aa5`.


## Checkpoint 11 — component-check scope and manifest-source handling

- Expanded the static guard to include explicit Intent targets for Activities, activity aliases, Services and BroadcastReceivers rather than treating every explicit Intent as an Activity.
- Scoped strict source/manifest validation to VOID-owned `git.artdeell.*` components. Components from external libraries may be supplied by dependency manifests and are not incorrectly required to exist under `app_void/src/main/java`.
- Kept the guard focused on the current app manifest and Java source tree; it does not claim to replace the Android manifest merger.
- The known compatibility `git.artdeell.mojo.LauncherActivity` references are VOID-owned and remain absent from the manifest, so the check is expected to report them until Agent 2 resolves the Activity registration/intent target.
- The guard change is CI-only and does not modify Android implementation ownership.
- Branch HEAD at this checkpoint: `6d63ec42cd0ee933e25be9d6a9a6edad4274cd39`.
- Latest Android run snapshot: `52861822970` queued @ `6d63ec42cd0e`; `52861765507` completed/cancelled @ `768fd9dce79b`; `52861573429` completed/cancelled @ `de22a4958fde`; `52857711403` completed/cancelled @ `936225332456`; `52857679145` completed/cancelled @ `eb3a587d6732`; `52857417150` completed/cancelled @ `c107f5c0d8c5`.


## Checkpoint 12 — Java test workflow queue control

- Added a branch-scoped GitHub Actions concurrency group to `.github/workflows/void-java-tests.yml`, with cancellation of superseded runs.
- The Java unit-test workflow previously had no concurrency control while running on frequent Java-source pushes, allowing stale queued test runs to accumulate. New pushes to this workflow now retain only the newest run for the branch.
- Existing queued runs created before this concurrency policy are not assumed to be cancelled retroactively.
- The Android, Mesa integration and native provider workflows already define their own concurrency groups.
- Verified the Java workflow source now contains the concurrency group. No test result is claimed.
- Branch HEAD before this documentation update: `31ecd33fa7c638e3c71c480b150544846f00c461`.
- Recent Actions runs: `52861950110` VOID Java Unit Tests: queued; `52861822970` Void Laucher • Android: queued; `52861765507` Void Laucher • Android: completed/cancelled; `52861573429` Void Laucher • Android: completed/cancelled; `52857711403` Void Laucher • Android: completed/cancelled; `52857679145` Void Laucher • Android: completed/cancelled; `52857417150` Void Laucher • Android: completed/cancelled; `52857335982` Void Laucher • Android: completed/cancelled.


## Checkpoint 13 — preserve runtime evidence when static component audit finds a defect

- Moved the explicit VOID component/Intent audit from the start of the Android job to immediately after the Android 15 emulator smoke test.
- This ordering lets the APK build and emulator test execute first, so an existing component-registration defect can produce real ActivityManager/Logcat/screenshot evidence instead of stopping the job before runtime.
- The emulator evidence upload remains guarded by `if: always()` and runs after the static audit, so evidence is retained even if the audit fails.
- Release publication remains gated on full job success; a failed runtime or static check prevents the release step.
- Re-read the workflow and verified the order: emulator test, static component audit, always-run evidence upload.
- Branch HEAD before this documentation update: `ee65a2495267630adb5e36c348633012e0a7e0cc`.
- Latest Android run snapshot: `52862043203` pending; `52861950110` queued; `52861822970` completed/cancelled; `52861765507` completed/cancelled; `52861573429` completed/cancelled.


## Checkpoint 14 — regression suite for the component Intent guard

- Added `.github/scripts/tests/test_activity_reference_checker.py` with isolated temporary-repository fixtures.
- The suite covers declared Activities, Services, BroadcastReceivers, activity aliases, fully qualified `Intent` constructors, and external dependency components; negative cases cover VOID components missing from the manifest and manifest entries with missing VOID source classes.
- Updated the checker to recognize fully qualified `android.content.Intent` constructor syntax and to accept manifest activity aliases without requiring a Java class for the alias name.
- Added the regression suite to the Android workflow before dependency preparation; the live source/manifest audit remains after emulator evidence collection.
- Added the test file to the Android workflow path filters.
- The new regression suite has not yet run on GitHub Actions; the latest Android workflow remains queued/pending. No test pass is claimed.
- Branch HEAD before this documentation update: `1bdd49ad6f0e2689e8365aa65e48437d725546c9`.


## Checkpoint 15 — emulator package identity derived from the APK

- Removed the hard-coded debug application ID from the emulator launch script.
- The APK validation step now writes the package name extracted by `aapt dump badging` to `out/package-name.txt` after confirming the previous and new APKs share the same package ID.
- The Android 15 emulator script reads that exact package name for PackageManager, process and launcher-intent checks.
- This keeps the execution harness aligned with the APK under test while preserving the explicit upgrade-identity assertion; a future application-ID migration must still deliberately handle update compatibility.
- Re-read the workflow and verified the emulator script no longer embeds the legacy package ID.
- Branch HEAD before this documentation update: `b583b4e6d1d32c78fdd3d4309400eba8efd5600a`.


## Checkpoint 16 — imported component resolution regression coverage

- Added a positive regression case for an explicitly imported VOID Activity class referenced by simple name in a fully qualified `android.content.Intent` constructor.
- The fixture declares the imported class in a separate Java package and in the manifest, verifying import resolution rather than same-package fallback.
- Current component-checker suite contains 4 test cases.
- The suite remains pending execution in GitHub Actions; this checkpoint records source changes only.
- Branch HEAD before this documentation update: `a2a482fcabd7cfa48bdff30a59eb475f6d2349a0`.


## Checkpoint 17 — manifest/source consistency guard expanded

- Expanded `.github/scripts/check_activity_references.py` to inspect manifest-declared VOID application components even when no explicit Java Intent references them.
- Added manifest provider coverage and validation of the application class itself.
- Added a regression case for a manifest component that has no Java source class and is not referenced by an Intent.
- Corrected the imported-component fixture's escaped newline so the test compiles as a real Java source file rather than containing literal backslash-n text.
- Changes are on `void-launcher`; the checker test suite now contains 5 cases.
- Android workflow run `52867235628` (head `412a2ed293ccbf97e045ac864f8ad625515ba6e3`) was created and remains queued with no runner/job steps assigned. No test, APK build, emulator or launch pass is claimed.

## Checkpoint 18 — additional source-level Android issue identified

- Latest source commit `c9152ae8b833d0932b5b6725e240724d7e4496be` adds `VoidShowErrorActivity` but the current `AndroidManifest.xml` does not declare that Activity.
- This is a source-level registration gap. The class is not yet referenced by an explicit Intent in the inspected commit, so the current explicit-Intent guard does not detect it; the manifest/source consistency guard checks the opposite direction (manifest entries without source).
- Owner: Agent 2 (Android application architecture/manifest). Agent 5 did not edit the Activity or manifest.
- Required follow-up: either register the Activity if it is part of the active launch/error path, or remove the unused class after confirming no in-flight caller depends on it. Do not register it blindly without checking its process, export and lifecycle requirements.
- The latest Android workflow is still queued; no integrated build or runtime behavior is verified.


## Checkpoint 19 — re-audit of earlier runtime findings against current source

The current branch was re-fetched after the latest Agent 1/2 commits. The initial Agent 4 findings are not all still present; status is corrected below.

### Confirmed fixed in current source

- `jre_launcher.c`: the previous duplicate `DestroyJavaVM()` path is no longer present. Current code centralizes destruction in `unloadJavaVM()`, nulls the VM pointers after successful destruction, and retains the shared-library handle if shutdown fails.
- `jre_launcher.c`: failure of `installClassLoaderHooks()` now calls `unloadJavaVM()` before returning, addressing the previously identified VM/handle leak on that path.
- `java_exec_hooks.c`: the previous `basename_len + 1` copy overflow pattern is absent; the current helper allocates the copied byte-array length plus its NUL terminator.
- `java_exec_hooks.c`: the previous fixed 1024-byte environment formatting buffer/read-past-end pattern is absent; current replacement uses a dynamically sized allocation with checked size arithmetic.
- `VoidRuntimeEnvironment.java`: custom environment values are now redacted by default in the launcher log, with only a narrow diagnostic allowlist.
- `VoidLauncherPreferences.java`: fresh-install default for `PREF_DISABLE_BLOCKLIST` is now `false`, so the missing NoBlocklist agent is not appended by default.
- `AndroidManifest.xml`: `VoidFatalErrorActivity` is now assigned to the separate `:crash` process, addressing the earlier same-process crash-UI termination finding.

### Still open in current source

1. **Likely Java compile blocker — checked Android exception not handled.** `VoidRuntimeEnvironment.setGameEnvironment()` invokes `android.system.Os.setenv()`, but catches only `NullPointerException` and declares `IOException`. The checked `android.system.ErrnoException` is neither caught nor declared. This requires an Android compile to confirm, but the current source signature is inconsistent with the Android API contract. Owner: Agent 2.
2. **Futex wake count is zero.** `abort_wait.c` calls `syscall(SYS_futex, &futex_word, FUTEX_WAKE, NULL)`; the fourth syscall argument is the wake count, so NULL/zero does not request waking the waiter. Owner: Agent 2.
3. **Child environment compatibility regression.** `replaceLibPathInEnvBlock()` still explicitly replaces the full child environment with only `LD_LIBRARY_PATH` and `PATH`. This drops unrelated variables required by some child processes/mods. The fixed-size buffer overflow is gone, but environment preservation is not fixed. Owner: Agent 2.
4. **Conditional missing Java agent.** The NoBlocklist preference defaults safely to false, but setting it true still appends `NoBlocklist-1.0-SNAPSHOT-all.jar`; the repository does not contain the artifact or a verified build/download source. Enabling the preference can therefore break JVM startup. Owner: Agent 2.
5. **Unregistered new Activity.** Commit `c9152ae8b833d0932b5b6725e240724d7e4496be` adds `VoidShowErrorActivity`, but the current manifest has no declaration for it. It is not yet proven to be an active launch target; either register it with the correct lifecycle/process attributes or remove it after checking in-flight callers. Owner: Agent 2.

### CI status

- Android workflow run `52867235628` for the checker changes was queued, then cancelled when later commits arrived on the shared branch. It did not start a runner and produced no test result.
- The checker suite is configured as the first Android workflow step, but its five cases have not yet executed in CI.
- No Android Gradle compile, APK build, emulator launch, UI interaction, native test, controller test or Minecraft session is claimed as passed.


## Checkpoint 20 — controls launch target and manifest regression coverage

- Found a concrete launcher UI routing defect in `VoidHomeFragment`: the custom-controls button launched the legacy `git.artdeell.mojo.CustomControlsActivity`, while the current manifest declares `git.artdeell.voidlauncher.controls.ui.VoidCustomControlsActivity`.
- Updated the launcher fragment import and explicit Intent to use the registered VOID Activity. This avoids an ActivityNotFoundException when opening custom controls and routes through the current controls implementation.
- Expanded the component-checker regression suite from five to seven cases. The fixture now covers the Application class and ContentProvider; additional negative cases verify that a missing Application or Provider source is detected. The provider test now supplies a valid Application source so it isolates the provider failure.
- Re-audited `VoidShowErrorActivity`: it is now declared in the current AndroidManifest.xml, so the previous unregistered-Activity finding is closed.
- The checker still has not been executed by a runner in this environment. No Android compile, APK, emulator, control interaction or Minecraft launch is claimed as passed.


## Checkpoint 21 — VOID navigation rail restored and wired to existing controller

- Re-audit found that `VoidNavigationController` bound five navigation IDs, but `activity_void_launcher.xml` contained none of them. All five lookups returned null, making the controller silently inert.
- Added the missing five-item dark navigation rail (Home, Instâncias, Loja, Controles, Configurações) using existing VOID vector assets, string resources and `void_nav_item` selector. Constrained the main fragment container to the rail's right edge so the rail does not cover launcher content.
- Static resource check confirms all five expected IDs exist, every referenced string resolves, and all five icon drawables plus the selected-state background exist.
- Added a follow-up selected-state mapping for the instance editor and profile-type selection screens so the Instâncias item remains selected during those flows.
- Android workflow run `52867859401`, Java unit-test run `52867859361` and Mesa integration run `52867859328` were queued at last check. No runner had started; no XML resource compilation, APK build, emulator, UI interaction or native test is yet confirmed.


## Checkpoint 22 — additional launcher/auth reliability fixes and finding reconciliation

### UI/auth changes

- `VoidAccountSpinner.reload()` no longer throws an uncaught `RuntimeException` on its executor thread when account storage returns `IOException`. It reports the failure on the UI thread when the hosting Activity is still available.
- The local-account host contract now returns a success flag. The local-login fragment returns to Home only after account creation succeeds; storage failure leaves the user on the login form and displays the error.
- `VoidInstanceEditorFragment.save()` now returns success/failure. The editor remains open when persistence or rename fails instead of navigating away and discarding the user's unsaved edits.
- Runtime and renderer selections are validated before persistence to avoid null/invalid adapter selection crashes.
- The VOID navigation rail and its five navigation targets are present in the activity layout; its item heights use weighted sizing and a 40dp minimum so the rail adapts to landscape height.

### Runtime finding reconciliation from latest Agent 2 source

- **Closed at source level:** `VoidRuntimeEnvironment` now catches `ErrnoException`, `IllegalArgumentException` and `NullPointerException` from `Os.setenv()`, logs the failure and propagates it as `IOException`. Compile/runtime validation remains pending.
- **Closed at source level:** `abort_wait.c` now requests one waiter from `FUTEX_WAKE`, handles interrupted/woken waits, guards setup against duplicate threads and has a native fallback when the Java exit callback cannot complete. This still needs native/device testing.
- **Still open:** `java_exec_hooks.c` replaces the child process environment with only `LD_LIBRARY_PATH` and `PATH`; unrelated environment variables are not preserved.
- **Still open pending artifact verification:** enabling the NoBlocklist preference still appends the named Java agent JAR; confirm the artifact is packaged or disable/guard the option when absent.
- **Closed at source level:** `VoidShowErrorActivity` is now registered in the manifest.

### CI evidence

- Native provider-host test run `52867950387` completed successfully. Its steps passed: provider/adapter tests, GLFW provider patch validation, isolated EGL swap instrumentation tests, SDL provider compatibility validation and MojoExec-to-VOID namespace patch validation.
- Android run `52868238120` and Java unit-test run `52868238092` were queued at the latest check. No Android build, checker execution, emulator launch, UI interaction or Minecraft session is claimed as passed.


## Checkpoint 23 — additional UI lifecycle and instance persistence corrections

- `VoidInstanceSpinner` now dismisses its popup and clears popup/list references when detached, preventing a stale profile dropdown from retaining a window/context while the launcher swaps fragments or exits.
- `VoidInstanceRepository.renameInstanceDirectory()` now returns without renaming when the requested normalized directory name is already the current directory. Previously, saving an unchanged name could create a suffixed duplicate directory on each subsequent save.
- Added a regression test that renames an instance once, repeats the same rename, and verifies that the storage directory remains unchanged.
- `VoidLauncherActivity` no longer aborts startup when Android rejects the optional `TMPDIR` environment update; it logs the failure and continues with the platform default.
- Game launch now checks the version catalog lookup before passing the result to `VoidMinecraftDownloader`, preventing a null version object from reaching the download path.
- The top-bar title now uses the exact `app_short_name` resource (`Void Laucher`), and the navigation rail uses the same pure-black app background as the top bar.
- Expanded the Android JNI export gate to include `VoidRuntimeBridge.changeWorkingDirectory` and `VoidRuntimeBridge.setLibraryOverrides`; source audit confirms both JNI implementations are compiled into `libvoidruntime`.

### Checker and CI evidence

- Expanded the explicit-component checker to validate `activity-alias` targets against declared manifest Activities. The regression suite now has eight cases.
- Manually executed the current checker source against eight temporary fixtures: declared component types/alias/external target, imported component resolution, unregistered Intent target, missing source class for a referenced manifest component, unreferenced orphan manifest component, missing Application class, missing Provider class, and undeclared alias target. All eight fixture checks passed.
- Android workflow run `52869107360` completed the `Test Android component checker` step successfully, then was cancelled during pinned LTW NDK installation before Gradle compilation or APK generation.
- Subsequent Android/Java/Mesa workflow runs were repeatedly cancelled or queued as concurrent commits landed. No full Android build, emulator launch, controls interaction, JNI runtime test or Minecraft session is claimed as passed.

### Remaining verified risks

1. `java_exec_hooks.c` still replaces the environment for the configured FFmpeg child process with only `LD_LIBRARY_PATH` and `PATH`; custom environment variables are not preserved for that FFmpeg launch.
2. The NoBlocklist preference still needs final packaged-artifact verification when manually enabled.
3. `VoidCrashReporter` uses `AtomicFile`, but concurrent writes from multiple Android processes to the shared crash-report path are not serialized by an interprocess lock.
4. JNI bridge integration, native library override behavior, Android resource compilation, Java unit tests and real Minecraft startup still require a successful uninterrupted CI/device validation run.


## Checkpoint 24 — logger security, lifecycle and build-error corrections

- Replaced the remaining game-launch `Logger.appendToLog()` calls with the VOID-owned `VoidLogger.append()` API.
- Corrected the legacy `Logger.begin()` compatibility adapter to handle the checked `IOException` from `VoidLogger.begin()` without introducing a checked exception into old call sites.
- Fixed a compile failure reported by Java CI in `VoidLauncherDiagnostics.java`: a dangling renderer-log concatenation remained after the new formatter call. Removed the invalid continuation.
- Expanded native log filtering to operate on complete lines rather than independent pipe-read chunks. The `Session ID is` marker is now checked across chunk boundaries; oversized lines are dropped instead of risking a partial sensitive-line leak.
- Native log lines are written under one mutex acquisition so concurrent logger calls cannot interleave a line and its newline. Listener copies are only allocated while a listener is active.
- `LoggerView` now caps retained UI log text at 250,000 characters, uses an editable buffer for bounded trimming, clears the native listener when detached, reattaches it when appropriate, and ignores queued callbacks after the view is hidden.
- Added the three VOID logger JNI symbols to the APK native-export audit alongside the VOID runtime bridge symbols.

### Test evidence and current blockers

- Java unit-test run `52870196513` reached Gradle compilation and failed at `VoidLauncherDiagnostics.java:46` due to the malformed renderer log continuation. The source correction is committed as `1c8bab93`.
- Java unit-test run `52870408197` is for the intermediate commit before that correction and is not a valid post-fix result.
- Java unit-test run `52870511198` and Android run `52870511316` are queued for the corrected source line; no result is claimed yet.
- Native provider/adapter host tests run `52870320683` passed all listed steps.
- The Android workflow's component checker step passed in run `52869107360`; that run was cancelled later during pinned LTW build preparation, before Gradle APK compilation.
- The line-filter behavior was manually exercised at every two-chunk split point for the session marker; safe lines were preserved and oversized lines were dropped. This is a focused algorithm check, not a substitute for native compilation.

## Checkpoint 25 — Android smoke-test signal isolation and CI failure triage

- Reviewed recent Java/Mesa workflow logs instead of treating cancelled runs as validation. Java run `52872219480` (commit `505295d5`) failed during compilation with 12 errors; Mesa run `52872412952` (commit `343604f6`) failed during compilation with 10 errors. These runs predate several Agent 7 compile/API corrections now present on the branch, so they are historical evidence and do not establish the state of current HEAD.
- Reconciled the current Android workflow: the component-checker regression suite is executed by the `Test Android component checker` step. It completed successfully in Android run `52872680702` on commit `96b88cca`; that run had not yet reached Gradle compilation/APK generation at the last poll.
- Found a false-positive risk in the emulator launch smoke test: fatal-error signatures were searched in the entire emulator Logcat, so an unrelated Android/system process could fail the VOID launcher test. Updated the assertion to inspect the already captured launcher-process Logcat while retaining the complete emulator Logcat as an uploaded diagnostic artifact.
- CI change commit: `a30c89e13eecd5b4b182f9b31ae3cbc9b7db39d4`.
- The Android workflow run for that CI change (`52873001421`) was cancelled after subsequent shared-branch commits arrived, before the updated assertion executed. It is not a pass. Newer Android run `52873029022` and Java run `52873029044` are pending on `0eef065eaab3c69cdd9780ef6d0e8a3f3cb79225`.
- No full Android build, APK install, Activity launch, emulator interaction, ARM64 device run, JVM startup or Minecraft launch is claimed as passed.

## Checkpoint 26 — post-failure compile triage and owner corrections

- Java unit-test run `52872893324` on commit `e006853d` reached `:app_void:compileFullDebugJavaWithJavac` and failed with six source errors:
  - `VoidStoragePermissionActivity` referenced `VoidMissingStorageActivity` through the wrong package.
  - `VoidDownloader` passed a buffer size where the HTTP transport expected a reusable byte array.
  - `VoidMinecraftDownloader` referenced a missing mirrored-download entry point and an obsolete `MoJsonExtras` lookup.
  - `VoidGameActivity` passed `VoidInstance` to the legacy `Instance` game-runner signature.
- These failures were verified from the completed Gradle log, not inferred from source inspection. They were subsequently addressed by owner commits `783a124a`, `01b44bf5`, `d7c97c2d`, `ed38df67`, and `2c737ef4`. Agent 5 did not edit those protected implementation files.
- The same log's storage package error was independently rechecked against the live source tree; the owner corrected the import/package reference in `2c737ef4`.
- Post-correction validation remains pending: Java run `52873029044` (commit `0eef065e`) was still executing Gradle unit tests at the last poll; later Java run `52873244019` and Android run `52873244017` were queued for commit `2c737ef4`. No compile pass is claimed until one of those post-fix runs completes successfully.

## Checkpoint 27 — Android CI gate ordering and emulator readiness validation

- Moved the real-repository explicit Activity/Manifest checker directly after its isolated regression tests, before pinned LTW/Mesa downloads and compilation. A component wiring defect now fails fast instead of consuming the long native setup first.
- Replaced the emulator smoke test's fixed 15-second delay with a bounded readiness poll (up to 60 seconds) that waits for both the resumed `VoidLauncherActivity` and the launcher process before collecting final diagnostics.
- Workflow change commit: `e814b71176335f70a87eebed4489e7e1bb9e9265`.
- Executed `bash -n` against the exact generated one-line emulator script: PASS.
- Executed a mock-ADB integration harness against the exact script: unrelated system-process `FATAL EXCEPTION` did not fail the launcher smoke test; an app-process `FATAL EXCEPTION` correctly failed it. Both expected outcomes passed.
- These are shell syntax and mocked-command tests only. They do not substitute for the real Android emulator job.
- At documentation time, Android run `52873244017` and Java run `52873244019` for owner fix `2c737ef4` were queued; no post-fix compile or emulator result is claimed.

## Checkpoint 28 — early component gate found and reconciled a stale launcher target

- The moved real-source component checker executed in Android run `52873742367` (commit `a572e30d`) and failed fast before the expensive LTW/Mesa build. It identified `VoidInstanceInstaller.java` starting the compatibility class `git.artdeell.mojo.LauncherActivity`, which was not registered in the manifest.
- Rechecked current source at HEAD `42ce7c27`: `VoidInstanceInstaller` now starts the registered `VoidLauncherActivity`, and the manifest declares that exact component. The owner correction is present; no Agent 5 source edit was needed.
- Java run `52873244019` (commit `2c737ef4`) and a later run `52873790073` (commit `3874aff7`) failed compilation on `VoidGameActivity.java:312`, where a `File` was passed to the legacy `ControlLayout.loadLayout(String|CustomControls)` API. Owner commits `ce529882` and `255fbe73` corrected the control-layout loader call. The latest source now needs a fresh completed Java run to confirm.
- Latest Java, Android and Mesa runs associated with the owner fixes at commit `77bc3b1c` were queued at the last poll. No post-fix compile, APK, emulator or Minecraft result is claimed.
## Checkpoint 29 — remaining checked-exception compile blocker in game startup

- Java run `52873976409` on commit `77bc3b1c` reached javac and failed at `VoidGameActivity.java:149`: the call to `VoidAssetManager.extractDefaultSettings(this, instance.getGameDirectory())` does not handle the method's declared `IOException`.
- Re-fetched the current source at HEAD `5a7d6af2`: `VoidAssetManager.extractDefaultSettings(Context, File)` still declares `throws IOException`, while the game Activity call remains outside a try/catch and `onCreate()` does not declare it. This is a confirmed current source-level compile blocker, not merely an old log finding.
- Owner: Agent 2 (Android/game startup integration). Agent 5 did not edit the protected Activity or asset-manager implementation.
- Java run `52874265910` on the subsequent source commit `5aedd5c0` was in progress at the last poll. A successful post-fix compile is not available; the current source recheck means this specific call still needs correction.
## Checkpoint 30 — IOException blocker reproduced on the next source revision

- Java run `52874265910` on commit `5aedd5c0` completed its Gradle compile phase and failed again at `VoidGameActivity.java:149` with `unreported exception IOException` from `VoidAssetManager.extractDefaultSettings(...)`.
- This is a second independent javac reproduction after the earlier failure on `77bc3b1c`; the later runtime archive change did not resolve the startup compile blocker.
- The latest branch head at this checkpoint is recorded by the live branch query; the call site and throwing method remain in Agent 2's ownership area. No Agent 5 workaround was applied.
- The Android workflow run `52873976410` for `77bc3b1c` was cancelled before its build stage; the newer Android run for `5aedd5c0` remains queued. No APK build or emulator validation is available.
## Checkpoint 31 — Agent 2 corrected the checked IOException startup blocker

- Agent 2 committed `90948e6968fd5893f835679b6b635fb95c3d15e3` (`fix(game): handle settings extraction failures before startup`).
- Re-fetched `VoidGameActivity.onCreate()`: the default-settings extraction and Minecraft options load are now inside a try/catch for `IOException`; on failure the Activity routes the error through `VoidErrorPresenter.showDownloadError()`, finishes, and returns before starting the game service. The compile blocker recorded in Checkpoints 29–30 is closed at source level.
- Validation is still pending. Mesa candidate run `52874376129` on `90948e69` had reached the Java unit-test step with no failure reported at the last poll. Newer Java run `52874564531` and Android run `52874564526` were queued on `934f3931`. Do not count source correction as a compile pass until one of those runs completes.
## Checkpoint 32 — compile now passes; three unit-test failures isolated

- Java/Mesa run `52874376129` on commit `90948e69` passed Java compilation after Agent 2's IOException fix and executed 267 unit tests. The task failed with three test failures; this is the first evidence that the checked-exception compile blocker is resolved, but the test suite is not green.
- `VoidAccountRepositoryTest.rejectsOversizedAccountJsonWithoutParsingIt` failed with `RuntimeException` at the repository-load assertion. Source inspection shows the oversized-input path intentionally logs through `android.util.Log.w`; the local Android stub throws unless test defaults are enabled or logging is abstracted. Likely test-infrastructure issue; verify the full exception cause before changing the test runtime. Owner: Agent 2 / test setup coordination.
- `VoidInstanceRepositoryTest.selectedInstancePreferenceCannotEscapeInstancesDirectory` failed with `RuntimeException` on the invalid-selection path. The repository intentionally emits `Log.w` for a rejected external path, matching the same local Android Log-stub failure pattern. Owner: Agent 2 / test setup coordination.
- `VoidJavaArgumentPreprocessorTest.removesDanglingModuleAndClasspathSwitchesSafely` failed an assertion. Reproduction by source inspection: when arguments are `["--add-exports", "-cp"]`, the preprocessor consumes `-cp` as the value for `--add-exports` and leaves `--add-exports=-cp`, instead of treating both switches as dangling and removing them. Owner: Agent 2 (JVM argument preprocessing).
- These findings are source/log triage, not corrected by Agent 5. The full stack traces were not present in the downloaded job log; the Log-stub cause remains a strongly supported hypothesis pending report-level trace evidence.
- Latest Android run `52874564526` on commit `934f3931` passed both the isolated component-checker tests and the real-source Activity/Manifest checker, then continued into pinned LTW setup. It has not reached Gradle APK compilation or emulator launch. Newer Java run `52874529558` was in progress at the last poll.
## Checkpoint 33 — durable JVM test failure diagnostics

- Java test run `52874376129` on `90948e69` compiled successfully and ran 267 tests, but three failed: two repository boundary/oversized-input tests surfaced `RuntimeException` on paths that call Android `Log.w`, and the JVM argument preprocessor test exposed consumption of a dangling `-cp` switch as the value of `--add-exports`.
- The full stack traces were absent from that job's downloaded log, and that run had no test-report artifact. Added `--stacktrace` and always-uploaded Gradle HTML/XML test reports to all three CI entry points: Java unit tests (`testFullDebugUnitTest`), Mesa candidate tests (`testNoruntimeDebugUnitTest`) and the integrated Android workflow.
- CI diagnostics change commit: `279d5848ace714264d4ed6bb95120f52f7594219`.
- The uploaded report artifacts are intended to expose the exact `RuntimeException` causes before changing test configuration. `android.util.Log` mock-stub behavior is a likely explanation for the two repository tests, but remains a hypothesis until the XML/HTML trace is available.
- The dangling-switch failure is a confirmed source-level logic defect in `VoidJavaArgumentPreprocessor.preprocess()`: `--add-exports` currently consumes the next `-cp` token and emits `--add-exports=-cp`. Owner: Agent 2; Agent 5 did not edit the protected runtime implementation.
- New Java run `52874999608` and Mesa run `52874999527` were pending on the diagnostics commit at the last poll; no test pass is claimed.
## Checkpoint 34 — owner fixes applied for all three unit-test failures

- Agent 2 added guarded logging helpers to `VoidAccountRepository` and `VoidInstanceRepository` (commits `dd14d3c1` and `bb70e772`). Android `Log.w`/`Log.e` stub exceptions are now contained in plain JVM tests while normal Android logging remains active.
- The runtime owner fixed dangling JVM option handling in `VoidJavaArgumentPreprocessor` (commit `8a3921ba`): when a module/classpath option is followed by another switch, the parser rewinds and processes that switch instead of consuming it as a value. The exact failing regression case is now addressed at source level.
- These owner changes address all three failures from the 267-test run. No post-fix test pass is claimed yet.
- Latest Java run `52875062093`, Mesa candidate run `52875062140`, and Android run `52875062121` are pending on `8a3921ba`. The workflow definitions include the new `--stacktrace` and Gradle XML/HTML artifact upload steps from commit `279d5848`.
## Checkpoint 35 — compile regression in the first dangling-option fix

- Java run `52875062093` on `8a3921ba` failed before tests: javac reported `VoidJavaArgumentPreprocessor.java:57: variable value is already defined in method preprocess(List<String>)`.
- Re-fetched the latest implementation at HEAD `cad7e1cb` after the follow-up commit `cad7e1cb42f30e9900ec9e1ba9c0ee8edb9b87b3`; it still declares `String value` in the module-option case and another `String value` in the nested `-cp` case. Java forbids this local-variable redeclaration even though the latter is inside an `if` block.
- Reproduced the same compiler error with the exact current method in a standalone `javac` check. This is a confirmed P0 source compile blocker. The narrow correction is to rename the classpath local (for example `classpathValue`) or scope the module-option case separately. Owner: Agent 2.
- Java run `52875477225` on `cad7e1cb` was in progress at the last poll; its result will confirm the CI impact. No post-fix compile pass is claimed.
## Checkpoint 36 — preprocessor compile collision corrected by owner

- Agent 2 corrected the duplicate local variable identified in Checkpoint 35 in commit `2a68c9d776a2dbc97eda87aa53746e5d10f86568` (`fix(runtime): resolve JVM argument preprocessor variable collision`). The `-cp` branch now uses a distinct `classpathValue` local; a fresh source fetch confirms the collision is gone.
- Java run `52875477225` is still validating the preceding commit `cad7e1cb` and may report the already identified javac error; it is not a validation run for the correction.
- New Java run `52875568171`, Mesa run `52875568186` and Android run `52875568374` were queued on the corrected commit `2a68c9d7`. Post-fix compile and test results remain pending.
## Checkpoint 37 — standalone validation of the corrected JVM argument preprocessor

- Downloaded the exact current `VoidJavaArgumentPreprocessor.java` source from the branch and compiled it with the local JDK using a small standalone harness.
- Harness cases passed: dangling `--add-exports` followed by `-cp` removes both safely; valid `--add-exports` and classpath pairs are normalized/removed as intended; `-p` with a path containing spaces is preserved as `--module-path=...`; Java-agent detection remains true. Result: `javac + JVM argument harness: PASS`.
- This verifies the corrected source compiles independently and the focused edge cases behave as expected. It does not replace the repository's Gradle test task; Java run `52875568171` on `2a68c9d7` was still running at the last poll.
## Checkpoint 38 — full-debug Java unit suite green

- Java workflow run `52875568171` completed successfully on commit `2a68c9d776a2dbc97eda87aa53746e5d10f86568`.
- `:app_void:testFullDebugUnitTest` passed after the account/instance logging guards and JVM dangling-option/variable-scope fixes. The workflow's `Upload Java unit-test reports` step also succeeded.
- Uploaded artifact: `void-java-unit-test-reports` (artifact ID `18292857805`, 157,117 bytes). This confirms the new report-retention path works on a successful test run.
- The parallel Mesa candidate run `52875568186` was still executing `testNoruntimeDebugUnitTest`; Android run `52875568374` remained queued. Full Android build, APK install, emulator launch, device and Minecraft runtime checks remain unverified.
## Checkpoint 39 — both Java variants green; Mesa APK candidate build underway

- Full-debug Java unit tests passed in run `52875568171` on commit `2a68c9d7`; the report artifact `void-java-unit-test-reports` was uploaded successfully.
- The Mesa candidate workflow `52875568186` on the same commit also passed `Run VOID Java unit tests` (`testNoruntimeDebugUnitTest`) and uploaded `void-mesa-java-unit-test-reports`.
- Mesa workflow has advanced to `Build launcher APK with VOID Mesa candidate`; that step was still in progress at the last poll. This is not yet an APK build pass.
- Android workflow `52875568374` on the corrected commit remained queued. A previous Android run on the older `8a3921ba` revision was still in its test phase and is not the post-variable-fix validation.
## Checkpoint 40 — Mesa APK build blocked by native forward declaration

- Mesa candidate run `52875568186` on commit `2a68c9d7` passed `testNoruntimeDebugUnitTest` and uploaded its test report, then failed at `:app_void:buildCMakeDebug[arm64-v8a]`.
- Exact compiler diagnostics: `jre_launcher.c:333` calls `restoreSignalHandlers()` before any declaration; at line 371 the later `static` definition conflicts with the implicit declaration. C99+ compilation rejects the implicit function declaration.
- Re-fetched the current `jre_launcher.c` and confirmed `unloadJavaVM()` calls the function before the static implementation appears. A forward declaration before `unloadJavaVM()` or moving the definition above the caller is the narrow correction.
- Ownership: Agent 2 / embedded JVM runtime. Agent 5 did not modify the protected native runtime source.
- The candidate APK was not produced, and the audit/upload steps did not execute. Android run `52875568374` on the same commit remained queued at the last poll; its build is expected to encounter the same source defect unless the owner fixes it first.


## Checkpoint 41 — project-owner handoff: integrated build repair and dynamic loading UI QA

Requested on 2026-12-31 by the project owner. This is a direct repository handoff because GitHub Issues are disabled for this repository (API returned HTTP 410).

### Fixes already applied on `void-launcher`

1. Commit `cb4e0d822a0193f76154316d88f0b5720cc1ba85`: added the missing static forward declaration for `restoreSignalHandlers(void)` before `unloadJavaVM()` calls it. The previous Agent 5 Checkpoint 40 recorded this as a native C compile blocker. This is a source correction only until CI compiles it.
2. Commit `2afec50dadac6df165000183b61164aa2956ed39`: fixed the Android workflow shell script so `OLD_APK` is assigned before it is tested; previously the assignment line was parsed as a separate shell command after `gh release download`.

### Required Agent 5 execution

- Inspect the current branch HEAD and run the Java unit workflow, Mesa candidate workflow and integrated Android workflow against the exact current SHA.
- Confirm whether both fixes above pass in their actual CI jobs.
- For every failure, record run ID, exact SHA, failed job/step and the first causal diagnostic. Distinguish code failures from queued/cancelled runs, runner starvation, network/dependency failures and timeouts.
- Continue fixing reproducible failures within Agent 5's ownership. For protected Agent 1/2/3/6/7/8 files, provide a precise owner handoff rather than overwriting their implementation.

### Dynamic Loading Experience UI validation requested

- Install and launch the debug APK in the Android emulator.
- Capture a screenshot and launcher-process Logcat while `main_loading_screen` is visible.
- Validate landscape rendering, text clipping, image scaling, z-order, screen dimensions, Activity transitions and failure dismissal.
- Exercise normal startup and a controlled startup failure where possible.
- Specifically verify that the overlay is not dismissed solely by `onPostResume()` or the `DummyBackend` transition. The first-visible-Minecraft-frame callback is still a separate integration requirement; do not claim it works unless exercised.
- If emulator graphics cannot open Minecraft, report the UI-only evidence separately from JVM, renderer and Minecraft validation.

### Reporting requirements

Update this progress file with the exact current SHA and evidence. Separate compile, unit tests, native build, APK packaging, install, Activity launch, screenshot/UI, JVM startup, graphics initialization and Minecraft first visible frame. A queued or cancelled workflow is not a pass. Do not publish a release or change the application version.

GitHub Issues are disabled in this repository, so this committed handoff is the communication channel for this request.


## Checkpoint 42 — confirmed build blockers and loading-preview QA assertion fix

### Confirmed build failure and source correction

- Java workflow run `52894573123` on `a851d34` and Mesa candidate run `52894578283` on `e0c222a` both failed at Android resource linking, before Java tests/native compilation could complete.
- Exact AAPT diagnostic in both logs: `activity_basemain.xml:98: '9%' is incompatible with attribute paddingEnd/paddingStart (dimension)`. Percent values are not valid for these Android padding attributes.
- The loading-layout owner corrected both attributes to `40dp` in commit `778d1c4600ec74df1e7af097d89a62cf8cc2d3a3`. Subsequent Java workflow `52895068338` on that commit completed successfully, confirming the resource-linking correction and full-debug Java unit suite are green.
- Mesa workflow `52895068417` on the same commit had advanced through setup and was running `testNoruntimeDebugUnitTest` at the last inspection; do not call it passed until the run concludes.
- Native provider host workflow `52895117107` on `9f0c656` completed successfully. This is host-level validation only, not Android ABI/device validation.

### Loading UI QA script defect found and corrected

- Static review of the Android emulator QA script found its PNG signature assertion used a Python bytes literal with double-escaped hexadecimal sequences (`b"\\\\x89PNG..."`), which checks literal backslash characters rather than the PNG magic bytes. That would reject a valid screenshot.
- Corrected the assertion to compare against `bytes.fromhex("89504e470d0a1a0a")` in commit `593de57b56c42e0f2dd8a335cdd4f2e0d84ad1ba`.
- This fix is not yet emulator-validated. Current Android workflow run `52895385917` is queued for the current HEAD; run `52894621112` is an older SHA (`7701e72`) and predates the valid-padding correction.

### Agent 5 required next actions

1. Let the current-HEAD Android run `52895385917` execute and inspect each subsequent failure; do not use the older run as evidence for the current source.
2. Confirm the Mesa no-runtime Java test and subsequent native CMake/APK build on current corrected source.
3. Complete the Android 15 emulator install/launch and loading preview checks, including uploaded screenshot and UI hierarchy. Confirm the debug-only Activity is merged from `app_void/src/debug/AndroidManifest.xml`.
4. Record actual results for layout, overlay z-order, landscape screenshot, app launch and Logcat. This preview Activity validates UI presentation only; it does not prove Minecraft first-frame handoff or renderer startup.
5. Continue with remaining failures in order, preserving module ownership and attaching exact logs/run IDs.

No release, version bump, tag or production APK publication is authorized by this handoff.


## Checkpoint 42 — loading UI emulator fixture and reproducible build fixes

Updated: 2026-12-31
Source revision under validation: `9f0c656bcbd0d2501c7fdf24a667d969fc295c9d` on `void-launcher`.

### Reproducible failures found and corrected

1. **Android resource linking / AAPT** — Java and Mesa integration runs `52894573123` and `52894578283` failed at `:app_void:processFullDebugResources` / `:app_void:processNoruntimeDebugResources`. Exact diagnostic: `activity_basemain.xml:98: '9%' is incompatible with attribute paddingStart/paddingEnd (attr) dimension`. Replaced the invalid percentage padding with valid `40dp` dimensions in commit `778d1c4600ec74df1e7af097d89a62cf8cc2d3a3`. The full-debug Java unit workflow on that source revision then passed: run `52895068338`, including resource processing and debug Java compilation.
2. **Native C compile / strict warnings** — provider host workflow `52893990493` failed compiling `void_runtime_loader_api.c`: `error[0] = '\\\\0'` was a multi-character constant, triggering `-Werror=multichar` and integer-to-char overflow. Corrected it to the NUL character literal `'\\0'` in commit `9f0c656bcbd0d2501c7fdf24a667d969fc295c9d`. The native provider host test workflow on that exact SHA passed: run `52895117107`.

### Dynamic Loading Experience — emulator test coverage added

- Added debug-only `VoidLoadingPreviewActivity` and debug manifest entry. It inflates the actual production `activity_basemain.xml`, not a duplicate mock layout.
- The fixture asserts that `main_loading_screen`, the game view, progress indicator, status and warning labels exist; the overlay is visible and indeterminate; and its elevation remains above the game view.
- Extended the Android 15 x86_64 emulator workflow to launch the regular launcher, then the debug-only loading preview; capture a screenshot and UI hierarchy; assert landscape screenshot dimensions, visible VOID/Minecraft copy and the preview Activity as the resumed Activity; and upload all evidence as `void-android-emulator-evidence`.
- Added in commit `651cb373ace1993fc9b46b01570a0d78a871d07d`; assertions tightened in `6a98768b160f6f3814961cbbb01c8373701a44f4`.
- The emulator test for source SHA `9f0c656b` is queued as run `52895117116`. No screenshot, UI pass or emulator launch is claimed until that job completes and its artifact is inspected.

### Remaining lifecycle defect / owner handoff

- Source re-check confirms `VoidGameActivity.onPostResume()` still removes the loading overlay whenever `PLATFORM` is not a `DummyBackend`. That state does not prove Minecraft has presented a visible frame.
- No renderer-neutral first-visible-frame callback was found in the inspected Java renderer bridge, `CallbackBridge` or `VoidGameView` paths. The debug fixture validates the visual layer only; it does not validate JVM startup, EGL/GLFW initialization, Minecraft first frame or real launch dismissal.
- Correcting this safely requires a first-frame/presentation signal from the renderer-owned GLFW/SDL path and coordination with Agent 1/8. Agent 5 did not alter protected renderer/native presentation code or replace the current fallback dismissal.

### Validation ledger at this checkpoint

- Native provider host tests: **PASS**, run `52895117107`, exact SHA `9f0c656b`.
- Full-debug Java unit tests: **PASS**, run `52895068338`, SHA `778d1c46` (includes the AAPT fix and debug preview source; precedes the native NUL-literal correction).
- Mesa candidate integration on `9f0c656b`: **PENDING**, run `52895117079`.
- Integrated Android APK build + Android 15 emulator + screenshot/UI hierarchy: **PENDING**, run `52895117116`.
- No APK, Activity screenshot, JVM launch, graphics initialization, Minecraft first visible frame or physical ARM64 device validation is claimed in this checkpoint.


## Checkpoint 43 — Mesa candidate APK built and audited; integrated Android run progressing

Updated: 2026-12-31.

- Mesa integration candidate run `52895068417`, source SHA `778d1c4600ec74df1e7af097d89a62cf8cc2d3a3`, completed with **SUCCESS**.
- `testNoruntimeDebugUnitTest` passed and its report artifact uploaded.
- `gradle :app_void:assembleFullDebug -PvoidMesaCandidate=true` completed successfully; candidate APK packaging passed.
- Candidate AAR/APK audit completed successfully and the integration candidate APK plus audit were uploaded. Artifact `void-mesa-launcher-integration-candidate`, ID `18300813463`, size 96,172,328 bytes.
- This is an integrated Mesa candidate APK build and payload audit. It is not yet the main Android release-candidate workflow, Android emulator install/launch test, Minecraft runtime test or physical ARM64 validation.
- Main integrated Android workflow `52895385917`, source SHA `593de57b56c42e0f2dd8a335cdd4f2e0d84ad1ba`, passed pinned LTW source build and verification, Mesa distribution acquisition, live Store catalog smoke tests, and toolchain setup. It is currently executing `Run VOID utility unit tests`; APK/CMake/emulator steps have not yet completed.
- Older Android run `52894621112` on SHA `7701e725` failed as expected on the same obsolete `9%` padding source; it is not evidence against the corrected current source.

### Next validation

1. Confirm main Android Java unit tests pass, then inspect full and no-runtime APK CMake/packaging results.
2. Inspect APK manifest, signatures, native ABI payload and Mesa audit.
3. Complete Android 15 emulator install/upgrade, launcher start, debug loading preview screenshot/UI hierarchy and Logcat assertions.
4. Inspect uploaded `void-android-emulator-evidence`; separate regular launcher launch from debug preview UI validation.
5. Do not claim the dynamic overlay is correctly dismissed on Minecraft's first visible frame: the lifecycle callback defect documented in Checkpoint 42 remains open pending renderer-owner integration.


## Checkpoint 44 — current integrated Android build on corrected source

- Current main Android workflow: `52895385917`, source SHA `593de57b56c42e0f2dd8a335cdd4f2e0d84ad1ba` (current application/workflow source; later branch commits only update QA documentation).
- The old run `52894621112` failed on SHA `7701e72` because it was built before the `9%` padding correction. Its AAPT failure is superseded by commit `778d1c46` and the successful full-debug Java workflow `52895068338`.
- In run `52895385917`, the source-built LTW AAR and its verification passed; Mesa 26.3.2 distribution acquisition passed; live Modrinth Store category smoke tests passed; `:app_void:testFullDebugUnitTest` passed and reports uploaded.
- At this checkpoint, the run is actively executing `gradle :app_void:assembleFullDebug -PvoidMesaCandidate=true`. The full APK, no-runtime APK, manifest/signature/ABI audit and Android 15 emulator steps have not yet completed. Do not claim a main Android APK or emulator pass until the run reports those steps successful.
- Loading-preview QA script's PNG signature check was corrected in `593de57b` to use `bytes.fromhex("89504e470d0a1a0a")`; it remains unverified until the Android 15 emulator step runs and the screenshot artifact is inspected.


## Checkpoint 45 — critical crash: missing legacy AWT soname (user-device report)

Updated: 2026-12-31.

### Confirmed device failure

User supplied three identical crash reports from RMX3834 / Android 15, launcher build `VOID-20261231-[593de57]-void-launcher`. The fatal stack is:

`UnsatisfiedLinkError: dlopen failed: library "libmojoawt.so" not found`

The load occurs in `git.artdeell.mojo.utils.JREUtils.<clinit>`, reached while `VoidGLESRenderSpec.LTWRenderSpec.compatibleDevice()` is queried during `VoidInstanceEditorFragment.onViewCreated()`. This explains why opening the instance editor and related navigation immediately killed the process. This is a confirmed packaged-library name mismatch, not a speculative GPU/device issue.

### Source mismatch confirmed

- `app_void/src/main/jni/CMakeLists.txt` defines the native AWT implementation as `add_library(voidawt SHARED ...)`, producing `libvoidawt.so`.
- `JREUtils.java` still called `System.loadLibrary("mojoawt")`, requesting the nonexistent `libmojoawt.so`.

### Fixes committed on `void-launcher`

- `836d9e7b290ce5aade0cf9b2f4861a8c472c4f9a` — change JREUtils to load the actual CMake target name `voidawt`.
- `83dcd9f610e1a6cd4548f1277922f7bfcdff0095` — remove the unnecessary JREUtils class initialization from renderer compatibility discovery; call `VoidRuntimeEnvironment.getDetectedOpenGlesVersion()` directly. This prevents renderer enumeration from loading JVM/AWT native libraries merely to query GLES capability.

### Required validation — do not mark resolved until complete

1. Run Java unit tests and full integrated Android build on the latest branch head.
2. Inspect each packaged ABI for `libvoidruntime.so`, `libmojort.so`, `libvoidawt.so`, `libawt_headless.so`, and `libawt_xawt.so`; ensure no Java load site requests `libmojoawt.so`.
3. Install the exact new full-debug APK on Android 15 emulator; launch app; open every primary navigation destination and the instance editor; verify no UnsatisfiedLinkError.
4. On emulator/device, test start game through AWT initialization, not only opening the editor. Capture Logcat and crash reports.
5. If `libvoidawt.so` or its JNI dependencies fail to load, diagnose the next linker/JNI error and fix it before recommending this APK.
6. User reports broad button crashes; use crash reporter/logcat and smoke every primary button, but prioritize this confirmed shared fatal cause first.
7. Do not claim fixed, publish release, or recommend install until the exact APK passes these checks. Physical RMX3834 confirmation remains pending even after emulator success.

### Scope note

This fixes the confirmed root cause and prevents an unnecessary native class initialization during renderer enumeration. It does not yet prove that all reported crashes share this cause or that game startup/AWT works end-to-end.


## Checkpoint 46 — user-reported navigation crashes and Play version-selection failure

Updated: 2026-12-31.

### User observations

On the previously installed build `VOID-20261231-[593de57]`, user reports process exits when opening Manage Instances and when opening Settings → Renderer; pressing Play reports that no Minecraft version is selected even though a version is visibly selected in the instance UI.

The two renderer/navigation exits are consistent with the confirmed Checkpoint 45 failure: that APK predates the AWT soname fix and renderer-discovery decoupling. Do not conflate this with proof that the fixed APK is stable; validate the new exact artifact.

### Additional source fixes committed

- `a648d12`, `26881cb`, `f4efe9a`, `89e9139`, `f5cfe2e`, `0075ccb` — launcher now queues Play if the Minecraft version manifest is still loading, retries after a successful fetch, handles failed manifest fetches without a null dereference, resolves latest-release/snapshot aliases safely, and permits installed custom/mod-loader profiles whose local version JSON is not present in Mojang's public manifest. Video settings now consume the VOID renderer compatibility cache. Renderer cache release is safe before initialization.

### Required QA

1. Test on current branch HEAD after the latest CI completes; confirm the packaged APK includes `libvoidawt.so` and no Java load site requests `libmojoawt.so`.
2. Fresh install and update install on Android 15 emulator; exercise Home, Manage Instances, instance editor, Settings, Settings → Renderer, back navigation, and all primary navigation destinations.
3. Confirm renderer list opens without initializing JREUtils or crashing; ensure GL4ES/LTW/etc entries are based on available libraries and compatibility.
4. Press Play immediately after app launch while manifest is still downloading: action should queue, then continue exactly once after successful catalog load; if fetch fails, show a recoverable error without process death.
5. Press Play with a selected installed vanilla version and an installed Fabric/Forge profile whose JSON is local but ID is not in Mojang manifest; downloader should consume local metadata.
6. Test latest_release and latest_snapshot aliases after manifest load; invalid/missing alias must show recoverable version error.
7. Verify instance selection persistence across app restart and editor save; verify Play uses the selected instance's version ID.
8. Capture logcat/screenshots and attach artifacts. Build green alone is not functional QA. No release or user-install recommendation until checks pass.


## Checkpoint 47 — CI trigger fan-out and repeated build failures (2026-12-31)

### Root cause of excessive repeated builds

The Android and Mesa integration workflows both contained a catch-all push filter for `app_void/src/main/java/**`, despite the Android workflow comment stating that integrated APK builds are reserved for coherent native/build/resource batches. This caused ordinary Java-only commits (including independent Agent 03 controls model/test changes) to enqueue the expensive integrated Android APK build and Mesa candidate APK build in addition to the dedicated Java unit-test workflow. A sequence of small commits therefore created a long queue of redundant builds and made old failures appear to be failures of the latest source.

### CI trigger correction committed

- `759bfb82d1faa6f9f858bb2e44b7f7e74c2b4966` — removed the catch-all Java source path from `.github/workflows/android.yml`. Android integrated APK validation still triggers for native, build, manifest, resource, dependency and workflow changes, and remains available through manual `workflow_dispatch` for a coherent Java batch.
- `eea73717cb9fe8e84f70f8a5ad4d35c742430cc5` — removed the catch-all Java source path from `.github/workflows/mesa-integration-candidate.yml`. Its explicit renderer, render, input, game UI, JNI, native and build dependency paths remain; controls-only or unrelated Java commits no longer rebuild the Mesa candidate unnecessarily.
- The dedicated `void-java-tests.yml` workflow continues to cover Java source and test changes. This preserves Java compile/test feedback without forcing a full APK/native/Mesa rebuild on every Java-only commit.
- The correction is intentionally limited to trigger filters; it does not disable manual integrated validation or remove any build/test step.

### Failure classes confirmed from job logs

1. **GLFW first-presentation EGL success gate:** several Android/Mesa/native host runs failed because the generated GLFW patch referenced `EGL_TRUE`, which is not declared in the pinned GLFW translation unit. The portable check was changed to EGLBoolean truthiness (`result != 0`) in the patch generator and host fixture. Native provider host run `52977557672` and Mesa candidate run `52977557759` passed on source SHA `7598016c3ac3ac7380054d66ff137e2fe61f83f5` after this correction.
2. **Java test harness / Android framework initialization:** the latest Agent 03 report identifies a converter test fixture that caused `ExceptionInInitializerError` by reflectively initializing Android-backed legacy models under a plain JVM. That test fixture was removed while direct sanitizer coverage was retained. Java unit run `52979893397` passed on SHA `767a5150ddf160bf85bbf7cdf4173eafccf09641` after this correction.
3. **Android resource linking:** older runs failed on invalid percentage values in dimension-only padding attributes. The source was corrected to dp values; this is an older, superseded failure, not a current-source failure.

### Latest successful and pending validation at handoff

- Mesa candidate run `52977557759`, SHA `7598016c3ac3ac7380054d66ff137e2fe61f83f5`: **SUCCESS**; candidate APK and audit artifacts uploaded.
- Native provider host run `52977557672`, same SHA: **SUCCESS**.
- Integrated Android run `52977557762`, same SHA: full-debug APK build, no-runtime APK build, manifest/version/signature/Mesa payload audit, checksums, and both APK uploads passed; Android 15 install/upgrade-check was still running at last observation. Artifacts: `app-debug` ID `18335845822`; `app-debug-noruntime` ID `18335885738`.
- Newer Java run `52979893397`, SHA `767a5150ddf160bf85bbf7cdf4173eafccf09641`: **SUCCESS**.
- Current branch received further Agent 03 controls sanitizer work after the above Android APK build. Current latest source must pass its dedicated Java workflow and then a fresh integrated APK build before that artifact can be considered the newest candidate.
- The latest Agent 03 migration hardening commit `25031fa4e6e35a8b930ec396dbdb23a269083b34` reapplies sanitization after version conversion; its Java/Mesa/Android validations are pending.

### Required next actions

1. Agent 05 should verify the trigger-filter changes and ensure the latest Java-only commits no longer enqueue Android/Mesa builds unless their explicit paths match.
2. Let Java run `52980074518` and Mesa run `52980074618` finish for commit `25031fa4`; inspect failures by first causal error, not just final Gradle failure.
3. Run one integrated Android build on the final coherent source after Java/Mesa gates pass. Do not use an older artifact as the current branch APK.
4. Finish Android 15 emulator validation of run `52977557762` and inspect its screenshot/logcat artifacts. This run is useful evidence for SHA `7598016c` only, not for later controls changes.
5. Do not claim the launcher is fully functional or release the APK until the current artifact passes package audit and emulator smoke tests; physical RMX3834 validation remains outstanding.


## Checkpoint 48 — Android 15 emulator evidence classification

- Integrated Android run `52977557762` on SHA `7598016c3ac3ac7380054d66ff137e2fe61f83f5` completed the APK and no-runtime APK builds, manifest/version/signature/Mesa payload audit, checksums and APK artifact uploads successfully.
- Its Android 15 install/upgrade QA step failed. The evidence artifact `18336282415` was downloaded and inspected. The screenshot shows Android's **“System UI isn't responding”** dialog. System log repeatedly reports ANRs in `com.android.phone`; ADB initially failed to connect to the emulator daemon. This is not evidence of a Java crash in VOID.
- The app process did start and its log records `VoidApplication.onCreate` / bootstrap completion in approximately 1.5 seconds. The captured app log has no `FATAL EXCEPTION`, `UnsatisfiedLinkError` or `NoClassDefFoundError`. However, the resumed Activity snapshot still identifies `VoidStoragePermissionActivity`, not `VoidLauncherActivity`; the launcher navigation transition is therefore not validated.
- The debug loading-preview Activity later became resumed, but its screenshot is obscured by the system ANR dialog. Do not mark the preview UI test as passed.
- A focused handoff has been added to `docs/AGENT_7_PROGRESS.md` asking Agent 7 to inspect the Android 15 permission-gate/bootstrap transition, duplicate preference initialization and storage-path resolution. Agent 5 should harden the emulator runner to capture emulator boot/ADB readiness and separate host-system ANR from app failures, then rerun on a fresh runner.
- Keep the APK build pass separate from emulator launch/functional validation. This run's artifacts are from SHA `7598016c` and are not the latest source after subsequent controls changes.


## Checkpoint 43 — real first-frame path verified; emulator UI hierarchy assertions added

Updated: 2026-12-31 11:30 -03:00
Branch: `void-launcher`

### Source re-check: first visible frame is already wired end-to-end

The previous checkpoint's statement that no first-frame callback was found is stale and is corrected here. Current source inspection confirms:

- `VoidGameActivity.onCreate()` registers a session through `VoidRuntimeBridge.beginGameSession(this)` and fails closed if registration returns no generation.
- `VoidRuntimeBridge.beginGameSession(Activity)` is backed by `void_runtime_first_present_jni.c`, which stores a weak Activity reference, JavaVM, callback method and monotonic session generation.
- `apply-glfw-first-present.cmake` patches the pinned GLFW `egl_context.c` swap path. In normal builds it calls `void_runtime_first_present_notify()` only when `eglSwapBuffers(...) != 0`; profiling builds call it only through the successful-swap gate.
- Native JNI notification is one-shot, attaches the render thread to the JVM when required, validates the active session, and delivers the generation to `VoidGameActivity.onVoidFirstFrameFromNative(long)`.
- The Activity ignores stale generations and dismisses the loading overlay only after the callback and while resumed. `onResume()` / `onPostResume()` only dismiss after the first-frame flag is already set. The old backend-name / non-DummyBackend dismissal path is absent in the current inspected method.
- Session teardown calls `endGameSession(generation)`; native code only clears the matching active generation, protecting a newer session from late teardown of an older Activity.

A host JNI test harness exists for worker-thread attach, one-shot delivery, generation ordering, stale teardown and callback suppression after teardown: `app_void/src/test/native/voidruntime_adapter/first-present-jni-driver.c` and `FirstPresentJniTest.java`. The presence of this test source is not by itself a claim that it passed on the latest branch HEAD. A successful Mesa launcher candidate workflow is recorded below; it validates packaging/build/audit, not a real Minecraft frame on device.

### Dynamic Loading Experience emulator test strengthened

- The debug-only `VoidLoadingPreviewActivity` inflates the production `activity_basemain.xml` and asserts the actual game surface, loading overlay, progress indicator, status and warning views exist; the overlay is visible/above the game surface and progress is indeterminate.
- The Android 15 x86_64 emulator script already launches the regular launcher, records process/activity/Logcat and screenshots, then starts the debug preview.
- Added a UIAutomator hierarchy dump to the emulator QA step. It now asserts the hierarchy contains the preview overlay content-description marker, the live status label `Preparing environment`, and warning label `INITIALIZING JAVA RUNTIME`, in addition to checking landscape screenshot dimensions and the resumed preview Activity.
- Change committed on the required branch as `e91b2b975a20f0cedabc3bc7b2bc31472dde7f21`.

### Latest CI evidence at checkpoint time

- Mesa launcher integration candidate run `52980762524`, source SHA prefix `8d24583a`: **SUCCESS**. This is an APK build plus Mesa payload audit; it is not an emulator or game launch pass.
- Full-debug Java unit workflow run `52981239172`, source SHA prefix `9f0afcea`: **SUCCESS**.
- Integrated Android workflow run `52981892741`, exact source SHA `e91b2b975a20f0cedabc3bc7b2bc31472dde7f21`: **PENDING** at last inspection. This run includes the Android 15 emulator and the strengthened UIAutomator hierarchy assertions. No pass/fail result or screenshot artifact is claimed yet.

### Remaining validation boundary

- Await run `52981892741`; inspect the job result, emulator evidence artifact, screenshot and hierarchy XML rather than treating a queued run as success.
- If the emulator test fails, read the failing step and Logcat, correct the responsible source/workflow code and rerun the integrated test.
- The preview Activity tests the production loading layout in isolation. The regular launcher Activity smoke test is separate, and neither proves JVM startup or Minecraft first-frame delivery.
- A real Minecraft launch through JVM + EGL/GLFW and confirmation that the overlay disappears only after an actual successful swap still requires a configured game instance and Android device/emulator runtime environment capable of running the Java game. Physical ARM64 graphics validation remains separate.

No release, tag, version bump or APK publication was made by Agent 5 in this checkpoint.


## Checkpoint 44 — prevent premature GLFW loading-screen dismissal

Updated: 2026-12-31 11:35 -03:00

### Defect reproduced by source-path analysis

- `Platform.onInit(impl)` is invoked when GLFW initializes, before GLFW's first EGL buffer swap.
- That method calls `VoidGameActivity.hideLoadingScreen()` through `ContextExecutor`.
- The Activity already had a native first-frame callback, but the public `hideLoadingScreen()` method did not enforce it. Consequently, the early backend-init callback could still dismiss the loading overlay before the native successful-swap notification arrived.

### Correction committed

- Added `VoidLoadingScreenPolicy` and guarded `VoidGameActivity.hideLoadingScreen()` so GLFW can dismiss only after `mFirstGameFramePresented` becomes true.
- Non-GLFW backend behavior remains unchanged; this avoids disabling the existing SDL/AWT fallback while the GLFW path waits for the real EGL swap signal.
- Added JUnit coverage for GLFW pre-frame rejection, post-frame acceptance, and unchanged non-GLFW behavior.
- Commit: `6fb5c9abac739b7a53e5bfc06af9c2ef87da7513`.

### Emulator workflow coverage

- Android workflow path filters now include debug-only QA sources, game UI/render Java, VOID runtime Java, asset extraction Java, and main assets. Changes to these launch/UI components will trigger the integrated Android build/emulator QA instead of silently skipping it.
- UIAutomator hierarchy assertions were added in commit `e91b2b975a20f0cedabc3bc7b2bc31472dde7f21` and the broader Android path filters are in `7eb6fb6b13b6fb6dc0c18698bdbfdd0f83d43065`.

### Validation state at update

- Mesa integration run `52982374056` (source SHA `6fb5c9ab`): in progress.
- Java unit run `52982374050` (source SHA `6fb5c9ab`): in progress.
- Java unit run `52982516816` (source SHA `dbd17ae6`, includes the loading policy fix plus subsequent asset worker changes): queued.
- Integrated Android/emulator run `52982590077` (source SHA `7eb6fb6b`): queued. It includes the loading policy fix, emulator screenshot capture and UIAutomator hierarchy assertions.
- No emulator screenshot, UI hierarchy, APK install/launch, Minecraft first frame or physical device result is claimed yet.

No release, tag, version bump or APK publication was made.


## Checkpoint 45 — Java regression report inspected

- Java workflow run `52982374050` completed successfully for source SHA `6fb5c9abac739b7a53e5bfc06af9c2ef87da7513`.
- Downloaded and inspected the actual Gradle JUnit XML artifact `18337016687`: 63 suites, **295 tests, 0 failures, 0 errors, 0 skipped**. The three `VoidLoadingScreenPolicyTest` cases are present and all passed.
- A later Java workflow run `52982708799` also completed successfully for SHA `00e38d48`; its report artifact `18337211665` was downloaded and inspected with the same totals: 63 suites, **295 tests, 0 failures, 0 errors, 0 skipped**. It includes the GLFW loading policy test.
- Mesa integration build `52982374056` remains in progress at APK compilation; no APK pass is claimed.
- Latest integrated Android/emulator workflow `52983012673` is running for SHA `aa37fe92`, currently at the pinned LTW AAR build stage. No emulator screenshot or UI hierarchy result is claimed until this run completes and its evidence artifact is inspected.


## Checkpoint 46 — latest Java regression suite green; Mesa APK audit green

Updated: 2026-12-31

- Java workflow `52984766337` completed successfully on source SHA `a45f4dc3cdb09ab74a4b601e7eb3c0518cf36f35`.
- Downloaded and inspected its actual JUnit XML artifact `18337613152`: 64 suites, **313 tests, 0 failures, 0 errors, 0 skipped**.
- Relevant suite results: `VoidLoadingScreenPolicyTest` 3/3 passed; `VoidRuntimeEnvironmentTest` 13/13 passed; `VoidMinecraftOptionsTest` 5/5 passed.
- Earlier test-only failures were diagnosed as malformed test expectations/fixtures (trailing whitespace in the list parser expectation and literal backslash-n separators in the custom environment fixture). The corresponding tests were corrected in commits `5da6979e` and `116e4cca`; the current 313-test report confirms they now pass.
- Mesa launcher integration candidate `52982374056` succeeded; its 98 MB APK artifact and audit JSON were downloaded and inspected. The audit reports `errors: []`, result `PASS`, and byte-for-byte Mesa library matches across arm64-v8a, armeabi-v7a, x86 and x86_64. Runtime validation is explicitly not performed by that audit.
- Integrated Android emulator run `52983012673` has built both APK variants and passed APK manifest/version/signature/Mesa validation. It is currently in the Android 15 emulator step; no emulator screenshot or UI hierarchy result is claimed until the step completes and the evidence artifact is inspected.
- A newer Android run is queued on a later branch revision with the additional launcher home UI hierarchy checks and pre-granted notification permission to avoid a first-launch system prompt.


## Checkpoint 47 — repeated Java suite pass after runtime hardening

- Java workflow `52984999667` completed successfully on source SHA `ed3bb2cc`.
- Downloaded and inspected artifact `18338895638`: 64 suites, **313 tests, 0 failures, 0 errors, 0 skipped**.
- This is a second independent clean 313-test report after the earlier pass on SHA `a45f4dc3`, and includes the corrected custom-environment newline fixture and the first-frame loading policy tests.
- Android 15 emulator run `52983012673` has completed APK build, validation and artifact uploads; the emulator/upgrade-check step remains active. The latest queued Android run `52985316951` is based on a newer source revision and includes the launcher home UI hierarchy assertions plus the notification-permission pregrant.


## Checkpoint 48 — native first-presentation test harness green

- Native provider/adapter workflow `52977557672` completed successfully on source SHA `7598016c`.
- The workflow explicitly passed: provider/adapter compile and tests; isolated EGL swap instrumentation compile/test; first-presentation GLFW patch validation and idempotency; and JNI session/render-thread delivery tests.
- This validates the native patch and JNI callback harness. It does not substitute for the Android emulator's actual EGL/GLFW rendering or a Minecraft game launch.


## Checkpoint 49 — latest expanded Java suite clean

- Java workflow `52985359330` completed successfully on source SHA `a072abcd`.
- Its report artifact `18337997297` was downloaded and inspected: 65 suites, **314 tests, 0 failures, 0 errors, 0 skipped**.
- This is the latest inspected clean Java report at the time of this checkpoint. The Android 15 emulator job `52983012673` remains in its emulator step; APK build and pre-emulator validation already passed, while the newer Android workflow is queued for the latest source state.


## Checkpoint 50 — Android 15 emulator evidence analyzed; startup asset error fixed

- Android workflow run `52983012673` successfully built both APK variants, validated package/version/signature/Mesa payload and uploaded the APK artifacts, then failed during the Android 15 emulator QA step.
- Downloaded and inspected emulator evidence artifact `18339485023`. The launcher Activity was resumed, but screenshots and the UI hierarchy show Android's **“System UI isn't responding”** dialog rather than the VOID view hierarchy. Logcat attributes this run to severe emulator CPU contention under QEMU TCG: CPU pressure avg10 was approximately 74%; `system_server`, SystemUI, Launcher3 and SurfaceFlinger consumed most guest CPU; `com.android.phone` repeatedly failed startup and generated ANRs. The emulator also logged SwiftShader ColorBuffer/texture binding errors. No app `FATAL EXCEPTION` was present in the captured launcher log.
- The app log did reveal one genuine VOID startup defect: `VoidAssetManager.unpackComponents()` attempted to unpack `noblocklist`, but the APK contains no `components/noblocklist/version` asset. The only code reference was this stale call; removed it in commit `645cb6cde3813190ff8948902e30e49844cb1c03` to stop the guaranteed startup extraction error.
- Stabilized the next emulator attempt: changed the software renderer from `swiftshader_indirect` to `swiftshader`, reduced guest CPU cores from 4 to 2 to reduce TCG contention, raised boot timeout to 1800 seconds, and bounded install/UIAutomator/screenshot commands with explicit timeouts. Workflow commit `c49a31f527c3c8d7698c0bb918b60be2bc2b2109` plus the timeout guards in `0bc477245970cc4c6b0173719c9229f23dbb4b43`.
- The next integrated Android run `52986897291` is queued with the revised emulator configuration and missing-component correction. Its UI hierarchy/screenshot result is not yet known.


## Checkpoint 51 — renderer compatibility compile regression corrected

- Java CI runs `52986814176` and `52987054759` exposed a real compile error in `VoidGameRunner.java:247`: `isCompatContext` had been changed to require both `Version` and `File gameDirectory`, but the Sodium/GL4ES compatibility check still passed only the Version.
- The call now passes the already-resolved `gamedir`, matching the method signature and the earlier compatibility check. Verified current branch source has `isCompatContext(versionInfo, gamedir)` at the Sodium/GL4ES gate.
- Added `game/launch/**` to Android workflow path filters so future renderer/launch code changes trigger the integrated Android build/emulator QA.
- Source fix is in the current branch ancestry at `b49d41ce`; workflow filter commit `b7f36447`.
- Java CI run `52987251567` is queued to validate the compile correction; integrated Android run `52987310610` is pending on the current branch state. No new pass is claimed until these complete.
