# VOID Laucher — Agent 6 Runtime Independence & JVM Engineering

Updated: 2026-12-30 20:48 -03:00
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

## Remaining risks and next tasks

1. Trace `JavaRunner.startJvm` through the native implementation of `nativeTransferArguments`, `nativeLoadJVM`, `nativeSetupExit`, and every `DestroyJavaVM` call. Establish the exact ownership/state machine before changing lifecycle behavior.
2. Trace the JNI symbols and shared-library load order behind `JREUtils` and `Logger`; coordinate a VOID-owned JNI bridge with Agent 2 and Agent 1. Do not rename symbols or remove `mojort` / `mojoawt` before every consumer is migrated and validated.
3. Audit `VoidRuntimeEnvironment.setGameEnvironment` error semantics and environment-key validation. Ensure failures from Android `Os.setenv` are not silently hidden and custom environment values are not exposed in logs.
4. Inspect native argument ownership and release paths for `nativeTransferArguments`; verify failure cleanup when one argument transfer succeeds and the other fails.
5. Audit process handling in `redirectAndPrintJreLog`: cancellation, child-process termination, stream closure and bounded restart behavior.
6. Add JVM lifecycle and JNI failure tests at the narrowest testable boundaries; separate host-testable logic from Android-only integration.
7. Run the dedicated Java unit-test workflow and integrated Android build after the coherent runtime batch is ready. Device/JVM/Minecraft validation remains a separate gate.
8. Re-check the branch HEAD before every subsequent write and preserve commits from other agents.

## Dependency and compatibility statement

No runtime archive, trust root, native submodule, renderer path, Android application identity, package version or release was changed in this checkpoint. MojoExec, `mojort`, `mojoawt`, the Mojo Logger JNI boundary, Java 8 runtime distribution and the external runtime feed remain explicit dependencies. Runtime independence is incomplete.
