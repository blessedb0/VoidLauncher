package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class VoidRuntimeEnvironmentTest {
    @Test
    public void buildsLibrarySearchPathInRequiredOrder() throws Exception {
        File root = temporaryDirectory("void-library-path");
        File vm = new File(root, "lib/arm64/server/libjvm.so");
        File nativeLibraries = new File(root, "native");

        String path = VoidRuntimeEnvironment.buildLibraryPath(
                vm, nativeLibraries, Arrays.asList("/extra/one", "", null, "/extra/two"));

        String expected = new File(root, "lib/arm64").getAbsolutePath()
                + ":" + nativeLibraries.getAbsolutePath()
                + ":" + new File(root, "lib/arm64/server").getAbsolutePath()
                + ":" + new File(root, "lib/arm64/jli").getAbsolutePath()
                + ":/extra/one:/extra/two";
        assertEquals(expected, path);
    }

    @Test
    public void buildsImmutableJvmEnvironmentInStableOrder() throws Exception {
        File root = temporaryDirectory("void-env");
        Map<String, String> environment = VoidRuntimeEnvironment.buildImmutableEnvironment(
                new File(root, "runtime"), new File(root, "home"), new File(root, "tmp"));

        Iterator<String> keys = environment.keySet().iterator();
        assertEquals("JAVA_HOME", keys.next());
        assertEquals("HOME", keys.next());
        assertEquals("TMPDIR", keys.next());
        assertEquals(3, environment.size());
        assertEquals(new File(root, "runtime").getAbsolutePath(), environment.get("JAVA_HOME"));
    }

    @Test
    public void redactsSensitiveEnvironmentValuesFromLogs() {
        assertEquals("ACCESS_TOKEN=[REDACTED]",
                VoidRuntimeEnvironment.formatEnvironmentEntryForLog("ACCESS_TOKEN", "secret-value"));
        assertEquals("api_key=[REDACTED]",
                VoidRuntimeEnvironment.formatEnvironmentEntryForLog("api_key", "secret-value"));
        assertEquals("apiKey=[REDACTED]",
                VoidRuntimeEnvironment.formatEnvironmentEntryForLog("apiKey", "secret-value"));
        assertEquals("OAuth_Client_Secret=[REDACTED]",
                VoidRuntimeEnvironment.formatEnvironmentEntryForLog("OAuth_Client_Secret", "secret-value"));
    }

    @Test
    public void keepsNonSensitiveEnvironmentValuesAvailableForDiagnostics() {
        assertEquals("JAVA_HOME=/data/user/0/example/files/runtime",
                VoidRuntimeEnvironment.formatEnvironmentEntryForLog(
                        "JAVA_HOME", "/data/user/0/example/files/runtime"));
        assertEquals("CUSTOM_PATH=[REDACTED]",
                VoidRuntimeEnvironment.formatEnvironmentEntryForLog("CUSTOM_PATH", "/private/custom"));
    }

    @Test
    public void acceptsPortableEnvironmentVariableNamesAndValues() throws Exception {
        Map<String, String> environment = new HashMap<>();
        environment.put("JAVA_HOME", "/data/runtime");
        environment.put("_VOID_RUNTIME2", "enabled");
        VoidRuntimeEnvironment.validateEnvironmentForNativeSetenv(environment);
    }

    @Test
    public void rejectsInvalidEnvironmentVariableNamesBeforeNativeSetenv() {
        Map<String, String> environment = new HashMap<>();
        environment.put("1INVALID", "value");
        assertInvalidEnvironment(environment);

        environment.clear();
        environment.put("BAD-NAME", "value");
        assertInvalidEnvironment(environment);

        environment.clear();
        environment.put("BAD=NAME", "value");
        assertInvalidEnvironment(environment);
    }

    @Test
    public void rejectsNullOrEmbeddedNulEnvironmentValues() {
        Map<String, String> environment = new HashMap<>();
        environment.put("VOID_VALUE", null);
        assertInvalidEnvironment(environment);

        environment.clear();
        environment.put("VOID_VALUE", "before" + (char) 0 + "after");
        assertInvalidEnvironment(environment);
    }


    @Test
    public void readsCustomEnvironmentWithoutTruncatingValuesContainingEquals() throws Exception {
        File root = temporaryDirectory("void-custom-env");
        File file = new File(root, "custom_env.txt");
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(("JAVA_HOME=/runtime\nCUSTOM_VALUE=left=middle=right\n"
                    + "INVALID_LINE\n EMPTY_KEY = value with spaces \n")
                    .getBytes(StandardCharsets.UTF_8));
        }

        Map<String, String> environment = new HashMap<>();
        environment.put("EXISTING", "preserved");
        VoidRuntimeEnvironment.readCustomEnvironment(root, environment);

        assertEquals("preserved", environment.get("EXISTING"));
        assertEquals("/runtime", environment.get("JAVA_HOME"));
        assertEquals("left=middle=right", environment.get("CUSTOM_VALUE"));
        assertEquals(" value with spaces ", environment.get("EMPTY_KEY"));
        assertFalse(environment.containsKey("INVALID_LINE"));
    }

    @Test
    public void missingCustomEnvironmentDoesNotChangeEnvironment() throws Exception {
        File root = temporaryDirectory("void-custom-env-missing");
        Map<String, String> environment = new HashMap<>();
        environment.put("EXISTING", "value");

        VoidRuntimeEnvironment.readCustomEnvironment(root, environment);

        assertEquals(1, environment.size());
        assertEquals("value", environment.get("EXISTING"));
    }

    @Test
    public void rejectsOversizedCustomEnvironmentWithoutApplyingPartialValues() throws Exception {
        File root = temporaryDirectory("void-custom-env-large");
        File file = new File(root, "custom_env.txt");
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write("SHOULD_NOT_APPLY=value\\n".getBytes(StandardCharsets.UTF_8));
            output.write(new byte[VoidRuntimeEnvironment.MAX_CUSTOM_ENV_BYTES]);
        }

        Map<String, String> environment = new HashMap<>();
        environment.put("EXISTING", "preserved");
        try {
            VoidRuntimeEnvironment.readCustomEnvironment(root, environment);
            fail("Oversized custom environment should be rejected");
        } catch (IOException expected) {
            assertEquals(1, environment.size());
            assertEquals("preserved", environment.get("EXISTING"));
        }
    }

    @Test
    public void rejectsCustomEnvironmentSymlinkOutsideGameDirectory() throws Exception {
        File root = temporaryDirectory("void-custom-env-link");
        File outside = File.createTempFile("void-custom-env-outside", ".txt");
        try (FileOutputStream output = new FileOutputStream(outside)) {
            output.write("SHOULD_NOT_APPLY=value".getBytes(StandardCharsets.UTF_8));
        }
        Path link = new File(root, "custom_env.txt").toPath();
        Files.createSymbolicLink(link, outside.toPath());

        Map<String, String> environment = new HashMap<>();
        environment.put("EXISTING", "preserved");
        try {
            VoidRuntimeEnvironment.readCustomEnvironment(root, environment);
            fail("External custom environment symlink should be rejected");
        } catch (IOException expected) {
            assertEquals(1, environment.size());
            assertEquals("preserved", environment.get("EXISTING"));
        }
    }


    @Test
    public void jreLogCaptureTailsExistingLogsWithoutClearingGlobalBuffers() {
        String[] command = VoidRuntimeEnvironment.buildJreLogcatCommand();
        assertEquals("logcat", command[0]);
        assertEquals("-T", command[1]);
        assertEquals("1", command[2]);
        assertTrue(Arrays.asList(command).contains("-v"));
        assertTrue(Arrays.asList(command).contains("threadtime"));
        assertFalse(Arrays.asList(command).contains("-c"));
        assertFalse(Arrays.asList(command).contains("-d"));
        assertTrue(Arrays.asList(command).contains("VOID-BOOT"));
        assertTrue(Arrays.asList(command).contains("VOID-BOOT-TIME"));
        assertTrue(Arrays.asList(command).contains("VOID-EXIT"));
        assertTrue(Arrays.asList(command).contains("VOID-GAME-SERVICE"));
        assertTrue(Arrays.asList(command).contains("VoidGameActivity"));
        assertTrue(Arrays.asList(command).contains("VoidGameRunner"));
        assertTrue(Arrays.asList(command).contains("VoidJvmController"));
        assertTrue(Arrays.asList(command).contains("VoidRuntimeEnvironment"));
        assertTrue(Arrays.asList(command).contains("VoidExitActivity"));
        assertTrue(Arrays.asList(command).contains("jre_launcher.c"));
    }

    @Test
    public void forceDestroyUsesAvailableProcessEscalationApi() {
        ForceableProcess process = new ForceableProcess();
        assertTrue(VoidRuntimeEnvironment.forceDestroyProcess(process));
        assertTrue(process.forceDestroyRequested);
    }

    @Test
    public void forceDestroyRejectsNullProcess() {
        assertFalse(VoidRuntimeEnvironment.forceDestroyProcess(null));
    }

    public static final class ForceableProcess extends Process {
        boolean forceDestroyRequested;

        @Override public OutputStream getOutputStream() { return new ByteArrayOutputStream(); }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(new byte[0]); }
        @Override public InputStream getErrorStream() { return new ByteArrayInputStream(new byte[0]); }
        @Override public int waitFor() { return 0; }
        @Override public int exitValue() { return 0; }
        @Override public void destroy() { }
        @Override public Process destroyForcibly() {
            forceDestroyRequested = true;
            return this;
        }
    }

    private static void assertInvalidEnvironment(Map<String, String> environment) {
        try {
            VoidRuntimeEnvironment.validateEnvironmentForNativeSetenv(environment);
            fail("Invalid native environment should be rejected");
        } catch (IOException expected) {
            // Expected: invalid data must be rejected before mutating process state.
        }
    }

    private static File temporaryDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary directory");
        }
        return directory;
    }
}
