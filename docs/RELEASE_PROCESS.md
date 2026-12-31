# VOID Laucher — Release Process

This guide standardizes future release preparation. It does not authorize publishing a release, changing version numbers or replacing existing release assets.

## Release principles

- Publish only after the release candidate passes the required validation gates.
- Use the exact source commit that was tested.
- Never describe a debug artifact as a stable release.
- Keep historical releases and tags intact; do not silently replace old assets.
- Preserve licensing notices and third-party attributions.
- Clearly document known limitations and device/renderer compatibility boundaries.

## Suggested release presentation

- Release title: `Void Laucher X.Y.Z`
- Attach the tested full-runtime APK.
- If a no-runtime APK is intentionally offered, label it clearly as an advanced/alternate variant.
- Use consistent asset names:
  - `VoidLaucher-X.Y.Z-full.apk`
  - `VoidLaucher-X.Y.Z-noruntime.apk`
- Do not use these names for files until the exact APK variant has been inspected and verified.

Keep the existing tag convention unless the maintainer explicitly approves a migration. Do not rewrite historical tags.

## Required validation record

Record the exact commit SHA and links/results for each applicable gate:

1. Java unit tests.
2. Native provider/adapter tests.
3. Integrated Android/NDK APK build.
4. APK manifest, package/version and signing checks.
5. Required JNI exports and native libraries for every supported ABI.
6. APK structure/alignment and dependency/license audit.
7. Emulator installation and navigation checks.
8. Physical-device startup, instance selection, renderer initialization and Minecraft launch.
9. Regression checks for audio, controls, storage, authentication and existing installations.

A skipped gate must be marked NOT RUN or BLOCKED, never PASS. Host tests do not prove Android runtime behavior; emulator checks do not prove behavior on every physical device.

## Release notes structure

Every release description should contain:

- Summary of the release.
- User-visible changes.
- Bug fixes.
- Compatibility notes and known limitations.
- Exact source commit.
- Validation evidence and any tests not performed.
- APK variant descriptions and SHA-256 checksums.
- Installation/update notes, including data migration warnings when applicable.
- Third-party notices or licensing changes, if relevant.

## GitHub-generated notes

The repository's `.github/release.yml` groups pull requests by enhancement, bug fix, documentation and accessibility labels. Review generated notes manually before publishing; generated text is not a substitute for a maintainer's validation summary.

## Publishing authority

Creating a release is a maintainer action and must happen only after the user/maintainer authorizes publication and confirms the tested APK. This documentation change does not create or modify any release.
