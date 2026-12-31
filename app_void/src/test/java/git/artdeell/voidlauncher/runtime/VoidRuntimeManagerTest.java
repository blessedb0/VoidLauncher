package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;

public class VoidRuntimeManagerTest {
    @Test
    public void readsJavaVersionAndArchitectureFromReleaseMetadata() throws Exception {
        File root = createTempDirectory("void-runtime-manager");
        File runtime = new File(root, "java-21");
        assertEquals(true, runtime.mkdir());
        write(new File(runtime, "release"),
                "JAVA_VERSION=\"21.0.2\"\nOS_ARCH=\"aarch64\"\n");

        VoidRuntimeDescriptor descriptor = VoidRuntimeManager.read(root, "java-21");
        assertEquals("java-21", descriptor.name);
        assertEquals("21.0.2", descriptor.versionString);
        assertEquals("aarch64", descriptor.arch);
        assertEquals(21, descriptor.javaVersion);
    }

    @Test
    public void supportsLegacyJavaEightVersionFormat() throws Exception {
        File root = createTempDirectory("void-runtime-manager");
        File runtime = new File(root, "java-8");
        assertEquals(true, runtime.mkdir());
        write(new File(runtime, "release"),
                "JAVA_VERSION=\"1.8.0_402\"\nOS_ARCH=\"arm\"\n");

        assertEquals(8, VoidRuntimeManager.read(root, "java-8").javaVersion);
    }

    @Test
    public void forceRereadInvalidatesCachedRuntimeMetadata() throws Exception {
        File root = createTempDirectory("void-runtime-manager");
        File runtime = new File(root, "java-cache");
        assertEquals(true, runtime.mkdir());
        File release = new File(runtime, "release");
        write(release, "JAVA_VERSION=\"17.0.9\"\nOS_ARCH=\"aarch64\"\n");

        assertEquals(17, VoidRuntimeManager.read(root, "java-cache").javaVersion);
        write(release, "JAVA_VERSION=\"21.0.2\"\nOS_ARCH=\"aarch64\"\n");
        assertEquals(17, VoidRuntimeManager.read(root, "java-cache").javaVersion);
        assertEquals(21, VoidRuntimeManager.forceReread(root, "java-cache").javaVersion);
    }

    @Test
    public void nearestRuntimeSelectsTheLowestCompatibleVersion() throws Exception {
        File root = createTempDirectory("void-runtime-manager");
        createRuntime(root, "java-17", "17.0.9", "aarch64");
        createRuntime(root, "java-21", "21.0.2", "aarch64");
        createRuntime(root, "java-25", "25.0.1", "aarch64");

        assertEquals("java-21", VoidRuntimeManager.getNearestJreName(root, 20));
        assertEquals("java-25", VoidRuntimeManager.getNearestJreName(root, 22));
        assertNull(VoidRuntimeManager.getNearestJreName(root, 26));
    }

    @Test
    public void concurrentReadsAndCacheInvalidationsRemainConsistent() throws Exception {
        File root = createTempDirectory("void-runtime-concurrent");
        createRuntime(root, "java-concurrent", "21.0.2", "aarch64");

        final CountDownLatch start = new CountDownLatch(1);
        final AtomicReference<Throwable> failure = new AtomicReference<Throwable>();
        Thread[] workers = new Thread[8];
        for (int worker = 0; worker < workers.length; worker++) {
            workers[worker] = new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        start.await();
                        for (int iteration = 0; iteration < 500; iteration++) {
                            VoidRuntimeDescriptor descriptor = iteration % 3 == 0
                                    ? VoidRuntimeManager.forceReread(root, "java-concurrent")
                                    : VoidRuntimeManager.read(root, "java-concurrent");
                            if (descriptor.javaVersion != 21) {
                                throw new AssertionError("Concurrent read returned inconsistent metadata");
                            }
                        }
                    } catch (Throwable error) {
                        failure.compareAndSet(null, error);
                    }
                }
            });
        }
        for (Thread worker : workers) worker.start();
        start.countDown();
        for (Thread worker : workers) worker.join();

        if (failure.get() != null) {
            throw new AssertionError("Concurrent runtime metadata access failed", failure.get());
        }
    }

    @Test
    public void processOutputIsDrainedWhileWaitingForChildExit() throws Exception {
        Process process = new ProcessBuilder("sh", "-c", "yes x | head -c 131072")
                .redirectErrorStream(true)
                .start();
        Thread reader = null;
        try {
            reader = VoidRuntimeManager.drainProcessOutput(process);
            Integer exitCode = VoidRuntimeManager.waitForProcess(process, 5000L);

            assertNotNull(exitCode);
            assertEquals(0, exitCode.intValue());
            reader.join(1000L);
            assertFalse("Process output reader should finish after EOF", reader.isAlive());
        } finally {
            process.destroy();
            if (reader != null) reader.join(1000L);
        }
    }

    @Test
    public void forceDestroyUsesAvailableProcessEscalationApi() {
        ForceableProcess process = new ForceableProcess();
        assertTrue(VoidRuntimeManager.forceDestroyProcess(process));
        assertTrue(process.forceDestroyRequested);
    }

    @Test
    public void stopProcessEscalatesWhenGracefulTerminationTimesOut() {
        ForceableProcess process = new ForceableProcess();
        VoidRuntimeManager.stopProcess(process, null);
        assertTrue("Timed-out helper should receive forced termination",
                process.forceDestroyRequested);
    }

    @Test
    public void forceDestroyRejectsNullProcess() {
        assertFalse(VoidRuntimeManager.forceDestroyProcess(null));
    }

    public static final class ForceableProcess extends Process {
        boolean forceDestroyRequested;

        @Override public OutputStream getOutputStream() { return new ByteArrayOutputStream(); }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(new byte[0]); }
        @Override public InputStream getErrorStream() { return new ByteArrayInputStream(new byte[0]); }
        @Override public int waitFor() { return exitValue(); }
        @Override public int exitValue() {
            if (!forceDestroyRequested) throw new IllegalThreadStateException("still running");
            return 137;
        }
        @Override public void destroy() { }
        @Override public Process destroyForcibly() {
            forceDestroyRequested = true;
            return this;
        }
    }

    @Test
    public void processWaitHonorsThreadInterruption() throws Exception {
        Process process = new ProcessBuilder("sh", "-c", "exec sleep 5").start();
        AtomicReference<Throwable> result = new AtomicReference<Throwable>();
        Thread waiter = new Thread(() -> {
            try {
                VoidRuntimeManager.waitForProcess(process, 0L);
                result.set(new AssertionError("Unbounded wait unexpectedly returned"));
            } catch (InterruptedException expected) {
                result.set(expected);
            }
        }, "VoidRuntimeProcessWaitTest");

        try {
            waiter.start();
            Thread.sleep(100L);
            waiter.interrupt();
            waiter.join(1000L);
            assertFalse("Interrupted process wait should exit promptly", waiter.isAlive());
            assertTrue("Wait should report interruption",
                    result.get() instanceof InterruptedException);
        } finally {
            process.destroy();
            process.waitFor();
            if (waiter.isAlive()) {
                waiter.interrupt();
                waiter.join(1000L);
            }
        }
    }

    @Test
    public void processWaitReturnsNullWhenTimeoutExpires() throws Exception {
        Process process = new ProcessBuilder("sh", "-c", "exec sleep 5").start();
        try {
            assertNull(VoidRuntimeManager.waitForProcess(process, 50L));
        } finally {
            process.destroy();
            process.waitFor();
        }
    }

    @Test
    public void profileRuntimeOverridesDefaultOnlyWhenInstalledAndValid() throws Exception {
        File root = createTempDirectory("void-runtime-select");
        createRuntime(root, "profile-java-21", "21.0.2", "aarch64");

        assertEquals("profile-java-21", VoidRuntimeManager.resolveSelectedRuntime(
                root, "profile-java-21", "default-java"));
        assertEquals("default-java", VoidRuntimeManager.resolveSelectedRuntime(
                root, "missing-profile-runtime", "default-java"));
        assertEquals("default-java", VoidRuntimeManager.resolveSelectedRuntime(
                root, null, "default-java"));
        assertEquals("default-java", VoidRuntimeManager.resolveSelectedRuntime(
                null, "profile-java-21", "default-java"));
    }

    private static void createRuntime(File root, String name, String version, String arch)
            throws IOException {
        File runtime = new File(root, name);
        if (!runtime.mkdir()) throw new IOException("Unable to create test runtime");
        write(new File(runtime, "release"),
                "JAVA_VERSION=\"" + version + "\"\nOS_ARCH=\"" + arch + "\"\n");
    }

    private static void write(File file, String value) throws IOException {
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(value.getBytes("UTF-8"));
        }
    }

    private static File createTempDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create test directory");
        }
        return directory;
    }
}
