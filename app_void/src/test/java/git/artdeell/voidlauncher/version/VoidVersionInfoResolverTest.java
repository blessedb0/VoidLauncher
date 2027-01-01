package git.artdeell.voidlauncher.version;

import git.artdeell.voidlauncher.version.compat.VoidLegacyVersionInfoAdapter;

import git.artdeell.mojo.JVersionList;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

public class VoidVersionInfoResolverTest {
    @Test
    public void resolvesInheritedMetadataAndAppendsCustomGameArguments() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-inherit");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"mainClass\":\"base.Main\","
                        + "\"assets\":\"base-assets\",\"arguments\":{\"game\":[\"--width\",\"800\"]}}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"mainClass\":\"child.Main\",\"assets\":\"child-assets\","
                        + "\"arguments\":{\"game\":[\"--height\",\"600\"]}}");

        JVersionList.Version resolved = VoidLegacyVersionInfoAdapter.load(gameDirectory, "child");

        assertEquals("child", resolved.id);
        assertEquals("child.Main", resolved.mainClass);
        assertEquals("child-assets", resolved.assets);
        assertEquals(4, resolved.arguments.game.length);
        assertEquals("--width", resolved.arguments.game[0]);
        assertEquals("800", resolved.arguments.game[1]);
        assertEquals("--height", resolved.arguments.game[2]);
        assertEquals("600", resolved.arguments.game[3]);
    }

    @Test
    public void preservesParentValueWhenCustomVersionRepeatsAnArgumentKey() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-duplicate");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"arguments\":{\"game\":[\"--width\",\"800\"]}}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"arguments\":{\"game\":[\"--width\",\"1024\",\"--fullscreen\"]}}");

        JVersionList.Version resolved = VoidLegacyVersionInfoAdapter.load(gameDirectory, "child");

        assertEquals(3, resolved.arguments.game.length);
        assertEquals("--width", resolved.arguments.game[0]);
        assertEquals("800", resolved.arguments.game[1]);
        assertEquals("--fullscreen", resolved.arguments.game[2]);
    }

    @Test
    public void canSkipInheritanceForJvmArgumentInspection() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-skip");
        writeVersion(gameDirectory, "base", "{\"id\":\"base\",\"mainClass\":\"base.Main\"}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\",\"mainClass\":\"child.Main\"}");

        JVersionList.Version resolved = VoidLegacyVersionInfoAdapter.load(gameDirectory, "child", true);

        assertEquals("child", resolved.id);
        assertEquals("child.Main", resolved.mainClass);
        assertEquals("base", resolved.inheritsFrom);
    }

    @Test
    public void normalizesLegacyJavaVersionField() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-java");
        writeVersion(gameDirectory, "legacy",
                "{\"id\":\"legacy\",\"javaVersion\":{\"version\":17}}");

        JVersionList.Version resolved = VoidLegacyVersionInfoAdapter.load(gameDirectory, "legacy");

        assertNotNull(resolved.javaVersion);
        assertEquals(17, resolved.javaVersion.majorVersion);
    }

    @Test
    public void rejectsVersionIdentifiersThatEscapeTheVersionsDirectory() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-path");
        try {
            VoidLegacyVersionInfoAdapter.load(gameDirectory, "../outside");
            fail("Path traversal version identifier should be rejected");
        } catch (IOException expected) {
            // Expected: version IDs must remain within the versions directory.
        }
    }

    @Test
    public void reportsMissingInheritedVersionAsAnIoFailure() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-missing");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"missing\"}");
        try {
            VoidLegacyVersionInfoAdapter.load(gameDirectory, "child");
            fail("Missing inherited metadata should fail resolution");
        } catch (IOException expected) {
            assertEquals(true, expected.getMessage().contains("Missing source version"));
        }
    }

    @Test
    public void resolvesInheritedMetadataWithVoidOwnedVersionModel() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-model");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"mainClass\":\"base.Main\","
                        + "\"arguments\":{\"game\":[\"--width\",\"800\"]},"
                        + "\"javaVersion\":{\"majorVersion\":17}}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"mainClass\":\"child.Main\","
                        + "\"arguments\":{\"game\":[\"--height\",\"600\"]}}");

        VoidMinecraftVersion resolved =
                VoidVersionInfoResolver.loadVoid(gameDirectory, "child");

        assertEquals("child", resolved.id);
        assertEquals("child.Main", resolved.mainClass);
        assertEquals(17, resolved.javaVersion.majorVersion);
        assertEquals(4, resolved.arguments.game.length);
        assertEquals("--width", resolved.arguments.game[0]);
        assertEquals("--height", resolved.arguments.game[2]);
    }

    @Test
    public void rejectsTraversalForVoidOwnedVersionModel() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-model-path");
        try {
            VoidVersionInfoResolver.loadVoid(gameDirectory, "../outside");
            fail("Path traversal version identifier should be rejected");
        } catch (IOException expected) {
            // Expected: version IDs must remain within the versions directory.
        }
    }

    @Test
    public void keepsChildGameArgumentsWhenParentHasNoArgumentsObject() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-parent-no-args");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"minecraftArguments\":\"--username ${auth_player_name}\"}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"arguments\":{\"game\":[\"--width\",\"800\"]}}");

        VoidMinecraftVersion resolved = VoidVersionInfoResolver.loadVoid(gameDirectory, "child");

        assertNotNull(resolved.arguments);
        assertEquals(2, resolved.arguments.game.length);
        assertEquals("--width", resolved.arguments.game[0]);
        assertEquals("800", resolved.arguments.game[1]);
        assertEquals("--username ${auth_player_name}", resolved.minecraftArguments);
    }

    @Test
    public void keepsChildGameArgumentsWhenParentArgumentsHasNoGameArray() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-parent-empty-game");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"arguments\":{\"jvm\":[\"-Xmx2G\"]}}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"arguments\":{\"game\":[\"--width\",\"1024\"]}}");

        VoidMinecraftVersion resolved = VoidVersionInfoResolver.loadVoid(gameDirectory, "child");

        assertNotNull(resolved.arguments);
        assertEquals(2, resolved.arguments.game.length);
        assertEquals("--width", resolved.arguments.game[0]);
        assertEquals("1024", resolved.arguments.game[1]);
        assertEquals("-Xmx2G", resolved.arguments.jvm[0]);
    }

    @Test
    public void doesNotReplaceParentGameArgumentsWhenChildHasNoStructuredGameArray() throws Exception {
        File gameDirectory = temporaryDirectory("void-version-child-no-game");
        writeVersion(gameDirectory, "base",
                "{\"id\":\"base\",\"arguments\":{\"game\":[\"--width\",\"800\"]}}");
        writeVersion(gameDirectory, "child",
                "{\"id\":\"child\",\"inheritsFrom\":\"base\","
                        + "\"arguments\":{\"jvm\":[\"-Xmx3G\"]}}");

        VoidMinecraftVersion resolved = VoidVersionInfoResolver.loadVoid(gameDirectory, "child");

        assertNotNull(resolved.arguments);
        assertEquals(2, resolved.arguments.game.length);
        assertEquals("--width", resolved.arguments.game[0]);
        assertEquals("800", resolved.arguments.game[1]);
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
