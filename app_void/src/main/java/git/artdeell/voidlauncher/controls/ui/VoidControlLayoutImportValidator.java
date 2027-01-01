package git.artdeell.voidlauncher.controls.ui;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Bounds the expanded contents of imported control-layout archives before
 * LayoutBitmaps decodes their JSON and bitmap entries.
 */
public final class VoidControlLayoutImportValidator {
    static final long MAX_COMPRESSED_BYTES = 128L * 1024L * 1024L;
    private static final long MAX_EXPANDED_BYTES = 64L * 1024L * 1024L;
    private static final long MAX_LAYOUT_JSON_BYTES = 4L * 1024L * 1024L;
    private static final long MAX_ENTRY_BYTES = 8L * 1024L * 1024L;
    private static final int MAX_ENTRIES = 128;

    private VoidControlLayoutImportValidator() { }

    public static void validate(File file) throws IOException {
        if (file == null || !file.isFile() || file.length() <= 0L
                || file.length() > MAX_COMPRESSED_BYTES) {
            throw new IOException("Invalid control layout file size");
        }

        try (BufferedInputStream input = new BufferedInputStream(new FileInputStream(file))) {
            input.mark(4);
            int first = input.read();
            int second = input.read();
            int third = input.read();
            int fourth = input.read();
            input.reset();

            boolean zipSignature = first == 'P' && second == 'K'
                    && ((third == 3 && fourth == 4)
                    || (third == 5 && fourth == 6)
                    || (third == 7 && fourth == 8));
            if (!zipSignature) {
                // Layout documents contain only control metadata; bitmap payloads
                // live in ZIP entries. Keep raw JSON bounded before Gson parsing.
                if (file.length() > MAX_LAYOUT_JSON_BYTES) {
                    throw new IOException("Raw control layout JSON exceeds the size limit");
                }
                return;
            }
            validateArchive(input, MAX_EXPANDED_BYTES, MAX_LAYOUT_JSON_BYTES,
                    MAX_ENTRY_BYTES, MAX_ENTRIES);
        }
    }

    static void validateArchive(InputStream input, long maxExpandedBytes,
                                long maxLayoutJsonBytes, long maxEntryBytes,
                                int maxEntries) throws IOException {
        if (input == null || maxExpandedBytes <= 0L || maxLayoutJsonBytes <= 0L
                || maxEntryBytes <= 0L || maxEntries <= 0) {
            throw new IllegalArgumentException("Invalid archive validation limits");
        }

        Set<String> names = new HashSet<>();
        long expandedBytes = 0L;
        int entryCount = 0;
        boolean hasLayoutJson = false;
        byte[] buffer = new byte[8192];

        try (ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (++entryCount > maxEntries) {
                    throw new IOException("Control layout contains too many archive entries");
                }

                String name = entry.getName();
                if (name == null || name.isEmpty() || name.startsWith("/")
                        || name.indexOf('\\') >= 0 || name.equals(".")
                        || name.equals("..") || name.contains("../")
                        || name.endsWith("/..") || name.startsWith("./")
                        || !names.add(name)) {
                    throw new IOException("Control layout contains an unsafe or duplicate entry");
                }

                if (entry.isDirectory()) {
                    zip.closeEntry();
                    continue;
                }

                boolean layoutEntry = "layout.json".equals(name);
                if (layoutEntry) hasLayoutJson = true;
                long entryLimit = layoutEntry ? maxLayoutJsonBytes : maxEntryBytes;
                long entryBytes = 0L;
                int read;
                while ((read = zip.read(buffer)) != -1) {
                    if (read == 0) continue;
                    if (entryBytes > entryLimit - read
                            || expandedBytes > maxExpandedBytes - read) {
                        throw new IOException("Control layout archive expands beyond the allowed size");
                    }
                    entryBytes += read;
                    expandedBytes += read;
                }
                if (layoutEntry && entryBytes == 0L) {
                    throw new IOException("Control layout archive has an empty layout.json");
                }
                zip.closeEntry();
            }
        }

        if (!hasLayoutJson) {
            throw new IOException("Control layout archive is missing layout.json");
        }
    }
}
