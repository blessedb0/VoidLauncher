package git.artdeell.mojo.utils.jre;

import static git.artdeell.mojo.Tools.NATIVE_LIB_DIR;

import android.content.Context;
import android.os.Build;
import android.system.ErrnoException;
import android.system.Os;
import android.util.Log;


import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.mojo.Logger;
import git.artdeell.mojo.Tools;
import git.blessed.voidlauncher.awt.AWTView;
import git.artdeell.voidlauncher.runtime.VoidRuntimeDescriptor;
import git.artdeell.voidlauncher.runtime.VoidRuntimeManager;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.utils.JREUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;

public class JavaRunner {

    private static boolean getCacioJavaArgs(List<String> javaArgList, boolean isJava8) {
        return git.artdeell.voidlauncher.runtime.VoidCacioArguments.append(
                javaArgList,
                isJava8,
                new File(Tools.DIR_GAME_HOME),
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
                LauncherPreferences.PREF_RAM_ALLOCATION,
                Tools.DIR_CACHE,
                new File(NATIVE_LIB_DIR),
                new File(Tools.DIR_GAME_HOME),
                new File(Tools.DIR_GAME_NEW),
                new File(Tools.DIR_ACCOUNT_NEW),
                Build.VERSION.RELEASE,
                TimeZone.getDefault().getID(),
                new File(Tools.DIR_DATA, "resolv.conf")
        );
    }

    /** @deprecated Use VoidJavaVmLocator for runtime VM discovery. */
    @Deprecated
    public static File findVmPath(File runtimeHomeDir, String runtimeArch) {
        return git.artdeell.voidlauncher.runtime.VoidJavaVmLocator.findVmPath(runtimeHomeDir, runtimeArch);
    }

    private static void relocateLdLibPath(File vmPath, List<String> extraDirs) {
        // Java directory layout:
        // .../server/libjvm.so
        // .../libjava.so
        // and so on. Hotspot itself relies on this we also rely on this.
        File vmDir = Objects.requireNonNull(vmPath.getParentFile());
        File libsDir = Objects.requireNonNull(vmDir.getParentFile());
        StringBuilder libPathBuilder =  new StringBuilder()
                .append(libsDir.getAbsolutePath()).append(":")
                .append(NATIVE_LIB_DIR).append(':')
                .append(vmDir.getAbsolutePath()).append(':')
                .append(new File(libsDir, "jli").getAbsolutePath());

        if(extraDirs != null) for(String path : extraDirs) {
            libPathBuilder.append(':').append(path);
        }

        String ldLibPath = libPathBuilder.toString();
        try {
            Os.setenv("LD_LIBRARY_PATH", ldLibPath, true);
        }catch (ErrnoException e) {
            throw new RuntimeException(e);
        }
        JREUtils.setLdLibraryPath(ldLibPath);
    }

    private static void setImmutableEnvVars(File jreHome) {
        try {
            Os.setenv("JAVA_HOME", jreHome.getAbsolutePath(), true);
            Os.setenv("HOME", Tools.DIR_GAME_HOME, true);
            Os.setenv("TMPDIR", Tools.DIR_CACHE.getAbsolutePath(), true);
        }catch (ErrnoException e) {
            throw new RuntimeException(e);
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
        File runtimeHomeDir = VoidRuntimeManager.getRuntimeHome(new File(Tools.MULTIRT_HOME), runtime.name);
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
        Tools.maybeClearList(classpathEntries);
        runtimeArgs.add(classpathBuilder.toString());

        setImmutableEnvVars(runtimeHomeDir);
        relocateLdLibPath(vmPath, null);

        // Since this function never returns, under normal circumstances these strings will never be
        // freed. Move them to manually-managed memory and invalidate references here to reduce memory
        // footprint
        long javaArgsL = nativeTransferArguments(runtimeArgs.toArray(new String[0]));
        runtimeArgs.clear();

        long appArgsL = nativeTransferArguments(applicationArgs.toArray(new String[0]));
        Tools.maybeClearList(applicationArgs);

        if(javaArgsL == 0 || appArgsL == 0)
            throw new VMLoadException("Failed to transfer arguments", -1, -4);

        Logger.appendToLog("About to load JVM runtime " + runtime.name + " (Java " + runtime.javaVersion + ")");

        System.gc();

        nativeLoadJVM(vmPath.getAbsolutePath(), javaArgsL, mainClass, appArgsL, hasJavaAgent);
    }

    public static native long nativeTransferArguments(String[] args);

    public static native boolean nativeLoadJVM(String vmPath, long javaArgsL, String mainClass, long appArgsL, boolean hasJavaAgents) throws VMLoadException;
    public static native void nativeSetupExit(Context context);
}
