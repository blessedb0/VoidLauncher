# Third-party component provenance and license review

Updated: 2026-12-30

This inventory separates upstream components from VOID-authored integration code. A dependency is not considered VOID-owned merely because the app brands it as VOID.

| Component | Upstream repository / coordinates | Declared license / status | VOID action required |
|---|---|---|---|
| GLFW Android backend | `MojoLauncher/glfw`, pinned submodule commit `7a6c6ceb51f20cd0db84dec2914ac1a0237051f6` | Zlib | Keep copyright and license notices. Extract VOID-specific changes into a documented patch set or maintained fork. |
| MojoExec | `MojoLauncher/mojoexec`, pinned commit `9ec4b836e93900135bad823eaac16ebc81cf6b98` | MIT | Map API/JNI use, then replace the bridge incrementally with a VOID-owned implementation. Retain MIT notices for any reused code. |
| SDL | `libsdl-org/SDL`, pinned upstream commit `c63845bd49c5a7667d1de0f6134f85ed1ccc8889` | Zlib | Use the official upstream source and keep the SDL license. VOID's small Android controller integration is maintained as a patch in this repository. |
| LTW | `MojoLauncher/LTW`, pinned source commit `ec0e899247bf79e93159c9e63e01cad2a54449d4` | LGPL-3.0; root `LICENSE` verified | VOID CI now builds `:ltw:assembleRelease` from pinned source with a tracked vendor-branding patch and packages the license/notice. CI build is pending; source remains third-party and Mojo-hosted. Preserve corresponding-source and LGPL relinking obligations. |
| NoBlocklist | Historical `MojoLauncher/NoBlocklist` submodule | License not established; source was not copied | Removed from the VOID tree/build graph without redistributing its source. Normal Minecraft server blocklist behavior is restored. |
| CacioCavallo | `PojavLauncherTeam/caciocavallo@9ba6264d8c5d8d78060159256c1523fa8721b840` | GPL-2.0; source build | Built locally from pinned source; VOID patch changes the AWT library name and handles an optional internal type. Preserve GPL-2.0 source and notices; Android/device AWT validation remains pending. |
| CacioCavallo17 | `PojavLauncherTeam/caciocavallo17@d4553e56890cb0fedd76807725d468d054eb7df8` | GPL-2.0; source build | Built locally from pinned source. Preserve GPL-2.0 source and notices; Android/device AWT validation remains pending. |
| OpenAL Soft / Oboe | `kcat/openal-soft@dc7d7054a5b4f3bec1dc23a42fd616a0847af948`; `google/oboe@b15f5e39c01a7ada306d959e5129620b145fb8b4` | Upstream licenses retained in generated AAR | Mojo-hosted AAR coordinate replaced by local `:openal_android` source build. Four ABI libraries and license assets were inspected in a candidate APK; in-game audio/device validation remains pending. |
| Java 8 runtime | `MojoLauncher/android-openjdk-build-multiarch`, `rolling/jre8-pojav.zip`; observed source branch `buildjre8` HEAD `a0d811b6c5ebd251374751438ec8b635f0746ab4` | Fork repository has no declared root license; OpenJDK and included components retain separate obligations | Gradle pins SHA-256 `a97cf40dc2eb1e642c3b5188260d7c42908a8f603556cc52492bf29d03eab6b3`, matching release metadata. Upstream build uses NDK r10e and unpinned OpenJDK clones; keep current artifact until a legally reviewed, compatibility-tested VOID pipeline exists. |
| Portrait SDP / SSP (historical) | `PojavLauncherTeam/portrait-sdp` commit `ed33e89cbc7b8384ab19c064acf822a1e69de023`; `portrait-ssp` commit `6c02fd739b9dbe756073e5e519d89d4f2a4f7778` | MIT, copyright Intuit Inc. (verified from both LICENSE files) | Migrated to local VOID landscape fallback dimensions; full MIT notice retained in `app_void/src/main/assets/licenses/LICENSE-intuit-sdp-ssp`. No active Gradle dependency remains. |

## Important distinction

Independence does not mean deleting every third-party library or rewriting permissively licensed upstream projects solely to remove their names. GLFW, SDL, OpenAL, Java and AWT compatibility layers are legitimate third-party building blocks. VOID can become an independent product while correctly crediting and complying with their licenses.

The goal is to own the launcher architecture, native integration, patches, build pipeline, release artifacts and operational decisions. Upstream code may remain as a declared third-party dependency when technically and legally appropriate.

## Current conclusion

The project is not yet independent of MojoLauncher infrastructure or source. Mojo-hosted GLFW/MojoExec submodules, the Java 8 runtime artifact, and Java 17/21/25 runtime feed/signing trust remain active dependencies. LTW is now source-built from a pinned third-party revision in VOID CI (validation pending), not a Mojo-hosted prebuilt AAR. Cacio and OpenAL no longer resolve through Mojo-hosted Maven/JitPack artifacts. No license-sensitive code has been copied into VOID-owned files or removed based on guesswork.


## Follow-up source-tree inspection

A second inspection of the upstream repository trees found:

- `MojoLauncher/NoBlocklist` has no root `LICENSE`, `COPYING` or `NOTICE` file in the inspected default-branch tree, and the repository metadata does not expose an SPDX license. Its README/build files are not a substitute for a license grant. Treat its reuse/redistribution terms as **unverified** until the copyright holder provides a clear license or permission.
- `MojoLauncher/alsoft-android-aar` likewise has no root license/notice file in the inspected tree. The AAR artifact coordinate alone does not establish the license of the Android wrapper or the bundled native OpenAL Soft binaries. Obtain the exact source commit, upstream OpenAL Soft license notices, wrapper license and binary provenance before mirroring.
- `MojoLauncher/android-openjdk-build-multiarch` exposes a build script and README on the inspected `buildjre8` branch, but the downloadable rolling runtime still needs its exact source commit/build provenance and bundled OpenJDK notices tied to the archive checksum.

No unlicensed source has been copied into VOID as part of this audit. The NoBlocklist component was subsequently removed from the VOID tree without copying or redistributing its source.

## Migration acceptance criteria

A component is ready to leave the Mojo-hosted dependency path only when all of the following are true:

1. Exact source revision and build recipe are recorded.
2. License and all required notices are preserved in the distribution.
3. Build output is reproducible or has a recorded cryptographic digest and provenance.
4. Artifact is stored in a VOID-controlled location, or the project deliberately documents why an external upstream remains.
5. Gradle/CMake integration no longer resolves it through MojoLauncher infrastructure.
6. A full APK build succeeds and device tests cover the affected runtime path.

Until these conditions pass, do not mark that component as migrated.


## SDP/SSP resource migration (2026-12-25)

The launcher used only the default landscape fallback values from the two PojavLauncherTeam resource artifacts. Their Gradle scripts explicitly identify the default `values/` resources as the fallback used in landscape; all app activities are `sensorLandscape`. The generated portrait-specific resource folders therefore were not selected by the active launcher activities.

VOID replaced the resource artifacts with its own `void_scalable_dimensions.xml` fallback resource table. Existing resource names are retained to avoid disturbing XML/Java callers. The Intuit MIT notice is preserved in the app's license assets. The full source commits and migration rationale are recorded in `docs/EXTERNAL_DEPENDENCIES.md`.
