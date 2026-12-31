# VOID Laucher — Development Roadmap

This roadmap communicates current areas of work. It is not a promise of delivery dates, compatibility or release contents. Priorities may change when testing reveals a stability or security issue.

## Current focus — stability and verification

- Resolve and revalidate reported startup, navigation, instance-selection and game-launch defects.
- Keep Java, native and integrated Android validation separate and traceable to exact commits.
- Verify JNI exports, packaged native libraries and ABI consistency in generated APKs.
- Complete Android 15 navigation, renderer and launch checks on available emulator/device targets.
- Do not label a build stable or release-ready until the relevant gates pass.

## Independence — gradual, compatibility-first migration

- Move active application and runtime responsibilities behind VOID-owned contracts.
- Reduce inherited namespace and Android identity coupling with a planned data migration.
- Replace MojoExec/GLFW integration points only after every consumer and fallback is understood.
- Continue auditing Java runtime distribution, native loading, graphics and third-party provenance.
- Preserve existing installations, JNI contracts, license notices and required compatibility adapters until safe removal is demonstrated.

## Product experience

- Keep the monochrome VOID identity consistent across portrait and landscape layouts.
- Improve onboarding, installation instructions, error messages and accessibility.
- Publish real screenshots and demonstrations after the corresponding UI is available and verified.
- Preserve visual quality; performance work must be evidence-based and must not silently lower Minecraft graphics settings.

## Community and open source

- Maintain Portuguese and English project documentation.
- Make bug reports and contribution expectations clear.
- Use the official Discord for community discussion and GitHub for source, code review and release artifacts.
- Welcome reproducible bug reports and focused pull requests.
- Build reputation through useful releases, transparent engineering and real user feedback—not artificial stars or engagement.

## How progress is verified

A roadmap item is considered complete only when the implementation is present on the official development branch, relevant tests pass on the exact commit, required integration/device checks are recorded, and known limitations are documented. A design note or passing unit test alone is not proof of end-to-end completion.
