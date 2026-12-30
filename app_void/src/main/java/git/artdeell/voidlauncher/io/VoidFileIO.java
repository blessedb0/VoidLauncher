package git.artdeell.voidlauncher.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/** VOID-owned UTF-8 text and byte-stream file operations. */
public final class VoidFileIO {
    private static final int BUFFER_SIZE = 65535;

    private VoidFileIO() {
    }

    /** Reads UTF-8 text and closes the supplied stream, matching the legacy Tools contract. */
    public static String read(InputStream input) throws IOException {
        if (input == null) throw new IllegalArgumentException("input == null");
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1) result.append(buffer, 0, count);
        }
        return result.toString();
    }

    public static String read(String path) throws IOException {
        return read(new File(path));
    }

    public static String read(File path) throws IOException {
        return read(new FileInputStream(path));
    }

    public static void write(File path, String content) throws IOException {
        if (path == null) throw new IllegalArgumentException("path == null");
        if (content == null) throw new IllegalArgumentException("content == null");
        ensureParentDirectory(path);
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(path), StandardCharsets.UTF_8)) {
            writer.write(content);
            writer.flush();
        }
    }

    public static void write(String path, String content) throws IOException {
        write(new File(path), content);
    }


    public static void copy(File source, File destination) throws IOException {
        if (source == null || destination == null) {
            throw new IllegalArgumentException("source and destination are required");
        }
        try (FileInputStream input = new FileInputStream(source)) {
            write(input, destination);
        }
    }

    /** Copies bytes to the destination but leaves ownership of the input stream with the caller. */
    public static void write(InputStream source, File destination) throws IOException {
        if (source == null) throw new IllegalArgumentException("source == null");
        if (destination == null) throw new IllegalArgumentException("destination == null");
        ensureParentDirectory(destination);
        try (FileOutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int count;
            while ((count = source.read(buffer)) > 0) output.write(buffer, 0, count);
            output.flush();
        }
    }

    private static void ensureParentDirectory(File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("Unable to create parent directory: " + parent);
        }
    }
}
