# Agent 03 — Controls progress

## 2026-12-30 — bounded import archive validation

- Added `VoidControlLayoutImportValidator` to preflight imported ZIP control layouts before the existing parser decodes the archive.
- Limits: 25 MiB compressed source, 25 MiB aggregate expanded bytes, 16 MiB per entry, 16 MiB for `layout.json`, and 128 entries.
- Requires a non-empty `layout.json`; rejects duplicate names, absolute/traversal-like names and oversized expanded content.
- Updated `VoidImportControlActivity` to invoke the preflight and reserve the destination filename atomically before publishing the temporary import.
- Added JVM coverage for accepted archives, expanded-size overflow, oversized JSON, missing layout metadata, excessive entries and traversal-like names.
- No build or test is claimed as passed. The CI runs for this commit were queued at the time of the update.
- Remaining audit targets: bitmap decoded-dimension limits, slow-provider cancellation and lifecycle behavior, export/share flow, legacy editor/data model ownership, old-layout compatibility and device regression.

## 2026-12-30 — transactional VOID layout storage and gamepad lazy initialization

- Added `VoidControlLayoutFileStore` as the canonical path and persistence boundary for control layouts. It normalizes requested names, rejects invalid names and canonical paths escaping the controls directory, and rejects non-file destinations.
- Editor saves write to a sibling temporary file, synchronize it, preserve an existing layout through a backup rename, and publish only after the writer completes.
- Import publication resolves the target through the same VOID-owned file-store boundary before its exclusive destination reservation.
- Added JVM tests for path containment, empty-name rejection, successful overwrite and preservation after a simulated writer failure.
- Corrected the inverted lazy initialization guard in inherited `GamepadMapStore`; first access previously returned while the singleton was null and could dereference it. Load/save/access are synchronized, and missing top-level game/menu maps fall back to defaults.
- CI and device validation are pending. No controller hardware regression is claimed.

## 2026-12-30 — malformed control-layout model hardening

- Hardened `LayoutSanitizer` against null layout collections, null entries, null/blank position formulas, null keycode arrays, non-finite dimensions and non-positive dimensions.
- Missing control, drawer and joystick lists are restored to empty collections so the editor/runtime view inflation loops do not dereference null lists.
- Drawer button collections can now be restored when an imported Gson layout explicitly contains `null`; the persisted JSON field names and existing layout schema remain unchanged.
- Added JVM tests for null layout handling, collection normalization and null-entry removal.
- No full Gradle test result or device regression is claimed yet. Older layout samples and normal touch/gamepad behavior still require CI and device validation.

## 2026-12-30 — gamepad map integrity and mapper lifecycle

- Added `GamepadMap.isUsable()` to detect incomplete deserialized mappings; the store now replaces malformed game/menu maps with defaults rather than passing null nested buttons into input handling.
- `GamepadMap.resetPressedState()` now resets directional emulation buttons as well as physical buttons and tolerates null members during cleanup.
- `Gamepad.removeSelf()` now releases active directional/button states and clears mouse-axis state before stopping its frame callback.
- `VoidGamepadMapperFragment` releases the Gamepad on view destruction, cancels delayed exit callbacks, and recreates the mapper when input switches to a different Android InputDevice ID. Null device references are rejected safely.
- Added JVM tests for complete default maps and rejection of incomplete maps.
- CI and physical-controller validation remain pending.

## 2026-12-30 — VOID-owned gamepad persistence

- Added `VoidGamepadMapRepository` under the VOID controls namespace. It now owns gamepad-map load, validation, default recovery, synchronized access and transactional file publication.
- Preserved the existing `gamepad_map.json` schema and its `mInGameMap` / `mInMenuMap` field names.
- Replaced the inherited `GamepadMapStore` implementation with a source-compatible adapter that delegates to the VOID repository; existing consumers do not need a call-site migration.
- Added JVM tests for lazy default initialization, persisted schema compatibility, reload round-trip and malformed-file fallback.
- The underlying `GamepadMap` model remains legacy and third-party-derived; this migration moves persistence/validation ownership, not the complete gamepad model or input protocol.
- CI and physical-controller validation remain pending.

## 2026-12-30 — VOID-owned pointer tracking

- Added `VoidPointerMotionState`, a pure Java motion accumulator with explicit begin/update/rebase/cancel semantics and reusable delta storage.
- Added `VoidPointerTracker` as the Android MotionEvent adapter. It tracks pointer IDs rather than assuming a fixed index, rebases on pointer-count transitions, and safely resets when the event or pointer set is empty.
- Migrated `VoidTouchEventProcessor` away from Mojo's `PointerTracker` to the VOID-owned tracker. This affects both in-game and GUI touch processors through their shared base class.
- Added JVM tests for stable-pointer deltas, pointer-count rebasing, pointer replacement and cancellation.
- The gesture recognizers, scroll/tap semantics and underlying native mouse dispatch remain inherited; this is a focused input-state migration, not a full touch-stack replacement.
- CI and Android touch-device regression are pending.

## 2026-12-30 — GUI touch cancellation and pointer transitions

- Added an explicit reset operation to the existing tap detector and invoke it when the GUI touch stream receives `ACTION_CANCEL`, preventing a partial tap from leaking into the next gesture.
- GUI mouse-drag tracking now uses the same tracked pointer index as the pointer tracker and an explicit move-start flag rather than a coordinate sentinel.
- Multi-finger scrolling now releases an emulated left mouse button before scrolling, preventing a prior one-finger drag from remaining pressed during a two-finger scroll.
- CI and Android touch-device validation remain pending.

## 2026-12-30 — VOID-owned scroll and tap recognition

- Added `VoidScroller` with injected scroll dispatch, fractional-delta accumulation, explicit reset and non-finite input rejection. `VoidInGUIEventProcessor` no longer depends on Mojo's `Scroller`.
- Added `VoidTapSequenceState` and Android `VoidTapDetector`. The VOID detector enforces paired down/up events, validates time/distance thresholds and clears incomplete sequences on cancellation.
- `VoidInGUIEventProcessor` now uses the VOID detector; it no longer depends on Mojo's `TapDetector`.
- Added JVM tests for scroll accumulation/reset/non-finite values and tap pairing/cancellation/expiry.
- Legacy click/right-click/hold gesture handlers and native mouse dispatch remain in use by the in-game processor and are next migration targets.
- CI and device validation remain pending.

## 2026-12-30 — VOID-owned long-press click gestures

- Added `VoidTimedGesture` with an injectable scheduler so delayed gesture lifecycle can be tested without Android Handler timing.
- Added `VoidDistanceGesture`, `VoidLeftClickGesture` and `VoidRightClickGesture` with VOID-owned travel accumulation, long-press validation and mouse-button release behavior.
- Migrated `VoidInGameEventProcessor` off Mojo's left/right click gesture classes and `VoidInGUIEventProcessor` off the legacy left-click distance helper.
- Added JVM tests for submit-once behavior, timer cancellation, successful trigger retention and failed-trigger cleanup.
- Native mouse dispatch and launcher preference timing remain shared integration boundaries. The old gesture classes remain for any other un-migrated callers.
- CI and physical touch-device validation are pending.

## 2026-12-30 — VOID-owned legacy layout conversion

- Moved the active layout-version conversion implementation into `VoidControlLayoutConverter` under the VOID controls model namespace. `ControlLayout` now calls the VOID converter directly; the old `LayoutConverter` remains a deprecated source-compatible facade.
- Replaced the large GLFW-to-Android keycode switch with an immutable lookup map while preserving the same 101 explicit mappings and unknown-key fallback.
- Added viewport validation for v1/v2 conversion, null-safe keycode-array conversion, and malformed v2 button/drawer checks before dereferencing drawer properties.
- The converter still consumes the legacy `CustomControls` / `LayoutBitmaps` model and shared `Tools.GLOBAL_GSON`; the model/schema and bitmap container have not yet migrated.
- Added JVM tests for common keycode mappings, unknown keys and preservation of non-positive special codes.
- CI and compatibility testing with real v1/v2/v3–v9 layouts remain pending.

## 2026-12-30 — bounded layout bitmap and archive decoding

- Added `VoidControlLayoutBitmapDecoder` to read each bitmap entry under an 8 MiB expanded payload cap, inspect dimensions before allocation, cap each side at 8192 pixels and total pixels at 8 Mi.
- `LayoutBitmaps.load(File)` now invokes the VOID archive validator for every load path, not only imports, enforcing the compressed/expanded archive and entry-count limits before the legacy parser reads JSON.
- ZIP bitmap entries now decode through the VOID decoder; failed WebP encoding during save is surfaced as an I/O error rather than silently writing a broken entry.
- Added JVM tests for bounded bitmap payload reads. Android BitmapFactory dimension/decode behavior still requires Android CI/device validation.
- The legacy `LayoutBitmaps` container and public API remain as a compatibility adapter; archive policy and bitmap decoding are now VOID-owned.

## 2026-12-30 — import validation through the actual converter

- Import verification now runs `VoidControlLayoutConverter.internalLoad` against the current display viewport instead of accepting any JSON object containing only a version and control-list key.
- This validates the actual schema and supported conversion path before publishing a file, and correctly allows supported v1 layouts that omit the `version` property plus v2 layouts.
- Unsupported versions and malformed model structures are rejected before they enter the user's controls directory.
- CI and device import/export regression remain pending.

## 2026-12-30 — gamepad mapping array bounds

- Tightened `GamepadMap.isUsable()` to require each mapping array to contain 1–4 keycodes. Empty arrays are non-functional, while arrays larger than four exceed the editor's four-spinner contract and could crash RecyclerView binding.
- Invalid persisted maps now fall back to the complete defaults through `VoidGamepadMapRepository`.
- Added JVM coverage for empty and oversized mapping arrays.

## 2026-12-31 — pointer-capture lifecycle and bounded bitmap memory

- Moved the Android pointer-capture adapter into the VOID game-input namespace; it uses the VOID pointer tracker and scroll accumulator instead of Mojo's pointer/scroll helpers.
- Fixed pointer history accumulation to include a single historical sample (the prior condition skipped exactly one sample).
- Pointer capture is now re-created when the game view is reattached, and setup is idempotent so repeated attach/start paths do not stack listeners.
- Added an archive-wide decoded bitmap budget of 16 Mi pixels in addition to the per-image 8 Mi-pixel cap. This prevents many small compressed images from retaining an unbounded aggregate bitmap footprint.
- Import validation now catches malformed-layout runtime parser failures and rejects the import rather than allowing an unchecked worker-thread exception.
- Added tests for the aggregate decoded-pixel budget and malformed v8 layout entries.
- GitHub Actions validation is in progress; no result is claimed here. Device pointer-capture, touchpad, mouse and controller regression remains pending.

## 2026-12-31 — gamepad listener lifecycle

- Added an explicit detach operation to the gamepad data-provider contract and implemented it for both the runtime provider and mapper adapter.
- `Gamepad.removeSelf()` now unregisters its platform grab listener before releasing active mappings and stopping its frame callback.
- Platform grab-listener registration/removal is synchronized, duplicate registration is prevented, and dispatch iterates a stable snapshot. This prevents stale Gamepad instances from being retained and receiving later grab transitions after device replacement or mapper destruction.
- Android/controller regression remains pending; Java CI is required to validate all provider implementations.

## 2026-12-31 — bounded gamepad-map persistence

- Gamepad mapping JSON reads are now capped at 256 KiB before Gson parsing. Oversized or malformed local files follow the existing warning/default-recovery path rather than allowing unbounded deserialization.
- Added a repository test that writes an oversized map file and confirms both game/menu maps recover to usable defaults.
- CI and physical-controller validation remain pending.

## 2026-12-31 — gamepad frame callback teardown

- Gamepad removal now removes its pending Choreographer callback instead of waiting for one final frame to observe the removed flag.
- The removal flag is volatile, and grab/input callbacks ignore events after removal. This closes the remaining one-frame race after the listener is detached.
- CI and physical-controller testing remain pending.

## 2026-12-31 — control-layout model bounds

- Layout sanitization now rejects control keycode arrays that do not match the four-slot persisted model, non-finite/out-of-range opacity, negative/non-finite stroke widths, invalid corner-radius percentages and dimensions outside a safe positive range.
- Position formulas are limited to 512 characters and still reject NaN/Infinity tokens before they reach expression evaluation.
- Added regression coverage for oversized keycode arrays and non-finite control properties. Legacy v1/v2 conversion remains a separate compatibility path.
- CI and imported-layout/device regression remain pending.

## 2026-12-31 — import viewport metrics initialization

- Import verification now initializes the shared VOID display-metrics state through `Tools.getDisplayMetrics(Activity)` before the layout sanitizer evaluates pixel dimensions. This avoids a cold-start import failure when the document provider launches the import Activity before the game view has initialized display metrics.
- The display viewport still comes from the current Activity's real metrics; no layout dimensions or Minecraft graphics settings are modified.

## 2026-12-31 — Unicode-safe control layout filenames

- Filename length enforcement now counts Unicode code points and truncates only at code-point boundaries. Supplementary-plane letters can no longer be split into invalid surrogate pairs by the 64-character cap.
- Added coverage using supplementary-plane alphabetic characters.

## 2026-12-31 — first captured-device initialization

- Pointer capture now uses an impossible initial device-ID sentinel so the first captured MotionEvent always initializes relative-axis capability. Device ID zero can no longer accidentally skip capability detection.

## 2026-12-31 — mapper controller disconnect and pause lifecycle

- `VoidGamepadMapperFragment` now registers an Android `InputDeviceListener`, releases the active emulated Gamepad when its device disconnects, and unregisters the listener when the view is destroyed.
- The mapper also releases its Gamepad on fragment pause and when switching to another device. Delayed exit callbacks are cancelled during release.
- This prevents a disconnected/background mapper from retaining its Choreographer loop or leaving emulated keys/buttons active. Physical controller regression remains pending.

## 2026-12-31 — controls editor Activity attachment

- `VoidCustomControlsActivity.onAttachedToWindow()` now calls its superclass and schedules the initial layout load only once per Activity instance.
- The posted load checks the Activity lifecycle before touching UI, and malformed persisted layouts are surfaced through the existing error UI instead of escaping as unchecked parser failures.

## 2026-12-31 — import worker viewport isolation

- The import Activity now captures the current display viewport and initializes VOID display metrics on the main thread before starting the background import.
- The worker receives an immutable `Point` and no longer calls Activity/window APIs while decoding and validating the external document. This reduces Activity lifecycle coupling during cancellation and destruction.

## 2026-12-31 — mapper paused-input guard

- Gamepad key and motion events are ignored while the mapper Fragment is not resumed. This prevents a late queued event from recreating an emulated Gamepad after `onPause()` has already released it.

## 2026-12-31 — import Activity permission-resume initialization

- Import UI/storage initialization is now idempotent and retried from `onPostResume()`. If the first `onCreate()` pass launches the legacy storage-permission flow and returns early, the Activity initializes its content and filename field after permission is granted instead of resuming with a null UI.

## 2026-12-31 — UTF-8 filename byte limit

- Added a 200-byte UTF-8 filename-stem cap in addition to the 64-code-point cap. This keeps supplementary-plane names from exceeding Android/Linux filename byte limits after the `.json` extension is appended.
- Expanded the Unicode regression test to verify both code-point-safe truncation and the UTF-8 byte budget.

## 2026-12-31 — runtime generic gamepad disconnect

- Platform now records the Android device ID that owns its generic emulated Gamepad. A matching `InputDeviceListener` in `VoidGameView` tears down that Gamepad on disconnect, releasing mapped keys, mouse buttons, the grab listener and Choreographer callback.
- The listener is registered/unregistered with the view attachment lifecycle. On reattachment, the Platform checks whether the recorded device still exists and clears stale state if it disconnected while detached.
- Direct GLFW/SDL gamepad implementations are not replaced by this generic-device path; they retain their backend-specific ownership.
- Physical controller disconnect/reconnect regression remains pending.

## 2026-12-31 — current layout JSON parsing and pure sanitizer tests

- Current v3–v9 layout documents are now parsed with Gson's JSON tree API; the Android `org.json` dependency is retained only for the v1/v2 compatibility converters.
- Invalid/null version values are rejected with a `JsonSyntaxException`.
- Extracted the sanitizer's scalar/array policy into a pure Java helper so keycode count, dimensions, opacity, stroke width, radius and formula bounds can be tested without constructing Android-backed legacy `ControlData` objects.
- The prior CI run exposed two test-harness failures: Android `JSONObject` and `ArrayMap` methods are not mocked in local JVM tests. The converter and sanitizer tests were rewritten to avoid those Android stubs. A fresh CI run is required to confirm the corrections.

## 2026-12-31 — pointer observer teardown hardening

- Pointer capture now stores the exact `ViewTreeObserver` it registered with, removes the listener only while that observer is alive, and makes detach idempotent.
- Queued pointer/focus callbacks are ignored after detach, preventing stale callbacks from requesting capture or dispatching input into a detached game view.

## 2026-12-31 — drawer orientation normalization

- The sanitizer now replaces a null/unknown persisted drawer orientation with the established `LEFT` default before the editor/render path can switch on it. Missing drawer button lists are still normalized to empty lists, and invalid drawer properties still remove the malformed drawer.
- Added a pure orientation-policy regression test.

## 2026-12-31 — layout collection size limits

- The sanitizer now bounds imported layouts to 256 top-level controls, 64 drawers, 16 joysticks and 64 buttons per drawer. Excess entries are trimmed after malformed entries are removed, preventing oversized JSON arrays from creating unbounded view trees.
- Added a pure JVM test for collection trimming.

## 2026-12-31 — platform gamepad ownership synchronization

- Generic gamepad device ownership and active `PlatformGamepad` replacement are now synchronized, with volatile publication for readers. A disconnect callback cannot race a backend replacement and tear down a newly installed gamepad.

## 2026-12-31 — VOID JSON codec across layout versions

- Both current-layout deserialization and v2's model-object conversion now use `VoidJson.GSON`; the legacy converter retains Android `org.json` only for the v1/v2 structural traversal that still depends on its array/object API.

## 2026-12-31 — generic gamepad teardown on Activity destruction

- `VoidGameActivity.onDestroy()` now clears a generic Platform Gamepad before ending the runtime game session, allowing pressed inputs to be released while the session is still available and preventing a stale Choreographer/input listener from surviving the Activity.
- Direct GLFW/SDL gamepad adapters remain owned by their native backend lifecycle.

## 2026-12-31 — malformed layout exception boundary

- The converter now rethrows intentional `JsonSyntaxException` validation errors and wraps unexpected runtime failures from malformed legacy/current structures as `JsonSyntaxException`. Callers can reject corrupt local layouts consistently instead of leaking unchecked parser exceptions into the editor/game UI.

## 2026-12-31 — bitmap decode exception normalization

- The VOID bitmap decoder now wraps malformed-data runtime failures from `BitmapFactory` as `IOException`, releasing the reserved aggregate pixel budget when decode fails. Invalid image entries therefore follow the same controlled archive error path as other I/O failures.

## 2026-12-31 — export archive pre-publication validation

- Control-layout export now validates the completed temporary archive with the same ZIP entry-count, path, compressed/expanded size and required-layout checks used by import before the atomic file-store publish. An oversized or malformed export cannot replace a previously working layout.

## 2026-12-31 — archive/decoder entry-limit alignment

- Non-`layout.json` archive entries are now capped at 8 MiB, matching the VOID bitmap decoder's per-entry input limit. Export preflight therefore cannot publish an archive that the loader would later reject solely because an image entry exceeded the decoder cap.
- Added a focused validator test for the bitmap-entry limit.

## 2026-12-31 — export-side decoded bitmap budget

- Before writing a ZIP layout, `LayoutBitmaps.storeZip` now validates each retained Bitmap's recycled state, dimensions and aggregate decoded pixel footprint using the same session budget as the loader. A layout that exceeds the 16 Mi-pixel archive budget is rejected before publication, rather than being saved successfully and rejected on its next load.

## 2026-12-31 — raw JSON import size bound

- Raw JSON layouts are now capped at 1 MiB before Gson parsing. Bitmap-bearing layouts use ZIP archives with separately bounded JSON and bitmap entries; a 1 MiB metadata budget is ample for the supported 256-control schema while limiting deeply nested/oversized raw JSON input.

## 2026-12-31 — legacy conversion sanitizer integration

- v1 and v2 conversion now run the same VOID sanitizer before returning their normalized v9 model. Malformed sizes, key arrays, opacity/stroke/radius values, formulas, oversized collections and invalid drawer orientation are filtered/normalized before import verification accepts the document.

## 2026-12-31 — control stroke-width bound

- Sanitization now caps stroke width at 128 dp in addition to rejecting negative/non-finite values, preventing malformed persisted data from requesting extreme stroke geometry. Added pure policy coverage.

## Agent 03 — current boundary and remaining validation (2026-12-31)

VOID-owned controls infrastructure now includes the layout converter/sanitizer, filename policy, atomic file store, archive preflight validator, bounded bitmap decoder, gamepad-map repository, mapper lifecycle, pointer-capture adapter and input-listener teardown.

The following runtime/model components remain in legacy namespaces and have **not** been rewritten as independent VOID implementations: `ControlLayout`, `ControlData`, `ControlDrawerData`, `ControlJoystickData`, `CustomControls`, `LayoutBitmaps`, `Gamepad`, `GamepadMap`, `GamepadDataProvider`, `Platform`, `Tools` and `CallbackBridge`. They are currently retained as compatibility/runtime dependencies; the VOID-owned layer validates and delegates to them. The direct GLFW/SDL gamepad implementations are not replaced by Agent 03.

Remaining acceptance work: finish the latest Java unit-test workflow after the parser/sanitizer test-harness correction; complete the current Android APK/emulator workflow; test v1/v2 and v3–v9 real layout fixtures; verify import/export with bitmap-bearing layouts; and perform physical touchscreen, mouse/pointer-capture and gamepad connect/disconnect/reconnect testing. No physical-device validation is claimed.

## 2026-12-31 — Java CI confirmation

- GitHub Actions run **52975616976** (`VOID Java Unit Tests`) completed with **success** on commit `3dac029a688a1e6314c198bf7c01abaf2f32bd9f`. The unit-test task and report upload both passed.
- This validates the converter/sanitizer test-harness corrections and the controls tests present at that commit. The later 128 dp stroke-width bound and its test were committed after this run and still require the newest queued Java run.

## 2026-12-31 — Android CI JVM fixture correction

- The integrated Android workflow reached `:app_void:testFullDebugUnitTest` and reported 1 failure out of 286 tests. The failing case attempted to deserialize a v8 JSON fixture containing null entries for all three legacy model lists; Gson's reflective adapter initialization touched Android-backed legacy model classes under the plain JVM test environment (`ExceptionInInitializerError`).
- Removed that converter-level fixture because it did not exercise the conversion policy independently of Android framework initialization. Null-entry sanitation remains covered directly by `VoidControlLayoutSanitizerTest.removesNullEntriesFromAllCollections`, which constructs the model in the Android test environment used by the Java workflow.
- The integrated APK/emulator stages were skipped because the utility unit-test task failed. A fresh workflow must validate the correction before any Android build/emulator result is claimed.

## 2026-12-31 — post-migration layout policy enforcement

- The v3–v8 converter now runs the VOID sanitizer again after applying version-specific migrations. This is necessary because v3/v4 stroke-width conversion and v6/v7 geometry normalization can change derived dimensions/properties after the initial input validation.
- Reapplying the same policy after migration prevents converted values from bypassing the 128 dp stroke-width and dimension/formula bounds before the model reaches the editor/runtime.
- Java CI for the preceding test-fixture correction was still running at the time of this commit; this post-migration guard requires the next Java workflow run. Real legacy fixtures and device regression remain pending.

## 2026-12-31 — gamepad reconnect and null-adapter hardening

- `VoidGameView` now discards the cached generic gamepad on `onInputDeviceChanged`, not only on removal. Android can keep a device ID while refreshing its reported axes/capabilities; the next input event now constructs a fresh adapter.
- `VoidGamepadMapperFragment` applies the same rule to the mapper instance, avoiding a stale `InputDevice` snapshot after controller mode changes/reconnects.
- `VoidGameView` now re-reads the platform adapter after requesting generic creation and checks it before dispatch. Minimal/headless startup may deliberately decline adapter creation; previously the event path could dereference null in that state.
- Java CI on `25031fa4e6e35a8b930ec396dbdb23a269083b34` completed successfully. Android emulator QA on `7598016c3ac3ac7380054d66ff137e2fe61f83f5` installed both APKs but failed its final loading-preview assertion; the screenshot was captured at 1920x1080. This is a QA harness/preview investigation item, not proof of a production launcher crash. Native Provider Host CI failure at `91b466ec...` is in the Agent 01/02 native patch boundary and is not modified by Agent 03.
- These latest input changes require the next Java workflow run. Physical controller testing remains pending.

## 2026-12-31 — legacy import and gamepad dispatch fixes

- The v1 layout converter now tolerates absent `dynamicX`/`dynamicY` and uses legacy `x`/`y` fallback instead of throwing before the fallback can execute. Optional v1 properties now receive safe defaults; `scaledAt` defaults to 100 when omitted. Invalid resulting geometry/formulas still pass through the normal sanitizer and are rejected/removed.
- Added converter boundary tests for non-object roots, malformed version values, and layouts newer than schema v9.
- Generic gamepad dispatch now rejects source-marked events with no `InputDevice` descriptor and checks the platform adapter after creation, preventing null dereferences during minimal startup.
- Device capability-change callbacks now invalidate stale gamepad adapters in both game input and the mapper.
- Java validation for these changes is pending on the current `void-launcher` branch. The previously completed Java suite passed at commit `25031fa4`; the Android emulator's last run installed the old and new APKs but the QA preview check raced process startup (the ActivityManager showed the preview as resumed while the app process was still attaching, and the screenshot was the splash screen without the QA marker). The emulator assertion needs a startup-readiness wait; no production crash was established by that result.

## 2026-12-31 — persistence and legacy parser hardening

- `VoidGamepadMapRepository.save()` now refuses incomplete maps and refuses to move/replace a non-regular destination (such as a directory). Added regression tests for both cases.
- Added schema-boundary tests for malformed JSON version fields, non-object roots, and future layout versions. Corrected Java fixture escaping before the test commit.
- v1 migration now handles missing formula fields and optional historical button properties with safe defaults; legacy coordinates are allowed to populate missing formulas.
- Current validation should be read from the newest workflow run on the branch; earlier Java success at `25031fa4` predates these additional changes. No new APK or release was published.

## 2026-12-31 — editor first-layout timing

- `VoidCustomControlsActivity` now waits for `ControlLayout` to have a non-zero measured viewport before loading the default layout. This prevents legacy v1/v2 coordinate conversion from receiving a 0×0 viewport when the first `post()` runs before the initial layout pass.
- The one-shot layout callback is removed after loading and guarded against duplicate execution; it is also detached during Activity destruction.
- This change is included in the next Java unit-test run. UI measurement timing still needs emulator/device interaction validation.

## 2026-12-31 — CI correction note

- Java run `52980901874` failed at test-source compilation because the newly added JSON test literals still contained doubled backslashes (`\\"`) in the checked-out `b513477c` revision. Corrected the Java literals in commit `b13e582cd6acf50ac1d2fcfa4db74038ac36889b`; the current branch contains the corrected one-backslash Java escapes. The failure belongs to the earlier revision and must not be reported as the current HEAD's test result.
- Run `52981028835` checks the corrected tests plus gamepad-map persistence guards. Run `52981239172` is the newer run covering the editor measured-viewport change and duplicate-load guard. Confirm the newest applicable run before calling the changes validated.
