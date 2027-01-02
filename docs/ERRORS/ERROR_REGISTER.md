# VOID Laucher — Error Register

Last reviewed: 2026-12-31 (UTC)
Repository: `blessedb0/VoidLauncher`
Required branch: `void-launcher`
Baseline branch HEAD observed during initial Agent 10 preparation: `a143a278c841dfa7216bc6e1bc37a420a48710b6`. The branch was advancing rapidly; Agent 10 MUST refresh HEAD before acting. Do not treat this snapshot as current if GitHub shows a newer commit.

This is the initial evidence-based register, not a claim that every repository defect has already been discovered. Agent 10 must expand it by auditing all available CI history, progress reports, source, tests, artifacts, crash logs and user reports.

## Severity scale

- P0 — app cannot reliably open/use, data loss/security issue, or widespread launch blocker.
- P1 — major feature broken, build/installation blocked, repeated crash, or broad regression.
- P2 — isolated feature/test/renderer failure with workaround.
- P3 — minor defect, warning, documentation or maintainability issue.

## Active / unresolved / needs revalidation

### ERR-001 — Missing AWT native library at renderer discovery

- Severity: P0/P1
- Status: FIXED_UNVERIFIED — current source no longer eagerly loads AWT from JREUtils; packaged AWT ABI/SONAME audit passed on the earlier APK SHA, while current integrated build and device navigation remain pending.
- User evidence: crash reports from RMX3834 / Android 15, launcher `VOID-20261231-[593de57]-void-launcher`, debug build, 2026-12-31 01:12:15 and 01:12:56 GMT-03.
- Root exception: `java.lang.UnsatisfiedLinkError: dlopen failed: library "libmojoawt.so" not found`.
- Call path: `git.artdeell.mojo.utils.JREUtils.<clinit>` → `VoidGLESRenderSpec$LTWRenderSpec.compatibleDevice` → `VoidRendererCache.getCompatibleRenderers` → `VoidInstanceEditorFragment.onViewCreated`.
- Confirmed causal defect in the user's historical build: renderer compatibility enumeration initialized the legacy JRE utility class, whose static initializer attempted to load an unavailable inherited AWT library. The current source separates runtime JNI loading from AWT startup: JREUtils loads only voidruntime, while VoidJvmController loads voidawt immediately before JVM startup.
- Related code areas: `JREUtils.java`, `VoidGLESRenderSpec.java`, `VoidRendererCache.java`, native AWT packaging and ABI assets.
- Required audit: inspect every `System.loadLibrary` and `System.load` call, all packaged `lib*.so` names per ABI, CMake targets/output names, APK contents and JNI consumers. Verify exact name agreement (including `lib` prefix and `.so` suffix conventions).
- Packaging-gate improvement (commits `d4f767dc5b38e74f12f17283916f65987d1aa7db` and `b3dac5dab1e0142b02a6f3eb3aa4d14371082b52`): the Android APK audit now also requires `libmojort.so` with the correct ELF machine for each of the four packaged ABIs, matching `VoidJvmController`'s explicit `System.loadLibrary("mojort")`. This closes a gap in the static-load packaging audit; the new gate still needs a successful integrated Android run.
- Closure: integrated Android build on the latest source, open Manage Instances, instance editor and Settings → Renderer on Android 15 without JVM/AWT initialization during enumeration; inspect Logcat; then verify actual JVM startup loads packaged AWT successfully on the physical RMX3834.
- Evidence: user-supplied crash report; source path and call stack above.
- Do not assume a source rename alone resolves this: packaged library and runtime loader must agree.

### ERR-002 — Renderer menu/navigation crash caused by runtime initialization side effects

- Severity: P0/P1
- Status: FIXED_UNVERIFIED
- User evidence: Manage Instances and Settings → Renderer close the application. The supplied crash stack identifies the AWT load failure during renderer compatibility discovery.
- Confirmed relationship: ERR-001 is a demonstrated crash path for renderer enumeration. Other navigation crashes may have independent causes and must not be collapsed into this issue without evidence.
- Required audit: exercise every navigation destination and fragment lifecycle, including cold start, back stack, Activity recreation, rapid taps, process restoration, and renderer-cache release before/after initialization.
- Additional defensive correction (commit `af7b8ae97e0f19b5f131e2f40f571acf25f17738`): `VoidGameView` no longer unconditionally casts its inflation Context to `Activity` while initializing the mouse-sensitivity factor. It safely unwraps `ContextWrapper` instances and falls back to resource display metrics if no Activity is reachable. The old cast could throw `ClassCastException` when AppCompat/themed wrappers are used; this is a source-level risk correction, not yet a reproduced device crash or a validated navigation fix.
- Closure: Android 15 emulator plus physical RMX3834 where available; capture screenshot, hierarchy and Logcat for each route; zero app process deaths.

### ERR-003 — Play reports no selected Minecraft version despite a selected instance

- Severity: P1
- Status: FIXED_UNVERIFIED
- User evidence: Play displays “no version selected” even though the instance UI shows a version selected.
- Candidate/confirmed code-path risks identified in source review: asynchronous version-manifest loading race; latest-release/latest-snapshot alias resolution before manifest availability; installed mod-loader profiles may have local JSON metadata not listed in Mojang's public manifest; selected instance/version persistence must be verified end-to-end.
- Changes already present in earlier branch revisions: queue Play while manifest loads; retry once after manifest fetch; null-safe latest aliases; permit local installed profile JSON; use VOID renderer cache in video preferences.
- Required audit: trace selected instance ID → persisted version ID → editor binding/save → home selected-instance state → launch request → normalized version ID → local JSON/manifest resolution → downloader → JVM launch. Confirm no stale default instance or asynchronous callback overwrites the selection.
- Test matrix: fresh install; existing install/update; one vanilla release; one snapshot; latest_release; latest_snapshot; Fabric/Forge local profile; missing/corrupt JSON; offline/manifest failure; immediate Play during manifest fetch; change selected instance then restart.
- Closure: each case either launches correct instance or shows a recoverable precise error; no false “no version selected”; test on Android 15 and inspect persisted data safely.

### ERR-004 — Three Minecraft compatibility unit tests failed due Android framework logging in JVM tests

- Severity: P2 (but blocks CI)
- Status: FIXED — regression tests pass
- Evidence: Agent 4 Checkpoint 121; Java workflow run `52987251567`; later failures include runs `52988404399`, `52988669134`, and `52988888845` on earlier SHAs.
- Tests: `VoidMinecraftCompatibilityTest.selectsLegacyOpenGlForVersionsBeforeThreshold`, `selectsModernOpenGlForVersionsAtOrAfterThreshold`, `fallsBackToModernOpenGlForMissingOrMalformedDates`.
- Recorded root cause in Agent 4 report: direct `android.util.Log.i/e` in the compatibility selector invoked Android's unmocked stub and threw `RuntimeException: Method i in android.util.Log not mocked`.
- Current source inspected during initial Agent 10 preparation: `VoidMinecraftCompatibility.java` no longer visibly imports or calls Android Log; it writes through `VoidExtraStore`. This suggests the direct logging issue may have been changed, but only a fresh passing test on the current SHA can close it.
- Additional check: verify date threshold semantics (month indexing, timezone/date parsing) and ensure tests assert the intended historical boundary, not merely the implementation.
- Closure: targeted three tests and full unit suite pass on exact current SHA; no Android framework calls leak into pure JVM logic.

### ERR-005 — Version metadata resolver visibility compile error

- Severity: P1
- Status: FIXED_UNVERIFIED
- Evidence: Java workflow run `52989288478`, job `164067557741`, SHA `5b0805f4e9d1743ee0eaafb397f3331d85353618`.
- Compiler output: `VoidLegacyVersionInfoAdapter.java:49: resolveVersionFile(File,String) has private access in VoidVersionInfoResolver`.
- Current source inspected during Agent 10 preparation shows `VoidVersionInfoResolver.resolveVersionFile(...)` declared `public static`, so the specific visibility mismatch appears corrected in a later revision.
- Closure: full Java compilation and integrated Android compilation pass on current SHA; add/retain a compile-level test/contract preventing adapter/resolver visibility drift.

### ERR-006 — Runtime adapter call signature mismatch in Minecraft downloader

- Severity: P1
- Status: FIXED_UNVERIFIED / VALIDATING — refresh current branch
- Evidence: Java workflow run `52989556664`, job `164068468044`, source SHA `9a24642055fcb9ac2401e13d72c375fcb077ab9e`.
- Compiler output: `VoidMinecraftDownloader.java:320: incompatible types: Version cannot be converted to int`.
- Exact failing source at SHA `9a24642055fcb9ac2401e13d72c375fcb077ab9e`: the downloader passed the entire `JVersionList.Version` DTO directly to `VoidRuntimeUpdateCoordinator.updateRuntimeIfNeeded(...)`, whose second parameter is an integer Java major version. The intended compatibility boundary is `VoidLegacyRuntimeUpdateAdapter.updateRuntimeIfNeeded(AssetManager, JVersionList.Version)`, which extracts the Java component/major version and translates the VOID runtime-selection exception.
- Current branch source inspected at the later branch head calls `VoidLegacyRuntimeUpdateAdapter.updateRuntimeIfNeeded(assetManager, verInfo)`; this appears corrected in source, but the exact current HEAD still needs a clean compile/test result.
- Closure: Java compile and Android build pass on exact current SHA; runtime selection still honors Java component/major version and legacy JRE behavior.

### ERR-007 — Android 15 emulator UI validation blocked by System UI / emulator ANR

- Severity: P1 validation blocker; classify as INFRA_FAILURE unless app evidence proves otherwise
- Status: INFRA_FAILURE (application startup extraction issue discovered separately)
- Evidence: Android workflow run `52983012673`, artifact `18339485023`, documented in Agent 5 Checkpoint 50 and Agent 4 Checkpoint 119.
- Observed: emulator displayed “System UI isn't responding”; QEMU TCG CPU pressure around 74%; system_server/SystemUI/Launcher3/SurfaceFlinger consumed high guest CPU; com.android.phone startup timeouts/ANRs; SwiftShader errors. No app `FATAL EXCEPTION` in captured launcher log.
- Meaning: UI hierarchy/screenshot was inconclusive; neither an app pass nor an app crash.
- Required audit: review current emulator image, CPU/RAM, renderer, boot readiness, command timeouts, process state, logcat filtering and screenshot timing. Keep app and system logs separate. Do not mask a genuine app crash as infra failure.
- Closure: stable Android 15 emulator run with screenshot + hierarchy assertions for launcher home, Manage Instances, editor and Renderer settings; preserve evidence artifact.
- New evidence — Android workflow run `53211138238` (#1431), source SHA `34e3512f03ea855aea06ce33f29f166284af7e47`, job `164780027019`, artifact `18431925003`: both APK builds, Java tests, manifest/version/signature/Mesa checks and APK uploads passed; the Android 15 emulator step failed.
- Run #1431 successfully installed the upgrade and started launcher process PID `3058`; captured app Logcat reached `BEGIN LauncherActivity.setContentView` but had no matching END marker before capture. The screenshots showed Android system ANR dialogs; system Logcat recorded an ANR in `com.android.phone` and heavy `system_server` monitor contention. No app `FATAL EXCEPTION` or `UnsatisfiedLinkError` appeared in the captured app log. This is an inconclusive app-startup observation under a visibly unhealthy emulator, not proof that the launcher UI is healthy or defective.
- Confirmed CI configuration contributor: the emulator step explicitly set `ANDROID_I_WANT_MY_TCG=yes` and `disable-linux-hw-accel: true`, forcing software CPU emulation. GitHub documents KVM-backed Android virtualization on hosted Linux runners; the workflow now enables KVM permissions, removes forced TCG/disabled acceleration, and raises guest CPUs from 2 to 4 in commit `9e70db0ebd8a9691194f5b5da056f255229caf69`.
- Revalidation: Android workflow run `53215233365` (#1432) was queued on the new CI commit at the time of this update. Keep ERR-007 as `INFRA_FAILURE` until that run yields stable screenshots/hierarchy and app startup evidence. If `setContentView` still stalls with KVM active, investigate the launcher main-thread inflation path separately.

### ERR-008 — Stale bundled component reference: noblocklist

- Severity: P2
- Status: FIXED_UNVERIFIED
- Evidence: Android emulator run `52983012673`; Agent 5 Checkpoint 50 and Agent 4 Checkpoint 119.
- App log: `VoidAssetManager.unpackComponents()` attempted to unpack `noblocklist`, but APK had no `components/noblocklist/version` asset.
- Source fix documented: removed stale extraction call in commit `645cb6cde3813190ff8948902e30e49844cb1c03`.
- Closure: search all asset/component extraction names against actual APK asset inventory and manifests; cold-start/update test shows no missing-component warning or extraction failure.

### ERR-009 — Excessive CI churn and canceled/redundant workflow runs

- Severity: P1 process reliability
- Status: OPEN
- Evidence: on 2026-12-31 between 15:13 and 15:21 UTC, branch history advanced through many commits within minutes; Actions history includes numerous canceled runs, including Java runs `52989320134`, `52989347878`, `52989369958`, `52989490349`, `529893? ` and Android runs `52989490431` and `52989002335`. Some failures were real compiler/test failures, not cancellations.
- Important distinction: cancellation is not a code failure. A failed run is not the same as a canceled run; queued/pending is not a pass.
- Current `void-java-tests.yml` observed with `cancel-in-progress: false`; inspect every other workflow's concurrency group and branch filters. Rapid pushes can still build a long queue even when runs are not canceled.
- Required response: coordinate batches; avoid committing each micro-change; run targeted checks locally/host where possible; then one integrated validation per coherent batch. Do not disable meaningful CI or hide failures.
- Closure: a documented CI strategy, bounded relevant runs, exact SHA coverage, and no superseded required validation silently ignored.

### ERR-010 — Repeated source revisions invalidate older test evidence

- Severity: P1 process/release gate
- Status: OPEN
- Evidence: current branch changed from observed `a143a278c841dfa7216bc6e1bc37a420a48710b6` to a newer HEAD while this initial audit was in progress; earlier green test checkpoints are attached to older SHAs.
- Rule: a green test on an older SHA does not validate later commits. Agent progress reports often contain historical run IDs; every claim must be tied to exact source SHA and current ancestry.
- Closure: maintain an exact validation matrix: current HEAD SHA → unit test run → native test run → Android build → emulator install/navigation → game launch/first frame → physical ARM64 validation. Re-run gates after relevant source changes.

## Historical successful checks — not current release approval

- Agent 4 Checkpoint 120: Java run `52986177990`, SHA `e51523e870ddede63d5afd20ac5dfd6aea1aa274`, 321 tests / 0 failures / 0 errors / 0 skipped. This is historical and predates later changes.
- Agent 5 Checkpoint 46: Java run `52984766337`, SHA `a45f4dc3cdb09ab74a4b601e7eb3c0518cf36f35`, 313 tests / 0 failures / 0 errors / 0 skipped.
- Agent 5 Checkpoint 50 / Agent 4 Checkpoint 119: Android run `52983012673` built both APK variants and passed manifest/version/signature/Mesa payload validation, but emulator UI evidence was blocked by system ANR. Artifact generation is not a functional pass.
- Mesa candidate run `52982374056` passed static packaging audit with no audit errors, but did not prove device renderer operation or Minecraft launch.

## Required whole-repository audit still outstanding

Agent 10 must search and classify at least:

1. All failed, canceled, timed-out, queued and successful GitHub Actions runs relevant to current source; fetch job logs and artifacts, not just run summaries.
2. All progress docs for Agents 1–9, including any newer appended checkpoints.
3. All crash reports and error-report serialization/presentation paths.
4. Every JNI/native library load, ABI packaging and CMake target/output mapping.
5. Every renderer compatibility path and menu navigation lifecycle.
6. Instance selection persistence, version manifest/cache/download, mod-loader local metadata and Play launch.
7. Runtime/JVM bootstrap, native loading, environment variables, cleanup, thread attachment, signals and process lifecycle.
8. Controls UI, JSON migration, gamepad persistence, editor viewport/layout and input injection.
9. Loading screen lifecycle, first successful EGL swap callback, stale callbacks, overlay z-order and failure recovery.
10. Dependencies/submodules, pinned sources, downloaded artifacts, licenses, build scripts and supply-chain assumptions.
11. Android manifest, application/process identity, Activities/services/permissions/storage and update install.
12. Regression risks in code that has already passed tests; success is historical evidence only until rerun on the relevant current SHA.

## Append-only audit log

### 2026-12-31 — Initial Agent 10 preparation
- Confirmed user crash report ERR-001 and related renderer navigation symptom ERR-002.
- Read Agent 5 checkpoints 41–51, Agent 4 checkpoints 117–121, and available Agent 2/3/6/7/8 progress excerpts. Agent 1 progress file was not present at the time of this read; do not infer Agent 1 inactivity.
- Inspected current version resolver/adapter source; resolver method is public on the observed branch revision, while an older CI SHA failed visibility compilation.
- Inspected current version compatibility helper and noted that historical Android-Log test failure needs a fresh run to close.
- Inspected current Java workflow and observed a high rate of push-triggered runs. The latest run at the time of the initial audit was still in progress; refresh it before making claims.
- No code defect has been declared resolved by this initial documentation audit.


### ERR-011 — Unit-test source still passes legacy version DTO to VOID-only date resolver

- Severity: P1 (blocks Java unit-test compilation)
- Status: FIXED — regression test compiles and passes
- Evidence: Java workflow run `52989843797`, job `164069849624`, source SHA `ff4a5609ffd4776962213dccecf6c2d787939d33`.
- Compiler output: `VoidVersionDateTest.java:38: incompatible types: Version cannot be converted to VoidMinecraftVersion`.
- Current test source inspected: `VoidVersionDateTest.resolvesOriginalParentReleaseDateForInheritedVersions()` loads a `JVersionList.Version` through `VoidLegacyVersionInfoAdapter.load(...)`, then passes it to `VoidVersionDate.getOriginalReleaseDate(File, VoidMinecraftVersion)`. The production helper accepts the new VOID-owned model only.
- Likely defect: test fixture was not migrated with the production API/DTO ownership change. Verify whether a compatibility overload is required by real production callers before changing the API; do not reintroduce legacy DTO coupling merely to satisfy one test.
- Preferred safe resolution: migrate the test to load `VoidMinecraftVersion` via `VoidVersionInfoResolver.loadVoid(...)` if it is intended to test the VOID-owned API, and add a separate adapter test only if a real compatibility contract requires it.
- Closure: unit-test source compilation and complete Java suite pass on current branch HEAD; inspect production callers and preserve legacy compatibility only where actually required.



### 2026-12-31 — ERR-006 source correction confirmed, validation still pending
- Re-opened the exact failing SHA `9a24642055fcb9ac2401e13d72c375fcb077ab9e` and confirmed the downloader bypassed the legacy adapter, passing a version DTO to an integer-based coordinator API.
- Current branch source uses `VoidLegacyRuntimeUpdateAdapter.updateRuntimeIfNeeded(assetManager, verInfo)`, restoring the intended DTO-to-major-version adapter boundary. Marked FIXED_UNVERIFIED pending a passing Java/Android build on the exact current source SHA.
- The current branch's later Java run `52989843797` exposed a separate test-source DTO migration failure (ERR-011); do not treat that run as a pass.


### 2026-12-31 — ERR-011 test boundary corrected; CI validation pending

- Refreshed branch HEAD before the correction: `d4133937aa75f5f40cb4e99acd5be95b18b27cdc`.
- Reproduced the exact type mismatch by inspecting the current test and production signatures: the legacy adapter returns `JVersionList.Version`, while `VoidVersionDate.getOriginalReleaseDate` deliberately accepts only `VoidMinecraftVersion`.
- Preserved both contracts instead of widening the VOID-owned production API: the legacy-adapter test now asserts that the adapter loads the child ID and release timestamp; the separate VOID-owned test continues to exercise original-parent date resolution through `VoidVersionInfoResolver.loadVoid`.
- Regression-test source commit: `c26e0cda34a2e693ea290209e4d9cf364582626c`.
- The prior failing Java workflow `52989843797` was on SHA `ff4a5609ffd4776962213dccecf6c2d787939d33`, job `164069849624`; its `Run app unit tests` step failed. This is historical evidence, not validation of the correction.
- Status remains FIXED_UNVERIFIED until a fresh Java workflow passes on the correction SHA. Android build and runtime gates remain separate.


### 2026-12-31 — Current-source forensic recheck and CI history sample

- Refreshed official branch HEAD after the ERR-011 correction/documentation batch: `a28356b2f92fe0550f34cacb7bea32533b0d6ca9`.
- Reviewed the complete 556-line Agent 10 master prompt and confirmed its 16-section acceptance contract.
- Reviewed the current renderer path. `VoidGLESRenderSpec.LTWRenderSpec.compatibleDevice()` now calls `VoidRuntimeEnvironment.getDetectedOpenGlesVersion()`; `VoidRuntimeEnvironment` delegates to VOID-owned `VoidGpuInfo`, and the inspected path no longer calls `JREUtils.getDetectedVersion()`. Current `JREUtils` static initialization loads `voidruntime` and `voidawt`, not the historical `mojoawt`. This is source evidence of migration, not device validation; ERR-001/002 remain FIXED_UNVERIFIED until Android 15 navigation and native packaging are tested.
- Current CMake declares `voidawt` as a shared target. APK ABI inventory, ELF/load verification and actual renderer menu interaction remain unverified.
- Sampled the newest 100 Actions runs on `void-launcher`: Java unit tests 71 (14 failure, 56 cancelled, 1 nonterminal); Android 26 (2 failure, 24 cancelled); Mesa integration candidate 3 (3 failure). This sample confirms substantial CI churn, but is not a complete all-history audit. Failures and cancellations are kept separate.
- Retrieved the causal log for run `52989843797`: job `164069849624`, step `Run app unit tests`, test compilation failed exactly at `VoidVersionDateTest.java:38` with `Version cannot be converted to VoidMinecraftVersion`. The corrected source commit is `c26e0cda34a2e693ea290209e4d9cf364582626c`.
- Java validation run `53030794355` was observed in progress on the correction source SHA at the latest poll; no pass is claimed until it completes and its JUnit artifact is inspected.


### 2026-12-31 — Java suite evidence verified from uploaded JUnit artifact

- Official branch HEAD refreshed: `1bcea6937fa67f4d10a0f16dff098c899a29309b`. The tested source commit `c26e0cda34a2e693ea290209e4d9cf364582626c` is the source SHA recorded by workflow run `53030794355`; subsequent branch changes in this checkpoint are documentation-only commits.
- Run `53030794355` completed with conclusion `success`; job `164206434008` completed every step, including `Run app unit tests` and `Upload Java unit-test reports`.
- Downloaded and inspected artifact `18357395555` (`void-java-unit-test-reports.zip`, SHA-256 `7e33a720f4d9b24da1ca9cadbec8fcfd72ef8151884cfa83a5dd9850c2c8ab3f`): 69 JUnit suites, 331 tests, 0 failures, 0 errors, 0 skipped.
- The artifact explicitly confirms all three `VoidMinecraftCompatibilityTest` cases pass and all three `VoidVersionDateTest` cases pass, including `legacyAdapterLoadsInheritedVersionMetadata` and `resolvesOriginalReleaseDateFromVoidOwnedVersionModel`.
- ERR-004 and ERR-011 are therefore closed for the JVM unit-test scope. This does not imply Android framework/device behavior is validated.
- ERR-005 and ERR-006 remain FIXED_UNVERIFIED: the Java workflow compiles the full-debug main Java source, but an integrated Android APK build on the corrected current source state is still required by their closure criteria.
- Android, Mesa candidate and native provider workflows have not been run on this docs-only HEAD. No APK, native ABI, emulator UI, Minecraft launch or physical-device pass is claimed.


### ERR-012 — APK JNI symbol audit omitted active VOID runtime bridge exports

- Severity: P1 validation coverage gap
- Status: FIXED_UNVERIFIED
- Evidence: source audit of `.github/workflows/android.yml` against `VoidRuntimeBridge.java`, `JREUtils.java`, `void_runtime_environment_jni.c` and `utils.c`.
- The APK audit already checked most `VoidRuntimeBridge` JNI exports in `libvoidruntime.so`, but omitted the active `updateLdLibraryPath(String)` JNI entry point. It also omitted the three legacy `JREUtils` native compatibility symbols (`chdir`, `setLdLibraryPath`, `setLibraryOverrides`) that are intentionally implemented in `utils.c` and linked into `libvoidruntime.so`.
- Updated the Android workflow's `required_jni` ELF export list to include all four omitted exports. This makes the APK symbol check fail early if a future link/packaging change drops them.
- Workflow change commit: `f8b1dd63ff2aa9f0428f39b9d0c71098228f594f`.
- Closure: integrated Android workflow reaches APK validation and confirms all four exports for every supported ABI; do not close from source inspection alone.


### ERR-013 — Inherited game arguments are discarded when the parent has no game-argument array

- Severity: P1 for affected mod-loader/version profiles; scope not yet measured.
- Status: FIXED — VOID resolver unit-test scope; installed Forge/Fabric profile and actual game-launch validation remain open.
- Affected source: `app_void/src/main/java/git/artdeell/voidlauncher/version/VoidVersionInfoResolver.java`, method `mergeGameArguments(parent, custom)`.
- Root cause: the method returned early when the parent had no structured `arguments.game` array, silently dropping a child's structured game arguments.
- Correction: initialize only the missing parent arguments container/game array, copy child game arguments safely, and preserve inherited JVM arguments without changing their merge semantics.
- Regression coverage: parent without an arguments object, parent with JVM-only structured arguments, and child without structured game arguments.
- Evidence: Java workflow run `53086943400` passed on correction SHA `9c43f34dd6d88e13242f1ce51bd7d888362580ef`; inspected JUnit artifact `18380836797` reported 69 suites, 334 tests, 0 failures, 0 errors and 0 skipped. All 11 resolver tests passed.
- Remaining validation: installed Fabric/Forge metadata fixtures and actual Minecraft Play launch on Android.

### ERR-014 — Stale NoBlocklist Java-agent invocation after component removal

- Severity: P1, conditional on the legacy preference being enabled.
- Status: FIXED_UNVERIFIED — stale JVM argument and misleading preference UI removed; integrated build and game launch validation pending.
- Confirmed source evidence before correction: `VoidGameRunner` called `addNoBlocklistArgs(javaArgList)`, which appended `-javaagent:<dataDirectory>/noblocklist/NoBlocklist-1.0-SNAPSHOT-all.jar` when `PREF_DISABLE_BLOCKLIST` was true.
- Confirmed preference default: `VoidLauncherPreferences.loadPreferences()` reads `DEFAULT_PREF.getBoolean("disableServerBlocklist", true)`; therefore a fresh/default preference state enabled the stale path.
- Dependency evidence: current `.gitmodules` has no NoBlocklist submodule, `settings.gradle` has no NoBlocklist project, and `app_void/build.gradle` has no NoBlocklist packaging declaration. The component was intentionally removed to restore Minecraft's normal server blocklist behavior.
- Correction commit: `ce0cd0d871cfd0a7fa4fd87b72cf57fdf97036e2`. Removed the call and helper from `VoidGameRunner`; retained `addAuthlibInjectorArgs` unchanged and documented that the normal Minecraft server blocklist remains enabled.
- Removed the obsolete `disableServerBlocklist` switch from the Misc preferences screen, its unused `PREF_DISABLE_BLOCKLIST` runtime field/load, and its now-unreferenced English strings. The feature no longer exists in the launcher, and Minecraft's normal server blocklist remains enabled.
- Existing persisted preference values are intentionally left untouched (ignored) to avoid rewriting user settings; no active code reads the key.
- Agent 4 also reported a stale asset-extraction reference, while Agent 5 previously recorded removal of an asset-unpack call. The exact current asset-manager source and both APK variants still require a fresh audit; do not assume that part is closed.
- Closure: Java compilation/tests and integrated Android build must pass on the exact cleanup commit; inspect both APK variants for NoBlocklist artifacts/references; launch and verify normal Minecraft JVM bootstrap.
- No device/runtime failure or successful game launch is claimed from this source correction alone.



### 2027-01-01 — ERR-013 source correction and regression coverage added

- Updated `VoidVersionInfoResolver.mergeGameArguments()` so a child profile's structured `arguments.game` is retained when the inherited parent has no `arguments` object or has no `arguments.game` array.
- The correction initializes only the missing arguments container/child game array and preserves any existing parent `arguments.jvm` values. It does not merge or rewrite JVM arguments.
- Added regression coverage for a legacy `minecraftArguments` parent, a parent with JVM-only structured arguments, and a child with no structured game array.
- Status: FIXED_UNVERIFIED. The tests and current branch Java workflow must pass on the exact correction commit before closure; installed Forge/Fabric metadata and actual Play launch remain separate validation gates.


### 2027-01-01 — ERR-001/002 renderer-crash follow-up and native AWT APK gate

- Inspected the current JREUtils compatibility class: its static loader now requests libvoidruntime.so and libvoidawt.so; the historical libmojoawt.so name is absent from the current Java source.
- Downloaded and inspected Android workflow artifact 18362509352 from run 53044048463, built from source SHA ce0cd0d871cfd0a7fa4fd87b72cf57fdf97036e2. The full APK contains libvoidawt.so for arm64-v8a, armeabi-v7a, x86 and x86_64, and contains no libmojoawt.so. ELF inspection confirmed the SONAME is libvoidawt.so and the library depends only on Android system libraries.
- The same Android workflow passed utility tests, both APK builds, manifest/signature/alignment validation and the JNI export audit. Its Android 15 emulator step did not execute: the emulator runner timed out waiting for the x86_64 AVD to boot and ADB reported that emulator-5554 was unavailable. This is infrastructure failure evidence, not an application crash or a UI pass.
- Added a permanent APK audit gate to verify libvoidawt.so ELF architecture and SONAME for every supported ABI, reject a dependency on libmojoawt.so, and reject packaging of the obsolete library.
- ERR-001/002 remain FIXED_UNVERIFIED until Android 15 renderer-menu/navigation interaction and the physical RMX3834 validation are completed. Static APK evidence alone does not close runtime defects.


### 2027-01-01 — ERR-013 resolver regression suite passed

- Java workflow run 53086943400 passed on exact correction SHA 9c43f34dd6d88e13242f1ce51bd7d888362580ef.
- Downloaded and parsed JUnit artifact 18380836797: 69 suites, 334 tests, 0 failures, 0 errors, 0 skipped.
- All 11 VoidVersionInfoResolverTest cases passed, including the three new regressions for missing parent arguments, JVM-only parent arguments and child profiles without structured game arguments.
- Status: FIXED for the VOID metadata resolver/unit-test scope. End-to-end installed Fabric/Forge profile resolution and actual Minecraft Play launch remain pending separate Android/runtime validation.


### 2027-01-01 — ERR-014 obsolete preference cleanup

- Removed the dead `disableServerBlocklist` switch from `pref_misc.xml`, its unused `PREF_DISABLE_BLOCKLIST` field and preference load, and the now-unreferenced English resources.
- Kept the legacy persisted SharedPreferences key untouched; no current source path reads it, avoiding unnecessary mutation of existing user settings.
- Minecraft's normal server blocklist remains enabled. Java and Android validation are required before closing the issue.


### 2027-01-01 — ERR-001/002 AWT load isolation

- Removed the eager `System.loadLibrary("voidawt")` from the deprecated `JREUtils` compatibility bridge. Its remaining JNI methods are implemented by `libvoidruntime.so`; AWT is not required for renderer discovery or ordinary runtime helper calls.
- `VoidJvmController` remains the explicit owner of AWT loading immediately before JVM startup, after the selected runtime and launch configuration have been prepared.
- This prevents unrelated UI/renderer code that initializes `JREUtils` from failing solely because AWT cannot be loaded before the game JVM is needed. It does not mask AWT failure during actual JVM startup.
- Validation: pending Java/Android CI on the source commit and Android 15/device launch. ERR-001/002 remain FIXED_UNVERIFIED until renderer navigation and actual JVM launch are verified.


### 2027-01-01 — JREUtils AWT initialization correction

- Updated the ERR-001/002 source record: `JREUtils` no longer loads `libvoidawt.so` in its static initializer. `VoidJvmController` remains the explicit AWT loader at JVM startup.
- This supersedes the earlier source note that JREUtils requested both native libraries. The earlier APK inventory/ELF checks remain valid for their recorded artifact SHA only.
- The current branch still requires a successful integrated Android build and real Android 15 renderer navigation/JVM startup before closure.

### ERR-015 — Long delay between Play and first Minecraft frame

- Severity: P1
- Status: INVESTIGATING
- User report: the launcher takes a long time after pressing Play before the Minecraft window appears. No device-side timing trace or reproducible baseline has yet been supplied, so the dominant delay is not established.
- Initial source finding: custom authlib-injector accounts performed a bounded HTTPS HEAD availability probe synchronously at the very start of `VoidGameRunner.launchGame()`. The probe can incur DNS/connect/read latency before local game preparation begins.
- Source correction (commit `2fe52e4502d7d3f4cb3d1f4b3cef9d63551203c6`): the optional auth probe runs on a daemon worker while local preparation proceeds, but the Play path now waits at most 2 seconds for the result. If the endpoint is unavailable or the probe exceeds that deadline (including a potentially slow DNS lookup), launch continues with the existing local-account fallback and posts the warning on the UI thread. A late/cancelled probe no longer owns UI notification. Unexpected task failures still propagate; interrupted launch threads retain their interrupt status. This removes an unbounded optional network wait from the critical path; it is not yet a measured end-to-end speedup.
- Startup diagnostics added under `VOID-BOOT-TIME`: version metadata duration, remaining auth-preflight wait, renderer preparation duration, total launch preparation duration, and Activity-creation-to-first-successful-game-frame duration.
- Relevant source commits: `53269ea79ccf23ce5ee6c683526b35a78e1c7aaa`, `3fea017847705004c7cd26dab9dae8469f53933a`, `6b9319b607a98f7356d6fad83c28b5e3da4653e3`.
- Required investigation: collect logs from repeated cold and warm launches on the RMX3834; separate pre-Activity download/classpath work from Activity/surface startup, renderer setup, JVM initialization and first EGL presentation. Compare median and tail latency without changing Minecraft graphics settings.
- Closure: demonstrate repeatable improvement against a measured baseline, preserve online/offline auth behavior, and verify that the exact integrated APK reaches a playable Minecraft window without startup regressions. Do not claim a speedup from source inspection alone.



### 2027-01-01 — ERR-002 renderer discovery isolation

- Re-audited `VoidRendererCache.getCompatibleRenderers()` after the reported renderer-menu crash. The previous implementation relied on a Java `assert` for a registered backend and then dereferenced the result; Android release builds commonly disable assertions, so a missing renderer registration could become a null dereference while opening the instance editor.
- Updated renderer discovery to skip and log unregistered optional backend IDs. Each backend compatibility probe is now isolated from `RuntimeException` and `LinkageError`, so a broken optional renderer cannot close the entire instance/settings UI while other renderers remain available.
- Source commit: `51294d169fa32b12b4d96a9bf6849309437f20af`.
- Added the renderer package to the Android integrated-build workflow path filters so this change receives APK-level validation.
- Status: FIXED_UNVERIFIED pending current Java and integrated APK workflows, plus Android 15 navigation and physical-device checks. This is a defensive correction; it does not establish that every reported navigation crash shares this cause.


### ERR-015 — GL4ES/Sodium compatibility check reads version metadata from the instance directory

- Severity: P1 for isolated instance layouts using the affected renderer/mod combination.
- Status: FIXED_UNVERIFIED — source correction is on the current branch; integrated Android build and real Play launch remain required.
- Root cause: `VoidGameRunner` passed `instance.getGameDirectory()` to `isCompatContext()`. That helper resolves original Minecraft release metadata through `VoidVersionDate` and `VoidVersionInfoResolver`, which read from the launcher's global `.minecraft/versions` directory. An isolated instance directory is a different storage root and may not contain version JSON files.
- Correction: pass the global `minecraftDirectory` to the compatibility date check, matching the other version-metadata lookups in the launch path.
- Source commit: `bbea1730dbbc98dcd13c2f78fddc62ec3665927a`.
- Validation: Java unit workflow passed on the source SHA; the integrated candidate APK build also completed successfully on that SHA. The later full Android workflow was superseded before emulator/device launch validation. Verify the latest candidate and test an isolated instance with GL4ES/Sodium before closure.

### ERR-016 — Optional first-frame callback could abort Minecraft before JVM startup

- Severity: P1 because a UI-only callback failure could prevent the game Activity from launching.
- Status: FIXED_UNVERIFIED — fail-open behavior and regression policy are on the current branch; physical Minecraft first-frame behavior remains unverified.
- Root cause: `VoidGameActivity.onCreate()` treated a non-positive generation from `VoidRuntimeBridge.beginGameSession()` as fatal, called `finish()`, and returned. The first-frame callback exists only to dismiss the dynamic loading overlay; it is not required by Minecraft or the JVM bootstrap.
- Correction: callback registration failure now disables only the optional loading overlay and continues game initialization. An unresolved first-frame JNI method is also handled as an unavailable overlay callback.
- Source commits: `bbea1730dbbc98dcd13c2f78fddc62ec3665927a`, `da13d4ac0fdd0161287b107f2dfb8d2aa4730e6c`.
- Regression coverage: `VoidLoadingScreenPolicyTest` verifies that callback absence disables the overlay rather than creating a launch prerequisite.
- Remaining validation: run on Android 15 and confirm the Activity reaches JVM bootstrap with callback available and unavailable.

### 2027-01-01 — Play-path latency and timing instrumentation

- Added `VoidAuthInjectorPolicy` as a VOID-owned decision contract. A completed negative injector probe may select the local fallback; a timeout no longer silently downgrades the configured account provider.
- Reduced the remaining blocking wait for the optional auth probe from 2,000 ms to 500 ms. The probe still overlaps local launch preparation.
- Added monotonic timing logs for Play request → download completion → game Activity creation → surface ready → first Minecraft frame. These measurements are intended to identify the actual slow stage on the user's device rather than claim an unmeasured FPS or launch-time gain.
- Java unit workflow for the policy and launch batch is pending on the latest source SHA. No physical-device launch-time measurement is claimed.
- Native-library extraction CRC verification was deliberately retained; a same-size cache shortcut was rejected because it could reuse stale native contents after an archive update.


### 2027-01-02 — Android CI evidence boundary (#1433)

- Workflow [#1433](https://github.com/blessedb0/VoidLauncher/actions/runs/53221222128) completed with `success` on source SHA `f375aa7349a63cdc9dfc03e7d921fa80a906c1bb` (not the current documentation-only branch HEAD).
- Confirmed gates in that run: pinned LTW AAR build/verification, VOID Mesa catalog smoke test, Java unit tests, full and no-runtime APK builds, APK manifest/version/signature/Mesa payload checks, Android 15 install/upgrade check, launcher process/activity capture, and debug loading-preview capture.
- The emulator script verifies `VoidLauncherActivity` is resumed and checks the debug-only `VoidLoadingPreviewActivity`; it does **not** press Play, initialize the embedded JVM, launch a Minecraft instance, or observe Minecraft's first rendered frame. Therefore this run is an integrated build + launcher/preview smoke pass, not a Minecraft launch pass. Keep ERR-001/002/003/015/016 at their existing validation status until the actual launch path is exercised.
- Artifact `void-android-emulator-evidence` was uploaded (artifact ID `18435045872`) with the run's emulator logs, activity dumps and screenshots.
- Workflow [#1434](https://github.com/blessedb0/VoidLauncher/actions/runs/53222163561) targets source SHA `5375c0a809ce560d7379667dd2fa90abd90e4759`; its last observed state was `in_progress` during this audit. Recheck the run before treating its result as final.
- Source audit confirms the deprecated `JREUtils` bridge now loads only `voidruntime`; explicit JVM startup loads `voidruntime`, `mojort`, and `voidawt` in `VoidJvmController`. The legacy `mojort` dependency remains intentional/unresolved pending native symbol and call-site mapping; do not remove it based on package names alone.


### ERR-017 — Legacy JREUtils native entry points depended on historical JNI ownership

- Severity: P1 for launcher UI stability when the legacy helper class is initialized; P2 for independence.
- Status: FIXED_UNVERIFIED — Java adapter migration and regression tests are committed; Android APK/runtime validation is still required.
- Root cause: the deprecated `git.artdeell.mojo.utils.JREUtils` class still exposed JNI-native methods for working-directory changes, linker-path updates and native-library overrides. Its compatibility boundary retained the old native ownership model, making it possible for ordinary UI/renderer discovery to initialize native runtime code unnecessarily.
- Correction: removed the three JNI-native declarations and replaced them with Java delegates to `VoidRuntimeBridge.changeWorkingDirectory()`, `updateLdLibraryPath()` and `setLibraryOverrides()`. The adapter no longer has a static native-library load block. Native operations are initialized only when a delegate is actually invoked.
- Regression coverage: `JREUtilsCompatibilityAdapterTest` checks that the legacy class initializes without eager native loading and that the compatibility methods are not JNI-native declarations.
- Commits: `994d52cbbfb26e50bab17ef11ff202dc209648dc` and `7c8c4f4b593e00a0557441d40f36e987b9672465`.
- Java unit-test step passed on the test commit SHA; workflow finalization/report upload was still running at the last check. No Android build or Minecraft launch validation is claimed for this change.
- Important distinction: this removes the legacy JREUtils JNI ownership path; it does not remove `mojort` from the JVM bootstrap. `mojort` remains required until its JNI symbols, hooks and call sites have VOID-owned replacements.


### 2027-01-02 — Android workflow #1434 false-negative UI selector audit

- Workflow [#1434](https://github.com/blessedb0/VoidLauncher/actions/runs/53222163561) completed with failure after APK build, packaging, installation and upgrade checks succeeded.
- Artifact `void-android-emulator-evidence` (ID `18436025037`) confirms the launcher process remained alive and `VoidLauncherActivity` was resumed. The captured launcher hierarchy contained `account_spinner`, `void_nav_home`, and the local-account authentication button, but did not expose the obsolete `void_wordmark` or `play_button` resource IDs. The UI was on its legitimate account-authentication gate, not the expected post-auth Play screen.
- The debug loading preview also reached `VoidLoadingPreviewActivity`, displayed `VOID_LOADING_QA_READY`, `Preparing environment`, and `INITIALIZING JAVA RUNTIME`, and produced a valid 1920x1080 screenshot. The shell gate failed because it required stale launcher IDs, not because the launcher process crashed.
- Correction in commit `927c044bf836349342e67a2cc346300b339644a6`: smoke test now checks stable navigation/account identifiers and accepts either the Play control or the local-account authentication control. The workflow path filter now includes the legacy `JREUtils.java` adapter, and APK symbol validation no longer requires the three JNI exports removed by the VOID adapter migration.
- Re-run the integrated Android workflow on the new HEAD. This workflow correction is not itself a Minecraft launch test; Play/JVM/renderer/first-frame validation remains outstanding.


### ERR-018 — Embedded JVM failures lost their original Java exception

- Severity: P1 — a failure during embedded JRE startup or Minecraft main-class invocation could close the game session with only a generic launch message.
- Status: FIXED_UNVERIFIED — native exception transfer and launch-contract changes are on the current branch; exact-SHA Java, native/Android build and runtime validation are required before closure.
- Source finding: jre_launcher.c previously called ExceptionDescribe() and ExceptionClear() inside the embedded JRE, then returned only a generic failure to Android ART. The outer launcher therefore could not reliably present or persist the embedded JVM's actual exception stack.
- Correction batch on commit 171c3e0dd1d863e5b6637f0d1998507b4fba7ad8: capture the embedded Throwable stack into a bounded native buffer, transfer it into a host-side VoidRuntimeLoadException, and add explicit logs around VM creation, classloader-hook installation, main-class lookup/invocation and VM shutdown. Also validate runtime selection, non-empty classpath entries, and Minecraft main-class metadata before native entry; reject missing/unreadable libjvm.so and classpath archives.
- Follow-up correction: the first exact-SHA Java workflow 53233213127 exposed a Java syntax error in the native-bootstrap catch block at VoidGameRunner.java:544; this was fixed with the lambda operator correction. The follow-up also makes both bootstrap error handlers resilient to failures in the optional diagnostic logger and reports the actual JNI_CreateJavaVM result code instead of a stale generic message.
- Regression coverage: VoidJvmLaunchContractTest covers valid request, missing runtime, empty classpath, null/blank entries and missing main class.
- Closure requirements: Java unit tests and integrated Android/Mesa builds must pass on the same current SHA; then launch a real instance on Android 15 and capture the original failure, if any, or evidence of the first successful Minecraft frame. The current user-reported black-screen/process-close symptom is not yet proven to share this exact root cause.


### ERR-019 — Embedded Minecraft main returned before the first rendered frame

- Severity: P0/P1 — matches the reported black-screen-then-process-close symptom as a plausible direct mechanism; the user's physical-device trace is still required to confirm it.
- Status: FIXED_UNVERIFIED — launch-return guard and thread-visible first-frame signal added; exact-SHA CI and Android 15 runtime validation remain required.
- Source finding: VoidGameRunner treated every normal return from VoidJvmController.startJvm() as a completed game session and immediately restarted the launcher/terminated the process. It did not check whether GLFW had successfully presented a first frame. A Minecraft main method that exits during early startup could therefore be mistaken for a normal game exit.
- Correction: the first-frame callback now publishes its state synchronously on the native/render callback thread using a volatile field before scheduling UI work. When first-frame tracking is available and the embedded JVM returns without that signal, VOID keeps the process alive, dismisses the loading overlay as a failure, and presents a diagnostic instead of terminating the app. If tracking was unavailable, legacy behavior is preserved to avoid false failures on unsupported backends.
- Regression coverage: VoidJvmReturnPolicyTest covers early return, normal return after first frame, and unavailable callback tracking.
- Closure: exact-SHA Java and Android/Mesa builds pass; Android 15 device test confirms early JVM return keeps VOID alive and shows the diagnostic; successful Minecraft launch confirms first-frame callback is observed before normal process lifecycle handling.


### 2027-01-02 — ERR-019 exact-HEAD CI evidence reconciliation

- Tested source SHA: `73df18e8bc0f43aa64f2efb4beb9e1447b864339` (the source parent of the QA documentation-only follow-up).
- Android workflow #1462 passed: Java unit tests, full/no-runtime APK builds, APK manifest/signature/Mesa payload checks, Android 15 emulator install/upgrade and launcher/preview evidence capture.
- Mesa integration workflow #921 passed: Java tests, Mesa-candidate launcher APK build and AAR audit.
- Native provider workflow #256 passed: EGL swap instrumentation, first-present callback idempotency/session delivery, GLFW/SDL provider patch checks and MojoExec namespace validation.
- These are exact-SHA CI/build/host-test results. The Android emulator job did not press Play, start the embedded JVM or observe Minecraft's first frame. No physical RMX3834 test is available in this run. Therefore ERR-019 remains `FIXED_UNVERIFIED` pending actual Android 15 Minecraft launch and first-frame evidence.


### 2027-01-02 — ERR-019 untracked-backend early-return fallback

- New source commits: `dff096e` (regression cases), `d4c6692` (policy), `e488dce` (runner integration).
- Analysis found a remaining hole in the original ERR-019 guard: when `beginGameSession()` could not register native first-frame tracking, `shouldReportEarlyReturn()` returned false for every JVM return. The runner then treated an immediate startup exit as a normal game end and restarted/terminated the process.
- Correction: preserve the actual first-frame signal as the source of truth whenever tracking is available. When tracking is unavailable, classify a JVM return within a bounded 15-second startup window as an early launch failure, keep the game process alive and show the existing diagnostic. Longer untracked sessions retain normal return behavior. No native library or renderer file was removed.
- Regression tests added for immediate untracked return, long untracked session, tracked return with/without first frame, and invalid negative elapsed time.
- CI for the final source SHA `e488dcef4d20a4e951b6bf8140e21d17b0201f9c` is running; no result is claimed yet. This change cannot intercept a native fatal signal or Android force-kill; those require separate crash evidence. Physical Android 15 Minecraft launch remains unverified.

 
### 2027-01-02 — ERR-019 exact source SHA CI recheck

- The branch head before this batch was `85a01c2b6d4cc926f47ce3a55ab9847472063732`; the guarded launch-return source is in its parent `e488dcef4d20a4e951b6bf8140e21d17b0201f9c`.
- GitHub Actions run `53262241929` (Java Unit Tests), `53262241869` (Mesa integration candidate) and `53262241946` (Android integrated workflow) all completed with `success` on source SHA `e488dcef4d20a4e951b6bf8140e21d17b0201f9c`.
- Android job `164947975246` passed Java tests, full and no-runtime APK builds, manifest/signature/Mesa payload checks, Android 15 install/upgrade and launcher/preview evidence capture.
- The Android job did not press Play, create a Minecraft JVM, or observe the Minecraft first frame. No physical RMX3834 launch result exists. ERR-019 therefore remains `FIXED_UNVERIFIED`.

### ERR-020 — JRE log capture clears the shared Android Logcat buffers

- Severity: P2 — diagnostic integrity defect; clearing Logcat can destroy unrelated system/app evidence immediately before Minecraft startup.
- Status: FIXED_UNVERIFIED — source correction and regression test are in this commit; Android 15 runtime verification of the `logcat -T` command remains required.
- Confirmed source at parent SHA `85a01c2b6d4cc926f47ce3a55ab9847472063732`: `VoidRuntimeEnvironment.redirectAndPrintJreLog()` launched `logcat -c` before starting its filtered live reader. This cleared the global Android log buffers, not merely VOID's messages.
- Correction: construct the capture command with `logcat -T 1`, which tails from the most recent record without the dump-only behavior of `-t`; remove the `logcat -c` helper process entirely. Preserve the existing tag filters and add the new VOID exit/service diagnostic tags.
- Regression test: `VoidRuntimeEnvironmentTest.jreLogCaptureTailsExistingLogsWithoutClearingGlobalBuffers` asserts that the command starts with `-T 1`, excludes `-c` and `-d`, and includes the relevant VOID diagnostic tags.
- Platform basis: AOSP logcat help explicitly documents `-T <count>` as not implying dump mode; see https://android.googlesource.com/platform/system/core/+/refs/heads/android11-platform-release/logcat/logcat.cpp.
- Closure: run the exact-SHA Java and Android workflows; on Android 15 confirm logcat capture starts, preserves pre-existing records, continues streaming, and records a test marker without clearing other log buffers.

### ERR-021 — Native JVM exit fallback had no explicit reason in Logcat

- Severity: P1 diagnostic gap because a JVM exit/abort callback failure or missing JNI callback state could lead directly to process termination without an explicit VOID reason.
- Status: FIXED_UNVERIFIED — native and Java exit-path diagnostics are added; exact-SHA native/Android CI plus Android 15 launch/exit evidence are pending.
- Confirmed source at parent SHA `85a01c2b6d4cc926f47ce3a55ab9847472063732`: `abort_wait.c::callExit()` used `_exit(code)` when callback state or thread attachment was unavailable, and after invoking the Java callback as a fallback, without a dedicated VOID Logcat diagnostic. `nativeSetupExit()` also returned silently for several registration failures.
- Correction: emit `VOID-EXIT` records for callback registration success/failure, exit code/signal state, callback dispatch/exception, attachment failure and native fallback. Add Java callback dispatch logs, first-Minecraft-frame event logging, and `VOID-GAME-SERVICE` records before explicit/service task-removal process termination. Preserve the existing process-exit behavior and all native signal-handler behavior.
- Important limitation: this is observability, not a demonstrated fix for the user's black-screen close. No evidence yet proves that `vm_exit`, `vm_abort`, or `onTaskRemoved()` caused that report.
- Closure: compile the native library on all supported ABIs; inspect Android 15 Logcat for the full sequence from callback registration through JVM exit or first frame; reproduce the user's Play flow on the physical RMX3834.


- Additional correlation detail: use the `threadtime` logcat format and include `VOID-BOOT-TIME`, `VoidGameActivity`, `VoidGameRunner`, `VoidJvmController`, `VoidRuntimeEnvironment`, `VoidExitActivity` and `jre_launcher.c` tags, alongside `VOID-BOOT`, `VOID-EXIT` and `VOID-GAME-SERVICE`. This keeps PID/TID and timestamp data when correlating the `:launcher` and `:game` processes.

### ERR-022 — JVM launch proceeds without a registered native exit callback or exit worker

- Severity: P1 — the embedded JVM could be started without the native path required to deliver VM exit/abort back to VOID; a later exit could fall directly to `_exit()`.
- Status: FIXED_UNVERIFIED — Java/JNI contract and native startup guards are updated; exact-SHA Java and Android/NDK workflows plus device validation remain pending.
- Confirmed source at parent SHA `b3a99ce7c2ba2b215038f3642c4e0c83a1d30917`:
  - `VoidGameRunner` called `VoidJvmController.nativeSetupExit(Context)` but ignored the result because the JNI API returned `void`.
  - `nativeSetupExit()` could fail at GetJavaVM, FindClass, GetStaticMethodID or NewGlobalRef and return silently. The game runner would nevertheless start the embedded JVM.
  - `setup_abort_wait()` returned `void`; if `pthread_create()` failed, it logged but allowed JVM initialization to continue. A subsequent `vm_exit`/ `vm_abort` calls `abort_call()`, which uses `_exit(code)` when the helper worker was not started.
- Correction:
  - Change `nativeSetupExit` to return JNI boolean success. The runner refuses JVM startup and displays a `VoidRuntimeLoadException` if callback registration fails.
  - Change `setup_abort_wait()` to return a boolean, serialize worker initialization, and make `nativeLoadJVM` abort setup cleanly before installing signal handlers or creating the JVM when the exit worker cannot start.
  - Preserve the existing `_exit()` fallback for failures after a valid JVM has started; preserve ART/Linux signal-handler behavior.
- Regression coverage: `VoidJvmLaunchContractTest.nativeExitCallbackRegistrationReportsAvailabilityToJava` checks that the Java declaration exposes a boolean JNI contract. Exact native compilation/ABI checks are still required.
- Important limitation: this closes an observed startup contract hole, but does not prove it caused the user's black-screen report. It does not intercept arbitrary native fatal signals or Android force-kills.
- Closure: exact-SHA Java suite, Android full/no-runtime NDK builds and all ABI packaging gates must pass; on Android 15 verify successful callback/worker registration and check that registration failures are surfaced before JVM creation; then test Play and first-frame behavior on the physical RMX3834.


### ERR-023 — Game handoff discards the launcher task recovery entry

- Severity: P1 — a game-process exit immediately after handoff can leave the user at the Android home screen instead of recovering the VOID launcher.
- Status: FIXED_UNVERIFIED — source change is committed; ActivityTaskManager recreation behavior and the normal/abnormal exit paths require Android 15 emulator and physical-device validation.
- Confirmed source at parent SHA `0de15c3a7901427440129539415db98e0ebfb66b`:
  - The app process for the launcher is `:launcher`; `VoidGameActivity` and `VoidGameService` run in a separate `:game` process.
  - `VoidContextAwareDoneListener.executeWithActivity()` started `VoidGameActivity`, immediately called `activity.finish()` on the launcher Activity, then killed the launcher process.
  - If the game process closes before a successful native exit callback, the task has no launcher Activity entry left to recreate; the observed user-facing effect can be the entire app disappearing even though the underlying game-process failure has a separate cause.
- Correction: retain the launcher Activity record in the task while still terminating the `:launcher` process to release its process memory. Add handoff diagnostics. Normal JVM exit continues to use `VoidExitActivity` with `NEW_TASK | CLEAR_TASK` so it starts a clean launcher task.
- This repairs a recovery-path defect; it does not identify why the Minecraft process is terminating. It does not suppress native crashes or change renderer/runtime settings.
- Closure: Android 15 validation must cover successful Minecraft startup, forced game-process termination immediately after handoff (launcher task reappears), normal Java exit (clean launcher task), fatal JVM exit dialog, app background/foreground, and relaunch after task removal. Then repeat on RMX3834.


### ERR-024 — Remaining native _exit() fallbacks lacked explicit reason logging

- Severity: P2 — diagnostic gap in the exact exit paths that can terminate the game process before Java UI recovery.
- Status: FIXED_UNVERIFIED — source logs added; native ABI/NDK build and Android 15 reproduction remain pending.
- Confirmed source at parent SHA 3ddf5acff4219187b09dd591c7ef48ca9a22a5bc: abort_call() still had direct _exit() fallbacks for reentrant JVM exit, missing exit worker, and futex wake failure; worker startup success was not explicitly logged.
- Correction: add VOID-EXIT Logcat events for worker startup, reentrant exit fallback, missing-worker fallback, and futex wake failure including the preserved errno. Exit codes and the existing fail-safe _exit() semantics remain unchanged.
- Closure: compile native library for every supported ABI and reproduce clean JVM exit, failed callback registration, and worker startup/wake failure on Android 15; inspect Logcat to verify every fallback produces its expected tag/message.

 
### Native JVM dependency load-stage diagnostics — 2027-01-02

`VoidJvmController` now logs each required native library immediately before and after loading it. If loading fails, it records the exact library name and original `LinkageError` in Android Logcat and attempts to persist the same diagnostic through `VoidLogger` without masking the original failure. This is observability only; it does not change load order or claim to repair the black-screen startup failure.
