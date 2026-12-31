# VOIDExec Migration Matrix

Evidence basis: current `void-launcher` source and CMake integration. "Implemented" means source exists; it does not imply Android/device validation.

| Component | Legacy responsibility | VOID implementation | Status | Remaining proof / dependency |
|---|---|---|---|---|
| EGL loader | Select and retain EGL module | `void_runtime_loader_api.c`, GLFW adapter | PARTIAL | Isolated EGL bypasses generic provider; ANGLE/LTW/GL4ES/Mesa device matrix |
| Android linker namespace | Isolated library resolution | `void_runtime_android_namespace.c` | IMPLEMENTED, NOT DEVICE-VALIDATED | API/OEM symbol availability and namespace behavior |
| GLES client | Load selected GLES client | `void_runtime_gles_client.c` | IMPLEMENTED, NOT DEVICE-VALIDATED | Renderer/client matrix and repeated-session lifecycle |
| Vulkan system loader | Load platform Vulkan | `void_runtime_vulkan_loader.c`, loader API | IMPLEMENTED, NOT DEVICE-VALIDATED | System Vulkan on supported Android devices |
| Custom Vulkan driver | Isolated driver and hooks | `void_runtime_vulkan_loader.c` | PARTIAL | Custom-driver path, cleanup, Turnip/Zink device tests |
| Driver namespace | Restrict custom driver search | Android namespace module + Vulkan loader | IMPLEMENTED, NOT DEVICE-VALIDATED | OEM/API behavior and failure cleanup |
| Linker hook | Interpose Android loader behavior | `libvoidlinkerhook.so` | IMPLEMENTED, NOT DEVICE-VALIDATED | Real ARM64 driver and symbol-resolution tests |
| QGL/fopen hook | Redirect Adreno config reads | `libvoidfopenhook.so`, Vulkan loader | IMPLEMENTED, NOT DEVICE-VALIDATED | Adreno device tests; hook rollback after partial failure |
| JNI bridge | Java/native configuration | `VoidRuntimeBridge`, VOID JNI sources | PARTIAL | Full legacy JNI consumer inventory and ABI/signature audit |
| CPU affinity | Optional EGL-thread affinity | `void_runtime_affinity.c` | IMPLEMENTED, NOT DEVICE-VALIDATED | Restricted sysfs and unsupported-device behavior |
| Native paths | Runtime library path resolution | `void_runtime_paths.c` | IMPLEMENTED | Verify all consumers and session transitions |
| Handle lifecycle | Module reference ownership | Provider + GLFW leases + loader API | PARTIAL | Cross-path ownership consistency and repeated failure/relaunch stress |
| CMake/build | Native dependency graph | `app_void/src/main/jni/CMakeLists.txt` | NOT INDEPENDENT | MojoExec remains subdirectory and link dependency for runtime, SDL and JVM targets |
