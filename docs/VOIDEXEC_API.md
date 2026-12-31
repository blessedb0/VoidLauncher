# VOIDExec API and Contracts

Status: existing VOID Runtime APIs documented; unified public facade not yet integrated.

## Stable internal C contracts

### Provider

Header: `voidruntime/void_runtime_provider.h`

- ABI version: `VOID_RUNTIME_PROVIDER_ABI_VERSION`.
- State machine: CREATED → INITIALIZING → READY → SHUTDOWN; initialization failure enters FAILED.
- Capabilities describe actual backend behavior, not planned behavior.
- Isolated namespace requests return an isolation-specific error when capability is unavailable.
- Resource handles are opaque and must be released before provider shutdown.
- Backend userdata must outlive the provider.
- Calls are externally serialized; callbacks must not re-enter the provider.

### GLFW adapter

Header: `voidruntime/void_glfw_loader_adapter.h`

Lifecycle: create → configure → initialize → acquire/release → shutdown → destroy.

- Configuration strings are copied.
- Custom Vulkan requires an explicit driver library.
- System Vulkan rejects custom driver/QGL configuration.
- Isolated modes are explicit; the adapter must not silently weaken isolation.
- Every successful acquire returns a distinct lease token.
- Shutdown rejects outstanding leases.

### Loader API

Header: `voidruntime/void_runtime_loader_api.h`

- `void_runtime_loader_open_egl`: returns a caller-owned module reference.
- `void_runtime_loader_open_isolated_client`: requires isolated EGL mode and returns a caller-owned module reference.
- `void_runtime_loader_open_vulkan`: returns the selected system/custom Vulkan loader reference.
- The lower-level `void_runtime_vulkan_preload_driver` and `void_runtime_vulkan_acquire_handle` entry points also clear a supplied diagnostic buffer before each call.
- Caller-owned references must be released exactly once by the documented consumer.

## Important current limitation

The generic provider backend in `void_runtime_loader_backend.c` advertises only app-namespace EGL and system Vulkan. It deliberately rejects isolated EGL and custom Vulkan. Those paths are currently implemented by separate VOID entry points, not by one unified provider backend. Do not advertise broader provider capabilities until the paths are unified and tested.

## Error handling

- Treat null handles as failure; the Vulkan handle API writes the platform loader diagnostic when system Vulkan acquisition fails.
- Preserve bounded diagnostics supplied by backend callbacks.
- Do not retry a failed isolated operation in the app namespace.
- Do not convert unsupported private Android linker symbols into success.
- Do not free provider/backend state while caller handles or adapter leases remain active.

## Diagnostic buffer behavior

The public loader entry points clear a supplied non-empty diagnostic buffer at call entry, then write a bounded message on failure. Callers may therefore safely reuse a buffer without carrying stale text from a previous acquisition. A null buffer or zero capacity is permitted; the return value remains authoritative.
