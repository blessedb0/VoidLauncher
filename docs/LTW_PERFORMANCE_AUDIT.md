# LTW performance and source audit

Date: 2026-12-30  
VOID branch: `void-launcher`  
Inspected source: `MojoLauncher/LTW@ec0e899247bf79e93159c9e63e01cad2a54449d4`  
License: LGPL-3.0 (retain the full license and corresponding source availability).

## Supply-chain status

The VOID Android workflow now checks out the exact source revision `ec0e899247bf79e93159c9e63e01cad2a54449d4`, applies the tracked patch `app_void/src/main/jni/patches/ltw-void-branding.patch` to the `GL_VENDOR` string, and runs `:ltw:assembleRelease` to produce `app_void/libs/ltw-release.aar`. It no longer downloads the latest successful `output-aar` artifact from the LTW repository's workflow. The build pins the source revision, NDK 28.2.13676358 and CMake 3.22.1, and sets SOURCE_DATE_EPOCH from the source commit; byte-for-byte reproducibility is not yet demonstrated. The resulting AAR is checked for the four configured Android ABIs and expected vendor branding.

This removes the mutable Mojo-hosted binary-artifact input and makes the source modification reviewable. It does **not** make LTW VOID-authored or eliminate the upstream-hosting relationship: the source remains third-party LGPL-3.0 code hosted under MojoLauncher. The full license text is included at `app_void/src/main/assets/licenses/LICENSE-LTW-LGPL-3.0`; the pinned upstream source and the tracked patch must remain available as corresponding source. The source-build workflow has been committed but still requires a successful integrated Actions run and APK/device validation before the migration can be marked validated.

## Hot-path findings

### EGL swap

The inspected `fast_swapbuffers.c` uses a tail-call trampoline:

- AArch64 loads the resolved host `eglSwapBuffers` pointer and branches directly to it.
- x86_64 jumps through the resolved pointer.
- 32-bit ARM and x86 patch the trampoline page once during setup.

On the user's arm64 target class, this avoids an extra C wrapper on every buffer swap. The current implementation is already a very small dispatch path; replacing it without measurements could make frame pacing worse rather than better.

The 32-bit page-patching path uses a VLA declared as `char* page_content[page_size]` while copying only `page_size` bytes. That reserves pointer-sized elements rather than bytes (larger stack use on 32-bit) but occurs during trampoline setup, not per frame. If VOID takes ownership of this source build, change it to a byte buffer only after validating the page-remap behavior on 32-bit Android.

### Texture uploads and readbacks

- `main.c` and `of_buffer_copier.c` have direct upload paths when pixel format/type and unpack state are already compatible; conversion is used for non-trivial formats.
- The framebuffer copier is used for depth readback emulation and performs FBO/texture operations. This is a targeted compatibility path, not a universal per-frame operation.
- `shader_wrapper.c` tracks shader/program metadata and may allocate/copy source during shader creation/link. This is compile/link-time work, not a reason to add per-frame optimization flags.

These paths should be profiled with Minecraft workloads that exercise texture streaming, shader reloads and depth readbacks before changing conversion or synchronization behavior.

## Safe optimization direction

1. Keep the AArch64 swap trampoline unchanged until frame-time profiling identifies swap dispatch as a measurable bottleneck.
2. Keep the LTW source checkout immutable, the source patch reviewable, and the LGPL corresponding source and license available with distributed builds.
3. Add reproducible tests for the source patch set and inspect ELF exports/SONAME/ABI for all supported architectures.
4. Benchmark on the same device, renderer, world, camera path and thermal state; capture frame-time percentiles and 1% lows, not only average FPS.
5. Do not change `LTW_NEVER_FLUSH_BUFFERS`, `LTW_COHERENT_DYNAMIC_STORAGE`, shader conversion, or buffer synchronization defaults without correctness and stability tests.

## Validation status

- Source inspection: completed for the EGL trampoline, texture upload/readback paths and shader wrapper.
- Source commit and LGPL-3.0 license: identified.
- VOID-controlled source build: not yet implemented.
- Physical-device benchmark and frame-time comparison: not performed.
- No LTW runtime flags or rendering behavior were changed in this audit.


## Upstream compatibility warning

The pinned upstream README explicitly says LTW is intended for MojoLauncher usage and may not behave well in other environments. VOID's current source build therefore preserves an existing compatibility dependency; it is not evidence that the library is launcher-agnostic. Keep the current renderer integration and fallbacks until Agent 1 completes integrated and physical-device tests for the supported EGL/GLES paths. No LTW runtime flags, swap trampoline, buffer behavior or renderer selection defaults were changed by the source-build migration.
