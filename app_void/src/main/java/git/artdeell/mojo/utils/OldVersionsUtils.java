package git.artdeell.mojo.utils;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.version.VoidMinecraftCompatibility;

/** @deprecated Use the VOID-owned Minecraft compatibility rules. */
@Deprecated
public final class OldVersionsUtils {
    private OldVersionsUtils() {
    }

    public static void selectOpenGlVersion(JVersionList.Version version) {
        VoidMinecraftCompatibility.selectOpenGlVersion(version == null ? null : version.time);
    }
}
