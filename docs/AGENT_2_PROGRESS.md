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


## LTW supply-chain migration batch — 2026-12-30

Implemented on `void-launcher`:

- Removed the mutable `MojoLauncher/LTW` Actions-artifact download from `.github/workflows/android.yml`.
- The workflow now checks out the exact source commit `ec0e899247bf79e93159c9e63e01cad2a54449d4`, installs its declared Android NDK `28.2.13676358`, applies the tracked source patch, and runs `:ltw:assembleRelease`.
- The source patch changes only LTW's exposed `GL_VENDOR` string; it is stored in `app_void/src/main/jni/patches/ltw-void-branding.patch` rather than modifying an opaque downloaded AAR.
- Added the upstream LGPL-3.0 license text and an LTW source/modification notice under `app_void/src/main/assets/licenses/`.
- Updated the external dependency, third-party provenance and LTW performance/source audits. The docs explicitly preserve the distinction: LTW remains third-party LGPL source hosted by MojoLauncher and is not a VOID-authored implementation.
- Preserved existing renderer flags and runtime behavior; no LTW hot-path or renderer code was changed.

Commits:
- `881c8d649e25feb59614ae490feab88194a356c8` — pinned source build in Android CI.
- `2ff4ae21771ef2e223f316880a3875ccb98262ec` — corrected tracked source patch.
- `5879efa2e988fdceda4cb6d6565f5d3b5693412e` — LGPL-3.0 license text.
- `214740bfeeac4055706589e2a7b82294bfc239d1`, `cbc48ca2a5f1fe45caeac9657e86eb01c60a3d34`, `20c7ef85a4279556140295f48fcf9ea0d275340b`, `4033d8d7ff9a56344f480c1cb31f3f9be125de38` — dependency/provenance/performance audit updates.
- `e328a1c7638b505cf41a8b5cb765aec5565c9e21` — packaged source and modification notice.

Validation:
- Workflow run `52817765648` was created by the workflow change and was still queued at the last poll.
- No successful source build, APK build, emulator install, physical-device LTW launch or Minecraft regression is claimed yet.
- LTW's upstream README warns that the library is intended for MojoLauncher usage and may not behave well elsewhere; the fallback and renderer integration must remain until Agent 1 validates the relevant device paths.

Next gate: inspect run `52817765648` through completion. If it fails, fix only the LTW build integration after confirming the current branch head and preserving concurrent changes. If it passes, verify the packaged AAR and APK contents, then retain device-level LTW validation as an explicit blocker.


## Recheck of account and instance persistence — 2026-12-30

The 2026-12-26 handoff's next-step note is stale: the current tree already contains both repositories and unit tests.

- `VoidAccountRepository` owns account file enumeration, JSON persistence, selected-account preference, normalization of legacy records, account creation/deletion and skin-cache paths. `VoidApplication` lazily provides the repository; `Account.save/reload` route through the repository.
- `VoidInstanceRepository` owns instance enumeration, metadata persistence, selection, creation, rename and shared-data directory behavior. `VoidApplication` lazily provides it; `Instance.write/maybeWrite` route through the repository.
- Deprecated static compatibility facades remain: `git.artdeell.voidlauncher.auth.accounts.Accounts` and `git.artdeell.mojo.instances.Instances`. The instance model classes `Instance` and `DisplayInstance` also remain in the legacy `git.artdeell.mojo.instances` package and are still used by the VOID repository's public API.
- Unit tests exist for account legacy JSON normalization and selected-account behavior, and for instance metadata layout, selection, writes, rename and shared directory behavior.

This audit does not yet prove that every production caller has moved off the static facades. The repository tree can be inspected, but the GitHub code-search index is unavailable for this repository and the local container cannot resolve GitHub to perform a clone/grep. No broad source migration was attempted based on an incomplete caller map. Next step is to obtain a complete call-site inventory using an available repository checkout or equivalent indexed search, then migrate consumers in cohesive batches without changing the legacy JSON schema, storage directories or preference keys.


The LTW build environment was tightened in commit `312a95f4c7ad30873f01ecf921a44a5482bd6298`: CMake 3.22.1 is installed explicitly and `SOURCE_DATE_EPOCH` is derived from the pinned source commit. This improves determinism but does not constitute a verified bit-for-bit reproducibility claim; CI comparison is still required.


## Java 8 runtime provenance revalidation — 2026-12-30

Rechecked the active Java 8 Gradle input against the upstream GitHub release metadata and source branch:

- Active artifact URL remains the mutable `rolling/jre8-pojav.zip` release asset.
- GitHub release metadata reports SHA-256 `a97cf40dc2eb1e642c3b5188260d7c42908a8f603556cc52492bf29d03eab6b3`, exactly matching the SHA-256 pinned in `app_void/build.gradle`.
- Upstream `buildjre8` source HEAD observed: `a0d811b6c5ebd251374751438ec8b635f0746ab4`.
- Upstream build uses four architecture jobs and an old Android NDK r10e toolchain, then repacks the universal and architecture-specific runtime archives. Replacing this with a modern toolchain without compatibility evidence is unsafe.
- The exact upstream source HEAD, artifact digest, asset update date and toolchain caveat are recorded in `docs/JRE_RUNTIME_FEED_MIGRATION.md`.

No runtime URL, runtime trust root, packaged runtime or user data was changed. The digest is an integrity pin, not proof of independent build provenance or redistribution rights. A VOID-controlled runtime pipeline remains required.

## Provenance inventory reconciliation — 2026-12-30

- Reconciled the top-level third-party inventory with the current build graph rather than leaving historical Mojo coordinates presented as active dependencies.
- Recorded CacioCavallo Java 8/17 as pinned PojavLauncherTeam source builds, OpenAL Soft/Oboe as the local source-built `:openal_android` module, and NoBlocklist as removed without source redistribution.
- Recorded LTW as a pinned LGPL source build in VOID CI, with the build still awaiting an actual successful Actions result. Its upstream origin and compatibility caveat remain explicit.
- Revalidated the Java 8 archive digest against GitHub release metadata. The observed digest matches Gradle's pin, but the `rolling` asset is mutable, the fork does not declare a root license, OpenJDK clone scripts do not pin source commit IDs, and the upstream build uses NDK r10e. No runtime replacement or mirroring is justified yet.
- The newest Android workflow run observed during this audit (`52819129160`, commit `312a95f4c7ad30873f01ecf921a44a5482bd6298`) and Java unit workflow run (`52818054270`) were queued. The prior LTW workflow run `52817765648` was cancelled when superseded. No successful LTW source build or integrated APK result is claimed.
- No application/runtime code, user data, renderer implementation, release tag or APK was changed in this reconciliation.


## Account persistence hardening — 2026-12-30

Agent 2 continued the Java/Kotlin architecture ownership work without changing the account JSON schema, account directory, selected-account preference key, or login/provider flow.

Changes:
- Bound account JSON reads to 1 MiB of decoded UTF-8 text before invoking Gson. Oversized or malformed files continue to be skipped through the repository's existing failure behavior rather than being parsed without a bound.
- Replaced direct truncating writes with same-directory temporary writes, UTF-8 serialization, file-descriptor sync, and atomic rename publication. A failed publication cleans up the temporary file and leaves the previous account file intact.
- Ignore interrupted `.void-account-*` temporary files during enumeration so a process interruption cannot expose a partial or unpublished account as a selectable profile.
- Constrain repository reads, writes, selection and deletion to files whose canonical parent is the configured account directory. This prevents a corrupted selected-account preference or foreign Account instance from escaping the repository's storage boundary.
- Added JVM tests for oversized JSON, atomic replacement/temporary cleanup, stale interrupted writes and foreign-path rejection.

Commits:
- `11716e5f1d5149706a6ea34225ecf77fe329567b` — bounded reads and atomic persistence.
- `41f208e0a6049c7419091bcc91247ad1b57d9d04` — persistence boundary tests.
- `ea33feb7d28a80e3503cea6c017c5e6a756701da` — ignore interrupted temporary files.
- `964e3b5bcf6f7f1b5b6b4725c6d0ec111c44c65a` — stale temporary-file test.

Validation:
- Source and tests were reviewed against the current branch files.
- Java unit workflow was triggered by these commits; its result must be checked before treating the changes as CI-validated.
- No APK, emulator or physical-device test is claimed in this batch.


## Instance persistence and path-boundary hardening — 2026-12-30

Continued the VOID-owned Java persistence migration in `VoidInstanceRepository`, retaining the legacy metadata filename/schema, instance folder layout and `currentInstance` preference contract.

Changes:
- Instance metadata is now read as UTF-8 with a 4 MiB upper bound and written through a same-directory temporary file, flushed and synced before atomic rename publication.
- Canonical-path checks constrain instance directories and metadata files to their expected parent directories. Selection, writes, enumeration, rename and deletion reject escaped or symlinked paths.
- Instance name prefixes are sanitized before UUID-based directory creation; exact `.` and `..` names are normalized to a safe label and prefixes are length-bounded.
- Removing the selected instance now clears the legacy selection preference after successful deletion.
- Added tests for path traversal in create/rename/selection, atomic metadata replacement, oversized metadata and selected-instance cleanup.

Commits:
- `0d80838b21fe417663903da3d27926502f1b94bf` — isolate metadata and instance paths.
- `25f95eb9d71724f4c289041670cd1b741f1c4477` — path and metadata regression tests.
- `64e0ba8399a877f2fdb5664b9fa67a4f86e665e5` — constrain metadata/deletion paths.
- `3e77cd1fda5f812a93df2a2d3c3635214cf4df54` — selected-instance traversal test.

Validation remains pending on GitHub Actions. No runtime or device behavior is claimed as tested.


## VOID-owned instance creation API boundary — 2026-12-30

- Added `VoidInstanceSetter` under the VOID instance data package and changed `VoidInstanceRepository.createInstance` to depend on that VOID-owned callback contract.
- Kept the old `git.artdeell.mojo.instances.InstanceSetter` as a deprecated compatibility adapter extending the new contract. Existing callers remain source-compatible while new VOID code can depend on the VOID API.
- Added a unit test that exercises instance creation through `VoidInstanceSetter`.
- Corrected the account persistence JSON fixtures and added the fix commit to the validation batch.

Commits:
- `86e488c906f76f9f89ede658488d1c6d571ff6c0` — add VOID callback contract.
- `a917ac310774600ad22e275097640368f5847dd1` — repository uses VOID callback contract.
- `698f3c0dbb3c8291bc7c58282e891ea1161a1470` — legacy setter retained as adapter.
- `b13a6be22d88d3a9e18ebe487f74a30b95bf4997` — ensure atomic metadata test selects its instance.
- `cb11e98a8fcc32959ba33a1117a7c1705cb9ef2b` — correct account JSON fixtures.
- `d0313df1621efe996197b0b378c250fdd1228d21` — test VOID instance creation contract.

CI status at the time of this update: Java unit tests for the latest commits were queued; the Android integrated workflow was also queued. No pass is claimed.


## Follow-up repository mutation guards — 2026-12-30

- Account persistence now rejects a directory at the account-file destination before creating or publishing a temporary replacement.
- Instance persistence now rejects directory destinations for `mojo_instance.json` instead of allowing filesystem rename semantics to move a temporary file into that directory.
- Instance selection, rename and deletion now require a valid instance directory with an in-root metadata file, in addition to canonical path containment.
- The account JSON test fixtures were corrected to contain valid JSON literals; the latest test workflow was re-triggered after that correction.

Commits:
- `58c75dbcdd4e56de913fa55460b8f301e84eae02` — reject account directory destinations.
- `7383145650eb9722c2ccefe70a3cb22ba87b3672` — reject instance metadata directory destinations.
- `2eaa695fb1ba0d8540e4fb97779ab21def411c3a` — require valid instance roots for mutations.

The Java unit and integrated Android workflows remained queued in the last observed GitHub Actions state. No successful test/build result is claimed.


## VOID-owned process-memory analysis migration — 2026-12-30

Moved the active process-map/address-space measurement implementation out of the legacy `git.artdeell.mojo.utils.memory` package:

- Added `VoidProcessMapsParser`, which reads `/proc/self/maps` as US-ASCII through a buffered reader, validates address ranges and safely skips malformed lines.
- Added `VoidMemoryHoleFinder`, with an injectable address-space limit for deterministic host tests and the VOID architecture provider as its Android default.
- Added `VoidDeviceMemory` for total RAM, available RAM and largest contiguous address-space measurements. Memory conversion now saturates safely rather than overflowing an `int`.
- Updated the legacy `Tools` methods to delegate to the VOID implementation; the active launcher call path no longer instantiates the inherited parser/finder.
- Kept `SelfMapsParser` and `MemoryHoleFinder` as deprecated compatibility adapters so unknown legacy callers remain source-compatible.
- Added JVM coverage for valid/malformed maps lines, callback termination, address-limit clamping and largest-gap calculations.

Commits:
- `95c42bd192cc3b8b7bb1fd4c88e210b12d86e5ca` — VOID process maps parser.
- `38f8a888df29fd8283d01e35acca8e01216f9419` — VOID memory-hole finder.
- `fa89c71b2db83d606622558a5edf7febadeaf552`, `c4c8604c584a48c432767a480f91d1117f1add4e` — parser and finder tests.
- `a43e66c871829a64e40fe6649618001935d42673`, `1a71c9c31f6071131e97224568e2052d9f238a18` — deprecated compatibility adapters.
- `a1dc65095443d75c95fbc161e47a7d843d2335a9` — active Tools call path delegated to VOID.
- `b878c06b23627f26d6eb4b10fa7bafdda6124ff1` — VOID device-memory service.
- `a2974fd436944115ee485b1652dcf8f46f993fbc`, `a9af04be7e5d2d1c87c8e8b920c4c77065e88c48` — legacy API delegation and import cleanup.

Validation: the latest Java unit workflow was queued and the Android/Mesa integration workflows were pending in the last observed Actions state. No test pass or device-level measurement is claimed. The old compatibility adapters and broader Mojo package migration remain open.


## VOID runtime selection and VM discovery migration — 2026-12-30

- Added `VoidJavaVmLocator` as the VOID-owned implementation for locating `libjvm.so` across generic, architecture-specific, server/client and legacy x86 directory layouts.
- `VoidRuntimeManager` now uses the VOID locator directly and no longer imports the inherited `JavaRunner` class for VM discovery.
- The old `JavaRunner.findVmPath` remains as a deprecated compatibility adapter; its duplicate lookup implementation was removed. JNI startup methods and the native runtime bridge were intentionally left unchanged because their symbols are coupled to the native runtime integration.
- Moved profile-specific runtime selection into `VoidRuntimeManager.resolveSelectedRuntime`; the old `Tools.getSelectedRuntime` method now delegates to it. Missing/blank profile overrides, unavailable runtime roots and runtimes without valid release metadata fall back to the configured default.
- Added tests for generic/server preference, client and x86 aliases, missing VM paths, valid profile overrides and fallback behavior.

Commits:
- `4fd29d09bbe85aca1870e8bc6797d471f8f0d479` — JavaRunner uses VoidArchitecture.
- `a6e8882757f2facbc2bedf20776690bbebd5ad71` — VOID Java VM locator.
- `f1ca91fd8204c5f64252ee2f964c026f788dcf30` — legacy JavaRunner lookup adapter.
- `cbc4035d2f2474323daaf29f1f065ce800e3550e` — runtime manager no longer depends on JavaRunner for VM discovery.
- `56672df9b9dc68912a96f7563c5a50aede7cff5f` — VM locator tests.
- `68a60917af3a32de65953bf9e9136c781fa91b48`, `2b04ba875ecdb4a7f8f67a4013e24869dd1e7ed4` — VOID-owned runtime selection and legacy delegation.
- `8e8ef39fbe2e2eff82873d42e2478265871ae72b`, `fc3eedd29a36e7941b40df4bb92996ab577151f7`, `6b6ebd14fb8f10872d43ffee79f7b813d1136e24` — runtime selection and null-root tests/guard.

The Java unit workflow remained queued in the last observed Actions state; no CI pass or runtime-on-device validation is claimed. The JNI launcher class and its native symbol contract remain inherited integration work.


## VOID JVM argument parser migration — 2026-12-30

- Added `VoidJavaArgumentParser` in the VOID runtime package and moved the active JVM-argument tokenization implementation out of `JREUtils`.
- The old public `JREUtils.parseJavaArguments` method is now a deprecated compatibility adapter.
- The VOID parser preserves the existing argument-family rules while removing only the matched occurrence, so repeated identical options are no longer accidentally deleted together. Null/blank input returns an empty argument list.
- Added tests for heap/system/module/agent arguments, repeated options, blank input and positive/negative HotSpot flags.

Commits: `470c077d25cb59155daa34c9afa4b2598c6f17eb` (VOID parser), `a437218dd2631ea294c113236d707b6649088a49` (legacy adapter), `563e171f301e27680f834465385b0988f9b014c8` (tests).

CI remains unverified; the Java unit workflow had been queued during the preceding batch. `JREUtils` still contains native runtime environment/JNI responsibilities and remains a legacy integration boundary.


## VOID instance model implementation migration — 2026-12-30

Moved the persisted/display instance model behavior into `git.artdeell.voidlauncher.instances.model`:

- `VoidDisplayInstance` now owns instance identity fields, storage-root attachment, icon-name sanitization and icon-file location.
- `VoidInstance` now owns instance configuration fields, repository attachment, persistence calls, argument-mode sanitization, icon encoding and launch configuration resolution.
- The old `git.artdeell.mojo.instances.DisplayInstance` and `Instance` classes are now deprecated compatibility adapters with no duplicate model implementation. Their inheritance chain preserves existing method/field access and the `mojo_instance.json` Gson field schema.
- `VoidInstanceIconProvider` now accepts VOID model types directly; the legacy icon provider remains a delegating adapter.
- Added a regression test asserting the legacy model classes inherit the VOID-owned implementations. Existing repository tests continue to cover load/write/rename and the legacy metadata contract.

Commits: `4e3f215b4bdeef17a10001675afcc3dd4c3f2c15` (VOID display model), `b34203e9e8b55c76875754cb11b13ed5d2193092` (VOID instance model), `217f610a46161f256733a5c7b13d0c552fa8f2ed` and `bce1df60f2cd70957c70a22085817453a5bc24ab` (legacy adapters), `e4fcc179c71696df300e75dec15382ebcf27e0e6` (adapter test), `59dac6d8027a4ef953c547d46838f46cbed2f16b` (VOID icon-provider API).

The VOID model still temporarily extends the legacy display adapter to preserve Java source/binary call compatibility while all existing UI callers use `Instance`/`DisplayInstance`. `VoidInstance` also still depends on legacy `Tools` and `LauncherPreferences` for path/preferences. CI remains pending; no build or device test is claimed.


## VOID-native instance repository API and UI migration — 2026-12-30

The instance repository now exposes VOID model types for its active API while preserving legacy entry points:

- Added `createInstanceModel`, `createDefaultInstanceModel`, `loadSelectedInstanceModel` and `loadAllInstanceModels`; the old `Instance`-returning methods remain deprecated adapters.
- Repository mutations (`write`, selection, rename and removal) now accept `VoidInstance` / `VoidDisplayInstance` types.
- Display discovery now deserializes directly into `VoidDisplayInstance`; `DisplaySnapshot.list` exposes VOID model types. The old `Instances.loadDisplay()` facade explicitly constructs compatibility `DisplayInstance` adapters so its public list type remains intact.
- Migrated the VOID instance editor, profile creation, delete dialog, content manager, installer, spinner and adapter to consume VOID model APIs/types instead of Mojo model classes.
- Added tests for the new repository model API and legacy setter/model adapters.

Commits: `3c5436b8f5f7991ce73ed22ba0ebecf7ac5a70c1` (mutation API types), `6bfbaa4d8c994844d95bb187359a9024344eed38` (installer), `366487d5688e572ade981edcd33c691d3edac36a` (adapter), `385ffb957a20eff36726b5bbfe13b7ccf29348fe` (spinner), `5cbf4602bbf66699887a1c662cc10f394244d677` (editor), `68534b830086319df02b7de8dfd31e9401e166a1` (content manager), `0c4e8e2e3c80312993c004f21d9e1ee686cf29c9` (delete dialog), `2091d7df0df9dd04fcc2344b575bd19d31f31dfe` (profile creation), `37ea110846092b3d3ca40e793990db2fbd580fa1` (VOID repository model APIs), `2e73e63bc6170d4984afc087c3d1cda14112533f`, `7f2426105f988ad9844bbd07d2de1ee66b9cf521`, `14c04f7c971b91c199fa514c8c8f02be04dd26b7` (VOID callers), `57958711de0a241c64dcac758a7c3596be6b7e1d` (API test), `947bd3b18652707014ffb1a88ae739a7ba4f480b` (make VOID APIs canonical), `5dc61751ab1a7685151070390a41dd053e63cb86` (VOID-native display snapshot), `3fe3c1a496fdd2860a404d642787d935d8b60938` (legacy display facade adapter), `b804e568aedde3670a7140c09495b901f90d33ac` (snapshot test), `96486b1715c0fd5606fbc0a4e39d1ce4de890fbd`, `a6b04072b8747968a041dffe0b9df1630581109f`, `fce31efac58afd5f2c33a22374e2298a986c18da` (VOID setter contract and compatibility bridge).

CI is still queued/pending in GitHub Actions; no pass is claimed. The new model currently uses the legacy `DisplayInstance` compatibility type as an intermediate superclass to preserve the existing type hierarchy; removing that bridge requires migrating the remaining public callers.


## JVM launch-argument construction moved into VOID — 2026-12-30

Further separated pure JVM launch configuration from the inherited JNI bridge:

- `VoidJavaArgumentBuilder` now owns the default JVM property list, RAM flags, user-property override resolution, resolver path, LWJGL library properties and process launch mechanism. `JavaRunner.getJavaArgs` delegates to it.
- `VoidJavaArgumentPreprocessor` now owns module-option normalization, unsupported-flag filtering, classpath removal, Java-agent detection and the Android 6 x86 signal workaround. `JavaRunner` delegates these operations.
- `VoidCacioArguments` now owns Java 8 boot-classpath assembly and Java 17+ agent/module-access arguments. `JavaRunner` delegates the Cacio setup while preserving the same jar directories and argument values.
- Historic `mojo.path.game` and `mojo.path.account` JVM properties remain deliberately emitted as compatibility keys because existing mod/runtime consumers may still read them; they are not new Mojo implementation dependencies.
- Added JVM tests for property overrides and RAM flags, duplicate/parser handling, unsupported argument removal, module options, Cacio Java 8/17 layouts and x86 workaround gating.

Commits: `5a701f19e483d92eaaad5c607b60939754386151` (builder), `e3600ddd4e6c876f4fb038e2014c0ef2fef5add9` and `ea0aa704c1e24e641c71bfb884cb7389cddfdbe1` (JavaRunner delegation/path adaptation), `e2f9908962e6cce58d8057b8ca2881cc2f70e3f0` (builder tests), `f055146f270f80a5b1fd4c4293ee0062cc852d63` and `1271b9a0b50befb8d093c2b349b0b1df4fecf5a4` (VOID preprocessor and delegation), `245fe284986c4a50d125092e5453940ced870086` (preprocessor tests), `d598a9ec05f6ebfcaf87eab251f0ec5ab99d8c08`, `9ebdd12ef1179c06d355834851d7e4b2f8d63298`, `c904ae31bdfa968e0e9bf2f8c3d50fd4dc1fb1b0` (x86 workaround and tests), `6d7110191f995b908b18d7d5a988c05ea2c62c9d` (JavaRunner import cleanup), `63eecfc1e3cfb7b139ff0543642f2e74a0d1f8f7`, `70d68707a9dd2e3c9937fece7442e7a8fde22713`, `32c18807b62875835e9783449c35554c3fb10300` (Cacio builder, delegation and tests).

CI remains queued/pending in the last observed Actions state. The JNI entry points and environment setup in `JavaRunner`/`JREUtils` remain legacy integration boundaries and were not renamed without coordinated native symbol migration.


## VOID JVM process environment construction — 2026-12-30

- Added `VoidRuntimeEnvironment` to own JVM `LD_LIBRARY_PATH` composition and the immutable `JAVA_HOME`, `HOME` and `TMPDIR` environment map.
- `JavaRunner` now delegates path composition and environment-value construction to the VOID helper; the final `Os.setenv` calls and `JREUtils.setLdLibraryPath` JNI bridge remain in the legacy launcher class because they are platform/native integration operations.
- Added tests for library search-path ordering, optional directories and deterministic environment key/value construction.
- Performed an offline Java 8 source-compatibility compile (`javac -source 8 -target 8`) of the extracted pure runtime helper classes and a smoke harness covering argument parsing/preprocessing, JVM defaults, Cacio Java 8/17 setup, VM lookup, memory-gap calculation and environment path composition. This is not an Android Gradle build and does not replace the pending GitHub workflows.

Commits: `8d1825fe339088108448f54d9ff7a149fafdb4da` (VOID environment helper), `981be1f2c910e546edf73a7ae954fb40484db88b` (JavaRunner delegation), `6fe9602353cb220bbdfd10e2ca78b93dcfe33906` (tests).


## VOID text, file I/O and storage-path ownership — 2026-12-30

- Added `VoidText` for string validation, null normalization and marker/terminator extraction. Legacy `Tools` methods are deprecated delegates; the VOID instance model and instance adapter now call `VoidText` directly, removing their `Tools` dependency.
- Added `VoidFileIO` for UTF-8 text reads/writes and byte-stream copies. The legacy `Tools.read/write` APIs now delegate to it while retaining their stream ownership semantics: text reads close their supplied stream; byte-copy writes leave the source stream open.
- `VoidApplication` now resolves account storage and cache directories directly from Android app storage rather than `Tools.DIR_ACCOUNT_NEW` / `Tools.DIR_CACHE`. Its instance repository prefers `VoidStoragePaths` and only falls back to the legacy configured path while storage is temporarily unavailable.
- Added JVM tests for whitespace validation, UTF-8 extraction, parent-directory creation and stream close/ownership behavior.

Commits: `cba5185182d3c609ef6721e11e2625de8c435840` (VoidText), `c94db07b2977cc5210aee36561a1f56aee8d4a10` (Tools text adapters), `22c94d35e1edd586d5fb32621023b1edf94b266d` (VOID model), `e59fdee231a73ad71ee13226093e8610818ff204` (VOID adapter), `b9d2aa49a7bca209f4f97ed42302eea5075ac97b` (text tests), `a7148e5e553b657c589092340083c422b0306733` (VoidFileIO), `db355bf49e2f126fd0e879d993a670805488fa88` (Tools I/O adapters), `772f2104a1fb3a9d74b2648927795f7e52ea9b2f` (I/O tests), `0e042bae57d1726eed9995c4f21d141ed5eb153a0` (account/cache paths), `28f8d119c5330416bdff7ff473021699ebd44cc8` (VOID storage resolver primary).

CI is still queued; no Android build or device validation is claimed.


## VOID display and preference utility migration — 2026-12-30

- Added `VoidDisplayUnits` for density conversion and even-pixel resolution scaling; legacy `Tools.dpToPx`, `pxToDp` and `getDisplayFriendlyRes` now delegate to it.
- `VoidLauncherPreferences` now uses `VoidArchitecture`, `VoidDeviceMemory`, `VoidJavaArgumentParser` and `VoidFileIO` directly for ABI classification, RAM-based defaults, JVM argument cleanup and CPU-frequency reads. Removed its direct `JREUtils` parser dependency and static import of the legacy `Architecture` helper.
- Added host tests for density conversion and even-resolution behavior.

Commits: `4f2b8b64fbe98e7d35e2ac0d774c89e00b2d124e` (VOID display utilities), `b7d67e41f590e5b2c08314c38dce9db1c01c2db0` (Tools adapters), `d3a34e8b63ec1d098aef3d0a08c0cc1d9f68a9ad` (tests), `d6a53356c58641f73f6515a649b82e44a40c1a33`, `c618f48308e373a9abf7d4d0f010f5dc5644ef01` (preferences migration).

Validation remains pending on GitHub Actions; no Android build is claimed.


## Runtime paths and remaining Tools utility extraction — 2026-12-30

- Added `VoidRuntimePaths` as the canonical resolver for game home, `.minecraft`, versions/libraries/assets/crash/control paths, runtime root, account directory, app data/cache and native-library directory. Its `GameLayout` derives every legacy game subpath from one root.
- `Tools.initEarlyConstants` and `Tools.initStorageConstants` are now deprecated adapters that populate the legacy static fields from `VoidRuntimePaths`; the path policy and derived-layout implementation live in VOID.
- `JavaRunner` no longer imports or references `Tools` path globals. Runtime home, Cacio files, account/game paths, cache, resolver config, native libraries and list cleanup now come from `VoidRuntimePaths` / `VoidCollections`.
- `VoidLauncherPreferences` resolves the runtime root through `VoidRuntimePaths` and no longer reads `Tools.MULTIRT_HOME`. Runtime descriptors are loaded once during default selection instead of scanning the same directory twice.
- Added `VoidAssetFiles` for asset extraction through `VoidFileIO`, `VoidErrorFormatter` for exception formatting, and `VoidCollections` for safe list clearing. Legacy `Tools` entry points delegate to these VOID helpers.
- `JavaRunner` and `VoidInstance` now consume `VoidLauncherPreferences` directly instead of the legacy `LauncherPreferences` class.
- Added tests for the derived storage layout, collection cleanup and exception formatting.

Commits: `3287368e3a8257c8bb839258415a212928439cf8` (asset helper), `3c98963cb361d9aed7fd6327c08f0792c6ce8cf7`, `077c86ff3c6c4e60db6d85d4445d62dab4291e1c` (Tools asset adapter/cleanup), `1113b63b9c9ec7d6f5219456f1c7a0491e45ff79`, `5d3f250fdf7bdaef15aa7679a4e92215805fe360`, `fd4e543941e2b4ab69121af0820491a422329b82`, `f49816e1f5936e02a86849d34dd51c0cc92bfb86` (VOID exception formatting), `a77cfe1c56f99ee4f03cda19d090f95ce98b8e2c`, `8bbff7ab77e984756446bd2dd4eb1d71d6d6f2cf` (runtime paths and collections), `129839b7e0d24635922e2ac56423f9cdc9f28674`, `dfa7b0322eef4c5961188278dc47124118ee92f3` (JavaRunner path migration), `414490e87b9f1d88595c7646c90ef786620fe4d1`, `757a7934fb1e2bcd0845099c4a459105fa82435e` (preferences runtime paths), `17392c7026ee2c06a6d0077a88a42971fe55f6d4`, `df6f678c55af7d6d0e26ee70202f15d02c9cadb1` (collection adapter/test), `6cd3549aa17b9c1a5fd707e0e601ee7fe66d9d98`, `26e1a912e0b4ae9fd0ea3a7d5b3c99ce6bf5ffd5`, `e19d9eaa88031a1dc4981dac91ff91bd55654564` (game layout and legacy bootstrap adapter), `a84b068a192d964383ecf17de94fa0e22252aa1e`, `8b429aa923793e3b588595d70d65dcca1d38fd8d` (VOID preference consumers).

CI remains queued/pending. The JNI startup methods, native environment bridge and old Logger/JREUtils dependencies remain integration boundaries.


## VOID storage bootstrap consumers migrated — 2026-12-30

- `JavaRunner` now has zero references to `Tools` path globals: game, account, runtime, cache, resolver and native-library paths all come from `VoidRuntimePaths`; list cleanup uses `VoidCollections`.
- `VoidLauncherPreferences` uses `VoidRuntimePaths` for runtime discovery and default control-layout resolution, and consumes `VoidLauncherPreferences` directly from the runtime/model layer. The legacy `Tools.initStorageConstants` call remains solely to populate static fields still consumed by un-migrated legacy screens/services.
- `Tools.initEarlyConstants` and `initStorageConstants` now delegate all derived path calculations to `VoidRuntimePaths.GameLayout` and the other VOID path methods.
- `VoidApplication` now checks storage through `VoidStoragePaths`, derives crash-report fallback storage through `VoidRuntimePaths`, kills the process directly, and no longer calls redundant `Tools.initEarlyConstants` after `VoidLauncherPreferences.loadPreferences` has already initialized storage. Its legacy architecture static-field assignment remains for un-migrated callers.
- Added `VoidRuntimePathsTest` to verify all game subpaths are derived consistently from the same root.

Commits: `74a4664b974dbefd854f0d5d99d567ccf2482d5e` (application storage lifecycle), `00a6f93994305ef9b872b04d03b36f34ab716efc`, `e285444e51752b787d5bd95c569fde0e58bee82c` (crash report storage), `eb674d8496eca7c8b98dd49d3ddf586b317aee6b`, `c415c23e3323db348c4173852086eaef6bf0c380` (preference control path), alongside the runtime path/bootstrap commits listed above.

GitHub Actions is still queued/pending. The Android app build and runtime/device behavior remain unverified.


## Additional Mojo utility and identity cleanup — 2026-12-30

- Added `VoidAppInfo` as the source of the application name and public homepage. The legacy `Tools.APP_NAME` and `Tools.URL_HOME` values now delegate to VOID; the homepage points to the official VoidLauncher repository rather than the Mojo site.
- Added `VoidMimeTypeResolver` for file-content/name MIME detection; `Tools.getMimeType` is now a compatibility delegate.
- Added `VoidReferences` and `VoidDeviceCapabilities`; the legacy weak-reference and gyroscope helpers now delegate to VOID implementations. The gyroscope resolver safely handles missing context/services.
- `VoidApplication` now performs its storage check through `VoidStoragePaths`, uses `VoidRuntimePaths` for crash-report fallback, removes redundant `Tools.initEarlyConstants`, and kills the process directly rather than calling `Tools.fullyExit`. The legacy architecture field is still assigned for callers not yet migrated.
- Added tests for MIME fallback and weak-reference access.

Commits: `3754694ea42b44102dc39bb626c00ed079481a17`, `d0c3b22bc3e67dfaf4ca891eb774c3029c21df6c` (VOID identity), `f635e6a1361b006b3fd4a000729a55fabcf492fb`, `7c8c824ec67f862fa5aece86df1d66f883c1e827`, `b279c06b61a6f38cb236728e1d718f0175d0b408`, `82c3135fb5709f3b688a6268a3af7b41e56d5df4` (MIME), `29264a235bf640e2878964c51164546aa87abb4b`, `0eeb50da78006583932cb4a9edb52c6b3265b6af`, `0cf7e52b03fe6dbd0ada804fb850c403b03fd53b`, `b41d1165dd2dbd17ff43c608b316aaeea51977f2`, `5615c7a1a0205307a6fa8949cf6de29ea06f7110`, `08841f273bd616cc876af201c34ccf93fc758e44` (references/device capability), `74a4664b974dbefd854f0d5d99d567ccf2482d5e`, `00a6f93994305ef9b872b04d03b36f34ab716efc`, `e285444e51752b787d5bd95c569fde0e58bee82c` (application storage lifecycle).

GitHub Actions remains queued/pending. No Android build or physical-device validation is claimed.


## VOID application, asset and lifecycle implementation ownership — 2026-12-30

- Added `VoidAssetManager`, which now owns bundled Java runtime installation, component version checks/extraction, default settings and untracked asset extraction. It uses `VoidRuntimePaths`, `VoidArchitecture`, `VoidAssetFiles`, `VoidFileIO` and `VoidRuntimeManager` directly, with no Mojo `Tools`, `Architecture`, Commons IO or `AsyncAssetManager` implementation dependency. The old `AsyncAssetManager` is a compatibility adapter; `VoidApplication` calls the VOID implementation directly.
- Added `VoidContextExecutor`, `VoidContextExecutorTask`, `VoidActivityRunnable` and `VoidMainThread`. The old lifecycle interfaces/class are adapters, and `Tools.runOnUiThread` delegates to VOID main-thread dispatch. `VoidApplication` now uses `VoidContextExecutor` directly.
- Added `VoidLocaleManager`; the old `LocaleUtils` class delegates to it. `VoidApplication` now uses the VOID locale manager directly.
- Added `VoidFatalErrorActivity` and `VoidCrashReporter`; the old `FatalErrorActivity` is a compatibility subclass, the manifest registers the VOID activity, and crash persistence/UI dispatch are owned by VOID. Crash reports use `VoidAppInfo` and `VoidBuildInfo` instead of the old Tools/BuildConfig call path.
- Added `VoidFiles` for path/name/directory operations; old `FileUtils` is now a compatibility facade, and `VoidApplication` uses `VoidFiles` directly.
- `VoidApplication` now has no imports from `git.artdeell.mojo`; its app startup, repositories, storage resolution, crash handling, asset runtime extraction, locale and lifecycle context dispatch all use VOID-owned classes. Remaining Android resources/build metadata are bridged through `R`/`BuildConfig` adapters elsewhere, and the main launcher activity is still inherited.
- Preserved public no-argument construction of the old `ContextExecutor` and `FileUtils` facades for source compatibility.

Commits: `25161362cf5cf6da80902be4bb3223031a679f67`, `5a951d456b0c8686d3f9679c59710bb5ee1109e4`, `c478e7dd753857962c814d67bc29df4f41fd977f`, `f9e0eefbf95ff783b108b1927eb2b5abb53a3765` (VOID asset manager), `dd6650010b1177712db27623aad7ac808a8372cb`, `314999a2d65d48207e458f0e35dd4d8205401fe6`, `0a16659f0e991894385ee6b5fee7e0498b6b5391`, `71dfd462ad45bbcb7beac60d92604ecb2f89ceaa`, `eb995ede77d872a577e59fea596bd5fb0b778d09`, `016a5cb0c4ce50e1482851e1eea81f20666f1baf`, `37ded12284e8f070e82c520e47090319daf2a2e9`, `1662932ab8d495a39f710cb7be49a11e35820a6b` (VOID context execution), `1f5ac2dad786b8a75d7534beb88eacbcf5aaa1c8`, `b9e0338bc4eb3e4ff1bb569f499e707579ea7198`, `5cf806424db3247a0741ce8950ed8c1da22f0a28`, `8c9529753339a2defd6d7bdc956e244335cdddb6` (VOID locale), `e84717331fc0685f70aa1b8ade50527c52c819d7`, `e5cc3084e45400821c4efbaa6409b7368339abd9`, `37a042cfe0f5403491dd93aa5cae45b3c15d102f`, `c8bb15fef9bed6f3fcf849e8046edc168f75874b` (VOID fatal activity), `b70196646145f9693524214b6de1b38e66d4b7a7`, `a250b938fe5f42b110733708891f5341d2cda01d`, `2782c5a9a21f692ae3c94987d5844288f5871797`, `af3a6b3b2dff86223c62ce745d57bf8396f61fd9`, `9202831264f63942d405fb80d37f1035dfe210b6`, `e3654eafbec5a84c077facc76d46b63827e91ca1` (build/crash identity), `9b346f9bd2016fe2e4b9cf149d65b6dfd1706e4e`, `c2486629078f0c0d06960cfc879f10d8c23d93f1`, `63e22a78a1fe8825e3376067d1a0e77ef0950bc3`, `24f551134c4079b600dc17bc530f73f47cb585b6` (VOID filesystem), `1568fa266a1d9c4c85798e9be7ee07017cbd85be`, `39bc9be91464e2db343e37386af519b144fa2fc6` (compatibility constructors).

GitHub Actions remains queued/pending; this batch has not been validated by an Android build or device test.


## 2026-12-31 — fatal-error process isolation and Binder payload verification handoff

A QA audit found two historical crash-path hazards. The current source already appears to contain the corresponding mitigations, but they are not yet backed by focused regression evidence:

- `VoidFatalErrorActivity` is declared with `android:process=":crash"` in the manifest. `VoidApplication.onCreate()` detects `:crash` using `VoidProcessIdentity.isCrashProcess()` and returns before installing the launcher fatal handler, scheduling runtime extraction or initializing launcher repositories. This addresses the former same-process kill race, provided the process identity check and manifest merge remain correct.
- The fatal-error intent now carries only a bounded summary, report path and saved flag. `VoidCrashReportText.summarize/limitSummary/read` cap Binder summary and report text; no Throwable object is serialized by `VoidFatalErrorActivity.showError()`. This addresses the former oversized Binder transaction risk.

Please add or run focused validation for:
1. Process identity: exact package `:crash` is detected; launcher/game/gui-installer are not; null/empty process names are safe.
2. Crash-process startup: no runtime extraction, preference bootstrap, repositories or nested fatal-handler installation are started in `:crash`.
3. Fatal UI delivery from launcher, game and gui-installer process contexts; verify the dialog survives source-process termination.
4. Bounded summary/report behavior with huge messages, nested causes and suppressed exceptions; verify no Throwable extra is sent through Binder.
5. Manifest merger output preserves `android:process=":crash"` on `VoidFatalErrorActivity` in both full-debug and no-runtime APKs.

Do not claim these mitigations validated from source inspection alone. Coordinate with Agent 5 for emulator instrumentation and preserve existing app/process ownership.


## VOID Java runtime, diagnostics and Minecraft options ownership — 2026-12-31

The Java-side extraction continued in the existing VOID package. Compatibility classes remain available where callers or JNI still require their historical entry points; these adapters are not counted as full dependency removal.

- VoidRuntimeEnvironment owns JVM environment construction and validation, custom environment overrides, and JRE log capture. The custom_env.txt reader now caps input at 256 KiB, resolves the canonical file beneath the configured game directory, parses into a temporary map, and only applies entries after the complete file is read. Invalid environment keys/values are rejected before native setenv.
- JREUtils remains a compatibility bridge for JNI-facing operations. Its runtime Java helpers delegate to VOID, but the mojort native library is still loaded for remaining compatibility symbols; this is an explicit unresolved Mojo dependency, not a completed replacement.
- VoidLogger owns the native logging API through libvoidruntime; the historical Logger class is a deprecated adapter.
- VoidMinecraftOptions owns options parsing, persistence, scale calculation and listener management. MCOptionUtils remains an adapter. The observer now watches the parent directory and filters options.txt events so file replacement/move operations do not silently detach the watcher. The list parser preserves the legacy whitespace and unbracketed-value behavior.
- VoidKeycodeMapper and VoidInputBridge provide VOID-facing key mapping and input dispatch. The current dispatch still reaches the legacy Platform.PLATFORM backend through VoidRuntimeBridge; therefore the Android platform/input stack is not yet independent.
- VoidGpuInfo owns the GPU capability query; GpuUtils is a compatibility adapter. VoidLibraryPlugin owns optional native-plugin discovery while preserving the external companion-package identifiers required for installed plugin compatibility.

Focused JVM tests cover custom environment parsing, size and canonical-path boundaries, option-list compatibility and observer event filtering. A prior test failure exposed a whitespace expectation mismatch in the new options parser test; the expectation was corrected to match the original parser contract. The newest Java unit-test workflow run observed for this batch is 52984349503 (commit 3c037ab3649c05bc4676e6895c79f7107d20932a), queued at the last poll. No pass is claimed until that run completes. No integrated APK or physical-device validation is claimed.

Remaining gates:
1. Complete a repository-wide caller inventory before deleting any compatibility facade or JNI entry point.
2. Replace the mojort runtime hook only after all native/JVM symbols and library load order are mapped and validated.
3. Replace the legacy Android Platform backend/state ownership without disturbing GLFW/SDL renderer work or control-layout compatibility.
4. Keep external companion package IDs and third-party notices where required; do not misclassify them as VOID-owned.
5. Re-run the Java suite and integrated Android build after the current concurrent commits settle, then validate JRE launch, log capture, keyboard/mouse input and options updates on-device.


## VOID runtime selection and archive I/O extraction — 2026-12-31

- VoidRuntimeUpdateCoordinator now has a VOID-native entry point that accepts the required Java major version. The core path loads the selected VoidInstance model from VoidInstanceRepository, resolves the profile/default runtime through VoidRuntimeManager, and obtains runtime, cache and native-library paths from VoidRuntimePaths. Device ABI selection uses VoidArchitecture, and failures use VoidRuntimeSelectionException.
- The historical JVersionList.Version/RuntimeSelectionException overload remains as a deprecated compatibility adapter. The Mojo-hosted signed runtime feed, its existing verification certificate, legacy resource IDs and ProgressLayout presentation remain unchanged; this migration does not claim runtime-feed independence.
- VoidRuntimeManager no longer imports Apache Commons IO for runtime archive file copies. It now uses the VOID-owned VoidFileIO stream-copy contract for compatibility-library copies and tar-entry extraction. Apache Commons Compress/XZ remain intentional third-party archive decoders.
- Added focused coverage for the immutable runtime exception details consumed by the compatibility adapter.

Validation: Java unit workflow 52984766337 passed for commit a45f4dc3cdb09ab74a4b601e7eb3c0518cf36f35, covering the custom environment, options parser and observer changes. The newer Java unit workflow 52985359330 (commit a072abcd43104c50d341e799f7cc9eefa4c84272) was pending at the last poll, so the runtime-selection refactor is not yet CI-validated. The Android integrated run 52985316951 was also pending; no APK or device validation is claimed.
