# VOID Laucher — Community Guide

Welcome to the VOID Laucher community. This page is the starting point for users, testers and contributors.

## Official spaces

- **Discord community:** https://discord.gg/XZqdSvHgx6
- **Source code:** https://github.com/blessedb0/VoidLauncher
- **Releases:** https://github.com/blessedb0/VoidLauncher/releases
- **Development builds:** https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml
- **Technical documentation:** [docs index](README.md)
- **Contribution guide (Português):** [CONTRIBUTING.md](../CONTRIBUTING.md)
- **Contribution guide (English):** [CONTRIBUTING_EN.md](../CONTRIBUTING_EN.md)

## Where to start

**New user:** read the installation/download section in the main README, check the release notes and ask general usage questions in the Discord community.

**Tester:** when reporting a problem, include the exact VOID build, Android version, device model, Minecraft version, loader and renderer. Describe the shortest reproducible sequence. Attach logs only after removing tokens, passwords, account identifiers and personal information.

**Contributor:** read the contribution guide before opening a pull request. For architecture-sensitive changes, discuss the proposal with maintainers first. Keep changes focused and include validation evidence.

## Bug reports

A useful bug report contains:

1. Exact app version/build and source commit when known.
2. Device model, Android version and CPU architecture.
3. Minecraft version and mod loader.
4. Renderer/runtime selection, if relevant.
5. Reproduction steps and expected versus actual behavior.
6. A sanitized log or screenshot, if it helps reproduce the issue.

Do not post authentication tokens, passwords, private account data, signing keys or personal information. Do not share private crash dumps publicly before checking their contents.

The repository currently uses structured issue templates, but GitHub Issues availability depends on repository settings. If the issue tracker is unavailable, use the official Discord invite for community support; do not assume a Discord message is a confirmed engineering ticket.

## Community standards

- Be respectful and constructive.
- Critique code and behavior, not people.
- Search existing discussions before repeating a question.
- Do not spam invitations, repost the same promotion or demand stars.
- Never buy stars, use bots, create fake accounts or fabricate testimonials.
- Do not promise compatibility, FPS gains or release dates without evidence.
- Respect upstream projects, licenses and attribution.
- Keep security reports private until maintainers can investigate.

## Project transparency

VOID is an actively developed project. Its repository includes VOID-owned implementations, adapted components and third-party dependencies. Technical independence is ongoing; the project does not claim that every inherited component has already been replaced.

A successful unit-test run does not by itself prove that an APK works on every Android device. Build, emulator, physical-device and in-game validation are different evidence levels. Public claims must match the validation actually completed.
