# VOID Laucher — Documentation

Welcome to the technical documentation hub. This index separates user-facing resources, contributor guidance and engineering records so readers can find the right information without treating internal handoffs as product documentation.

## Start here

- [Main README — Português](../README.md)
- [README — English](../README_EN.md)
- [README — Русский](../README_RU.md)
- [Downloads and releases](https://github.com/blessedb0/VoidLauncher/releases)
- [Official Discord community](https://discord.gg/XZqdSvHgx6)
- [Support guide](../SUPPORT.md)
- [Community guide](COMMUNITY_GUIDE.md)
- [Development roadmap](ROADMAP.md)
- [Release process](RELEASE_PROCESS.md) — validation gates, APK naming and release-note structure.

## For contributors

- [Contribution guide — Português](../CONTRIBUTING.md)
- [Contribution guide — English](../CONTRIBUTING_EN.md)
- [Code of Conduct](../CODE_OF_CONDUCT.md)
- [Security Policy](../SECURITY.md)
- [Community outreach kit](COMMUNITY_OUTREACH.md)
- [GitHub repository settings checklist](GITHUB_REPOSITORY_SETTINGS.md) — maintainer-only settings that cannot be changed by README or issue-form commits.
- [Pull Request template](../.github/PULL_REQUEST_TEMPLATE.md)

## Project status and architecture

- [Independence status](INDEPENDENCE_STATUS.md) — engineering estimate and current ownership boundaries. Check its update date.
- [Independence audit](INDEPENDENCE_AUDIT.md) — inherited and VOID-owned implementation inventory.
- [Historical deep scan (2026-12-25)](INDEPENDENCE_DEEP_SCAN_2026-12-25.md) — dated snapshot; not the current source of truth.
- [Native independence map](NATIVE_INDEPENDENCE_MAP.md) — native components and integration boundaries.
- [External dependencies](EXTERNAL_DEPENDENCIES.md) — upstream components and build dependencies.
- [Third-party provenance](THIRD_PARTY_PROVENANCE.md) — source pins, licenses and attribution.
- [Android identity migration](ANDROID_IDENTITY_MIGRATION.md) — package identity and migration constraints.
- [Android package visibility audit](ANDROID_PACKAGE_VISIBILITY_AUDIT.md) — package visibility requirements.

## Runtime, graphics and platform

- [VOIDExec architecture](VOIDEXEC_ARCHITECTURE.md) — current ownership and remaining compatibility dependencies.
- [VOIDExec API contracts](VOIDEXEC_API.md) — native loader/provider contracts and limitations.
- [VOIDExec migration matrix](VOIDEXEC_MIGRATION_MATRIX.md) — component-by-component migration status.
- [MojoExec API map](MOJOEXEC_API_MAP.md) — inherited interfaces and consumers.
- [MojoExec pinned-source audit](MOJOEXEC_PINNED_SOURCE_AUDIT.md) — upstream source revision review.
- [MojoExec replacement specification](MOJOEXEC_REPLACEMENT_SPEC.md) — requirements for safe replacement.
- [GLFW migration analysis](GLFW_MIGRATION_ANALYSIS.md) — dependency and migration assessment.
- [Java runtime feed migration](JRE_RUNTIME_FEED_MIGRATION.md) — runtime distribution and update flow.
- [VOID Mesa migration](MESA_VOID_MIGRATION.md) — Mesa integration and ownership.
- [Dynamic loading screen specification](VOID_DYNAMIC_LOADING_SCREEN.md) — visual and lifecycle requirements.

## Performance

- [Performance optimization audit](PERFORMANCE_OPTIMIZATION_AUDIT.md) — measured/identified bottlenecks and optimization constraints.
- [LTW performance audit](LTW_PERFORMANCE_AUDIT.md) — EGL, upload/readback and integration review.

## Error tracking and quality assurance

- [Central error register](ERRORS/README.md) — status vocabulary, evidence and closure rules.
- [Error register](ERRORS/ERROR_REGISTER.md) — tracked defects and validation evidence.

These records are engineering material. A status such as FIXED_UNVERIFIED is not the same as RESOLVED. Check the exact source commit and the required test/device evidence.

## Engineering handoffs and agent logs

The following files are maintainer/engineering handoffs, not user guides. They may contain temporary findings, active hypotheses and historical snapshots. Always refresh the branch and CI before relying on them.

- [Agent 2 progress](AGENT_2_PROGRESS.md)
- [Agent 3 progress](AGENT_3_PROGRESS.md)
- [Agent 4 progress](AGENT_4_PROGRESS.md)
- [Agent 5 progress](AGENT_5_PROGRESS.md)
- [Agent 6 progress](AGENT_6_PROGRESS.md)
- [Agent 7 progress](AGENT_7_PROGRESS.md)
- [Agent 8 progress](AGENT_8_PROGRESS.md)
- [Agent 9 progress](AGENT_9_PROGRESS.md)
- [Agent 10 progress](AGENT_10_PROGRESS.md)
- [Agent 10 master mission](AGENT_10_MASTER_PROMPT.md)
- [Session handoff](SESSION_HANDOFF.md)
- [Project guide for assistants](CHATGPT_PROJECT_GUIDE.md)
- [Team resources](team/)

## How to read the records

- The latest commit on the official development branch is the source of truth for code.
- Engineering documents are snapshots unless their update date and commit are current.
- Specifications describe intended behavior; they do not prove implementation.
- Unit tests, native host tests, Android builds, emulator checks and physical-device/game tests are different validation levels.
- Never infer performance gains, compatibility or release readiness without corresponding evidence.
- Preserve upstream licenses and notices when modifying dependencies.
