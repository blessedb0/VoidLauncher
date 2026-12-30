# Agent 03 — Controls progress

## 2026-12-30 — bounded import archive validation

- Added `VoidControlLayoutImportValidator` to preflight imported ZIP control layouts before the existing parser decodes the archive.
- Limits: 25 MiB compressed source, 25 MiB aggregate expanded bytes, 16 MiB per entry, 16 MiB for `layout.json`, and 128 entries.
- Requires a non-empty `layout.json`; rejects duplicate names, absolute/traversal-like names and oversized expanded content.
- Updated `VoidImportControlActivity` to invoke the preflight and reserve the destination filename atomically before publishing the temporary import.
- Added JVM coverage for accepted archives, expanded-size overflow, oversized JSON, missing layout metadata, excessive entries and traversal-like names.
- No build or test is claimed as passed. The CI runs for this commit were queued at the time of the update.
- Remaining audit targets: bitmap decoded-dimension limits, slow-provider cancellation and lifecycle behavior, export/share flow, legacy editor/data model ownership, old-layout compatibility and device regression.
