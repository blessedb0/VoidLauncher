package git.artdeell.voidlauncher.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidFileIOTest {
    @Test
    public void readsUtf8AndClosesTheProvidedStream() throws Exception {
        TrackingInputStream input = new TrackingInputStream("VOID — Minecraft".getBytes(StandardCharsets.UTF_8));

        assertEquals("VOID — Minecraft", VoidFileIO.read(input));
        assertTrue(input.closed);
    }

    @Test
    public void writesUtf8TextAndCreatesParentDirectories() throws Exception {
        File root = temporaryDirectory("void-file-write");
        File destination = new File(root, "nested/config/settings.txt");

        VoidFileIO.write(destination, "Olá VOID");

        assertEquals("Olá VOID", VoidFileIO.read(destination));
    }

    @Test
    public void byteCopyLeavesInputStreamOpen() throws Exception {
        File root = temporaryDirectory("void-file-copy");
        File destination = new File(root, "nested/archive.bin");
        TrackingInputStream input = new TrackingInputStream(new byte[]{1, 2, 3, 4});

        VoidFileIO.write(input, destination);

        assertFalse(input.closed);
        assertEquals(4, destination.length());
    }

    private static File temporaryDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary directory");
        }
        return directory;
    }

    private static final class TrackingInputStream extends ByteArrayInputStream {
        boolean closed;

        TrackingInputStream(byte[] bytes) {
            super(bytes);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }
}
