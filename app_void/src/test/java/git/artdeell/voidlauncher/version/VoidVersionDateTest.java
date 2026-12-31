package git.artdeell.voidlauncher.version;

import git.artdeell.voidlauncher.version.compat.VoidLegacyVersionInfoAdapter;

import git.artdeell.mojo.JVersionList;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class VoidVersionDateTest {
    @Test
    public void parsesMinecraftIsoReleaseTimestamps() throws Exception {
        Date date = VoidVersionDate.parseReleaseDate("2011-06-07T22:00:00+00:00");
        assertTrue(VoidVersionDate.dateBefore(date, 2011, 6, 8));
        assertNull(VoidVersionDate.parseReleaseDate(null));
    }

    @Test
    public void resolvesOriginalParentReleaseDateForInheritedVersions() throws Exception {
        File gameDirectory = temporaryDirectory("void-release-date");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"releaseTime\":\"2020-01-02T10:00:00+00:00\"}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"releaseTime\":\"2026-01-02T10:00:00+00:00\"}");
        JVersionList.Version child = VoidLegacyVersionInfoAdapter.load(gameDirectory, "child", true);

        Date originalDate = VoidVersionDate.getOriginalReleaseDate(gameDirectory, child);

        assertTrue(VoidVersionDate.dateBefore(originalDate, 2021, 0, 1));
    }

    @Test
    public void resolvesOriginalReleaseDateFromVoidOwnedVersionModel() throws Exception {
        File gameDirectory = temporaryDirectory("void-release-date-model");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"releaseTime\":\"2020-01-02T10:00:00+00:00\"}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"releaseTime\":\"2026-01-02T10:00:00+00:00\"}");
        VoidMinecraftVersion child =
                VoidVersionInfoResolver.loadVoid(gameDirectory, "child", true);

        Date originalDate = VoidVersionDate.getOriginalReleaseDate(gameDirectory, child);

        assertTrue(VoidVersionDate.dateBefore(originalDate, 2021, 0, 1));
    }

    private static void writeVersion(File gameDirectory, String versionId, String json)
            throws IOException {
        File directory = new File(new File(gameDirectory, "versions"), versionId);
        if (!directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Unable to create version fixture directory");
        }
        try (FileOutputStream output = new FileOutputStream(new File(directory, versionId + ".json"))) {
            output.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static File temporaryDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary test directory");
        }
        return directory;
    }
}
