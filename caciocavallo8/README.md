# VOID CacioCavallo Java 8 modules

Source: `PojavLauncherTeam/caciocavallo` at
`9ba6264d8c5d8d78060159256c1523fa8721b840`.

This local Gradle project builds the upstream `cacio-shared` and
`cacio-androidnw` JARs. It preserves the upstream GPL-2.0 with Classpath
Exception license and embeds the source license notice in both generated
JARs. The XML library pack is compile-only, matching the upstream Maven
system-scope declaration.

The downstream patch changes the native AWT library lookup from
`libpojavexec_awt.so` to `libvoidawt.so`. The corresponding VOID-owned
native library is built by `app_void/src/main/jni/CMakeLists.txt`.
