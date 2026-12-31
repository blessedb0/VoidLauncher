# VOID Laucher — Agent 4 QA, Integration and Reliability

Updated: 2026-12-30 19:01 -03:00
Repository: `blessedb0/VoidLauncher`
Required branch: `void-launcher`
Mission state: IN PROGRESS

## Mission

Integrate and validate work from Agents 1, 2 and 3; identify regressions and cross-module contract failures; implement safe corrections outside protected work areas; maintain evidence and repeat the QA cycle. This mission is not complete.

## Checkpoint 1 — repository recognition

### Git state observed remotely

- Repository: `blessedb0/VoidLauncher`; public; connected account has push/admin permissions.
- Default branch: `void-launcher`.
- Branch exists and was observed at HEAD `660f1fe1f5f93b0edd5c8ec6a54f6b74ff6791e4`.
- Latest commit: `refactor(input): dispatch key mappings through VOID input bridge`.
- Parent commit: `6cc3ab7f4ee50eeec2127056a9c59091b8143596`.
- Branch protection is disabled according to the GitHub branch endpoint.
- Remote GitHub state was inspected. No local clone, local `git status`, or local build was performed; do not imply otherwise.
- No release, version change, branch creation, force push, or destructive operation was performed.

### Recent activity and CI state

The latest commit history shows a dense series of changes in keyboard/input dispatch and GPU information abstraction. The latest commit changes `VoidKeycodeMapper.executeKeyIndex` to dispatch through `VoidInputBridge`.

At the time of this checkpoint, the following workflow runs for HEAD `660f1fe1f5f93b0edd5c8ec6a54f6b74ff6791e4` were queued/pending, not approved:

| Workflow | Run | Job state |
|---|---:|---|
| VOID Java Unit Tests | 550 / 52843170874 | queued |
| VOID Mesa — launcher integration candidate | 485 / 52843170872 | queued |
| Void Laucher • Android | 892 / 52843170864 | queued |

Earlier runs in the same commit burst include cancelled attempts. Cancellation is not a code failure and is not a passing result. Poll the three HEAD runs before making claims about validation.

### Documentation and ownership inspected

- `AGENTS.md` and `CLAUDE.md`: preserve stable launch/auth/instance/store/renderer/controls behavior; retain legal notices; do not rename JNI or Android identity without full migration; compile is insufficient for native/runtime changes.
- `docs/AGENT_2_PROGRESS.md`: Agent 2 owns Android identity, Java/Kotlin architecture, runtime distribution, provenance, supply chain and integration quality. Mesa/EGL/GLES/Vulkan renderer implementation remains Agent 1's protected area.
- `docs/AGENT_3_PROGRESS.md`: Agent 3 owns controls/input migration. Recent work includes bounded archive import, transactional layout storage, gamepad persistence, pointer tracking, tap/scroll/gesture migration, layout conversion and input bridge/modifier/key mapping. The log explicitly says CI and device validation are pending.
- `docs/INDEPENDENCE_STATUS.md`: last recorded estimate is 36% (provisional, dated 2026-12-28). This is not recalculated by Agent 4. It documents major remaining legacy Android identity, Mojo-hosted GLFW/MojoExec and Java runtime/LTW dependencies, and outstanding device validation.
- `docs/MESA_VOID_MIGRATION.md`: Mesa 26.3.2 source pipeline and structural/ELF candidate checks exist, but candidate APK/device/Minecraft validation remains a gate. It records a Zink/Turnip packaging and renderer-contract distinction; do not select the legacy Freedreno path for that candidate.
- `.gitmodules`: GLFW and MojoExec still point to MojoLauncher-hosted repositories; SDL, OpenAL Soft, Oboe and CacioCavallo are external upstream dependencies. Keep these distinct and retain provenance/licensing.
- No `docs/AGENT_1_PROGRESS.md` was found in the repository tree during this scan. Agent 1 work is visible in native/Mesa commits and migration documentation; obtain/identify its authoritative current progress record before attempting protected renderer changes.

## Findings and risks

### High-priority validation gate

1. HEAD CI has not completed at this checkpoint. Java, Mesa candidate and integrated Android builds are all queued. No unit-test pass, APK build pass, or device behavior is claimed.
2. Controls/input has extensive new VOID-owned logic but its own progress record repeatedly marks CI and Android hardware validation pending. Touch, keyboard, mouse and gamepad integration must remain open until tests and device checks are evidenced.
3. Mesa candidate documentation distinguishes successful source build/static packaging from production readiness. Integrated APK and physical Android/Minecraft renderer validation remain outstanding.
4. Android package identity remains transitional. Do not rename namespace/application ID or provider authorities as a cleanup-only task; this is a data/update compatibility migration.
5. GLFW and MojoExec remain MojoLauncher-hosted submodules and native compatibility paths. Do not remove or rewrite them without full API/ABI, licensing and runtime replacement evidence.
6. The Java 8 runtime feed and LTW provenance/redistribution requirements remain external gates as described by Agent 2.
7. The branch is not protected. Be especially strict about re-reading HEAD before every write and never use force updates.

### CI workflow observation

`.github/workflows/android.yml` says Java-only changes are covered by the dedicated JVM workflow, but its push path filters also include broad `app_void/src/main/java/**`. Consequently, Java-only commits can trigger the integrated Android workflow as well. This may explain redundant expensive runs during rapid input commits. This is a coordination item for Agent 2, not changed here because the workflow is integration-sensitive and Agent 2 owns it.

### Repository hygiene item

The tracked path `app_void/debug.keystore` exists and is referenced by the Android workflow path filters. Its role and whether it is a standard debug-only key must be confirmed from Gradle/signing configuration and repository history before any action. Do not delete or rotate it blindly; do not expose its bytes.

### Controls code review note

`VoidKeycodeMapper` contains a `Arrays.binarySearch` over its explicit Android keycode table. The table appears deliberately ordered by Android keycode values in the inspected source; this was not classified as a defect. Add/retain a sortedness and round-trip test if the mapper is next modified. No change was made to Agent 3's protected code.

## Files changed by Agent 4

- `docs/AGENT_4_PROGRESS.md` — this checkpoint and evidence log.

No application source, Gradle file, native source, workflow, submodule pointer, signing key or version was modified in this checkpoint.

## Tests and validation actually performed

- GitHub repository metadata, branch, recent commits and recursive tree: inspected remotely.
- `AGENTS.md`, `CLAUDE.md`, Agent 2/3 progress logs, independence status and Mesa migration docs: inspected.
- `.gitmodules`, Android, Java test and Mesa integration workflow definitions: inspected.
- HEAD Java/Mesa/Android workflow job records: inspected; all queued.
- Local Gradle tests/build, native host tests, APK inspection, emulator, physical Android device and Minecraft session: NOT RUN by Agent 4.

## Current criterion states

| Criterion | State |
|---|---|
| Repository/branch recognition | CONCLUÍDO for this checkpoint |
| Agent ownership and documentation discovery | EM ANDAMENTO |
| Full Java/Kotlin integration audit | NÃO INICIADO |
| Native/Mesa integration audit | EM ANDAMENTO; device validation pending |
| Controls integration audit | EM ANDAMENTO; CI/device validation pending |
| Dependency/provenance audit | EM ANDAMENTO |
| HEAD CI workflows | AGUARDANDO CI |
| Integrated APK validation | AGUARDANDO CI |
| Physical Android/Minecraft validation | AGUARDANDO VALIDAÇÃO EM DISPOSITIVO |
| Regressions fully triaged | NÃO INICIADO |
| Mission completion | NOT COMPLETE |

## Exact next actions

1. Re-read the branch HEAD and the three current workflow runs; collect job steps/logs after they start or complete.
2. Inspect Agent 2's latest progress-log tail and locate Agent 1's authoritative status/handoff in the current docs/commits.
3. Trace the latest input commits across `VoidInputBridge`, `VoidRuntimeBridge`, game input processors and native dispatch; do not edit Agent 3's protected files. Record contract mismatches for Agent 3 with file/symbol evidence.
4. Inspect the full Android workflow trigger filters and signing configuration around `app_void/debug.keystore`; coordinate any workflow/signing change with Agent 2.
5. Continue a source-level integration audit of Java runtime, game activity/service, renderer handoff, EGL/GLES/Vulkan provider and controls lifecycle. Prioritize reproducible critical/high defects outside protected work areas.
6. After each coherent QA batch, update this log with commit, changed files, exact commands/runs, results and outstanding gates.

## Checkpoint continuation rule

This checkpoint is not a completion report. At the next session, verify the live branch and HEAD before relying on any recorded state, then continue at the exact next actions above. Preserve all concurrent agent work.


## Checkpoint 2 — deeper input/runtime contract and build identity review

### Confirmed input ownership boundary

The source-level call graph confirms that the new VOID input bridge is currently a compatibility adapter over the inherited game platform, not an independent platform implementation:

- `VoidInputBridge.sendKeyPress` calls `VoidRuntimeBridge.sendKeyEvent`.
- `VoidRuntimeBridge.sendKeyEvent`, `sendMouseButtonEvent` and `sendScrollEvent` dispatch to `git.artdeell.mojo.game.platform.Platform.PLATFORM`.
- Cursor access in `VoidRuntimeBridge` reads/writes `Platform.cursorX/cursorY`.
- `VoidTouchEventProcessor` still imports `Platform` and `LauncherPreferences`, updates legacy cursor state and calls `Platform.sendCursorPosition()`.
- `VoidGameView` is VOID-namespaced but still imports/uses legacy `CallbackBridge`, `Tools`, `ControlLayout`, `Gamepad`, `Platform`, `LauncherPreferences`, `MCOptionUtils`, `R` and legacy static callbacks. It also uses legacy platform grab/cursor interfaces.

This is a concrete integration/independence boundary, not a confirmed runtime defect. It is within Agent 3's controls/game-input ownership and overlaps Agent 2's Android/application migration. No protected source was changed. The responsible agents should agree on a staged contract migration: VOID-owned platform input interface, explicit cursor state/dispatch, gamepad contract, preference access and lifecycle ownership, with source-compatible adapters retained until all callers and device behavior are validated.

### Game view lifecycle items for test coverage

The inspected `VoidGameView` currently cancels the active touch processor and detaches pointer capture in `onDetachedFromWindow`, while a static grab listener and cursor proxy are registered through the legacy Platform. Integration tests should verify attach/detach/re-attach, active-view replacement, cursor callback routing, pointer capture teardown, processor switching, and platform shutdown ordering. These are test requirements, not asserted failures.

### Signing-key classification

- `app_void/debug.keystore` is tracked, and `.gitignore` excludes new `*.keystore` / `*.jks` files.
- The app Gradle configuration explicitly calls it `customDebug`, uses the conventional Android debug alias/password, and documents that it preserves in-place update compatibility with published 1.3.x debug APKs.
- The debug build type uses this config and adds the `.debug` application ID suffix. The release build type does not explicitly select this custom debug signing config.
- This is therefore an intentional debug update-compatibility artifact, not evidence of a production release signing key. Do not delete/rotate it as cleanup. Keep the workflow path filter and compatibility contract coordinated with Agent 2.

### Android workflow trigger finding — refined

The Android workflow comment says integrated builds are reserved for native/build/resource batches and Java-only changes are covered by JVM tests, but the push path list includes broad `app_void/src/main/java/**`. Java-only changes therefore also enqueue integrated Android builds. The latest Agent 3 commits caused Android/Mesa/Java workflow runs; the HEAD runs were still queued/pending at the last poll. Recommend Agent 2 narrow the Android path filter to the actual integration-sensitive Java files/packages or dispatch manually for Java-only batches, while retaining all JNI/native, manifest, renderer, resource and build inputs. No workflow was changed.

### Current branch and validation recheck

- Agent 4 documentation commit: `07de90c00a9974c13c4ad8b4221079fdcb5a100a`.
- Latest source under test remains commit `660f1fe1f5f93b0edd5c8ec6a54f6b74ff6791e4`; Agent 4's documentation-only commit is outside the Android/Java/Mesa workflow path filters.
- Run `52843170874` (Java), `52843170872` (Mesa candidate) and `52843170864` (Android) were still queued/pending at the last poll. No step logs were available because jobs had not started.
- No local tests/build/device validation was performed.

### Next exact action

Continue polling the three HEAD runs; once active/completed, fetch job steps and full logs for any failure. In parallel, map the VOID game-view/platform callback lifecycle and report the concrete legacy contract boundaries to the Agent 3/Agent 2 work queues without modifying their protected code.


## Checkpoint 3 — native JNI declaration and CI coverage audit

### Java-to-native declaration coverage

A source-level cross-check compared all ten native methods declared by `VoidRuntimeBridge` with the 17 C translation units under `app_void/src/main/jni/voidruntime/`. Every declared JNI symbol has a matching implementation:

- `setBigCoreAffinityEnabled` → `void_runtime_affinity.c`
- `configureEglLibrary`, `prepareIsolatedEgl`, `prepareGlesClient`, `prepareIsolatedGlesClient` → `void_runtime_gles_client_jni.c`
- `setDisplayParams` → `void_runtime_display_jni.c`
- `setNativeLibraryDir` → `void_runtime_paths_jni.c`
- `configureCustomVulkanDriver`, `setQglConfigPath`, `preloadVulkan` → `void_runtime_vulkan_config_jni.c`

The CMake `voidruntime` shared-library target includes the matching JNI translation units and links `log`, `dl` and `android`. It also links the provider/loader components and is explicitly asserted to remain a `SHARED_LIBRARY`. This is positive static wiring evidence only; it does not prove the library was packaged in the current APK or that JNI calls succeed at runtime.

### Native test coverage and integration boundary

`.github/workflows/void-native-provider-tests.yml` compiles/runs host tests and validates GLFW, SDL and MojoExec patches against pinned source. Its latest run state was not established in this checkpoint; the current recent-runs listing did not include a run for the workflow in its first 30 results. Query the dedicated workflow history separately before treating it as passing.

The native workflow tests are host-side adapter/provider checks. They do not replace Android NDK build, ELF inspection of the final APK, device EGL/GLES/Vulkan initialization, or Minecraft launch validation.

### Input test gap

The recursive source tree contains tests for pointer motion, scroll, tap sequence and timed gestures, plus controls model/storage/import/gamepad repository tests. No test file named for `VoidInputBridge`, `VoidInputModifiers` or `VoidKeycodeMapper` was found in the current tree. This is a coverage gap to coordinate with Agent 3; it is not evidence of a failure. Suggested pure-JVM coverage: modifier bit composition and transitions, key-index round trips/unknown fallback, and a fake dispatch seam for key/mouse/scroll event ordering. Do not add tests by changing Agent 3's protected code without coordinating the owner.

### CI recheck

At the latest poll, Java run `52843170874`, Mesa integration run `52843170872` and Android run `52843170864` were still queued/pending. No logs or completed steps were available. Previous rapid-commit attempts were cancelled by workflow concurrency and must not be counted as failures or passes.

### No source changes

This checkpoint only inspected source and workflow definitions. No native, JNI, controls, Gradle or workflow files were changed.


## Checkpoint 4 — CI queue saturation and ownership handoff

### Confirmed CI queue condition

A fresh repository Actions query returned 100 recent runs. The observed aggregate was:

- 34 `VOID Java Unit Tests` runs queued with no conclusion.
- 1 current `VOID Mesa — launcher integration candidate` run pending.
- 1 current `Void Laucher • Android` run pending.
- 32 Android runs cancelled.
- 32 Mesa integration candidate runs cancelled.

The current Java test workflow has no `concurrency` group, unlike Android and Mesa integration workflows, which use `cancel-in-progress: true`. The Java workflow's broad source path filters therefore enqueue a separate run for many rapid commits, producing a large backlog. This is an operational CI reliability issue, not a test failure.

**Recommended owner action:** Agent 2 should consider a branch-scoped concurrency group for `void-java-tests.yml` so newer commits supersede stale queued Java runs, or use a non-cancelling strategy if every intermediate commit must be audited. The tradeoff must be explicit: latest-HEAD validation is useful for integration, but cancelling older runs loses per-commit test evidence. Agent 4 did not modify this Agent 2-owned workflow.

### Native workflow status

The `VOID Native Provider Host Tests` workflow is enabled. No run for it appeared in the latest 100-run listing, consistent with the recent commits being Java/input-only rather than native source changes. Do not infer a current pass from the workflow being enabled. The workflow's declared tests cover host provider/adapter behavior and pinned GLFW/SDL/MojoExec patches.

### Validation status update

The three source-HEAD runs `52843170874`, `52843170872` and `52843170864` remain queued/pending in the latest available run listing. The Java backlog is the current CI bottleneck. No local test/build or device validation was performed.

### Ownership handoff items

- Agent 2: Java workflow queue policy and Android path-filter scope; review debug signing compatibility only if changing the APK identity/update path.
- Agent 3: close the input-to-platform boundary and add isolated tests for `VoidInputBridge`, `VoidInputModifiers` and `VoidKeycodeMapper`; maintain lifecycle/device validation for touch, keyboard and gamepad.
- Agent 1: provide/identify the current native/Mesa progress handoff; continue to own EGL/GLES/Vulkan/Mesa renderer implementation and device approval.

No application, native, workflow, signing, submodule or version file was changed in this checkpoint.


## Checkpoint 5 — application/game layer integration scan

### VOID application boundary

Positive evidence:
- `VoidApplication` itself imports VOID-owned account/instance repositories, storage, lifecycle executor, crash reporting, preferences, locale and asset managers. It contains no direct `git.artdeell.mojo` imports in the inspected source.

Remaining application/game integration:
- `VoidGameActivity` is VOID-namespaced but still imports `git.artdeell.mojo.CallbackBridge`, `Tools`, `R`, legacy control model/editor types, `Platform`, `DummyBackend`, `QuickSettingSideDialog`, and other inherited input classes.
- `VoidGameActivity` uses the legacy static `Platform.PLATFORM` and `CallbackBridge` contracts alongside VOID runtime, game service, game runner and renderer classes.
- `VoidGameView` similarly remains an adapter over the legacy platform/callback/resource/control contracts.
- `VoidRuntimeManager` is VOID-owned for runtime inventory/metadata/installation but still consumes legacy `R`, `com.kdt.mcgui.ProgressLayout` and Apache Commons archive/compression/IO libraries. Those dependencies need separate classification (generated Android resources, UI compatibility, and third-party libraries respectively); they are not automatically Mojo implementation dependencies.
- The main app namespace/application ID remain `git.artdeell.mjlaunch` / `git.artdeell.mjlaunch.debug` as confirmed in Gradle. Package identity migration remains a separate coordinated compatibility project.

This establishes that ownership has moved substantially in application startup and repositories, while the main Minecraft activity/view and platform event contract remain strongly coupled to inherited implementations. No attempt was made to rewrite these protected call paths.

### Native runtime linkage

Positive static wiring:
- All ten `VoidRuntimeBridge` native declarations have matching JNI exports in the current `voidruntime` C sources.
- CMake explicitly builds the `voidruntime` shared target and includes the JNI source files.
- CMake links `glfw`, `mojoexec`, `SDL3-shared` and `mojort` with the VOID runtime target as part of the current compatibility integration.

Remaining boundary:
- The presence of a VOID shared library does not mean GLFW/MojoExec are replaced. `mojoexec` remains a native consumer/hosted submodule and the existing bridge still uses the legacy Java Platform for input.
- Final APK dependency closure, SONAME/DT_NEEDED consistency, ABI packaging and runtime load order still need an integrated artifact audit and Android execution.

### New criterion notes

- Java application startup/repository ownership: source-level positive evidence, but end-to-end launch integration remains EM ANDAMENTO.
- Game activity/view/input ownership: EM ANDAMENTO; inherited platform and callback contracts remain.
- JNI declaration-to-export mapping: CONCLUÍDO at source-symbol level only.
- Native library packaging/load order: AGUARDANDO APK/NDK validation.
- Android identity migration: BLOQUEADO por compatibilidade de dados/atualização e coordenação entre agentes.

No source or workflow changes were made in this checkpoint.



## Checkpoint 6 — runtime diagnostics side-effect review

### Confirmed issue for Agent 2

A focused review of `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java` found that `redirectAndPrintJreLog()` starts its capture loop by executing:

```java
new ProcessBuilder().command("logcat", "-c")
        .redirectErrorStream(true).start().waitFor();
```

This clears the Android device's shared logcat buffers before the VOID-specific filtered capture begins. Android logcat is a system-wide diagnostic facility, not a private per-process stream; clearing it can erase unrelated application/system evidence and race with other diagnostics or crash reporting. The subsequent capture already filters the relevant tags, so clearing the global buffers is not required to obtain a VOID-specific stream.

**Severity:** medium reliability/diagnostics side effect; not a proven Minecraft launch failure.

**Recommended correction for Agent 2:** remove the global `logcat -c` invocation. If a clean capture boundary is required, use a process-local timestamp/marker or filter records after the capture starts; do not mutate the shared device log buffers. Add a focused test or injectable process-launch seam to assert the capture path never issues a global clear command. Confirm that no other runtime path depends on clearing logcat before changing it.

### Evidence and ownership

- Source: `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java`.
- The clear command executes inside each restart attempt, before starting the filtered `logcat -v brief -s ...` process.
- The runtime/environment implementation is part of Agent 2's protected Android/runtime ownership. Agent 4 did not modify it.
- This is a source-review finding only; no Android device reproduction or test execution was performed.

### Validation and mission state

- No source, build, workflow, signing, native or version file was changed.
- No CI run was triggered by this documentation-only checkpoint.
- Android build, logcat behavior on device, JVM CI and Minecraft launch remain unvalidated by Agent 4.
- Mission remains IN PROGRESS; this finding is handed to Agent 2 for implementation and validation.


## Checkpoint 7 — JVM argument parser correctness review

### Confirmed ordering defect

Source reviewed:
- `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidJavaArgumentParser.java`
- `app_void/src/test/java/git/artdeell/voidlauncher/runtime/VoidJavaArgumentParserTest.java`

The parser is on the active launch path: `VoidGameRunner` calls `JREUtils.parseJavaArguments()`, which delegates to `VoidRuntimeEnvironment.parseJavaArguments()`, which calls `VoidJavaArgumentParser.parse()`.

The parser iterates the separator *types* in a fixed array order (`-XX`, `--`, `-D`, `-X`, `-javaagent`, etc.) and extracts all arguments of one type before moving to the next. It therefore does not preserve the order in which the user entered JVM arguments.

Concrete source-level reproduction:
- Input: `-Xmx2048M -Dfoo=bar --add-opens=java.base/java.util=ALL-UNNAMED -javaagent:/tmp/agent.jar`
- The parser's extraction passes emit the `--add-opens` option, then `-Dfoo=bar`, then `-Xmx2048M`, then the agent option, rather than preserving the original sequence.

Argument order can be semantically significant for repeated JVM options and agents; silently reordering user input is therefore a correctness risk. Existing tests assert only membership and count, so they do not detect this behavior.

### Confirmed whitespace loss

The parser applies `arguments.trim().replace(" ", "")` before tokenization. This removes every ordinary space, including spaces inside a user-supplied property value or quoted argument, rather than only separating tokens. For example, a property value such as `-Ddisplay.name="My World"` is changed before parsing and cannot be preserved as entered. It also silently drops otherwise valid `-D`/`-X` arguments whose values contain more than one `=`: the multiple-equals branch only accepts tokens beginning with `--`. For example, `-Dservice.url=https://host/path?a=1` is discarded because the URL contains another equals sign. More generally, tokens that do not begin with one of the hard-coded separator prefixes are discarded entirely, including valid JVM flags such as `-ea`, `-da`, `-agentlib:...` and `-agentpath:...`; the parser is not a general JVM argument tokenizer.

### Recommended correction for Agent 2

Replace the separator-family extraction passes with a single left-to-right tokenizer that:
- preserves original argument order;
- treats whitespace as a separator only outside quoted regions;
- supports escaped quotes/backslashes or explicitly rejects unsupported quoting without silently rewriting values;
- retains repeated options and comma-separated option values;
- has exact-sequence tests, including mixed `-X`, `-D`, `--`, `-XX`, and `-javaagent` arguments, plus quoted values containing spaces.

The parser is part of Agent 2's protected runtime implementation. Agent 4 did not change it. This is a static source finding; no JVM unit test or Android build was run in this session.

### Mission state

- Runtime diagnostics global-log clearing and JVM argument ordering/whitespace defects are now recorded for Agent 2 in this QA log.
- No source code, Gradle, workflow, native, signing, or version files were modified by Agent 4.
- Mission remains IN PROGRESS; neither issue is considered fixed until the owning implementation and tests are updated and validated.


## Checkpoint 8 — confirmed Android compile blocker in game activity

### Finding: unresolved executor type

Current source:
- `app_void/src/main/java/git/artdeell/voidlauncher/game/ui/VoidGameActivity.java`
- `app_void/src/main/java/git/artdeell/voidlauncher/concurrent/VoidContextExecutor.java`

The activity imports the real type `git.artdeell.voidlauncher.concurrent.VoidContextExecutor`, and valid calls to `VoidContextExecutor.setActivity(this)` / `VoidContextExecutor.clearActivity()` are present. However, two other call sites use the identifier `VoidVoidContextExecutor`:
- `VoidGameActivity.java:234` — `VoidVoidContextExecutor.setActivity(this)`
- `VoidGameActivity.java:355` — `VoidVoidContextExecutor.clearActivity()`

No `VoidVoidContextExecutor` source file exists at the expected package path, and repository code search returned no matching type. The imported `VoidContextExecutor` does define both methods. These unresolved identifiers are compile-time errors unless another generated source/type is introduced; no such source was found in this audit.

**Severity:** critical build blocker, pending confirmation by the current Android/JVM CI job. The deterministic correction is to use the imported `VoidContextExecutor` at both call sites, then run the Android Java compilation and unit-test workflow. Do not infer a successful build until CI confirms it.

### Ownership and action

This is in Agent 2's protected game/application migration area. Agent 4 did not edit the activity. It is recorded as an immediate owner handoff rather than risking an overlapping source write.

### Evidence boundary

- The activity source and executor class were fetched from the live `void-launcher` branch.
- The executor declaration exposes `setActivity(Activity)` and `clearActivity()`; the activity contains both correctly spelled calls elsewhere.
- No local compile was run. This is a source-level compile error determination, not a report of a failed CI run.
- The latest documentation-only commits do not trigger the Android or Java test path filters. Query the next source-triggered workflow run for confirmation.

Mission remains IN PROGRESS. Do not consider the Android integration gate satisfied until this defect is corrected and the current integrated build passes.


## Checkpoint 9 — runtime environment secret disclosure review

### Finding: environment values are written verbatim to the launcher log

In `VoidRuntimeEnvironment.setGameEnvironment()`, the implementation iterates every environment entry and appends both the key and its complete value to `VoidLogger` before calling `Os.setenv()`.

The environment map includes values loaded from the user's `custom_env.txt` file. That file accepts arbitrary `KEY=value` entries, so users may reasonably configure tokens, credentials, private endpoints or other sensitive values. Writing the full value to the game log can expose those secrets in diagnostics, crash reports or logs later shared for support.

**Severity:** medium security/privacy issue; actual exposure depends on what the user stores in `custom_env.txt` and how logs are shared.

### Recommended correction for Agent 2

Log only the environment variable name and a fixed redaction marker, never the value. If troubleshooting requires value visibility, use an explicit allowlist of non-sensitive keys and still redact path/user-specific values. Add a test around an injectable environment logger to assert that a sentinel secret never appears in emitted diagnostics.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java`, inside `setGameEnvironment()`. This remains Agent 2's protected runtime area; Agent 4 did not modify it.

### Mission state

The runtime audit now has three concrete owner handoffs: global logcat buffer clearing, JVM argument order/whitespace corruption, and environment-value disclosure. All are source-review findings; no Android device test or Gradle task was run. Mission remains IN PROGRESS.


## Checkpoint 10 — game launch policy and renderer environment logging

### Finding A: launch path rewrites the user's Minecraft render-distance option

In `VoidGameRunner.checkRenderDistance()` / `launchGame()`, when the Adreno/LTW compatibility condition is met and the parsed render distance exceeds 7, the launcher displays a warning and then writes `renderDistance=7` through `MCOptionUtils.set()` and `MCOptionUtils.save()`.

This is a persistent edit to the user's Minecraft graphics configuration. The VOID project requirement is to preserve the user's Minecraft graphics settings and not trade visual quality for launcher-side optimization. Even though the current path is conditional and follows a warning dialog, it changes the saved game option rather than merely informing the user.

**Recommended correction for Agent 2:** remove the automatic `MCOptionUtils.set/save` mutation. Keep a compatibility warning that explains the driver limitation and let the user decide in Minecraft; if a temporary session-only override is technically necessary, it must not overwrite `options.txt` and must be explicitly opt-in. Add a regression test proving launch preflight does not persistently alter render distance.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/game/launch/VoidGameRunner.java`, `checkRenderDistance()` and the `isLtw && checkRenderDistance(...)` branch. No change was made because this is in Agent 2's protected launch path.

### Finding B: renderer environment values are logged verbatim

A second environment logging path exists in `VoidGameRenderer.setupEnvironment()`: each `Map.Entry` is logged as `key=value` before `Os.setenv()`. This is separate from the custom environment logging finding in Checkpoint 9. Renderer variables may include user-specific filesystem paths or other values that should not be copied wholesale into diagnostics.

**Recommended correction for Agent 1 (renderer owner):** log the variable name only, or use a strict allowlist of safe non-sensitive values; never dump arbitrary environment values. Add a test that a sentinel value is absent from the emitted diagnostic message.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/game/renderer/VoidGameRenderer.java`, `setupEnvironment()`. Agent 4 did not modify the protected renderer implementation.

### Validation boundary

Both are source-review findings. No game launch, renderer initialization, Android build, JVM test, or device validation was run by Agent 4. They remain open owner handoffs; neither is considered fixed.

Mission remains IN PROGRESS.


## Checkpoint 11 — pinned MojoExec implementation and license boundary

### Exact upstream dependency examined

The root CMake pins MojoExec submodule commit `9ec4b836e93900135bad823eaac16ebc81cf6b98` and applies `app_void/src/main/jni/patches/mojoexec-void-runtime-bridge.patch`. The pinned upstream repository's `LICENSE` is MIT (Copyright 2026 Maksim Belov). The GLFW submodule is pinned to `7a6c6ceb51f20cd0db84dec2914ac1a0237051f6`; its license is the zlib-style license with requirements to preserve its notice and clearly mark altered source versions.

This means a VOID-owned fork/reimplementation is legally possible under those terms, but original copyright/license notices and clear source modification attribution must remain wherever upstream code is retained or modified. Replacing a namespace or target name alone does not satisfy the independence objective.

### What the current VOID patch already owns

The reviewed patch moves several state/loader contracts into VOID-owned code:
- EGL path and configuration are forwarded into `void_runtime_set_egl_config()`.
- Native library directory and display metadata are stored through VOID runtime APIs.
- CPU affinity dispatch delegates to `void_runtime_make_big_core_affine()`.
- Android namespace creation first uses the VOID namespace provider, with a legacy compatibility fallback.
- Vulkan configuration, custom namespace setup, linker hook, QGL hook and unique loader path are redirected to VOID-owned state/APIs and VOID-named loader artifacts.

These are substantive implementation migrations, not simple branding changes.

### Remaining MojoExec coupling confirmed

Despite the patch, the build still:
- calls `add_subdirectory(mojoexec)` and builds the `mojoexec` shared target;
- includes the upstream `mojoexec.c`, `vulkan_loader.c`, `driver_helper/nsbypass.c`, `fake_dlfcn.c` and `func_locator.c` translation units;
- retains the `mojoexec_renderspec_t` compatibility ABI and `mojoexec_acq_egl_handle()` / `mojoexec_acq_vulkan_handle()` exports consumed by the SDL integration;
- retains JNI symbols in the `git.artdeell.mojoexec.MojoExec` package;
- uses the legacy `libGLMojo.so` LWJGL property in `VoidGameRunner`.

Therefore, VOID owns important state, provider and hook components, but the MojoExec compatibility execution layer and its source dependency have not yet been fully replaced. This is a remaining core independence blocker, not a reason to remove the submodule immediately: SDL still consumes its compatibility ABI and namespace fallback paths must be replaced and validated first.

### Recommended staged replacement

1. Define a VOID-owned C ABI for EGL/Vulkan handle acquisition, display/GLES context selection and affinity.
2. Migrate SDL call sites from `mojoexec_*()` and `mojoexec_renderspec_t` to that ABI, retaining a thin compatibility shim only while required by upstream patching.
3. Move the remaining namespace and ELF helper implementation behind the VOID provider, with Android API-level coverage and explicit fallback behavior.
4. Replace the MojoExec JNI class/package and `libGLMojo.so` contract only after all Java, JNI, SDL and packaged-library references are migrated together.
5. Remove the submodule and compatibility target only when a complete Android ABI build, ELF dependency audit and physical-device EGL/Vulkan/Minecraft validation all pass.

### Evidence and scope

Sources inspected: root `app_void/src/main/jni/CMakeLists.txt`, `patches/mojoexec-void-runtime-bridge.patch`, pinned upstream MojoExec commit/tree/source/license, pinned GLFW commit/license, `.gitmodules`, and `VoidGameRunner`. No submodule, CMake, native source, Java source or license file was changed by Agent 4. This checkpoint is an integration/dependency audit only.


## Checkpoint 12 — SDL/GLFW and Mojort integration provenance

### SDL pin is a custom integration commit, not an untouched upstream tag

The SDL submodule is pinned to `c63845bd49c5a7667d1de0f6134f85ed1ccc8889`. Its commit metadata identifies a merge of `origin/feat/affinity`; the merge's only conflict-resolution change adds a MojoExec include and calls `mojoexec_make_bigcore_affine()` from Android `SDL_androidgl.c`. The root CMake then patches the integration to call `void_runtime_make_big_core_affine()` instead.

This confirms that the current SDL source pin contains a launcher-specific integration hook. Keep the SDL upstream license and provenance, but maintain the VOID patch as the authoritative implementation of the affinity call. A future SDL update must reapply and test this patch rather than silently dropping the integration.

### Remaining runtime/native legacy boundary

The root native build still creates the `mojort` shared target from inherited JVM hooks, JRE launcher, native library hook, ELF helper, abort wait and minibridge source files. It links both `mojoexec` and `voidruntime`. This is a substantial remaining native runtime dependency and should be treated separately from standard upstream SDL/GLFW/OpenAL dependencies.

The root CMake also explicitly keeps MojoExec as the compatibility backend for System ANGLE and custom Vulkan driver isolation. Ordinary EGL/system Vulkan paths are documented as VOID-owned, but the custom driver isolation path is not yet independent.

### Recommended next engineering split

- Agent 1: continue the GLFW/Mesa/EGL/Vulkan boundary and preserve the upstream GLFW license/altered-source notices. The pinned GLFW license explicitly requires altered source versions to be marked and its notice retained.
- Agent 2: own Java/JNI package identity and the Android runtime/JRE launcher migration; coordinate the `mojort` native API boundary with Agent 1 rather than renaming the target alone.
- Integration acceptance: build all four ABIs, inspect ELF exports/SONAME/DT_NEEDED and verify SDL/GLFW/JNI linkage, then run device EGL/GLES and custom Vulkan driver paths before removing any compatibility target.

Sources: pinned SDL commit metadata/diff, root `CMakeLists.txt` lines 284–345 and 374–418, `.gitmodules`, and the GLFW/SDL/MojoExec source/license metadata. No source, submodule pin, build target or license was changed by Agent 4.

Mission remains IN PROGRESS; this dependency boundary is not a runtime approval.


## Checkpoint 13 — native JVM lifecycle and memory-safety defects

A focused review of the remaining `mojort` / JRE launcher code found three high-priority defects in the inherited runtime path. These files belong to the Android/JRE runtime workstream; Agent 4 did not edit them.

### Finding A — zero-count FUTEX_WAKE prevents the abort waiter from being notified

Source: `app_void/src/main/jni/jre_launcher/abort_wait.c`.

- The waiter blocks in `abort_wait()` on `FUTEX_WAIT` with expected value 1 (line 45).
- `abort_call()` sets `futex_word = 0`, but calls `syscall(SYS_futex, &futex_word, FUTEX_WAKE, NULL)` (line 59).
- For `FUTEX_WAKE`, the third futex argument is the maximum number of waiters to wake. Passing NULL supplies zero, so the call requests that no waiter be woken. The aborting thread then spins forever and the dedicated waiter may never run the Java exit callback.

**Severity:** critical runtime/termination defect. Pass a positive wake count (normally 1 for the single waiter), check the syscall result, and use an atomic/futex-compatible state transition with appropriate ordering. Add a native host test or isolated futex test that proves the waiter wakes exactly once.

### Finding B — JVM destruction is invoked twice on the normal return path

Source: `app_void/src/main/jni/jre_launcher/jre_launcher.c`.

- `unloadJavaVM()` itself calls `DestroyJavaVM()` (lines 174–176).
- The normal `nativeLoadJVM()` path calls `DetachCurrentThread()` and `DestroyJavaVM()` directly (lines 225–226), then calls `unloadJavaVM()` immediately afterward (line 227).

This creates a second `DestroyJavaVM()` call on an already-destroyed VM handle. The cleanup path should have exactly one owner for VM destruction; the handle-close helper should not destroy an already-destroyed VM. Verify behavior against each supported runtime (Java 8/17/21) and test normal return plus startup failure cleanup.

**Severity:** high JVM lifecycle correctness risk. No runtime reproduction was performed.

### Finding C — one-byte stack overwrite in executable basename handling

Source: `app_void/src/main/jni/jvm_hooks/java_exec_hooks.c`, lines 46–48.

The code allocates `char prog_basename[basename_len]` but copies `basename_len + 1` bytes, including the terminating NUL. The destination is one byte too small, so every non-empty executable basename writes one byte beyond the VLA.

**Severity:** high native memory-safety defect in the ProcessImpl hook. Allocate `basename_len + 1` bytes or avoid the copy and compare the original basename safely. Add boundary tests for one-character and maximum-supported executable names.

### Additional related defect — environment block truncation can read past a stack buffer

In the same file, `replaceLibPathInEnvBlock()` formats into a fixed 1024-byte `envStr` using `snprintf`, but uses the *required* output length returned by `snprintf` to allocate a Java byte array and then copies that full length from the fixed stack buffer. If the formatted path does not fit, the reported length exceeds 1024 and `SetByteArrayRegion` reads beyond `envStr`. The function also deliberately discards the existing environment block and replaces it with only `LD_LIBRARY_PATH` and `PATH`, which can drop custom environment variables.

**Severity:** high native memory-safety risk for long paths and an environment compatibility regression. Use a checked two-pass allocation (or reject overlong values before copying) and preserve unrelated environment entries while replacing only the intended keys.

### Ownership and validation

These findings affect `mojort` / JRE bootstrap and should be fixed in coordination with Agent 2 before further runtime integration. No native host test, NDK build, Android launch or Minecraft session was run by Agent 4. Treat all four findings as OPEN; do not mark the runtime gate passed until corrected and validated on supported Android/Java combinations.


## Checkpoint 14 — checked-exception compile blocker in runtime environment

### Finding: `Os.setenv()` checked exception is not handled or declared

Source: `app_void/src/main/java/git/artdeell/voidlauncher/runtime/VoidRuntimeEnvironment.java`, inside `setGameEnvironment()`.

The method declares only `throws IOException`, but calls `Os.setenv(entry.getKey(), entry.getValue(), true)` and catches only `NullPointerException`. Android's API contract declares `Os.setenv(String, String, boolean)` as throwing `android.system.ErrnoException`; Android documents `ErrnoException` as extending checked `Exception`, not `IOException`. Therefore this call must be caught or declared separately. As written, the source should fail Java compilation with an unhandled checked exception.

Evidence:
- Android API reference for `Os.setenv`: https://developer.android.com/reference/android/system/Os#setenv(java.lang.String,java.lang.String,boolean)
- Android API reference confirms `ErrnoException extends Exception`: https://developer.android.com/reference/android/system/ErrnoException

**Severity:** critical compile blocker, pending confirmation by the Android Java compiler/CI. A correct fix should catch `ErrnoException` per variable, log the key and errno without the value, and decide whether one invalid environment entry should abort the launch or allow remaining entries to proceed. Do not broaden the catch to silently swallow every failure.

### Ownership and validation

This is in Agent 2's protected runtime implementation. Agent 4 did not modify the source. The current Java/Android CI runs are still queued and provide no compile result. Treat this as OPEN until the owner fixes it and a source-triggered integrated Android build completes successfully.


## Checkpoint 15 — incomplete JVM cleanup when class-loader hook installation fails

### Finding: successful VM creation is not rolled back on hook-install failure

In `nativeLoadJVM()`, `initializeJavaVM()` can successfully create and return a live Java VM. If the immediately following `installClassLoaderHooks(env, vm_env)` returns false, the code frees `appArgs` and returns `JNI_FALSE`, but does not call `DestroyJavaVM()` or `dlclose(java_vm.handle)`.

This leaves a successfully created JVM and its loaded runtime library alive after reporting launch failure. A retry can encounter a still-initialized VM, retained native state, or leaked resources. The normal-return cleanup path also has the duplicate-destruction issue recorded in Checkpoint 13, so cleanup should be consolidated into one well-defined owner/helper rather than adding another ad-hoc destroy call.

**Severity:** high JVM lifecycle/resource leak on hook installation failure.

**Recommended correction for Agent 2:** route every post-`JNI_CreateJavaVM` failure through a single cleanup path that destroys the VM exactly once and closes the runtime handle exactly once. Add failure-injection coverage for class-loader hook installation and assert cleanup/handle closure.

Source: `app_void/src/main/jni/jre_launcher/jre_launcher.c`, lines 209–212. Agent 4 did not modify this Agent 2-owned runtime code. No Android runtime test was performed.


## Checkpoint 16 — native library-path hook can call a null function pointer

### Finding: symbol-resolution failure is logged but execution continues

Source: `app_void/src/main/jni/utils.c`, `Java_git_artdeell_mojo_utils_JREUtils_setLdLibraryPath()`, lines 85–100.

The function attempts to resolve `android_update_LD_LIBRARY_PATH`, then `__loader_android_update_LD_LIBRARY_PATH`. If both lookups fail, it logs an error but continues, casts the still-null symbol pointer to `android_update_LD_LIBRARY_PATH_t`, and invokes it at line 100. That path dereferences a null function pointer and can crash the launcher instead of reporting a controlled runtime initialization failure.

The code also does not validate the result of `dlopen("libdl.so", ...)` or `GetStringUTFChars()` before using the returned values.

**Severity:** high runtime reliability defect on Android versions/builds where neither private symbol is exported or lookup fails.

**Recommended correction for Agent 2:** return immediately or throw a Java-side initialization exception if the library or both symbols are unavailable; check the UTF string acquisition before calling the function; release JNI strings and the DSO handle on every successful path. Prefer a supported public API where possible rather than depending on private linker symbols. Add an injectable symbol-resolver test for both-symbols-missing and library-open-failure paths.

No source was changed by Agent 4. This remains an Agent 2-owned native runtime handoff and has not been reproduced on a device.


## Checkpoint 17 — GLFW build system hard-requires MojoExec

### Confirmed dependency beyond source call sites

The pinned GLFW submodule's `src/CMakeLists.txt` contains an Android-specific guard that fails configuration unless the CMake target `mojoexec` already exists, then links `glfw` directly against `android`, `log` and `mojoexec`. The root CMake also links `glfw` to `voidruntime`, but does not remove GLFW's own MojoExec link.

Consequently, even though VOID's patches redirect several EGL/Vulkan/affinity calls to VOID-owned APIs, the GLFW build graph itself still requires the MojoExec target. This is a hard build-graph dependency, not just a leftover include or identifier.

### Required migration

- Patch or replace the GLFW Android CMake integration so the Android backend consumes the VOID runtime contract directly.
- Remove the target-existence requirement and `target_link_libraries(glfw ... mojoexec)` only after every remaining GLFW source reference/header dependency has been migrated.
- Preserve upstream GLFW attribution and mark the altered source as modified, as required by its zlib-style license.
- Keep a temporary compatibility target only if a remaining consumer is explicitly identified and covered by a removal test.

Evidence: pinned GLFW `src/CMakeLists.txt` at commit `7a6c6ceb51f20cd0db84dec2914ac1a0237051f6`, Android block around lines 184–187; root `app_void/src/main/jni/CMakeLists.txt` lines 362–363. No submodule source, CMake file or dependency graph was modified by Agent 4.


## Checkpoint 18 — unsafe mmap failure handling in retained MojoExec fallback

### Finding: MAP_FAILED is checked as if it were NULL

The pinned MojoExec compatibility source `driver_helper/nsbypass.c` implements `patch_elf_soname()` as:

- `mmap(...)` into `target`;
- `if (!target) return false;`;
- immediately `read()` into `target` and parse the ELF image.

POSIX `mmap()` signals failure with `MAP_FAILED` (a pointer equal to `(void *) -1`), not `NULL`. The current check therefore does not detect mapping failure. If this fallback's mapping fails, the next `read()` attempts to write to an invalid address and can crash the process.

### Why this remains reachable

The VOID patch in `vulkan_loader.c` first attempts `void_runtime_android_namespace_dlopen_unique()`, but explicitly falls back to `linker_ns_dlopen_unique()` when the VOID unique-loader provider fails. That legacy fallback reaches `patch_elf_soname()` in the retained MojoExec submodule.

**Severity:** high reliability/memory-safety defect in the custom Vulkan compatibility fallback. The minimal correction is to compare against `MAP_FAILED`, but the preferred long-term correction is to remove this duplicated legacy ELF patcher from the active path and use the already-owned, bounds-checked VOID SONAME patch implementation after Android ABI/device validation.

Sources: pinned MojoExec `driver_helper/nsbypass.c` at `9ec4b836e93900135bad823eaac16ebc81cf6b98`, lines 75–78; current root patch `patches/mojoexec-void-runtime-bridge.patch`, `load_vulkan_driver()` fallback branch. Agent 4 did not modify the submodule or fallback path. No fault-injection/device reproduction was performed.


## Checkpoint 19 — HTTPS-only downloader permits downgrade redirects before rejecting them

### Finding: redirect policy is enforced after the redirected request has already happened

`VoidHttpDownloader.openConnection()` unconditionally enables automatic redirects with `setInstanceFollowRedirects(true)`. The HTTPS-only entry points (`downloadHttpsString`, `downloadFileMonitoredHttps`, and `pingInjectorUrl`) call `requireHttpsFinalUrl(connection)` only after `getResponseCode()` has caused `HttpURLConnection` to follow redirects.

A server can therefore answer an HTTPS request with a redirect to plain HTTP. The client follows that redirect and performs the HTTP request before the final-URL check throws. The API eventually rejects the response, but it does not prevent the downgrade request itself. For URLs containing query credentials or signed parameters, this can disclose those parameters over plaintext HTTP.

### Recommended correction for Agent 2

- Disable automatic redirects for HTTPS-only connections.
- Handle redirects manually with a small bounded hop count; validate every `Location` target as HTTPS before opening it.
- Reject malformed, relative-unresolvable, excessive, and downgrade redirects; preserve the original connect/read timeouts and response-size caps on each hop.
- Add a local redirect test proving that an HTTPS-to-HTTP redirect target is never contacted. Also test HTTPS-to-HTTPS redirects and redirect loops.

The current `VoidHttpDownloaderTest` covers plain-HTTP rejection for direct metadata URLs, but contains no downgrade-redirect regression case. This is a source-level security finding; Agent 4 did not modify the protected network implementation, and no live TLS redirect test was run.


## Checkpoint 20 — JNA compatibility policy uses an invalid version comparison

### Finding: supported major versions can be incorrectly downgraded

`VoidLibraryCompatibilityPolicy.preprocess()` parses the first two dot-separated version components as integers, then treats a JNA version as supported only when `major >= 5 && minor >= 13`:

`if (Integer.parseInt(version[0]) >= 5 && Integer.parseInt(version[1]) >= 13) return;`

This is not a valid semantic-version lower-bound comparison. For example, a future JNA `6.0.x` release has a greater major version than `5.13.0`, but the condition evaluates false because its minor version is zero; the policy then rewrites it backwards to JNA `5.13.0`. Non-numeric major or minor components can also throw `NumberFormatException`; the current implementation does not validate the version string before parsing.

### Recommended correction for Agent 2

Use a small tested numeric major/minor/patch comparator that handles qualifiers deliberately, or compare against a parsed supported-version policy. The minimum supported threshold should accept every major version above 5 and JNA 5.13.0 or newer within major 5. Add cases for `5.12.9`, `5.13.0`, `5.13.1`, `6.0.0`, and qualified versions; malformed metadata should produce a controlled validation error rather than crash library preprocessing.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/minecraft/VoidLibraryCompatibilityPolicy.java`, `preprocess()`. The active `VoidMinecraftDownloader.prepareLibraryDownloads()` path calls `VoidLibraryCompatibilityPolicy.preprocess()` for dependency metadata, so this comparison is reachable during Minecraft library resolution. A JNA 6.0.x artifact would be downgraded to 5.13.0 rather than accepted as newer. Agent 4 did not modify the Agent 2-owned policy, and no JVM test run was performed.


## Checkpoint 21 — Minecraft rule precedence is consumed by non-matching rules

### Finding: a non-matching rule can suppress a later matching rule

`VoidMinecraftRule.ruleSetCheck()` ranks rules by a synthetic specificity score (`name` +1, `version` +2, `arch` +3) and updates the result only when `rule.getPrecedenceLevel() >= precedenceLevel`. This does not implement Mojang's ordered last-matching-rule semantics: a later matching rule with a lower specificity score can be ignored in favor of an earlier rule, even though the later match should override it. There is a second defect: the evaluator updates `precedenceLevel = ruleLevel` unconditionally, even when `rule.matches()` is false. A non-matching high-score rule can therefore raise the threshold and suppress a later matching rule entirely. For example, a non-matching version-specific rule before a matching general rule can leave the default `disallow` result.

### Recommended correction for Agent 2

Evaluate the match first and update both `result` and `precedenceLevel` only for a matching rule. Add a regression test with a non-matching high-precedence rule followed by a matching lower-precedence rule, plus the reverse order and equal-precedence cases. Keep the intended first-vs-last tie policy explicit and tested.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/minecraft/VoidMinecraftRule.java`, `ruleSetCheck()`; existing tests in `VoidMinecraftRuleTest.java` do not cover the non-match precedence leak. The active `VoidMinecraftDownloader.prepareLibraryDownloads()` path calls the legacy `MoJsonRule.ruleSetCheck()`, and that compatibility facade converts each entry to `VoidMinecraftRule` before calling this evaluator. The precedence leak is therefore reachable during actual Minecraft dependency resolution. Agent 4 did not modify the Agent 2-owned evaluator and did not execute JVM tests.


## Checkpoint 22 — native library ZIP extraction has no expansion limits

### Finding: selected archive entries are streamed to disk without per-entry or total output bounds

`VoidNativeLibraryExtractor.extract()` iterates every ZIP entry and streams selected entries through `VoidFileIO.write()` into the native-library destination. The loop does not enforce a maximum entry count, maximum expanded bytes per entry, maximum total expanded bytes, or an archive-level size policy. It also does not stop when a single entry exceeds a plausible native-library size.

The active `VoidMinecraftDownloader.extractNatives()` path calls both `extractFromAar()` and `extractMoJson()` for downloaded Minecraft native dependencies. Those archives may be obtained from remote Maven repositories. A malformed or hostile dependency archive can therefore consume excessive app-private storage during actual game installation; ZIP paths are flattened to basenames and do not directly escape the destination directory.

### Recommended correction for Agent 2

- Add explicit, documented limits for selected entry count, per-entry expanded bytes and aggregate expanded bytes; choose limits from the actual supported native dependency set rather than arbitrary tiny caps.
- Count bytes while streaming and abort before writing beyond a cap. Do not rely only on `ZipEntry.getSize()`, which can be unknown until the entry is read.
- Detect duplicate output basenames and reject ambiguous collisions unless the current collision policy explicitly identifies which archive wins.
- Add tests for oversized single entries, aggregate expansion, excessive entry counts, unknown-size/data-descriptor entries and duplicate basenames, while retaining legitimate multi-ABI AAR behavior.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/minecraft/VoidNativeLibraryExtractor.java`, `extract()` / `processEntry()`. The current tree has no `VoidNativeLibraryExtractorTest.java`. Agent 4 did not modify the Agent 2-owned extractor and did not run an Android/JVM test suite.


## Checkpoint 23 — address-space scanner omits the final free interval

### Finding: the trailing unmapped region is never included in the largest-hole result

`VoidMemoryHoleFinder.process()` measures the gap before each mapping and updates `previousEnd` to the end of that mapping. `getLargestHole()` returns only the maximum gap encountered before a mapping. The implementation relies on `/proc/self/maps` containing a later mapping whose start is at or above `addressingLimit`; that mapping is clamped to the limit and acts as a sentinel that closes the final interval. If a supported Android environment does not expose such a mapping, the trailing free interval is omitted. The current unit tests explicitly inject this sentinel, but the production parser does not synthesize it after EOF.

This is therefore a conditional correctness risk, not a confirmed Android runtime failure. Validate the presence and ordering of the high-address sentinel on each supported ABI/Android version before changing the algorithm; a blind `finish()` call could also double-count the interval if the sentinel was already observed.

### Recommended correction for Agent 2

Verify that every supported ABI supplies a `/proc/self/maps` mapping at or above the configured limit. If that invariant is not guaranteed, finalize the scan at EOF only when no sentinel was observed. Add tests for both sentinel-present and sentinel-absent maps, a trailing interval larger than interior gaps, and empty/malformed maps. Keep arithmetic bounded and verify the address limit for each ABI.

Sources: `VoidMemoryHoleFinder.java` (`process()` / `getLargestHole()`) and `VoidProcessMapsParser.java` (`run()`). Existing parser tests should be extended to exercise finalization. Agent 4 did not modify the Agent 2-owned memory estimator and did not run JVM tests.


## Checkpoint 24 — game surface initialization persistently rewrites Minecraft display options

### Finding: every game-view start writes display settings into the user's options file

`VoidGameView.realStart()` unconditionally calls:

- `MCOptionUtils.set("fullscreen", "off")`;
- `MCOptionUtils.set("overrideWidth", String.valueOf(windowWidth))`;
- `MCOptionUtils.set("overrideHeight", String.valueOf(windowHeight))`;
- `MCOptionUtils.save()`.

This persists the launcher's current surface dimensions and forces fullscreen off into the Minecraft options store every time the game view starts. It is a separate persistent graphics/display configuration mutation from the render-distance rewrite recorded in Checkpoint 10. The current VOID requirement is to preserve user-selected Minecraft graphics settings; the display integration should not silently overwrite the user's options file as a side effect of starting the game.

### Recommended correction for Agent 2 / game integration owner

Use a runtime-only display/window override at the GLFW/LTW boundary if the renderer requires windowed dimensions, without writing those values to `options.txt`. If Minecraft itself must see temporary values during initialization, snapshot the original options and restore them reliably after launch/shutdown, including crash and process-death paths. Add a regression test that compares the user's display options before and after launch preparation and verifies they remain unchanged.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/game/ui/VoidGameView.java`, `realStart()` lines 383–393. This is an existing inherited game-view behavior; Agent 4 did not alter the protected game/input implementation. No on-device launch or options-file diff was run.


## Checkpoint 25 — checksum failure can leave an unverified artifact published

### Finding: transport publication occurs before Minecraft dependency integrity verification

`VoidDownloader.downloadTask()` calls `VoidHttpDownloader.downloadFileMonitored()`, which publishes the completed temporary file to the final destination as soon as HTTP transfer/content-length validation succeeds. Only after that publication does `VoidDownloader` compare the downloaded file's expected size and SHA-1. When the checksum or size is wrong, the downloader retries; after the fifth failed verification it throws `VoidVerificationException`, but the last unverified response remains at the final dependency path.

The transport layer's atomic rename protects against interrupted/truncated transfers, but it does not make the publication atomic with respect to the higher-level checksum policy. A failed integrity check can therefore leave an invalid JAR/native artifact in the installed libraries tree. A later launch with verification disabled, or a code path that trusts file existence/size, may reuse it.

### Recommended correction for Agent 2

Keep the downloaded file staged until both HTTP completeness and task-level size/hash checks pass. Expose a download-to-temporary-file API or a verifier callback that runs before `publishTemporaryFile()`. Only atomically replace the destination after all checks pass; remove the temporary artifact on every failure. Add tests that seed a known-good destination, serve a complete but wrong-hash response, exhaust retries, and prove the old destination remains unchanged and no temporary files remain.

The same verify-after-write pattern exists in `VoidFileIntegrity.ensureSha1()`, which is used by `VoidMinecraftDownloader.downloadGameJson()` and `downloadAssetsIndex()`: the supplied download action writes directly to the final metadata path, and a subsequent hash mismatch throws without restoring/removing the bad file. Sources: `VoidDownloader.downloadTask()`, `VoidHttpDownloader.downloadFileMonitoredInternal()` / `publishTemporaryFile()`, `VoidFileIntegrity.ensureSha1()`, and the two metadata call sites in `VoidMinecraftDownloader`. No dedicated `VoidDownloader` unit test currently exists under the network test package. Agent 4 did not modify the Agent 2-owned download pipeline and did not execute JVM tests.


## Checkpoint 26 — emulator smoke test does not assert the expected launcher Activity

### Finding: the current assertion accepts any resumed Activity in the emulator

The Android workflow writes `dumpsys activity activities` to an artifact and then runs a generic `grep -E 'ResumedActivity|topResumedActivity'`. This proves only that some Activity is resumed. It does not assert that the VOID launcher home Activity is the resumed component. The separate `pidof "$PACKAGE:launcher"` assertion proves that the app process exists, but the process can remain alive while a permission/error/storage screen is shown instead of the intended launcher.

This is especially relevant because `TestStorageActivity` has a branch that opens `MissingStorageActivity`, and the current bootstrap's attempt to start `git.artdeell.mojo.LauncherActivity` is not declared in the manifest (see Agent 5's handoff). The current smoke test could accept an unintended but non-crashing Activity if the launcher process remains alive.

### Recommended correction for Agent 5

Parse the resumed component from `dumpsys` and assert the exact expected launcher component (or an explicit small allowlist of legitimate launcher states). Separately fail if `MissingStorageActivity`, `VoidFatalErrorActivity`, or any error activity is resumed. Preserve the screenshot and filtered logcat artifacts. Keep the test robust to Android's component short-name formatting.

Source: `.github/workflows/android.yml`, `Install and upgrade-check on Android 15` emulator script. Agent 4 did not modify Agent 5's protected CI workflow; the run for SHA `0543f6a49e35654aa3514aac698ff8ccc790020b` remains queued at the last status check, so no emulator result is available.


## Checkpoint 27 — active runtime updater has no anti-rollback sequence enforcement

### Finding: the production updater still trusts the legacy mutable signature-bundle feed

`VoidRuntimeUpdateCoordinator` currently downloads `https://mojolauncher.github.io/jre-download/.../version`, interprets its contents as the legacy per-archive RSA signature bundle, and downloads/verifies the corresponding universal and platform archives using the legacy certificate in APK assets. The installed marker stores that signature-bundle text, and the updater decides whether to reinstall by comparing the remote string with the installed string.

The branch also contains `VoidRuntimeManifest`, `VoidRuntimeManifestAuthenticator`, `VoidRuntimeReleaseSequencePolicy`, and `VoidRuntimeReleaseSequenceStore`, including monotonic-sequence logic and tests. `VoidMinecraftDownloader.downloadAndProcessMetadata()` calls the legacy `VoidRuntimeUpdateCoordinator.updateRuntimeIfNeeded()` during the active Minecraft installation path. That coordinator does not call the candidate manifest/sequence classes, does not authenticate a release sequence, and does not persist or enforce a monotonic sequence. A compromised or stale feed can therefore replay an older still-valid signed archive/signature bundle; archive signature verification proves authenticity of those bytes but does not prove freshness or prevent rollback.

### Recommended correction for Agent 2 / runtime supply-chain owner

Integrate the authenticated manifest and monotonic sequence policy into the actual updater before changing the feed. The signed manifest must bind Java major, architecture, release sequence, archive names, sizes and SHA-256 digests. Verify the manifest signature against an explicit trusted-key resolver, verify every archive digest and existing archive signature policy as required, stage all artifacts, complete the transactional runtime install, and only then atomically advance the per-runtime sequence. Reject duplicate, lower, and stale concurrent sequences. Keep the currently trusted feed/certificate working until the new VOID-controlled signing pipeline is operational; do not remove the old trust root prematurely.

Sources: `VoidRuntimeUpdateCoordinator.java` (legacy active flow), `VoidRuntimeManifestAuthenticator.java`, `VoidRuntimeManifest.java`, `VoidRuntimeReleaseSequencePolicy.java`, and `VoidRuntimeReleaseSequenceStore.java`. This is a source-level integration gap; Agent 4 did not change runtime update code or trust material, and no remote feed replay/device test was performed.


## Checkpoint 28 — runtime selection does not filter installed runtimes by device ABI

### Finding: the active runtime coordinator selects by Java version without checking architecture

`AWTActivity.selectRuntime()` calls `VoidRuntimeManager.getNearestJreName()` for the active local-installer execution path. That selector ranks installed runtimes only by Java major version, and `resolveSelectedRuntime()` accepts any runtime with non-null version metadata; neither checks `VoidRuntimeDescriptor.arch` against the current Android process ABI. `VoidRuntimeUpdateCoordinator.updateRuntimeIfNeeded()` has the same omission in its selected-runtime and nearest-installed-runtime paths, although a production call site for that coordinator was not confirmed in this source review.

The runtime descriptor already carries the `OS_ARCH` value, and the launcher has a canonical device ABI resolver. If the runtime root contains multiple/imported runtimes for different architectures, a higher/equal Java version for the wrong architecture can be selected and passed to the JVM loader, which cannot execute that binary. The normal app-managed runtime feed is device-architecture-specific, so this is most relevant to imported/custom runtimes and mixed runtime directories rather than the default single-device installation.

### Recommended correction for Agent 2

Normalize `OS_ARCH` values (`aarch64`/`arm64`, `arm`/`arm32`, `amd64`/`x86_64`, `x86`) and require a match with the process ABI before accepting a selected runtime or ranking installed candidates. If no compatible runtime exists, select/download a compatible internal runtime or show a clear runtime-selection error. Add tests with same-version and higher-version wrong-architecture runtimes to prove they are skipped.

Sources: `git/blessed/voidlauncher/awt/AWTActivity.java` (`selectRuntime()`), `VoidRuntimeManager.java` (`getNearestJreName()` / `resolveSelectedRuntime()`), `VoidRuntimeUpdateCoordinator.java`, `VoidRuntimeDescriptor.java`, and `VoidArchitecture.java`. Agent 4 did not modify runtime selection code and did not run device/Java-runtime tests.


## Checkpoint 29 — JVM default-property override matching is prefix-based

### Finding: unrelated user properties can suppress required launcher defaults

`VoidJavaArgumentBuilder.build()` derives a default property's key with `argument.substring(0, equals)` and treats any user argument whose text `startsWith(propertyPrefix)` as an override. This is not an exact property-key comparison. For example, a user argument such as `-Djava.home.extra=/custom` starts with the default key `-Djava.home` and suppresses the required `-Djava.home=/runtime` property even though it defines a different property. The same issue applies to other defaults with prefix-related names.

### Recommended correction for Agent 2

Parse user `-D` arguments into the exact property key up to the first `=` and compare equality with the default key. Preserve user ordering and the existing override contract. Add regression cases for `-Djava.home.extra=...`, `-Duser.home2=...`, exact overrides, and arguments without an equals sign. The builder currently mutates the caller's list by design and its test asserts object identity, so changing that behavior should be a separate compatibility decision rather than bundled into this fix.

Sources: `VoidJavaArgumentBuilder.java`, default-property override loop; `VoidJavaArgumentBuilderTest.java` currently covers exact overrides but not prefix collisions. Agent 4 did not modify the Agent 2-owned JVM argument builder and did not execute JVM tests.


## Checkpoint 30 — crash reporter can claim a report was saved when persistence failed

### Finding: the UI success flag represents permission availability, not an actual successful write

`VoidCrashReporter.save()` computes `storageAllowed` from Android permission and whether a game storage root exists, then attempts to write `latestcrash.txt`. Any write failure is caught and logged, but the returned `CrashReport` still carries the original `storageAllowed` value. `VoidFatalErrorActivity` uses that flag to display `Crash stack trace saved to <path>.` Thus a read-only/full/unavailable directory can cause the reporter to log a save failure while the UI still claims the report was saved.

There is a second failure-detection gap: `PrintStream` suppresses underlying I/O exceptions and records an error flag, but the current code never calls `checkError()` after writing. Some partial-write failures can therefore go undetected even by the surrounding `catch`.

### Recommended correction for Agent 2

Track `savedSuccessfully` separately from permission availability. After closing/flushing the stream, check `PrintStream.checkError()` and treat a failed write as unsuccessful. Return the actual persistence result (and path only when appropriate) to `VoidFatalErrorActivity`; distinguish private app-storage fallback from external game-storage permission. Add tests for successful save, directory creation failure, open failure, and write failure.

Sources: `errors/VoidCrashReporter.java` (`save()`) and `ui/VoidFatalErrorActivity.java` (`onCreate()`). Agent 4 did not modify the Agent 2-owned crash reporting path and did not simulate storage failures on Android.


## Checkpoint 31 — legacy launch preflight rewrites multiple Minecraft options on every launch

### Finding: `GameOptionsUtils.fixOptions()` persists visual and gameplay-adjacent settings

`VoidGameRunner.launchGame()` calls `GameOptionsUtils.fixOptions(isLtw)` after renderer setup. The helper loads Minecraft options, applies several mutations, and saves the options file:

- On ARM devices with the Mali-related condition, `fixDeathCloud()` reduces `cloudRange` to `64` when the current value is above `64`, changing visible cloud rendering distance.
- `disableFullscreen()` forces fullscreen off for stored `true`/`1` values.
- `enableSmoothLighting()` forces ambient occlusion from `0`/`false` to `1`/`true`.
- `disableNarrator()` changes the narrator setting, which is not a graphics option but is still a user preference.

This is a broader persistent settings mutation than the individual render-distance and display-size findings in Checkpoints 10 and 24. In particular, reducing cloud range changes visual quality and contradicts the requirement not to lower Minecraft graphics settings. The project's established preference is to keep smooth lighting enabled, so the AO normalization is an intentional exception that should remain explicit and narrowly scoped; it must not be used as justification for changing other graphics options. Fullscreen and narrator are also user preferences and should not be silently rewritten.

### Recommended correction for Agent 2

Move compatibility workarounds to renderer/runtime behavior where possible. If a workaround truly requires a Minecraft option override, make it explicit and opt-in, preserve the original value, and restore it without losing changes made by the user while the game is running. Do not automatically lower cloud distance, fullscreen or narrator settings. Preserve the explicit smooth-lighting requirement as the only approved options-file mutation, or move it to a clearly documented user preference if the architecture allows. Add before/after `options.txt` regression tests proving every other option remains unchanged across Mali/LTW and non-LTW launch paths, including interrupted/crashed sessions.

Sources: `app_void/src/main/java/git/artdeell/voidlauncher/game/launch/VoidGameRunner.java` (`GameOptionsUtils.fixOptions(isLtw)`) and `app_void/src/main/java/git/artdeell/mojo/utils/GameOptionsUtils.java` (`fixDeathCloud`, `disableFullscreen`, `enableSmoothLighting`, `fixOptions`). Agent 4 did not modify the protected launch/settings path and did not perform an on-device options-file comparison.


## Checkpoint 32 — remaining Pojav/Mojo runtime contracts in VOID-owned Java code

### Confirmed legacy identifiers that are still emitted or persisted

The current VOID-owned runtime/launch code still emits or depends on several inherited identifiers:

- `VoidJavaArgumentBuilder` emits `-Dmojo.path.game` and `-Dmojo.path.account`.
- `VoidRuntimeEnvironment` exports `POJAV_FFMPEG_PATH` and `POJAV_BIG_CORE_AFFINITY`.
- `VoidRuntimeManager` reads/writes the legacy `pojav_version` runtime marker.
- `VoidStoragePaths` retains `games/PojavLauncher` as the pre-Android-10 storage root.

These are not all equivalent branding defects. JVM properties and environment variables may be ABI contracts consumed by the remaining Mojo/Pojav runtime hooks, plugins or mods; the runtime marker and storage directory are on-disk compatibility contracts for existing installations. Blind renaming would break runtime discovery, mod compatibility or existing user data.

### Required migration discipline

Inventory every consumer of each property/environment variable and marker. Introduce VOID-named contracts alongside the old names, migrate in-tree consumers first, and retain compatibility aliases for external consumers where required. For storage/runtime markers, implement explicit migration with backup/rollback and test existing installations before retiring the old names. Remove an identifier only after source search, packaged-binary string/symbol inspection and compatibility tests show no remaining consumer.

Sources: `VoidJavaArgumentBuilder.java`, `VoidRuntimeEnvironment.java`, `VoidRuntimeManager.java`, and `VoidStoragePaths.java`. This checkpoint records remaining compatibility surface, not an instruction to rename or delete it immediately. Agent 4 made no code or on-disk format changes.


## Checkpoint 33 — control-layout import has no aggregate decoded-bitmap memory budget

### Finding: per-image pixel limits do not bound total retained bitmap memory

`VoidControlLayoutBitmapDecoder` limits each encoded entry to 8 MiB and each decoded image to 8 Mi pixels, but the control-layout archive may contain up to 128 entries and the decoder has no shared aggregate pixel/decoded-byte budget. The archive validator caps total expanded ZIP bytes at 25 MiB, but highly compressible images can have a small encoded/expanded payload while expanding to large in-memory bitmaps. `LayoutBitmaps.load()` retains decoded bitmap objects in the layout's bitmap collection, so many individually valid images can collectively consume hundreds of megabytes or more and trigger memory pressure/OOM on Android devices.

Catching `OutOfMemoryError` around one decode converts that particular failure to `IOException`, but it does not prevent the aggregate budget from being exhausted after several images have already been retained.

### Recommended correction for Agent 3

Track aggregate decoded pixel count (or a conservative decoded-byte estimate) across the entire archive load, not only per entry. Choose the total cap based on low-memory Android devices and the actual control editor use case; reject additional images before decoding once the budget would be exceeded. Also consider a maximum number of bitmap entries and an explicit cleanup path for already-decoded bitmaps when a later entry fails. Add a multi-image compressed fixture where every image is individually under the limit but their combined decoded size exceeds the aggregate budget.

Sources: `VoidControlLayoutBitmapDecoder.java`, `VoidControlLayoutImportValidator.java`, and the `LayoutBitmaps.load()` integration. Agent 4 did not modify Agent 3's protected controls implementation and did not run Android BitmapFactory/device memory tests.


## Checkpoint 34 — Android release workflow force-updates a fixed Git tag

### Finding: the gated release path uses force tag operations

The Android workflow's release step sets `RELEASE_TAG="void-build-383-1"`, runs `git tag --force "$RELEASE_TAG" "$GITHUB_SHA"`, and pushes the tag with `git push --force`. The step is gated behind an explicit `publish_release` dispatch input or a special commit-message marker, so it is not an unconditional release on ordinary pushes. However, when enabled, it can move an existing published tag to a different commit and replace the APK asset, which conflicts with the repository's no-force-push/no-overwrite policy and makes a release tag non-immutable.

### Recommended correction for Agent 5 / release owner

Use a unique, immutable tag per validated release and refuse to publish if the tag already exists at a different commit. If a release must be corrected, create a new patch/build tag and clearly supersede the prior release rather than rewriting its history. Keep the existing explicit publish gate and ensure no workflow path publishes without user authorization.

Source: `.github/workflows/android.yml`, `Replace the existing 1.4.0 release after validation`. Agent 4 did not invoke the release workflow, create a tag, modify a Release, or change the CI file.


## Checkpoint 35 — candidate release-sequence transaction can install before durable anti-rollback state

### Finding: a failed sequence write can leave a newer runtime installed with the old sequence recorded

The candidate `VoidRuntimeReleaseSequenceStore.commitIfUnchanged()` invokes `work.verifyAndStageAllArtifacts()` first and only then calls `writeAtomically(runtimeKey, next)`. The `StagedInstall` contract and policy comments allow the callback to finish installation as well as verification/staging. If the runtime activation succeeds but the subsequent sequence-file write fails (for example, storage becomes full or the rename fails), the method throws while the durable sequence remains at `expected` even though the device may now be running the newer candidate runtime.

A later feed response with any sequence greater than the stale stored value—including one older than the runtime just installed—can pass `prepare()` and permit rollback. The in-memory tests verify that the sequence remains unchanged on persistence failure, but do not assert that the runtime installation is also rolled back or that a pending transaction can be recovered.

### Recommended correction for Agent 2

Make runtime activation and anti-rollback state one recoverable transaction. Options include keeping the old runtime backup until sequence persistence succeeds and restoring it if persistence fails, or introducing a durable pending-install journal that is reconciled on startup before any new candidate is accepted. Add a fault-injection test where artifact verification/staging and activation succeed but sequence persistence fails; assert that either the old runtime is restored or the new sequence is durably recoverable, and that no lower candidate can be accepted afterward.

Sources: `VoidRuntimeReleaseSequencePolicy.java` (`commit()` contract), `VoidRuntimeReleaseSequenceStore.java` (`commitIfUnchanged()` / `writeAtomically()`), and `VoidRuntimeReleaseSequencePolicyTest.java` (`failedDurableWriteDoesNotAdvanceInMemoryState`). This is a latent defect in the candidate anti-rollback implementation, which is not yet integrated into the active updater (see Checkpoint 27). Agent 4 did not modify the sequence store or runtime installation transaction.


## Checkpoint 36 — VOID Store facade still delegates its implementation to Mojo classes

### Finding: the current VOID store entry point is an adapter, not an independent store implementation

`VoidStoreApi` is declared as the VOID-owned entry point and selects Modrinth as the visible catalog, but its implementation delegates every operation directly to the legacy `git.artdeell.mojo.modding.modpacks.api.ModrinthApi` instance. Its method signatures also expose inherited Mojo model and installer types (`SearchFilters`, `SearchResult`, `ModItem`, `ModDetail`, `LoaderInstaller`). Search, detail retrieval, modpack resolution and installation therefore remain implemented behind the Mojo namespace.

This may be a deliberate compatibility boundary while the UI and model schemas migrate, but it does not meet the project's independence objective by itself. Renaming the wrapper or changing the selected provider does not replace the implementation.

### Recommended migration for Agent 2 / store owner

Introduce VOID-owned catalog DTOs, HTTP/API client, pagination and detail models, download metadata validation, archive installation orchestration and error mapping. Keep the old `ModpackApi`/`ModrinthApi` adapter as a temporary bridge while UI call sites migrate. Validate existing store categories, search filters, pagination, detail pages, modpack install, local import and failure/retry behavior before removing the old provider classes.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/store/VoidStoreApi.java`. Agent 4 did not modify the store implementation or provider models; this is an independence audit finding, not a store runtime failure.


## Checkpoint 37 — Minecraft downloads have no expected-size ceiling during transfer

### Finding: a server can stream an arbitrarily large response before task size is checked

`VoidDownloader.downloadTask()` knows each task's expected `task.size`, but calls `VoidHttpDownloader.downloadFileMonitored()` without passing that limit. `VoidHttpDownloader.downloadFileMonitoredInternal()` streams the response into a temporary file until EOF, checking only interruption and the server's own `Content-Length`. The task's expected size is compared with `output.length()` only after the full response has been written and atomically published. A malicious/misconfigured mirror can therefore send a response much larger than the expected Minecraft artifact (or an unbounded chunked response) and consume substantial app storage before the mismatch is detected.

The generic `VoidHttpDownloader.downloadString()` is also unbounded. The active metadata path uses it to retrieve `.sha1` sidecar text, which should be tiny but is accepted into a `ByteArrayOutputStream` without a response-size cap. The runtime updater has the same storage-exhaustion exposure: `RuntimeArchiveDownloader.downloadAndVerify()` downloads universal/platform JRE archives through `VoidRuntimeDownloader.downloadFileMonitored()` with no maximum size, and only checks the RSA signature after the entire response has been written to a temporary file. The installer pipeline also downloads Forge/NeoForge/OptiFine JARs through `VoidInstanceInstaller.threadedStart()` → `DownloadUtils.downloadFileMonitored()` with no expected-size ceiling before writing the installer file. The direct Modrinth single-project installer (`ModrinthApi.installSingleProject()`) streams the selected mod/shader/resourcepack into a temporary file with timeouts and optional SHA-1 verification, but does not cap cumulative bytes against the API's declared file size or a safe maximum.

### Recommended correction for Agent 2

Add a bounded download API that accepts an expected/max byte count. Reject an advertised `Content-Length` that exceeds the task limit before opening the body, and abort the streaming loop as soon as cumulative bytes exceed the limit even when the response is chunked or omits `Content-Length`. Keep the temporary file unpublished on any size violation. Give checksum sidecar responses a small fixed maximum (for example a few KiB) and validate the exact digest format before accepting it. Add tests for oversized Content-Length, oversized chunked responses, missing Content-Length and oversized checksum metadata.

Sources: `VoidDownloader.downloadTask()` / `acquireMetadata()` and `VoidHttpDownloader.downloadFileMonitoredInternal()` / `downloadString()`. Agent 4 did not modify the Agent 2-owned download pipeline and did not execute network tests.


## Checkpoint 38 — account-list I/O failure is escalated as an uncaught worker-thread crash

### Finding: an ordinary repository read error can terminate the entire launcher process

`VoidAccountSpinner.reload()` submits account enumeration to `VoidApplication.sExecutorService`. If `VoidAccountRepository.load()` throws `IOException` (for example, the account directory cannot be created/enumerated), the worker catches it only to throw a new `RuntimeException`. The executor worker then invokes the process default uncaught-exception handler. `VoidApplication.installFatalErrorHandler()` handles that by starting the fatal-error Activity and killing the process.

This turns a recoverable account-storage problem into a full launcher-process termination instead of reporting an account-list error and allowing the user to retry or continue without accounts. It is particularly undesirable because account storage is in the app-private data directory and should be handled independently from Minecraft game-storage availability.

### Recommended correction for Agent 2

Catch repository I/O failures in the asynchronous task, return to the main thread, and show a recoverable error state/message without throwing from the executor. Keep the account list unchanged when refresh fails and provide a retry path. Add tests with an injected repository/listing failure and verify that the UI error callback is invoked without an uncaught worker exception.

Sources: `ui/auth/VoidAccountSpinner.java` (`reload()`) and `auth/accounts/VoidAccountRepository.java` (`load()`). Agent 4 did not modify the Agent 2-owned account UI/repository and did not run Android UI tests.


## Checkpoint 39 — Microsoft authentication logs live bearer credentials and authorization material

### Finding: authentication code and bearer tokens are written verbatim to Logcat

`MicrosoftBackgroundLogin` contains several `Log.i()` calls that include secret authentication material:

- `acquireAccessToken()` logs the raw authorization code or refresh token in `code`.
- `acquireXBLToken()` logs the full Xbox Live token.
- `acquireXsts()` logs the request JSON containing the XBL user token and later logs the full XSTS token.
- `acquireToken()` logs the Minecraft access token.

These values are credentials, not diagnostic metadata. They can be copied into Logcat captures, bug reports, crash diagnostics, or developer tooling. The active game-launch path has another direct leak: `VoidGameRunner` logs `launchArgs.toString()` at `Log.i("GameRunner", ...)`; Minecraft launch arguments contain the substituted `--accessToken` and other account/session fields. `AWTActivity.launchJavaRuntime()` also logs the complete installer `javaArgList`, which may contain user-supplied secrets. `VoidLauncherDiagnostics.printLauncherInfo()` writes the full custom Java argument string to the persistent launcher log as well. The native JVM bootstrap additionally emits every argument verbatim with `LOGI("VM arg: %s", arg)` in `initializeJavaVM()`, making the same values available in Logcat even if the Java-side logger is redacted. This is a critical account-security issue, especially because the launcher already has code paths that collect and persist runtime logs.

### Required correction for Agent 2

Remove all token/code/request-body logging. Log only stage names, HTTP status, safe provider error codes and non-sensitive correlation identifiers. Add a regression test or injectable logger test using sentinel authorization codes and tokens, asserting that none appear in any emitted log message. Audit all authentication implementations and shared HTTP helpers for `Authorization` headers, refresh tokens, access tokens, PKCE verifiers and full response bodies.

Source: `app_void/src/main/java/git/artdeell/voidlauncher/auth/impl/MicrosoftBackgroundLogin.java`, `acquireAccessToken()`, `acquireXBLToken()`, `acquireXsts()`, and `acquireToken()`. Agent 4 did not modify the Agent 2-owned authentication implementation and did not execute a Logcat capture test.


## Checkpoint 40 — authentication HTTP requests have no timeouts or bounded response bodies

### Finding: OAuth/Xbox/Minecraft requests can hang indefinitely and response reads are unbounded

The authentication network stack creates `HttpURLConnection` instances in `CommonLoginUtils.exchangeAuthCode()`, `ElyByBackgroundLogin.acquireAccountData()`, and multiple `MicrosoftBackgroundLogin` methods without setting connect or read timeouts. A stalled DNS/connect/server response can therefore occupy one of the four shared `VoidApplication.sExecutorService` workers indefinitely; enough stalled auth/skin operations can starve unrelated launcher tasks.

The shared `VoidAuthUtils.read(InputStream)` reads the entire response into a `StringBuilder` without a byte/character limit. It is used for Xbox Live, XSTS, Minecraft token/profile and error responses. A compromised or malfunctioning endpoint can therefore cause unbounded memory growth. `CommonLoginUtils.exchangeAuthCode()` also logs the entire error response body on failure, which may expose details that should not be copied into Logcat.

### Recommended correction for Agent 2

Centralize authentication HTTP policy: explicit connect/read timeouts, bounded response-body readers, bounded error-body capture, consistent disconnect/stream closure, and HTTPS-only endpoint validation. Choose endpoint-specific limits (small for token/profile JSON), reject oversized responses before JSON parsing, and log only safe provider error identifiers/status codes. Add local-server tests for connect timeout, read timeout, oversized success body and oversized error body.

Sources: `auth/VoidAuthUtils.java`, `auth/impl/CommonLoginUtils.java`, `auth/impl/ElyByBackgroundLogin.java`, and `auth/impl/MicrosoftBackgroundLogin.java`. Agent 4 did not modify the Agent 2-owned authentication network code and did not execute local HTTP fault-injection tests.


## Checkpoint 41 — OAuth callback state is not fully bound to the WebView session lifecycle

### Finding A: Ely.by PKCE state/verifier is not persisted with restored WebView state

`ElyByLoginFragment` generates `mState` and `mCodeVerifier` in its no-argument constructor and stores the verifier only in the static in-memory `PENDING_VERIFIERS` map. `WebViewCompletionFragment.onSaveInstanceState()` saves/restores the WebView navigation state, but does not save the corresponding OAuth state/verifier. If Android kills the process while the OAuth page is open, the fragment is recreated with a new random state/verifier while the WebView restores the old authorization URL. The eventual callback carries the old state, which cannot match the new `mState`; the verifier is also gone. The login flow then fails and the user must restart it.

### Finding B: callback URL matching uses a string prefix rather than exact URI validation

`WebViewCompletionFragment.WebViewTrackClient` treats any URL whose text starts with `mTrackedUrl` as the completion callback. It does not parse and compare the exact expected scheme, host, path and authority. `OAuthFragment` then extracts `code`/`error` from the URL. Ely.by additionally validates its `state` and PKCE verifier, but the Microsoft flow has no equivalent state/PKCE check in `MicrosoftLoginFragment`/`OAuthFragment`.

### Recommended correction for Agent 2

Persist the PKCE state/verifier as fragment arguments or saved instance state and restore them with the WebView session; remove pending verifier entries on cancellation/completion. Replace prefix matching with strict parsed-URI validation for each provider's documented redirect. Add a cryptographically random state and PKCE challenge to the Microsoft flow where its provider protocol supports it, and validate state before exchanging the authorization code. Test process recreation, forged-prefix URLs, wrong scheme/host/path, state mismatch and duplicate callbacks.

Sources: `ui/auth/ElyByLoginFragment.java`, `ui/auth/WebViewCompletionFragment.java`, `ui/auth/OAuthFragment.java`, and `ui/auth/MicrosoftLoginFragment.java`. This is a source-review finding; Agent 4 did not run OAuth provider integration tests.


## Checkpoint 42 — account skin fetch uses unbounded network and bitmap decoding

### Finding: profile skin refresh has no timeout, response cap, or decoded-image dimension cap

`Account.updateSkinFace()` constructs a `URL` from the account provider's `skinUrl`, calls `IOUtils.toByteArray(new URL(skinFaceUrl))`, then passes the complete byte array to `BitmapFactory.decodeByteArray()` and renders a 100-pixel face. There is no connect/read timeout, no encoded response byte limit, and no bounds-only image decode before allocating the full source bitmap. A slow endpoint can hold an authentication worker indefinitely; an oversized or highly compressed image can consume substantial heap or trigger OOM before the 100-pixel face is rendered.

The Ely.by skin endpoint in `AuthType` is also configured as plain HTTP (`http://skinsystem.ely.by/...`), so the image response is not protected against in-transit modification. The request includes the public username, not the bearer token, but integrity and availability are still at risk. The provider login setters call `Account.updateSkinFace()` from inside `VoidAccountRepository.create()`, which is a synchronized method; this holds the repository monitor across the unbounded network request and can block `load()`, `getCurrent()`, `setCurrent()` and other account operations until the skin endpoint responds.

### Recommended correction for Agent 2

Use HTTPS-only provider URLs where supported, explicit connect/read timeouts, a strict encoded-byte ceiling, and a bounds-only decode followed by dimension/pixel validation before full decode. Reject oversized or malformed images, scale to the required face dimensions, and recycle all intermediate bitmaps in `finally`. Add tests for timeout, oversized response, huge-dimension compressed image, malformed image and HTTP downgrade rejection.

Sources: `auth/accounts/Account.java` (`updateSkinFace()`) and `auth/AuthType.java` (provider skin URL templates). Agent 4 did not modify the Agent 2-owned account skin pipeline or run network/image stress tests.


## Checkpoint 43 — authentication connections are not consistently disconnected on all paths

### Finding: several authentication HTTP paths leak or retain connections

The authentication clients disconnect connections only on selected success paths:

- `MicrosoftBackgroundLogin.fetchOwnedItems()` checks the HTTP response and intentionally ignores the response body, but never calls `disconnect()` on success or failure.
- `ElyByBackgroundLogin.acquireAccountData()` disconnects in the successful-response `finally`, but the non-2xx path throws before entering that `finally` block.
- `CommonLoginUtils.exchangeAuthCode()` disconnects in the success-path `finally`, but the non-2xx path throws without a guaranteed disconnect; failures while writing/reading can also bypass cleanup.
- Several Microsoft token/profile methods call `disconnect()` after successful parsing, but exceptions during response reading/parsing and error paths do not consistently use a `finally` cleanup.

Repeated login/refresh attempts can therefore retain sockets and response streams until garbage collection, worsening the unbounded-timeout/thread-starvation risk in Checkpoint 40.

### Recommended correction for Agent 2

Wrap every `HttpURLConnection` in a single `try/finally` that always closes the relevant success/error stream and calls `disconnect()`. Avoid duplicating `getResponseCode()` calls; capture it once. Ensure error-body reading is bounded and does not skip cleanup if parsing throws. Add local-server tests for success, non-2xx, truncated body, malformed JSON and interrupted reads, verifying that every connection is closed.

Sources: `auth/impl/MicrosoftBackgroundLogin.java` (`fetchOwnedItems()` and token/profile methods), `auth/impl/ElyByBackgroundLogin.java` (`acquireAccountData()`), and `auth/impl/CommonLoginUtils.java` (`exchangeAuthCode()`). Agent 4 did not modify authentication transport code or run connection-leak tests.


## Checkpoint 44 — installer trust bypass is based on the original URL prefix, not the downloaded artifact

### Finding: a remotely supplied installer can bypass the Java sandbox without verifying its final origin or cryptographic identity

`VoidInstanceInstaller.isTrustedInstaller()` marks an installer trusted when the raw `installerDownloadUrl` starts with one of three string prefixes for NeoForge, Forge or OptiFine. The OptiFine case is especially concrete: `installerDownloadUrl()` transforms the trusted `https://optifine.net/adloadx` page through `OFDownloadPageScraper.run()`, which accepts any scraped `href` beginning with `https://` without checking its host; however, `isTrustedInstaller()` still checks only the original OptiFine page URL and marks the resulting artifact trusted. `threadedStart()` downloads through `DownloadUtils.downloadFileMonitored()`, which delegates to the generic `VoidHttpDownloader` and automatically follows redirects without enforcing HTTPS or checking the final host. The SHA-1 verification is optional: `VoidFileIntegrity.ensureSha1()` accepts a download when `installerSha1` is null.

The `trusted` boolean is passed to `AWTActivity`, where `mIsTrusted` controls whether `-Djava.security.manager=net.sourceforge.prograde.sm.ProGradeJSM` and the Java sandbox policy are added when `PREF_JAVA_SANDBOX` is enabled (the current preference default is `true`). A URL that matches the original trusted prefix can therefore cause the downloaded JAR to bypass that sandbox even if the actual response was redirected to another host or downgraded to HTTP, and even when no checksum was supplied. This is a security boundary, not merely a UI label.

### Required correction for Agent 2

Do not derive sandbox exemption from a raw URL prefix. Default to sandboxed execution. For any installer that must be trusted, verify the parsed initial and final URL scheme/host/path against an exact allowlist, reject cross-origin and HTTPS-to-HTTP redirects, and require a cryptographic artifact identity (trusted signature or trusted metadata digest) before setting `trusted=true`. Prefer an explicit trusted-installer registry keyed by verified artifact digest rather than host alone. Add tests for prefix lookalikes, cross-host redirects, HTTP downgrade, missing checksum, wrong digest and a valid official artifact.

Sources: `instances/install/VoidInstanceInstaller.java` (`isTrustedInstaller()` / `threadedStart()`), `net/VoidHttpDownloader.java` (automatic redirect policy), `net/VoidFileIntegrity.java` (null checksum behavior), and `git/blessed/voidlauncher/awt/AWTActivity.java` (`mIsTrusted` sandbox bypass). Agent 4 did not modify the protected installer or AWT execution path and did not run installer sandbox tests.


## Checkpoint 45 — installer completion notification targets an undeclared legacy Activity

### Finding: the post-install notification points to `git.artdeell.mojo.LauncherActivity`

`VoidInstanceInstaller.executeWithApplication()` creates the success notification with `new Intent(context, LauncherActivity.class)`, importing `git.artdeell.mojo.LauncherActivity`. The current `app_void/src/main/AndroidManifest.xml` declares `git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity` as the launcher Activity, but does not declare the legacy `git.artdeell.mojo.LauncherActivity` class. Tapping the install-completion notification can therefore fail to resolve its explicit component instead of returning the user to the VOID home screen.

The same undeclared component is also used by the launcher bootstrap: `git.artdeell.mojo.TestStorageActivity.exit()` constructs `new Intent(this, LauncherActivity.class)` after storage checks and asset unpacking. Because `TestStorageActivity` is the manifest's exported MAIN/LAUNCHER Activity, this is the primary app startup path, not just a notification edge case. The manifest declares `VoidLauncherActivity` but no `LauncherActivity` or activity-alias for the legacy class.

### Required correction for Agent 2

Retarget the notification PendingIntent to the declared `VoidLauncherActivity` and add a test/manifest check that every explicit Activity component referenced by notification and navigation intents is declared. Search all `new Intent(..., LauncherActivity.class)` call sites before removing the compatibility class.

Sources: `instances/install/VoidInstanceInstaller.java` (`executeWithApplication()`) and `app_void/src/main/AndroidManifest.xml`. Agent 4 did not modify the installer or manifest and did not tap the notification on a device.


## Checkpoint 46 — authentication tokens are stored as plaintext account JSON while Android backup is enabled

### Finding: account persistence and backup policy do not define a credential-protection boundary

`Account` serializes `accessToken` and `refreshToken` as ordinary public fields, and `VoidAccountRepository` persists the Gson account object as a JSON file. The manifest sets `android:allowBackup="true"`. No `backup_rules.xml` or `data_extraction_rules.xml` file is present in the current repository tree, and the manifest does not reference explicit backup exclusions.

The account directory is created under the app data root (`getFilesDir().getParentFile()/void_accounts`), rather than the repository's ordinary `files/` subdirectory. The exact inclusion of this custom root directory depends on Android's backup implementation and OS version, so this review does not claim that the current JSON files are definitely copied by every backup provider. However, the project has no explicit policy documenting or enforcing whether bearer/refresh tokens may be included in cloud backup or device-to-device transfer.

### Recommended correction for Agent 2

Define a deliberate credential backup policy. Prefer encrypting access/refresh tokens with a non-exportable Android Keystore key and/or explicitly excluding the account-token directory from cloud backup and device transfer through platform-appropriate backup rules. If accounts are intentionally backed up, document the threat model and verify encryption/restore behavior across supported Android versions. Add a backup-rule test or manifest/resource assertion so future changes cannot silently broaden credential backup.

Sources: `auth/accounts/Account.java`, `auth/accounts/VoidAccountRepository.java`, `app_void/src/main/AndroidManifest.xml`, and the current resource tree (no backup-rule XML found). Agent 4 did not alter account serialization or backup configuration.


## Checkpoint 47 — primary Android bootstrap still runs through Mojo package and asset manager

### Finding: the manifest's MAIN/LAUNCHER Activity is a legacy Mojo class

The manifest declares `.TestStorageActivity` as the exported MAIN/LAUNCHER Activity. The class is `git.artdeell.mojo.TestStorageActivity` and its startup flow imports legacy `Tools`, `LauncherPreferences` and `AsyncAssetManager` facades, then explicitly starts `git.artdeell.mojo.LauncherActivity`. `AsyncAssetManager` itself is a deprecated compatibility wrapper that delegates component/single-file extraction to the VOID-owned `VoidAssetManager`, so this is not evidence that the extraction implementation remains Mojo-owned. The VOID-owned `VoidLauncherActivity` is not the manifest entry point and is not reached by this bootstrap because the legacy component target is undeclared (Checkpoint 45).

The confirmed independence blocker is the active Android entry-point/lifecycle identity and remaining legacy facade dependencies in the bootstrap, not the underlying asset extraction implementation. The launcher entry point should be migrated to a declared VOID-owned Activity while preserving the existing storage/data compatibility behavior.

### Recommended correction for Agent 2

Make a VOID-owned bootstrap Activity the declared MAIN/LAUNCHER component. Move the storage gate, preferences initialization and asset unpack orchestration to VOID-owned classes, then launch the declared `VoidLauncherActivity` directly. Preserve the existing storage/data compatibility behavior and ensure asset unpack is awaited or exposes a completion callback before the launcher reads runtime/components. Remove the legacy `TestStorageActivity`/`LauncherActivity` entry chain only after the new bootstrap is tested on API 28 and API 29+.

Sources: `app_void/src/main/AndroidManifest.xml`, `git/artdeell/mojo/TestStorageActivity.java`, `git/artdeell/mojo/Tools.java`, and `git/artdeell/mojo/tasks/AsyncAssetManager.java`. Agent 4 did not modify the protected manifest or bootstrap implementation and did not perform an install/upgrade device test.


## Checkpoint 48 — bundled runtime installation can race across the app's three Android processes

### Finding: `Application.onCreate()` schedules the same runtime install independently in each process

`VoidApplication.onCreate()` unconditionally calls `VoidAssetManager.unpackRuntime(getAssets())`. The manifest assigns the application default process `:launcher`, but runs `VoidGameActivity`/`VoidGameService` in `:game` and `AWTActivity` in `:gui_installer`. Android creates a separate `Application` instance and static executor in each process, so starting the launcher, game process or installer process can each schedule the same bundled Java 8 runtime installation when the installed version marker is missing or stale.

`VoidRuntimeManager.installRuntimeNamedBinpack()` and `installTransaction()` use `static synchronized` methods/locks, but Java monitors are process-local. There is no filesystem lock or interprocess installation coordinator around the shared runtime directory. Two processes can therefore create independent staging directories and race while backing up/renaming the same `Internal` runtime. The transactional rename protects against a single-process failure, but it does not serialize concurrent processes. The runtime unpack task also does not set `ProgressLayout.UNPACK_RUNTIME` before scheduling; the installer only clears that progress key in `finally`, so the launcher launch guard may not wait for first-run runtime installation to finish.

### Required correction for Agent 2

Run bundled runtime installation from exactly one designated process (preferably the launcher process) and expose completion/failure through an explicit cross-process state/service or persisted marker. Also add an OS-level file lock around runtime install/replace operations so imports and updater installs cannot race across processes. Set a visible progress/task state before scheduling and clear it only after completion/failure; make game launch wait for a verified compatible runtime. Add an integration test that starts launcher and game/installer processes concurrently on a clean data directory and proves only one install commits and the final runtime validates.

Sources: `VoidApplication.java` (`onCreate()`), `VoidAssetManager.java` (`unpackRuntime()`), `VoidRuntimeManager.java` (`installRuntimeNamedBinpack()` / `installTransaction()`), and `AndroidManifest.xml` process declarations for `:launcher`, `:game`, and `:gui_installer`. Agent 4 did not modify the protected application/runtime manager and did not run a multi-process Android installation test.


## Checkpoint 49 — unchecked IOException from default-options extraction blocks Java compilation

### Finding: `VoidGameActivity.onCreate()` calls a checked-exception API without handling it

`VoidAssetManager.extractDefaultSettings(Context, File)` is declared `throws IOException`. `VoidGameActivity.onCreate()` calls it directly at the start of game setup, but `onCreate()` neither catches `IOException` nor declares it (which an Android lifecycle override cannot do for this checked exception). The call is not inside a try/catch block in the current source. This is a deterministic Java compile-time error independent of device behavior.

### Required correction for Agent 2

Handle the `IOException` explicitly in `VoidGameActivity.onCreate()`: report a controlled launch-preparation failure, finish the Activity and avoid continuing into Minecraft option/platform initialization with an incomplete game directory. Add or retain a compile-time Android build gate so this cannot regress.

Sources: `app_void/src/main/java/git/artdeell/voidlauncher/game/ui/VoidGameActivity.java` (`onCreate()`, `extractDefaultSettings` call) and `app_void/src/main/java/git/artdeell/voidlauncher/assets/VoidAssetManager.java` (checked exception declaration). Agent 4 did not modify the protected game Activity or asset manager and did not run the Android compiler.


## Checkpoint 50 — Minecraft metadata paths are not constrained to their intended storage roots

### Finding: custom version metadata can construct download destinations with traversal segments

The active `VoidMinecraftDownloader` builds filesystem destinations directly from several metadata-controlled strings without canonical containment checks:

- `createGameJsonPath(versionId)` and `createGameJarPath(versionId)` concatenate `versionId` into both directory and filename components.
- `submitArtifact()` uses `LibraryArtifact.path` when present, otherwise `MavenName.toPath()`, as a child of the libraries directory. Neither value is validated as a safe relative path.
- `getAssetsBasePath()` uses the metadata `indexName` directly under `assets/virtual/` for virtual assets.
- `scheduleAssetDownloads()` uses `asset.getKey()` directly under the virtual/resource directory for non-hashed assets; in hashed mode it constructs a path from `assetInfo.hash` without first enforcing the expected 40-character hexadecimal SHA-1 format.
- `scheduleLoggingAssetDownloadIfNeeded()` uses `loggingFileProperties.id` directly beneath the game directory and in the internal security directory.
- `checkedCreateParentDirectory()` simply calls `mkdirs()` on the supplied parent; it does not verify that the canonical destination remains inside the intended root.

These values originate in Minecraft version JSON and asset metadata. Official Mojang metadata is expected to be well-formed, but custom version JSON and modpack-provided metadata can be supplied by third parties. A malicious custom metadata document can therefore use `../` or absolute paths to make the downloader create or replace files outside `versions/`, `libraries/`, `assets/` or the intended logging directory, while still writing within the app's filesystem permissions. For library artifacts, the attacker can also control the download URL and checksum in the same metadata document.

### Required correction for Agent 2

Validate every metadata path before constructing a `File`: reject absolute paths, `..` segments, backslashes, NUL/control characters and empty/dot segments; normalize separators; then resolve the canonical destination and require it to remain a strict child of the canonical intended root. Validate version IDs and asset-index names against a narrow safe identifier grammar, asset hashes as exactly 40 hexadecimal characters, and asset keys, artifact/Maven paths and logging IDs as safe relative paths. Apply the same checks to Maven coordinate fields before `toPath()`. Add adversarial tests for traversal, absolute paths, mixed separators, symlinked parents, malformed hashes and legitimate nested Maven/resource paths. Do not rely on post-download SHA-1 checks as a path-safety control.

Sources: `minecraft/download/VoidMinecraftDownloader.java` (`createGameJsonPath`, `createGameJarPath`, `submitArtifact`, `scheduleAssetDownloads`, `scheduleLoggingAssetDownloadIfNeeded`, `checkedCreateParentDirectory`), `VoidMinecraftMetadata.java` (`normalizeVersionId`), and `VoidMavenCoordinate`/legacy `MavenName` path generation. Agent 4 did not modify the Agent 2-owned downloader or run adversarial metadata tests.


## Checkpoint 51 — active Minecraft dependency resolver still consumes Mojo metadata and model classes

### Finding: the VOID downloader is an adapter over legacy Mojang/Mod JSON types

`VoidMinecraftDownloader` is in the VOID namespace, but its active dependency-resolution pipeline imports and operates on legacy Mojo types: `JVersionList`, `JAssets`, `JAssetInfo`, `TaskMetadata`, `MavenName`, `DependentLibrary`, `LibrarySubstitution`, `ClientInfo`, `LibraryArtifact`, `MoJsonRule`, `NativeLibraryExtractable` and `SubstitutionMap`. `VoidMinecraftMetadata` also returns `JVersionList.Version` and reads the legacy `JVersionList` object from `VoidExtraStore`. The new VOID-owned `VoidMinecraftRule` and `VoidMavenCoordinate` models are not used by this active path; the resolver still invokes `MoJsonRule.ruleSetCheck()` and legacy Maven path generation.

This is more than a namespace import: the dependency metadata schema, Maven coordinate semantics, rule evaluation and native-library extraction descriptors remain coupled to Mojo implementation contracts. It also means the latent rule evaluator issue in Checkpoint 21 is not the active rule path; the active path is `MoJsonRule` and must be audited/fixed separately.

### Required migration for Agent 2

Define VOID-owned version/asset/library DTOs with exact Mojang JSON compatibility, a tested rule evaluator implementing the official last-matching-rule semantics, a safe Maven coordinate parser/path builder, and VOID-owned native extraction descriptors. Migrate the downloader in one coherent batch, retain JSON compatibility tests against real Mojang/Forge/NeoForge metadata fixtures, and remove Mojo model imports only after launch/download tests pass. Avoid a mechanical class rename; preserve schema, inheritance and substitution behavior.

Sources: `minecraft/download/VoidMinecraftDownloader.java`, `version/VoidMinecraftMetadata.java`, `mojo/value/MoJsonRule.java` (compatibility facade to the VOID rule evaluator), and `VoidMavenCoordinate.java` (no active call site confirmed). Agent 4 did not modify the Agent 2-owned Minecraft resolver and did not run full metadata compatibility tests.


## Checkpoint 52 — OS-version Minecraft rules are unconditionally rejected

### Finding: any rule containing `os.version` can never match

`VoidMinecraftRule.OSDescriptor.matches()` ends with `&& version == null` and explicitly defers version matching. The Minecraft version-rule schema uses `os.version` as a regular-expression constraint; the current evaluator therefore returns false for every rule that supplies this field, regardless of whether the current OS version matches. This is active through the `MoJsonRule` compatibility facade used by `VoidMinecraftDownloader`.

On Android the most common library rules are Linux/architecture-based, so this may not affect the ordinary Mojang dependency set. However, it is a correctness gap for metadata that contains a Linux version constraint, and it prevents the VOID evaluator from implementing the complete Minecraft rule contract. It also compounds the precedence issue in Checkpoint 21 because version-constrained rules still contribute a higher precedence level while always failing their match.

### Recommended correction for Agent 2

Define the exact OS-version value exposed to Minecraft metadata evaluation on Android (for example, the runtime's `os.version` property) and implement regex matching with bounded pattern length and safe failure handling. If a version rule cannot be evaluated on the current platform, do not silently treat it as a normal non-match while allowing it to suppress other matching rules. Add tests for matching/non-matching regexes, invalid patterns, null versions and Android Linux metadata fixtures.

Source: `minecraft/VoidMinecraftRule.java` (`OSDescriptor.matches()`); active adapter path is `mojo/value/MoJsonRule.java` → `VoidMinecraftRule.ruleSetCheck()` → `VoidMinecraftDownloader.prepareLibraryDownloads()`. Agent 4 did not modify the Agent 2-owned rule evaluator and did not run dependency-resolution tests.


## Checkpoint 53 — malformed Minecraft metadata can escape the downloader as a fatal process crash

### Finding: unexpected runtime exceptions are deliberately rethrown from the async download worker

`VoidMinecraftDownloader.start()` catches `JsonParseException` and reports it through `listener.onDownloadFailed()`, but its next catch is `RuntimeException`, which is immediately rethrown with the comment that fatal errors should be logged to Google Play. The task runs on `VoidApplication.sExecutorService`; an uncaught exception reaches the application's default uncaught-exception handler, which launches the fatal-error Activity and kills the process.

The active metadata pipeline contains multiple operations that can throw unchecked exceptions on malformed or hostile metadata: `VoidLibraryCompatibilityPolicy.preprocess()` parses Maven version components with `Integer.parseInt`, `scheduleAssetDownloads()` calls `assetInfo.hash.substring(0, 2)` without validating null/length/hex format, and `VoidHttpDownloader` assumes an HTTP(S) connection type. These are input-validation failures and should be surfaced as a recoverable version/download error, not escalated to process death.

### Recommended correction for Agent 2

Validate all metadata fields before use and convert expected malformed-input/runtime validation failures into a typed `VoidPresentableException` or `IOException` reported through `listener.onDownloadFailed()`. Keep truly invariant-breaking programming errors observable in tests/telemetry, but do not kill the launcher for untrusted metadata input. Add malformed fixture tests for short/null asset hashes, non-numeric Maven versions, unsupported URL schemes and invalid coordinate/path fields; assert the listener receives a failure and the app process remains alive.

Source: `minecraft/download/VoidMinecraftDownloader.java` (`start()`, `scheduleAssetDownloads()`, `scheduleDownload()`) and `minecraft/VoidLibraryCompatibilityPolicy.java`. Agent 4 did not modify the Agent 2-owned download worker or run malformed-metadata tests.


## Checkpoint 54 — active downloader calls a method missing from `VoidDownloadSource`

### Finding: `VoidMinecraftDownloader` references a nonexistent static method

The active `VoidMinecraftDownloader.downloadGameJson()` and `downloadAssetsIndex()` paths call `VoidDownloadSource.downloadFileMirrored(...)`. The current `VoidDownloadSource` class is `final` and defines only `isMirrored()`, `getMirrorMapping()` and its private URL parsing helper; it has no `downloadFileMirrored()` method and no superclass from which that static method could be inherited. The method is also not declared in the fetched class source.

This is a deterministic Java compile-time `cannot find symbol` error for the active Minecraft metadata download path, independent of runtime behavior.

### Required correction for Agent 2

Either implement `downloadFileMirrored()` as the intended VOID transport facade (mapping the URL, downloading through `VoidHttpDownloader`, and preserving the mirror-integrity/error contract) or update both call sites to the actual existing VOID download API. Add a compile test and unit tests for default/mirror URL mapping, HTTPS downgrade rejection, hash mismatch classification and destination preservation.

Sources: `minecraft/download/VoidMinecraftDownloader.java` (`downloadGameJson()` / `downloadAssetsIndex()`) and `net/download/VoidDownloadSource.java` (complete current class). Agent 4 did not modify the Agent 2-owned downloader/source policy and did not run Java compilation.


## Checkpoint 55 — custom version inheritance has no cycle detection or recursion bound

### Finding: cyclic `inheritsFrom` metadata recurses until stack exhaustion

`VoidMinecraftDownloader.downloadAndProcessMetadata()` recursively processes `verInfo.inheritsFrom` by calling itself with the inherited version. The method contains a comment acknowledging possible infinite inheritance, but it does not maintain a visited-version set or enforce a maximum inheritance depth. Custom version JSON can therefore form a self-cycle (`A -> A`) or a multi-version cycle (`A -> B -> A`), causing unbounded recursion and eventually `StackOverflowError` on the downloader worker. That error bypasses the ordinary `Exception` handling and reaches the process fatal-error handler.

### Required correction for Agent 2

Pass a per-download inheritance context containing the normalized version IDs already visited and a conservative maximum depth. Reject self-cycles, repeated ancestors and excessive chain length with a typed metadata error delivered through `listener.onDownloadFailed()`. Add tests for direct self-reference, two-node cycles, longer cycles, repeated non-cyclic ancestors and a valid inheritance chain.

Source: `minecraft/download/VoidMinecraftDownloader.java`, `downloadAndProcessMetadata()` inheritance recursion. Agent 4 did not modify the Agent 2-owned metadata resolver and did not run custom-version inheritance tests.


## Checkpoint 56 — runtime directory swap is not crash-recoverable across process death

### Finding: a process kill between backup rename and staging activation can orphan the only installed runtime

`VoidRuntimeManager.installTransaction()` protects the previous runtime from ordinary Java exceptions by moving the existing destination directory to a `.__void_backup_...` sibling, then renaming the staging directory into place. Its `finally` block restores the backup when the method exits unsuccessfully. However, Android process death, force-stop, native crash or power loss does not execute that `finally` block.

If the process dies after `destination.renameTo(backup)` but before `staging.renameTo(destination)`, the normal runtime directory is absent and the previously working runtime remains only in the backup directory. `getRuntimes()` explicitly filters backup/staging prefixes and there is no startup recovery routine in the reviewed manager, so the next launch will not discover or restore that runtime. A crash can therefore turn a safe in-process transaction into a persistent runtime outage. Process death after staging activation can also leave an orphan backup consuming storage.

### Required correction for Agent 2

Add a deterministic recovery/journal protocol before exposing the runtime directory to readers. On startup, under the same interprocess install lock, reconcile staging and backup directories: if the destination is missing and exactly one valid backup exists, restore it; if destination validates and a backup remains, clean the stale backup; delete abandoned staging directories only after confirming they are not active. Prefer a small durable transaction marker that records intended destination and phase. Add fault-injection tests that simulate process death at each rename boundary and verify the next process restores a valid runtime without data loss.

Source: `runtime/VoidRuntimeManager.java` (`installTransaction()`, `createTemporaryDirectory()`, `createTemporaryPath()`, and `getRuntimes()` filtering). Agent 4 did not modify the Agent 2-owned runtime installer or perform process-kill recovery tests.


## Checkpoint 57 — control-layout replacement can orphan the previous layout on process death

### Finding: save rollback exists only in `finally`, not across process termination

`VoidControlLayoutFileStore.saveAtomically()` writes a temporary file, renames the current target to a `.void-control-backup-*.tmp` file, then renames the temporary file into the target path. Its `finally` block restores the backup if the publish fails while the process is still alive. If Android kills the process or the device loses power after the old target has been renamed but before the new target is published, the `finally` block never runs and the requested layout filename remains missing. Even when the process survives, the `finally` block ignores the boolean result of `backup.renameTo(target)`, so a failed rollback can silently leave the target missing. There is no startup recovery routine in this store that scans and restores orphaned `.void-control-backup-*.tmp` files.

This can make a previously valid user control layout disappear after an interrupted save, despite the method being described as transactional.

### Recommended correction for Agent 3

Add a recoverable journal or deterministic backup naming scheme keyed to the target layout. On load/startup, reconcile target/temp/backup states under a per-layout file lock: restore a valid backup when the target is absent, discard stale backups only when a valid target exists, and remove abandoned temporary files. Add process-kill fault-injection tests at each rename boundary and verify the prior layout remains loadable.

Source: `controls/ui/VoidControlLayoutFileStore.java` (`saveAtomically()`). Agent 4 did not modify Agent 3's protected controls persistence implementation and did not run process-death persistence tests.


## Checkpoint 58 — runtime archive traversal follows symlink directories without cycle detection

### Finding: a valid in-root symlink can make Java 8 pack discovery recurse indefinitely

`VoidRuntimeManager.extractTarXz()` supports symbolic-link entries and `VoidArchivePathPolicy` validates only that the canonical link target remains inside the runtime root. It does not reject links to `.`/an ancestor or detect symlink cycles. Immediately afterward, `unpack200()` calls `collectFilesWithSuffix()`, which uses `File.isDirectory()` and recursively descends into every directory without checking whether it is a symbolic link or tracking canonical paths already visited.

A runtime archive can therefore contain an in-root cycle such as a directory symlink pointing to its parent or itself. `collectFilesWithSuffix()` follows that link recursively until stack exhaustion, potentially crashing the installer process. This affects both imported runtime archives and any signed runtime archive containing such a link.

### Required correction for Agent 2

Do not follow symbolic links during recursive `.pack` discovery. Use `Os.lstat`/`Files.isSymbolicLink` where available, or compare canonical paths against a visited set and reject cycles. Define an explicit policy for supported JRE symlinks: allow only known relative links that resolve within the root and never traverse them during recursive discovery. Add tar fixtures for self-links, parent-links, two-link cycles and valid in-root symlinks; verify installation fails cleanly without stack overflow and preserves the prior runtime.

Sources: `runtime/VoidRuntimeManager.java` (`extractTarXz()`, `collectFilesWithSuffix()`, `unpack200()`) and `runtime/VoidArchivePathPolicy.java` (`validateSymbolicLinkTarget()`). Agent 4 did not modify the Agent 2-owned runtime archive pipeline or run malicious-tar tests.


## Checkpoint 59 — runtime TAR.XZ extraction has no entry-count or expanded-size limits

### Finding: the runtime installer trusts compressed archive expansion without enforcing storage budgets

`VoidRuntimeManager.extractTarXz()` streams every TAR entry from `XZCompressorInputStream` and copies regular-file contents with `IOUtils.copyLarge()` directly into the staging directory. It does not enforce a maximum archive entry count, maximum per-file expanded size, maximum aggregate expanded bytes, or a maximum directory depth. `TarArchiveEntry.getSize()` is not checked, and the copy loop has no byte counter. It also constructs `XZCompressorInputStream` without an explicit decompressor memory limit, so the XZ dictionary settings are not bounded by the runtime installer. The RSA signature on the bundled updater archives protects authenticity, but `installRuntimeNamed()` also accepts an arbitrary `InputStream` and the archive path policy explicitly treats runtime archives as untrusted; an oversized or highly compressible imported archive can exhaust app storage or decompressor memory before validation finishes.

### Required correction for Agent 2

Track entry count, per-file bytes and total expanded bytes while streaming; abort before writing beyond a documented budget derived from supported JRE distributions. Reject negative/unknown sizes where the archive format cannot be safely bounded, and cap path depth and total file count. Keep the existing path/symlink checks and transactional staging behavior. Add tests for oversized regular entries, aggregate expansion, excessive entries/depth, truncated XZ streams and a valid runtime fixture near the supported size ceiling.

Source: `runtime/VoidRuntimeManager.java`, `extractTarXz()` (`XZCompressorInputStream`, `TarArchiveInputStream`, `IOUtils.copyLarge`). Agent 4 did not modify the Agent 2-owned runtime extractor or run archive-bomb/fault-injection tests.


## Checkpoint 60 — runtime freshness checks trust markers without validating the JVM payload

### Finding: a runtime with a valid `release` file but missing JVM binaries is treated as installed and up to date

`VoidRuntimeManager.read()` validates only the runtime `release` metadata and caches a descriptor containing Java version/architecture. `getRuntimeHome()` considers the runtime usable when the directory exists and `versionString != null`; it does not invoke `VoidJavaVmLocator.findVmPath()` to verify that the expected `lib/server/libjvm.so` or `lib/<arch>/server/libjvm.so` exists. `VoidRuntimeUpdateCoordinator.checkInternalRuntime()` then returns early whenever the legacy version marker exists and the last update check is within three days, without checking the runtime payload. The launcher does eventually call `VoidJavaVmLocator.findVmPath()` when preparing the JVM, which detects a missing file at launch time, but by then the updater has already skipped repair.

A damaged or manually modified runtime can therefore retain a valid `release` file and version marker while its JVM binary or essential libraries are missing. The updater treats it as current and does not repair it until the update interval expires; the game later fails during JVM startup. This also weakens crash recovery after an interrupted update if metadata survives but part of the runtime payload does not.

### Required correction for Agent 2

Add a runtime health validator that checks the ABI-compatible `libjvm.so`, required launcher/native libraries, executable/helper presence and canonical in-root paths before treating a runtime as usable or honoring the update interval. If validation fails, bypass the freshness shortcut and reinstall/repair transactionally. Cache validation results only with a reliable generation/mtime key, and add tests for missing JVM binary, missing required library, wrong-ABI binary, stale marker and valid runtime.

Sources: `runtime/VoidRuntimeManager.java` (`readFromDirectory()`, `getRuntimeHome()`, install-time `prepareRuntimeDirectory()`), `runtime/VoidJavaVmLocator.java` (`findVmPath()`), and `runtime/VoidRuntimeUpdateCoordinator.java` (`checkInternalRuntime()`). Agent 4 did not modify the Agent 2-owned runtime health/update path and did not run corrupted-runtime tests.


## Checkpoint 61 — `waitUntilDone()` can invoke its callback twice under a completion race

### Finding: a one-shot task listener is registered even after its immediate zero-count callback succeeds

`VoidProgressManager.waitUntilDone()` first checks `getTaskCount()`. If the count is nonzero, it creates a listener and calls `addTaskCountListener(listener)`. A task can finish between those two operations. In that case, `addTaskCountListener()` runs the listener immediately with the current count of zero; the listener executes the callback and returns `true` to indicate it should be removed. However, `addTaskCountListener()` ignores that return value and unconditionally adds the listener to `TASK_COUNT_LISTENERS` afterward.

The callback can then run a second time on the next transition to zero, or the listener can remain registered indefinitely if no later task completes. `waitUntilDone()` is used by the download-to-game-launch handoff (`VoidContextAwareDoneListener`) and account/progress flows, so a duplicate callback can schedule the same continuation twice. `VoidContextAwareDoneListener` has no one-shot/idempotency guard around `executeWithActivity()` / `executeWithApplication()`, so the duplicate can attempt to launch the same game Activity or post the same completion notification more than once.

### Required correction for Agent 2

Make listener registration atomic with the task-count check under the same `VoidProgressManager.class` monitor, and do not add a listener when its immediate `onUpdateTaskCount()` returns `true`. Ensure callbacks are dispatched exactly once and preferably outside internal locks after a one-shot listener has been removed. Add a deterministic concurrency test that completes the final task between the initial check and listener registration and asserts exactly one callback and zero retained listeners.

Sources: `progress/VoidProgressManager.java` (`waitUntilDone()`, `addTaskCountListener()`, `updateTaskCount()`) and `ui/launcher/VoidContextAwareDoneListener.java` (`onDownloadDone()`). Agent 4 did not modify the Agent 2-owned progress manager and did not run concurrent progress tests.


## Checkpoint 62 — required asset unpack failures are logged and then treated as completed startup work

### Finding: failed component extraction clears progress without reporting failure to the launcher

`VoidAssetManager.unpackComponents()` and `unpackSingleFiles()` schedule asynchronous extraction. Their worker paths catch `IOException`, write a Logcat error and clear the corresponding `ProgressLayout` task in `finally`, but they do not publish a failure state or notify the launcher. `TestStorageActivity.exit()` starts these tasks and immediately navigates to the launcher. `VoidLauncherActivity` uses the progress count as its launch gate; once a failed task clears its progress entry, the launcher treats startup work as complete even though required components may be missing. `VoidAssetManager.unpackRuntime()` similarly catches runtime installation errors and only logs them.

A read-only/full storage volume, corrupted packaged component archive or extraction failure can therefore leave the launcher apparently ready while Cacio, authlib-injector, native helper assets or the internal runtime are incomplete. The eventual failure occurs later during game launch, making the original cause difficult to diagnose.

### Required correction for Agent 2

Make asset/runtime preparation return an explicit result (success/failure) and expose it to the bootstrap Activity. Keep progress visible until each task has a terminal result; on failure, show a recoverable error with the component name and a retry action, and prevent game launch when a required component is unavailable. Add fault-injection tests for unwritable storage, missing asset, corrupt archive and failed runtime extraction.

Sources: `assets/VoidAssetManager.java` (`unpackComponents()`, `unpackSingleFiles()`, `unpackRuntime()`), `mojo/TestStorageActivity.java` (`exit()`), and `ui/launcher/VoidLauncherActivity.java` (progress launch gate). Agent 4 did not modify the protected asset/bootstrap implementation or run storage-failure device tests.


## Checkpoint 63 — Modrinth modpack import permits ZIP path traversal outside the instance directory

### Finding A: `overrides/` and `client-overrides/` extraction do not constrain canonical destinations

The active `ModrinthApi.installMrpack()` path calls `ZipUtils.zipExtract(modpackZipFile, "overrides/", instanceDestination)` and then does the same for `client-overrides/`. `ZipUtils.zipExtract()` checks only that the raw ZIP entry name starts with the requested prefix, strips that prefix, and constructs `new File(destination, relativeEntryName)`. It does not reject `..` segments, absolute paths, backslashes or canonical destinations outside the instance root. A malicious `.mrpack` can therefore include entries such as `overrides/../../.../target-file`; the raw prefix check passes and the extracted file is written outside the selected instance directory. The helper also streams entries without an aggregate expanded-size or entry-count limit.

### Finding B: Modrinth index file paths use a string-prefix containment check

`ModrinthApi.ModrinthDownloader.startDownloads()` builds `targetPath = new File(instanceDestination, file.path)` and checks `targetPath.getAbsolutePath().startsWith(absoluteInstancePath)`. This is a string-prefix test, not canonical path containment. A path containing `../` can retain the instance directory as its textual prefix while the filesystem resolves it outside that directory. The code then creates parent directories and schedules a download to that path. The `downloads[]` URL and SHA-1 are also supplied by the untrusted Modrinth index.

### Impact

A user-selected third-party modpack can overwrite files outside its own instance directory (other instances, shared Minecraft libraries/assets/configuration, or runtime-related files within the app's storage roots). The archive can also expand without a total output budget and exhaust storage. A valid Modrinth version hash only proves the downloaded archive matches the publisher's metadata; it does not make the archive's internal paths safe.

### Required correction for Agent 2 / store owner

Use one shared safe-archive extraction policy for all modpack paths. Reject absolute paths, `..` segments, backslashes, NUL/control characters and empty/dot segments; resolve every destination canonically and require it to remain a strict child of the intended instance root. Reject symlink/hardlink entries, duplicate normalized paths and path collisions. Enforce per-entry, aggregate expanded-byte, entry-count and path-depth limits before/during extraction. Replace the Modrinth index string-prefix test with canonical containment and validate every download URL as HTTP(S), every expected SHA-1 as 40 hex characters, and each declared size against a bounded maximum. Add adversarial fixtures for traversal in both `overrides/` and `client-overrides/`, sibling-prefix paths, absolute paths, backslashes, symlinks, zip bombs and malicious index file paths.

Sources: `mojo/modding/modpacks/api/ModrinthApi.java` (`installMrpack()`, `ModrinthDownloader.startDownloads()`) and `mojo/utils/ZipUtils.java` (`zipExtract()`, `zipStreamExtract()`). Agent 4 did not modify the protected modpack installer or ZIP helper and did not run malicious `.mrpack` extraction tests.


## Checkpoint 64 — CurseForge mod downloads decode URL path separators into unchecked filesystem paths

### Finding: a URL-encoded filename can escape the instance `mods/` directory

`CurseforgeApi.CurseTaskMetadata.acquireMetadata()` obtains a download URL from the CurseForge API, calls `FileUtils.getFileName(url)`, URL-decodes the returned string, and constructs `new File(instanceDestination, "mods/" + decodedFileName)`. `FileUtils.getFileName()` returns the final URL path substring without sanitizing it. Because URL decoding happens after the final slash is selected, an encoded slash (`%2F`) in the final path segment becomes a real `/` after extraction. A crafted URL/file name such as an encoded sequence containing `..` segments can therefore make the resulting `mods/` destination resolve outside the instance directory. The code only calls `ensureParentDirectorySilently()` and does not perform canonical containment validation.

The CurseForge modpack path also uses the shared unsafe `ZipUtils.zipExtract()` helper for its `overrides` directory (Checkpoint 63), so both downloaded mod files and override entries require independent path validation.

### Required correction for Agent 2 / store owner

Treat server-provided URL filenames as untrusted metadata. Extract the final URI path segment, percent-decode exactly once, then reject `/`, `\\`, `.`/`..`, control characters and any separator after decoding; alternatively use a strict safe filename sanitizer. Resolve the final file canonically and require it to remain inside the canonical `instanceDestination/mods` directory. Validate the download URL scheme/host and checksum before publishing the file. Add tests for `%2F`, `%5C`, encoded dot segments, query strings, Unicode normalization and ordinary valid CDN filenames.

Sources: `mojo/modding/modpacks/api/CurseforgeApi.java` (`CurseTaskMetadata.acquireMetadata()`, `getDownloadUrl()`), and `mojo/utils/FileUtils.java` (`getFileName()`). Agent 4 did not modify the protected CurseForge downloader or run encoded-path traversal tests.


## Checkpoint 65 — Modrinth/CurseForge API client has unbounded response reads and no timeouts

### Finding: store API calls can hang workers or consume unbounded memory

The active `ApiHandler.getRaw()` and `postRaw()` create `HttpURLConnection` instances without connect/read timeouts, read response bodies through `Tools.read(InputStream)` without a byte limit, and log the entire response body at debug level in the GET path. The connections and streams are closed/disconnected only on the successful path; exceptions while connecting, reading or parsing can bypass cleanup. Modrinth and CurseForge search/detail responses are parsed from this raw string, so a stalled or unexpectedly large response can occupy a worker indefinitely or exhaust heap. The CurseForge API key is sent in a request header; the current logger does not print headers, but request/response logging should remain redacted by default.

### Recommended correction for Agent 2 / store owner

Replace this helper with a bounded shared HTTP client: explicit connect/read timeouts, a strict response-size limit before JSON parsing, `try/finally` stream closure and `disconnect()`, and structured logging of endpoint/status/error code only. Avoid logging full API response bodies in release/debug logs unless explicitly redacted and opt-in. Add local-server tests for connect/read timeout, oversized response, malformed JSON and non-2xx error-body cleanup.

Source: `mojo/modding/modpacks/api/ApiHandler.java` (`getRaw()`, `postRaw()`, `getFullUrl()`). Agent 4 did not modify the protected store API client or run HTTP fault-injection tests.


## Checkpoint 66 — modpack import ignores client/server and optional-file metadata

### Finding: the active modpack download loops install every listed file without applying its environment/required flags

`ModrinthApi.ModrinthDownloader.startDownloads()` iterates every `ModrinthIndexFile` and schedules its first download URL. The `ModrinthIndexFile` model includes `env.client` and `env.server` (`required`, `optional`, `unsupported`), but the downloader never checks the client environment. A client launcher can therefore download files explicitly marked `client: "unsupported"`, including server-only mods that can break the client instance.

`CurseforgeApi.CurseDownloader.start()` similarly schedules every `CurseManifest.CurseFile` without checking its `required` field. Optional CurseForge files are therefore installed unconditionally, with no user choice or skip policy.

### Recommended correction for Agent 2 / store owner

For Modrinth, apply the client environment policy before scheduling downloads: skip `client: "unsupported"`, include `required`, and expose a deliberate optional-file choice for `optional` entries (or document a safe default). For CurseForge, honor `required=false` through an explicit optional-file policy rather than treating every file as mandatory. Add fixtures containing required, optional and unsupported client/server entries and assert the resulting file set for client installation.

Sources: `mojo/modding/modpacks/api/ModrinthApi.java` (`ModrinthDownloader.startDownloads()`), `mojo/modding/modpacks/models/ModrinthIndex.java` (`ModrinthIndexFile.env`), `mojo/modding/modpacks/api/CurseforgeApi.java` (`CurseDownloader.start()`), and `mojo/modding/modpacks/models/CurseManifest.java` (`CurseFile.required`). Agent 4 did not modify the protected modpack providers or run Modrinth/CurseForge fixture tests.


## Checkpoint 67 — icon cache size limit is only a one-time startup cleanup, not an enforced bound

### Finding: cache growth after the janitor's first run is not constrained

`VoidIconCacheJanitor.runJanitor()` returns immediately once `sJanitorRan` becomes true. The janitor is invoked during launcher startup, so it performs at most one cleanup pass per process lifetime. `DownloadImageTask.runCatching()` waits for that one pass and then downloads the remote icon with `DownloadUtils.downloadFile()` without a maximum response size. It decodes with sampled dimensions, but the encoded file itself is not size-bounded. As the user browses more projects after the janitor has run, the cache can grow beyond the advertised 100 MiB limit until the next app process restart; a single oversized response can exceed the limit by itself.

### Recommended correction for Agent 2 / store owner

Enforce an encoded icon byte limit during download, and trigger cache eviction based on current size after successful writes (or use a periodic/threshold-triggered janitor rather than a once-per-process flag). Ensure the janitor cannot race with an active write to the same cache file, and retain the existing decoded-dimension cap. Add tests for a cache that grows after initial cleanup, a single oversized image, concurrent downloads and deletion of active/stale cache entries.

Sources: `cache/VoidIconCacheJanitor.java` (`sJanitorRan`, `CACHE_SIZE_LIMIT`, `runJanitor()`) and `mojo/modding/modpacks/imagecache/DownloadImageTask.java` (`runCatching()`). Agent 4 did not modify the protected store cache or run large-image storage tests.


## Checkpoint 68 — bounded icon queue silently discards live image requests

### Finding: `DiscardOldestPolicy` drops a queued receiver without completing or marking it cancelled

`ModIconCache.cacheLoaderPool` uses a bounded queue of 48 tasks with `ThreadPoolExecutor.DiscardOldestPolicy`. When the queue is full, Java removes the oldest queued `ReadFromDiskTask` and silently discards it before submitting the new task. `ReadFromDiskTask` has no rejection/cancellation callback, and the receiver is not notified that its request was dropped. If the corresponding item remains visible, its icon can remain in the loading/placeholder state indefinitely because no retry is scheduled for that receiver. The same terminal-state gap exists after the five download retries fail: `DownloadImageTask.run()` exits without a success or failure callback, and `ImageReceiver` exposes only `onImageAvailable()`. The comment that stale queued requests are replaced is not enforced by checking whether the receiver was actually cancelled or its view recycled.

### Recommended correction for Agent 2 / store owner

Use a custom rejection policy that removes only tasks whose receivers are confirmed cancelled/stale, and notify or retry any live receiver whose task is rejected. Alternatively maintain a keyed request map by image tag/receiver and explicitly supersede older requests. Add a queue-saturation test with more than 48 live receivers and assert every still-active receiver eventually receives either an image or an explicit failure callback.

Sources: `mojo/modding/modpacks/imagecache/ModIconCache.java` (bounded queue and `DiscardOldestPolicy`) and `ReadFromDiskTask.java` (receiver callback/cancellation behavior). Agent 4 did not modify the protected icon cache or run queue-saturation UI tests.


## Checkpoint 70 — malformed modpack metadata can leave a partially created instance behind

### Finding: install rollback handles only `IOException`, not schema/runtime failures

`ModpackInstaller.installModpack()` creates the instance directory before parsing/installing the archive. It removes that instance only in `catch (IOException)`. The active Modrinth/CurseForge installers deserialize archive manifests and then access fields/arrays without complete schema validation (for example, `ModrinthIndex.files` is passed directly to `startDownloads()`, and `CurseforgeApi.verifyManifest()` does not require `manifest.files` to be non-null before `CurseDownloader.start()` reads `files.length`). Malformed JSON or missing fields can therefore produce `NullPointerException`, `IllegalStateException` or other unchecked validation failures. Those bypass the rollback catch; the `finally` block still deletes the downloaded archive and clears progress, leaving a partial instance directory behind.

### Recommended correction for Agent 2 / store owner

Validate the full Modrinth/CurseForge manifest schema before creating or mutating an instance. Convert malformed external metadata into a typed `IOException`/install error. Make the install transaction rollback on all expected failures, while preserving fatal VM errors; ensure the instance directory and any sidecar metadata are removed/restored if the install did not commit. Add malformed-manifest tests for missing files, null entries, missing download arrays/hashes and invalid dependency objects, asserting no partial instance remains.

Sources: `mojo/modding/modpacks/api/ModpackInstaller.java` (`installModpack()`), `ModrinthApi.installMrpack()` / `ModrinthDownloader.startDownloads()`, and `CurseforgeApi.verifyManifest()` / `CurseDownloader.start()`. Agent 4 did not modify the protected modpack installation pipeline or run malformed-manifest rollback tests.


## Checkpoint 71 — modpack cache can reuse a different archive when the API omits a hash

### Finding: cache identity is based on display title/version, and a null checksum treats any existing file as valid

`ModpackInstaller.downloadModpack()` builds its cache filename from the escaped lowercased display title plus the selected display version name. It appends `versionHash` only when the hash is non-null. It then calls `VoidFileIntegrity.ensureSha1(modpackFile, versionHash, ...)`. When `versionHash == null`, `ensureSha1()` accepts any existing file at that path without validating its content. Two distinct projects/versions with the same display title and version label can therefore collide, and a stale `.cf` archive from an earlier install can be reused for the new selection without a download or integrity check.

### Recommended correction for Agent 2 / store owner

Key modpack cache files by stable provider identity and version identity (provider + project ID + file/version ID), not display text. If no trusted checksum is available, use a unique cache path per download and do not treat a pre-existing file as verified; at minimum validate archive structure and require a fresh download. Add tests for two projects sharing title/version labels, null checksum, stale cache contents and same project with changed file URL.

Sources: `mojo/modding/modpacks/api/ModpackInstaller.java` (`downloadModpack()`) and `net/VoidFileIntegrity.java` (`ensureSha1()` null-checksum behavior). Agent 4 did not modify the protected modpack cache/download path or run cache-collision tests.


## Checkpoint 72 — Modrinth single-project metadata is published before the mod file

### Finding: failed downloads can leave sidecar metadata describing an artifact that was never installed

`ModrinthApi.installSingleProject()` writes `<fileName>.void-meta.json` to the destination directory before downloading/verifying the actual mod, shader or resource-pack file. If the network request fails, the response is malformed, or the optional SHA-1 check fails, the method deletes only the `.download` temporary file and throws; the newly written metadata sidecar remains. If a previous destination file existed, the sidecar may now describe the new project while the old artifact is still installed. This leaves the instance's content metadata inconsistent with the actual file state.

### Recommended correction for Agent 2 / store owner

Write the sidecar to a unique temporary sibling and publish it only after the artifact has been downloaded, size/hash-validated and atomically moved into place. Treat the artifact and sidecar as one recoverable transaction: preserve/restore both previous files on failure, and clean orphaned temporary metadata during startup. Add tests for failed download, checksum mismatch, failed artifact rename, failed sidecar rename and replacement of an existing mod.

Source: `mojo/modding/modpacks/api/ModrinthApi.java`, `installSingleProject()`. Agent 4 did not modify the protected store installer or run artifact/metadata transaction tests.


## Checkpoint 73 — active game launch still loads Mojo native runtime libraries and requests `libGLMojo.so`

### Finding: legacy native names are on the production game-launch path

`VoidGameRunner.launchGame()` actively calls the `JREUtils` compatibility facade for environment setup and JVM argument parsing. Loading `JREUtils` triggers its static initializer, which executes `System.loadLibrary("mojort")` and `System.loadLibrary("mojoawt")`. These are therefore live native dependencies for the game launch path, not merely unused source-tree remnants. In the same active launch method, the JVM arguments include `-Dorg.lwjgl.opengl.libname=libGLMojo.so`, explicitly directing LWJGL to load the Mojo-named OpenGL library.

Some Java-side behavior behind `JREUtils` already delegates into VOID-owned `VoidRuntimeEnvironment`, but the facade still forces the legacy native libraries to load. Beyond that bridge, the active `VoidGameRunner` imports and uses the Mojo `Tools`, `Architecture`, `JVersionList`, `Instance`, `Logger`, `DownloadUtils`, `Renderers`/`RenderSpec`, `GameOptionsUtils`, `MCOptionUtils`, `OldVersionsUtils`, `LibraryPlugin`, `DateUtils`, `FileUtils`, `GpuUtils` and generated `R` surfaces. Some are upstream or compatibility contracts that must be classified individually, but the game-launch orchestration is not yet a self-contained VOID implementation. The GL loader property also remains a visible and functional Mojo identity/dependency at runtime.

### Required migration for Agent 1 / Agent 2

Split the Java compatibility facade from its native-loading responsibilities. Move the remaining required JNI exports into VOID-owned bridge classes and libraries, update `VoidGameRunner` to call the VOID bridge directly, and replace the `libGLMojo.so` contract with a VOID-owned library name/implementation only after GLFW/LWJGL loader wiring and packaged ELF dependencies are migrated together. Preserve JNI signatures or a temporary shim until all consumers are moved. Add APK ELF inspection and device tests proving no `libmojort.so`, `libmojoawt.so` or `libGLMojo.so` dependency remains on the normal game-launch path.

Sources: `game/launch/VoidGameRunner.java` (`launchGame()`), `mojo/utils/JREUtils.java` (static library initializer and facade methods), root `app_void/src/main/jni/CMakeLists.txt`, and the GLFW target output configuration. Agent 4 did not modify the protected launch/JNI/GLFW implementation and did not build or inspect the final APK ELF set.


## Checkpoint 74 — VOID JVM argument builder is wired through a Mojo-namespaced JavaRunner facade

### Finding: the builder/Cacio implementation is active, but the production launch boundary remains legacy

The active `VoidGameRunner.launchGame()` calls `git.artdeell.mojo.utils.jre.JavaRunner.startJvm()`. That class now delegates its JVM argument construction to `VoidJavaArgumentBuilder.build()` and its Java 8/17 Cacio setup to `VoidCacioArguments.append()`. Therefore these VOID-owned classes are on the production path; the earlier source-search conclusion that they were unused was incorrect and is superseded by this checkpoint.

The remaining integration concern is that the only production entry point is still the Mojo-namespaced `JavaRunner`, which also owns the native JNI declarations `nativeTransferArguments()` and `nativeLoadJVM()` and calls the legacy `JREUtils` bridge for `LD_LIBRARY_PATH`. The actual Java argument builder is VOID-owned, but the JVM startup/JNI orchestration has not yet migrated to a VOID-owned bridge. The active game launch also still requests `libGLMojo.so` (Checkpoint 73).

### Recommended correction for Agent 2

Preserve the now-active VOID builder/Cacio implementation and migrate the `JavaRunner` orchestration/native entry point into a VOID-owned runtime bridge in a coordinated Java/JNI batch. Keep compatibility shims only while existing JNI exports require them. Add end-to-end tests through `VoidGameRunner` that verify the builder and Cacio outputs reach `nativeLoadJVM()` unchanged, including Java 8/17 layouts, custom argument quoting, property overrides and renderer/native paths.

Sources: `runtime/VoidJavaArgumentBuilder.java`, `runtime/VoidCacioArguments.java`, `mojo/utils/jre/JavaRunner.java` (`getJavaArgs()`, `getCacioJavaArgs()`, `startJvm()`), and `game/launch/VoidGameRunner.java`. Agent 4 did not modify the protected JVM launch/JNI bridge or run end-to-end argument tests.


## Checkpoint 75 — active game launch silently drops rule-based JVM and game arguments

### Finding: Minecraft version JSON argument objects are ignored

`VoidGameRunner.getMoJsonJvmArgs()` and `getMoJsonClientArgs()` iterate the version metadata argument arrays but only append entries whose runtime type is `String`. Object entries (the Mojang schema form containing `rules` and `value`) are silently ignored; both methods still contain explicit TODO comments for the missing object handling. Modern Minecraft/loader metadata uses these rule-based entries for OS-specific JVM and game arguments. The active launcher therefore omits any argument represented by an object, even when its rules match Android/Linux, and it does not use the VOID-owned rule evaluator for argument resolution.

For legacy metadata, `getMoJsonClientArgs()` also falls back to `splitAndFilterEmpty(minecraftArguments)`, which splits only on literal spaces and does not honor quoted values or escaped whitespace. A custom/legacy argument string containing quoted paths or values with spaces can be tokenized incorrectly.

### Required correction for Agent 2

Use one shared, ordered argument resolver for both JVM and game argument arrays. Evaluate each object entry's rule list using the correct Mojang rule semantics, append its `value` only when allowed, and substitute variables after preserving token boundaries. Replace the legacy literal-space split with a quote/escape-aware tokenizer. Add fixtures from representative 1.12, 1.16, 1.20 and 1.21 metadata, including Linux/Android-relevant object rules, non-matching OS rules, multiple values and quoted paths. Assert exact ordered argument arrays and verify that `--accessToken`/other secret values are redacted from diagnostics.

Source: `game/launch/VoidGameRunner.java` (`getMoJsonJvmArgs()`, `getMoJsonClientArgs()`, `splitAndFilterEmpty()`). Agent 4 did not modify the protected launch argument builder or run version-fixture launch tests.


## Checkpoint 76 — inherited Forge/NeoForge JVM arguments are not merged from child metadata

### Finding: version inheritance merges selected fields and game arguments, but omits JVM arguments

The active launch path calls `Tools.getVersionInfo(versionId)` from `VoidGameRunner.launchGame()` for the merged version model, but `VoidGameRunner.getMoJsonJvmArgs(versionName)` separately calls `Tools.getVersionInfo(versionName, true)`, explicitly skipping inheritance. It then reads only the selected child JSON's `arguments.jvm` array. Parent JVM arguments are therefore omitted entirely for inherited Forge/NeoForge/custom versions; if the child has no `arguments.jvm`, the method returns an empty list even when the parent defines required JVM arguments. Independently, the normal `Tools.getVersionInfo()` merge never merges `customVer.arguments.jvm` into the parent model. If the parent has no `arguments.game` but the child does, the current game-argument merge condition (`parent.game != null && child.game != null`) also skips the merge and the child's game arguments are lost.

This affects modded version metadata that adds JVM arguments or introduces modern argument arrays while inheriting from a parent version. The subsequent `VoidGameRunner.getMoJsonJvmArgs()` / `getMoJsonClientArgs()` can only process what survived the inheritance merge, so those child options never reach the JVM/game process.

### Required correction for Agent 2

Implement a schema-aware merge for both `arguments.jvm` and `arguments.game`, preserving the parent's ordered arguments and applying child overrides according to the version metadata contract. Handle the case where either side is null, and preserve rule-object entries rather than treating only string arguments as mergeable. Add fixtures for parent-only, child-only, both-present, legacy `minecraftArguments`, and Forge/NeoForge child JVM flags; assert exact final argument order after inheritance and substitution.

Sources: `mojo/Tools.java` (`getVersionInfo()`, `insertSafety()`), and `game/launch/VoidGameRunner.java` (`launchGame()`, `getMoJsonJvmArgs()`, `getMoJsonClientArgs()`). Agent 4 did not modify the protected version metadata merger or run inherited-version argument fixtures.


## Checkpoint 77 — inherited version merge drops child `javaVersion` overrides

### Finding: runtime selection can use the parent's Java requirement instead of the selected modded version's requirement

`Tools.getVersionInfo()` merges a child version into its parent by copying a fixed list of fields with `insertSafety()`. That list includes `assetIndex`, `assets`, `id`, `mainClass`, `minecraftArguments`, `releaseTime`, `time`, `type`, `environment` and `disableRendererChecks`, but omits `javaVersion`. The resulting merged `JVersionList.Version` is then passed to `VoidGameRunner.launchGame()`, which derives `requiredJavaVersion` from `versionInfo.javaVersion.majorVersion` and calls `pickRuntime()`.

If a child Forge/NeoForge/custom version declares a Java major requirement different from its parent, the child value is discarded and runtime selection uses the parent requirement (or the default Java 8 when the parent has no value). The launcher can therefore select a runtime too old for the selected child version or unnecessarily select a newer one.

### Required correction for Agent 2

Include `javaVersion` in the version inheritance merge with explicit child-over-parent precedence, and define behavior when the child omits or supplies an invalid Java requirement. Add fixtures where a child changes Java major version relative to its parent and assert `VoidGameRunner` selects a compatible runtime. Include Java 8/17/21 inheritance cases.

Sources: `mojo/Tools.java` (`getVersionInfo()`, `insertSafety()`), and `game/launch/VoidGameRunner.java` (`launchGame()`, `pickRuntime()`). Agent 4 did not modify the protected metadata merger or runtime-selection path and did not run inherited Java-version tests.


## Checkpoint 78 — launcher version metadata merger resolves only one inheritance level

### Finding: multi-level `inheritsFrom` chains are not fully merged for the active launch model

`Tools.getVersionInfo(versionName, false)` reads the selected version JSON, then—if `inheritsFrom` is present—reads the immediate parent JSON directly with `GLOBAL_GSON.fromJson()`. It copies a fixed set of child fields into that one parent object and returns it. It does not recursively call `getVersionInfo()` for the parent when the parent itself has `inheritsFrom`.

The downloader independently recurses through inheritance when assembling libraries/assets, but the `JVersionList.Version` object used later by `VoidGameRunner` is only merged one level deep. For a valid chain `child -> parent -> grandparent`, fields and arguments defined only by the grandparent can remain absent from the final launch metadata. This can produce mismatched classpath versus launch arguments/assets and select an incorrect runtime requirement.

### Required correction for Agent 2

Use one shared recursive metadata resolver for both download preparation and game launch. Track visited IDs and enforce a maximum inheritance depth (see Checkpoint 55), merge each parent from oldest ancestor to selected child with explicit field/argument precedence, and return a fully resolved immutable metadata model. Add two-level and three-level inheritance fixtures with fields/arguments split across each level and assert the downloader and launcher consume the same resolved result.

Source: `mojo/Tools.java`, `getVersionInfo()` (immediate-parent JSON read and return). Agent 4 did not modify the protected metadata merger or run multi-level inheritance tests.


## Checkpoint 79 — child game-argument overrides are ignored and duplicate terminal flags can crash metadata merge

### Finding: `Tools.getVersionInfo()` detects duplicate option names but does not replace parent values

Inside the `arguments.game` inheritance merge, when a child string argument begins with `--` and the parent list already contains the same key, the code reads the child's next array element into `perCustomArg` and increments `nskip` when it looks like a value. It never removes the parent's existing key/value pair or appends the child's replacement value. The parent's value therefore wins even when the child version explicitly overrides it. If the duplicate option is the final array element (a valueless flag), the code still reads `customVer.arguments.game[i + 1]` without checking bounds and can throw `ArrayIndexOutOfBoundsException`.

This is separate from the missing JVM argument merge in Checkpoint 76: even for game arguments that are merged, the override behavior is incomplete and can fail on a terminal flag.

### Required correction for Agent 2

Implement argument merging as token-aware key/value operations that understand both valueless flags and options with values, preserve rule-object entries, replace parent values when the child overrides a key, and never index beyond the array. Add fixtures for duplicate valued options, duplicate valueless flags at the end, repeated options, child-only options, and rule-object options. Assert exact final argument arrays.

Source: `mojo/Tools.java`, `getVersionInfo()` game argument merge loop (`arguments.game`). Agent 4 did not modify the protected metadata merger or run override-merge tests.


## Checkpoint 80 — authentication endpoint ping failure silently converts the selected account to offline identity

### Finding: a temporary auth-service/network failure changes the account used for launch

At the start of `VoidGameRunner.launchGame()`, the selected `Account` is passed to `performAuthPing()`. If the account type has an `injectorUrl` and `DownloadUtils.pingInjectorUrl()` returns false, `launchGame()` replaces the account object with `account.toLocal()` and continues launching. The ping itself is strict and short: `VoidHttpDownloader.pingInjectorUrl()` sends `HEAD` to `/`, uses a 2-second connect timeout and 500-millisecond read timeout, and returns true only for HTTP 200 plus an `x-authlib-injector-api-location` response header. A provider that does not implement HEAD identically to GET, omits that header on HEAD, responds with another successful status, or is briefly slow can be treated as unavailable. This changes the effective Minecraft identity to an offline/local profile (including its offline UUID/token semantics) rather than preserving the authenticated account. A transient network outage, DNS issue, endpoint maintenance window or false-negative ping can therefore launch the wrong player identity and make local-world inventory/player data appear missing under the new UUID. The toast warns that the auth service did not respond, but the identity switch is still automatic.

### Recommended correction for Agent 2

Do not silently mutate the selected account during launch preflight. Treat the ping as a diagnostic, not proof that the authentication provider is unavailable. If authentication is required and the endpoint cannot be reached, stop launch with a retry/cancel choice; if offline fallback is supported, require explicit user confirmation and clearly label the resulting offline identity before launching. Add tests for transient ping failure, HTTP timeout, provider outage, explicit offline choice and preservation of the selected account object/preferences.

Sources: `game/launch/VoidGameRunner.java` (`launchGame()`, `performAuthPing()`) and `auth/accounts/Account.java` (`toLocal()`). Agent 4 did not modify the protected launch/auth path or run account-identity fallback tests.


## Checkpoint 81 — unvalidated account profile ID is embedded in a filesystem path

### Finding: a provider-supplied `profileId` can escape the skin-cache directory

`VoidAccountRepository.skinFaceFile()` builds the skin-cache destination as `new File(cacheDirectory, "skin-face-" + account.profileId + "-" + account.authType.name() + ".webp")`. `Account.profileId` is populated from authentication-provider profile data and deserialized from account JSON. The repository normalizes only null values; it does not validate the identifier's character set or enforce canonical containment for the resulting skin file. `Account.updateSkinFace()` then opens that path with `new FileOutputStream(skinFile)`.

A malformed or malicious profile ID containing enough `../` segments can therefore make the skin-cache path resolve outside `cacheDirectory`, allowing the skin refresh to overwrite another file within the app's filesystem permissions. The `isOwnedAccountFile()` check protects the account JSON file itself but does not protect this derived cache path.

### Required correction for Agent 2

Do not use raw provider identifiers as path components. Validate profile IDs against the exact provider UUID/ID grammar, and derive cache filenames from a safe digest or encoded identifier. Resolve the final skin file canonically and require it to remain a strict child of the canonical cache directory before reading or writing. Add tests for `../`, repeated traversal segments, absolute paths, backslashes, NUL/control characters, long IDs and valid UUIDs.

Sources: `auth/accounts/VoidAccountRepository.java` (`skinFaceFile()`, `normalize()`), and `auth/accounts/Account.java` (`updateSkinFace()`, `getSkinFace()`). Agent 4 did not modify the protected account repository or run malicious-profile-ID tests.


## Checkpoint 82 — full Minecraft classpath is serialized through a cross-process Activity Intent

### Finding: large modpacks can exceed Android's Binder transaction budget at game handoff

`VoidContextAwareDoneListener.createGameStartIntent()` places the entire `File[] classpath` into an Intent extra with `putExtra(INTENT_LAUNCH_CLASSPATH, classpath)`. The manifest runs `VoidGameActivity` in the separate `:game` process, while the downloader/launcher runs in `:launcher`. Starting the Activity therefore serializes the full classpath across Binder. A large modpack with many library/native paths can produce a large Intent payload and hit Android's Binder transaction-size limit, causing `TransactionTooLargeException` or a failed Activity launch even though all downloads completed successfully. The same Intent is also stored in the game-start notification PendingIntent.

### Recommended correction for Agent 2

Persist the resolved classpath to a bounded, versioned manifest in app-private shared storage (or use a content provider/file descriptor) and pass only a small opaque launch-session ID to `VoidGameActivity`. Validate the manifest's paths and generation before use, and delete it after launch/timeout. Add integration tests with synthetic classpaths at realistic and worst-case modpack sizes, including notification-based handoff after the launcher process has died.

Sources: `ui/launcher/VoidContextAwareDoneListener.java` (`createGameStartIntent()` / `executeWithActivity()` / `executeWithApplication()`) and `AndroidManifest.xml` (`VoidGameActivity` process `:game`). Agent 4 did not modify the protected launcher handoff or run large-classpath Binder tests.


## Checkpoint 83 — game handoff does not bind the downloaded classpath to the instance that was selected

### Finding: `VoidGameActivity` reloads the global selected instance instead of receiving the source instance identity

`VoidLauncherActivity` starts `VoidMinecraftDownloader` for the currently selected `Instance`, but constructs `VoidContextAwareDoneListener` with only the normalized version ID. `VoidContextAwareDoneListener.createGameStartIntent()` passes the version ID and downloaded `File[] classpath`, but does not pass the instance directory/identity or a launch-session ID. In the separate `:game` process, `VoidGameActivity.onCreate()` independently calls `VoidInstanceRepository.loadSelectedInstanceModel()` and `VoidAccountRepository.getCurrent()`, using whichever instance and account are selected at that later time.

If the selected instance changes while a download is running (for example through multi-window, an activity recreation or another launcher entry point), the game Activity can load a different instance from the one whose version/libraries produced the classpath. This can launch the wrong game directory with an incompatible classpath or write runtime state into the wrong instance.

### Required correction for Agent 2

Create an immutable launch-session descriptor at download start containing the canonical instance ID/directory, version ID, runtime selection and resolved classpath manifest. Pass only its opaque session ID to the game process, then load and validate that exact instance rather than consulting the mutable global selected-instance preference. Reject stale/missing sessions and verify that every classpath path belongs to the expected libraries/natives roots. Add tests that switch selected instances during download and launch, including process recreation and notification-based handoff.

Sources: `ui/launcher/VoidLauncherActivity.java` (selected-instance download setup), `ui/launcher/VoidContextAwareDoneListener.java` (`createGameStartIntent()`), and `game/ui/VoidGameActivity.java` (`loadSelectedInstanceModel()`). Agent 4 did not modify the protected launch handoff or run concurrent instance-switch tests.


## Checkpoint 84 — JVM property override detection uses an unsafe string-prefix comparison

### Finding: unrelated user properties can suppress required VOID defaults

The active `VoidJavaArgumentBuilder.build()` derives a property prefix from each default argument (everything before the first `=`), then treats any user argument for which `userArgument.startsWith(propertyPrefix)` as an override. It does not require the exact property key boundary. For example, a user argument `-Djava.home.extra=/tmp` starts with `-Djava.home` and suppresses the required `-Djava.home=<runtimeHome>` default even though it defines a different property. A malformed bare argument such as `-Djava.home` also suppresses the valid default. The same prefix collision applies to other defaults such as `user.language`, `user.country`, `jna.boot.library.path` and LWJGL properties.

This is active because `JavaRunner.getJavaArgs()` calls `VoidJavaArgumentBuilder.build()` for every JVM launch. Existing tests cover an exact `-Duser.language=fr` override but not prefix collisions or malformed bare properties.

### Required correction for Agent 2

Parse JVM `-D` arguments into an exact property key and value. Treat a default as overridden only when the property key is exactly equal, regardless of whether the user supplied `-Dkey=value` or `-Dkey` (the latter should be validated/rejected if unsupported). Add tests for exact overrides, similarly prefixed keys, empty values, missing `=`, repeated property definitions and properties containing dots.

Sources: `runtime/VoidJavaArgumentBuilder.java` (`build()` default override loop), `mojo/utils/jre/JavaRunner.java` (`getJavaArgs()`), and `runtime/VoidJavaArgumentBuilderTest.java`. Agent 4 did not modify the Agent 2-owned argument builder or run property-prefix regression tests.


## Checkpoint 85 — missing Cacio assets do not stop JVM startup before AWT setup is omitted

### Finding: `VoidCacioArguments.append()` reports missing Java 17 agent as `false`, but `JavaRunner` continues to load Minecraft

`JavaRunner.startJvm()` calls `getCacioJavaArgs(runtimeArgs, runtime.javaVersion == 8)`. For Java 17+, `VoidCacioArguments.append()` returns `false` immediately when `createJava17Agent()` cannot find a JAR in the Cacio directory. `JavaRunner` treats that return only as the `hasJavaAgent` flag and continues constructing the classpath, transferring arguments and calling `nativeLoadJVM()`. It does not distinguish “Java agent not needed” from “required Cacio AWT agent missing”. For Java 8, `createJava8Classpath()` similarly appends `-Xbootclasspath/p` even if no Cacio JAR was found, rather than failing explicitly.

If packaged Cacio extraction is missing/corrupt (the silent asset failure path in Checkpoint 62), Minecraft starts without its required AWT compatibility classes/agent and fails later with a less actionable runtime error. The Java 17 path can also omit the Cacio system properties and module exports because it returns before adding them.

### Required correction for Agent 2

Make Cacio preparation return a typed result distinguishing Java 8 boot-classpath success, Java 17 agent success and missing/invalid assets. Require the appropriate Cacio artifacts for the selected runtime before invoking `nativeLoadJVM()`, and surface a clear repair/re-extract action if absent. Add tests for empty directory, missing Java 17 fat JAR, missing either Java 8 JAR, unreadable files and valid artifacts for both runtime families.

Sources: `runtime/VoidCacioArguments.java` (`append()`, `createJava8Classpath()`, `createJava17Agent()`) and `mojo/utils/jre/JavaRunner.java` (`startJvm()`). Agent 4 did not modify the protected JVM/Cacio startup implementation or run missing-asset launch tests.


## Checkpoint 86 — native JVM exit callback is uninitialized and launch setup leaks abort-wait state on failure

### Finding A: `nativeSetupExit()` has no Java call site before `nativeLoadJVM()`

`abort_wait.c`'s `callExit()` dereferences `vm_exit_data.vm`, `exit_class`, `exit_method` and `context`. Those globals are populated only by `JavaRunner.nativeSetupExit()`. Repository source search found the native method declaration and JNI implementation, but no production Java call site; `JavaRunner.startJvm()` calls `nativeLoadJVM()` without first calling `nativeSetupExit()`. `nativeLoadJVM()` can therefore create the abort-wait thread and install the JVM `exit`/`abort` callbacks while the exit callback context remains null. The existing zero-count `FUTEX_WAKE` defect in Checkpoint 13 currently prevents the waiter from reaching `callExit()`; correcting that futex argument alone would expose the null-context crash unless initialization is fixed too.

**Required correction:** initialize the exit callback context deterministically before the JVM can invoke `exit`/`abort`, preferably by passing the Activity/application context into the native launch call and setting global references after VM creation but before `executeMain()`. Fail safely if any JNI class/method/global reference cannot be created. Add a test that calls `System.exit()` from the launched main class and verifies the expected exit UI path.

### Finding B: main-class UTF string copy reads one byte beyond the JNI string

In `nativeLoadJVM()`, `mainClassLen` is assigned `strlen(mainClassNameBuf) + 1`, then `strncpy(mainClassName, mainClassNameBuf, mainClassLen + 1)` copies one byte more than the source buffer's NUL-terminated length. The destination VLA is also sized `mainClassLen + 1`, masking the over-read rather than preventing it. Copy exactly `mainClassLen` bytes (including the terminator) or use a bounded duplicate helper, and test short/long class names under ASan where available.

### Finding C: abort waiter thread and process signal handlers are not rolled back on early JVM initialization failure

`nativeLoadJVM()` calls `setup_abort_wait()` and `prepareSignalHandlers()` before `initializeJavaVM()`. If VM loading/creation fails, it returns `JNI_FALSE` without terminating/joining the abort-wait thread or restoring the process's prior signal handlers. `setup_abort_wait()` also discards the `pthread_t`, so the caller cannot join or inspect the thread. Repeated launch retries in the same `:game` process can accumulate waiters and leave altered signal dispositions behind.

**Required correction:** make abort-wait setup return a managed handle/state object, provide an explicit shutdown/wake-and-join path for all initialization failures, and preserve/restore original signal actions when the JVM never takes ownership. Add fault-injection tests for `dlopen`, `JNI_CreateJavaVM` and class-loader-hook failures, verifying no thread leak and restoration of signal handlers.

Sources: `jre_launcher/jre_launcher.c` (`nativeLoadJVM()`, `prepareSignalHandlers()`), `jre_launcher/abort_wait.c` (`callExit()`, `setup_abort_wait()`, `nativeSetupExit()`), and `mojo/utils/jre/JavaRunner.java` (`startJvm()`). Agent 4 did not modify the protected native JVM launcher or run JNI/device fault-injection tests.


## Checkpoint 87 — abort-wait thread creation and futex wait results are unchecked

### Finding: VM exit handling can hang or invoke the exit callback on an unrelated wake

`abort_wait.c::setup_abort_wait()` ignores the return value from `pthread_create()` and discards the thread handle. If thread creation fails, the VM's `exit`/`abort` callback still enters `abort_call()`, which spins forever waiting for a waiter that does not exist. The waiter itself calls `syscall(SYS_futex, ..., FUTEX_WAIT, 1, NULL)` exactly once and unconditionally calls `callExit()` when the syscall returns. Linux futex waits can return because of `EINTR`, `EAGAIN` or a spurious wake; those cases do not prove that the abort state changed. The waiter should re-check the atomic state and continue waiting rather than dispatching the exit UI prematurely.

This compounds Checkpoint 13's zero-count `FUTEX_WAKE` argument and Checkpoint 86's missing lifecycle cleanup. Fixing only the wake count is insufficient unless thread creation, wait-loop semantics and shutdown are handled together.

### Required correction for Agent 2

Check `pthread_create()` and propagate failure before allowing the JVM to start. Retain the thread handle and manage its lifecycle. Implement a futex loop around an atomic state value, retrying `EINTR` and validating the state after `EAGAIN`/wake; check syscall return codes and use a positive wake count. Add native tests for thread-creation failure, interrupted waits, spurious wake, normal abort and repeated launch/cleanup.

Source: `jre_launcher/abort_wait.c` (`abort_wait()`, `setup_abort_wait()`, `abort_call()`). Agent 4 did not modify the protected native abort handler or run futex/thread fault-injection tests.


## Checkpoint 88 — JVM path JNI string and argument buffer leak on runtime load failure

### Finding: `initializeJavaVM()` does not release `vmpath` UTF chars, and its early `dlopen`/`dlsym` failure bypasses cleanup

`initializeJavaVM()` obtains `jvm_path` with `GetStringUTFChars(env, vmpath, NULL)` and never calls `ReleaseStringUTFChars()` on any path. On the `loadJavaVM()` failure branch, it throws and returns immediately without freeing the `vmargs` heap string array or closing `java_vm->handle` when `dlopen()` succeeded but `dlsym(JNI_CreateJavaVM)` failed. The later `fail:` and `JNI_CreateJavaVM` error paths free `vmargs` and close the handle, but still leak the JNI UTF string. Because `nativeLoadJVM()` has already called `setup_abort_wait()` before entering this function, these leaks compound the thread/signal cleanup gaps in Checkpoints 86–87 when the runtime cannot be loaded.

### Required correction for Agent 2

Use a single cleanup path with explicit ownership flags for the JNI UTF string, heap argument array and DSO handle. Check `GetStringUTFChars()` for null, release it exactly once after `dlopen()` has consumed the path, free `vmargs` on every exit path, and `dlclose()` any successfully opened handle when symbol resolution fails. Add fault-injection tests for `GetStringUTFChars` failure, `dlopen` failure, `dlsym` failure, invalid argument arrays and `JNI_CreateJavaVM` failure; assert no retained handle/buffer/thread remains.

Source: `jre_launcher/jre_launcher.c`, `initializeJavaVM()` and `loadJavaVM()`. Agent 4 did not modify the protected native JVM loader or run JNI allocation/DSO failure tests.


## Checkpoint 89 — unbounded JVM argument and main-class VLAs can exhaust the native thread stack

### Finding: JavaVM option count and class-name length directly control stack allocations

`initializeJavaVM()` computes `javaVmArgsCount = vmargs->length + 2` and allocates `JavaVMOption javaVmOptions[javaVmArgsCount]` as a variable-length stack array. The argument count originates from user/instance JVM arguments and is not bounded by the native loader. A sufficiently large argument list can therefore exhaust the native thread stack before `JNI_CreateJavaVM()` is called. `executeMain()` similarly allocates `char mainClassSlashed[classNameLen]` from the metadata-provided main class name, and `nativeLoadJVM()` allocates another VLA based on that string length. The instance/version metadata readers have file-size limits, but those limits are far larger than a safe native stack allocation and do not bound the number of JVM tokens tightly enough.

### Required correction for Agent 2

Enforce explicit maximum JVM argument count, per-argument length and total encoded argument bytes before crossing JNI. Allocate `JavaVMOption` and class-name buffers on the heap with checked arithmetic and allocation failures reported as `VMLoadException`; reject oversized main class names before allocation. Add tests for boundary values and adversarially large argument arrays, verifying clean errors rather than native stack exhaustion.

Sources: `jre_launcher/jre_launcher.c` (`initializeJavaVM()`, `nativeLoadJVM()`, `executeMain()`) and `utils.c` (`hstr_from_jni()`). Agent 4 did not modify the protected native JVM loader or run native stack-boundary tests.


## Checkpoint 90 — game working-directory change result is ignored

### Finding: launch continues even if `chdir()` fails

`VoidGameRunner.launchGame()` calls `JREUtils.chdir(instance.getGameDirectory().getAbsolutePath())` and ignores its integer return value. The JNI implementation returns the native `chdir()` result, where `-1` indicates failure. If the instance directory was removed, became inaccessible or could not be entered, the JVM still launches with the previous process working directory. Relative paths used by Minecraft, loaders, mods and configuration code can then resolve against the wrong directory, producing missing files or writing state to an unintended location.

### Recommended correction for Agent 2

Check the return value and abort launch with a typed, user-visible error if `chdir()` fails. Prefer validating the canonical game directory before changing it and log the failing path without exposing unrelated user data. Add tests for valid directory, missing directory, non-directory path and permission failure.

Sources: `game/launch/VoidGameRunner.java` (`launchGame()`) and `jni/utils.c` (`Java_git_artdeell_mojo_utils_JREUtils_chdir()`). Agent 4 did not modify the protected launch path or run working-directory failure tests.


## Checkpoint 91 — game surface startup persists fullscreen and resolution overrides into `options.txt`

### Finding: `VoidGameView.realStart()` rewrites display preferences on every surface start

When the render surface becomes available, `VoidGameView.realStart()` unconditionally calls `MCOptionUtils.set("fullscreen", "off")`, writes `overrideWidth` and `overrideHeight` from the current view dimensions, and immediately calls `MCOptionUtils.save()`. These are persistent changes to the user's Minecraft options, not just in-memory surface configuration. A user who had fullscreen enabled or custom window dimensions has those settings overwritten each time the game surface starts. This conflicts with the project requirement to preserve Minecraft settings and keep launcher-side performance/compatibility changes from rewriting user configuration.

### Recommended correction for Agent 3

Keep the embedded surface's runtime dimensions in the VOID surface/render bridge and avoid persisting launcher-required fullscreen/resolution overrides into the user's `options.txt`. If Minecraft requires temporary option values, snapshot the original values and restore them after launch/exit, or use a session-only configuration path. Add before/after `options.txt` tests proving fullscreen, overrideWidth and overrideHeight are unchanged across normal launch, surface recreation and Activity restart.

Source: `game/ui/VoidGameView.java`, `realStart()` and `refreshSize()`. Agent 4 did not modify Agent 3's protected game-view implementation or run options persistence tests.


## Checkpoint 92 — surface-ready worker waits once and can dereference a null listener after a spurious wake

### Finding: `VoidGameView.realStart()` does not loop on its wait condition or cancel the worker on detach

`VoidGameView.realStart()` starts a new thread that synchronizes on `mSurfaceReadyListenerLock`, calls `wait()` once when `mSurfaceReadyListener == null`, then unconditionally invokes `mSurfaceReadyListener.isReady()`. Java monitor waits may return spuriously, and the wait has no cancellation/timeout path. However, current `VoidGameActivity` ordering sets the listener during `initLayout()` before `onServiceConnected()` calls `launcherGLView.start()`, so the null-listener wait is not expected on the normal startup path. This is a latent lifecycle robustness issue if surface startup is reordered, the listener is cleared in a future change, or another caller starts the view without first attaching a listener.

### Recommended correction for Agent 3

Use a `while (mSurfaceReadyListener == null && !isCancelled)` condition under the lock, and provide an explicit cancellation/notification path from `onDetachedFromWindow()` / Activity teardown. Re-check the listener after waking, handle interruption, and avoid invoking callbacks after the owning Activity is destroyed. Add tests for the current listener-before-start ordering plus listener-after-wait, spurious wake, interruption, detach-before-listener and repeated surface recreation. Keep this classified as a latent robustness concern unless a normal-path caller can reproduce the null-listener wait.

Source: `game/ui/VoidGameView.java` (`realStart()`, `setSurfaceReadyListener()`, `onDetachedFromWindow()`). Agent 4 did not modify Agent 3's protected game-view lifecycle or run surface race tests.


## Checkpoint 93 — `VoidGameActivity.onCreate()` does not handle checked asset extraction failure

### Finding: `extractDefaultSettings()` declares `IOException`, but the Activity calls it without catch or declaration

The current `VoidGameActivity.onCreate()` calls `VoidAssetManager.extractDefaultSettings(this, instance.getGameDirectory())` directly. The current VOID method signature explicitly declares `throws IOException`. `Activity.onCreate()` cannot add that checked exception to its override signature, and the call site has no surrounding catch. This is a Java compile-time error (`unreported exception IOException; must be caught or declared to be thrown`) independent of the other `VoidGameActivity` typo recorded in Checkpoint 8.

### Required correction for Agent 2

Handle the extraction failure at the Activity boundary: catch `IOException`, report a recoverable initialization error, and stop game startup rather than continuing with missing settings. Add a compile check and a test for unwritable/missing game-directory extraction.

Sources: `game/ui/VoidGameActivity.java` (`onCreate()`, direct call) and `assets/VoidAssetManager.java` (`extractDefaultSettings()` signature). Agent 4 did not modify the protected Activity/bootstrap path or run Android compilation.


## Checkpoint 95 — `unpack200` subprocess can block indefinitely on an unread output pipe

### Finding: runtime installation waits forever without draining or timing out the pack converter process

`VoidRuntimeManager.unpack200()` starts the `unpack200` helper with `redirectErrorStream(true)`, then calls `waitFor()` without consuming the merged stdout/stderr stream and without a timeout. If the helper emits enough output to fill the OS pipe, it blocks waiting for the parent to read while the parent blocks in `waitFor()`. A stuck or malformed `.pack` input can also keep the installer waiting indefinitely. This prevents runtime installation from reaching its transaction cleanup/progress completion path.

### Required correction for Agent 2

Drain the process output asynchronously (or redirect it to a bounded temporary log file), enforce a finite timeout, and destroy/forcibly destroy the process on timeout or interruption. Check the exit code and preserve a bounded diagnostic excerpt without dumping untrusted output to Logcat. Add tests with a helper that writes beyond pipe capacity, sleeps indefinitely, exits nonzero and processes a valid `.pack` fixture.

Source: `runtime/VoidRuntimeManager.java`, `unpack200()` (`ProcessBuilder`, `redirectErrorStream(true)`, `waitFor()`). Agent 4 did not modify the protected runtime installer or run subprocess timeout tests.


## Checkpoint 96 — Android package identity and generated resource namespace remain Mojo-branded

### Finding: the installed application identity and generated `R` namespace are still legacy

The current `app_void/build.gradle` declares `namespace 'git.artdeell.mojo'` and `applicationId 'git.artdeell.mjlaunch'`; the debug build adds `.debug`. The project source has moved many classes into `git.artdeell.voidlauncher`, but Android-generated resources and the installed package identity remain Mojo/MJ-branded. The Gradle group is also still `git.artdeell`. This is a concrete remaining identity boundary, not merely a string in a comment.

Changing `namespace` affects generated `R`/`BuildConfig` package references and relative manifest component resolution. Changing `applicationId` affects install/update identity, app-private storage, permissions and the ability to update existing 1.3.x installations. The existing debug signing key/update compatibility must also be preserved as part of any migration.

### Required correction for Agent 2 / release owner

Treat namespace migration and application-ID migration as separate, versioned operations. Migrate generated-resource references and manifest component names to the VOID namespace first while preserving the installed application ID for update compatibility. Only change the application ID with an explicit data/account/runtime migration plan and a release strategy that avoids silently presenting the new package as an in-place update. Add CI checks that fail if generated package identity or active Java/native symbols regress to Mojo identifiers outside documented compatibility shims.

Source: `app_void/build.gradle` (`android.namespace`, `defaultConfig.applicationId`, `applicationIdSuffix`, `group_id`). Agent 4 did not modify Gradle package identity or signing configuration.


## Checkpoint 97 — automatic runtime selection ignores the runtime's recorded CPU architecture

### Finding: `getNearestJreName()` selects only by Java major version

`VoidRuntimeManager.readFromDirectory()` records the runtime's `OS_ARCH` in `VoidRuntimeDescriptor.arch`, but `getNearestJreName()` filters only on `javaVersion` and chooses the lowest Java major at or above the target. `VoidGameRunner.pickRuntime()` then checks only the selected descriptor's Java major; it does not compare `arch` with the device's supported ABI. `resolveSelectedRuntime()` likewise accepts a runtime when release metadata exists, without an architecture compatibility check. The user can therefore have a valid but incompatible imported runtime selected automatically or retained as a profile override.

`VoidJavaVmLocator.findVmPath()` searches a generic `lib/server/libjvm.so` path before architecture-specific paths and does not inspect the ELF machine type. If a runtime from another ABI has the generic layout, it is returned and handed to `dlopen()`, which will fail later with an opaque load error.

### Required correction for Agent 2

Filter automatic and profile-selected runtimes by a normalized architecture compatibility policy derived from `VoidArchitecture`/`Build.SUPPORTED_ABIS`. Validate the actual `libjvm.so` ELF class/machine against the device ABI before accepting a runtime, and report incompatible imports clearly rather than silently selecting them. Add fixtures for aarch64, arm, x86_64 and x86 runtimes on each supported device ABI, including universal/generic layouts and mismatched ELF headers.

Sources: `runtime/VoidRuntimeManager.java` (`getNearestJreName()`, `resolveSelectedRuntime()`, `readFromDirectory()`), `runtime/VoidRuntimeDescriptor.java` (`arch`), `runtime/VoidJavaVmLocator.java` (`findVmPath()`), and `VoidArchitecture.java`. Agent 4 did not modify the protected runtime-selection path or run cross-ABI runtime selection tests.


## Checkpoint 98 — bundled single-file assets are copied directly to final paths and partial files are never repaired

### Finding: `overwrite=false` treats any existing destination as a complete asset

`VoidAssetFiles.copy()` returns immediately whenever `overwrite` is false and `destination.exists()` is true. Otherwise it calls `VoidFileIO.write(InputStream, File)`, which opens the final destination directly with `FileOutputStream` and streams bytes into it; it does not use a temporary sibling, atomic rename or checksum. `VoidAssetManager.unpackSingleFiles()` uses this path for `default.json`, `launcher_profiles.json` and `resolv.conf` with `overwrite=false`, and `extractDefaultSettings()` uses it for the default `options.txt` template. If Android kills the process or storage fails during the copy, a truncated destination remains. On the next launch, `copy()` sees that the file exists and skips it permanently, so the corrupted asset is not repaired.

The versioned component path has a related availability issue: `unpackComponent()` deletes the previous component directory before copying the new version directly into its final location. The version marker is written last, so the next launch detects an incomplete extraction and retries, but the last known-good component has already been destroyed.

### Required correction for Agent 2

For non-user-owned bundled assets, copy to a unique temporary sibling, flush/fsync, validate the expected length or digest, then atomically publish. For versioned component directories, extract into a staging directory and swap with a backup only after all files and the version marker are complete. Keep `options.txt` non-overwrite semantics for user data, but validate an existing file before treating it as complete and never replace a user-edited valid file. Add interruption/fault-injection tests that terminate during copy and verify next-launch recovery plus preservation of the previous component version.

Sources: `io/VoidAssetFiles.java` (`copy()`), `io/VoidFileIO.java` (`write(InputStream, File)`), and `assets/VoidAssetManager.java` (`unpackSingleFiles()`, `unpackComponent()`, `extractDefaultSettings()`). Agent 4 did not modify the protected asset extraction implementation or run interrupted-copy tests.


## Checkpoint 99 — bundled internal runtime installation is asynchronous but not part of the launch readiness gate

### Finding: the launcher can attempt a game launch before the internal JRE update finishes

`VoidApplication.onCreate()` calls `VoidAssetManager.unpackRuntime(getAssets())`. That method starts the actual runtime extraction/update on `VoidApplication.sExecutorService` and returns immediately. Unlike component/single-file extraction, it does not register a `ProgressLayout` task or expose a completion/failure state to `VoidLauncherActivity`. The launcher can therefore become interactive and allow game launch while the `Internal` runtime is still being installed or replaced. `VoidGameRunner.pickRuntime()` may inspect the runtime directory before the new runtime has been published, choose a different installed runtime, or fail to find a compatible runtime. A failed background extraction is only logged and does not block or clearly report the missing runtime.

### Required correction for Agent 2

Represent internal runtime preparation as an explicit startup task with a completion future/state. Include it in the same launch readiness gate as required assets, and surface a retryable error if extraction fails. Ensure the runtime transaction publishes atomically before runtime selection reads the directory. Add tests for launch requested during install, install failure, app process recreation and an existing compatible user runtime when the internal runtime is absent.

Sources: `VoidApplication.onCreate()` and `assets/VoidAssetManager.java` (`unpackRuntime()`, asynchronous executor submission), `runtime/VoidRuntimeManager.java` (`installRuntimeNamedBinpack()`), and `game/launch/VoidGameRunner.java` (`pickRuntime()`). Agent 4 did not modify the protected application/runtime bootstrap or run launch-during-install tests.


## Checkpoint 100 — every Android process schedules the same internal runtime install

### Finding: `VoidApplication.onCreate()` has no process guard around runtime installation

`VoidApplication.onCreate()` unconditionally calls `VoidAssetManager.unpackRuntime(getAssets())`. The manifest runs the launcher and game Activity in separate Android processes (`:launcher` and `:game`), and the installer process is also isolated. Android creates a separate `Application` instance in each process, so each process executes this call and can independently schedule the asynchronous `Internal` runtime install. The install path uses `static synchronized` methods in `VoidRuntimeManager`, but Java static monitors are process-local and do not serialize these installers across processes. Two processes can therefore inspect the same installed version, create separate staging directories and race to rename the same `Internal` runtime destination/backup.

This also means the asynchronous readiness race in Checkpoint 99 is not limited to a single launcher process: the `:game` process can independently schedule a runtime replacement while the launcher is selecting or using a runtime.

### Required correction for Agent 2

Run runtime installation from exactly one designated process (normally `:launcher`) using an explicit process-name check, and expose its completion state to other processes through a durable marker/IPC mechanism. Also add an interprocess file lock around the runtime install transaction as defense in depth, since future runtime update entry points may run from other processes. Add multi-process tests that start two installers concurrently and assert one serialized transaction, no orphaned backups and a valid final runtime.

Sources: `VoidApplication.onCreate()` (unconditional `VoidAssetManager.unpackRuntime()` call), `AndroidManifest.xml` (`:game` and installer process declarations), `assets/VoidAssetManager.java` (`unpackRuntime()` executor submission), and `runtime/VoidRuntimeManager.java` (`installRuntimeNamedBinpack()`, process-local `synchronized`). Agent 4 did not modify the protected application/runtime bootstrap or run multi-process install tests.


## Checkpoint 101 — crash report persistence can silently fail and leaves the final file non-atomic

### Finding: `PrintStream` suppresses write exceptions and the reporter never checks `checkError()`

`VoidCrashReporter.save()` writes directly to `latestcrash.txt` using `PrintStream`. `PrintStream` records I/O failures internally rather than throwing them from `append()`/`print()`; the method never calls `checkError()`. Consequently, a full storage volume or write failure can leave a truncated crash report while the `try/catch` reports success. The file is also opened directly at its final path, so process death during report generation destroys the previous report and leaves a partial replacement. Multiple Android processes can also race on the same `latestcrash.txt` path.

### Recommended correction for Agent 2

Use a checked `OutputStreamWriter`/`BufferedWriter` or explicitly check `PrintStream.checkError()`. Write to a unique temporary sibling, flush and `FileDescriptor.sync()`, then atomically replace the final report. Use a process-safe lock or unique per-process crash files before selecting the latest report. Add tests for full storage, write failure, process interruption and simultaneous crash reports.

Source: `errors/VoidCrashReporter.java`, `save()`. Agent 4 did not modify the protected crash-reporting implementation or run storage-failure tests.


## Checkpoint 102 — JavaRunner ignores the native JVM loader's boolean failure result

### Finding: class-loader-hook installation failure can return `false` without surfacing a Java exception

`JavaRunner.startJvm()` invokes `nativeLoadJVM(...)` as a bare statement and ignores its boolean return value. In `jre_launcher.c`, the `installClassLoaderHooks(env, vm_env)` failure path logs an error, frees `appArgs` and returns `JNI_FALSE` without throwing `VMLoadException`. Because the Java caller discards the result, that failure can return normally from `startJvm()` and be interpreted by the Activity/launch flow as if the JVM had started, leaving the user with a blank/stalled game screen and no actionable error. Other native failure paths may throw, but this particular branch does not.

### Required correction for Agent 2

Check the boolean result from `nativeLoadJVM()` and convert `false` into a typed `VMLoadException` unless the native contract is changed to guarantee that every failure throws. Prefer making the JNI contract consistent: success returns true; every failure returns false and throws a descriptive exception, with native resources cleaned up exactly once. Add a test/fault-injection case where class-loader hook installation fails and assert the Java launch path reports failure rather than returning success.

Sources: `mojo/utils/jre/JavaRunner.java` (`startJvm()`, ignored `nativeLoadJVM()` result) and `jni/jre_launcher/jre_launcher.c` (`installClassLoaderHooks()` failure branch). Agent 4 did not modify the protected JVM launch/JNI bridge or run hook-install failure tests.


## Checkpoint 104 — VOID logging API remains a direct Mojo Logger adapter

### Finding: new VOID diagnostics still depend on Mojo logger implementation and expose its listener type

`diagnostics/VoidLogger.java` imports `git.artdeell.mojo.Logger` and delegates `append()`, `begin()` and `setListener()` directly to it. Its public `setListener()` signature also exposes `Logger.eventLogListener`, so callers of a VOID-named API must still depend on a Mojo type. The class comment confirms that JNI-backed log storage remains behind the legacy bridge. This keeps a central application-wide diagnostics service coupled to Mojo native/runtime code even where all callers use the VOID facade.

### Recommended correction for Agent 2

Define a VOID-owned listener interface and log event model, then move log persistence/streaming behind a VOID-owned implementation. Keep a thin compatibility adapter for old `Logger` callers while migrating them, but make the VOID API and new callers independent of Mojo types. Preserve log rotation, thread safety, listener delivery order, crash-safe writes and the current log path during migration. Add tests for concurrent append, listener attach/detach, process restart and redaction of sensitive JVM/environment values.

Source: `diagnostics/VoidLogger.java`. Agent 4 did not modify the protected diagnostics/native logging bridge or run logger compatibility tests.


## Checkpoint 105 — native logging header still carries PojavLauncher source identity

### Finding: active native code includes a legacy Pojav header guard and log tag

`app_void/src/main/jni/log.h` still uses the include guard `POJAVLAUNCHER_LOG_H` and defaults native logging to the generic tag `jrelog`. This header is part of the current native source tree and is included by native runtime code. The guard is not a cosmetic app label, but a source-level inherited identifier that conflicts with the requirement to remove unnecessary Pojav/Mojo identity from VOID-owned code.

### Recommended correction for Agent 1 / Agent 2

After confirming there are no duplicate guard definitions, rename the guard to a VOID-owned identifier and use a VOID-specific default native log tag. Preserve the Android log levels/macros and do not mass-rename upstream third-party headers without checking their license/provenance. Add a source scan in CI for remaining Pojav/Mojo identifiers, with an allowlist for documented upstream/license compatibility files.

Source: `app_void/src/main/jni/log.h`. Agent 4 did not modify protected native headers or upstream-derived source.


## Checkpoint 106 — default NoBlocklist preference points Java at an artifact absent from the repository

### Finding: fresh preference state enables a Java agent whose bundled component no longer exists

`VoidLauncherPreferences.loadPreferences()` defaults `PREF_DISABLE_BLOCKLIST` to `true` when the `disableServerBlocklist` key is absent. `VoidGameRunner.addNoBlocklistArgs()` then appends `-javaagent:<game-data>/noblocklist/NoBlocklist-1.0-SNAPSHOT-all.jar`. `VoidAssetManager.unpackComponents()` still attempts to unpack a `noblocklist` component, but the current repository tree contains no `noblocklist` asset/component, no `NoBlocklist` JAR and no Gradle task that generates or downloads it. A fresh install with no stored preference therefore reaches JVM startup with a `-javaagent` path that does not exist; HotSpot rejects the missing agent and the Minecraft process fails before the game main class runs.

This appears to be a stale feature toggle left behind after the component was removed for provenance/licensing reasons. Reintroducing an unverified binary is not an acceptable fix.

### Required correction for Agent 2

Remove the missing agent argument from the active launch path and set the default preference to a safe disabled state. Remove the dead component-unpack attempt and either remove the obsolete preference/UI control or replace it only with a separately reviewed, properly licensed implementation. Add a fresh-install test with empty SharedPreferences and assert that no `-javaagent` points to a missing file.

Sources: `preferences/VoidLauncherPreferences.java` (`PREF_DISABLE_BLOCKLIST` default), `game/launch/VoidGameRunner.java` (`addNoBlocklistArgs()`), `assets/VoidAssetManager.java` (`unpackComponents()`), current repository asset tree and `app_void/build.gradle` (no artifact generation task). Agent 4 did not modify the protected preferences/launch path or reintroduce an unverified component.


## Checkpoint 107 — local JAR/AAR dependencies are auto-included without a matching provenance inventory

### Finding: Gradle compiles every binary under `app_void/libs`, but the provenance register does not identify each artifact

`app_void/build.gradle` uses `implementation fileTree(dir: 'libs', include: ['*.jar', '*.aar'])`, so any binary added to that directory is silently included in the app without an explicit dependency declaration. The current directory contains `ExagearApacheCommons.jar`, `exp4j-0.4.8-SNAPSHOT.jar`, `gson-2.8.6.jar`, `shaderc-android-0.1.0.aar` and `spvc-android-0.1.0.aar`. `docs/THIRD_PARTY_PROVENANCE.md` records major submodules and runtime artifacts but does not provide a source commit, exact license/NOTICE, checksum or redistribution status for each of these local binaries.

This makes it difficult to establish whether the artifacts contain modified upstream code, whether their license notices are packaged, and whether a future `libs/` addition changes the shipped dependency graph without review. `ExagearApacheCommons.jar` especially needs exact provenance rather than inferring its license from the Apache Commons name.

### Required correction for Agent 2 / release owner

Inventory each binary by extracting its manifest and `META-INF` notices, identify the exact upstream project/revision and license, record SHA-256 and redistribution obligations, and include required notices in the APK. Replace the broad `fileTree` dependency with explicit per-artifact dependencies or a generated allowlist so an unreviewed binary cannot silently enter the build. Do not remove any existing artifact until its runtime use and replacement are verified.

Sources: `app_void/build.gradle` (`fileTree` dependency), current `app_void/libs` directory contents, and `docs/THIRD_PARTY_PROVENANCE.md`. Agent 4 did not modify dependency declarations or remove third-party binaries.


## Checkpoint 108 — VOID launcher diagnostics now redact custom JVM argument values

### Change made by Agent 4

`diagnostics/VoidLauncherDiagnostics.printLauncherInfo()` no longer writes the raw custom Java argument string to the persistent launcher log. It now emits `none` for null/blank input and `[redacted]` for any non-empty argument string. Added `VoidLauncherDiagnosticsTest` coverage for null, whitespace-only and secret-bearing non-empty arguments.

This is an isolated diagnostics-layer change; it does not alter JVM arguments passed to Minecraft. It closes this one persistent-log disclosure path only. The separate raw argument logging in `VoidGameRunner` and native `initializeJavaVM()` remains open under Checkpoint 39 and requires the launch/runtime owners to remove or redact those values as well.

Commits: `35413b6a857f5f6bae5516c997cd003abb3c9c25` (redaction) and `7b8211d7646802f51d669da3c340adfc5e1503e0` (tests). The JUnit tests were added but have not yet been executed by Agent 4; do not mark this checkpoint validated until CI reports a passing test run.


## Checkpoint 109 — diagnostics no longer aborts launch when renderer metadata is unavailable

### Change made by Agent 4

`VoidLauncherDiagnostics.printLauncherInfo()` now formats a null renderer as `unavailable` instead of dereferencing it and throwing before the game launch begins. Added a pure formatter and a JUnit regression test for the null-renderer case. This is a defensive diagnostics-only change; it does not change renderer selection or Minecraft graphics settings.

Commits: `3910edce060cd292a0a14b3658f9d5ac5af526ea` (null-safe renderer formatting) and `3b8974025e251be0c235e227b0c94a0e8515a831` (test). The tests have not yet been executed by Agent 4; CI status must be checked before marking the change validated.


## Checkpoint 110 — crash reports now use AtomicFile and checked UTF-8 writes

### Change made by Agent 4

`VoidCrashReporter.save()` no longer uses `PrintStream` or writes directly over `latestcrash.txt`. It now writes through Android `AtomicFile`, uses a buffered UTF-8 writer, flushes and syncs the file descriptor, commits with `finishWrite()`, and rolls back with `failWrite()` if the write does not complete. This prevents `PrintStream` from silently swallowing write failures and preserves the previous crash report if a new report is interrupted before commit.

Commit: `a5ff7e18f38686558ab8f046f3a6dc4af0b3cf56`. Agent 4 has not run an Android build or storage-failure test for this change yet. The shared `latestcrash.txt` path can still be written by multiple Android processes concurrently; `AtomicFile` is not an interprocess lock, so simultaneous crash reports may still replace one another. That concurrency case remains open.


## Checkpoint 111 — fatal-error Activity handoff serializes the entire Throwable through Binder

### Finding: crash UI launch can itself fail for a large exception graph

`VoidApplication.installFatalErrorHandler()` passes the full `Throwable` object to `VoidFatalErrorActivity.showError()`, which places it in an Intent extra with `putExtra("throwable", throwable)`. `Throwable` is Serializable and includes stack frames, causes and suppressed exceptions. A deeply nested or unusually large exception graph can exceed Android's Binder transaction budget when the Activity is started, causing `TransactionTooLargeException` during crash handling. This is particularly problematic because the crash reporter already writes the stack trace to a file and the Activity also receives the file path; serializing the full object is redundant.

### Recommended correction for Agent 2

Pass only a small, bounded error summary and the crash-report file path through the Intent. Have `VoidFatalErrorActivity` read the saved report with a strict byte/character cap, and fall back to a truncated summary if the file is unavailable. Avoid serializing the full Throwable graph or an unbounded stack-trace string through Binder. Add tests with deeply nested causes, many suppressed exceptions and oversized messages, verifying that the fatal Activity can always be launched.

Sources: `VoidApplication.java` (`installFatalErrorHandler()`), `ui/VoidFatalErrorActivity.java` (`showError()`, `onCreate()`), and `errors/VoidCrashReporter.java` (`save()`). Agent 4 did not modify the protected fatal-error handoff or run large-Throwable Binder tests.


## Checkpoint 112 — fatal-error Activity runs in the same process that the launcher crash handler kills

### Finding: launcher-process crashes cannot reliably display the custom fatal-error UI

The manifest sets the `<application>` default process to `:launcher`. `VoidFatalErrorActivity` has no `android:process` override, so it also runs in `:launcher`. `VoidApplication.installFatalErrorHandler()` starts that Activity and then immediately calls `Process.killProcess(Process.myPid())`. When the uncaught exception occurs in the `:launcher` process, the Activity is launched into the same process that the handler kills, so the fatal UI is terminated along with the crashed launcher. Crashes in `:game` or `:gui_installer` can appear to work because the fatal Activity is launched in `:launcher` while the source process is killed; the failure is specifically the default launcher process.

### Recommended correction for Agent 2

Run the fatal-error presentation in a dedicated process that is not the crashing process, or redesign the handoff so the source process exits only after the separate UI process has safely taken ownership. If adding a `:crash` process, first add process-aware initialization to `VoidApplication` so that this process does not also schedule the internal runtime installation or other launcher-only startup work. Add tests for crashes originating in `:launcher`, `:game` and `:gui_installer` and verify the dialog survives in every case.

Sources: `AndroidManifest.xml` (`<application android:process=":launcher">`, `VoidFatalErrorActivity` without process override) and `VoidApplication.java` (`installFatalErrorHandler()`, `Process.killProcess()`). Agent 4 did not modify the protected application process topology or fatal-error handoff.


## 2026-12-31 — status update for fatal-error findings 111–112

Rechecked the current branch source after the original findings:

- Finding 111 (oversized Throwable Binder payload): current `VoidFatalErrorActivity.showError()` passes only a bounded summary string, report path and boolean; `VoidCrashReportText` caps summary and report text. The earlier recommendation is implemented in source.
- Finding 112 (fatal UI killed with launcher process): current manifest declares `VoidFatalErrorActivity` in `:crash`; `VoidApplication.onCreate()` detects that process and exits before launcher-only startup. The earlier architectural mitigation is implemented in source.

These are **source-level mitigations, not closed QA findings**. Agent 2 has been asked to add/run process identity, process startup, multi-origin crash delivery, Binder-size and merged-manifest regression checks. Keep both findings open until the checks pass on a current integrated Android build and emulator. Do not continue reporting the old code as if the fixes are absent.


## Checkpoint 113 — renderer diagnostics tolerate incomplete metadata

`VoidLauncherDiagnostics.formatRendererForLog()` now treats null renderers as unavailable, falls back to the available tag or name when one optional field is blank, reports unknown when both are blank, and contains `RuntimeException` from metadata access so optional diagnostics cannot abort game startup. Added unit coverage for null renderer, missing name and a renderer whose metadata accessor throws. Commits: `342fcf804504acbc3bd262674f843ff4026994da` and `eb4bdbe164efcb6312cf085f3341c7e5a0c79289`. Validated by `VOID Java Unit Tests` run `52983453043` on commit `505eae23738f74d77bf5a19252d8dcd9ab02f7e5` (success), including the renderer metadata regression tests.


## Checkpoint 114 — memory metadata lookup is isolated from game startup diagnostics

`VoidLauncherDiagnostics.printLauncherInfo()` now routes the optional total-device-memory lookup through `formatTotalMemoryForLog()`. A null context, unavailable ActivityManager result or runtime exception is represented as `unavailable` rather than propagating out of diagnostic logging and aborting the game bootstrap. Added a null-context regression test. Commits: `dc6dca6ac8c0f3669182e0bbfb704c83ee72f929` and `505eae23738f74d77bf5a19252d8dcd9ab02f7e5`. Validated by `VOID Java Unit Tests` run `52983453043` on commit `505eae23738f74d77bf5a19252d8dcd9ab02f7e5` (success). This confirms the Java unit-test suite, including this regression test, passed at that commit.


## Checkpoint 115 — re-audit of earlier QA findings against current branch

- **98 asset extraction atomicity: OPEN.** `VoidAssetFiles.copy()` still writes directly to the final path and skips any existing destination when `overwrite=false`; `unpackComponent()` still deletes the old directory before extracting the replacement. The interruption-recovery risk remains.
- **99 runtime readiness gate: OPEN.** `VoidApplication` schedules the internal runtime install asynchronously in the launcher process, but the current bootstrap exposes no completion state that gates game launch. Runtime install failure remains log-only.
- **100 duplicate runtime installation across Android processes: MITIGATED IN SOURCE.** `VoidApplication.onCreate()` now returns early in `:crash` and calls `unpackRuntime()` only when `VoidProcessIdentity.isLauncherProcess()` is true. Interprocess runtime installation is no longer scheduled by the game/installer/crash processes. A process-startup regression test and integrated manifest/device validation remain required.
- **101 crash report write races: MITIGATED IN SOURCE.** `VoidCrashReporter` now serializes same-process calls and takes an OS file lock around the `AtomicFile` replacement. A dedicated simultaneous multi-process persistence test remains absent.
- **102 ignored native JVM load result: FIXED IN SOURCE.** `JavaRunner.startJvm()` now checks `nativeLoadJVM()` and throws `VMLoadException` when it returns false without a diagnostic. Runtime fault-injection validation remains required.
- **104 Mojo logger dependency behind VOID facade: FIXED IN SOURCE.** `VoidLogger` now uses the VOID-owned native JNI logger; the legacy `Logger` API is an adapter. Native Android build and logger behavior still need integrated validation.
- **105 Pojav native log header identity: OPEN.** `app_void/src/main/jni/log.h` still uses `POJAVLAUNCHER_LOG_H` and the `jrelog` tag.
- **106 removed NoBlocklist artifact still referenced: OPEN.** `VoidGameRunner.addNoBlocklistArgs()` still adds the absent `NoBlocklist-1.0-SNAPSHOT-all.jar` when the stored preference is true; `VoidAssetManager` still attempts to unpack the removed component. Fresh installs default that preference to true when unset. This can pass a nonexistent `-javaagent` to HotSpot and block Minecraft startup.
- **107 local binary provenance and broad fileTree dependency: OPEN.** `app_void/build.gradle` still auto-includes all `*.jar`/`*.aar` from `app_void/libs`, while the provenance inventory does not enumerate each local artifact with revision, license/NOTICE and checksum.

This re-audit supersedes the original source snapshots in Checkpoints 98–107. Findings marked mitigated/fixed are not considered fully validated until the specified regression and integrated runtime checks pass.


## Checkpoint 116 — current Java unit-test batch passed

The full `:app_void:testFullDebugUnitTest` suite completed successfully in GitHub Actions run `52984766337` on commit `a45f4dc3cdb09ab74a4b601e7eb3c0518cf36f35`. This run includes the VOID diagnostics redaction/defensive formatting tests, the corrected legacy options-list whitespace expectation, and the corrected custom environment fixture newline delimiters. The earlier failures were test-fixture expectation/escaping defects, not production-code failures; both fixtures have been corrected. The integrated Android run for the same commit (`52984766402`) was cancelled before completion, so Android packaging/device validation of this exact source state remains open.


## Checkpoint 117 — Java suite passed after runtime-selection migration

GitHub Actions `VOID Java Unit Tests` run `52985359330` completed successfully on commit `a072abcd43104c50d341e799f7cc9eefa4c84272`. This is a later full-suite pass than Checkpoint 116 and includes the runtime-selection exception migration, custom environment fixture correction, diagnostics regression tests and options observer/parser coverage present at that commit. Subsequent `VoidGameRunner` and native JNI argument-buffer changes are newer than this pass and remain under their own queued CI runs.


## Checkpoint 118 — Java suite passed after first VOID game-runner migration

GitHub Actions `VOID Java Unit Tests` run `52985581859` completed successfully on commit `8d0de770528af581f511451f0834ebfeceb8fd72`. This validates the full JVM suite after the runtime selection and initial game-runner utility migration. A subsequent `VoidGameRunner` refactor commit (`ca0a3e28436757508b31b7e96e037d657cab8b58`) had its Java workflow cancelled by a newer push, so that later source delta still needs a clean test run. Android APK/emulator validation remains separate.


## Checkpoint 119 — Android 15 integrated run: APKs valid, emulator UI evidence blocked by SystemUI ANR

Run `52983012673` built both full and no-runtime APKs successfully, passed manifest/version/signature/Mesa payload validation, generated checksums and uploaded both APK artifacts. The upgrade step installed the APK and `dumpsys activity` confirmed `git.artdeell.mjlaunch.debug/git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity` as the resumed Activity with a live launcher process. The loading-preview portion failed because the emulator displayed `System UI isn't responding`; captured system logs show repeated slow `com.android.systemui` dispatches and ANR reports for `com.android.phone`, while the app-process log contains no `FATAL EXCEPTION` or app ANR. The UI hierarchy dump therefore captured the system dialog instead of the loading preview. Classify this as **emulator validation inconclusive**, not an app pass or an app crash. Evidence artifact: `18339485023` (`void-android-emulator-evidence.zip`).

The same app log also records `AssetUnpacker: Bundled component version is missing: noblocklist`, corroborating the still-open Checkpoint 106 stale-component reference. The launcher itself continued to `LauncherActivity.onCreate()` after that caught extraction error.


## Checkpoint 120 — 321-test Java suite clean after latest game-runner refactor

GitHub Actions run `52986177990` passed on commit `e51523e870ddede63d5afd20ac5dfd6aea1aa274`. Downloaded and inspected report artifact `18338616313`: 66 test suites, **321 tests, 0 failures, 0 errors, 0 skipped**. This includes the new empty-renderer-metadata regression test and the latest VOID game-runner path migration present at that commit. It does not validate Android APK packaging or Minecraft runtime launch.


## Checkpoint 121 — latest version compatibility tests expose Android Log dependency in pure JVM path

Java workflow `52987251567` failed three new `VoidMinecraftCompatibilityTest` cases. The downloaded JUnit XML identifies the same cause in all three: `android.util.Log.i()` throws `RuntimeException: Method i in android.util.Log not mocked` from `VoidMinecraftCompatibility.selectOpenGlVersion()` line 36. The compatibility selector's decision logic is otherwise reached, but direct Android logging makes the pure JVM unit boundary untestable. Remove the Android `Log` calls from this pure helper or route diagnostics through a testable VOID logger adapter that does not invoke mocked Android framework methods. Keep the fallback to OpenGL version `2` for missing/malformed dates. Agent 4 did not edit this Agent 2 version-compatibility implementation. The current branch source still contains `Log.i/Log.e`; a passing follow-up Java run is required before closing this finding.
