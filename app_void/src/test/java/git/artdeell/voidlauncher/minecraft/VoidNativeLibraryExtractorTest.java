package git.artdeell.voidlauncher.minecraft;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.CRC32;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidNativeLibraryExtractorTest {
    @Test
    public void rapidStartReusesSameSizeNativeWithoutReadingCrc() throws Exception {
        byte[] contents = new byte[]{1, 2, 3, 4, 5};
        File file = writeTemporaryFile(contents);
        assertTrue(VoidNativeLibraryExtractor.isExistingEntryValid(
                file, contents.length, 123L, true, new byte[8192]));
    }

    @Test
    public void strictModeRequiresMatchingCrc() throws Exception {
        byte[] contents = new byte[]{9, 8, 7, 6};
        File file = writeTemporaryFile(contents);
        CRC32 crc = new CRC32();
        crc.update(contents);
        assertTrue(VoidNativeLibraryExtractor.isExistingEntryValid(
                file, contents.length, crc.getValue(), false, new byte[8192]));
        assertFalse(VoidNativeLibraryExtractor.isExistingEntryValid(
                file, contents.length, crc.getValue() + 1L, false, new byte[8192]));
    }

    @Test
    public void mismatchedSizeAlwaysForcesExtraction() throws Exception {
        File file = writeTemporaryFile(new byte[]{1, 2, 3});
        assertFalse(VoidNativeLibraryExtractor.isExistingEntryValid(
                file, 4L, 0L, true, new byte[8192]));
    }

    private static File writeTemporaryFile(byte[] contents) throws IOException {
        File file = File.createTempFile("void-native-cache", ".so");
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(contents);
        }
        file.deleteOnExit();
        return file;
    }
}
