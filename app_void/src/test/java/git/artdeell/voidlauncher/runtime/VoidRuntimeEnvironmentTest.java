package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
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
