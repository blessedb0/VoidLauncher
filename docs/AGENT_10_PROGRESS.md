# VOID Laucher — Agent 10 initial handoff and audit state

Date: 2026-12-31  
Repository: `blessedb0/VoidLauncher`  
Branch: `void-launcher`  
Mission: forensic error investigation, continuous integration and QA oversight.

## Files created

- `docs/ERRORS/README.md` — required reading and live-register update protocol.
- `docs/ERRORS/ERROR_REGISTER.md` — initial evidence-based error ledger, ERR-001 through ERR-011.
- `docs/AGENT_10_MASTER_PROMPT.md` — full execution mission and continuous operating contract.

## Initial findings

- User's Android 15 crash report confirms an AWT library load failure during renderer compatibility discovery (ERR-001/002).
- User reports Play falsely says no version selected; version catalog race and local mod-loader metadata handling need end-to-end validation (ERR-003).
- Historical Java runs expose several distinct defects, not one generic failure: compatibility tests using Android framework logging, resolver visibility mismatch, downloader/runtime adapter type mismatch, and a test source still passing the legacy DTO into a VOID-only API (ERR-004 through ERR-006 and ERR-011).
- Android 15 emulator validation was inconclusive due System UI / QEMU TCG instability; a separate missing `noblocklist` asset reference was found and a source correction recorded (ERR-007/008).
- High commit frequency caused many CI runs to be canceled or superseded; cancellations must be separated from real test/compile failures (ERR-009/010).
- Agent 1 progress file was absent during initial read; this does not establish inactivity. The prompt requires checking commits and handoffs instead of assuming.

## Evidence inspected

- Branch and Actions history for `void-launcher`.
- Agent 5 progress checkpoints 41–51.
- Agent 4 progress checkpoints 117–121.
- Available Agent 2, 3, 6, 7 and 8 progress excerpts.
- Current version resolver, legacy metadata adapter, date utility, compatibility selector, downloader, runtime adapter and Java test source.
- Failed job logs for runs `52989288478`, `52988888845`, `52988669134`, `52988404399`, `52989556664` and `52989843797`.

## Latest specific failure discovered

Run `52989843797` failed at test-source compilation on SHA `ff4a5609ffd4776962213dccecf6c2d787939d33`:

`VoidVersionDateTest.java:38: incompatible types: Version cannot be converted to VoidMinecraftVersion`.

The exact cause and safe correction guidance are now ERR-011 in the central register.

## Operating rule

This file is a handoff, not a completion report. Agent 10 must refresh current HEAD, inspect new commits/runs, read the error register first on every cycle, continue the audit and update both this file and the central register. No issue is considered fixed merely because a source change exists.


## 2026-12-31 — Agent 10 execution cycle: ERR-011 correction

- Refreshed the official branch ref: `void-launcher` HEAD was `d4133937aa75f5f40cb4e99acd5be95b18b27cdc` before this batch.
- Re-read the master mission, error protocol, complete error register and current Agent 5/9 handoff material. Confirmed the branch has 1,445 tracked tree entries and the active Java/Android/native workflows.
- Audited the recent Actions history. The latest Java failure `52989843797` failed at the unit-test step on `ff4a5609ffd4776962213dccecf6c2d787939d33`; its compile error was the legacy `JVersionList.Version` fixture passed into a VOID-only API. Numerous intervening cancellations were kept distinct from genuine failures.
- Implemented the minimal regression-test correction in `VoidVersionDateTest`: the legacy adapter test now validates its own DTO mapping, while the existing VOID-owned test continues validating inherited original-release-date resolution. Production API boundaries were not weakened.
- Source commit: `c26e0cda34a2e693ea290209e4d9cf364582626c`.
- Updated ERR-011 to FIXED_UNVERIFIED. A new Java CI run is required before the issue can be closed; no test pass, Android emulator result, APK, or runtime result is claimed here.
- Next audit work remains: refresh CI for the correction SHA; inspect all active agent progress reports and current workflow histories; continue ERR-001/002 AWT initialization isolation, runtime/library packaging audit, Play/version persistence and remaining P0/P1 issues. No release was created.


## 2026-12-31 — Forensic follow-up: renderer path and CI history

- Reviewed the full Agent 10 master prompt (556 lines), including the objective completion gates and first-cycle requirements.
- Current LTW compatibility code uses VOID-owned `VoidRuntimeEnvironment` / `VoidGpuInfo`; the inspected compatibility path no longer calls the legacy `JREUtils` method that appeared in the historical crash stack. Current `JREUtils` static loads reference `voidruntime` and `voidawt`, not `mojoawt`. This is static evidence only; ERR-001/002 remain unclosed pending APK ABI inspection and Android 15 navigation evidence.
- The newest 100 Actions runs sample contains 71 Java, 26 Android and 3 Mesa integration runs; cancellations dominate the Java/Android histories. Failures remain separately classified.
- Run `52989843797` causal log confirms ERR-011 at test-source compilation. Correction commit `c26e0cda34a2e693ea290209e4d9cf364582626c` is under Java workflow `53030794355`; latest observed status was in progress, not pass.
- Current branch HEAD at this documentation checkpoint: `a28356b2f92fe0550f34cacb7bea32533b0d6ca9`.
- Matrix: static renderer-source review — inspected at HEAD; Java test compile/suite — pending run `53030794355` on source commit `c26e0cda`; native host — historical only; CMake/NDK/APK/ABI — not validated on current SHA; Android 15 UI/Play/renderer — not validated; JVM/Minecraft first frame — not validated; physical RMX3834 — not available to this session.


## 2026-12-31 — Agent 10: Java suite completed and JUnit artifact inspected

- Refreshed branch HEAD before this documentation checkpoint: `1bcea6937fa67f4d10a0f16dff098c899a29309b`.
- Java workflow `53030794355` completed successfully on tested source SHA `c26e0cda34a2e693ea290209e4d9cf364582626c`; job `164206434008` passed the full `Run app unit tests` step and report upload.
- Downloaded and inspected JUnit artifact `18357395555` (180,558 bytes; SHA-256 `7e33a720f4d9b24da1ca9cadbec8fcfd72ef8151884cfa83a5dd9850c2c8ab3f`). Parsed all XML suites: 69 suites, 331 tests, 0 failures, 0 errors, 0 skipped.
- Verified test-level evidence: three `VoidMinecraftCompatibilityTest` cases pass; three `VoidVersionDateTest` cases pass, including the migrated legacy-adapter assertion and VOID-owned inherited-date resolver test.
- Updated ERR-004 and ERR-011 to FIXED within their JVM unit-test scope. ERR-005/006 remain FIXED_UNVERIFIED pending integrated Android compilation; ERR-001/002/003 and all device/runtime gates remain open.
- Re-inspected recent Android and Mesa workflow failures. Android runs `52989556655` and `52989466845` failed during Java compile/test on older SHAs, not during APK packaging. Mesa runs `52987538735`, `52986760856`, and `52986753687` failed on earlier VoidGameRunner signature/exception source revisions; they are historical failures and do not prove current source is broken.
- Current exact validation matrix: Java JVM suite PASS on source SHA `c26e0cda`; integrated Android APK/ABI build NOT RUN on this source; Android 15 emulator UI NOT VALIDATED; renderer menu NOT VALIDATED; JVM launch/Minecraft first frame NOT VALIDATED; physical RMX3834 NOT VALIDATED.
- No code outside the targeted regression test was changed in this cycle; no release was published.


## 2026-12-31 — Agent 10: expanded APK JNI export regression audit

- Audited the Java native declarations against the C JNI definitions and the Android workflow's per-ABI `readelf -Ws` checks.
- Found a coverage gap: the APK audit checked most active `VoidRuntimeBridge` symbols but omitted `updateLdLibraryPath`, plus the three supported legacy `JREUtils` JNI adapter exports implemented in `utils.c` and linked into `libvoidruntime.so`.
- Added those four exact JNI symbols to the workflow's required export list. The change is on official branch `void-launcher` as `f8b1dd63ff2aa9f0428f39b9d0c71098228f594f`.
- Registered ERR-012 as FIXED_UNVERIFIED until an integrated APK workflow runs and verifies these exports for all four supported ABIs.
- No production runtime behavior or graphics settings were changed. No release was published.


## 2026-12-31 — Agent 10: additional ERR-003 launch-path audit finding

- Audited the complete `VoidInstanceEditorFragment` save/load path, selected-instance repository, `VoidLauncherActivity.launchSelectedInstance()`, version-catalog callback and `VoidMinecraftDownloader.downloadAndProcessMetadata()`.
- Confirmed the launch path permits local mod-loader JSON when no Mojang manifest entry exists and the downloader reads that local JSON before recursing through inherited metadata.
- Found a separate source-level inheritance gap in `VoidVersionInfoResolver.mergeGameArguments()`: it returns without copying child `arguments.game` when the parent has no structured game-argument array. A child profile inheriting from a legacy parent that uses `minecraftArguments` can therefore lose its structured child arguments.
- Registered ERR-013 with a minimal parent/child JSON reproducer and explicit regression matrix. No code was changed in Agent 2's resolver ownership area; handoff recorded for Agent 2.
- Branch HEAD before this documentation update: `de3ac62e55e250d36eef659030a2f3f38423c061`. Android validation run `53040951788` was still in progress on source SHA `f8b1dd63ff2aa9f0428f39b9d0c71098228f594f`; its APK/JNI validation result must be refreshed separately.


## 2027-01-01 — ERR-013 resolver correction

- Corrected the VOID-owned version metadata inheritance path so child structured game arguments are not discarded when the parent uses legacy `minecraftArguments` or has no structured game-argument array.
- Preserved parent JVM argument metadata; no JVM merge behavior was changed.
- Added focused regressions for missing parent arguments, JVM-only parent arguments, and child profiles without structured game arguments.
- Validation is pending the Java workflow on this exact source commit. No runtime launch or mod-loader compatibility result is claimed.


## 2027-01-01 — Native AWT packaging audit

- Inspected the current full-debug APK artifact from Android run 53044048463 (source SHA ce0cd0d871cfd0a7fa4fd87b72cf57fdf97036e2).
- Verified libvoidawt.so exists for all four packaged ABIs, carries the matching SONAME and has no dependency on the obsolete libmojoawt.so; the APK does not package the obsolete library.
- The Android build and APK/JNI validation steps passed. Android 15 emulator startup timed out before the app install/navigation script could run, so no app runtime pass is claimed.
- Added the AWT ABI/SONAME/legacy-dependency assertions to the integrated Android workflow to prevent regression.


## 2027-01-01 — ERR-013 regression validation

- Java workflow 53086943400 passed on correction SHA 9c43f34dd6d88e13242f1ce51bd7d888362580ef.
- Parsed JUnit artifact 18380836797: 69 suites, 334 tests, 0 failures, 0 errors, 0 skipped.
- All 11 VoidVersionInfoResolverTest cases passed, including the new inheritance regressions. The resolver fix is validated at unit-test level; real mod-loader metadata and Minecraft launch remain unvalidated.


## 2027-01-01 — ERR-014 obsolete preference UI cleanup

- Removed the inactive server-blocklist toggle and dead preference state/resource references after confirming the NoBlocklist Java-agent call and asset extraction reference had already been removed.
- Existing stored preference data is left untouched but is no longer read. This preserves settings storage while removing a misleading UI control.
- Awaiting integrated Java/Android validation on this source revision; no device launch result is claimed.


## 2027-01-01 — AWT loading isolated to JVM startup

- Removed AWT from the static initializer of deprecated `JREUtils`. That bridge only owns runtime JNI compatibility symbols and no longer forces the JVM's AWT DSO to load during unrelated renderer/UI access.
- Kept explicit AWT loading in `VoidJvmController`, the embedded JVM startup owner. Native APK ABI/SONAME checks remain in the Android workflow.
- Awaiting integrated build and Android runtime validation; no physical-device launch is claimed.


## 2027-01-01 — Error register reconciliation

- Reconciled ERR-013's original OPEN entry with the completed resolver fix and the inspected 334-test JUnit report; unit-test scope is now FIXED, with installed mod-loader and game-launch validation still open.
- Corrected ERR-001/002's loader description to reflect the current separation: JREUtils loads only VOID runtime JNI; VoidJvmController loads AWT at JVM startup.

## 2027-01-01 — Playability, startup latency and Minecraft loading atmosphere

- Investigated the user-reported delay between pressing Play and the Minecraft window appearing. The dominant end-to-end bottleneck is not yet proven; registered ERR-015 rather than claiming a measured speedup.
- Found an avoidable synchronous network wait for custom authlib-injector accounts at the beginning of `VoidGameRunner.launchGame()`. Moved that bounded availability probe to a daemon `FutureTask` so it overlaps memory checks, local version metadata resolution and renderer preparation. The existing local-account fallback is still applied before auth/game arguments are assembled; unexpected failures propagate and interrupted launch threads keep their interrupt flag.
- Added monotonic startup measurements tagged `VOID-BOOT-TIME`: version metadata read, remaining auth-preflight wait, renderer preparation, total launch preparation, and Activity creation to first successful game-frame callback. These timings are instrumentation, not proof of improved end-to-end latency.
- Replaced the incorrect city-themed loading artwork with a monochrome Minecraft-style block-world landscape and a VOID-owned `VoidMinecraftLoadingAtmosphere` view. The view draws slowly drifting fog banks and sparse square ambient particles on the existing Activity Canvas at a bounded ~20 Hz cadence; it creates no extra Surface, video, render thread or per-frame JNI traffic. Its animation stops when hidden/detached.
- First-presentation callback logic remains generation-scoped and only hides the overlay after a successful GLFW EGL swap. Device-specific confirmation that this is the visible Minecraft frame remains required.
- Source commits: `91d51987a4c73536400bb4225c9159f512478908`, `7d295ae5a1582089288a923da0a26b2556e8f06f`, `0dfcb737423fdaedada4a4683cd632933fa4c1cf`, `dd73f716e618f1895452f36891aa3830a2df5b05`, `3380c0c154927b5620dd05f47c287d28fa5ecd57`, `7c8fb5bbea532e41360d1c078f5730de4b170110`, `53269ea79ccf23ce5ee6c683526b35a78e1c7aaa`, `075f3e8c51aa77fc8a1ce07b3ce2e5e1ac58e89b`, `75a0b78e33268747abb80b662fa666f7648c3b2a`, `05de9e1ef69a122356bce58e9df9275a3251c59e`, `c3a3efd5c983f545c431eb87d2cfc7a464e663a9`, `3fea017847705004c7cd26dab9dae8469f53933a`, `6b9319b607a98f7356d6fad83c28b5e3da4653e3`.
- Validation: source and workflow definitions inspected remotely. The latest integrated Android/Java workflows for these commits are still queued, in progress, or canceled by subsequent pushes; no latest-SHA APK build, Android emulator pass, physical-device launch, Minecraft first frame or measured latency improvement is claimed. Existing Java suite success on earlier SHAs does not validate these new changes.
- No Minecraft graphics options, render distance, visual quality, app version, release or VOID Remote scope was changed.
## 2027-01-01 — Launch critical-path and game-view context safeguards

- Updated VoidGameRunner so the optional authlib-injector availability probe can no longer block Play indefinitely on DNS or a stalled endpoint. The probe still overlaps local preparation, but the critical path now waits at most 2 seconds; unavailable/timed-out endpoints use the existing local-account fallback and UI-thread warning. Commit: `2fe52e4502d7d3f4cb3d1f4b3cef9d63551203c6`.
- Removed a potential ClassCastException during VoidGameView inflation: sensitivity initialization now unwraps themed ContextWrapper instances before using Activity-specific VOID display metrics, with a resource-metrics fallback. Commit: `af7b8ae97e0f19b5f131e2f40f571acf25f17738`.
- Updated ERR-015 and ERR-002 with the exact source changes and validation boundaries. No device crash is claimed for the wrapped-context issue; no measured startup speedup is claimed for the auth timeout.
- Validation on the auth change SHA `2fe52e4502d7d3f4cb3d1f4b3cef9d63551203c6`: Java workflow `53160154302` and Android workflow `53160154469` were running at the time of this entry. The context-wrapper change SHA `af7b8ae97e0f19b5f131e2f40f571acf25f17738` has Java workflow `53160220548`, Android workflow `53160220383`, and Mesa integration workflow `53160220616` queued/in progress. Exact-SHA results must be refreshed before marking either change validated.
- No release, tag, APK publication, graphics-setting change or VOID Remote work was performed.
## 2027-01-01 — Latest Java validation and native bootstrap packaging gate

- Java unit workflow `53160220548` passed on exact source SHA `af7b8ae97e0f19b5f131e2f40f571acf25f17738`; this validates compilation and the existing unit suite after the bounded auth-preflight and wrapped-Context safeguards.
- Expanded the integrated Android APK audit to require `libmojort.so` for all four packaged ABIs, because `VoidJvmController` explicitly loads it before `libvoidawt.so`. The check validates ELF magic and machine type. Workflow commits: `d4f767dc5b38e74f12f17283916f65987d1aa7db` and escape correction `b3dac5dab1e0142b02a6f3eb3aa4d14371082b52`.
- Android workflow `53160154469` on auth-fix SHA `2fe52e4502d7d3f4cb3d1f4b3cef9d63551203c6` remained in the pinned LTW AAR build step; Mesa integration workflow `53160220616` on `af7b8ae97e0f19b5f131e2f40f571acf25f17738` remained in launcher APK build. No APK or device validation is claimed until those workflows finish.
- The new Android workflow run `53160526703` is pending for the additional `libmojort.so` packaging gate. No release was published.


## 2027-01-02 — JVM launch-boundary audit

- Re-read the active launch chain on the current branch: `VoidContextAwareDoneListener` transfers the resolved version/classpath to `VoidGameActivity`; `VoidGameView.realStart()` waits for the surface-ready listener on the dedicated `JVM Main thread`; `VoidGameActivity.startCraft()` guards duplicate callbacks and calls `VoidGameRunner.launchGame()` on that thread.
- `VoidGameRunner` resolves global version metadata, applies instance game-data root, chooses the runtime, prepares working directory and renderer, then enters `VoidJvmController.startJvm()`. The sequence is coherent in source, but has not been proven end-to-end on Android 15.
- Audited JNI argument ownership in `jre_launcher.c`: `nativeLoadJVM` releases transferred VM/application argument arrays across the inspected failure and normal-return paths; Java frees VM arguments if application-argument transfer fails. No confirmed leak or ownership defect found; no change made.
- The controller loads `voidruntime`, `mojort`, and `voidawt` in its static initializer. The native library load sequence therefore remains a high-value diagnostic boundary if launch fails before the explicit `About to load JVM runtime` log. Preserve the libraries until the full CMake/JNI/ELF dependency graph is replaced.
- The current game launch code catches `Throwable` at the surface-ready boundary, logs `Minecraft launch failed`, and posts UI error handling. If a physical-device report is collected, capture the first fatal/linker/JVM error before any later process termination and correlate it with the `VOID-BOOT` milestones.
- Android workflow #1434 remains `in_progress` at the time of this audit. Its job-log endpoint returned a transient `BlobNotFound` while the job was active; this is not a test failure. Re-fetch the run and job logs after completion.
- Validation boundary unchanged: no actual Play → downloader → game process → surface → renderer → JVM → Minecraft first-frame pass is evidenced by the current CI artifacts. ERR-001/002/003/016 remain `FIXED_UNVERIFIED` pending their device/runtime closure criteria.


## 2027-01-02 — Legacy JREUtils JNI ownership migrated to VOID

- Replaced the three JNI-native methods in deprecated `git.artdeell.mojo.utils.JREUtils` with Java delegates to the matching VOID bridge methods: working-directory change, linker search-path update and native-library override configuration.
- Removed the adapter's static native-library loading block. This prevents renderer compatibility/UI discovery from initializing the native runtime merely by initializing the legacy helper class.
- Added `JREUtilsCompatibilityAdapterTest`: class initialization without native loading and reflection guards against reintroducing JNI-native methods.
- Native implementation mapping was verified in `VoidRuntimeBridge` and `void_runtime_environment_jni.c`; all three JNI entry points are implemented by the VOID runtime library.
- Commits: `994d52cbbfb26e50bab17ef11ff202dc209648dc`, `7c8c4f4b593e00a0557441d40f36e987b9672465`.
- Java unit-test execution passed on SHA `7c8c4f4b593e00a0557441d40f36e987b9672465`; final workflow/report-upload status is pending refresh. No APK build, Android 15 runtime test or Minecraft first-frame validation is claimed for this change.
- This batch does not remove `mojort` or `voidawt`: those remain explicit JVM bootstrap dependencies in `VoidJvmController` pending full native symbol/caller replacement and integrated validation.


## 2027-01-02 — Android #1434 failure triage and CI correction

- Retrieved the completed #1434 job logs and emulator evidence artifact `18436025037`. APK assembly, manifest/signature/payload validation, Android 15 install and upgrade all succeeded.
- The failure occurred in the emulator smoke assertion. The launcher was alive, its `VoidLauncherActivity` was resumed, and the hierarchy contained `account_spinner`, `void_nav_home`, and `button_local_authentication`; the test incorrectly required obsolete `void_wordmark` and `play_button` resource IDs even though the current UI was at the account-authentication gate.
- Loading preview evidence was valid: `VoidLoadingPreviewActivity` resumed, `VOID_LOADING_QA_READY` was logged, the expected initial loading labels were present, and a 1920x1080 screenshot was captured. The failure was therefore a stale selector contract, not evidence of a launcher crash.
- Corrected `.github/workflows/android.yml` in commit `927c044bf836349342e67a2cc346300b339644a6`: assert stable navigation/account IDs and accept either Play or the local-account authentication action; include `JREUtils.java` in the Android workflow path filter; remove the three retired JREUtils JNI symbols from the `libvoidruntime.so` export checklist.
- The corrected workflow must complete on the new HEAD before treating the integrated Android smoke as green. It still does not launch Minecraft.


## 2027-01-02 — Embedded JVM launch-contract and exception-preservation batch

- Added pure Java VoidJvmLaunchContract preflight and focused tests for runtime identity, classpath shape and Minecraft main-class metadata. VoidJvmController now checks that the selected libjvm.so and every resolved classpath archive are readable before entering JNI; VoidGameRunner explicitly handles null classpath arrays/entries.
- Reworked jre_launcher.c so exceptions raised inside the embedded JRE are formatted with Throwable.printStackTrace(PrintWriter) and transferred to the host Android VM as VoidRuntimeLoadException diagnostics before the embedded VM is destroyed. Added stage logs around JNI_CreateJavaVM, native-library hook installation, Minecraft main-class resolution/invocation and VM teardown.
- Initial source commit: 171c3e0dd1d863e5b6637f0d1998507b4fba7ad8. Exact-SHA Java workflow 53233213127 caught a Java lambda syntax error at VoidGameRunner.java:544; the run failed during Java compilation before executing the test suite. The correction commit replaces the invalid token, hardens both fatal launch logging paths, and reports the precise non-zero JNI_CreateJavaVM result.
- The same initial SHA triggered Mesa integration run 53233213158 and Android run 53233213210; their final results must be refreshed or superseded by runs on the corrected SHA. Do not treat the initial Java run as a test pass.
- No APK, device launch, Android 15 runtime, renderer startup, Minecraft first frame or performance gain is claimed. No release was published; Minecraft graphics settings were not changed.


## 2027-01-02 — First-frame-gated Minecraft session completion

- Found a launch lifecycle gap: after VoidJvmController.startJvm() returned normally, VoidGameRunner always restarted the launcher and terminated the current process, even if GLFW had never presented a successful game frame. This could turn an early Minecraft main-class exit into the reported black-screen/process-close symptom.
- Changed VoidGameActivity's first-frame signal to publish synchronously from the native callback thread into a volatile state before posting UI work, eliminating a race where the JVM return could beat the main-thread callback update.
- Added VoidJvmReturnPolicy and regression tests. When tracking is available but no first frame was presented, the game Activity reports a startup failure, dismisses the loading overlay and remains alive instead of killing the process. When tracking is unavailable, existing backend behavior is retained.
- This is a source-level lifecycle correction, not confirmation that this was the user's exact device failure. Await exact-SHA Java/Android/Mesa validation and an Android 15 launch trace. No APK or release published; no Minecraft graphics settings changed.


## 2027-01-02 — Exact-HEAD CI reconciliation for ERR-019

- Refreshed official branch HEAD: `73df18e8bc0f43aa64f2efb4beb9e1447b864339`.
- Exact-HEAD Android workflow [#1462](https://github.com/blessedb0/VoidLauncher/actions/runs/53243226292) completed successfully. Its gates include Java unit tests, full and no-runtime APK builds, APK manifest/signature/Mesa payload validation, Android 15 emulator install/upgrade check, and launcher/preview evidence upload.
- Exact-HEAD Mesa integration workflow [#921](https://github.com/blessedb0/VoidLauncher/actions/runs/53243226273) completed successfully, including Java unit tests, launcher APK build with the Mesa candidate and AAR audit.
- Exact-HEAD native provider workflow [#256](https://github.com/blessedb0/VoidLauncher/actions/runs/53243226315) completed successfully, including isolated EGL swap instrumentation, first-presentation callback idempotency/session delivery, GLFW/SDL provider patch checks and MojoExec namespace patch validation.
- Validation boundary: these workflows do not press Play, boot the embedded JVM with a user instance, or verify a Minecraft first frame on Android 15. ERR-019 therefore remains FIXED_UNVERIFIED for physical/runtime behavior. The emulator success is an install/upgrade and launcher smoke result, not a Minecraft launch pass.
- No source behavior, graphics settings, APK release or public release metadata was changed in this reconciliation.

 
## 2027-01-02 — Exit-path observability and Logcat preservation batch

- Refreshed the official `void-launcher` branch before editing: parent SHA `85a01c2b6d4cc926f47ce3a55ab9847472063732`; no parallel branch or release created.
- Rechecked the mandatory Agent 10 error protocol and current register. Confirmed the Java, Mesa and Android Actions for source SHA `e488dcef4d20a4e951b6bf8140e21d17b0201f9c` completed successfully: runs `53262241929`, `53262241869` and `53262241946`. Android job `164947975246` built full/no-runtime APKs, passed packaging checks and installed/upgrade-checked on Android 15. It did not execute Play or launch Minecraft.
- Confirmed a concrete diagnostics defect in `VoidRuntimeEnvironment.redirectAndPrintJreLog()`: it invoked `logcat -c`, which clears shared Android log buffers. The replacement uses `logcat -T 1` and does not clear any buffer. AOSP documents `-T` as the live-tail form that does not imply dump mode.
- Added a JUnit regression assertion for the command builder before implementing the command change. The test verifies `-T 1`, absence of `-c`/`-d`, and presence of the VOID exit/service tags.
- Added `VOID-EXIT` native/Java diagnostics around JNI callback registration and process exit dispatch. Added first-frame and game-service termination records so Logcat can distinguish successful presentation, explicit termination and `onTaskRemoved()`.
- Kept the native `_exit()` fallback and signal handlers unchanged. This batch improves observability; it does not establish that any of these paths caused the user's black-screen-then-close symptom.
- Updated ERR-020 and ERR-021 with exact source, tests and closure requirements. ERR-019 remains `FIXED_UNVERIFIED`.
- Runtime validation on the physical RMX3834 remains unavailable to this session. No APK was published and no release was created.


## 2027-01-02 — Require native JVM exit infrastructure before embedded launch

- Confirmed a new startup contract gap at parent SHA `b3a99ce7c2ba2b215038f3642c4e0c83a1d30917`: `nativeSetupExit()` returned void and silently failed on JNI callback registration errors, while `VoidGameRunner` ignored whether the callback had actually been installed. Also, `setup_abort_wait()` could fail to create its detached helper thread but allowed the embedded JVM to start.
- Since `vm_exit` and `vm_abort` dispatch into `abort_call()`, missing exit infrastructure can cause the native path to fall back to `_exit()` instead of returning control to the launcher. This is a credible failure path, not yet the confirmed cause of the reported RMX3834 shutdown.
- Correction batch: native exit callback registration now returns a JNI boolean; Java launch checks it and refuses to start Minecraft if unavailable. The abort-wait setup returns success/failure, serializes worker creation, and the native JVM loader fails before signal-handler changes/JVM initialization when the worker cannot be created.
- Added a Java reflection contract test for the boolean native callback API. Native compile and full Android/Mesa workflows are required to validate the JNI ABI and all configured ABIs.
- The previously committed Logcat-preservation/exit telemetry batch is at `b3a99ce7c2ba2b215038f3642c4e0c83a1d30917`; Java tests passed on that SHA, Mesa APK candidate build passed, and Android full build was in progress at last poll. This follow-up supersedes that source SHA; no release or APK publication.


## 2027-01-02 — Preserve launcher task entry during game-process handoff

- Confirmed process split in manifest: launcher Activity runs in `:launcher`, Minecraft Activity and foreground service run in `:game`.
- Confirmed `VoidContextAwareDoneListener.executeWithActivity()` started `VoidGameActivity`, called `activity.finish()`, then killed the launcher process. This removed the only launcher Activity record from the task before the game runtime had demonstrated successful startup.
- Changed the handoff to retain the launcher Activity record while still killing the `:launcher` process to release its memory. Added `VOID-BOOT` logs identifying the recovery-preserving handoff.
- `VoidExitActivity.showExitMessage()` retains its `NEW_TASK | CLEAR_TASK` behavior on normal JVM exit, so normal exit starts a fresh launcher task rather than exposing an obsolete back stack.
- This fixes an app-recovery defect but does not prove the underlying Minecraft process crash. Android 15 lifecycle validation and physical RMX3834 validation are mandatory before marking ERR-023 resolved.
- Base source SHA: `0de15c3a7901427440129539415db98e0ebfb66b`. No release or APK publication.


## 2027-01-02 — Complete native _exit() fallback telemetry

- Audited every direct fallback in abort_wait.c::abort_call() after the recovery-preserving task handoff.
- Added Logcat records for native exit-worker startup success, reentrant exit hooks, exit requests without a helper worker, and futex wake failures with errno.
- Kept existing exit codes, signal handlers, blocking semantics and _exit() fail-safe behavior unchanged.
- Recorded ERR-024 as FIXED_UNVERIFIED pending all-ABI NDK build and Android 15 runtime verification.


## 2027-01-02 — Expand cross-process Logcat correlation

- Updated the native-JRE logcat reader to use `-v threadtime` and capture startup timing, game Activity/runner, JVM controller, runtime environment, exit Activity and native launcher tags.
- Strengthened the regression test to assert the threadtime format and presence of those exact diagnostic tags while still forbidding `logcat -c` and dump-only `-d`.
- Updated ERR-020 closure notes. The filtered stream now carries PID/TID/time metadata to help distinguish `:launcher` and `:game` process events.
