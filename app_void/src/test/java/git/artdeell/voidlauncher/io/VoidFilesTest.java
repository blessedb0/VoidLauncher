package git.artdeell.voidlauncher.io;

import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class VoidFilesTest {
    @Test
    public void preservesLegacyPathNameAndExtensionSemantics() {
        assertEquals("file.jar", VoidFiles.getFileName("/path/file.jar"));
        assertEquals("file.jar", VoidFiles.getFileName("https://example.invalid/path/file.jar?download=1"));
        assertEquals("file", VoidFiles.removeExtension("file.jar"));
        assertEquals("file", VoidFiles.removeExtension("file"));
    }

    @Test
    public void ensuresDirectoryAndParentDirectory() throws Exception {
        File root = temporaryDirectory("void-files");
        File nestedDirectory = new File(root, "nested/child");
        VoidFiles.ensureDirectory(nestedDirectory);
        assertTrue(nestedDirectory.isDirectory());

        File output = new File(root, "other/config.txt");
        VoidFiles.ensureParentDirectory(output);
        assertTrue(output.getParentFile().isDirectory());
    }

    @Test
    public void escapesUnsafeFileNameCharacters() {
        assertEquals("my_file_name_.zip", VoidFiles.escapeFileName(" my/file:name!.zip "));
    }

    private static File temporaryDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary directory");
        }
        return directory;
    }
}
