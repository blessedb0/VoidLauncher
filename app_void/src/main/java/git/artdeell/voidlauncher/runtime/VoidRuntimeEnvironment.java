package git.artdeell.voidlauncher.runtime;

import android.content.Context;
import android.system.Os;
import android.util.Log;

import git.artdeell.voidlauncher.graphics.VoidGpuInfo;
import git.artdeell.voidlauncher.diagnostics.VoidLogger;
import git.artdeell.voidlauncher.plugins.VoidLibraryPlugin;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.File;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Builds the process environment required by an Android-hosted JVM. */
public final class VoidRuntimeEnvironment {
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

    public static void redirectAndPrintJreLog() {
        Log.v("jrelog", "VOID JRE log capture starting");
        Thread thread = new Thread(() -> {
            ProcessBuilder logcat = new ProcessBuilder()
                    .command("logcat", "-v", "brief", "-s",
                            "jrelog", "LIBGL", "NativeInput", "AndroidRuntime", "DEBUG",
                            "libc", "EGL", "GLFW", "Renderer", "VOID-BOOT")
                    .redirectErrorStream(true);
            for (int attempt = 0; attempt <= MAX_LOGCAT_RESTARTS; attempt++) {
                try {
                    new ProcessBuilder().command("logcat", "-c")
                            .redirectErrorStream(true).start().waitFor();
                    java.lang.Process process = logcat.start();
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = process.getInputStream().read(buffer)) != -1) {
                        VoidLogger.append(new String(buffer, 0, length, StandardCharsets.UTF_8));
                    }
                    int exitCode = process.waitFor();
                    if (exitCode == 0) return;
                    Log.w("VoidRuntimeEnvironment", "logcat exited with code " + exitCode
                            + "; restart " + (attempt + 1) + "/" + MAX_LOGCAT_RESTARTS);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    VoidLogger.append("JRE log capture interrupted\\n");
                    return;
                } catch (Throwable throwable) {
                    Log.e("VoidRuntimeEnvironment", "Exception on JRE log capture thread", throwable);
                    VoidLogger.append("JRE log capture exception: "
                            + Log.getStackTraceString(throwable));
                }
            }
            VoidLogger.append("ERROR: Unable to capture additional JRE log output.\\n");
        }, "VoidJreLogcat");
        thread.setDaemon(true);
        thread.start();
    }

    static String formatEnvironmentEntryForLog(String key, String value) {
        String safeKey = key == null ? "<null>" : key;
        String normalizedKey = safeKey.toLowerCase(java.util.Locale.ROOT);
        boolean sensitive = normalizedKey.contains("token")
                || normalizedKey.contains("secret")
                || normalizedKey.contains("password")
                || normalizedKey.contains("passwd")
                || normalizedKey.contains("authorization")
                || normalizedKey.contains("credential")
                || normalizedKey.contains("api_key")
                || normalizedKey.contains("api-key")
                || normalizedKey.contains("access_key")
                || normalizedKey.contains("access-key")
                || normalizedKey.contains("private_key")
                || normalizedKey.contains("private-key")
                || normalizedKey.contains("session")
                || normalizedKey.contains("cookie");
        return safeKey + "=" + (sensitive ? "[REDACTED]" : String.valueOf(value));
    }

    private static void overrideEnvironmentVariables(Context context,
                                                       Map<String, String> environment)
            throws IOException {
        File customEnvironment = new File(VoidRuntimePaths.getGameHome(context), "custom_env.txt");
        if (!customEnvironment.isFile()) return;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(customEnvironment), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int separator = line.indexOf('=');
                if (separator <= 0) continue;
                String key = line.substring(0, separator).trim();
                if (!key.isEmpty()) environment.put(key, line.substring(separator + 1));
            }
        }
    }

    public static void setupFfmpegEnvironment(Context context, Map<String, String> environment) {
        VoidLibraryPlugin ffmpeg = VoidLibraryPlugin.discover(
                context, VoidLibraryPlugin.ID_FFMPEG_PLUGIN);
        if (ffmpeg != null) environment.put(
                "POJAV_FFMPEG_PATH", ffmpeg.resolveAbsolutePath("libffmpeg.so"));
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
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            VoidLogger.append("Added custom env: "
                    + formatEnvironmentEntryForLog(entry.getKey(), entry.getValue()) + "\\n");
            try {
                Os.setenv(entry.getKey(), entry.getValue(), true);
            } catch (NullPointerException exception) {
                Log.e("VoidRuntimeEnvironment",
                        "Unable to set environment variable " + entry.getKey(), exception);
            }
        }
    }

    public static ArrayList<String> parseJavaArguments(String arguments) {
        return VoidJavaArgumentParser.parse(arguments);
    }

    public static int getDetectedOpenGlesVersion() {
        return VoidGpuInfo.getInfo().glesMajorVersion;
    }

}
