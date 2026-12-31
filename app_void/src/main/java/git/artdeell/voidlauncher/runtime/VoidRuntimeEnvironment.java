package git.artdeell.voidlauncher.runtime;

import android.content.Context;
import android.system.Os;
import android.system.ErrnoException;
import android.util.Log;
import android.os.SystemClock;

import git.artdeell.voidlauncher.graphics.VoidGpuInfo;
import git.artdeell.voidlauncher.diagnostics.VoidLogger;
import git.artdeell.voidlauncher.plugins.VoidLibraryPlugin;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.File;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/** Builds the process environment required by an Android-hosted JVM. */
public final class VoidRuntimeEnvironment {
    private static final AtomicBoolean JRE_LOG_CAPTURE_STARTED = new AtomicBoolean(false);
    static final int MAX_CUSTOM_ENV_BYTES = 256 * 1024;
    private static volatile Thread jreLogCaptureThread;
    private static volatile Process jreLogcatProcess;

    private VoidRuntimeEnvironment() {
    }

    public static String buildLibraryPath(File vmPath, File nativeLibraryDirectory,
                                          List<String> additionalDirectories) {
        Objects.requireNonNull(vmPath, "vmPath");
        Objects.requireNonNull(nativeLibraryDirectory, "nativeLibraryDirectory");
        File vmDirectory = Objects.requireNonNull(vmPath.getParentFile(), "vmDirectory");
        File librariesDirectory = Objects.requireNonNull(vmDirectory.getParentFile(), "librariesDirectory");

        StringBuilder path = new StringBuilder()
                .append(librariesDirectory.getAbsolutePath()).append(':')
                .append(nativeLibraryDirectory.getAbsolutePath()).append(':')
                .append(vmDirectory.getAbsolutePath()).append(':')
                .append(new File(librariesDirectory, "jli").getAbsolutePath());
        if (additionalDirectories != null) {
            for (String directory : additionalDirectories) {
                if (directory != null && !directory.isEmpty()) path.append(':').append(directory);
            }
        }
        return path.toString();
    }

    public static Map<String, String> buildImmutableEnvironment(File javaHome,
                                                                 File userHome,
                                                                 File temporaryDirectory) {
        Objects.requireNonNull(javaHome, "javaHome");
        Objects.requireNonNull(userHome, "userHome");
        Objects.requireNonNull(temporaryDirectory, "temporaryDirectory");
        LinkedHashMap<String, String> environment = new LinkedHashMap<>();
        environment.put("JAVA_HOME", javaHome.getAbsolutePath());
        environment.put("HOME", userHome.getAbsolutePath());
        environment.put("TMPDIR", temporaryDirectory.getAbsolutePath());
        return environment;
    }

    private static final int MAX_LOGCAT_RESTARTS = 10;

    private static Thread drainProcessOutput(Process process, boolean append, String threadName) {
        Thread reader = new Thread(() -> {
            try (BufferedReader stream = new BufferedReader(new InputStreamReader(
                    process.getInputStream(), StandardCharsets.UTF_8))) {
                char[] buffer = new char[1024];
                int length;
                while ((length = stream.read(buffer)) != -1) {
                    if (append) VoidLogger.append(new String(buffer, 0, length));
                }
            } catch (IOException | RuntimeException exception) {
                if (append) Log.w("VoidRuntimeEnvironment",
                        "JRE log stream closed: " + exception.getMessage());
                process.destroy();
            }
        }, threadName);
        reader.setDaemon(true);
        reader.start();
        return reader;
    }

    private static Integer waitForProcess(Process process, long timeoutMillis)
            throws InterruptedException {
        long started = SystemClock.elapsedRealtime();
        while (true) {
            try {
                return process.exitValue();
            } catch (IllegalThreadStateException stillRunning) {
                if (timeoutMillis > 0
                        && SystemClock.elapsedRealtime() - started >= timeoutMillis) {
                    return null;
                }
                Thread.sleep(50);
            }
        }
    }

    static boolean forceDestroyProcess(Process process) {
        if (process == null) return false;
        try {
            // Reflection keeps the launcher compatible with Android releases whose
            // java.lang.Process does not expose destroyForcibly().
            java.lang.reflect.Method destroyForcibly =
                    process.getClass().getMethod("destroyForcibly");
            destroyForcibly.invoke(process);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return false;
        }
    }

    private static void stopProcess(Process process, Thread reader) {
        boolean interrupted = false;
        if (process != null) {
            try {
                process.destroy();
            } catch (RuntimeException failure) {
                Log.w("VoidRuntimeEnvironment", "Graceful helper-process termination failed", failure);
            }

            boolean exited = false;
            try {
                exited = waitForProcess(process, 1500) != null;
            } catch (InterruptedException exception) {
                interrupted = true;
            }

            if (!exited) {
                if (forceDestroyProcess(process)) {
                    try {
                        exited = waitForProcess(process, 1500) != null;
                    } catch (InterruptedException exception) {
                        interrupted = true;
                    }
                }
                if (!exited) {
                    Log.w("VoidRuntimeEnvironment",
                            "A helper process did not exit after termination was requested");
                }
            }
            try {
                process.getInputStream().close();
            } catch (IOException closeFailure) {
                Log.d("VoidRuntimeEnvironment", "Helper-process output stream was already closed",
                        closeFailure);
            }
        }
        if (reader != null) {
            try {
                reader.join(1000);
            } catch (InterruptedException exception) {
                interrupted = true;
            }
        }
        if (interrupted) Thread.currentThread().interrupt();
    }

    public static void redirectAndPrintJreLog() {
        if (!JRE_LOG_CAPTURE_STARTED.compareAndSet(false, true)) return;

        try {
            Log.v("jrelog", "VOID JRE log capture starting");
            Thread thread = new Thread(() -> {
                try {
                    ProcessBuilder logcat = new ProcessBuilder()
                            .command("logcat", "-v", "brief", "-s",
                                    "jrelog", "LIBGL", "NativeInput", "AndroidRuntime", "DEBUG",
                                    "libc", "EGL", "GLFW", "Renderer", "VOID-BOOT")
                            .redirectErrorStream(true);

                    for (int attempt = 0; attempt <= MAX_LOGCAT_RESTARTS; attempt++) {
                        Process clearProcess = null;
                        Process logProcess = null;
                        Thread clearReader = null;
                        Thread logReader = null;
                        try {
                            clearProcess = new ProcessBuilder().command("logcat", "-c")
                                    .redirectErrorStream(true).start();
                            clearReader = drainProcessOutput(
                                    clearProcess, false, "VoidLogcatClearDrain");
                            Integer clearExit = waitForProcess(clearProcess, 5000);
                            if (clearExit == null) {
                                stopProcess(clearProcess, clearReader);
                                clearProcess = null;
                                clearReader = null;
                                Log.w("VoidRuntimeEnvironment",
                                        "Timed out while clearing the Android log buffer");
                            } else {
                                clearReader.join(1000);
                                clearProcess = null;
                                clearReader = null;
                            }

                            logProcess = logcat.start();
                            jreLogcatProcess = logProcess;
                            logReader = drainProcessOutput(
                                    logProcess, true, "VoidJreLogcatReader");
                            int exitCode = waitForProcess(logProcess, 0);
                            logReader.join(1000);
                            if (jreLogcatProcess == logProcess) jreLogcatProcess = null;
                            logProcess = null;
                            logReader = null;

                            if (exitCode == 0) return;
                            Log.w("VoidRuntimeEnvironment",
                                    "logcat exited with code " + exitCode
                                            + "; restart " + (attempt + 1)
                                            + "/" + MAX_LOGCAT_RESTARTS);
                        } catch (InterruptedException exception) {
                            stopProcess(logProcess, logReader);
                            if (jreLogcatProcess == logProcess) jreLogcatProcess = null;
                            stopProcess(clearProcess, clearReader);
                            Thread.currentThread().interrupt();
                            VoidLogger.append("JRE log capture interrupted\\n");
                            return;
                        } catch (IOException | RuntimeException exception) {
                            stopProcess(logProcess, logReader);
                            if (jreLogcatProcess == logProcess) jreLogcatProcess = null;
                            stopProcess(clearProcess, clearReader);
                            Log.e("VoidRuntimeEnvironment",
                                    "Unable to capture JRE log output", exception);
                            VoidLogger.append("JRE log capture exception: "
                                    + Log.getStackTraceString(exception));
                        }
                    }
                    VoidLogger.append("ERROR: Unable to capture additional JRE log output.\\n");
                } finally {
                    jreLogcatProcess = null;
                    jreLogCaptureThread = null;
                    JRE_LOG_CAPTURE_STARTED.set(false);
                }
            }, "VoidJreLogcat");
            jreLogCaptureThread = thread;
            thread.setDaemon(true);
            thread.start();
        } catch (RuntimeException | Error failure) {
            jreLogCaptureThread = null;
            jreLogcatProcess = null;
            JRE_LOG_CAPTURE_STARTED.set(false);
            throw failure;
        }
    }

    public static void stopJreLogCapture() {
        Thread thread = jreLogCaptureThread;
        Process process = jreLogcatProcess;
        if (thread != null) thread.interrupt();
        if (process != null) process.destroy();
    }

    static String formatEnvironmentEntryForLog(String key, String value) {
        String safeKey = key == null ? "<null>" : key;
        String normalizedKey = safeKey.toLowerCase(java.util.Locale.ROOT)
                .replace("_", "").replace("-", "");
        // Log values only for a narrow allowlist of non-secret runtime diagnostics.
        // Custom variables are redacted by default because their names are user-controlled.
        boolean safeToLog = normalizedKey.equals("javahome")
                || normalizedKey.equals("home")
                || normalizedKey.equals("tmpdir")
                || normalizedKey.equals("ldlibrarypath")
                || normalizedKey.equals("modandroidruntime")
                || normalizedKey.equals("pojavbigcoreaffinity")
                || normalizedKey.equals("alsoftdrivers")
                || normalizedKey.equals("pojavffmpegpath");
        return safeKey + "=" + (safeToLog ? String.valueOf(value) : "[REDACTED]");
    }

    static void readCustomEnvironment(File gameHome, Map<String, String> environment)
            throws IOException {
        Objects.requireNonNull(gameHome, "gameHome");
        Objects.requireNonNull(environment, "environment");
        File customEnvironment = new File(gameHome, "custom_env.txt");
        if (!customEnvironment.exists()) return;
        if (!customEnvironment.isFile()) {
            throw new IOException("custom_env.txt is not a regular file");
        }

        File canonicalHome = gameHome.getCanonicalFile();
        File canonicalEnvironment = customEnvironment.getCanonicalFile();
        if (!canonicalHome.equals(canonicalEnvironment.getParentFile())) {
            throw new IOException("custom_env.txt resolves outside the game directory");
        }

        byte[] contents;
        try (FileInputStream input = new FileInputStream(canonicalEnvironment);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            int total = 0;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > MAX_CUSTOM_ENV_BYTES) {
                    throw new IOException("custom_env.txt exceeds the 256 KiB limit");
                }
                output.write(buffer, 0, count);
            }
            contents = output.toByteArray();
        }

        Map<String, String> parsed = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new StringReader(
                new String(contents, StandardCharsets.UTF_8)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int separator = line.indexOf('=');
                if (separator <= 0) continue;
                String key = line.substring(0, separator).trim();
                if (!key.isEmpty()) parsed.put(key, line.substring(separator + 1));
            }
        }
        environment.putAll(parsed);
    }

    private static void overrideEnvironmentVariables(Context context,
                                                       Map<String, String> environment)
            throws IOException {
        readCustomEnvironment(VoidRuntimePaths.getGameHome(context), environment);
    }

    public static void setupFfmpegEnvironment(Context context, Map<String, String> environment) {
        VoidLibraryPlugin ffmpeg = VoidLibraryPlugin.discover(
                context, VoidLibraryPlugin.ID_FFMPEG_PLUGIN);
        if (ffmpeg != null) environment.put(
                "POJAV_FFMPEG_PATH", ffmpeg.resolveAbsolutePath("libffmpeg.so"));
    }

    static void validateEnvironmentForNativeSetenv(Map<String, String> environment)
            throws IOException {
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.isEmpty() || !isEnvironmentKeyStart(key.charAt(0))) {
                throw new IOException("Invalid native environment variable name");
            }
            for (int i = 1; i < key.length(); i++) {
                char character = key.charAt(i);
                if (!isEnvironmentKeyStart(character)
                        && (character < '0' || character > '9')) {
                    throw new IOException("Invalid native environment variable name");
                }
            }

            String value = entry.getValue();
            if (value == null || value.indexOf('\0') >= 0) {
                throw new IOException("Invalid value for native environment variable " + key);
            }
        }
    }

    private static boolean isEnvironmentKeyStart(char character) {
        return (character >= 'A' && character <= 'Z')
                || (character >= 'a' && character <= 'z')
                || character == '_';
    }

    /**
     * Applies a fully validated environment map before JVM/native startup.
     * A partial application is reported as failure; callers must not continue
     * into native runtime loading with an unknown process environment.
     */
    public static void applyEnvironment(Map<String, String> environment) throws IOException {
        Objects.requireNonNull(environment, "environment");
        validateEnvironmentForNativeSetenv(environment);
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            try {
                Os.setenv(entry.getKey(), entry.getValue(), true);
            } catch (ErrnoException | IllegalArgumentException | NullPointerException exception) {
                String message = "Unable to set environment variable " + entry.getKey();
                Log.e("VoidRuntimeEnvironment", message, exception);
                throw new IOException(message, exception);
            }
        }
    }

    public static void setGameEnvironment(Context context,
                                           Map<String, String> versionSpecificEnvironment)
            throws IOException {
        Objects.requireNonNull(context, "context");
        Map<String, String> environment = new HashMap<>();
        if (versionSpecificEnvironment != null) environment.putAll(versionSpecificEnvironment);
        File modRuntimeDirectory = new File(
                VoidRuntimePaths.getCacheDirectory(context), "app_runtime_mod");
        environment.put("MOD_ANDROID_RUNTIME", modRuntimeDirectory.getAbsolutePath());
        setupFfmpegEnvironment(context, environment);
        if (VoidLauncherPreferences.PREF_BIG_CORE_AFFINITY) {
            environment.put("POJAV_BIG_CORE_AFFINITY", "1");
        }
        if (VoidLauncherPreferences.PREF_ALSOFT_FORCE_OPENSL) {
            environment.put("ALSOFT_DRIVERS", "opensl");
        }
        overrideEnvironmentVariables(context, environment);
        validateEnvironmentForNativeSetenv(environment);
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            VoidLogger.append("Added custom env: "
                    + formatEnvironmentEntryForLog(entry.getKey(), entry.getValue()) + "\\n");
        }
        applyEnvironment(environment);
    }

    public static ArrayList<String> parseJavaArguments(String arguments) {
        return VoidJavaArgumentParser.parse(arguments);
    }

    public static int getDetectedOpenGlesVersion() {
        return VoidGpuInfo.getInfo().glesMajorVersion;
    }

}
