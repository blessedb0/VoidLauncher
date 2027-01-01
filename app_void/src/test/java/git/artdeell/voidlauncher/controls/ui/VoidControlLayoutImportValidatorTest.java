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
    public void acceptsLegacyArchiveLargerThanTwentyFiveMegabytes() throws Exception {
        File file = File.createTempFile("void-large-layout", ".zip");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
                zip.putNextEntry(new ZipEntry("layout.json"));
                zip.write("{\\"version\\":9,\\"mControlDataList\\":[],\\"mDrawerDataList\\":[],\\"mJoystickDataList\\":[]}"
                        .getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();

                byte[] buffer = new byte[8192];
                java.util.Random random = new java.util.Random(0x564F4944L);
                for (int entry = 0; entry < 4; entry++) {
                    zip.putNextEntry(new ZipEntry("legacy-bitmap-" + entry));
                    int remaining = 7 * 1024 * 1024;
                    while (remaining > 0) {
                        int count = Math.min(buffer.length, remaining);
                        random.nextBytes(buffer);
                        zip.write(buffer, 0, count);
                        remaining -= count;
                    }
                    zip.closeEntry();
                }
            }
            assertTrue("Fixture must exceed the old 25 MiB compressed limit",
                    file.length() > 25L * 1024L * 1024L);
            VoidControlLayoutImportValidator.validate(file);
        } finally {
            file.delete();
        }
    }

    @Test
    public void rejectsOversizedRawJsonBeforeParsing() throws Exception {
        File file = File.createTempFile("void-layout", ".json");
        try {
            try (FileOutputStream output = new FileOutputStream(file)) {
                output.write(new byte[4 * 1024 * 1024 + 1]);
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
