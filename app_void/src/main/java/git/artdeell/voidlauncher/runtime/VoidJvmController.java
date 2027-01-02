package git.artdeell.voidlauncher.runtime;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.Keep;

import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.diagnostics.VoidLogger;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.blessed.voidlauncher.awt.AWTView;
import git.artdeell.voidlauncher.errors.VoidRuntimeLoadException;
import git.artdeell.voidruntime.VoidRuntimeBridge;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/** VOID-owned Java entry point for embedded JVM startup and JNI lifecycle control. */
@Keep
public final class VoidJvmController {
    static {
        loadRequiredNativeLibrary("voidruntime");
        loadRequiredNativeLibrary("voidrt");
        loadRequiredNativeLibrary("voidawt");
    }

    /**
     * Record the exact native dependency that fails during JVM bootstrap.
     * This is diagnostic-only: preserve the original LinkageError and let the
     * launch controller present it through the normal recoverable error path.
     */
    private static void loadRequiredNativeLibrary(String libraryName) {
        Log.i("VOID-BOOT", "Loading required native library: " + libraryName);
        try {
            System.loadLibrary(libraryName);
            Log.i("VOID-BOOT", "Loaded required native library: " + libraryName);
        } catch (LinkageError error) {
            String message = "Required native library failed to load: "
                    + libraryName + " (" + error.getClass().getSimpleName()
                    + ": " + error.getMessage() + ")";
            Log.e("VOID-BOOT", message, error);
            try {
                VoidLogger.append("[VOID-BOOT] " + message);
            } catch (LinkageError | RuntimeException loggingFailure) {
                Log.e("VOID-BOOT", "Could not persist native load failure", loggingFailure);
            }
            throw error;
        }
    }

    private VoidJvmController() { }

    private static boolean getCacioJavaArgs(List<String> javaArgList, boolean isJava8) {
        return VoidCacioArguments.append(javaArgList, isJava8,
                VoidRuntimePaths.getGameHome(VoidApplication.getInstance()),
                AWTView.AWT_CANVAS_WIDTH, AWTView.AWT_CANVAS_HEIGHT);
    }

    private static List<String> getJavaArgs(String runtimeHome, List<String> userArguments) {
        return VoidJavaArgumentBuilder.build(runtimeHome, userArguments,
                VoidLauncherPreferences.PREF_RAM_ALLOCATION,
                VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()),
                VoidRuntimePaths.getNativeLibraryDirectory(VoidApplication.getInstance()),
                VoidRuntimePaths.getGameHome(VoidApplication.getInstance()),
                VoidRuntimePaths.getGameDirectory(VoidApplication.getInstance()),
                VoidRuntimePaths.getAccountDirectory(VoidApplication.getInstance()),
                Build.VERSION.RELEASE, TimeZone.getDefault().getID(),
                VoidRuntimePaths.getResolverConfiguration(VoidApplication.getInstance()));
    }

    public static File findVmPath(File runtimeHomeDir, String runtimeArch) {
        return VoidJavaVmLocator.findVmPath(runtimeHomeDir, runtimeArch);
    }

    private static void relocateLdLibPath(File vmPath, List<String> extraDirs)
            throws VoidRuntimeLoadException {
        String ldLibPath = VoidRuntimeEnvironment.buildLibraryPath(vmPath,
                VoidRuntimePaths.getNativeLibraryDirectory(VoidApplication.getInstance()), extraDirs);
        java.util.Map<String, String> environment = new java.util.LinkedHashMap<>();
        environment.put("LD_LIBRARY_PATH", ldLibPath);
        try {
            VoidRuntimeEnvironment.applyEnvironment(environment);
        } catch (java.io.IOException exception) {
            throw new VoidRuntimeLoadException("Unable to configure native library path: "
                    + exception.getMessage(), 0, -1, exception);
        }
        try {
            VoidRuntimeBridge.updateLdLibraryPath(ldLibPath);
        } catch (LinkageError error) {
            throw new VoidRuntimeLoadException("Unable to update Android linker library path",
                    0, -1, error);
        }
    }

    private static void setImmutableEnvVars(File jreHome) throws VoidRuntimeLoadException {
        java.util.Map<String, String> environment = VoidRuntimeEnvironment.buildImmutableEnvironment(
                jreHome, VoidRuntimePaths.getGameHome(VoidApplication.getInstance()),
                VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()));
        try {
            VoidRuntimeEnvironment.applyEnvironment(environment);
        } catch (java.io.IOException exception) {
            throw new VoidRuntimeLoadException("Unable to configure Java runtime environment: "
                    + exception.getMessage(), 0, -1, exception);
        }
    }

    private static boolean preprocessUserArgs(List<String> args) {
        return VoidJavaArgumentPreprocessor.preprocess(args);
    }

    private static void addX86SignalWorkaround(List<String> args) {
        VoidJavaArgumentPreprocessor.addX86SignalWorkaround(args, Build.VERSION.SDK_INT,
                VoidArchitecture.getDeviceArchitecture() == VoidArchitecture.ARCH_X86);
    }

    public static void startJvm(VoidRuntimeDescriptor runtime, List<String> vmArgs,
                                List<String> classpathEntries, String mainClass,
                                List<String> applicationArgs) throws VoidRuntimeLoadException {
        VoidJvmLaunchContract.Failure invalidRequest = VoidJvmLaunchContract.validate(
                runtime == null ? null : runtime.name, classpathEntries, mainClass);
        if (invalidRequest != null) {
            throw new VoidRuntimeLoadException(
                    invalidRequest.message, invalidRequest.loadStage, -1);
        }
        if (vmArgs == null || applicationArgs == null) {
            throw new VoidRuntimeLoadException(
                    "JVM or Minecraft application arguments were not provided", 6, -1);
        }

        File runtimeHomeDir = VoidRuntimeManager.getRuntimeHome(
                VoidRuntimePaths.getRuntimeRoot(VoidApplication.getInstance()), runtime.name);
        File vmPath = findVmPath(runtimeHomeDir, runtime.arch);
        if (vmPath == null || !vmPath.isFile() || !vmPath.canRead()) {
            throw new VoidRuntimeLoadException(
                    "The selected Java VM is missing or unreadable: " + vmPath, 0, -1);
        }
        for (String classpathEntry : classpathEntries) {
            File archive = new File(classpathEntry);
            if (!archive.isFile() || !archive.canRead()) {
                throw new VoidRuntimeLoadException(
                        "A required Minecraft classpath archive is missing or unreadable: "
                                + archive.getName(), 5, -1);
            }
        }

        Log.i("VOID-BOOT", "JVM preflight passed: Java " + runtime.javaVersion
                + ", main class " + mainClass + ", classpath entries " + classpathEntries.size());
        VoidLogger.append("[VOID-BOOT] JVM preflight passed: Java " + runtime.javaVersion
                + ", mainClass=" + mainClass + ", classpath_entries=" + classpathEntries.size());

        boolean hasJavaAgent = preprocessUserArgs(vmArgs);
        List<String> runtimeArgs = new ArrayList<>();
        if (getCacioJavaArgs(runtimeArgs, runtime.javaVersion == 8)) hasJavaAgent = true;
        runtimeArgs.addAll(getJavaArgs(runtimeHomeDir.getAbsolutePath(), vmArgs));
        vmArgs.clear();

        runtimeArgs.add("-XX:ActiveProcessorCount=" + Runtime.getRuntime().availableProcessors());
        addX86SignalWorkaround(runtimeArgs);

        StringBuilder classpathBuilder = new StringBuilder().append("-Djava.class.path=");
        boolean first = true;
        for (String entry : classpathEntries) {
            if (first) first = false;
            else classpathBuilder.append(':');
            classpathBuilder.append(entry);
        }
        git.artdeell.voidlauncher.util.VoidCollections.clearQuietly(classpathEntries);
        runtimeArgs.add(classpathBuilder.toString());

        setImmutableEnvVars(runtimeHomeDir);
        relocateLdLibPath(vmPath, null);

        long javaArgsL = nativeTransferArguments(runtimeArgs.toArray(new String[0]));
        runtimeArgs.clear();
        if (javaArgsL == 0) {
            git.artdeell.voidlauncher.util.VoidCollections.clearQuietly(applicationArgs);
            throw new VoidRuntimeLoadException("Failed to transfer JVM arguments", -1, -4);
        }

        long appArgsL = nativeTransferArguments(applicationArgs.toArray(new String[0]));
        git.artdeell.voidlauncher.util.VoidCollections.clearQuietly(applicationArgs);
        if (appArgsL == 0) {
            nativeFreeArguments(javaArgsL);
            throw new VoidRuntimeLoadException("Failed to transfer application arguments", -1, -4);
        }

        Log.i("VOID-BOOT", "Loading embedded JVM " + runtime.name
                + " from " + vmPath.getAbsolutePath());
        VoidLogger.append("[VOID-BOOT] Loading embedded JVM " + runtime.name
                + " (Java " + runtime.javaVersion + ")");
        System.gc();

        boolean vmStarted = nativeLoadJVM(
                vmPath.getAbsolutePath(), javaArgsL, mainClass, appArgsL, hasJavaAgent);
        if (!vmStarted) {
            Log.e("VOID-BOOT", "Native JVM controller returned false without a pending diagnostic");
            throw new VoidRuntimeLoadException(
                    "The native JVM controller returned failure without a diagnostic; inspect the latest game log",
                    6, -1);
        }
        Log.i("VOID-BOOT", "Embedded JVM main method returned normally");
    }

    public static native long nativeTransferArguments(String[] args);
    public static native void nativeFreeArguments(long args);
    public static native boolean nativeLoadJVM(String vmPath, long javaArgsL, String mainClass,
                                                long appArgsL, boolean hasJavaAgents)
            throws VoidRuntimeLoadException;
    public static native boolean nativeSetupExit(Context context);
}
