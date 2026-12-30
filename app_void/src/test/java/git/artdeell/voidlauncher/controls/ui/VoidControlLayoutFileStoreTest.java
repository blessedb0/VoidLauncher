package git.artdeell.voidlauncher.controls.ui;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class VoidControlLayoutFileStoreTest {
    @Rule public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void resolvesNamesInsideTheControlDirectory() throws Exception {
        File directory = temporaryFolder.newFolder("controls");
        File target = new VoidControlLayoutFileStore(directory).resolveLayoutFile("../outside");
        assertEquals(directory.getCanonicalFile(), target.getParentFile());
        assertEquals("_outside.json", target.getName());
    }

    @Test
    public void rejectsNamesThatSanitizeToEmpty() throws Exception {
        File directory = temporaryFolder.newFolder("controls");
        try {
            new VoidControlLayoutFileStore(directory).resolveLayoutFile("...");
            fail("Expected invalid name to be rejected");
        } catch (IOException expected) {
            // Expected.
        }
    }

    @Test
    public void savesAndReplacesLayoutThroughTemporaryFile() throws Exception {
        File directory = temporaryFolder.newFolder("controls");
        VoidControlLayoutFileStore store = new VoidControlLayoutFileStore(directory);
        File first = store.saveAtomically("Default", file -> write(file, "old"));
        assertEquals("old", read(first));
        File second = store.saveAtomically("Default", file -> write(file, "new"));
        assertEquals(first.getCanonicalPath(), second.getCanonicalPath());
        assertEquals("new", read(second));
        assertEquals(1, directory.listFiles().length);
    }

    @Test
    public void failedWriterPreservesExistingLayout() throws Exception {
        File directory = temporaryFolder.newFolder("controls");
        VoidControlLayoutFileStore store = new VoidControlLayoutFileStore(directory);
        File target = store.saveAtomically("Default", file -> write(file, "stable"));
        try {
            store.saveAtomically("Default", file -> {
                write(file, "partial");
                throw new IOException("simulated writer failure");
            });
            fail("Expected writer failure");
        } catch (IOException expected) {
            // Expected.
        }
        assertEquals("stable", read(target));
        assertEquals(1, directory.listFiles().length);
    }

    private static void write(File file, String value) throws IOException {
        try (FileOutputStream output = new FileOutputStream(file, false)) {
            output.write(value.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String read(File file) throws IOException {
        byte[] data = new byte[(int) file.length()];
        try (FileInputStream input = new FileInputStream(file)) {
            int offset = 0;
            while (offset < data.length) {
                int count = input.read(data, offset, data.length - offset);
                if (count < 0) break;
                offset += count;
            }
        }
        return new String(data, StandardCharsets.UTF_8);
    }
}
