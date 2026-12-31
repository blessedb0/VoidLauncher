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


## Second implementation — isolated and testable EGL swap instrumentation

### Engineering change

The original instrumentation was embedded directly in the large Android `CMakeLists.txt` through two unverified `string(REPLACE)` operations. It has been moved into the VOID-owned `patches/apply-glfw-egl-swap-counter.cmake` script.

The helper now:
- Requires the pinned GLFW `egl_context.c` source to exist.
- Detects partial marker states and fails instead of silently accepting a partially patched source.
- Requires exactly one reviewed `#include <assert.h>` anchor and exactly one target `eglSwapBuffers` call before modifying source.
- Verifies both instrumentation markers after replacement.
- Is idempotent: a complete prior application is accepted without rewriting the source; partial application is rejected.
- Preserves the normal build path with the original EGL call and no profiler clock calls when `VOID_ENABLE_FPS_COUNTER` is disabled.
- Keeps instrumentation opt-in and reports successful EGL swaps/s, not displayed FPS.

The Android CMake file now includes the helper rather than carrying the source-rewrite implementation inline.

### Regression coverage added

- Extended `check-glfw-provider-patch.sh` to apply the production helper twice against the exact pinned GLFW submodule, check the resulting diff, and verify both markers before applying the existing GLES/provider patches.
- Added `check-glfw-egl-swap-counter.sh`, which builds a minimal isolated GLFW-like fixture, applies the same production helper, verifies idempotency by comparing file hashes, compiles the transformed source with profiling disabled and enabled under `-Wall -Wextra -Werror -pedantic`, and uses a deterministic fake EGL/clock to assert that the metric reports two successful swaps when one of three swap attempts fails.
- Added the isolated compile/behavior test to `.github/workflows/void-native-provider-tests.yml`. The workflow path filters already cover the fixture script and now explicitly cover the production helper.

### Commits

- `30494431543c9d2710320b02a58991fcf81fec61` — move the EGL instrumentation out of the Android CMake file.
- `844259677e07b8583bae595e9cfc4059927ec52c` — add the idempotent production patch helper.
- `a491b83aba15e42f6f2458ddd5bb41e0bbe26183` and `8a40cf70bfede79edd4d8fb19e084e840b3165ea` — add and correct pinned-source idempotency validation.
- `902b0a8d3be7ffcbddd3e67ce6fbf22def6e3f4f` — include the helper in native workflow path filters.
- `4892d1f3fc4a68068b4c1e488185deac53f6b701` — correct the metric output newline escape.
- `8a61b1989c4333115116d58869aa83884b47d457` — add isolated compile and successful-swap behavior test.
- `cabac8d7803d3dde60a520e0f1962b6de602dc87` — execute the isolated test in native CI.

### Validation status

- Remote source review confirms the helper is included from Android CMake and the workflow executes the new fixture test.
- GitHub Actions run `52866314041` was observed queued for commit `cabac8d7`; it must complete successfully before the transformation and fixture are considered CI-validated.
- The earlier runs were cancelled by newer commits under the workflow's branch-scoped concurrency policy. Cancellation is not a test result.
- No local CMake execution, native compiler run, Android APK build, device test, or Minecraft render test was performed in this session.

## Current ownership and next engineering boundary

- Agent 1's dedicated `docs/AGENT_1_PROGRESS.md` is not present in the current repository tree. Mesa source build/pipeline work remains outside Agent 8's scope until its current handoff can be confirmed.
- Agent 6 continues to own runtime/JVM loading contracts; Agent 7 owns Activity/Surface lifecycle. Agent 8 will not change those contracts or EGL context lifecycle without reviewing their current implementations and coordinating shared-file ownership.
- The pinned GLFW source is a MojoLauncher fork. Its license header is retained. The new patch is a VOID-owned, separately traceable adaptation; GLFW is not removed or relabeled as VOID-owned upstream.


## Third implementation — transactional Vulkan driver configuration snapshots

### Finding

The previous Vulkan configuration setter independently allocated and published the driver library and search path. If allocation of one value failed while the other succeeded, the configuration could become a mixed pair (new library with old search path, or vice versa). The setters returned `void`, so JNI could not distinguish successful updates from allocation failure. That could make the selected Vulkan driver fail later during preload without a precise configuration-update diagnostic.

### Change

- Replaced independent snapshot updates with an allocate-before-lock transaction for the driver library/search-path pair.
- Both new values are allocated before publication. If either allocation or mutex acquisition fails, temporary allocations are released and the previous complete pair remains active.
- Published snapshots remain immutable and are not freed while readers may retain pointers returned by `void_runtime_get_vulkan_config()`.
- Same-value updates are successful no-ops and release their temporary copies.
- QGL configuration path updates now return status and preserve the previous path if allocation or mutex acquisition fails.
- JNI setters log a bounded error when a configuration update is rejected instead of silently continuing with stale configuration.
- Updated the native configuration test to assert setter success and idempotent same-value updates; NULL continues to explicitly clear settings.

### Files

- `app_void/src/main/jni/voidruntime/void_runtime_vulkan_config.c`
- `app_void/src/main/jni/voidruntime/void_runtime_vulkan_config.h`
- `app_void/src/main/jni/voidruntime/void_runtime_vulkan_config_jni.c`
- `app_void/src/test/native/void_runtime_vulkan_config_test.c`

### Commits

- `eb61832aa947ad160f89be19536f304b0620e121` — transactional immutable config snapshots.
- `4288d1c1aa7d5dceabaec00436333a603b86365a` — status-returning setter API.
- `d00abe1a091598ea70d1aa22a77c8c98e4a84f60` — JNI diagnostics on rejected updates.
- `b2d873bdc63229825c0238c30ca9cbf0a1f9dcaf` — setter result/idempotency regression assertions.

The native host test workflow run `52866574148` was observed queued for commit `b2d873bd`. No test pass is claimed until its job and all steps complete successfully.


### Vulkan preload failure containment

A follow-up review found that merely logging a rejected config update still allowed the JNI preload path to read the previous snapshot. The JNI bridge now serializes both driver/QGL updates and Vulkan preload through the same mutex, tracks failed update state independently, and refuses Vulkan preload while either selected configuration update remains uncommitted. A later successful update clears only its corresponding failure state. This prevents a failed Turnip/QGL configuration write from silently selecting a stale driver or the system loader.

Commit: `18a4e26970aff72644d38d3a329cac39d514bb9e`.

The Android/JNI path is source-reviewed only; the native host workflow does not compile this Android-specific JNI translation unit. Integrated Android compilation is still required.


## Fourth implementation — make compatibility fallbacks observable

The Agent 4 graphics audit confirmed that GLFW still has an intentional MojoExec compatibility dependency: isolated EGL and custom Vulkan acquisition in `void_glfw_android_loader_bridge.inc` can fall back to the legacy loader when the VOID provider cannot satisfy those explicit modes. The pinned GLFW CMake file also still requires the MojoExec target. Removing that link before migrating those live fallback call sites would break supported compatibility paths.

The EGL and Vulkan fallback branches now emit startup-only diagnostics containing the VOID provider failure reason before invoking the legacy compatibility loader. This preserves existing fallback behavior while making provider failures visible instead of silently masking them. The provider integration regression script now asserts both diagnostic markers in the patched GLFW Android initialization source.

Files:
- `app_void/src/main/jni/patches/void_glfw_android_loader_bridge.inc`
- `app_void/src/test/native/voidruntime_adapter/check-glfw-provider-patch.sh`

Commits:
- `3371fe91a9aa3c510feac41dbb40fee2c8b43213` — add explicit EGL/Vulkan fallback diagnostics.
- `e22cdedb5b4bb30a073b956bec34f0765df29141` — correct C string escapes in the diagnostics.
- `e549e4e5af9c18c387aee52f411822c4155be258` — assert the fallback diagnostic markers in the GLFW patch test.

The GLFW-to-MojoExec CMake dependency remains deliberately retained for now: the two fallback call sites are still active, and the Android integration must be built and tested before their compatibility contract can be removed. No MojoExec dependency was deleted.


## Fifth implementation — serialize shared GLFW source migration

The Android CMake project configures native targets per ABI while all ABI configurations share the same checked-out GLFW submodule. The existing MojoExec source migration already had a configure lock, but the GLFW transformations did not. Concurrent CMake configure processes could therefore read and rewrite the same GLFW source files at overlapping times, risking lost transformations or partially patched source.

Added a dedicated `.void-glfw-patch.lock` around the entire GLFW source-patching section in `app_void/src/main/jni/CMakeLists.txt`. The lock is explicitly released immediately after the final GLFW provider patch and before `add_subdirectory(glfw)` target generation. This serializes only the shared source mutations rather than holding the lock through the entire configure/build.

Commits:
- `51c598d8a7a3aea9ba213df6b964962379da6991` — acquire a process-scoped GLFW patch lock before the first source rewrite.
- `37ce9d023542ab7009fd3035256cd572a0d54d57` — release after all GLFW source transformations are complete.

This is a build-race prevention change; it does not modify GLFW runtime behavior. It requires Android CMake configure validation under the multi-ABI workflow.


## Sixth implementation — fix mmap failure detection in the retained Vulkan fallback

Agent 4's graphics audit identified a reachable memory-safety defect in the retained MojoExec custom Vulkan compatibility fallback. Its `patch_elf_soname()` called `mmap()` and treated a NULL pointer as failure, although POSIX reports mapping failure as `MAP_FAILED`. The next `read()` could therefore write through the invalid `MAP_FAILED` address if the fallback mapping failed.

A separate, narrowly scoped VOID patch now changes the guard to `target == MAP_FAILED`. It does not modify the larger Agent 1-owned MojoExec migration patch. The production CMake applies it under the existing shared MojoExec patch lock, detects an already-applied state, fails clearly if the pinned source no longer matches, and verifies the resulting source marker. The native patch-validation script applies the same patch after the main migration patch and checks the guard plus `git diff --check`.

Files:
- `app_void/src/main/jni/patches/mojoexec-nsbypass-mmap.patch`
- `app_void/src/main/jni/CMakeLists.txt`
- `app_void/src/test/native/voidruntime_adapter/check-mojoexec-runtime-patch.sh`
- `.github/workflows/void-native-provider-tests.yml`

Commits:
- `f211d8a3f86c38edd8714b8dd2d2050ab27b2955` — initial isolated patch.
- `901c88f633b71cf4f82e0d8c0f80a033bd8ee6f8` — correct unified-diff hunk bounds.
- `30505c93597eea6cec274ac1cd19b9792f33890b` — apply the patch during Android CMake configuration and enforce the invariant.
- `1f99696483c3ca7bc1035fcb96e033a8d760729d` and `460ece614b74721ff53c7a5a70c3d52e018719d8` — add and correct pinned-source patch validation.
- `01a903cfd1d581f231da0441630801b2ccf42e57` — include the patch in native workflow path filters.

This corrects the mmap failure sentinel only. It does not remove the legacy ELF patcher or the MojoExec fallback. The patch-application test and Android compilation remain pending; no fault-injection or device reproduction has been performed.


### Native CI findings and harness corrections

The native host workflow reached the Vulkan configuration, provider and Android-namespace ELF tests after the NUL-literal correction. Those three test executables passed. The next host executable failed at link time because `void_runtime_loader_api.c` calls `void_runtime_vulkan_acquire_handle()`, but the GLES-client host-test link command omitted `void_runtime_vulkan_loader.c`. Added the missing production translation unit to that host-test link command.

Commits:
- `647b9b7f4079d4502c9397f8b00f075068847381` — correct four multi-character NUL test literals in the Android namespace regression test.
- `f5a17f45f14eb2442c9db2890e517cdf9a40e4e4` — link the Vulkan loader implementation into the host test binary.

The subsequent native run is queued; the host suite has not yet passed end-to-end. The first run's failure was a test-source literal error; the second exposed a missing test-link input. Neither result establishes Android or device compatibility.


### Native CI: provider suite passed; swap-anchor guard corrected

The native run `52867743589` completed the entire `run-host-tests.sh` suite successfully after the missing Vulkan loader source was added. The GLFW provider patch then exposed a CMake list-counting edge case: the regex match included the C statement's trailing semicolon, which CMake interpreted as a list delimiter and counted as an extra empty list item under CMP0007 NEW. The production helper now counts the function-call anchor without including the semicolon, while the actual source replacement still matches the complete statement including its semicolon.

The subsequent run for commit `5019916917715d8315e17ef4e52ecac8087ca15b` is queued. The earlier run `52867858514` was blocked by this false-positive anchor count; the new check has not yet passed CI.


### Native provider/graphics workflow — passed

GitHub Actions run [`52867950387`](https://github.com/blessedb0/VoidLauncher/actions/runs/52867950387), for commit `5019916917715d8315e17ef4e52ecac8087ca15b`, completed with **success** across every job step:
- VOID provider/adapter host test binaries, including Vulkan config, provider, ELF namespace, GLES client, GLFW adapter, loader API, Vulkan hook and fopen hook tests.
- GLFW pinned-source provider patch application.
- EGL swap instrumentation: production helper application, idempotency, strict compile with profiling disabled/enabled, and deterministic assertion that only successful swaps are counted.
- SDL provider compatibility patch validation.
- MojoExec-to-VOID namespace patch validation, including the new `MAP_FAILED` patch application.

This is host-side and patch-integration validation only. It does not prove Android NDK compilation, AAR/APK packaging, EGL/Vulkan driver initialization, Minecraft startup, or physical-device rendering.


## Seventh implementation — prevent redundant GLFW source rewrites between ABI builds

A follow-up race review found that the new patch lock alone was not sufficient: several root-CMake and provider-patch paths still called `file(WRITE)` on already-patched GLFW files during every ABI configure. A second ABI configure could therefore rewrite an identical file after the first ABI had released the patch lock and started compiling.

Changed the GLFW monitor, EGL context and provider-loader transformations to snapshot their original file contents and write only when the transformed content differs. The isolated EGL helper already writes only on first application. The shared GLFW patch lock is released only after all source transforms have completed, and later ABI configurations now leave already-patched files untouched.

Files:
- `app_void/src/main/jni/CMakeLists.txt`
- `app_void/src/main/jni/patches/apply-glfw-provider-loader.cmake`

Commits:
- `b114fdbbf2594235c05af125382859d8469501ea` — write provider-patched GLFW sources only when content changes.
- `5d366922d9b3faf2210b7a53480664c8e9ab9105` and `7ad95725db71fbf8590d69c64c5ed5e4820113a6` — guard root-CMake GLFW rewrites for monitor identity, display metadata and EGL context patches.

This reduces cross-ABI source mutation risk; the Android multi-ABI configure/build still needs to complete to validate the lock and write guards in the real Gradle flow.


### Native integration rerun — passed after write-guard changes

GitHub Actions run [`52868223358`](https://github.com/blessedb0/VoidLauncher/actions/runs/52868223358), for the GLFW source write-guard batch, completed with **success**. The native host tests, pinned GLFW provider patch, isolated EGL swap-counter compile/behavior test, SDL patch validation and MojoExec namespace/mmap patch validation all passed.

The Android build runs created during this interval were repeatedly cancelled by newer pushes from concurrent project work before reaching build steps. Therefore the CMake multi-ABI lock and Android JNI/configuration changes still lack an integrated Android build result. No APK or device-rendering validation is claimed.


### Android CI setup correction

The Android workflow for commit `3de3f888a546621ea947e0035b79ab7f8603fb8e` stopped before compilation because `yes | sdkmanager --licenses` ran under `set -o pipefail`. On a runner where licenses were already accepted, `sdkmanager` closed the pipe immediately and the `yes` process received SIGPIPE, incorrectly failing the step with exit code 1. The workflow now disables pipefail only for that license-acceptance pipeline, then restores it before the pinned NDK/CMake installation command. The actual sdkmanager command remains fail-fast.

Commit: `03d5defca873ba1e1e8faccb355dd85e1e5668fc`.

The corrected workflow must still complete its NDK installation and Android build; this change addresses the observed shell-pipeline failure, not a successful build result.


## Eighth implementation — pin superseded GLES renderer modules

The GLES client manager documented a process-lifetime module pin but contradicted that contract when the renderer path changed: both app-namespace and isolated-namespace preparation replaced the active handle and called `dlclose()` on the previous process-owned reference. GLFW/LWJGL or renderer code can retain resolved GL entry points beyond a context teardown, so switching renderer paths could unload a DSO while a cached function pointer remained reachable.

VOID now keeps each successfully prepared renderer DSO pinned for the process lifetime. The active path/handle still moves to the newly selected renderer, while the old process-owned loader reference is deliberately retained. This applies to both normal and isolated namespace clients; caller-owned GLFW references remain independently released as before.

Regression coverage now builds two distinct fake GLES DSOs, resolves a function from the first, releases the caller-owned reference, switches to the second renderer path, and calls the original function pointer. This fails if the first DSO was unloaded during the switch.

Files:
- `app_void/src/main/jni/voidruntime/void_runtime_gles_client.c`
- `app_void/src/test/native/void_runtime_gles_client_test.c`
- `app_void/src/test/native/voidruntime_adapter/run-host-tests.sh`

Commits:
- `8ccec35ebb6b410222224b99b6df6c9707004286` — retain superseded GLES modules in both namespace modes.
- `fde965aec3e3055689785bbce1b33383fb06e896` — add function-pointer lifetime regression test.
- `23f25a71e4639b1615ba2f7f945d7e879941e818` — build the second test DSO and pass both paths to the test.

The new regression has been added to the native host suite but has not yet been executed by CI.


### Native host regression — superseded GLES renderer pointers remain valid

GitHub Actions run [`52869400737`](https://github.com/blessedb0/VoidLauncher/actions/runs/52869400737), for commit `23f25a71e4639b1615ba2f7f945d7e879941e818`, completed with **success**. In particular, the expanded provider/adapter host test step passed with the two-DSO renderer-switch regression: a function pointer resolved from the first renderer remained callable after its caller-owned handle was released and a second renderer path was selected. The full native workflow also passed the GLFW provider patch, EGL instrumentation, SDL compatibility patch and MojoExec namespace/mmap patch checks.

This confirms the host-side DSO lifetime regression. It does not replace Android linker-namespace validation or a real renderer-switch test on device.


## Ninth implementation — test idempotency of the full GLFW provider integration

The host test previously checked that the provider CMake transformation applied cleanly and that expected markers existed, but it did not execute the full provider transformation a second time. Since Android Gradle can configure multiple ABIs against one shared GLFW checkout, repeatability is a build correctness requirement.

Extended `check-glfw-provider-patch.sh` to hash the complete GLFW working-tree diff after the first provider transformation, run the production CMake script a second time, and require the diff hash to remain identical. This detects duplicate insertions and unintended source rewrites across repeated ABI configuration.

Commit: `204be145813857fde90d965b2f24072b703e8981`.

The native provider workflow will execute this new check. The second-pass idempotency assertion has not yet been validated by CI.


### GLFW provider idempotency regression — root cause fixed

The new second-pass check correctly found that the production CMake patch was not fully idempotent. The EGL and Vulkan release transformations wrapped the retained non-Android `_glfwPlatformFreeModule(...)` line on every run, because that line remains inside the generated `#else` branch. Repeated ABI configuration could therefore nest duplicate preprocessor blocks.

The production script now checks the corresponding VOID release marker before applying each release transformation. The first pass still replaces the upstream call; subsequent passes leave the already-patched block unchanged.

Failing evidence: native run `52869677473`, job `163671676864`, step “Validate GLFW provider patch against pinned source”. The provider/adapter host test step passed before this failure, including the GLES renderer DSO lifetime regression.

Fix commit: `1d895513d288c15010aed0e92fdd6519236c01db`.

The updated second-pass idempotency test must pass in the next complete native workflow before this fix is considered validated.


### GLFW provider idempotency regression — passed

GitHub Actions run [`52869780481`](https://github.com/blessedb0/VoidLauncher/actions/runs/52869780481), for commit `1d895513d288c15010aed0e92fdd6519236c01db`, completed with **success**. The production GLFW provider integration now passes a strict second-application test: the complete GLFW working-tree diff is byte-identical after the second CMake invocation. The same run also passed the native provider/adapter suite, EGL swap instrumentation test, SDL compatibility patch and MojoExec namespace/mmap patch validation.


## Tenth implementation — make optional EGL timing safe on 32-bit ABIs

The opt-in EGL swap-rate profiler calculated nanoseconds in C `long`. Android's 32-bit ABIs use a 32-bit `long`, so a single interval longer than approximately 2.147 seconds could overflow before the one-second reporting threshold was checked. A paused/stalled render thread could therefore suppress or corrupt a profiling sample on armv7.

The elapsed interval is now computed in signed 64-bit arithmetic using `int64_t` and `INT64_C(1000000000)`. The deterministic host fixture now advances its monotonic clock by 2.4 seconds per successful sample and expects the correct `0.8 EGL swaps/s` result, exercising an interval beyond the 32-bit signed-long range. Normal builds remain free of the profiling clock call and its additional header.

Commits:
- `df21a5787d22fdda91f8f3813a4c80ef1206f588` — use 64-bit elapsed time arithmetic.
- `67d2b80cd28dc3ebd2e4ffd4653d681ba18d2944` — add long-interval regression coverage.

The isolated profiler compile/behavior test must pass in the next native workflow. No physical-device profiling has been performed.


### EGL profiler 32-bit interval regression — passed

GitHub Actions run [`52869954317`](https://github.com/blessedb0/VoidLauncher/actions/runs/52869954317), for commit `67d2b80cd28dc3ebd2e4ffd4653d681ba18d2944`, completed with **success**. The isolated EGL instrumentation test compiled and passed with a synthetic 2.4-second interval, confirming the 64-bit elapsed-time calculation reports the expected successful-swap rate rather than overflowing a 32-bit `long`. The full native provider workflow also passed provider/adapter tests, GLFW patch idempotency, SDL patch validation and MojoExec namespace/mmap validation.


## Eleventh implementation — keep active validation runs alive during parallel agent pushes

The repository's Android, Mesa integration-candidate, native provider and Java unit-test workflows all used `cancel-in-progress: true` on the shared `void-launcher` branch. With several agents committing independently, each push cancelled an in-flight build before it reached compilation or packaging. This repeatedly prevented integrated Android and Mesa validation from finishing, even when the workflow itself had no failure.

Changed all four workflows to `cancel-in-progress: false`. GitHub concurrency still permits only one active run and one pending run per workflow/ref; newer pending runs replace older pending runs, while the active validation is allowed to finish. This prevents continuous commits from killing the current build without accumulating an unbounded queue of stale builds.

Commits:
- `c869f117eb180099f1ce550ca22d88a886cb17fe` — Android workflow.
- `6bcb1c50446b40a3f3e602f78a373a669f378e84` — Mesa integration candidate workflow.
- `79cd84bd3faa417effc916ec270b95b0c2263f53` — native provider host workflow.
- `85d53ac28d62eda021c68f08ad2c68b2b6048c89` — Java unit-test workflow.

The next active Android/Mesa/native runs should now be able to complete despite further pushes. This is a CI scheduling change, not evidence that an APK or Mesa runtime has passed validation.


## Twelfth implementation — remove the GLFW EGL context's remaining MojoExec dependency

A source-level comparison of pinned GLFW and the actual CMake migration showed that `egl_context.c` still carried a direct `mojoexec.h` include and stale MojoExec fallback diagnostics even though its EGL/GLES module acquisitions and CPU-affinity call had been redirected to VOID-owned APIs. The test harness also applied an older standalone GLES patch that production CMake no longer applies, so it was not faithfully representing the production patch sequence.

The provider CMake integration now:
- Retains the VOID-owned GLES client and affinity headers.
- Replaces the remaining GLES fallback acquisition with the VOID client API.
- Removes the obsolete `mojoexec.h` include from GLFW's EGL context source.
- Rewrites the legacy fallback comments/diagnostics and rejects any remaining MojoExec token in the final EGL context source.
- Keeps the explicit compatibility fallback in `android_init.c` untouched, where MojoExec remains intentionally available for legacy isolated EGL/custom Vulkan paths.

The GLFW provider test now reproduces the production affinity migration directly instead of applying the obsolete standalone GLES patch, then asserts that the transformed `egl_context.c` has no MojoExec references and that the provider transformation is idempotent.

Commits:
- `9b28801934d3ab5914d388cda7315a99753319c3` — remove the GLFW EGL context legacy header and diagnostics.
- `70ae41988a97dd572d65115dd690ef319f411be7`, `cf04fde006b21751a77851bd75a931d7128f46c6`, `2c8f1966ac473751fd3fbfd1d5baef39dce37d54`, `185d2c9401a521f198fc165d966ae4ed72fea9d1` — correct and harden residual diagnostic/header removal.
- `dc014ff1e8ee289d245f542c296128ef25d0487b`, `88ceecb1cc878b0916db77b6b0e92fffb5b4a6d7`, `8e0c33e61b8499191fe2cad725fbfac757efe2ad`, `ed81488ba453751c06bcccb7f9b8a57f9d8851fe`, `3745c566383809c44c35c75a30c9af6d1adda5e4` — align the pinned-source test fixture and enforce the no-MojoExec invariant.

GitHub Actions run [`52871020791`](https://github.com/blessedb0/VoidLauncher/actions/runs/52871020791) completed with **success** across the native provider/adapter suite, the no-MojoExec GLFW EGL context check, EGL profiler, SDL patch and MojoExec compatibility patch validation. This is host-side source/patch validation; Android NDK compilation and device renderer initialization remain separate gates.


### GLFW dependency boundary validation — expanded and passed

The production-order host fixture now also applies `glfw-gles-env.patch` and asserts that the Android window backend and Vulkan source contain no unexpected MojoExec references. The Android initializer is intentionally excluded from this prohibition because its bridge still contains the explicitly retained legacy compatibility fallback for isolated EGL/custom Vulkan loading.

GitHub Actions run [`52871243108`](https://github.com/blessedb0/VoidLauncher/actions/runs/52871243108), for commit `24d3c17741f4d84cb5ab6a28cfb7d3fd4f9cee07`, passed the complete native provider workflow, including the expanded GLFW dependency-boundary assertions. The native workflow path filter now also watches `glfw-gles-env.patch`, ensuring future changes to that production patch trigger the same validation.
