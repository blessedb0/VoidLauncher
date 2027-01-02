# Native integration ownership map

Updated: 2026-12-25

This document records what the current build actually does. It is intentionally conservative: a VOID label in a log or a CMake comment does not make an upstream implementation VOID-owned.

## Verified native build flow

The Android app configures native code from `app_void/src/main/jni/CMakeLists.txt`.

That file currently:

- Adds the `mojoexec` source directory as the runtime bridge.
- No longer rewrites `mojoexec/mojoexec.c` to export GLES settings; `GameRenderer.setupEnvironment()` already sets the VOID process variables before native renderer setup.
- Redirects GLFW's big-core affinity hook to the VOID-owned `void_runtime_make_big_core_affine()` implementation in `libvoidruntime.so`.
- Applies a version-pinned VOID patch to make GLFW Android context selection read the process environment rather than MojoExec render-spec fields. Other GLFW source integrations still handle the monitor identity, LTW EGL configuration and forward-compatible GLES context behavior.
- Adds an EGL swap counter that reports submitted buffer swaps per second.
- Applies these changes during CMake configuration, directly inside checked-out submodule working trees.

## Why this is not yet independent

The CMake integration is maintained in the VOID repository, but the files being rewritten belong to external submodules. The build therefore depends on the exact upstream source layout and marker strings. If an upstream revision changes, a string replacement can fail or target the wrong code.

The MojoExec bridge is not unused: the current CMake file adds it to the native build and uses its render-spec structure. Removing it before implementing a compatible bridge would break the renderer initialization path.

GLFW and SDL are also active Gradle native dependencies. Their removal requires replacement Android backends, not directory cleanup.

## Required migration

### 1. Stop modifying third-party source trees during configuration

Move every VOID-specific native change into one of these maintainable forms:

- A separately maintained VOID patch series applied explicitly to pinned upstream revisions; or
- A VOID-owned fork/mirror with the changes committed and reviewed as normal source.

The preferred long-term outcome is a reproducible patch series with documented upstream base commits and automated checks that verify each patch applies cleanly.

### 2. Replace the MojoExec runtime bridge

The optional big-core affinity hook has now moved to `voidruntime/void_runtime_affinity.c`; GLFW no longer calls `mojoexec_make_bigcore_affine()` in the patched build. The remaining MojoExec uses still include EGL/Vulkan loader and render-spec behavior.

Before full replacement, map all remaining uses of:

- `mojoexec_renderspec`
- `force_gles_context`
- `override_major_version`
- `disp_width`, `disp_height`, and refresh rate
- JNI entry points and Java callers
- EGL context setup and renderer selection

Implement a VOID-owned C/JNI interface and preserve a compatibility adapter until all callers have moved. Test GL4ES, LTW, Vulkan/Zink paths where supported, game launch and F3 display output.

### 3. Own the GLFW and SDL integration

Pin upstream revisions, record the exact VOID patch set, and build from those pinned sources. Preserve third-party notices and identify which code is upstream versus VOID-maintained.

### 4. Make dependencies reproducible

The Android Gradle build currently downloads the Java 8 runtime from a rolling MojoLauncher GitHub release, downloads CacioCavallo artifacts through MojoLauncher JitPack coordinates, and resolves an OpenAL Soft AAR through MojoLauncher. These must be replaced only after source provenance, redistribution rights, versions, hashes and runtime compatibility are verified.

## Current status

- VOID app identity and several UI/native integrations are maintained in this repository.
- The build still relies on MojoLauncher-hosted runtime/library artifacts.
- Native code still compiles MojoExec and applies VOID patches to upstream GLFW/MojoExec source during configuration.
- GLFW remains a MojoLauncher-hosted Android fork. SDL now points to official `libsdl-org/SDL` with a VOID-maintained Android controller patch. NoBlocklist has been removed from the repository and build graph.
- The Android namespace and application ID are still legacy identifiers and require a coordinated package migration.

**Independence is not complete.** Do not remove this status until all runtime/build dependencies are owned or intentionally retained as properly licensed third-party components, all patches are reproducible, and the APK has passed integrated device tests.


## Follow-up after NoBlocklist removal (2026-12-25)

The native CMake revision guard still referenced the deleted `NoBlocklist` submodule after its Gradle and Git submodule entries were removed. That stale guard would stop CMake configuration because the directory no longer exists. The guard has now been removed from `app_void/src/main/jni/CMakeLists.txt`. The remaining revision guards are only for GLFW, MojoExec and SDL.

This is a consistency fix for the previous removal, not a native backend replacement. A clean CMake/Gradle build is still required to verify the full integration.


## MojoExec replacement specification

A detailed staged migration contract is now available in [MOJOEXEC_REPLACEMENT_SPEC.md](MOJOEXEC_REPLACEMENT_SPEC.md). It records the current Java JNI methods, native render-spec fields, observed EGL initialization semantics, proposed VOID-owned Java/C namespaces, call-site audit requirements, and a migration sequence that preserves the existing renderer path until the replacement is proven.

No runtime code or renderer behavior was changed in this documentation step. The next code-level task is to complete the repository-wide caller and native-symbol audit before implementing the VOID bridge.


## Performance instrumentation update (2026-12-25)

The native EGL swap-rate counter is now opt-in. CMake defines `VOID_ENABLE_FPS_COUNTER` with a default of `OFF`; the GLFW target receives the compile definition only when explicitly enabled. The injected `clock_gettime`, counter arithmetic and log call are wrapped in `#if defined(VOID_ENABLE_FPS_COUNTER)`. Normal builds therefore do not execute the timing code on every buffer swap. This removes measurement overhead; it does not itself increase the Minecraft renderer's intrinsic FPS.


## Current code migration: CPU affinity (source-level, not yet build-validated)

The application preference `PREF_BIG_CORE_AFFINITY` now calls `VoidRuntimeBridge.setBigCoreAffinityEnabled()`. The new `libvoidruntime.so` implements the native hook used by GLFW. It caches CPU frequency discovery once per process and attempts pinning only on the EGL context thread. The preference is not forced on, and the old MojoExec affinity source remains in the submodule but is no longer called by the app's GLFW integration. The migration must pass the full ABI build and device test before it is considered complete.


## SDL source migration (2026-12-25)

The SDL gitlink was moved from the MojoLauncher downstream commit to its exact parent commit in the official `libsdl-org/SDL` repository. The single downstream behavior needed by VOID (disable emulated touch gamepad only when a physical joystick is actually opened) is carried in `app_void/src/main/jni/patches/sdl-android-gamepad.patch`. CMake verifies the patch can be applied or detects that it is already applied, and stops if the patch no longer matches the pinned SDL base. The old direct link from `SDL3-shared` to MojoExec was removed; SDL is no longer intentionally coupled to MojoExec. A clean build is required to prove there are no unresolved symbols.


## SDL patch preimage verification (2026-12-25)

The SDL patch was reconstructed from the exact pinned upstream source files and its unified-diff preimage/context hunks were checked against those files:

- `jni_bindings/src/main/java/git/mojo/sdl/SDLControllerManager.java`
- `src/core/android/SDL_android.c`
- `src/core/android/SDL_android.h`
- `src/joystick/android/SDL_sysjoystick.c`

All generated hunk contexts matched the pinned source revision. This is static source-context validation only; a clean CMake run must still execute `git apply --check`/apply and compile the SDL JNI/native targets before the migration is considered build-validated.


## GLES context selection decoupled (source-level; pending validation)

The GLFW Android window source no longer includes `mojoexec.h` or reads `mojoexec_renderspec.force_gles_context` / `override_major_version`. The VOID patch reads `VOID_FORCE_GLES_CONTEXT` and `VOID_GLES_VERSION`, which are applied to libc's process environment by `GameRenderer.setupEnvironment()` before the renderer's EGL setup. CMake no longer mutates MojoExec's source to repeat those environment writes. MojoExec remains required for EGL/Vulkan loading and namespace behavior.


## Current native ownership update (2026-12-25; source-level, pending validation)

- GLFW GLES context selection reads VOID process environment; the Android window source no longer includes MojoExec.
- MojoExec's render-spec struct/global and native-directory global are removed from the patched build.
- The namespace helper consumes the native-library search path from `void_runtime_paths`; the active Java caller uses `VoidRuntimeBridge.setNativeLibraryDir`.
- Display metadata and CPU-affinity state remain in VOID-owned native modules. MojoExec's old JNI setters are compatibility adapters only, and its original `affinity.c` is excluded from the build.
- The MojoExec shared library is linked against `voidruntime` for the path/display/affinity compatibility adapters. EGL and Vulkan loader functions remain the only active native dependency boundary that still requires MojoExec implementation work.
- Source migration only; clean build and device validation are pending. Independence remains 23% until tests pass.


## Vulkan state ownership update (2026-12-25; pending validation)

- Custom Vulkan driver library name and search path are stored by `void_runtime_vulkan_config`, not static globals in MojoExec.
- QGL config path is also stored in VOID-owned state.
- `GameRenderer` uses `VoidRuntimeBridge` setters; patched MojoExec JNI setters remain compatibility adapters.
- Patched `vulkan_loader.c` reads a mutex-protected snapshot and uses VOID-specific internal namespace / SONAME labels.
- The actual Vulkan driver loader, linkerhook, namespace helper and QGL interception remain third-party implementation. This is a state migration, not a completed loader rewrite.


## Latest Vulkan state ownership (2026-12-25; unvalidated)

The VOID-owned runtime now stores custom Vulkan driver library/search path and QGL config path. `GameRenderer` configures these through `VoidRuntimeBridge`; the patched MojoExec loader consumes immutable VOID-owned snapshots. Its legacy JNI methods are adapters only. The isolated Vulkan loader SONAME and custom driver namespace use VOID-specific names. This does not replace the linkerhook, Android namespace implementation or driver-loading algorithm.

## Unified VOID Vulkan loading entry point — 2026-12-30

The public VOID loader API now routes both system and custom Vulkan acquisition through the dedicated VOID Vulkan loader. The generic provider backend remains deliberately limited to system Vulkan; Android custom-driver support is implemented by the separate namespace loader, which prepares the selected driver, optional QGL fopen hook, VOID linker interposition hook and isolated unique Vulkan loader. The JNI preload path, SDL Android Vulkan integration and LWJGL Vulkan loader hook now converge on the same caller-owned acquisition API.

This removes the previous mismatch where the shared loader API attempted custom-driver acquisition through a provider backend that did not advertise custom-driver capability. It does not yet remove MojoExec from the build: LWJGL still retains its compatibility fallback, and no Android custom-driver/Turnip device test has validated this change. The host test harness covers system loading and fail-closed behavior for unsupported custom loading on non-Android platforms.


## JVM bootstrap dependency map — 2027-01-01

The active CMake target `mojort` is not a single opaque MojoExec component. Its current source set is:
- `jvm_hooks/lwjgl_dlopen_hook.c`
- `jre_launcher/jre_launcher.c`
- `jre_launcher/native_library_hook.c`
- `jre_launcher/elf_hinter.c`
- `jre_launcher/abort_wait.c`

`VoidJvmController` loads both `mojort` and `voidruntime`. The three JNI exports for JVM creation/argument transfer are implemented in `jre_launcher.c`; `nativeSetupExit` is implemented in `abort_wait.c`. The native library hook and ELF hinter already consume VOID-owned library override state. The LWJGL hook prefers VOID loader APIs but still contains direct MojoExec EGL/Vulkan fallback calls, which are the concrete remaining link dependency in this target cluster.

Do not rename `mojort` or remove the MojoExec link as a branding-only cleanup. Validate the VOID loader on Android first, retire the fallback only with device evidence, then split the target and update ABI/JNI/APK audits together.



## Build-graph and source-mutation audit — 2027-01-02

This section is based on the current `void-launcher` branch at
`f375aa7349a63cdc9dfc03e7d921fa80a906c1bb`. It records the active build graph,
not a proposed or completed migration.

### Current native dependency graph

- `app_void/src/main/jni/CMakeLists.txt` calls `add_subdirectory(mojoexec)`.
- `SDL3-shared` explicitly includes the MojoExec headers, depends on the
  `mojoexec` target and links its generated library path. Its comment identifies
  System ANGLE and custom Vulkan isolation as the compatibility reason.
- `mojort` links `log mojoexec voidruntime`; the LWJGL hook is the remaining
  direct EGL/Vulkan fallback caller identified by the JVM bootstrap audit.
- `glfw` links to `voidruntime`, but the checked-out source still comes from
  the MojoLauncher fork.
- The CMake revision guard pins GLFW at
  `7a6c6ceb51f20cd0db84dec2914ac1a0237051f6`, MojoExec at
  `9ec4b836e93900135bad823eaac16ebc81cf6b98`, and SDL at
  `c63845bd49c5a7667d1de0f6134f85ed1ccc8889`.

### VOID source changes currently applied during CMake configuration

The build mutates checked-out third-party working trees rather than building
from a clean immutable source snapshot:

- GLFW `src/android_monitor.c`: changes the synthetic monitor name and moves
  display metadata reads to `voidruntime`.
- GLFW `src/egl_context.c`: changes the LTW GLES 3 EGL config marker, adds
  VOID affinity integration and LTW forward-compatible GLES context attributes.
- GLFW patch files: `glfw-gles-env.patch`,
  `glfw-void-gles-client-loader.patch`, and
  `glfw-void-provider-loader.patch`; helper scripts also apply EGL swap-counter
  and first-present instrumentation.
- MojoExec: `mojoexec-void-runtime-bridge.patch` and
  `mojoexec-nsbypass-mmap.patch` are applied idempotently under a CMake file
  lock. The latter enforces the `MAP_FAILED` check.
- SDL: `sdl-android-gamepad.patch` is applied through
  `apply-sdl-android-gamepad.cmake`.

The revision guards, patch checks, idempotence markers and locks are useful
safeguards, but they do not make the source integration reproducible by
themselves: a build can leave a modified submodule worktree, and multiple
CMake configuration passes share those worktrees.

### Dependency retirement gates

1. **GLFW provenance first:** compare the pinned MojoLauncher fork against its
   exact upstream GLFW base, classify every delta, and preserve only the
   required Android behavior as reviewed VOID patch files. Do not switch the
   submodule URL or gitlink until the fork delta is fully accounted for.
2. **Patch pipeline:** make each patch apply to a clean checkout, verify
   preimages and postimages, and ensure repeated configure passes are
   idempotent without relying on prior mutations in the submodule directory.
3. **MojoExec fallback:** remove the SDL and LWJGL link dependencies only
   after all EGL and Vulkan callers use the VOID-owned acquisition API and
   Android device tests cover System ANGLE and custom-driver failure recovery.
4. **Runtime bootstrap:** keep `mojort`'s JNI exports and lifecycle semantics
   intact while splitting its build target from the legacy loader adapter.
5. **Reproducibility:** validate a fresh clone with recursive submodules and
   all supported Android ABIs; inspect the final APK for expected SONAMEs and
   absence of retired libraries.

### Work deliberately not performed in this audit

No third-party submodule URL, gitlink, CMake target, loader fallback or renderer
selection was changed. Those edits would alter the active Android build while
the integrated Android 15 workflow was still running, without a fresh-device
validation path available in this session. This audit narrows the next safe
implementation batch to the GLFW fork-delta/patch extraction, independent of
the live runtime launch path.


## GLFW fork lineage audit — 2027-01-02

The pinned GLFW commit `7a6c6ceb51f20cd0db84dec2914ac1a0237051f6`
has parent `7900e19fd2dbcad5abb4affc3b9d56c27e164c59`, a MojoLauncher merge
commit titled "Mojoexec and platform changes". That merge has two parents:
`5d3fdc973f2b17cec90f31dafbe7730c531f066a` and
`b55500f5f25c35303979787ec0b300f0c0db6d91`.

GitHub comparison metadata for the pinned revision reports:
- 17 commits after the first merge parent, including removal/relocation of
  Android Gradle/JNI binding files and modifications to Android platform,
  monitor, window and EGL sources.
- 3 commits after the second merge parent, touching
  `src/android_window.c` and `src/egl_context.c`.
- The merge history includes an explicit Android client-library fallback to
  MojoExec, and the pinned tip adds an Android affinity integration commit.

The parent SHA was not found in the official `glfw/glfw` repository. Therefore
this history does **not** establish a clean official-upstream base or prove
that the fork can be replaced by changing `.gitmodules` to `glfw/glfw`.
The exact Android fork delta still needs a file-level comparison against the
matching official GLFW release/tag and an API compatibility review.

### Immediate GLFW extraction order

1. Identify the official GLFW tag/commit from which the fork's common source
   tree was derived; use file content and release history, not the MojoLauncher
   merge parent as a substitute for upstream provenance.
2. Diff the Android-specific files and JNI bindings against that official
   baseline; classify every fork-only feature as required, obsolete or
   replaceable by Android/VOID code.
3. Recreate only the required Android backend behavior in VOID-maintained
   patches and Java bindings, retaining upstream zlib/libpng notices.
4. Validate the clean patch series against a fresh official GLFW checkout
   before considering a submodule URL or gitlink change.

This is a lineage audit only. No GLFW source, submodule URL or gitlink was
changed.


## Additional GLFW-to-MojoExec coupling found in source audit — 2027-01-02

A repository-wide search of the pinned GLFW fork found a further dependency
that was not fully represented in the earlier native target map:

- `glfw/jni_bindings/build.gradle` declares
  `api project(":mojoexec:jni_bindings")`. This exposes MojoExec's JNI module
  transitively through GLFW's Android binding module.
- The pinned GLFW native `src/CMakeLists.txt` rejects Android configuration
  unless the `mojoexec` target exists, then links `glfw` directly to it.
- The pinned `src/android_init.c` has EGL and Vulkan loader entry points
  backed by `mojoexec_acq_egl_handle()` and
  `mojoexec_acq_vulkan_handle()`.
- VOID's `apply-glfw-provider-loader.cmake` and
  `glfw-void-provider-loader.patch` redirect GLFW's ordinary provider
  acquisition and lease lifecycle to the VOID adapter, but preserve direct
  MojoExec calls for explicit isolated EGL and custom Vulkan compatibility.
- The GLFW JNI Gradle dependency is separate from the native fallback. It
  cannot be removed merely because the ordinary native loader path uses VOID;
  first verify every Java source and consumer rule in the JNI module, then
  remove the transitive project dependency only if no public API or runtime
  class requires it.

This yields three distinct retirement tasks rather than one:
1. Remove the unnecessary Java/Gradle transitive MojoExec dependency, if the
   source/API audit confirms it is unused.
2. Remove the GLFW CMake hard requirement and native link after all retained
   isolated EGL/custom Vulkan callers are migrated or intentionally retired.
3. Remove the direct native compatibility calls only after System ANGLE and
   custom-driver device validation passes.

The current source patch intentionally fails closed for Android EGL/Vulkan
provider initialization rather than silently falling back to generic SONAME
loading. Do not weaken that behavior while removing the legacy dependency.


## Official GLFW release baseline investigation — 2027-01-02

The pinned MojoLauncher fork's top-level CMake identifies itself as GLFW
`3.5.0`. The official GLFW project states that 3.5.0 was an accidentally
published tag, not a valid release, and names the first actual 3.5 release
`3.5.1`. The official 3.5.1 release notes state that it supersedes the
incorrect tag and has no code changes other than the version patch number.
The official 3.5.1 commit is
`d9d6f0f1f967807ffade6598ea9a631ebaf37a56`.

Source comparison already confirms a major platform divergence:
- The MojoLauncher fork contains Android backend files
  `src/android_window.c`, `src/android_init.c` and
  `src/android_monitor.c`, and wires Android into `src/CMakeLists.txt`.
- The official 3.5.1 source tree has no `src/android_window.c` or
  `src/android_init.c` at that release commit.
- The fork's Android backend includes MojoExec in the monitor, EGL/context,
  Android initialization and JNI Gradle dependency paths.

Therefore 3.5.1 is a useful candidate baseline for the common GLFW core, but
it is not a drop-in replacement for the Android fork. The migration must
reconstruct and own an Android platform backend (or deliberately retain a
clearly attributed downstream backend) and then reapply VOID's loader,
surface lifecycle, input, monitor and GLES integration. Do not change the
submodule to official GLFW 3.5.1 until that backend exists and is validated.

Sources:
- Official release notes: https://www.glfw.org/docs/latest/news.html
- Official 3.5.1 source commit:
  https://github.com/glfw/glfw/commit/d9d6f0f1f967807ffade6598ea9a631ebaf37a56
- Official release explanation:
  https://github.com/glfw/glfw/issues/2758
