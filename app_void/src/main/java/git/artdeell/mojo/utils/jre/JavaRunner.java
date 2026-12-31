package git.artdeell.mojo.utils.jre;


import android.content.Context;
import android.os.Build;


import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.diagnostics.VoidLogger;
import git.artdeell.voidlauncher.VoidApplication;
import git.blessed.voidlauncher.awt.AWTView;
import git.artdeell.voidlauncher.runtime.VoidRuntimeDescriptor;
import git.artdeell.voidlauncher.runtime.VoidRuntimeManager;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

public class JavaRunner {

    private static boolean getCacioJavaArgs(List<String> javaArgList, boolean isJava8) {
        return git.artdeell.voidlauncher.runtime.VoidCacioArguments.append(
                javaArgList,
                isJava8,
                git.artdeell.voidlauncher.storage.VoidRuntimePaths.getGameHome(VoidApplication.getInstance()),
                AWTView.AWT_CANVAS_WIDTH,
                AWTView.AWT_CANVAS_HEIGHT
        );
    }

    /**
     *  Gives an argument list filled with both the user args
     *  and the auto-generated ones (eg. the window resolution).
     * @return A list filled with args.
     */
    private static List<String> getJavaArgs(String runtimeHome, List<String> userArguments) {
        return git.artdeell.voidlauncher.runtime.VoidJavaArgumentBuilder.build(
                runtimeHome,
                userArguments,
                VoidLauncherPreferences.PREF_RAM_ALLOCATION,
                git.artdeell.voidlauncher.storage.VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()),
                git.artdeell.voidlauncher.storage.VoidRuntimePaths.getNativeLibraryDirectory(VoidApplication.getInstance()),
                git.artdeell.voidlauncher.storage.VoidRuntimePaths.getGameHome(VoidApplication.getInstance()),
                git.artdeell.voidlauncher.storage.VoidRuntimePaths.getGameDirectory(VoidApplication.getInstance()),
                git.artdeell.voidlauncher.storage.VoidRuntimePaths.getAccountDirectory(VoidApplication.getInstance()),
                Build.VERSION.RELEASE,
                TimeZone.getDefault().getID(),
                git.artdeell.voidlauncher.storage.VoidRuntimePaths.getResolverConfiguration(VoidApplication.getInstance())
        );
    }

    /** @deprecated Use VoidJavaVmLocator for runtime VM discovery. */
    @Deprecated
    public static File findVmPath(File runtimeHomeDir, String runtimeArch) {
        return git.artdeell.voidlauncher.runtime.VoidJavaVmLocator.findVmPath(runtimeHomeDir, runtimeArch);
    }

    private static void relocateLdLibPath(File vmPath, List<String> extraDirs) throws VMLoadException {
        String ldLibPath = git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment.buildLibraryPath(
                vmPath, git.artdeell.voidlauncher.storage.VoidRuntimePaths.getNativeLibraryDirectory(VoidApplication.getInstance()), extraDirs);
        java.util.Map<String, String> environment = new java.util.LinkedHashMap<>();
        environment.put("LD_LIBRARY_PATH", ldLibPath);
        try {
            git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment.applyEnvironment(environment);
        } catch (java.io.IOException exception) {
            throw new VMLoadException("Unable to configure native library path: "
                    + exception.getMessage(), 0, -1, exception);
        }
        try {
            git.artdeell.voidruntime.VoidRuntimeBridge.updateLdLibraryPath(ldLibPath);
        } catch (LinkageError error) {
            throw new VMLoadException("Unable to update Android linker library path",
                    0, -1, error);
        }
    }

    private static void setImmutableEnvVars(File jreHome) throws VMLoadException {
        java.util.Map<String, String> environment =
                git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment.buildImmutableEnvironment(
                        jreHome, git.artdeell.voidlauncher.storage.VoidRuntimePaths.getGameHome(VoidApplication.getInstance()), git.artdeell.voidlauncher.storage.VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()));
        try {
            git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment.applyEnvironment(environment);
        } catch (java.io.IOException exception) {
            throw new VMLoadException("Unable to configure Java runtime environment: "
                    + exception.getMessage(), 0, -1, exception);
        }
    }

    private static boolean preprocessUserArgs(List<String> args) {
        return git.artdeell.voidlauncher.runtime.VoidJavaArgumentPreprocessor.preprocess(args);
    }

    private static void addx86SignalWorkaround(List<String> args) {
        git.artdeell.voidlauncher.runtime.VoidJavaArgumentPreprocessor.addX86SignalWorkaround(
                args,
                Build.VERSION.SDK_INT,
                VoidArchitecture.getDeviceArchitecture() == VoidArchitecture.ARCH_X86
        );
    }

    /**
     * Start the Java(tm) Virtual Machine.
     * @param runtime the Runtime that we're starting.
     * @param vmArgs the command line parameters for the virtual machine
     * @param classpathEntries the absolute path for each classpath entry
     * @param mainClass the application main class
     * @param applicationArgs the application arguments
     * @throws VMLoadException if an error occurred during VM loading
     */
    public static void startJvm(VoidRuntimeDescriptor runtime, List<String> vmArgs, List<String> classpathEntries, String mainClass, List<String> applicationArgs) throws VMLoadException{
        File runtimeHomeDir = VoidRuntimeManager.getRuntimeHome(git.artdeell.voidlauncher.storage.VoidRuntimePaths.getRuntimeRoot(VoidApplication.getInstance()), runtime.name);
        File vmPath = findVmPath(runtimeHomeDir, runtime.arch);
        if(vmPath == null) {
            throw new VMLoadException("Unable to find the Java VM", 0, -1);
        }

        boolean hasJavaAgent = preprocessUserArgs(vmArgs);
        List<String> runtimeArgs = new ArrayList<>();
        if(getCacioJavaArgs(runtimeArgs,runtime.javaVersion == 8)) hasJavaAgent = true;
        runtimeArgs.addAll(getJavaArgs(runtimeHomeDir.getAbsolutePath(), vmArgs));
        vmArgs.clear();


        runtimeArgs.add("-XX:ActiveProcessorCount=" + java.lang.Runtime.getRuntime().availableProcessors());
        addx86SignalWorkaround(runtimeArgs);
        StringBuilder classpathBuilder = new StringBuilder().append("-Djava.class.path=");
        boolean first = true;
        for(String entry : classpathEntries) {
            if(first) first = false;
            else classpathBuilder.append(':');
            classpathBuilder.append(entry);
        }
        git.artdeell.voidlauncher.util.VoidCollections.clearQuietly(classpathEntries);
        runtimeArgs.add(classpathBuilder.toString());

        setImmutableEnvVars(runtimeHomeDir);
        relocateLdLibPath(vmPath, null);

        // Since this function never returns, under normal circumstances these strings will never be
        // freed. Move them to manually-managed memory and invalidate references here to reduce memory
        // footprint
        long javaArgsL = nativeTransferArguments(runtimeArgs.toArray(new String[0]));
        runtimeArgs.clear();
        if(javaArgsL == 0) {
            git.artdeell.voidlauncher.util.VoidCollections.clearQuietly(applicationArgs);
            throw new VMLoadException("Failed to transfer JVM arguments", -1, -4);
        }

        long appArgsL = nativeTransferArguments(applicationArgs.toArray(new String[0]));
        git.artdeell.voidlauncher.util.VoidCollections.clearQuietly(applicationArgs);
        if(appArgsL == 0) {
            nativeFreeArguments(javaArgsL);
            throw new VMLoadException("Failed to transfer application arguments", -1, -4);
        }

        VoidLogger.append("About to load JVM runtime " + runtime.name + " (Java " + runtime.javaVersion + ")");

        System.gc();

        boolean vmStarted = nativeLoadJVM(
                vmPath.getAbsolutePath(), javaArgsL, mainClass, appArgsL, hasJavaAgent);
        if (!vmStarted) {
            throw new VMLoadException(
                    "The native JVM controller returned failure without a diagnostic",
                    6, -1);
        }
    }

    public static native long nativeTransferArguments(String[] args);

    /** Releases a native argument buffer when ownership cannot be transferred to the JVM. */
    public static native void nativeFreeArguments(long args);

    public static native boolean nativeLoadJVM(String vmPath, long javaArgsL, String mainClass, long appArgsL, boolean hasJavaAgents) throws VMLoadException;
    public static native void nativeSetupExit(Context context);
}
