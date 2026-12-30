# VOID Laucher — Agent 2 progress

Updated: 2026-12-30  
Repository: `blessedb0/VoidLauncher`  
Working branch: `void-launcher`

## Mission and ownership

Agent 2 owns the independence audit, Android identity, Java/Kotlin application architecture, runtime distribution, dependency provenance, build supply chain and integration quality. Mesa/EGL/GLES/Vulkan/renderer implementation remains Agent 1's active area. Do not edit Agent 1's in-flight native renderer files or overwrite their commits.

## Initial audit — 2026-12-30

### Repository state checked

- Confirmed the repository is public and its default branch is `void-launcher`.
- Latest branch commit observed before this record: `2f5d72d8396b10730a747ec518160cb03fe06b25` (`docs: record isolated EGL and GLES client migration`, 2026-12-30 15:42:57 UTC).
- Recent commit history includes Agent 1's native renderer work through isolated EGL/GLES client preparation. The latest renderer-related documentation explicitly says MojoExec remains a fallback and integrated APK plus physical-device renderer validation are still pending.
- Read `README.md`, `docs/README.md`, `docs/SESSION_HANDOFF.md`, `docs/INDEPENDENCE_STATUS.md`, `docs/INDEPENDENCE_AUDIT.md`, `docs/EXTERNAL_DEPENDENCIES.md`, `docs/THIRD_PARTY_PROVENANCE.md`, `docs/MOJOEXEC_API_MAP.md`, and `docs/LTW_PERFORMANCE_AUDIT.md`.
- Inspected `.github/workflows/android.yml`, `.gitmodules`, `settings.gradle`, and `app_void/build.gradle`.
- `docs/SESSION_HANDOFF.md` still has a 2026-12-26 top-level continuation note and must not be treated as the current source of truth without checking current commits. The newer independence status and commit history supersede that stale handoff for renderer state.
- No local Git working tree is available in this execution context; remote branch contents and commit history were inspected through the connected GitHub repository. No claim is made that a local `git fetch` or `git status` was run.

### Agent 1 / protected work area

Recent renderer commits and current documentation identify active work in the native renderer bootstrap and VOID runtime loader, especially:

- `app_void/src/main/jni/voidruntime/**`
- GLFW/SDL renderer integration and their CMake-applied patches
- `VoidMesaRenderSpec`, `VoidGLESRenderSpec`, and renderer setup call paths
- Mesa, EGL, GLES client and Vulkan provider initialization

Agent 2 will not modify those files or the MojoExec/GLFW fallback implementation without explicit integration coordination. The shared Android workflow is treated as an integration-sensitive file: inspect its current head and avoid changing it in the same batch as unrelated renderer changes.

### Confirmed independence gaps from the current files

1. Android identity remains transitional: Gradle namespace `git.artdeell.mojo`, application ID `git.artdeell.mjlaunch`, and related generated resource values remain legacy. A coordinated package/data/update migration is required; a global rename is unsafe.
2. `glfw` and `mojoexec` remain Git submodules hosted under MojoLauncher. Their platform behavior and JNI/native call sites are not fully replaced.
3. The full APK still obtains Java 8 runtime content from the MojoLauncher rolling release. A SHA-256 pin detects changed bytes but does not remove the origin dependency.
4. The Android workflow still downloads the latest successful LTW AAR from MojoLauncher Actions. The artifact is mutable and the workflow rewrites its native branding string. The exact inspected LTW source revision is `ec0e899247bf79e93159c9e63e01cad2a54449d4`; its repository contains an LGPL-3.0 license and a Gradle/CMake build recipe.
5. CacioCavallo Java 8/17 and OpenAL Soft/Oboe are now built from pinned source in local Gradle modules, but their upstream provenance and license obligations remain third-party dependencies, not VOID-authored code.
6. Mesa is built through the VOID pipeline from upstream Mesa source; this does not make Mesa VOID-authored, and Agent 1 still owns its renderer integration and device validation.
7. The workflow's GitHub Actions are pinned to immutable action commits, while the LTW binary source remains mutable. Other non-Mojo external services, including Modrinth, are intentional documented integrations.

## Files changed by Agent 2

- `docs/AGENT_2_PROGRESS.md` — created this audit and work log.

No application source, build configuration, submodule pointer, workflow, runtime artifact, or renderer file was changed in this initial audit.

## Dependency changes

- Removed: none in this batch.
- Replaced: none in this batch.
- New VOID-owned implementation: none in this batch.

## Tests and validation

- Repository metadata, branch identity, recent commit history, documentation and selected build files: inspected remotely.
- Unit tests: not run.
- Native tests: not run.
- APK build/install: not run.
- Emulator/device Minecraft tests: not run.
- Benchmarks: not run.

## Immediate Agent 2 work queue

1. Replace the mutable MojoLauncher LTW Actions AAR input with a build from the exact audited LGPL-3.0 source revision in VOID CI. Preserve the license/source-availability obligations, native ABI contents, and existing GL_VENDOR branding behavior. Do not claim the source is VOID-authored: it remains a pinned third-party source dependency until a separately licensed upstream or clean-room implementation is justified.
2. Audit the Java runtime feed and Java 8 archive provenance. Do not mirror or redistribute runtime archives until exact build provenance, bundled notices, checksums and redistribution rights are verified.
3. Map the account/instance persistence call graph and introduce VOID-owned repository contracts incrementally, preserving on-disk JSON schema and storage paths. Do not alter files until the active callers and Agent 1's changed paths are checked against the latest branch head.
4. Plan the Android namespace/application ID migration as a compatibility/data migration, not a string replacement.
5. Continue auditing local JAR/AAR binaries and Maven coordinates for exact source revision, license, checksum and runtime usage.

## Risks and blockers

- LTW is LGPL-3.0: distributing a modified or combined library requires the applicable notices, license text and corresponding-source/relinking compliance. Building from source alone does not satisfy all distribution obligations.
- The Java runtime is executable platform content with separate upstream build and redistribution terms; a pinned digest is integrity control, not a license grant or independent source provenance.
- Application ID changes affect Android package identity, update compatibility, signing and app-private data access. Do not change it without a tested migration plan.
- Agent 1's renderer fallback is still functional compatibility code. Removing it before all renderer paths pass integrated and physical-device tests is prohibited.
- The latest renderer integration has host/Java CI evidence, but integrated APK and physical-device Minecraft/renderer validation remain outstanding.

## Completion policy

Do not assign a percentage or declare independence based on cosmetic renames, source builds alone, or unit-test success. Every remaining Mojo-specific dependency must be removed or explicitly justified with evidence, license, technical constraints, alternatives investigated, and validation status. The mission remains open.
