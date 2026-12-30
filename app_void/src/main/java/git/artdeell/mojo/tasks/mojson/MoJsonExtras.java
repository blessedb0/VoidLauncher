package git.artdeell.mojo.tasks.mojson;

import git.artdeell.voidlauncher.version.VoidMinecraftMetadata;

/** @deprecated Use the VOID-owned Minecraft metadata access layer. */
@Deprecated
public final class MoJsonExtras {
    private MoJsonExtras() {
    }

    public static String normalizeVersionId(String versionString) {
        return VoidMinecraftMetadata.normalizeVersionId(versionString);
    }

    public static git.artdeell.mojo.JVersionList.Version getListedVersion(String versionString) {
        return VoidMinecraftMetadata.getListedVersion(versionString);
    }

    public interface DoneListener extends VoidMinecraftMetadata.DoneListener {
    }
}
