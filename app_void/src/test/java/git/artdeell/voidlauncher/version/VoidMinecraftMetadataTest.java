package git.artdeell.voidlauncher.version;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.instances.model.VoidInstance;
import git.artdeell.voidlauncher.state.VoidExtraKeys;
import git.artdeell.voidlauncher.state.VoidExtraStore;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class VoidMinecraftMetadataTest {
    @After
    public void clearState() {
        VoidExtraStore.removeValue(VoidExtraKeys.RELEASE_TABLE);
    }

    @Test
    public void normalizesLatestAliasesAndFindsListedVersions() {
        JVersionList manifest = new JVersionList();
        manifest.latest = new java.util.HashMap<>();
        manifest.latest.put("release", "1.21.1");
        manifest.latest.put("snapshot", "25w01a");
        JVersionList.Version release = new JVersionList.Version();
        release.id = "1.21.1";
        JVersionList.Version snapshot = new JVersionList.Version();
        snapshot.id = "25w01a";
        manifest.versions = new JVersionList.Version[]{release, snapshot};
        VoidExtraStore.setValue(VoidExtraKeys.RELEASE_TABLE, manifest);

        assertEquals("1.21.1", VoidMinecraftMetadata.normalizeVersionId(VoidInstance.VERSION_LATEST_RELEASE));
        assertEquals("25w01a", VoidMinecraftMetadata.normalizeVersionId(VoidInstance.VERSION_LATEST_SNAPSHOT));
        assertEquals(release, VoidMinecraftMetadata.getListedVersion("1.21.1"));
        assertNull(VoidMinecraftMetadata.getListedVersion("missing"));
    }

    @Test
    public void preservesInputWhenNoManifestIsAvailable() {
        assertEquals("custom-version", VoidMinecraftMetadata.normalizeVersionId("custom-version"));
        assertNull(VoidMinecraftMetadata.getListedVersion("custom-version"));
    }
}
