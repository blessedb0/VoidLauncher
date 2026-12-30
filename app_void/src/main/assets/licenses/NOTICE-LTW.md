# LTW source and modification notice

VOID includes the Large Thin Wrapper (LTW) Android shared library.

- Upstream project: https://github.com/MojoLauncher/LTW
- Exact source revision used by the VOID Android workflow: https://github.com/MojoLauncher/LTW/tree/ec0e899247bf79e93159c9e63e01cad2a54449d4
- License: GNU Lesser General Public License, version 3.0 (LGPL-3.0). See `LICENSE-LTW-LGPL-3.0` in this directory.
- VOID modification: the `GL_VENDOR` string in `ltw/src/main/tinywrapper/main.c` is changed from `MojoLauncher` to `Void Laucher`. The complete patch is tracked at `app_void/src/main/jni/patches/ltw-void-branding.patch` in the VOID source repository.
- Build recipe: `./gradlew --no-daemon :ltw:assembleRelease`, using Android NDK 28.2.13676358. The VOID workflow checks out the exact revision above, applies the tracked patch and builds the AAR.

LTW is third-party software; it is not represented as authored by VOID. The upstream source revision and VOID patch are provided so the corresponding modified source can be obtained and reconstructed. Preserve the LGPL-3.0 terms and notices when redistributing the application. The source-build process does not remove the upstream project's compatibility limitations: its README states that LTW is primarily intended for MojoLauncher usage and may not behave well in other environments.
