package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class VoidJavaVmLocatorTest {
    @Test
    public void prefersGenericServerVmBeforeArchitectureSpecificFallback() throws Exception {
        File root = temporaryDirectory("void-vm-generic");
        File generic = createVm(root, "lib/server/libjvm.so");
        createVm(root, "lib/arm64/server/libjvm.so");

        assertEquals(generic, VoidJavaVmLocator.findVmPath(root, "arm64"));
    }

    @Test
    public void findsClientVmAndLegacyX86ArchitectureAliases() throws Exception {
        File root = temporaryDirectory("void-vm-x86");
        File client = createVm(root, "lib/i486/client/libjvm.so");

        assertEquals(client, VoidJavaVmLocator.findVmPath(root, "i386"));
    }

    @Test
    public void returnsNullWhenRuntimeOrVmIsUnavailable() throws Exception {
        assertNull(VoidJavaVmLocator.findVmPath(null, "arm64"));
        assertNull(VoidJavaVmLocator.findVmPath(temporaryDirectory("void-vm-empty"), null));
    }

    private static File createVm(File root, String relativePath) throws IOException {
        File file = new File(root, relativePath);
        File parent = file.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("Unable to create VM fixture directory");
        }
        if (!file.createNewFile()) throw new IOException("Unable to create VM fixture");
        return file;
    }

    private static File temporaryDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary directory");
        }
        return directory;
    }
}
