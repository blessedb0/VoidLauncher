# VOID CacioCavallo Java 17+ module

Source: `PojavLauncherTeam/caciocavallo17` at
`d4553e56890cb0fedd76807725d468d054eb7df8`.

This local Gradle project builds the upstream `cacio-shared` and
`cacio-tta` sources into the fat-JAR shape used by the upstream Maven
assembly. It preserves the GPL-2.0 with Classpath Exception license and
embeds the source license notice in the generated JAR.

The downstream patch changes the native AWT library lookup from
`libpojavexec_awt.so` to `libvoidawt.so`. The corresponding VOID-owned
native library is built by `app_void/src/main/jni/CMakeLists.txt`.
