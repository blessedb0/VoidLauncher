package git.artdeell.voidlauncher.controls.ui;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public class VoidControlLayoutImportValidatorTest {
    @Test
    public void acceptsBoundedLayoutArchive() throws Exception {
        byte[] archive = archive(new String[][] {
                {"layout.json", "{\"version\":1,\"mControlDataList\":[]}" },
                {"12345", "bitmap-data"}
        });
        VoidControlLayoutImportValidator.validateArchive(
                new ByteArrayInputStream(archive), 1024, 512, 512, 8);
    }

    @Test
    public void rejectsOversizedRawJsonBeforeParsing() throws Exception {
        File file = File.createTempFile("void-layout", ".json");
        try {
            try (FileOutputStream output = new FileOutputStream(file)) {
                output.write(new byte[1024 * 1024 + 1]);
            }
            try {
                VoidControlLayoutImportValidator.validate(file);
                fail("Expected oversized raw JSON to be rejected");
            } catch (IOException expected) {
                // Expected validation failure.
            }
        } finally {
            file.delete();
        }
    }

    @Test
    public void rejectsExpandedArchiveBeyondLimit() throws Exception {
        byte[] archive = archive(new String[][] {
                {"layout.json", "{\"version\":1}" },
                {"bitmap", "123456789"}
        });
        assertRejected(archive, 16, 16, 16, 8);
    }

    @Test
    public void rejectsBitmapEntryBeyondDecoderLimit() throws Exception {
        byte[] archive = archive(new String[][] {
                {"layout.json", "{}"},
                {"bitmap", "123456789"}
        });
        assertRejected(archive, 128, 128, 8, 8);
    }

    @Test
    public void rejectsOversizedLayoutJsonEntry() throws Exception {
        byte[] archive = archive(new String[][] {
                {"layout.json", "123456789"}
        });
        assertRejected(archive, 128, 8, 128, 8);
    }

    @Test
    public void rejectsMissingLayoutJson() throws Exception {
        byte[] archive = archive(new String[][] {
                {"bitmap", "data"}
        });
        assertRejected(archive, 128, 128, 128, 8);
    }

    @Test
    public void rejectsTooManyEntries() throws Exception {
        byte[] archive = archive(new String[][] {
                {"layout.json", "{}"},
                {"one", "1"},
                {"two", "2"}
        });
        assertRejected(archive, 128, 128, 128, 2);
    }

    @Test
    public void rejectsTraversalLikeEntryNames() throws Exception {
        byte[] archive = archive(new String[][] {
                {"layout.json", "{}"},
                {"folder/../outside", "data"}
        });
        assertRejected(archive, 128, 128, 128, 8);
    }

    private static void assertRejected(byte[] archive, long maxExpanded,
                                       long maxLayout, long maxEntry,
                                       int maxEntries) throws Exception {
        try {
            VoidControlLayoutImportValidator.validateArchive(
                    new ByteArrayInputStream(archive), maxExpanded, maxLayout,
                    maxEntry, maxEntries);
            fail("Expected invalid archive to be rejected");
        } catch (IOException expected) {
            // Expected validation failure.
        }
    }

    private static byte[] archive(String[][] entries) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            for (String[] item : entries) {
                zip.putNextEntry(new ZipEntry(item[0]));
                zip.write(item[1].getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return output.toByteArray();
    }
}
