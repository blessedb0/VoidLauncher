package git.artdeell.voidlauncher.cache;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidIconCacheJanitorTest {
    @Test
    public void removesOldestFilesUntilCacheFallsBelowBringdownSize() throws Exception {
        File root = temporaryDirectory();
        File oldest = createFile(root, "old.png", 40, 1000L);
        File middle = createFile(root, "middle.png", 40, 2000L);
        File newest = createFile(root, "new.png", 40, 3000L);

        int removed = VoidIconCacheJanitor.cleanup(root, 100L, 50L);

        assertEquals(2, removed);
        assertFalse(oldest.exists());
        assertFalse(middle.exists());
        assertTrue(newest.exists());
    }

    @Test
    public void leavesSmallCacheUntouched() throws Exception {
        File root = temporaryDirectory();
        File file = createFile(root, "icon.png", 20, 1000L);

        assertEquals(0, VoidIconCacheJanitor.cleanup(root, 100L, 50L));
        assertTrue(file.exists());
    }

    private static File createFile(File root, String name, int size, long modified) throws IOException {
        File file = new File(root, name);
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(new byte[size]);
        }
        file.setLastModified(modified);
        return file;
    }

    private static File temporaryDirectory() throws IOException {
        File directory = File.createTempFile("void-icon-cache", ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary directory");
        }
        return directory;
    }
}
