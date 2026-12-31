package git.artdeell.voidlauncher.version;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.instances.model.VoidInstance;
import git.artdeell.voidlauncher.state.VoidExtraKeys;
import git.artdeell.voidlauncher.state.VoidExtraStore;

import java.io.File;

/** VOID-owned access to the currently loaded Minecraft version manifest. */
public final class VoidMinecraftMetadata {
    private VoidMinecraftMetadata() {
    }

    public static JVersionList getManifest() {
        return (JVersionList) VoidExtraStore.getValue(VoidExtraKeys.RELEASE_TABLE);
    }

    public static String normalizeVersionId(String versionId) {
        JVersionList manifest = getManifest();
        if (manifest == null || manifest.versions == null) return versionId;
        if (VoidInstance.VERSION_LATEST_RELEASE.equals(versionId)) {
            versionId = manifest.latest == null ? null : manifest.latest.get("release");
        } else if (VoidInstance.VERSION_LATEST_SNAPSHOT.equals(versionId)) {
            versionId = manifest.latest == null ? null : manifest.latest.get("snapshot");
        }
        return versionId;
    }

    public static JVersionList.Version getListedVersion(String normalizedVersionId) {
        if (normalizedVersionId == null || normalizedVersionId.trim().isEmpty()) return null;
        JVersionList manifest = getManifest();
        if (manifest == null || manifest.versions == null) return null;
        for (JVersionList.Version version : manifest.versions) {
            if (version != null && normalizedVersionId.equals(version.id)) return version;
        }
        return null;
    }

    public interface DoneListener {
        void onDownloadDone(File[] classpath);
        void onDownloadFailed(Throwable throwable);
    }
}
