<div align="center">

<img src="assets/void-mark.svg" width="88" alt="Void Laucher">

# Void Laucher

**Minecraft: Java Edition • Android**

An Android launcher for Minecraft Java, with its own visual identity, instance management and a mobile-focused experience.

[Português](README.md) · [Documentation](docs/README.md) · [Downloads](#downloads) · [Build](#development) · [Licensing](#licensing) · [Independence](docs/INDEPENDENCE_STATUS.md) · [Performance](docs/PERFORMANCE_OPTIMIZATION_AUDIT.md) · [Contributing](CONTRIBUTING_EN.md) · [Community](docs/COMMUNITY_OUTREACH.md)

[![Android CI](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml/badge.svg?branch=void-launcher)](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml)
[![Main branch](https://img.shields.io/badge/branch-void--launcher-white)](https://github.com/blessedb0/VoidLauncher/tree/void-launcher)
[![License](https://img.shields.io/badge/license-LGPL--3.0-lightgrey.svg)](LICENSE)

</div>

---

## Overview

**Void Laucher** is an Android project for installing, organizing and running Minecraft: Java Edition on mobile devices. Its interface uses a monochrome visual language focused on clarity, quick navigation and customization.

The codebase combines original VOID implementations, adapted code from earlier projects and third-party libraries. Technical independence is ongoing; each component retains its applicable credits and license obligations.

## Features

- Minecraft instance and version management.
- Compatible loader installation, including Fabric, Quilt and Forge.
- Integrated catalog for mods, modpacks, shaders and resource packs.
- Per-instance installed-content management.
- Customizable touch controls.
- Android renderer and runtime integration.

Compatibility depends on Minecraft version, device, GPU, drivers and selected components. Not every combination is supported.

## Downloads

**Published versions:** visit [Releases](https://github.com/blessedb0/VoidLauncher/releases) and choose the APK for the version you want.

**Testing builds:**
1. Open [GitHub Actions](https://github.com/blessedb0/VoidLauncher/actions/workflows/android.yml?query=branch%3Avoid-launcher).
2. Select the latest run with **Success** on the `void-launcher` branch.
3. Under **Artifacts**, download `app-debug` for the full APK.
4. Extract the ZIP and install the APK on Android.

The `app-debug-noruntime` variant does not include the Java runtime and is not recommended for most installations. Actions artifacts are temporary and may expire.

Only install APKs published by this repository. Test builds may contain bugs and should not be considered stable releases.

## Development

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

### Build the development APK

Linux/macOS:

```bash
./gradlew :app_void:assembleFullDebug
```

Windows:

```powershell
.\gradlew.bat :app_void:assembleFullDebug
```

Output:

```
app_void/build/outputs/apk/full/debug/app_void-full-debug.apk
```

Build without the bundled runtime:

```bash
./gradlew :app_void:assembleNoruntimeDebug
```

## Repository layout

| Path | Responsibility |
| --- | --- |
| `.github/` | Workflows, issue templates and automation scripts |
| `app_void/` | Android application and primary integration |
| `assets/` | Project identity and resources |
| `caciocavallo8/`, `caciocavallo17/` | Java compatibility Gradle modules |
| `forge_installer/` | Supporting Forge installer module |
| `openal_android/` | Android audio integration; contains OpenAL Soft and Oboe submodules |
| `glfw/`, `mojoexec/`, `sdl/` | Git submodules for native and platform components |
| `third_party/` | Additional upstream submodules pinned to specific revisions |
| `gradle/`, `gradlew*` | Gradle Wrapper |
| `docs/` | Architecture, audits, migrations, performance and development guides |

Git submodules are independently versioned dependencies. Do not move, rename or replace them without updating `.gitmodules`, `settings.gradle`, native scripts and workflows together. The presence of an upstream component does not mean it has already been replaced by an original VOID implementation.

Start with the [technical documentation index](docs/README.md) to find the relevant project guide.

## Bug reports

Open an [Issue](https://github.com/blessedb0/VoidLauncher/issues) and include the device model, Android version, VOID build, Minecraft version, loader and reproducible steps. Remove tokens, passwords, email addresses and personal data from logs.

## Community and contributions

Want to help? Read the [contribution guide](CONTRIBUTING_EN.md) and the [community outreach kit](docs/COMMUNITY_OUTREACH.md). Use repository Issues when they are enabled. Reproducible technical reports and reviewed contributions matter more than artificial engagement.

## Licensing and credits

This project still contains adapted components and external dependencies. Applicable copyright notices, license texts and attributions must remain with their respective components.

See [LICENSE](LICENSE), notices in `app_void/src/main/assets/licenses`, the [independence audit](docs/INDEPENDENCE_AUDIT.md) and the [external dependency inventory](docs/EXTERNAL_DEPENDENCIES.md).

Upstream projects and references:
- [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher)
- [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher)

Minecraft is a trademark of Mojang Studios. Void Laucher is not affiliated with, associated with or endorsed by Mojang Studios or Microsoft.
