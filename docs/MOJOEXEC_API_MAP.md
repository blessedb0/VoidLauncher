# MojoExec API and native coupling map — 2026-12-28

## Exact source pin

- Repository: https://github.com/MojoLauncher/mojoexec
- Revision: `9ec4b836e93900135bad823eaac16ebc81cf6b98`
- Java binding: `jni_bindings/src/main/java/git/artdeell/mojoexec/MojoExec.java`
- Public C header: `include/mojoexec.h`
- Main implementation: `mojoexec.c`
- Vulkan implementation: `vulkan_loader.c`
- Namespace helpers: `driver_helper/nsbypass.c`
- Build targets: `mojoexec`, `linkerhook`, and arm64-only `fopenhook`.

## Java JNI surface

| Method | Native implementation | Responsibility | Replacement risk |
|---|---|---|---|
| `prepareEgl(String, boolean, boolean, int)` | `mojoexec.c` | Copies EGL path, optionally obtains the primary linker namespace and preloads EGL. Legacy GLES/version arguments are retained for JNI compatibility but ignored; GLES selection is owned by VOID process configuration. | Critical: Android linker namespace and load order. |
| `setDisplayParams(int,int,float)` | `mojoexec.c` compatibility JNI shim | Forwards to `void_runtime_set_display_params`; the active app caller uses `VoidRuntimeBridge`. | VOID-owned display state. |
| `setNativeLibraryDir(String)` | `mojoexec.c` compatibility JNI shim | Forwards to `void_runtime_set_native_library_dir`; the active app caller uses `VoidRuntimeBridge`. `utils.c` reads the VOID provider. | High: namespace search path and lifetime. |
| `configureCustomVulkanDriver(String,String)` | `vulkan_loader.c` compatibility JNI shim | Forwards driver library/search path to `void_runtime_vulkan_config`; active app caller uses `VoidRuntimeBridge`. | Critical: custom driver namespace and linker hook. |
| `setQglConfigPath(String)` | `vulkan_loader.c` compatibility JNI shim | Forwards the Qualcomm config path to `void_runtime_vulkan_config`; active app caller uses `VoidRuntimeBridge`. | High: arm64-specific fopen hook behavior. |
| `preloadVulkan()` | `vulkan_loader.c` | Attempts custom driver initialization. | Critical: driver loading and fallback semantics. |
| `setUseBigCoreAffinity(boolean)` | `mojoexec.c` compatibility JNI shim | Forwards to `void_runtime_set_big_core_affinity_enabled`; MojoExec no longer builds `affinity.c`. | VOID-owned affinity implementation. |

## C ABI consumed by GLFW

The VOID patch removes `mojoexec_renderspec_t`, `mojoexec_renderspec`, `mojoexec_native_dir` and `mojoexec_make_bigcore_affine()` from the built MojoExec interface. The remaining GLFW-facing C ABI is limited to:
- `mojoexec_acq_vulkan_handle()`.
- `mojoexec_acq_egl_handle()`.

The primary namespace path is supplied by `void_runtime_get_native_library_dir()`. Display metadata, GLES context selection and CPU-affinity state are owned by `voidruntime`. SDL's Android EGL acquisition now calls `void_runtime_loader_open_egl()` and its context-current affinity hook calls `void_runtime_make_big_core_affine()`; SDL no longer links to or includes MojoExec in the patched build.

GLFW's Android monitor mode now reads dimensions and refresh rate from the VOID-owned display state. Android context creation now reads `VOID_FORCE_GLES_CONTEXT` and `VOID_GLES_VERSION` from process environment, set by `GameRenderer.setupEnvironment()` before `maybeSetupRenderer()`. The pinned GLFW `android_window.c` no longer includes `mojoexec.h` or reads `force_gles_context` / `override_major_version`. The pinned MojoExec patch removes the render-spec type and globals from the built header and implementation. `egl_context.c` and Android Vulkan initialization still consume the two remaining MojoExec loader functions.

## SDL native consumers migrated to VOID

The pinned SDL source contains two MojoExec integration points. The app's CMake patch now rewrites the SDL consumers before compiling. Ordinary app-namespace EGL and system Vulkan use VOID-owned loader APIs; isolated EGL and custom Vulkan keep the established MojoExec compatibility route so their namespace and hook behavior is not silently replaced by an app-namespace `dlopen` fallback:

- `src/video/SDL_egl.c`: removes `mojoexec.h`, the MojoExec render-spec reads and `mojoexec_acq_egl_handle()`. SDL reads `VOID_FORCE_GLES_CONTEXT` / `VOID_GLES_VERSION` and calls `void_runtime_loader_open_egl()` twice to obtain two caller-owned EGL/GL references. Each returned reference is paired with SDL's normal unload path.
- `src/video/android/SDL_androidgl.c`: replaces `mojoexec_make_bigcore_affine()` with `void_runtime_make_big_core_affine()`, which respects the VOID affinity preference.

`SDL3-shared` includes the VOID runtime headers and links to the generated `libvoidruntime.so` path. The generated-path link is required because SDL exports its CMake target without exporting the internal VOID runtime target. The SDL build retains the MojoExec include/link only for those explicit compatibility cases; ordinary EGL/system Vulkan no longer use its acquisition functions.

The new process-wide `void_runtime_loader_api` uses the VOID GLFW loader adapter to validate the configured provider and returns caller-owned references. Its current isolated-namespace path still reports unsupported until the independent Android namespace backend is implemented. Therefore, SDL's app-namespace EGL path is source-decoupled, but System ANGLE and custom Vulkan remain on the existing compatibility path elsewhere in the launcher. Integrated Android build and device validation are still required.

## Internal behavior that must be preserved or deliberately redesigned

### EGL
- Stores the Java EGL path in native-owned memory.
- If namespace bypass is requested, obtains the primary namespace first.
- Opens EGL with `RTLD_LOCAL | RTLD_NOW`, either through `android_dlopen_ext` in the primary namespace or ordinary `dlopen`.
- Only sets forced GLES fields after successful preload.

### Android linker namespace
- The VOID-owned `void_runtime_android_namespace` module now attempts to resolve `android_create_namespace` and `android_link_namespaces` from `libdl_android.so`, creates the isolated namespace and links the platform support libraries, then loads through `android_dlopen_ext`. SDL, GLFW and the renderer bootstrap prefer this VOID path for isolated EGL; the pinned MojoExec namespace locator remains as a compatibility fallback when the platform symbols cannot be resolved or namespace linking fails. This is version-sensitive Android behavior; do not replace it with a plain `dlopen` wrapper.

### Vulkan
- Supports system Vulkan fallback.
- For custom drivers, creates a driver namespace when a custom path is supplied.
- Loads linker hook support and uses a uniquely named Vulkan loader copy to avoid SONAME collisions.
- On arm64, can install a QGL config fopen hook.
- The native path contains project-specific symbols and logging, including `libmjlvlk.so` and `app__pojav_linkerhook_pass_handles`; these need provenance and redesign, not blind string replacement.

## Safe replacement order

1. Replace the display render-spec data with a VOID-owned struct and accessors, after confirming every GLFW read/write.
2. Replace native library path storage and lifecycle with a VOID-owned API, while retaining the exact namespace search behavior until independently implemented and tested.
3. Move EGL loading behind a VOID-owned API only after Android linker namespace behavior and error semantics are covered by tests.
4. Move custom Vulkan driver configuration, QGL override and preload logic as a separate workstream.
5. Remove old Java JNI bindings, C symbols, CMake target and submodule only after all call sites and dynamic symbols are gone.

Do not copy the source into a new VOID file and merely rename symbols. For any adapted source, retain required license notices and clearly document provenance. For clean-room replacements, use independently derived requirements and tests.

## Validation required

- All supported Android ABIs compile.
- EGL load with and without namespace bypass behaves correctly.
- LTW and GL4ES start.
- Mesa/Zink/Turnip paths tested only on supported hardware.
- F3 monitor dimensions and refresh rate remain correct.
- Renderer native-library search paths remain correct.
- No unresolved JNI/native symbols.
- No regression in Minecraft startup, surface recreation or exit.

## Current status

`VoidGLESRenderSpec.setupRenderer()` now registers the selected EGL path and namespace policy through `VoidRuntimeBridge.configureEglLibrary()` for every provider. Native GLES and External ANGLE use VOID-owned GLES-client loading and the process-wide `void_runtime_loader_api`; the SDL Android EGL path also uses that API and no longer links MojoExec. SDL's context-current affinity hook now calls `void_runtime_make_big_core_affine()`. `MojoExec.prepareEgl()` remains active only for providers requiring an isolated linker namespace (currently System ANGLE). The custom Vulkan driver path now uses the VOID namespace provider and VOID unique-SONAME loader first; MojoExec remains the fallback for unique loading, custom driver hook setup and QGL interception. GLFW's Android adapter uses VOID for the app-namespace EGL and system Vulkan paths, but its isolated/custom fallback remains MojoExec. The process-wide VOID loader API can open app-namespace EGL and system Vulkan modules with caller-owned references; isolated namespace loading is not implemented yet. Custom Vulkan driver configuration and QGL path, like display metadata, native-library path, GLES selection and CPU affinity, are VOID-owned. Legacy JNI entry points remain as compatibility shims into `voidruntime`; the MojoExec render-spec struct/global and original affinity source are removed from the patched build. The Android namespace helper, System ANGLE isolated path, custom Vulkan loader and linkerhook remain third-party and have not been replaced.


## Follow-up: display mode state moved to VOID (2026-12-25)

The app call site for `setDisplayParams(int,int,float)` uses `VoidRuntimeBridge.setDisplayParams`. The VOID JNI bridge stores width, height and refresh rate in a mutex-protected process state; GLFW Android monitor code reads a snapshot through `void_runtime_get_display_params()`.

The pinned MojoExec patch removes the render-spec structure/global from the built interface. Its legacy `setDisplayParams` JNI symbol is retained only as a compatibility shim forwarding to VOID state; it no longer writes MojoExec-owned fields.

Validation: source-level review only; clean build and Android device test pending.


## GLES context selection decoupled from MojoExec (2026-12-25; pending validation)

The renderer setup order is enforced in `GameRunner.launchGame()`: `JREUtils.setGameEnvironment()` applies version/mod variables first, then `gameRenderer.setupEnvironment(activity)` applies renderer variables through Android `Os.setenv`, so the selected renderer's GLES requirements take precedence before `maybeSetupRenderer()` calls native EGL preparation. Based on that caller ordering, GLFW no longer needs MojoExec's process-global GLES render-spec fields. A VOID-maintained patch removes the MojoExec header and reads the already-exported `VOID_FORCE_GLES_CONTEXT` / `VOID_GLES_VERSION` values instead. This does not replace MojoExec's EGL loader, linker namespace, Vulkan driver handling, or native library path behavior.

The old `MojoExec.prepareEgl` GLES/version parameters remain in the Java/JNI signature for compatibility but are ignored by the patched native implementation. GLFW reads `VOID_FORCE_GLES_CONTEXT` and `VOID_GLES_VERSION`, set by the renderer before native EGL setup. A clean Android build and LTW/GL4ES/Mesa regression tests are required before considering this migration validated.


## VOID-owned native state migration (2026-12-25; source-level, pending build)

The pinned MojoExec patch removes the render-spec type/global and native-library-directory global from the built interface. `utils.c` obtains the namespace search path from `void_runtime_get_native_library_dir()`; the app sets it through `VoidRuntimeBridge.setNativeLibraryDir()`. The old MojoExec JNI setter remains only as a compatibility adapter into the same VOID state.

The MojoExec build no longer compiles `affinity.c`. The old affinity JNI entry point, if called by legacy code, forwards to `void_runtime_set_big_core_affinity_enabled()`. The old display setter similarly forwards to VOID display state. The remaining active MojoExec operations are EGL preparation, custom Vulkan driver configuration, QGL config path and Vulkan preload. Their loader implementations are still third-party and not yet replaced.

The patch is applied with `git apply --unidiff-zero` against the exact pinned submodule revision and guarded by reverse-check / forward-check logic. No clean native build or Android device validation has been run. Keep the independence estimate at 23% until that validation succeeds.


## Vulkan configuration state moved to VOID (2026-12-25; source-level, pending build)

The active `GameRenderer` path now calls `VoidRuntimeBridge.configureCustomVulkanDriver()` and `VoidRuntimeBridge.setQglConfigPath()`. The new `void_runtime_vulkan_config` module owns the driver library name, search path and optional QGL config path behind a mutex-protected snapshot API. The patched `vulkan_loader.c` reads that VOID state; legacy MojoExec JNI setters forward to the same provider.

The custom driver namespace is now named `void-runtime-vulkan-driver`, and the isolated Vulkan loader SONAME is `libvoidvk.so` (12 bytes, matching `libvulkan.so`, as required by the existing ELF SONAME patcher). This changes internal names only; the loader still relies on MojoExec's namespace, hook and dynamic-loading implementation. The remaining active MojoExec runtime paths are isolated-namespace EGL/System ANGLE and custom Vulkan driver loading. Native GLES/External ANGLE use the VOID-owned GLES client loader; the system Vulkan preference uses GLFW's normal `libvulkan.so` loader. The remaining MojoExec paths are still pending replacement.

No build or device validation has been run. The independence estimate remains 23%.


## VOID-owned GLES client loading for app-namespace providers (2026-12-25; implementation pending validation)

The active GLES render-spec path now routes providers with `requiresNamespace() == false` through `VoidRuntimeBridge.prepareGlesClient()`. The new `void_runtime_gles_client` module opens the selected renderer client library (`libltw.so` or `libgl4es_114.so`) with `dlopen(RTLD_LOCAL | RTLD_NOW)`, retains the handle for process lifetime, and exposes it to the pinned GLFW Android backend. GLFW checks the VOID handle before falling back to MojoExec. Providers that require an isolated namespace (currently System ANGLE) continue through `MojoExec.prepareEgl()` unchanged.

This is a bounded replacement of the ordinary GLES client preload path, not a replacement for Android linker namespaces or the EGL provider itself. It deliberately preserves the System ANGLE path and the existing Vulkan backend. A clean build must verify the patch applies to the pinned GLFW revision, all ABIs compile, native symbol resolution succeeds, and Native GLES / External ANGLE / System ANGLE startup behavior remains intact. Host validation: the GLES-client C module compiled with `-std=c11 -Wall -Wextra -Werror` and a smoke test passed for null/empty paths, successful `dlopen`, idempotent repeated loading, and preservation of the existing handle after a failed load. This does not validate Android NDK/JNI integration, the GLFW patch application, ABI builds, or renderer startup on a device; do not count the migration as complete until those checks pass.


## VOID-owned system Vulkan selection (2026-12-25; pending Android validation)

The VOID Vulkan configuration state now exposes `void_runtime_has_custom_vulkan_driver()`. GLFW's Android loader hook returns `NULL` when no custom driver was configured, allowing its existing standard loader path to open Android's `libvulkan.so`. When a custom driver is configured, the hook retains the MojoExec isolation path. The app's `GameActivity` calls `GameRenderer.overrideVulkanDriver()` only when the system-driver preference is disabled, so the config state is the authoritative switch. Custom driver behavior is intentionally unchanged. This is a bounded removal of MojoExec from the system-driver path, not a replacement for custom Vulkan isolation. Build and device validation remain required.


## VOID Android namespace provider — 2026-12-28

A new VOID-owned module, `void_runtime_android_namespace.c`, now resolves the Android namespace entry points at runtime and owns namespace creation and `android_dlopen_ext` loading. The MojoExec patch routes primary EGL and custom Vulkan namespace creation through this provider first, then falls back to the pinned compatibility implementation if symbol resolution or namespace linking fails. This is source-level implementation only until the integrated Android build and device renderer paths validate it; the platform API is private and varies by Android release.

The custom Vulkan unique-loader SONAME was corrected from `libvoidvulkan.so` to `libvoidvk.so`. The legacy ELF patcher requires the replacement SONAME to have exactly the same length as the original `libvulkan.so`; the former value was longer and would have caused the custom-driver preload path to fail before loading the private loader. Host patch-validation now checks the equal-length invariant.


## Isolated EGL routed through VOID first — 2026-12-28

`VoidGLESRenderSpec` now asks `VoidRuntimeBridge.prepareIsolatedEgl()` to preload System ANGLE through the VOID namespace provider. Only when that attempt fails does Java invoke `MojoExec.prepareEgl()` as the compatibility fallback. SDL and GLFW also try `void_runtime_loader_open_egl()` first and retain the MojoExec handle path only when VOID cannot acquire the isolated EGL module.

The process-wide loader API now opens isolated EGL directly in a cached VOID namespace and returns independent caller-owned references. App-namespace EGL and system Vulkan acquisitions reset their short-lived adapter after each operation, preventing a renderer configuration from a previous game session from being reused accidentally. Host tests cover app/isolated mode transitions, system Vulkan under isolated EGL, and fail-closed custom-driver behavior.

The native host tests pass. The integrated Android build and device validation for this latest isolated-EGL route are still pending.


## VOID unique Vulkan loader — 2026-12-28

A VOID-owned ELF SONAME patcher and Android FD-backed loader were added. It copies the system `libvulkan.so` into a memfd (or an unlinked cache file when memfd is unavailable), changes its `DT_SONAME` to `libvoidvk.so`, and loads that copy in the selected namespace with `ANDROID_DLEXT_USE_LIBRARY_FD`. The existing MojoExec unique-loader helper remains a compatibility fallback if the VOID implementation cannot load the copy.

Host tests now parse a real shared-library fixture, verify the SONAME mutation, and reject replacement names with a different byte length. Android NDK/device validation is pending.


## VOID Vulkan and QGL interposition hooks — 2026-12-28

The former MojoExec `linkerhook` and arm64 `fopenhook` targets have been removed from the patched MojoExec CMake build. The launcher now builds separate VOID-owned `libvoidlinkerhook.so` and `libvoidfopenhook.so` libraries. The Vulkan hook exports the Android loader interposition symbols and accepts the custom driver and platform namespace callbacks through a VOID setter. The QGL hook redirects `qgl_config.txt` through a VOID setter and uses the platform `fopen` callback supplied by the runtime.

The custom Vulkan orchestration in the patched `vulkan_loader.c` now loads the VOID hooks. The QGL hook is loaded by absolute path from the app native-library directory into the isolated driver namespace, avoiding the need to add the app library directory to the driver's general search path. Host behavior tests and the pinned-source patch test are in CI; integrated Android build and custom Turnip/QGL device validation remain pending.


## VOID custom Vulkan bootstrap — 2026-12-28

The new `void_runtime_vulkan_loader` module owns the custom-driver path end-to-end: it creates the primary and driver namespaces, loads the custom driver, configures the VOID Vulkan interposition library, optionally configures the arm64 QGL hook, creates the unique `libvoidvk.so` system-loader copy and returns caller-owned references. The platform `android_dlopen_ext` callback is captured from `libdl.so` before loading the interposition DSO, preventing recursive resolution. The hook is installed before loading the unique system Vulkan loader so its relocations bind to VOID's symbols.

GLFW, SDL and the LWJGL loader hook now call `void_runtime_vulkan_acquire_handle()` first for custom drivers and use `mojoexec_acq_vulkan_handle()` only if the VOID path fails. The legacy MojoExec custom-driver orchestration remains compiled as a compatibility fallback. Host tests cover the non-Android fail-closed contract and system-loader acquisition; Android build and real custom-driver/Turnip device validation remain pending.


## VOID Mesa renderer and isolated GLES client handoff — 2026-12-30

The active `VoidGameRenderer` now selects `VoidMesaRenderSpec` from the VOID renderer package. The old `MesaRenderSpec` remains only as a compatibility facade. Built-in Mesa, Zink, Freedreno gating, external Mesa and Legacy Zink setup are now routed through VOID renderer specifications. Zink and Legacy Zink preload the selected system/custom Vulkan loader through `VoidRuntimeBridge.preloadVulkan()`; the JNI layer retains a caller-independent loader reference and rejects changing an already-loaded custom driver configuration.

A deeper loader review found that isolated EGL setup previously did not prepare the corresponding GLES client. GLFW could therefore fall back to `mojoexec_acq_egl_handle()` without a configured legacy path; `dlopen(NULL)` could then return the main executable rather than a renderer library. The new path:
- creates/reuses the VOID isolated EGL namespace;
- loads the EGL provider and the GLES client in that same namespace;
- keeps a process-owned client reference and returns distinct caller-owned references to GLFW/LWJGL;
- routes LWJGL's `libGLMojo.so` request to the GLES client handle, not the EGL provider handle;
- keeps MojoExec as a compatibility fallback only when the VOID path fails, and makes the legacy EGL helper reject a null/empty path.

The direct Freedreno renderer is not advertised while the official Mesa package remains Zink/Turnip-oriented and does not include the required Gallium Freedreno/KGSL implementation.

Validation at this handoff:
- Native provider host tests: run `52781900899` passed, including isolated-client fail-closed behavior and pinned MojoExec patch application.
- Java unit tests: run `52782384099` passed.
- Integrated Android build and Mesa candidate build for commit `94ad8731`: in progress at the time of this note.
- No physical-device Minecraft launch, EGL/ANGLE, GL4ES/LTW, Mesa or Turnip runtime test has been claimed.


## VOID custom Vulkan caller routing — 2026-12-30

The generic void_runtime_loader_open_vulkan() entry point now delegates directly to void_runtime_vulkan_acquire_handle() instead of routing Vulkan through the generic provider backend. This distinction matters because the generic provider backend intentionally advertises only the system Vulkan loader; it does not implement Android custom-driver namespace loading. The VOID Vulkan loader owns the custom Turnip/QGL path, namespace creation, hook setup and libvoidvk.so acquisition.

As a result, callers using the shared VOID loader API (including the SDL Android Vulkan patch and LWJGL's libvulkan.so hook) now receive a caller-owned handle for either the system loader or the configured VOID custom loader. The JNI preload path already uses the same VOID-owned loader. The legacy MojoExec path remains a compatibility fallback in LWJGL if VOID acquisition fails; it has not been removed.

Source-level validation: the native host test harness already links void_runtime_vulkan_loader.c into void_runtime_loader_api_test, and that test checks system acquisition plus fail-closed custom-driver behavior on non-Android hosts. Android custom-driver execution, Turnip/Zink initialization and device validation remain unverified for this change.


## VOID JVM bootstrap and native loader boundary — 2027-01-01

A fresh source-level audit of the active Java/JNI/CMake path establishes the following boundary:

| Layer | Current implementation | Independence status |
|---|---|---|
| Java controller | `VoidJvmController` | VOID-owned Java API; still loads `libmojort.so` and `libvoidruntime.so` |
| JVM bootstrap JNI | `jre_launcher/jre_launcher.c` | Exports `VoidJvmController.nativeLoadJVM`, `nativeTransferArguments` and `nativeFreeArguments`; performs VM lifecycle guarding, `dlopen` of the selected runtime and `dlsym("JNI_CreateJavaVM")` |
| Exit/abort coordination | `jre_launcher/abort_wait.c` | Exports `VoidJvmController.nativeSetupExit`; owns the abort wait/futex and VM-exit handoff |
| Native library resolution | `jre_launcher/native_library_hook.c`, `jre_launcher/elf_hinter.c` | Uses VOID-owned `void_runtime_resolve_library_override()`; no direct MojoExec API call was found in these two files |
| LWJGL loader hook | `jvm_hooks/lwjgl_dlopen_hook.c` | Prefers `void_runtime_loader_api`, `void_runtime_vulkan_loader` and `void_runtime_gles_client`; retains direct MojoExec EGL/Vulkan handle fallbacks |
| Build target | CMake target `mojort` | Bundles the files above and links `log`, `mojoexec` and `voidruntime` |

The remaining direct MojoExec references in this cluster are the fallback calls `mojoexec_acq_vulkan_handle()` and `mojoexec_acq_egl_handle()` in `lwjgl_dlopen_hook.c`. The `mojort` target's MojoExec link must not be removed until those fallback symbols are replaced or deliberately retired and the VOID loader is validated on supported Android devices.

Important distinction: the library name `mojort` is inherited branding, but renaming it to `voidjvm` would not itself make the implementation independent. The active replacement work is the EGL/GLES/Vulkan fallback boundary and the source/provenance audit of the JVM bootstrap and hook files.

Validation boundary: source and symbol mapping only. No claim is made that all renderer loader paths work on device, or that MojoExec can yet be removed.
