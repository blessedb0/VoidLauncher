# VOID Laucher — Central Error Watch

This directory is the canonical, continuously maintained error register for the VOID Laucher project.

## Mandatory reading order for every agent

1. Read `docs/ERRORS/README.md`.
2. Read the complete `docs/ERRORS/ERROR_REGISTER.md`.
3. Read `docs/AGENT_1_PROGRESS.md` through `docs/AGENT_9_PROGRESS.md` where present; absence of a file is not proof of inactivity.
4. Read the latest relevant CI workflow runs, job logs, artifacts, crash reports, emulator screenshots, Logcat captures, and current branch source.
5. Re-check this directory before every implementation batch and before declaring a task complete.

## Files

- `ERROR_REGISTER.md`: current known defects, regressions, historical failures, evidence, owners, status and closure requirements.
- `../AGENT_10_MASTER_PROMPT.md`: full mission and operating contract for Agent 10.

## Update protocol

The register is a live engineering record, not a one-time checklist.

- Add every new compiler error, failing test, crash, ANR, missing asset/library, packaging problem, emulator failure, runtime failure, UI regression, failed game launch, and relevant user report.
- Preserve the exact source SHA, workflow/run ID, job/step, file and line, device/ABI/Android version, reproduction conditions, first causal stack/log excerpt, and evidence links where available.
- Separate confirmed application defects from infrastructure/runner/emulator failures and from inconclusive observations.
- Keep historical entries. Never silently delete a failure; mark it RESOLVED only after the fix is present on the current branch and the relevant regression test/validation passes.
- When a new report changes the understanding of an existing issue, append an update to that entry with timestamp, evidence and current status.
- Record duplicate symptoms under one root-cause issue when evidence proves they share a cause; preserve all affected run IDs.
- Do not invent stack traces, test results, device outcomes, artifact URLs or agent activity.
- Use UTC timestamps and exact commit SHAs, not only abbreviated hashes.

## Status vocabulary

- `OPEN`: confirmed or strongly evidenced defect without a verified fix.
- `INVESTIGATING`: evidence gathered; root cause not established.
- `FIXED_UNVERIFIED`: source change exists but required regression validation has not passed.
- `VALIDATING`: fix is being tested on a named current SHA.
- `RESOLVED`: fix and required regression validation passed.
- `BLOCKED_EXTERNAL`: validation cannot proceed because a required external service, device, artifact or credential is unavailable; record a workaround and owner.
- `INFRA_FAILURE`: runner/network/emulator infrastructure failure; do not classify as an application defect unless app evidence proves it.
- `DUPLICATE`: linked to another issue with the same demonstrated root cause.

## Definition of done

An issue is not resolved because code compiles, a test was added, a workflow was queued, or an agent says it is done. Resolution requires:

1. The fix exists on the current `void-launcher` branch.
2. A targeted regression test reproduces the old failure and passes with the fix, where practical.
3. The relevant full test/build workflow passes on the exact fix SHA.
4. Runtime/UI/emulator/device validation is completed when the failure occurs at runtime.
5. No adjacent regression is introduced.
6. Evidence and closure rationale are recorded here and in the responsible agent's progress log.

No APK may be called release-ready until the release candidate passes the agreed integrated gates, and no physical-device behavior may be claimed from a host test or emulator-only result.
