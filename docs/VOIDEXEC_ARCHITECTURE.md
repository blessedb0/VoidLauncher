# VOIDExec Architecture

Status: PARTIAL IMPLEMENTATION — active MojoExec compatibility dependency remains.

## Purpose

VOIDExec is the public execution/loading boundary over the existing VOID Runtime modules. It is not a second runtime and must not duplicate namespace, EGL, Vulkan, paths, affinity or JNI implementations.

## Current module ownership

| Layer | Existing implementation | Responsibility |
|---|---|---|
| Android namespace backend | `void_runtime_android_namespace.*` | Capability-gated Android linker namespace creation and namespace-scoped loads |
| Provider contract | `void_runtime_provider.*` | Backend ABI, capabilities, opaque handles, state and lifecycle contracts |
| Public loader backend | `void_runtime_loader_backend.*` | Public app-namespace EGL and system Vulkan via `dlopen` |
| GLFW adapter | `void_glfw_loader_adapter.*` | Configure/initialize/acquire/release/shutdown contract for GLFW |
| Loader entry points | `void_runtime_loader_api.*` | Caller-owned EGL/GLES/Vulkan handles used by runtime consumers |
| GLES client | `void_runtime_gles_client.*` | GLES client selection and retained references |
| Vulkan custom path | `void_runtime_vulkan_loader.*` | Isolated custom driver, linker interposition and QGL hook |
| Runtime paths/config | `void_runtime_paths.*`, `void_runtime_vulkan_config.*` | Process configuration consumed by loader backends |
| Affinity | `void_runtime_affinity.*` | Opt-in context-thread affinity policy |
| JNI | `VoidRuntimeBridge` and VOID JNI sources | Java/Kotlin configuration and runtime bridge |

## Loading contracts

- App-namespace EGL and system Vulkan use the generic provider/GLFW adapter.
- Isolated EGL currently bypasses that generic adapter and is loaded directly through the VOID namespace API in `void_runtime_loader_api.c`.
- Custom Vulkan currently bypasses the generic public provider backend and is acquired through `void_runtime_vulkan_loader.c`.
- The public provider backend explicitly rejects isolated EGL and custom Vulkan. Its capability set must not claim those operations until its backend callbacks really implement them.
- The production GLFW EGL context source no longer contains MojoExec references: app-namespace EGL/GLES and system Vulkan use VOID-owned APIs. The explicit isolated EGL/custom Vulkan compatibility fallback remains in GLFW android_init.c, while SDL3-shared and the JVM hook target retain MojoExec linkage.

## Lifecycle and ownership

1. Configure paths, EGL mode and optional Vulkan driver before GLFW initialization.
2. Initialize the GLFW adapter before `glfwInit()`.
3. Acquire module handles through the loader-specific entry points.
4. Pair every returned caller-owned module handle with the corresponding release operation (`dlclose` for documented caller-owned references or the GLFW lease release for adapter-owned acquisitions).
5. Terminate GLFW and destroy renderer resources before adapter shutdown.
6. Shutdown must reject outstanding leases; do not invalidate handles to force cleanup.

The generic provider currently documents external serialization. Do not use it concurrently without caller-side synchronization. The GLFW adapter provides its own mutex around adapter operations.

## Android platform constraints

Android linker namespace creation and some exported linker symbols are private/platform-dependent. VOID must dynamically resolve and validate symbols, fail closed when isolation is required, and retain a documented compatibility path when the platform cannot provide the required behavior. A plain app-namespace `dlopen` is not an isolated-loader fallback.

## Dependency boundary

MojoExec remains active in the native build graph. CMake still:
- validates a pinned MojoExec submodule revision;
- applies maintained patches to that source;
- adds the MojoExec subdirectory;
- links `mojort` (the JVM/runtime hook target) and `SDL3-shared` against the MojoExec compatibility target; the MojoExec target itself links against `voidruntime`;
- retains compatibility include paths and loader integration.

Therefore the current architecture is a VOID-owned runtime with MojoExec compatibility, not an independent replacement yet.

## Safe migration sequence

1. Inventory each MojoExec symbol and exact consumer.
2. Implement missing VOID behavior in the owning module (not in a parallel framework).
3. Migrate one consumer family at a time with compile-time and runtime evidence.
4. Test app namespace, isolated namespace, system Vulkan, custom Vulkan and all supported renderers on Android.
5. Remove each MojoExec target edge only after its consumer set has no remaining symbol or behavior dependency.
6. Remove submodule patching and pin checks only after the complete dependency graph is clear.
