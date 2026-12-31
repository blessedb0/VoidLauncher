# VOID Laucher — Agent 6 Runtime Independence & JVM Engineering

Updated: 2026-12-30
Repository: `blessedb0/VoidLauncher`
Required branch: `void-launcher`
Mission state: IN PROGRESS

## Scope and ownership

Agent 6 owns the Java Runtime/JVM execution path, Java argument and environment preparation, JNI lifecycle integration, native library loading boundaries, and runtime process/resource handling. Coordinate Android application/bootstrap contracts with Agent 2, native renderer/loader boundaries with Agent 1, and execution/QA validation with Agents 4 and 5. Do not modify renderer-owned native loader implementation or controls code without coordination.

## Initial audit — 2026-12-30

### Repository and documentation inspected

- Confirmed repository `blessedb0/VoidLauncher` and branch `void-launcher`; the branch exists and was the default branch in the repository documentation.
- Inspected `README.md`, `docs/README.md`, `docs/INDEPENDENCE_STATUS.md`, `docs/INDEPENDENCE_AUDIT.md`, `docs/NATIVE_INDEPENDENCE_MAP.md`, `docs/AGENT_2_PROGRESS.md`, `docs/AGENT_3_PROGRESS.md`, `docs/AGENT_4_PROGRESS.md`, and `docs/JRE_RUNTIME_FEED_MIGRATION.md`.
- `docs/AGENT_6_PROGRESS.md` did not exist before this checkpoint.
- Reviewed `app_void/src/main/jni/CMakeLists.txt` and the current Java runtime execution/environment sources.
- Latest observed pre-change remote HEAD: `5eb6295ac3cb2f6b85b96d7aa307e4199ca6b923`. This is a remote GitHub observation; no local clone, local `git status`, or local build was available in this execution context.

### Current runtime ownership map

- Runtime update coordination, download, signature verification and staged runtime management are implemented in VOID-owned classes: `VoidRuntimeUpdateCoordinator`, `VoidRuntimeDownloader`, `VoidRuntimeSignatureVerifier`, `VoidRuntimeManager`, and `VoidRuntimeDescriptor`.
- JVM argument parsing/building/preprocessing and Cacio argument assembly have VOID-owned implementations.
- Runtime path derivation and pure environment construction are VOID-owned through `VoidRuntimePaths` and `VoidRuntimeEnvironment`.
- `JavaRunner` still owns the active JNI startup entry points `nativeTransferArguments`, `nativeLoadJVM`, and `nativeSetupExit`; it still calls legacy `JREUtils.setLdLibraryPath` and Mojo `Logger.appendToLog`.
- `JREUtils` retains native methods `chdir`, `setLdLibraryPath`, and `setLibraryOverrides`, and its static initializer loads `mojort` and `mojoawt`.
- The native CMake graph still builds the pinned MojoExec submodule. The current CMake comments and dependency wiring identify compatibility adapters and loader behavior that remain active. This is not a completed native/JNI replacement.
- The Java 8 full-APK runtime artifact remains sourced from a MojoLauncher rolling release with a pinned SHA-256; the Java 17/21/25 runtime feed and certificate remain MojoLauncher-hosted. A checksum pin does not transfer source, signing, or distribution ownership to VOID.

### First concrete defect and priority

**P1 — sensitive environment values written to logs.**

The active `VoidRuntimeEnvironment.setGameEnvironment` path logged every custom environment variable as `key=value`. Custom environment entries may contain access tokens, secrets, passwords, authorization values, credentials, session identifiers or cookies. Logging the raw value can disclose credentials through diagnostic logs.

## Implementation checkpoint

### IMPLEMENTED

- Added `formatEnvironmentEntryForLog` to `VoidRuntimeEnvironment`.
- Environment values are redacted by default. Only a narrow allowlist of non-secret runtime diagnostics (such as `JAVA_HOME`, `HOME` and `TMPDIR`) remains visible; custom/user-defined values are redacted regardless of their key name.
- Routed the custom environment log entry through the redaction helper.
- Added unit tests for access-token, API-key and client-secret redaction, plus preservation of a non-sensitive runtime path.

### Commits

- `e501a8f857324d1904f72ffe0b8835956569da1a` — `fix(runtime): redact sensitive environment values from logs`.
- `1d9c5f22765a994b6f0705da5b8b675989788314` — `test(runtime): cover sensitive environment log redaction`.
- `799c8b69e36f3ff60ffb74cbcb72d6622afe7af2` — `fix(runtime): normalize sensitive environment key matching`.
- `60806b2d0e272c781bf4cacdbee66816f4d116a1` — `test(runtime): cover camel-case API key redaction`.
- `ec5f9ad036c99cb89f494e09533761d2338c0228` — `fix(runtime): redact custom environment values by default`.
- `d991125631142381c9a3277c52bc321618c59858` — `test(runtime): verify unknown environment values are redacted`.

### Files modified

- `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java`
- `app_void/src/test/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironmentTest.java`
- `docs/AGENT_6_PROGRESS.md`

### Validation state

| Level | State | Evidence |
|---|---|---|
| 1 — Static source review | PARTIAL | Reviewed the changed source and test content remotely. |
| 2 — Java compilation | NOT RUN | No local Gradle/JDK execution in this session. |
| 3 — Unit tests | ADDED, NOT RUN | New JUnit coverage is committed; no passing test result is claimed. |
| 4 — Android build | NOT RUN | No APK build performed. |
| 5 — JNI execution | NOT RUN | No JNI invocation performed. |
| 6 — Real JVM startup | NOT RUN | No Android runtime startup performed. |
| 7 — Minecraft launch | NOT RUN | No device/game test performed. |

## JVM/JNI lifecycle and native argument ownership — 2026-12-30

### IMPLEMENTED

- Reworked `jre_launcher.c` VM loading so the VM path acquired through JNI is released immediately after `dlopen`, including loader failure.
- Added checked `dlopen` / `dlsym` diagnostics and initialized the VM state before any failure path.
- Replaced the stack-sized, partially uninitialized `JavaVMOption` VLA with a zero-initialized heap allocation, bounded argument-count validation, and deterministic cleanup.
- Made VM teardown single-owner: removed the explicit `DestroyJavaVM` followed by a second destroy inside `unloadJavaVM`. The cleanup routine now owns the single destroy call.
- Kept the calling thread attached when calling `DestroyJavaVM`; the JNI invocation API requires the caller to be attached.
- Saved the Android process's original signal dispositions before preparing the embedded JVM and restored them after successful VM teardown or failed initialization, preventing the embedded JVM's signal setup from permanently replacing ART's handlers.
- Added cleanup of the embedded VM and its library handle when class-loader hook installation fails.
- If `DestroyJavaVM` fails, the JVM shared-library handle is deliberately retained rather than unloading code that may still be in use.
- Hardened main-class conversion and JNI local-reference cleanup; removed a one-byte over-read in the previous `strncpy`/VLA conversion.
- Made `throwException` tolerate pending JNI exceptions and failures while resolving/constructing `VMLoadException`, instead of using a potentially null method ID or throwable.
- Changed `heap_str_array` to a standard C flexible-array member so the pointer array receives the correct alignment.
- Reworked JNI argument conversion to check allocation overflow, allocation failures, local-frame failures, null array entries, string conversion failures, and array-element assignment exceptions.
- Added `nativeFreeArguments` and used it in `JavaRunner` when application-argument transfer fails after JVM-argument transfer succeeded.
- Expanded Android workflow path filters so future changes to `jre_launcher`, `jvm_hooks`, and JNI argument utilities trigger the integrated Android build.

### Commits

- `96a3274e26b988388ad9e415991c466ca6a18ba6` — single-owner JVM teardown and failure-safe cleanup.
- `2686eeaf1ed3a0074605d9adf9d80509e1b7ebbc` — preserve and restore Android signal handlers around the embedded JVM lifecycle.
- `ad6303b48ca928852fab1971e316e31a4f575f57` — aligned standard flexible-array declaration.
- `640ad190a5cff0adda677c7cab55e2b1442e1466` — JNI argument allocation and ownership hardening.
- `10a0bc3a4745dd4e5d85cc51adba2a9d207006b3` — native argument cleanup JNI entry point.
- `e0045c609d243957612fe4becff9f69ccda5c215` — release transferred JVM args if app args cannot be transferred.
- `40136dbd0466c63cce091aa8aca10304238bab47` — exception-safe JNI load error construction.
- `1a1afb588fc9298f0710897e895d5f274fa207d8` — Android CI trigger coverage for JVM native source.

### Files modified in this batch

- `app_void/src/main/jni/jre_launcher/jre_launcher.c`
- `app_void/src/main/jni/utils.c`
- `app_void/src/main/jni/utils.h`
- `app_void/src/main/java/git/artdeell/mojo/utils/jre/JavaRunner.java`
- `.github/workflows/android.yml`
- `docs/AGENT_6_PROGRESS.md`

### Validation

- Source-level review: performed against the current branch files after the edits.
- C/Java compilation: not run in this session.
- Unit tests: not run in this session.
- Android build / JNI / real JVM / Minecraft: not run in this session.
- The earlier Java and Android workflow runs associated with the JavaRunner commit were observed as cancelled by subsequent pushes; no successful build or test result is claimed.
- The workflow path filter now includes these native files so a future push that touches them requests integrated Android validation. A workflow run is not considered validation until it completes successfully.

### Newly confirmed risks still requiring separate fixes

- `utils.c` still contains the legacy `JREUtils_setLdLibraryPath` implementation. It does not safely handle `dlopen`/symbol lookup failure before calling the function pointer. The JavaRunner path currently invokes this through the deprecated `JREUtils` class. Migrate the caller and symbol ownership with Agent 2 coordination before removing the compatibility JNI export.
- `jre_launcher/abort_wait.c` still has an unbounded futex wait and ignores `pthread_create` failure. Its lifecycle is coupled to process-fatal exit hooks and needs a separately designed cancellation/ownership protocol; do not add an arbitrary timeout that changes exit semantics.
- `installClassLoaderHooks` and `hookExec` retain additional legacy JNI and native-library boundaries. Audit their exception state and library-handle lifetime before refactoring.
- Native argument buffers now have explicit cleanup on the Java-side partial-transfer path and native conversion failure paths; a full host-native test harness for the JNI helpers remains to be added.

## VOID-owned Android linker-path bridge — 2026-12-30

### IMPLEMENTED

- Added `VoidRuntimeBridge.updateLdLibraryPath` as a VOID-owned Java/JNI API.
- Implemented the JNI function in `void_runtime_environment_jni.c`, compiled into `libvoidruntime.so`.
- The bridge validates JNI inputs, resolves the Android linker update symbol with a fallback symbol name, checks every loader result before calling a function pointer, releases acquired UTF chars on every path, closes the temporary `libdl.so` handle, and raises `UnsatisfiedLinkError` rather than dereferencing a null function pointer.
- Updated `JavaRunner.relocateLdLibPath` to use the VOID bridge instead of directly invoking `JREUtils.setLdLibraryPath`.
- Retained the old `JREUtils.setLdLibraryPath` JNI export as a compatibility adapter that delegates to the VOID bridge. The actual linker-path operation now resides in the VOID library.

### Commits

- `f3e846a795a45b3b967cae4f7f6b715744d2d958` — add VOID-owned Android linker-path JNI implementation.
- `4d73bbfa60c685be609b8fe1fac4a5af2e4716f0` — expose the bridge on `VoidRuntimeBridge`.
- `fcf94ad7ea8252c0ea78672d09426b1138f5e81f` — compile the JNI implementation into `voidruntime`.
- `3b4c4f76f1fa0ab0da7d4cc06356555977f7dfdf` — migrate JavaRunner to the VOID JNI bridge.
- `c2db628b0c23992243dbc36df670e2fbb06f404e` — retain the legacy JNI method as a VOID compatibility adapter.

### Files modified

- `app_void/src/main/jni/voidruntime/void_runtime_environment_jni.c`
- `app_void/src/main/jni/CMakeLists.txt`
- `app_void/src/main/java/git/artdeell/voidruntime/VoidRuntimeBridge.java`
- `app_void/src/main/java/git/artdeell/mojo/utils/jre/JavaRunner.java`
- `app_void/src/main/jni/utils.c`
- `docs/AGENT_6_PROGRESS.md`

### Validation

- Static source review: performed.
- Native compile and Android integration: pending; the Android workflow associated with earlier commits was cancelled by later pushes from the active branch. No successful build is claimed.
- Device/JVM/Minecraft validation: not performed.
- The Android workflow now watches `jre_launcher/**`, `jvm_hooks/**`, `utils.c`, and `utils.h`, in addition to the existing `voidruntime/**` path filter.

## JVM process hooks, ELF hinter, and abort lifecycle — 2026-12-30

### IMPLEMENTED

- Replaced unsafe process-hook path handling with bounded copies from JNI byte arrays; the old prog_basename VLA overflow and assumptions about NUL termination are removed.
- Rebuilt FFmpeg child environment block assembly with checked size arithmetic, heap allocation, JNI allocation checks, and cleanup of replacement local references.
- Avoided mutating the environment-owned POJAV_FFMPEG_PATH string by passing a private copy to dirname.
- Added failure checks for missing forkAndExec symbols and failed RegisterNatives; native hook registration now releases its JNI local class reference.
- Reworked the ELF dependency hinter to read files with bounded size and short-read handling, validate ELF magic/class/data and section/string/dynamic table bounds, reject invalid DT_NEEDED offsets, and bound library lookup paths.
- Added explicit dependency recursion tracking to break cyclic DT_NEEDED graphs and cap both recursion depth and loaded-handle count. Loaded handles are released in reverse order.
- Corrected Java 17/21 native library hook signature probing and made missing original symbols/method targets fail initialization rather than registering an uninitialized function pointer.
- Added checked JNI string acquisition and cleanup in library redirection; replaced unsafe basename use on JNI-owned strings with non-mutating path parsing and bounded dynamic allocation.
- Made apiRequiresHints() initialization thread-safe with pthread_once.
- Added explicit release callbacks for libjava.so handles held by class-loader and forkAndExec hooks; handles are released only after successful DestroyJavaVM.
- Repaired the abort futex wake path: wake count is now one, the waiter handles spurious wakeups/EINTR, and a second exit-hook entry terminates instead of deadlocking recursively.
- Made abort-thread creation failure fail closed via _exit/abort, detached the helper thread, protected Android VM exit references with a mutex, and added native fallback termination if the Java exit callback returns or fails.
- Reworked logcat capture to drain helper-process pipes, bound the logcat -c helper to five seconds, observe thread interruption while waiting for the long-running reader process, terminate child processes on cancellation/reader failure, and cap restart attempts.

### Commits

- 1da41639042a1414c482e5208ee45596f4f868fb — process-hook JNI buffer and registration hardening.
- dda551b80b7ceed058029b382c11859c19a3cb3e — bounded ELF dependency scanner and recursion detection.
- c5000d0d554ed615e826140cf66e5e2ab06e8f97 — bounded ELF hinter state.
- 24b4408bcc7dda02b8fbfdeaca9febf406a8e0b6 — Android PATH_MAX include.
- 5446b61d6384fa175a0081604f6b6abb209942ef — class-loader hook signature/symbol validation and cleanup.
- 9c1f0253b2491e6f32984cb6736d8c5f0178935a — safe JNI string duplication.
- fb5ad668697fcdd72fdb82c2b6b66d06755e3b11 — thread-safe Android API-level capability cache.
- 524d0f47b4e06329ab63ac1fb5c818670e6d2192 and acb1bc377038d021cf24049712a69c7298689002 — bounded/cancellable logcat process handling and reader-failure termination.
- 902c44b44a6389208a350d9fb95380fa9c36faaf, 2c4c91445998b2344a7e78e12cff0ab2dc5d9e19, 41fa7cb4cdbba4b230b5de70b2055ad48dc299ec, 1bbc44d34f72f64ada1d5093be272bbb2592d86e — release JNI hook handles after JVM teardown.
- 357bb8aa6d72b7cff3fb697a5641caa0e70353c7 — abort futex wakeup and exit-hook reentrancy fix.
- 77490fc792ac8095952e2651502c021ebf58ced1 — bounded JNI byte-array length validation.

### Files modified

- app_void/src/main/jni/jre_launcher/elf_hinter.c
- app_void/src/main/jni/jre_launcher/elf_hinter.h
- app_void/src/main/jni/jre_launcher/native_library_hook.c
- app_void/src/main/jni/jre_launcher/abort_wait.c
- app_void/src/main/jni/jre_launcher/jre_launcher.c
- app_void/src/main/jni/jvm_hooks/java_exec_hooks.c
- app_void/src/main/jni/jvm_hooks/jvm_hooks.h
- app_void/src/main/jni/utils.c
- app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java
- docs/AGENT_6_PROGRESS.md

### Validation

- Static source review: performed against the current branch after edits.
- Native compile, Java compile, and unit tests: not yet confirmed successful.
- Integrated Android workflow runs were repeatedly cancelled by subsequent commits from concurrently active agents; the latest observed Android run for the runtime changes was queued, not completed.
- No JNI execution, real JVM startup, Android device test, or Minecraft launch is claimed.

## VOID-owned native-library overrides and process environment — 2026-12-30

### IMPLEMENTED

- Moved native-library override configuration storage out of the Mojo JNI hook and into a thread-safe VOID-owned component in libvoidruntime.
- Added exact filename-token matching for plugin override lists; the previous substring match could redirect similarly named libraries accidentally.
- Added safe dynamic construction of override paths and copy-under-lock semantics so concurrent configuration changes cannot invalidate pointers used by the loader.
- Migrated VoidGameRunner to configure overrides through VoidRuntimeBridge; retained JREUtils.setLibraryOverrides as a compatibility adapter to the VOID API.
- Updated the class-loader hook and ELF dependency hinter to resolve both the requested library and its DT_NEEDED dependencies through the VOID override resolver before falling back to LD_LIBRARY_PATH.
- Added a VOID-owned working-directory JNI operation and migrated the legacy JREUtils.chdir entry point to a compatibility adapter.
- Centralized environment application in VoidRuntimeEnvironment.applyEnvironment; the environment map is validated completely before any Os.setenv call, and JavaRunner now uses the shared path for LD_LIBRARY_PATH and immutable JVM variables.
- Added unit coverage for valid environment keys, invalid names, null values, and embedded NUL characters.
- The environment logger continues to redact custom values by default.

### Commits

- 0dd68b5ece9596c6f005454b13028754893c9082 — define VOID library override API.
- ebced021c5b29978a58a2a0f5ea586260d77926c — implement thread-safe override state and exact token matching.
- e96d66b6961ecd24d4e8bae42df423600d2cf09e — add JNI setter to the VOID bridge.
- 59a1ebd1569047eb6d04aae145c64acdf1e77be3 — add override state to libvoidruntime.
- c8465539f7e910494f38d7373dc46b6409d7cf1f — expose override configuration in VoidRuntimeBridge.
- 64291de093d3e20f1f07496df92d8c2bde0b198f — make native library hook consume VOID override state.
- aa592ce97cc97e63ed02c0dfd28d0a106e34e402 — retain JREUtils.setLibraryOverrides as a VOID compatibility adapter.
- d38b620c7ed64e7d6f5fcbb7957113cdd979adcd and 95d92e0d0000b3939076363f8fce27bd868e5fe2 — migrate VoidGameRunner and handle inaccessible plugin directories.
- ef18b41f9b56007657c39d64347ed2b1e1ec4c84 — scan dependencies from the redirected native path.
- 9192c8228d4895b020851824964f87d75c3bbf05 — resolve ELF dependencies through VOID plugin overrides.
- 33affb6e3268c3f3450770a4a4404feb1a71515b, e008aec035e77caf9c605348d96181994f955a01, and 61dc132ab50712b7a98b9de936d67342ca4f68a3 — move chdir implementation to VOID and preserve the old JNI entry point as an adapter.
- 7e7ac6b71db705757b9be797209757e73a18a230 and 15ea2b21ef4a64155f038fb759fb8d4faaa8bb2f — validate environment keys/values and add unit tests.
- 6dc2110daa47f8c7b7b82fe8f46835af413947bd and c25441a03dd6e8769fada6c9a389731e5e970b7d — centralize and route JavaRunner environment setup through VOID.

### Files modified

- app_void/src/main/jni/voidruntime/void_runtime_library_overrides.h
- app_void/src/main/jni/voidruntime/void_runtime_library_overrides.c
- app_void/src/main/jni/voidruntime/void_runtime_environment_jni.c
- app_void/src/main/jni/jre_launcher/native_library_hook.c
- app_void/src/main/jni/jre_launcher/elf_hinter.c
- app_void/src/main/jni/utils.c
- app_void/src/main/jni/CMakeLists.txt
- app_void/src/main/java/git/artdeell/voidruntime/VoidRuntimeBridge.java
- app_void/src/main/java/git/artdeell/voidlauncher/game/launch/VoidGameRunner.java
- app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java
- app_void/src/main/java/git/artdeell/mojo/utils/jre/JavaRunner.java
- app_void/src/test/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironmentTest.java

### Validation

- Source review: performed.
- Java unit tests and Android build: the workflow runs for the current branch are being repeatedly superseded/cancelled by concurrent commits; no successful result is claimed yet.
- JNI execution, Android device test, real JVM startup, and Minecraft launch: not performed.

## VOID logger ownership migration — 2026-12-30

### IMPLEMENTED

- The process logger is now implemented in libvoidruntime; Java callers use VoidLogger for direct messages, stdout/stderr capture, and listener events.
- Converted the historical git.artdeell.mojo.Logger API into a source-compatible Java facade that delegates to VoidLogger, removing its native method boundary.
- Migrated JavaRunner, VoidGameRunner, VoidGameActivity, and LoggerView to the VOID logger API.
- The legacy Mojo logger JNI implementation was detached from the mojort target by the Android independence work; the Java facade preserves source compatibility for remaining callers.
- Native log capture now filters complete lines containing the session-ID marker, including markers split across read chunks, and drops oversized lines rather than risking partial sensitive output.
- Added recovery for the process-wide stdout/stderr pipe: if the reader exits, the original file descriptors are restored and the logger can be initialized again instead of leaving the process writing to a pipe with no reader.

### Commits

- 68579890e90c678aef24b43d4fa11a6aee9f8cf4 — introduce the VOID native logger API.
- bad31f82f6b186e20bfc7ae533f2a7a976464d73 — migrate JavaRunner logging.
- bba7d250088842b6b1354750fd4732d39e26d65a and da61d5204b74b9dd4e345ad85303b57ed3181cc5 — migrate game launch logging.
- 48300728d2eec54a425e5fa863c2c76d658e6b79 — migrate LoggerView listener.
- 58c886bb3b82f324fd5c9223befe866369d1128d and 413ccf86c8ce7d78c8ee503b13c2706e1f739724 — preserve the legacy Logger Java API as a VOID facade.
- edb92b971043ef717dd57678268c376b47919a1b — detach the legacy logger JNI implementation from mojort.
- 405c4f8cdc3b849a835784ef7a6894a8069e60ef and cf2301c643ce3c4a3b0bbeb44512c74a81cddff1 — filter complete log lines and write them atomically.
- a2d97fafae3c04fde58ece4f456ab9b7670b5f01 — restore stdout/stderr if the native logger reader exits.

### Validation

- Native override host tests passed in the host-test workflow before later workflow cancellation; this includes exact token matching, no partial filename matches, and configuration replacement.
- The combined Android build and Java unit-test workflows are still being rerun against the current branch after concurrent commits. No Android build, JNI execution, device, or Minecraft success is claimed.

## JNI compatibility library boundary — 2026-12-30

- The shared JNI utility source (utils.c) is now compiled into libvoidruntime rather than mojort. This moves JNI argument conversion/freeing and the historical JREUtils compatibility adapters into the VOID library.
- JREUtils explicitly loads voidruntime before mojort/mojoawt so its legacy JNI method signatures resolve to the VOID implementations.
- The JREUtils chdir, setLdLibraryPath, and setLibraryOverrides methods remain compatibility signatures only; each delegates to VoidRuntimeBridge, where the actual operation/state is implemented.
- JavaRunner continues to own the remaining VM lifecycle JNI entry points in mojort. Those are the next major migration boundary.

## Final robustness pass — 2026-12-30

### IMPLEMENTED

- Rejected malformed ELF dynamic-section entry sizes that could overflow the DT_NEEDED iteration offset.
- Reduced JNI local-reference pressure during argument transfer: string-array conversion now uses a small local frame and deletes each per-element local reference as it goes.
- Prevented duplicate logcat process trees across repeated game launches with a process-wide atomic capture guard and guaranteed guard reset on thread exit/start failure.
- Cleared native-library override state on every game launch, including when no native plugin exists or the plugin directory is empty; only regular .so files are included.
- Changed the native abort callback to resolve the VOID-owned VoidExitActivity directly rather than the legacy Mojo ExitActivity wrapper.
- Made abort-hook reentrancy terminate through _exit instead of recursively invoking abort and risking a termination loop.
- Kept Android process signal handlers recoverable across JVM teardown, and ensured the native abort callback uses the JNI-compatible AttachCurrentThread environment pointer type.

### Commits

- 04b2b49b166162444736556112fc84a4c0055474 — reject overflowing ELF dynamic entry sizes.
- 9b011160b640ac00854ed2da2739888d9704c477 — bound JNI local frames during argument conversion.
- 68b2669928592aea1d135c2619ecfbb326b5b099 — prevent duplicate logcat process trees.
- ed7f0ad6ebc592a175e1c0ec23d078159fe9b4af and 9f322095b9c653bc7469c15af21ab9872c47fd3a — clear stale native override state and filter non-file entries.
- 15d6f691ee8aa07bbfd81076908212e38a0b7b44 — invoke VoidExitActivity from the native exit bridge.
- c1942576efb670228858ce5ff6193276f9adb699 — JNI AttachCurrentThread pointer type.
- d7574ab87ce869377df72c996bd76b9a0279c75d — prevent recursive abort-hook termination loops.

### Validation

- VOID native provider/override host tests: PASS on run 52871350339 (commit 5d48e3ce30e79efe0caf92a3b8915feb6749832f).
- Java unit-test workflow: a previous run failed before Agent 6 tests could execute because unrelated controls, diagnostics, and instance classes had compile errors. The current retry is queued; no Java test pass is claimed.
- Android build: current run is queued; no native compile or APK success is claimed.
- No JNI execution, Android device, real JVM, or Minecraft validation is claimed.

## Runtime diagnostic process lifecycle — 2026-12-30

- Added explicit stop handling for the Android logcat child process. The process is tracked, destroyed and interrupted when the game runner returns or the game Activity is destroyed; the capture thread clears its state in finally.
- Prevented duplicate logcat process trees and ensured capture can be restarted after the prior thread exits.
- Marked saved stdout/stderr descriptors and both pipe ends close-on-exec, preventing the logger's recovery descriptors from leaking into child processes.
- The logger restores original process stdout/stderr if its reader exits, avoiding writes into a pipe with no consumer.

Commits:
- 76b347e48ab7997f8a12570d9c19e4bb16aacd16 — track and stop the logcat child process.
- a47923ab921ef8e44d4c02181aa96be04a5daafc — stop logcat when the JVM runner returns.
- 4849909dacf497af8643c2d0568e634a31cf229b — stop logcat when the game Activity is destroyed.
- 505295d5ff4804cdf529f8e373cb1d262f061556 — clarify bounded logcat lifecycle and cleanup.
- 4f47e1d1b546757e12e10fe015f0ee527ec6164f — close-on-exec logger pipe descriptors.

## Runtime archive process hardening — 2026-12-30

- Replaced the unbounded Java 8 unpack200 wait with a 180-second per-process timeout, concurrent output draining, interruption handling, process destruction and bounded reader cleanup.
- The unpack200 file scan now uses lstat and ignores symbolic links, preventing recursive traversal through archive-created directory symlinks.
- Added host-testable process wait/drain helpers and unit tests for output larger than a typical pipe buffer and timeout expiration.

Commits:
- 0eef065eaab3c69cdd9780ef6d0e8a3f3cb79225 — bound unpack200 and skip symlink traversal.
- eca98fa9cf538c3f67b3a593c7fb8a6e45816a3f — use monotonic host-testable timeout helpers.
- 50628837bc22968f0358de976cb6db4919754b60 — test process output draining and timeout behavior.

## Runtime feed transport hardening — 2026-12-30

- HTTPS-only runtime metadata, archive downloads and injector health checks now disable automatic redirects and follow a bounded redirect chain manually.
- Every redirect target is resolved and required to remain HTTPS before the next network request; HTTPS-to-HTTP downgrade attempts are rejected before contacting the target.
- Added tests for relative HTTPS redirects and downgrade rejection.

Commits:
- a572e30d356a89c264ad6a22be79bc85a042dbc9 — enforce HTTPS-only redirect handling.
- 57b1041f32b12845e8d6ad6e708edf3006c3a075 — test redirect resolution and downgrade rejection.

## Runtime archive download size bounds — 2026-12-30

- Added a configurable byte ceiling to monitored downloads. The transport rejects a declared Content-Length above the limit and also enforces the limit while streaming chunked/unknown-length responses, before writing excess bytes.
- Runtime archives now have a 1 GiB maximum download size; metadata remains separately limited to 1 MiB.
- Added a test proving oversized responses do not replace an existing valid runtime archive and temporary downloads are cleaned up.

## JVM lifecycle state guard — 2026-12-30

- Added a process-wide lifecycle guard around native VM creation, execution and teardown. Concurrent or re-entrant launch attempts are rejected before creating another embedded VM.
- If DestroyJavaVM fails, the process is marked as requiring a launcher restart; subsequent launch attempts are rejected instead of risking a second VM over a still-live runtime.
- Added process helper coverage for interruption and guaranteed cleanup of the output-drain test child process.

## JVM argument tokenizer hardening — 2026-12-30

- Replaced prefix-by-prefix extraction (which reordered options and removed all spaces) with a single-pass tokenizer.
- Original argument order and duplicates are preserved; quoted and escaped whitespace remains inside its argument; concatenated recognized options are split without sorting.
- Multiple equals signs in `-D` and module options are retained instead of being discarded.
- Added unit coverage for ordering, adjacent options, repeated options, quoted paths and multiple equals signs.

## Latest validation checkpoint — 2026-12-30

- Java unit-test workflow: PASS — run 52875568171, commit 2a68c9d776a2dbc97eda87aa53746e5d10f86568. The full `:app_void:testFullDebugUnitTest` task completed successfully, including the new runtime environment, process, HTTPS transport, download-size and JVM argument parser tests.
- Android build: PENDING — run 52875568374. No APK build success is claimed for this checkpoint.
- VOID Mesa integration candidate: IN PROGRESS — run 52875568186. No candidate APK or renderer integration success is claimed.
- Native host provider/override tests: PASS on the earlier host-test run recorded above.
- JNI execution, real JVM startup, Android device runtime, and Minecraft launch remain unvalidated.

Recent Agent 6 implementation commits:
- `a9ebafb55f55707a072d2f0de4e91e59ece90f71` — guard JVM lifecycle against concurrent and poisoned launches.
- `9f6268f560415e5b80d3649bcc5aa3b217347c78` — stop logging raw JVM argument values.
- `c8fc240d1cdd9ae5677a440c31b1cace86ab15a2` — cover process interruption and lifecycle guard checkpoint.
- `cad7e1cb42f30e9900ec9e1ba9c0ee8edb9b87b3` — preserve JVM argument order and quoted values.
- `2a68c9d776a2dbc97eda87aa53746e5d10f86568` — resolve JVM argument preprocessor compile collision.

## Additional process-lifecycle hardening — 2026-12-31

### IMPLEMENTED

- Confirmed that the JRE logcat helper cleanup path called `Process.destroy()` and waited up to 1.5 seconds, but did not escalate if the child remained alive.
- Added `forceDestroyProcess`, which invokes the platform's `destroyForcibly()` API reflectively. Reflection avoids a hard API-level method reference on Android 21 devices where the method may be absent.
- Updated `stopProcess` to wait for graceful termination, request forced termination when the graceful timeout expires or the wait is interrupted, perform a bounded second wait, and preserve the caller's interrupt status.
- Added unit tests for successful forced-termination dispatch and null-process handling.

### Commits

- `b723ee7cf5924ca66a693b0a6665d094e7621bef` — `fix(runtime): escalate stuck helper process termination`.
- `ec7513aa5c6ea835fbd64a5902724dcb5a414c29` — `fix(runtime): correct reflective process cleanup catch`.
- `2b8d2df8977ae6382df35126fba2812bfc0a158c` — `test(runtime): cover forced helper process termination`.

### Files additionally modified

- `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java`
- `app_void/src/test/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironmentTest.java`

### Validation

- Source and test changes reviewed through GitHub.
- Unit tests added but NOT RUN.
- No Gradle compilation, Android build, process integration test, device test, JVM startup or Minecraft launch was performed.
- On Android versions without a reflectively available `destroyForcibly()`, cleanup remains best-effort after `destroy()`; this limitation is logged rather than hidden.

## Java 8 unpack200 process cleanup — 2026-12-31

### IMPLEMENTED

- Found the same missing forced-termination escalation in `VoidRuntimeManager.unpack200`: timed-out Java 8 `.pack` conversion processes received only `destroy()`, then cleanup waited a bounded interval and could leave the child alive.
- Added reflective `destroyForcibly()` escalation after the graceful timeout, with a second bounded wait.
- Preserved interruption through cleanup rather than restoring the interrupt flag before the cleanup waits.
- Added a warning when a helper process remains alive after both termination requests.
- Replaced an ignored output-stream close failure with a debug diagnostic.
- Added tests for forced-termination dispatch and null handling.

### Commits

- `71da5f1d5f4a53acef38a77f9de9b04f84c7ebdd` — `fix(runtime): force-stop timed out Java 8 conversion process`.
- `15cd2518b1f8a3f4e93e2885c8af0b2bcf83fc32` — `test(runtime): cover forced Java 8 conversion process cleanup`.

### Files additionally modified

- `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeManager.java`
- `app_void/src/test/java/git/artdeell/voidlauncher/runtime/VoidRuntimeManagerTest.java`

### Validation

- Reviewed current source and test changes remotely.
- Unit tests are added but NOT RUN.
- No Android build, process integration test, Java 8 archive installation, device test, JVM startup or Minecraft launch was performed.

## Shared process cleanup coverage — 2026-12-31

- Applied the same bounded graceful-then-forced termination policy to both helper-process paths: Android logcat capture and Java 8 `unpack200` conversion.
- Both paths now close the child output stream after termination requests, bound the second wait, and preserve interruption after cleanup.
- Graceful termination exceptions are logged; a process that remains alive after available termination APIs is reported rather than silently treated as stopped.
- Additional commit: `1433055b8518f4150bd979f55a5f42feeeb06e76` — `fix(runtime): close helper output after termination escalation`.
- The process cleanup tests have been added but remain NOT RUN. No claim of Android API 21 forced-kill capability is made: if `destroyForcibly()` is absent on that platform, the fallback remains best-effort.

## JVM bootstrap result contract — 2026-12-31

### IMPLEMENTED

- `JavaRunner.startJvm` now checks the boolean returned by `nativeLoadJVM`.
- A native false result without a pending Java exception is converted into a `VMLoadException` at the main-execution stage instead of allowing the launch coordinator to continue as if the native call succeeded.
- Existing native failures that throw `VMLoadException` continue to propagate unchanged.

Commit:
- `47ea67ad934f56702f61f8d72c62930acd0f09f2` — `fix(runtime): reject silent native JVM startup failure`.

### CI evidence

- GitHub Actions run `52983774553` compiled main and test Java sources successfully, including the runtime process-hardening test sources.
- The overall `testFullDebugUnitTest` task failed with 306 tests completed and one failure: `VoidMinecraftOptionsTest.parsesBracketedListValues` at line 14.
- The failing test is outside Agent 6's Runtime/JVM scope. No Agent 6 test failure was identified in the available job summary, but individual runtime test XML results were not independently inspected.
- The run's checked-out commit was `8663b158420e568256fd977f6bd870e558f81a2f`; it predates the later `1433055` output-close adjustment and `47ea67a` JVM return-contract change.
- Therefore, the CI result is evidence of Java source/test compilation for the earlier batch, not a passing full test suite and not validation of the latest HEAD.

### Forced-process timeout integration test

- Exposed the runtime manager's bounded cleanup method at package scope for direct unit testing.
- Added an integration-style unit test with a helper-process double that ignores graceful destruction and only exits after forced termination.
- The test exercises the actual 1.5-second graceful timeout followed by forced termination; it is committed but not yet executed in CI.
- Commits:
  - `033e67dd54f9799f6fa7498c2f9a7ded729f9b54` — `testability(runtime): expose bounded process cleanup to package tests`.
  - `bdffc2116a7398a68bd1340b78b2b72bdc3f3305` — `test(runtime): verify graceful timeout escalates to forced process exit`.

## JVM system-property override matching — 2026-12-31

### IMPLEMENTED

- Found a prefix-collision defect in `VoidJavaArgumentBuilder`: a user property such as `-Djava.home.extra=/custom` incorrectly counted as an override for `-Djava.home=/runtime`, because the builder used `startsWith(propertyName)`.
- Changed override detection to require an exact property key followed by `=`, or the exact key token without a value. Similar prefixes no longer suppress required JVM defaults.
- Added regression coverage for `java.home.extra`, `user.languageX`, and a genuine `user.country` override.

Commits:
- `76e7764bf0c352c974aa8cb5c516de9ead8cbeb9` — `fix(runtime): match JVM property overrides by exact key`.
- `17a2ee3e5e9ac8098d7a6ec5b144979b3086a967` — `test(runtime): cover exact JVM property override matching`.

Validation: source and test are committed; latest Actions run `52984542682` was pending at the time this checkpoint was written. No pass is claimed.

## JNI argument transfer allocation bounds — 2026-12-31

### IMPLEMENTED

- Added a hard limit of 65,536 entries to the JNI string-array transfer helper.
- Added a 4 MiB per-string limit and a 16 MiB aggregate UTF-8 byte limit before allocating native copies.
- The checks use `GetStringUTFLength` before `GetStringUTFChars`/ `strdup`, so oversized input is rejected before copying it into native-owned buffers.
- Rejection logs only the index/count and limit; argument contents are never logged.
- Failure follows the existing `nativeTransferArguments` zero-result path, allowing JavaRunner to surface a bounded startup error.

Commit:
- `0db2a8e50f5d196ed5dfc53db0f0938b576ad47c` — `fix(runtime): bound JNI argument buffer allocation`.

Validation: native source was reviewed remotely. Android workflow `52985504415`, triggered for commit `0db2a8e50f5d196ed5dfc53db0f0938b576ad47c`, was later cancelled before any build job was created. Native compilation of this change is therefore NOT confirmed; the next integrated Android build must include this commit.

## Runtime regression suite — 2026-12-31

- GitHub Actions run `52985359330` completed with **success** for commit `a072abcd43104c50d341e799f7cc9eefa4c84272`.
- The run completed `compileFullDebugJavaWithJavac`, `compileFullDebugUnitTestJavaWithJavac`, and `testFullDebugUnitTest`; Gradle reported `BUILD SUCCESSFUL`.
- Downloaded and inspected report artifact `18337997297`: 65 suites, **314 tests, 0 failures, 0 errors, 0 skipped**.
- Agent 6 regression suites were clean: `VoidJavaArgumentBuilderTest` 4/4, `VoidRuntimeEnvironmentTest` 13/13, and `VoidRuntimeManagerTest` 12/12.
- This successful suite includes the Agent 6 environment redaction tests, helper-process forced-termination tests, JVM property exact-key override regression test, and the corrected custom-environment fixture.
- The preceding run `52984542682` failed only because the custom-environment test fixture encoded literal backslash-n sequences rather than newline delimiters. Commit `116e4cca5bc5897429725fda548d888e426771b3` corrected the fixture. The production parser was not changed to accommodate the malformed fixture.
- Java test success does not prove native compilation, Android packaging, JNI invocation, real JVM startup, or Minecraft launch.

## VOID-owned JVM Java/JNI API migration — 2026-12-31

### IMPLEMENTED

- Added `VoidJvmController` in the VOID runtime package as the active Java owner for runtime discovery, argument assembly, environment preparation, native argument ownership, JVM startup and exit setup.
- Migrated the active game launch path in `VoidGameRunner` from `JavaRunner` to `VoidJvmController`.
- Moved the JNI symbol contract for `nativeTransferArguments`, `nativeFreeArguments`, `nativeLoadJVM` and `nativeSetupExit` from the historical `git.artdeell.mojo.utils.jre.JavaRunner` class to `git.artdeell.voidlauncher.runtime.VoidJvmController`; updated the corresponding C exports.
- Retained `JavaRunner` as a deprecated source-compatible Java adapter. Its public methods now delegate to VOID and no longer declare native methods.
- The new controller loads `voidruntime`, `mojort` and `voidawt` in the established order. This deliberately preserves the current native ABI/load graph; `mojort` is still a real dependency for JVM creation, class-loader and process hooks.
- Added `@Keep` and explicit ProGuard rules for the new JNI controller and the exception class looked up by native code. Kept the legacy `JREUtils` JNI adapter symbols during shrinking.

### Commits

- `ba6405fa03f7a531dfbe3041b3afafe0f2feebc5` — `feat(runtime): add VOID-owned JVM controller API`.
- `30336697b011941cdf05ebc680c9907027b80fb6` — `refactor(runtime): retain JavaRunner as VOID controller adapter`.
- `428c36580b66bb6d9b1f8e849a51d3f95249d3a7` — `refactor(runtime): route game startup through VoidJvmController`.
- `8268345006238a914b5910e1799f5eb6d80e2d56` and `3bae61e987123aada7ad3d0d28045cb92bcf0c59` — migrate the JVM JNI exports.
- `d695d869ac20f560e2f63d1cafa248f64325a562` — preserve AWT native-library bootstrap order.
- `523b8ac0afd2db676e263624340285ba77069d21` and `f19af10edfd5cdf2129de556760aa57f05234f8c` — preserve JNI names under shrinking.

### Validation state

- Source-level consistency check confirms all four JNI exports use the new VOID class name and the old native symbol names are absent from the two owning C files.
- Java unit workflow attempts `52986781228` / `52986913483` and Android workflow attempts `52986781208` / `52986913468` were cancelled before build jobs started while concurrent branch pushes were active.
- No compilation, JNI symbol resolution, APK packaging, JVM startup or Minecraft launch is claimed for this migration.
- The prior clean 314-test Java report applies to commit `a072abcd`, before this API migration.

## VOID runtime-load error contract and legacy boundary — 2026-12-31

### IMPLEMENTED

- Added `VoidRuntimeLoadException` under the VOID errors package, preserving native load stage, error code, cause and localized diagnostics.
- Changed the native `throwException` bridge to construct the VOID exception by its fully qualified class name.
- Updated `VoidJvmController` and the active `VoidGameRunner` path to use the VOID exception type.
- Kept the old `VMLoadException` as a compatibility boundary: deprecated `JavaRunner` methods translate the new exception back to the legacy type for existing Java callers.
- Added ProGuard preservation for the exception class because JNI resolves it by name.
- Removed `mojort` loading from the legacy `JREUtils` adapter. `VoidJvmController` now explicitly loads `voidruntime`, `mojort` and `voidawt` in the established order. The transitional `mojort` DSO remains necessary for the current VM creation, class-loader and process hooks.

### Commits

- `2d4d76cf23f533756f03a6793a105db306293778` — add VOID runtime-load exception.
- `1cae4bf7a6319640186b59a3c814061a97abe13c` — migrate the JVM controller to the VOID exception.
- `6299b03ed5a449b51dae07ac90c80f3b0e2b90f7` — update the native exception constructor lookup.
- `c25e77e509d4eb8fba961c35987f83aabc19fb38` — adapt errors for legacy JavaRunner callers.
- `a36eb854ebef6431a8e04e83a7d3b38c46a4f69e` — update the active game-launch error handler.
- `e3985d7175c3bf6932ba49ed25f7fccdba570cc8` — add exception detail/cause tests.
- `cddfccdc8a4017e2de24db6d108a474be18fe894` — remove the unnecessary Mojo DSO load from JREUtils.
- `43ca2e3586d99b91015ab347a57309724bc7aeb4` — preserve JavaRunner construction compatibility.

### Validation

- Main Java compilation succeeded in Actions run `52987888332`.
- Its unit-test compilation then stopped on four stale calls in `VoidMinecraftCompatibilityTest`, which still passed the removed `null` argument to the one-argument selector. The test call sites were corrected in commit `3e3621c8c33e3c20742d8396b0db191791769e70`; no production compatibility selector code was changed by Agent 6.
- Java unit run `52988404399` completed with 328 tests and 3 failures, all in `VoidMinecraftCompatibilityTest`: the graphics selector calls `android.util.Log.i/e`, which are not mocked in local JVM tests. This is outside Agent 6's ownership. The Agent 6 suites were all clean: `VoidRuntimeLoadExceptionTest` 2/2, `VoidRuntimeEnvironmentTest` 13/13, `VoidRuntimeManagerTest` 12/12 and `VoidJavaArgumentBuilderTest` 4/4 (31 tests, 0 failures).
- No Android native build, APK packaging, JNI symbol resolution, device JVM startup or Minecraft launch has validated the JNI class migration yet.

## Remaining risks and next tasks

1. JVM lifecycle source audit is complete for the active entry path: argument transfer, VM creation, class-loader hook installation, main invocation, and the single DestroyJavaVM owner are mapped. The state machine still requires compilation and real-runtime validation before it can be considered proven.
2. Split the remaining `mojort` JVM lifecycle, class-loader, process and LWJGL hook responsibilities into explicit VOID-owned native targets. The Java/JNI class contract is now `VoidJvmController`, but its implementation still ships in `mojort`; coordinate CMake and MojoExec linkage with Agent 1 and Agent 2 before removing that DSO.
3. Environment key/value validation, Os.setenv failure propagation, default-deny environment log redaction, and logcat child-process/pipe handling are implemented. Add integration tests and confirm behavior on Android.
4. JNI argument transfer now rejects more than 65,536 entries, any single argument above 4 MiB, and aggregate UTF-8 payloads above 16 MiB before native copying. Java tests cover controller errors and argument/property behavior; native allocation/JNI failure injection still needs a dedicated harness.
5. ELF dependency scanning, native-library hook registration, plugin override resolution, and hook handle release have source-level hardening; validate Java 8, 17, and 21 runtime variants to confirm the exact JNI signatures and dependency behavior.
6. Add JVM lifecycle tests around CreateJavaVM failure, class-loader hook failure, main-class lookup failure, DestroyJavaVM failure, and attached-thread behavior. Do not simulate success when JNI operations fail.
7. Java run `52988404399` completed with 328 tests; all 31 Agent 6 runtime tests passed, while 3 unrelated `VoidMinecraftCompatibilityTest` cases failed because Android `Log.i/e` are not mocked. Android build run `52989002335` is queued for the native argument bounds and JNI API changes; after it passes, validate JNI symbol resolution, real JVM startup, and Minecraft launch as separate gates.
8. Re-check branch HEAD before every subsequent write and preserve commits from other agents.

## Dependency and compatibility statement

No runtime archive, trust root, native submodule, renderer path, Android application identity, package version or release was changed. The linker-path update, working-directory change, native-library override state, JNI utility bridge and process logger are now VOID-owned. `JREUtils` keeps its historical Java method descriptors as compatibility adapters, but `utils.c` and its JNI implementations are compiled into `libvoidruntime.so`. MojoExec, `mojort` for `VoidJvmController` JVM lifecycle/class-loader/process hooks, `mojoawt`, Java 8 runtime distribution, and the external runtime feed remain explicit dependencies. `JavaRunner` and `JREUtils` are compatibility adapters; the active JVM JNI API is VOID-owned, but its native implementation still ships in `mojort`. Runtime independence is incomplete.


## VOID-owned native process logger — 2026-12-30

### IMPLEMENTED

- Added `void_runtime_logger.c` to `libvoidruntime.so`. It owns launcher log-file writes, stdout/stderr pipe capture, listener references and JNI callbacks.
- Replaced `VoidLogger`'s forwarding calls into the Mojo `Logger` class with direct JNI entry points in `libvoidruntime.so`.
- Migrated `JavaRunner` runtime-start diagnostics to `VoidLogger`.
- Converted the historical `git.artdeell.mojo.Logger` Java API into a source-compatible adapter that delegates to VOID.
- Removed `stdio_is.c` from the `mojort` target and deleted the obsolete native implementation. The remaining `mojort` target no longer owns log capture or log-file persistence.
- The new logger protects its file descriptor and listener global reference with a mutex, handles partial writes/EINTR, checks pipe/thread setup, and no longer calls `fdatasync` for every log chunk.

### VALIDATION

- Source-level review completed.
- Android native compilation, JVM unit workflow, in-game logger display and log-file persistence have not yet passed on the integrated branch. No runtime/device validation is claimed.

### REMAINING

- `mojort` still contains the JVM launcher, class-loader and process hooks, LWJGL hooks, callback bridge and compatibility entry points.
- The Java runtime feed and Java 8 runtime binary remain external Mojo-hosted dependencies.
- The new logger needs regression checks for repeated begin calls, pipe failure, listener replacement and concurrent append/stdio writes.


## JNI utility bridge migration — 2026-12-30

- Moved `utils.c` from the `mojort` target into `libvoidruntime.so`. This transfers the JNI implementations for the legacy `JREUtils` path, library-override and working-directory methods, plus the shared native argument/string helpers, to the VOID runtime library.
- `JREUtils` now explicitly loads `voidruntime` before legacy runtime libraries so its compatibility JNI symbols resolve from the VOID-owned DSO.
- The launcher game runner resolves the selected Java runtime directly through `VoidRuntimeManager` and `VoidRuntimePaths`, rather than the legacy `Tools.getSelectedRuntime(Instance)` bridge.
- Remaining native boundary: the active `VoidJvmController` JNI exports and class-loader/process hooks still reside in `mojort`; JavaRunner is now a deprecated adapter. JREUtils no longer loads `mojort` directly.

## Integrated Android validation — run 52873567734

- Android native/Java build, APK packaging, emulator installation and launcher Activity startup completed far enough to collect emulator evidence.
- The final manifest-reference checker failed because `VoidInstanceInstaller` still targeted the legacy `git.artdeell.mojo.LauncherActivity`. Agent 7 changed the target to `VoidLauncherActivity` on the branch; a new integrated run is required to validate that correction.
- The emulator check validates launcher startup only. It does not prove Minecraft JVM startup, renderer initialization or gameplay.
- No release step ran and no APK was published.
