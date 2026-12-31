# VOIDExec Migration Matrix

Evidence basis: current `void-launcher` source and CMake integration. "Implemented" means source exists; it does not imply Android/device validation.

| Component | Legacy responsibility | VOID implementation | Status | Remaining proof / dependency |
|---|---|---|---|---|
| EGL loader | Select and retain EGL module | `void_runtime_loader_api.c`, GLFW adapter and VOID Android namespace API | PARTIAL | App-namespace EGL uses the generic provider; isolated EGL uses the direct VOID namespace path and still has a MojoExec compatibility fallback in GLFW; Android ANGLE/LTW/GL4ES/Mesa device matrix |
| Android linker namespace | Isolated library resolution | `void_runtime_android_namespace.c` | IMPLEMENTED, NOT DEVICE-VALIDATED | API/OEM symbol availability and namespace behavior |
| GLES client | Load selected GLES client | `void_runtime_gles_client.c` | IMPLEMENTED, NOT DEVICE-VALIDATED | Renderer/client matrix and repeated-session lifecycle |
| Vulkan system loader | Load platform Vulkan | `void_runtime_vulkan_loader.c`, loader API | IMPLEMENTED, NOT DEVICE-VALIDATED | System Vulkan on supported Android devices |
| Custom Vulkan driver | Isolated driver and hooks | `void_runtime_vulkan_loader.c`, `libvoidlinkerhook.so`, optional arm64 `libvoidfopenhook.so` | PARTIAL | VOID owns primary bootstrap and caller handles, but GLFW/LWJGL retain MojoExec fallback; Android Turnip/Zink/QGL device tests and injected failure cleanup |
| Driver namespace | Restrict custom driver search | Android namespace module + Vulkan loader | IMPLEMENTED, NOT DEVICE-VALIDATED | OEM/API behavior and failure cleanup |
| Linker hook | Interpose Android loader behavior | `libvoidlinkerhook.so` | IMPLEMENTED, NOT DEVICE-VALIDATED | Real ARM64 driver and symbol-resolution tests |
| QGL/fopen hook | Redirect Adreno config reads | `libvoidfopenhook.so`, Vulkan loader | IMPLEMENTED, NOT DEVICE-VALIDATED | Adreno device tests; hook rollback after partial failure |
| JNI bridge | Java/native configuration | `VoidRuntimeBridge`, VOID JNI sources | PARTIAL | Full legacy JNI consumer inventory and ABI/signature audit |
| CPU affinity | Optional EGL-thread affinity | `void_runtime_affinity.c` | IMPLEMENTED, NOT DEVICE-VALIDATED | Restricted sysfs and unsupported-device behavior |
| Native paths | Runtime library path resolution | `void_runtime_paths.c` | IMPLEMENTED | Verify all consumers and session transitions |
| Handle lifecycle | Module reference ownership | Provider + GLFW leases + loader API | PARTIAL | Cross-path ownership consistency and repeated failure/relaunch stress |
| CMake/build | Native dependency graph | `app_void/src/main/jni/CMakeLists.txt` | NOT INDEPENDENT | MojoExec subdirectory and compatibility target remain; `mojort` and SDL link it, while the MojoExec target links against `voidruntime`; remove only after all JNI/GLFW/SDL consumers migrate |


## Remaining compatibility consumers (source audit: 2026-12-31)

| Consumer | Current VOID-first behavior | Remaining MojoExec route | Ownership / migration gate |
|---|---|---|---|
| GLFW Android loader bridge | App EGL and system Vulkan use the VOID provider adapter; isolated EGL calls the direct VOID namespace loader; custom Vulkan calls the direct VOID Vulkan loader | Isolated EGL and custom Vulkan call `mojoexec_acq_egl_handle()` / `mojoexec_acq_vulkan_handle()` only when VOID acquisition fails | GLFW patch/bridge is Agent 8 territory. Remove fallback only after the Android System ANGLE and custom-driver paths pass the device matrix and owner handoff approves the change. |
| LWJGL native `ndlopen` hook | Vulkan and GLES-client requests try VOID-owned loader APIs first | Vulkan and GLES-client requests fall back to MojoExec on VOID failure | `jvm_hooks/lwjgl_dlopen_hook.c` is Agent 6 territory. Migrate with the JVM/JNI ownership handoff; do not remove the legacy path independently. |
| SDL native integration | SDL's patched EGL and affinity call sites use VOID-owned APIs | The SDL target still links the compatibility library in CMake; verify every pinned SDL symbol and renderer mode before removing that link | SDL source patch and CMake are shared native integration. Preserve the dependency until link-map/symbol audit proves it is unused for all supported renderer modes. |
| JVM/runtime build | VOID runtime owns path, environment, logger and several JNI utilities | `mojort` still links MojoExec and retains JVM/LWJGL compatibility hooks | Agent 6 owns JavaRunner/JVM/JNI lifecycle. Require the JNI symbol inventory, runtime ABI matrix and clean Android link validation before target separation. |

The generic `void_runtime_loader_backend` intentionally advertises only app-namespace EGL and system Vulkan. Isolated EGL and custom Vulkan are separate VOID implementations behind their direct APIs; do not add provider capability bits unless the provider callback can execute the corresponding operation without recursive dispatch and the Android behavior is validated.
