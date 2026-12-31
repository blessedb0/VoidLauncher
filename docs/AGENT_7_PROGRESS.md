# Agent 7 — Android Core & Identity Independence

## 2026-12-30 — Initial repository audit and crash handoff hardening

### Starting state
- Repository: `blessedb0/VoidLauncher`.
- Working branch verified: `void-launcher`.
- Read the independence status/audit and Agent 2–5 progress records before editing.
- Agent 7 progress file did not exist at the start of this mission.

### Confirmed architecture
- The manifest registers `VoidApplication` and `VoidLauncherActivity`, but the application namespace remains `git.artdeell.mojo` and the application ID remains `git.artdeell.mjlaunch`.
- The manifest's default application process is `:launcher`; `VoidFatalErrorActivity` has no process override and therefore shares that process.
- `VoidApplication` already owns startup, repositories, storage initialization, locale, assets and fatal-error registration. It still bridges to legacy resource/build namespaces and other inherited contracts.
- Agent 2 has active storage/bootstrap and application ownership migrations; Agent 3 owns controls contracts; Agent 4 has documented QA findings; Agent 5 owns CI/execution integration. Shared Android files require coordination and exact-scope changes.
- Package/application ID migration remains deferred because it affects update identity, signing, authorities, generated resources and user data.

### Implemented — bounded crash report handoff
- Added `VoidCrashReportText` as a VOID-owned, pure-Java helper.
- Replaced transmission of the complete `Throwable` object through the fatal-error Intent with a bounded textual summary (maximum 1 KiB).
- The fatal-error Activity now reads the persisted crash report from disk with a 256 Ki-character cap and uses the summary as a safe fallback.
- Applied the same compact Intent contract to the startup-failure path in `VoidApplication`.
- Added JVM tests for UTF-8 loading, missing-file fallback, report-size bounds, exception summarization and oversized exception messages.
- Bounded exception summaries before concatenation, avoiding a second large allocation when an exception message is unusually long.
- The full stack trace remains in the crash report file; this change does not truncate the persisted report.

### Validation and evidence
- Repository/branch and source state were inspected through GitHub before editing.
- Source changes are committed on `void-launcher`.
- Unit tests have been added but have not yet been executed.
- No Android build, emulator launch, installation or physical-device test is claimed.
- The separate-process fatal-Activity issue identified in Agent 4 checkpoint 112 remains open; this change addresses Binder payload size only.

### Risks / next task
- Run `:app_void:testFullDebugUnitTest` and an integrated Android build through the existing workflow.
- Coordinate with Agent 2 before changing process topology. The fatal-error Activity currently shares `:launcher`; moving it requires process-aware `VoidApplication` initialization to prevent launcher-only startup work in the crash process.
- Continue the Android component/Intent inventory, then plan namespace/application-ID migration as a coordinated, data-preserving operation.


## 2026-12-30 — VOID base Activity locale and storage lifecycle

- Migrated `VoidBaseActivity` locale application from the legacy `LocaleUtils` entry point to the existing `VoidLocaleManager` implementation for both base-context attachment and Activity creation.
- Removed the base Activity's direct dependency on `Tools.checkStorageInteractive()`. Storage availability is now evaluated through `VoidStoragePaths.getGameStorageRoot()`; the existing `MissingStorageActivity` remains the compatibility UI target and is still registered by the manifest.
- Preserved existing window/insets and display-metrics behavior through `Tools`; these APIs are still active and were deliberately not rewritten in this change.
- No data format, storage path, permission behavior, navigation destination or visual behavior was intentionally changed.
- Static review confirms the compatibility Activity exists at `git.artdeell.mojo.MissingStorageActivity`. No build or runtime test has yet validated the migration.


## 2026-12-30 — ActivityResultLauncher lifecycle ownership

- Removed the `static` modifier from `VoidLauncherActivity.mRequestPermissionLauncher`.
- The launcher is registered by the Activity instance and only used by that instance's `askForPermission()` callback. Keeping it static retained an Activity-owned registration across recreation and could leak or route a permission result through a stale Activity.
- The launcher remains registered through `registerForActivityResult` in `onCreate`; no permission names, request flow or UI behavior changed.
- Static source inspection confirms there are no other references to the field outside its declaration, registration and instance method. Lifecycle instrumentation/device recreation has not yet been run.


## 2026-12-30 — Dedicated fatal-error process isolation

- Moved `VoidFatalErrorActivity` to the dedicated Android process `:crash` in the manifest.
- Made `VoidApplication.onCreate()` process-aware: the crash process now skips launcher repository/bootstrap initialization, runtime extraction and installation of a second default uncaught-exception handler. The normal launcher process retains the existing startup path.
- Added API 28+ process-name lookup with an ActivityManager fallback for Android 5.0–8.1; the fallback safely handles an unavailable process list.
- Kept the crash-report handoff file-based and same-UID; only the bounded path/status/summary cross the Intent boundary.
- The fatal dialog's restart action explicitly targets `VoidLauncherActivity`, which remains in the default `:launcher` process.
- This is a manifest/Application shared-boundary change. Agent 2's current branch changes were re-read before editing; the implementation does not modify storage paths, repositories, runtime extraction, renderer or signing configuration.
- Validation remains pending: no Android build, process-level instrumentation, emulator or physical-device launch has yet been confirmed for this commit.


## 2026-12-30 — Activity recreation and context ownership hardening

- `VoidProgressServiceKeeper` now stores the application context rather than the Activity context, preventing the process-wide progress-listener registry from extending an Activity's lifetime.
- `VoidContextExecutor` now supports conditional Activity unregistration. A delayed pause/destroy callback from an older Activity cannot clear a newer Activity's registration.
- Both context-executor fallback paths use compare-before-clear semantics.
- `VoidLauncherActivity.onResume()` now stops its post-resume work if the base Activity has already initiated a finish because game storage is unavailable.
- `VoidLauncherActivity.onPause()` and `onDestroy()` clear only their own context registration.
- Activity destruction now removes progress observers/listeners before calling the superclass and tolerates partial initialization where the progress view or service keeper was never created.
- No storage paths, permissions, account/instance formats, UI resources or game-launch contracts were changed.
- Static source review only; Android build, lifecycle instrumentation and device recreation remain unverified.


## 2026-12-30 — VOID-owned Android storage entry point

- Added `VoidStoragePermissionActivity` in the VOID storage UI package and moved the launcher MAIN/LAUNCHER manifest intent filter from legacy `TestStorageActivity` to this implementation.
- The VOID entry point owns Android 6–9 legacy storage permission requests, retry dialog state, recreation-safe permission-result registration, storage-root validation, preference initialization, component extraction and navigation to `VoidLauncherActivity`.
- Replaced the old `Tools.checkStorageRoot`, `LauncherPreferences.loadPreferences`, `AsyncAssetManager` and `LauncherActivity` call path with `VoidStoragePaths`, `VoidLauncherPreferences`, `VoidAssetManager` and `VoidLauncherActivity`.
- Retained `git.artdeell.mojo.TestStorageActivity` as a compatibility subclass and kept its exported explicit component registered without the launcher intent filter.
- Added `VoidMissingStorageActivity` as the VOID-owned storage-unavailable screen; `VoidBaseActivity` now opens it directly. The old `MissingStorageActivity` remains a compatibility subclass and stays registered for existing explicit callers.
- Preserved the legacy permission range (API 23–28), permission names, component extraction calls, storage-root policy, and existing resource layout. The new permission gate also persists in-flight/result-dialog state through Activity recreation.
- Static review only; integrated build, permission-flow instrumentation on API 21/23/28/29+, and physical-device tests have not yet been run.


## 2026-12-30 — Strict crash summary bounds

- Tightened the crash-summary and fallback truncation logic so the final string, including its ellipsis, never exceeds the documented 1,024-character cap.
- Updated the oversized-message unit assertion to enforce the exact cap.


## 2026-12-30 — VOID-owned Minecraft exit UI with JNI compatibility

- Added `VoidExitActivity` and registered it as the primary exit-dialog implementation.
- Retained `git.artdeell.mojo.ExitActivity` as an explicitly registered compatibility subclass and preserved its exact public static `showExitMessage(Context, int, boolean)` JNI entry point with keep annotations.
- Moved exit-code/signal presentation and restart navigation into VOID. The clean-exit path targets `VoidLauncherActivity` directly.
- Replaced the legacy monitor/notify handoff with `CountDownLatch`, including an inline path when invoked on the main looper to avoid posting to and blocking the same UI thread.
- Log sharing still delegates to the existing Tools compatibility API because its file-provider/authority contract remains shared with the legacy document provider.
- Native/JNI invocation, game-process shutdown and exit-dialog display have not been runtime-tested; preserve the legacy callback adapter until native integration validation passes.


## 2026-12-30 — VOID-owned deferred error presentation

- Added and registered `VoidShowErrorActivity` as the implementation for background/deferred error dialogs.
- Preserved the legacy `ShowErrorActivity.RemoteErrorTask` binary name and serializable payload contract so already-created notification intents and existing callers remain compatible.
- The legacy `ShowErrorActivity` is now a compatibility subclass. Its remote task routes new notification intents to the VOID Activity and recognizes either the new Activity or its legacy subclass when closing dialogs.
- Kept the existing notification channel/ID and Tools error-dialog renderer contract unchanged; those APIs remain compatibility dependencies for this migration.
- Static review only; pending-intent compatibility, notification tap flow and Android build have not yet been validated.

- Added a regression test proving fallback summaries, including the ellipsis, remain within 1,024 characters.


## 2026-12-30 — Pure Android process and permission policies

- Extracted crash-process name matching into pure-Java `VoidProcessIdentity`; `VoidApplication` retains API 28+ and legacy process-name discovery but delegates the identity decision to this class.
- Extracted API 23–28 storage permission gating into `VoidStoragePermissionPolicy`; the new VOID launcher storage Activity now uses the policy rather than embedding API boundary logic.
- Added JVM tests for release/debug process names, unrelated/missing process identities, API 21/22/23/28/29/36 permission boundaries and already-granted permissions.
- These tests are committed but their GitHub Actions result is still pending; no pass is claimed.

- Startup bootstrap failures now terminate the partially initialized launcher process after handing the report to the isolated `:crash` process. Choosing Restart therefore creates a fresh launcher process and reruns `VoidApplication.onCreate()` instead of reopening the Activity in a corrupted process.


## 2026-12-30 — Crash-report persistence truthfulness and fallback

- `VoidCrashReporter.CrashReport` now reports whether the atomic file write actually completed, separately from whether shared game storage permission was available.
- Fatal-error UI now says the report was saved only when `AtomicFile.finishWrite()` completed; internal app-data/cache fallback is correctly described as a saved report rather than a missing storage permission.
- Startup and uncaught-exception handoffs pass the actual persistence result.
- Crash path resolution is now guarded; if the preferred game/app-data path fails, the reporter attempts the app cache directory, and the fatal UI still receives a bounded summary if all file paths fail.

- Hardened crash-summary generation against a Throwable subclass whose `getMessage()` throws, and guarded crash-report file checks/reads against storage `SecurityException`; added a regression test for the unusual Throwable contract.


## 2026-12-30 — VOID-owned Storage Access Framework provider

- Added `VoidFolderProvider` as the registered manifest provider and retained the legacy `git.artdeell.mojo.utils.scoped.FolderProvider` class as a source-compatible subclass.
- Preserved the existing provider authority resource and absolute-path document IDs so existing SAF clients and stored document URIs retain their identity.
- Removed the provider's implementation dependency on `Tools`, `Tools.DIR_GAME_HOME`, `Tools.initStorageConstants`, the legacy file-validity hash check and Commons IO. It now resolves storage through `VoidStoragePaths`, build metadata through `VoidBuildInfo`, and owns its deletion/URI policy.
- Replaced the obfuscated blocked-caller check with the explicit existing blocked-package policy (`com.dnamobile.modlymodmanager`) and enforce it across provider operations.
- Added canonical-root containment checks to document-ID resolution, create/rename/move/delete, open, search, child enumeration and path discovery. Sibling-prefix and traversal paths are rejected; symlinks are not traversed during listing/search/deletion, and the provider root itself cannot be a symlink.
- Corrected direct-child comparison to use canonical path boundaries rather than a raw string prefix. Cursor rows now add only columns requested by the caller, avoiding projection-dependent row construction failures.
- Added pure-Java `VoidDocumentPathPolicy` and tests for root containment, sibling prefixes, traversal, symlink escape, display-name validation and direct-child checks.
- Validation remains pending: provider instrumentation, SAF picker integration, URI-grant regression, and Android build/device tests have not yet run.

- Preserved the SAF contract that `isChildDocument` recognizes descendants at any depth while replacing unsafe string-prefix checks with canonical separator-aware containment; added nested-descendant regression coverage.

- Crash-report reader now probes one character beyond its display cap, so an exactly 256 Ki-character report is not falsely labeled truncated; added exact-limit and over-limit coverage.

- Fatal UI now skips the old `latestcrash.txt` entirely when the current report write failed, preventing a stale previous crash from being shown in place of the current bounded summary.


## 2026-12-30 — Multi-process runtime extraction ownership

- Confirmed manifest processes: launcher default `:launcher`, Minecraft `:game`, GUI installer `:gui_installer`, and crash UI `:crash`.
- Extracted current process-name resolution into one API 28+/ActivityManager-compatible method.
- `VoidProcessIdentity` now identifies `:game` and `:gui_installer` as secondary runtime consumers. These processes still initialize shared preferences, repositories, context dispatch and architecture settings, but no longer schedule a second bundled JRE extraction into the same runtime directory.
- The launcher process remains the owner of bundled runtime installation; crash process remains lightweight and skips launcher initialization.
- Added process identity regression coverage for game/GUI-installer names and lookalike process names.
- This reduces cross-process extraction races; actual process-level startup and runtime launch validation remains pending.

- On Android 5.0–8.1, process-name discovery now falls back from ActivityManager to `/proc/self/cmdline` instead of treating an unavailable process list as a main-process identity. Runtime extraction is allowed only when the resolved process is explicitly `:launcher` (or the package's default process); unknown, game, GUI-installer and crash processes cannot race the bundled runtime installer.


## Validation checkpoint — manifest/static audit

- Android workflow run `52868849474` successfully completed the Android component checker step, covering the updated manifest declarations and source component references.
- The integrated Android job did not reach Gradle compilation: it stopped at the pinned LTW NDK installation step. The overall workflow was later cancelled by subsequent branch pushes.
- JVM unit-test jobs were repeatedly cancelled before the Gradle test task started. No successful unit-test, APK build, emulator launch or device validation is claimed.

- Explicitly marked the new VOID exit, deferred-error and fatal-error Activities as non-exported. Their internal explicit Intents remain functional; no external component needs direct access.

- Symlink detection uses Android `Os.lstat()` on the final path component (API 21+) rather than comparing whole canonical and absolute paths. This avoids falsely rejecting normal external-storage aliases whose ancestor path may itself resolve differently while still preventing traversal through actual symlink entries.

- Added `VoidLogSharing` for the exit dialog's latest-log share action. It now uses VOID storage-path and MIME helpers, preserves the existing DocumentsProvider authority/document-ID contract, grants read access through both stream and ClipData, and handles missing storage/log/share targets without calling `Tools.shareLog`.


## 2026-12-30 — VOID-owned window and display controller

- Added `VoidWindowController` and `VoidInsetBackground`, transferring system-bar visibility, fullscreen flags, display-cutout policy, edge-to-edge insets rendering and display metric calculation out of `Tools`.
- `VoidBaseActivity` now uses the VOID controller for creation, post-resume and multi-window transitions.
- The base Activity still assigns the returned metrics to `Tools.currentDisplayMetrics` as a temporary compatibility bridge for any remaining legacy `Tools.dpToPx/pxToDp` consumers; it no longer delegates window or insets behavior to `Tools`.
- The new inset drawable owns its paint alpha/color-filter behavior and no longer logs on every drawable creation.
- Visual/system-bar behavior has only been compared statically against the former implementation. API 21–35 window, cutout, multi-window, PIP and edge-to-edge behavior has not yet been instrumented on devices.


## Validation checkpoint — integrated Java compilation blocker

- The JVM unit workflow reached `:app_void:compileFullDebugJavaWithJavac` and failed before executing tests because `VoidLauncherDiagnostics.java:46` contains a stray expression continuation (`+ " (" + renderer.name() + ")`).
- This file is owned by Agent 6's runtime/diagnostics work. Agent 7 did not overwrite or patch it; the syntax correction must be made by its owner before the combined branch can compile.
- The Android workflow's component checker passed. The Android build is still in progress at the pinned LTW AAR build step; no APK or device validation is claimed.


## Integration blocker resolution — 2026-12-31

- Agent 6 corrected the malformed renderer diagnostic expression in `VoidLauncherDiagnostics.java` (commit `1c8bab93`), removing the compile-time syntax blocker recorded above.
- A newer integrated Java/Android workflow is pending on the subsequent runtime-bridge commit. The previous unit run is still executing against the pre-fix revision; its result will not validate the corrected source.

- Corrected the game Activity's pause callback to call `VoidContextExecutor.clearActivity(this)` (the previous `VoidVoidContextExecutor` reference did not exist). Conditional cleanup also prevents an older game Activity instance from clearing a newer registration. Only this lifecycle call was changed; renderer, controls and game UI code remain untouched.

- Hardened `VoidGameActivity` lifecycle at the storage gate: return from `onResume` when the base Activity has already initiated finish, guard optional gyro-controller cleanup during partial initialization, and use conditional `clearActivity(this)` on both pause and destroy.


## 2026-12-31 — Legacy window APIs reduced to compatibility adapters

- Replaced `Tools.setInsetsMode` and `Tools.getDisplayMetrics` implementations with deprecated delegations to `VoidWindowController`.
- Removed the duplicated legacy fullscreen/cutout helper implementations from `Tools`; all existing callers now execute the VOID-owned window policy.
- Preserved `Tools.currentDisplayMetrics`, `dpToPx` and `pxToDp` as compatibility state/API so existing callers do not lose their display-density contract.
- The old `InsetBackground` source remains in place for compatibility, but the active window path now uses `VoidInsetBackground`.

- Tightened `VoidContextExecutor` application registration: reject null registrations, synchronize set/clear, and null the weak-reference holder after clearing so the executor cannot retain an empty stale registration.


## Remaining compatibility boundaries and risks

- `ShowErrorActivity.RemoteErrorTask` retains its serialized class name and legacy `ContextExecutorTask` behavior for pending-notification compatibility. It still carries a `Throwable` in a serializable payload; replacing that contract requires a versioned notification migration or durable report registry and is not safe as a blind field rename.
- `Tools.currentDisplayMetrics` remains a temporary compatibility field. Window/insets behavior is VOID-owned, but remaining callers of legacy density helpers should be migrated before the field can be removed.
- The DocumentsProvider authority and absolute-path document IDs remain unchanged by design. Application ID/authority migration must preserve existing URI grants and stored document references.
- Native-facing `ExitActivity.showExitMessage(Context,int,boolean)` remains an intentional JNI adapter until native lookup and game-exit behavior are validated against a real runtime.


## Validation checkpoint — cross-agent Java compile failures

The latest `VOID Java Unit Tests` run (`52871067343`) reached Java compilation but did not execute tests. The compiler reported independent source errors outside Agent 7's ownership:

- Agent 2 instance migration: unresolved `Tools` / `LauncherPreferences` symbols in `VoidInstance.java` and `VoidInstanceAdapter.java`.
- Agent 3 controls migration: `short` GLFW key constants used as `Integer` map keys in `VoidControlLayoutConverter.java`; `InputDevice.INVALID_DEVICE_ID` is unavailable in `VoidGamepadMapperFragment.java`.
- Agent 6 diagnostics migration: unresolved `git.artdeell.mojo.game.platform.RenderSpec` type in `VoidLauncherDiagnostics.java`.
- Launcher callback integration: `VoidContextAwareDoneListener.java` has unresolved `R.string` references, indicating its generated-resource import/namespace bridge is incomplete.

Agent 7 did not modify these files. Their owners need to restore the relevant imports/types or complete the in-progress migrations before the shared branch can compile and execute the new Agent 7 tests.

- Legacy `Tools.dpToPx/pxToDp` now delegate to `VoidWindowController` as well. `Tools.currentDisplayMetrics` remains temporarily exposed and synchronized by the compatibility getter/base Activity, but VOID's controller is the active density source of truth.

- Added `@Keep` to `VoidExitActivity` and its static `showExitMessage(Context,int,boolean)` method after Agent 6's native abort bridge began targeting the VOID class directly. This preserves the JNI class/method lookup contract under shrinking/obfuscation.


## Android identity migration decision

- Keep `applicationId = git.artdeell.mjlaunch` unchanged while the installed application is still expected to receive in-place updates. Changing it creates a distinct Android package and does not inherit the existing app's private data, permissions, update lineage or signing identity.
- Treat Gradle `namespace` as a separate source/resource migration. The intended VOID namespace is `git.artdeell.void`; the newer `git.artdeell.voidlauncher` Java packages currently in the tree are transitional and must not silently redefine the final namespace. The Gradle namespace can move to `git.artdeell.void` without changing the installed package ID, but only after all generated `R`/`BuildConfig` references and manifest-relative component names have been migrated or bridged.
- Before a namespace switch, inventory every `git.artdeell.mojo.R`, `BuildConfig`, generated package reference, JNI class lookup, resource authority, provider authority, deep link and test reference. Keep a generated-resource compatibility bridge only for a bounded migration period.
- A future application-ID change requires an explicit distribution/data-transfer strategy (export/import or a separately installed migration build), signing-key continuity decisions and a documented user-data backup path. It must not be presented as a normal APK update.


## Integrated Android workflow evidence — run 52871007094

- Android component checker passed.
- Pinned LTW source checkout, NDK installation, source patch application, LTW AAR build and AAR verification passed.
- VOID Mesa 26.3.2 distribution retrieval and live Store catalog smoke test passed.
- The workflow then failed in `Run VOID utility unit tests` on the same cross-agent Java compilation errors listed above. APK build, manifest/signature validation, emulator upgrade test and APK artifact upload were skipped.
- Release-description refresh and the 1.4.0 release replacement were both skipped; no Release was published.


## Cross-agent blocker refresh

- Agent 2's latest commits restored the generated-resource import in `VoidContextAwareDoneListener` and resolved the missing `Tools`/preference symbols in the instance model/adapter sufficiently to remove those specific compiler errors. `VoidInstance` still imports the legacy Tools bridge and remains a migration boundary.
- Remaining observed blockers are in Agent 3's controls files (`short` GLFW key constants passed to `Map<Integer,Integer>`, plus `InputDevice.INVALID_DEVICE_ID`) and Agent 6's unresolved `RenderSpec` type in `VoidLauncherDiagnostics`.
- The next combined compile must be used to confirm whether those owners' latest changes resolve the remaining errors; no cross-agent source edits were made by Agent 7.


## Agent 7 compile fixes from workflow 52872010110

- Fixed `VoidStoragePermissionActivity` to extend AndroidX `ComponentActivity`, which owns `registerForActivityResult`, and imported the VOID missing-storage Activity used by its fallback path.
- Fixed `VoidLogSharing` Intent construction: `Intent.setClipData()` returns `void` and cannot be chained. The stream, ClipData grant and activity flags are now applied as separate operations.
- Fixed `VoidGameActivity` to register with `VoidContextExecutor` (removing the nonexistent doubled class name). The control-layout loader's actual contract accepts a `File`, so the resolved `defaultControlLayout` is passed through unchanged.
- The same workflow exposed remaining integration blockers in the downloader and the `VoidInstance` to legacy `Instance` runtime boundary. Those files are owned by the runtime/instance agents; Agent 7 did not alter their contracts.

- Made the storage-permission retry dialog non-cancelable so the pre-launch gate cannot be dismissed into a dead-end state while required legacy storage access remains denied.

- The storage gate now rechecks legacy read/write grants on every foreground resume. If the user grants them externally in Android Settings, the Activity continues to the launcher rather than showing a stale denial dialog.

- The permission-result callback now drops late results after the Activity has entered finishing/destroyed state, preventing a stale grant callback from launching the launcher after teardown.

- Corrected the missing-storage screen reference after the next compile showed that `VoidMissingStorageActivity` lives in the same `storage.ui` package, not `ui`; the erroneous import was removed.

- The remaining `VoidGameActivity` launch-type mismatch has a narrow compatibility path: the legacy `git.artdeell.mojo.instances.Instance` adapter already extends `VoidInstance`. Agent 6 can widen `VoidGameRunner.launchGame` (and any private helpers) to accept `VoidInstance`; existing callers passing legacy `Instance` remain source-compatible while the VOID Activity can pass its repository-backed model without copying state.

- Agent 6 has now widened `VoidGameRunner.launchGame` to accept `VoidInstance` and uses `VoidRuntimeManager.resolveSelectedRuntime`, eliminating the earlier model-type mismatch. The remaining runtime-path bridge in that method still constructs its root from `Tools.MULTIRT_HOME`; the next cleanup is to use `VoidRuntimePaths.getRuntimeRoot(activity)` while preserving the existing runtime-selection fallback.

- The component checker on historical candidate `6ca9443` flagged `VoidInstanceInstaller`'s notification PendingIntent still targeting legacy `git.artdeell.mojo.LauncherActivity`. The current branch now targets the registered `VoidLauncherActivity`; the next Android workflow on the newer revision will confirm the fix.

- `VoidBaseActivity` now revalidates the legacy storage permission policy on every resume before checking the game root. If permission was revoked while the app was backgrounded, it routes back through `VoidStoragePermissionActivity` instead of treating an existing directory as proof of access.

- The current Gradle identity audit confirms `applicationId = git.artdeell.mjlaunch`, `namespace = git.artdeell.mojo`, debug application suffix `.debug`, and a build-generated SAF authority under `git.artdeell.mjlaunch.scoped.gamefolder` (with a debug-specific suffix). The tracked custom debug signing configuration is intentionally retained for in-place update compatibility; no keystore or signing setting was changed.

- Migrated the VOID-owned background error notification path to bounded string extras (`void.remote.error.message` and `void.remote.error.stack`, capped at 64 Ki characters) instead of serializing a `Throwable` object through Binder. `VoidRemoteErrorActivity` still accepts the old serialized extra as a compatibility fallback for notifications created by earlier builds.

- Registered `VoidRemoteErrorActivity` in the existing lightweight `:crash` process. Its new text-only notification contract does not require launcher repositories, runtime extraction or the main process's fatal handler, so opening a background error no longer has to bootstrap the full launcher process.

- The legacy serialized-error fallback in `VoidRemoteErrorActivity` now catches malformed/unparcelable extras and closes safely instead of crashing the lightweight error process.

- Added a streaming bounded stack-trace writer to `VoidErrorFormatter`. Background and legacy-notification error paths now stop retaining stack output at 64 Ki characters during formatting, rather than building an unbounded string and truncating only after allocation.

- Extended `VoidErrorFormatterTest` with bounded-output coverage for a 1 MiB exception message, null handling and preservation of small stack traces.


## First full Java compilation and unit-test execution — run 52874644715

- The Android Java source and test source compilation completed successfully; the unit runner executed 267 tests.
- Three tests failed, all outside Agent 7 ownership: Agent 2's `VoidAccountRepositoryTest.rejectsOversizedAccountJsonWithoutParsingIt` and `VoidInstanceRepositoryTest.selectedInstancePreferenceCannotEscapeInstancesDirectory`; Agent 6's `VoidJavaArgumentPreprocessorTest.removesDanglingModuleAndClasspathSwitchesSafely`.
- The Agent 7 crash-report, process-identity, storage-path, storage-permission and error-formatting tests were not listed as failures in this run.
- The Mesa candidate APK build and AAR audit were skipped because the shared unit-test task failed. This is the first confirmed successful Java compilation of the integrated Agent 7 source set; it is not an APK or device validation.


## Updated full Java test result — run 52874935797

- Full-debug Java source and test compilation succeeded, then 270 unit tests executed.
- The same three cross-agent tests failed: two Agent 2 repository tests and one Agent 6 Java-argument-preprocessor test. All Agent 7 tests, including the new streaming bounded-error formatter tests, passed.
- No APK build was attempted by this unit-only workflow. The failure is isolated to the three named tests, not Java compilation.


## Crash-report persistence hardening — 2026-12-30

- Replaced unbounded `Log.getStackTraceString()` in the crash-report writer with the bounded VOID formatter (maximum 256 Ki characters), so an oversized exception graph cannot produce an unbounded in-memory report string.
- Added a process-local synchronized write boundary and an OS-level lock file around the `AtomicFile` replacement. This addresses the documented race where launcher, game and GUI-installer processes could concurrently write the shared `latestcrash.txt` and interfere with AtomicFile's backup/rename sequence.
- Crash-report storage failures now log only a bounded exception summary rather than formatting the original exception graph into logcat a second time.
- Source change is committed; the integrated Android build and crash-path behavior still require CI/device validation.

- The crash-report interprocess lock now uses a bounded two-second acquisition window. If another process is stalled while holding the lock, the fatal-error path fails over to the summary instead of blocking indefinitely; interruption is preserved.

- Added a private-cache fallback when the primary crash-report destination cannot be created or written (including a full/unavailable shared-storage volume). The Activity receives the actual successful destination when fallback persistence succeeds; otherwise it retains the failed primary path and bounded summary.

- The default `VoidErrorFormatter.stackTraceToString(Throwable)` overload is now bounded to 256 Ki characters as well, preventing future callers from accidentally reintroducing unbounded stack-trace allocation. Added tests for the default cap and large suppressed-exception graphs.

## Android backup boundary for account credentials — 2026-12-30

- Audited the actual account storage path: `VoidApplication.getAccountRepository()` places account JSON in the app data root's `accounts/` directory, and `Account` persists Microsoft access and refresh tokens in that JSON.
- Added legacy `fullBackupContent` and Android 12+ `dataExtractionRules` to exclude only `root/accounts/` from cloud backup and device-to-device transfer. Other app data (including game data and preferences) remains eligible for the platform's normal backup policy.
- This avoids silently exporting plaintext account credentials while preserving unrelated user data. Restored/transferred installations will require the user to authenticate again; the source account files are not deleted or modified.
- Manifest and rules are committed; the next Android build validates resource/manifest integration.

- Migrated `VoidInstanceInstaller`'s task contract and dispatch from the deprecated Mojo `ContextExecutor` adapter to `VoidContextExecutorTask` / `VoidContextExecutor`. The legacy interface already delegates to VOID, so this removes a direct legacy lifecycle dependency without changing the activity/application fallback behavior.

- Continued the installer migration by replacing the deprecated Mojo `NotificationUtils` adapter with `VoidNotificationManager` for completion notifications. PendingIntent request codes and notification IDs remain the same.

- Installer completion notification dispatch now posts through `VoidMainThread` directly instead of the deprecated `Tools.runOnUiThread` wrapper, keeping the installer completion path inside VOID-owned lifecycle and notification APIs.

- Removed `VoidInstanceInstaller`'s dependency on the legacy static `Tools.DIR_CACHE` field. Its installer-state file now resolves lazily through `VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance())`, preserving the same cache location while avoiding initialization-order dependence on deprecated storage globals.

- Tightened the background error notification Binder payload to 64 Ki characters at the producer and added a second defensive cap in `VoidRemoteErrorActivity` before display/copy. Legacy serialized-error notifications remain supported with bounded formatting.


## CI validation checkpoint — run 52877719979

- `VOID Java Unit Tests` completed successfully on the installer notification/main-thread migration revision. The entire `:app_void:testFullDebugUnitTest` task passed.
- The matching Mesa integration candidate run `52877719944` passed its Java unit-test step but failed during native compilation in Agent 6-owned `jre_launcher/jre_launcher.c`: `restoreSignalHandlers` is called before a declaration, then later defined as static. The APK packaging/AAR audit steps were skipped; no candidate APK is available from this run.
- The Android full build was superseded by newer branch commits before completion. The latest revisions are queued for their own validation; no device validation or release is claimed.

- Made the bounded stack-trace writer's `toString()` idempotent: requesting its result repeatedly no longer appends duplicate truncation markers to the internal buffer.

## Mesa integration build — run 52878038579

- Both Mesa and regular Android component/manifest checks passed, and the Mesa workflow's Java unit-test task passed.
- Native APK integration then failed at the same Agent 6-owned C compile blocker in `jre_launcher.c` (`restoreSignalHandlers` called before its static declaration). No APK, AAR audit or device launch was produced by this candidate.
- The Android full workflow for the same revision is still progressing through LTW dependency preparation; it has not yet reached launcher compilation.

## Latest Java validation — run 52878205528

- The full `:app_void:testFullDebugUnitTest` step passed on the revision containing the bounded crash writer, credential backup exclusions, VOID installer context/notification/path migration and remote-error Binder cap.
- The Java test-report upload step also succeeded. This confirms the current Java unit suite is green; it does not validate APK packaging or Android runtime behavior.

- The fatal-error dialog's Restart action now starts `VoidLauncherActivity` in a clean task and finishes the crash-process Activity, preventing Back from reopening the stale fatal dialog after a restart.

- Restricted the deprecated `.TestStorageActivity` compatibility alias to non-exported. It has no external intent filter and is not the declared launcher entry point; the public launcher remains `VoidStoragePermissionActivity`. This removes an unnecessary externally callable Activity without changing normal app startup.

## Fatal restart and exported-component validation — run 52878790317

- Full Java unit tests passed after the fatal-error restart action was changed to clear the crash task and relaunch the launcher cleanly.
- The Android manifest/component checker had already passed on the prior manifest revision; the follow-up manifest commit now also marks the deprecated `TestStorageActivity` alias non-exported. Its next Android workflow is queued for validation.


## Full Android workflow result — run 52878038603

- Android component checker and explicit Activity-target validation passed.
- Source-built LTW AAR verification, Mesa distribution setup, live Store smoke test, and the full Java unit-test task all passed.
- The full APK build then failed at the same native restoreSignalHandlers declaration error in Agent 6's jre_launcher.c. APK packaging, manifest/signature validation, emulator installation and release steps were skipped. No APK is available from this run.

- Corrected notification PendingIntent identity reuse: `VoidNotificationManager` now combines `FLAG_UPDATE_CURRENT` with `FLAG_IMMUTABLE` on API 23+, so repeated notifications using the same request code refresh their payload instead of opening stale error text or stale actions.

- Follow-up unit workflow `52878891031` passed after the manifest change that made the legacy storage test Activity non-exported. The Android component checker and explicit Activity-target validation also passed in the corresponding Android workflow before LTW preparation.

- Extracted the notification PendingIntent flag policy into a package-local helper and added JVM tests covering API 22, API 23 and a current API level. The tests assert update-current is always set and immutability begins at API 23.

- Mesa candidate run `52878891176` on the manifest-hardened revision passed its Java unit tests and report upload, then failed again at the same Agent 6 native `restoreSignalHandlers` declaration error during APK integration. No candidate APK or AAR audit was produced.

- The notification PendingIntent policy tests passed in full-debug unit workflow `52879519418`; the Java test report artifact upload also succeeded.

- Removed the remaining active remote-error Binder payload that serialized `ShowErrorActivity.RemoteErrorTask` (including its Throwable) into a PendingIntent. New remote notifications now target `VoidRemoteErrorActivity` with a bounded 64 Ki-character stack string, a bounded summary/rolled message and a title resource ID. `VoidShowErrorActivity` retains its old serialized-task reader solely for notifications created by earlier builds.

- Hardened the old `VoidShowErrorActivity` compatibility reader: malformed or wrong-type serialized `remoteTask` extras now close the legacy screen safely rather than crashing the launcher process.

- Added a shared 1,024-character `VoidCrashReportText.limitSummary` helper and applied it to rolled messages before Binder handoff and again in the remote error Activity. Added a unit test for oversized arbitrary messages, closing the remaining path where a caller-supplied rolled message could exceed the bounded stack payload.

- The full-debug Java unit suite passed on the remote-error text transport and message-cap revision (run `52880202866`), and its report artifact uploaded successfully.

- Removed the remaining direct lifecycle-dispatch dependency from legacy `Tools.showError` / `showErrorRemote` paths: they now dispatch through `VoidContextExecutor` and recognize `VoidContextExecutorTask`. The serialized compatibility task keeps its legacy interface for old notifications but delegates nested tasks through the VOID contract.

- Hardened both uncaught-exception and startup-failure handoffs with `try/catch/finally`: if the crash Activity cannot be launched, only a bounded summary is logged and the partially initialized source process is still terminated. This prevents a failed UI handoff from leaving the crashed launcher process alive in an inconsistent state.


## Latest CI validation — run 52880782497 / Android integration 52880782488 / Mesa candidate 52880782531

- The full-debug Java unit-test workflow `52880782497` completed successfully, including the test task and report upload, on the latest Agent 7 revision.
- The matching full Android workflow passed the Android component checker, explicit Activity-target validation, source-built LTW AAR verification, Mesa distribution setup, live Store catalog smoke test and the full Java unit-test task.
- APK compilation then failed in Agent 6-owned `app_void/src/main/jni/jre_launcher/jre_launcher.c`: `restoreSignalHandlers()` is called at line 333 before its later `static` definition at line 371, producing an undeclared-function / conflicting-static-declaration error. The Mesa candidate workflow failed at the same native compile point after its Java tests passed.
- No APK was packaged; APK validation, emulator installation and release steps were skipped. No device validation or release is claimed. Agent 7 did not modify the Agent 6-owned native launcher file.


## Remote error UI resource-boundary hardening

- Validated the optional title resource ID received by `VoidRemoteErrorActivity` before passing it to `AlertDialog.Builder.setTitle(int)`. A missing, non-string, or invalid resource ID now falls back to the launcher's known download-error title instead of allowing a malformed notification extra to crash the isolated `:crash` process.
- Change committed as `660b9cbb5a810c25d00c0e5678d4b0c296657f89`. This small Java-only change has not yet received a dedicated CI result.


## Follow-up integrated build status — Agent 6 native declaration blocker resolved

- The earlier `restoreSignalHandlers` compile failure recorded above is no longer present in the current `jre_launcher.c`: the forward declaration now precedes `unloadJavaVM`.
- Mesa integration candidate workflow `52896560637` completed successfully on source SHA `3c8dd86eae56a0240f796d86775da79694f68c11`. Its Java unit tests, VOID Mesa candidate APK build, embedded AAR payload audit, and candidate artifact uploads all passed.
- This is an actual integrated APK build validation, but it predates the later Vulkan namespace-allocation and diagnostic changes. The Native Provider Host workflow `52897406868` passed those later failure-injection/provider checks; a new integrated APK build is still needed to validate the combined newer native state.
- The candidate artifact was not published as a release, and no emulator or physical-device Minecraft launch is claimed.


## Account storage path ownership

- `VoidApplication.getAccountRepository()` now resolves its `accounts/` directory through `VoidRuntimePaths.getAccountDirectory(this)` rather than rebuilding the app-data path inline. This centralizes the path contract in the VOID storage layer and ensures its existing null/context validation is applied consistently.
- Committed as `3a0c49343e8c97e73558e72056c4f4d696553669`. Unit-test/build validation is pending.

- Crash-report fallback/cache resolution now also uses `VoidRuntimePaths.getCacheDirectory(context)` for both the initial fallback root and the secondary write fallback. The resolved path is unchanged, but cache ownership is now consistently routed through the VOID storage abstraction. Commit: `e59d5939d8ded3d8f5202f8afc9bdb2366e6e4e9`. Validation is pending.

- CI run `52897832407` passed the full `:app_void:testFullDebugUnitTest` task on the account-directory centralization revision (`3a0c4934`). The report upload and cleanup steps also completed successfully. The subsequent crash-cache path centralization revision is queued for its own unit and integrated workflow runs.


## Integrated Android 15 emulator evidence — 2026-12-31

- Android workflow `52900454467` built both full and no-runtime debug APKs successfully. APK manifest/version/signature/alignment validation and native JNI export checks passed. The workflow installed the previous `1.3.5` APK and upgraded it to the newly built `1.4.0` APK successfully.
- The first-launch smoke check did not pass. The emulator recorded `ANR in git.artdeell.mjlaunch.debug:launcher` with reason `Process ... failed to complete startup` (PID 4669). The captured launcher screenshot shows Android's “Void Laucher isn't responding” system dialog. This is a confirmed startup ANR in the CI emulator, not a Java exception or native-link failure.
- The same evidence shows the launcher process consuming high CPU during the interval (93% process CPU in the sampled interval, including `pool-2-thread-1` at 61%). This is correlation only; the ANR main-thread stack was not preserved in the uploaded artifact, so the root cause is not yet identified. The asynchronous bundled-runtime installation is one candidate for profiling, but no code change is justified from this evidence alone.
- The subsequent loading-preview QA check also failed to collect `uiautomator` XML. Its screenshot shows Android's first-use immersive-mode confirmation (“Viewing full screen / Got it”) over the preview. The QA script currently does not dismiss this OS-owned confirmation before dumping the UI hierarchy. This is a separate test-harness issue; Agent 5 owns execution/emulator harness and Agent 4 owns integration QA. Handoff: collect the ANR trace (`/data/anr`) and thread stacks on the next emulator attempt, then dismiss the immersive confirmation before the UI hierarchy assertion.
- Artifact evidence: workflow run `52900454467`, artifact `18305878149` (`void-android-emulator-evidence`). No physical-device or Minecraft launch validation is claimed. The APK was built and uploaded as a workflow artifact only; no release was published.

## Startup ANR instrumentation — 2026-12-31

- Added `VoidStartupDiagnostics`, a debug-build-only timing logger. Release builds return immediately without emitting startup timing logs.
- Instrumented `VoidApplication.onCreate` around process identity, default preferences, storage/preferences bootstrap and runtime-install scheduling.
- Instrumented `VoidLauncherActivity.onCreate` around base Activity setup, layout inflation, substitution-map scheduling, icon-cache cleanup scheduling, view binding, navigation binding and version-catalog scheduling.
- Instrumented `VoidBaseActivity.onResume` around storage validation and `VoidLauncherActivity.onResume` around post-install reconciliation. These markers are intended to identify which synchronous phase stalls before the Activity becomes responsive; they do not change the scheduling or execution of those operations.
- Changes committed on `void-launcher` as `a51b6a28`, `406d0327`, `cff3df25`, `d78f492e`, `5e6357be` and `e8600813`. Full unit and integrated Android workflows were queued after the final instrumentation commit; validation is pending.
- The previous emulator artifact does not contain the launcher main-thread ANR trace. The next Android run must preserve `dumpsys activity lastanr` and `/data/anr` thread stacks (where permitted) in addition to Logcat so the CPU-heavy worker correlation can be distinguished from the actual main-thread wait.

- Closed the successful `Application.onCreate` timing span explicitly in commit `e0269481`; this ensures the next emulator trace reports a complete application-bootstrap duration rather than only per-phase markers.

- Owner handoff to Agent 2: review whether the bundled Java runtime extraction task in `VoidAssetManager.unpackRuntime` should use a lower-priority/dedicated executor and emit bounded worker start/end timing. The CI sample shows a CPU-heavy `pool-2-thread-1`, but the artifact does not identify the task or preserve its stack; this remains a profiling hypothesis, not a confirmed cause.


## 2026-12-31 — Android 15 emulator startup/permission gate handoff

### Evidence from integrated run 52977557762

The APK build, no-runtime APK build, manifest/signature/Mesa payload audit, checksum generation and APK uploads all passed on SHA `7598016c3ac3ac7380054d66ff137e2fe61f83f5`. The Android 15 emulator step failed after a long emulator startup period. Its uploaded evidence artifact is `18336282415` (`void-android-emulator-evidence`).

Evidence inspection:
- The launcher package was installed and its process started. App log shows `VoidApplication.onCreate` and bootstrap completed in about 1.5 seconds, with no Java `FATAL EXCEPTION`, `UnsatisfiedLinkError` or `NoClassDefFoundError` in the captured app log.
- The initial launcher entry Activity remained `VoidStoragePermissionActivity` in the captured resumed-activity state; `VoidLauncherActivity` was not confirmed as resumed.
- The captured screenshots show the Android system dialog **“System UI isn't responding”**, not a VOID crash dialog. The emulator log repeatedly reports ANRs in `com.android.phone`, and ADB initially could not connect to its daemon. This is at least partly a hosted emulator/system-server instability, so the failure cannot be classified as an application crash.
- The launcher process used high CPU during the slow emulator period and was later force-stopped by the QA script before the debug loading preview was started. The preview Activity did become resumed, but the screenshot was obscured by the system UI ANR dialog. Therefore the loading-preview assertion did not pass and no visual QA pass is claimed.

### Requested Agent 7 inspection

Please inspect the launch chain and profile these synchronous calls before changing behavior:
1. `VoidStoragePermissionActivity.onCreate/onResume -> continueToLauncher()`.
2. `VoidLauncherPreferences.loadPreferences()` is called in `VoidApplication.onCreate()` and again from `continueToLauncher()`; determine whether the second full preference/GPU/runtime scan is redundant and whether it can be removed or safely deferred without changing preference initialization semantics.
3. Confirm `VoidStoragePaths.getGameStorageRoot()` returns a non-null app-specific path on Android 15 and that the gate transitions to `VoidLauncherActivity` exactly once.
4. Confirm `VoidAssetManager.unpackComponents/unpackSingleFiles` remain off the main thread and cannot block or race launcher navigation; expose completion/failure state only if required by actual consumers.
5. Add focused lifecycle/startup instrumentation or tests that distinguish permission-gate delay, asset extraction, launcher Activity creation and hosted emulator ANR.

Do not assume the emulator ANR is a VOID crash, and do not close this finding until the main launcher Activity is observed resumed and the emulator smoke test completes. Coordinate with Agent 2 before modifying preferences/bootstrap ownership and with Agent 5 before changing emulator QA scripts.


## Android startup gate profiling and duplicate initialization removal — 2026-12-31

- `VoidApplication.onCreate()` already loads `VoidLauncherPreferences` before the launcher entry Activity is created whenever the game-storage root is available. `VoidStoragePermissionActivity.continueToLauncher()` was loading the full preference set a second time, repeating device capability detection (RAM/CPU/display/sysfs), GPU/Vulkan probing and, when no runtime preference existed, a runtime-directory scan. Removed that redundant second call. The storage gate still checks the game root and retains the same missing-storage route; component/single-file extraction scheduling and launcher navigation are unchanged.
- Added debug-only timing spans around the storage permission gate, storage-root resolution, asset extraction scheduling, launcher Activity handoff and preference initialization sub-phases (device profile, Vulkan probe, runtime scan). These are observational markers only and do not run in release builds.
- Added worker duration markers for bundled runtime install, component extraction and single-file extraction. This will distinguish the high-CPU worker activity seen in the prior emulator sample without changing executor priority or extraction semantics.
- Commits: `04302a50` (remove duplicate preference scan), `d82f0ad0` (asset worker timings), `3d140662` (preference phase timings). Full Java unit test run `52982248923` is queued; the earlier run `52982159578` was superseded/cancelled by the subsequent commit. No integrated Android emulator validation for these changes has completed yet.

- Hardened bundled asset workers against recoverable checked/runtime exceptions: runtime installation, critical single-file extraction and per-component extraction now log failures without letting an ordinary `Exception` escape the executor thread and invoke the process-wide uncaught handler. `finally` still clears progress state and closes timing spans. Fatal VM `Error`s are not swallowed. Commit: `dbd17ae6`.

- CI run `52982159578` completed successfully for commit `04302a50`; the full `:app_void:testFullDebugUnitTest` task passed with the duplicate preference scan removed. The later diagnostics and asset-worker containment commits are covered by the newer queued run `52982516816` and are not included in this pass.

- Tightened `VoidProcessIdentity.isLauncherProcess()` to reject null/empty package names, matching the validation already used by the crash and secondary-process predicates. Added regression cases for empty and null package identities. Commits: `4cc57ea4` and `00e38d48`; validation is pending.
