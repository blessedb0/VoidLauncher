<div align="center">

<img src="assets/void-banner.svg" width="100%" alt="VOID Laucher — Minecraft Java on Android">

[![Android CI](https://img.shields.io/github/actions/workflow/status/blessedb0/VoidLauncher/android.yml?branch=void-launcher&style=flat-square&label=Android%20CI)](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml)
[![Java tests](https://img.shields.io/github/actions/workflow/status/blessedb0/VoidLauncher/void-java-tests.yml?branch=void-launcher&style=flat-square&label=Java%20tests)](https://github.com/blessedb0/VoidLauncher/actions/workflows/void-java-tests.yml)
[![Stars](https://img.shields.io/github/stars/blessedb0/VoidLauncher?style=flat-square&label=stars)](https://github.com/blessedb0/VoidLauncher/stargazers)
[![License](https://img.shields.io/badge/license-LGPL--3.0-lightgrey?style=flat-square)](LICENSE)
[![Discord](https://img.shields.io/badge/Discord-Community-5865F2?style=flat-square&logo=discord&logoColor=white)](https://discord.gg/XZqdSvHgx6)

**Minecraft: Java Edition • Android • Open source**

[Português](README.md) · [Русский](README_RU.md) · [Downloads](https://github.com/blessedb0/VoidLauncher/releases) · [Discord](https://discord.gg/XZqdSvHgx6) · [Documentation](docs/README.md)

</div>

---

## About

**VOID Laucher** is an open-source project for installing, organizing and running Minecraft: Java Edition on Android devices. It combines a custom monochrome interface with instance-management tools and integrations required for the Java experience on mobile.

The VOID identity is minimal: black, white, neutral tones and clear navigation. The technical goal is to develop original implementations and architecture wherever practical, without removing required dependencies or ignoring license obligations.

> **Project status:** active development. Technical independence is ongoing, and compatibility varies by device, GPU, drivers, Android version, Minecraft version and selected components. A CI build or passing unit test is not equivalent to full device validation.

## Features

| Area | Capabilities |
| --- | --- |
| Instances | Minecraft instance and version management |
| Mod loaders | Installation flows for compatible loaders, including Fabric, Quilt and Forge |
| Content | Catalog and per-instance management for mods, modpacks, shaders and resource packs |
| Controls | Customizable touch controls |
| Platform | Android integration with runtimes and renderers |

Availability depends on the game version, device and selected components. Read the release notes before installing.

## Downloads and installation

### Published releases

Visit **[GitHub Releases](https://github.com/blessedb0/VoidLauncher/releases)** and read the release notes before installing. Do not assume the numerically newest version is suitable for every device.

### Development builds

1. Open [Android CI on GitHub Actions](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml?query=branch%3Avoid-launcher).
2. Select a successful completed run on the `void-launcher` branch.
3. Under **Artifacts**, download `app-debug` for the full variant.
4. Extract the ZIP and install the APK on Android.

The `app-debug-noruntime` variant does not include the Java runtime and is not recommended for most installations. Actions artifacts are temporary and may expire.

**Note:** development builds may contain regressions. Treat them as test builds, not stability guarantees. Install files only from this repository's official publications.

## Build from source

### Requirements

- Git with submodule support.
- JDK 17.
- Android SDK (compile SDK 36).
- Android NDK 29.0.14206865.
- The included Gradle Wrapper.

### Clone

```bash
git clone --recurse-submodules https://github.com/blessedb0/VoidLauncher.git
cd VoidLauncher
git checkout void-launcher
git submodule update --init --recursive
```

### Build a development APK

Linux/macOS:

```bash
./gradlew :app_void:assembleFullDebug
```

Windows:

```powershell
.\gradlew.bat :app_void:assembleFullDebug
```

Expected APK:

```
app_void/build/outputs/apk/full/debug/app_void-full-debug.apk
```

To build without the bundled runtime:

```bash
./gradlew :app_void:assembleNoruntimeDebug
```

## Screenshots

Official screenshots will be added once recent images are captured from an identified and validated build. The project avoids presenting mockups as real application screens.

## Community

<div align="center">

### Join the VOID community

Ask questions, share experiences, meet other users and follow development.

[**JOIN THE OFFICIAL DISCORD**](https://discord.gg/XZqdSvHgx6)

</div>

- [Community guide](docs/COMMUNITY_GUIDE.md)
- [Support and troubleshooting](SUPPORT.md)
- [Development roadmap](docs/ROADMAP.md)
- [Contributing](CONTRIBUTING_EN.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Security Policy](SECURITY.md)

If VOID is useful to you, consider starring the GitHub repository. It helps others discover the project; honest feedback and contributions matter even more.

## Technical documentation

- [Complete technical index](docs/README.md)
- [Independence status](docs/INDEPENDENCE_STATUS.md)
- [Independence audit](docs/INDEPENDENCE_AUDIT.md)
- [Native architecture map](docs/NATIVE_INDEPENDENCE_MAP.md)
- [External dependency inventory](docs/EXTERNAL_DEPENDENCIES.md)
- [Third-party provenance and licenses](docs/THIRD_PARTY_PROVENANCE.md)
- [Performance audit](docs/PERFORMANCE_OPTIMIZATION_AUDIT.md)
- [Engineering error and validation register](docs/ERRORS/README.md)

Engineering documents may contain hypotheses, active investigations and historical records. Always check the date, commit and validation result before treating a note as the current state.

## Repository structure

| Path | Responsibility |
| --- | --- |
| `app_void/` | Android application and primary integration |
| `assets/` | Project identity and public assets |
| `caciocavallo8/`, `caciocavallo17/` | Java compatibility Gradle modules |
| `forge_installer/` | Supporting Forge installer module |
| `openal_android/` | Android audio integration |
| `glfw/`, `mojoexec/`, `sdl/` | Native and platform component submodules |
| `third_party/` | External dependencies pinned to specific revisions |
| `.github/` | Workflows, issue templates, agents and automation |
| `docs/` | Architecture, audits, migrations and guides |

Submodules are independently versioned dependencies. Do not move, rename or replace them without updating and validating Git, Gradle, CMake and CI references.

## Report a problem

When the issue tracker is enabled, use the [GitHub issue forms](https://github.com/blessedb0/VoidLauncher/issues/new/choose). If it is unavailable, ask for support in the [official Discord](https://discord.gg/XZqdSvHgx6).

Include the VOID version/build, device model, Android version, Minecraft version, loader, renderer and reproducible steps. Remove tokens, passwords, account data and personal information from logs.

## Licensing, credits and trademarks

The codebase contains original implementations, adapted components and third-party libraries. Applicable copyright notices, license texts and attributions must remain with their respective components.

See [LICENSE](LICENSE), notices in `app_void/src/main/assets/licenses`, the [independence audit](docs/INDEPENDENCE_AUDIT.md) and the [external dependency inventory](docs/EXTERNAL_DEPENDENCIES.md).

Upstream projects and references include [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher) and [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher). These references acknowledge project origins and adapted components; they do not imply affiliation.

Minecraft is a trademark of Mojang Studios. VOID Laucher is not affiliated with, associated with or endorsed by Mojang Studios or Microsoft.
