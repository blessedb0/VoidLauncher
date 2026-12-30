package git.artdeell.voidlauncher.version;

import git.artdeell.mojo.JVersionList;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidVersionCatalogDownloaderTest {
    @Test
    public void parsesMinecraftVersionManifest() throws Exception {
        String json = "{"
                + "\"latest\":{\"release\":\"1.21.1\",\"snapshot\":\"25w01a\"},"
                + "\"versions\":[{\"id\":\"1.21.1\",\"type\":\"release\","
                + "\"url\":\"https://example.invalid/version.json\",\"sha1\":\"abc\",\"size\":123}]"
                + "}";

        JVersionList manifest = VoidVersionCatalogDownloader.parseManifest(json);

        assertEquals("1.21.1", manifest.latest.get("release"));
        assertEquals("25w01a", manifest.latest.get("snapshot"));
        assertEquals("1.21.1", manifest.versions[0].id);
        assertEquals("release", manifest.versions[0].type);
    }

    @Test(expected = VoidVersionCatalogDownloader.ManifestParseException.class)
    public void rejectsManifestMissingRequiredFields() throws Exception {
        VoidVersionCatalogDownloader.parseManifest("{\"latest\":{}}");
    }

    @Test(expected = VoidVersionCatalogDownloader.ManifestParseException.class)
    public void rejectsMalformedJson() throws Exception {
        VoidVersionCatalogDownloader.parseManifest("{broken");
    }
}
