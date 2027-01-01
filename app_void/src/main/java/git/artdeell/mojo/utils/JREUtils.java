package git.artdeell.mojo.utils;

import android.content.Context;

import git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment;

import java.util.ArrayList;
import java.util.Map;

/** @deprecated Use VOID runtime environment APIs; JNI entry points remain here until native migration. */
@Deprecated
public class JREUtils {
    public static void redirectAndPrintJRELog() {
        VoidRuntimeEnvironment.redirectAndPrintJreLog();
    }

    public static void setupFfmpegEnv(Context context, Map<String, String> environment) {
        VoidRuntimeEnvironment.setupFfmpegEnvironment(context, environment);
    }

    public static void setGameEnvironment(Context context,
                                          Map<String, String> versionSpecificEnvironment) throws Throwable {
        VoidRuntimeEnvironment.setGameEnvironment(context, versionSpecificEnvironment);
    }

    public static ArrayList<String> parseJavaArguments(String arguments) {
        return VoidRuntimeEnvironment.parseJavaArguments(arguments);
    }

    public static int getDetectedVersion() {
        return VoidRuntimeEnvironment.getDetectedOpenGlesVersion();
    }

    // These JNI symbols still target the legacy Mojo native bridge.
    public static native int chdir(String path);
    public static native void setLdLibraryPath(String ldLibraryPath);
    public static native void setLibraryOverrides(String basePath, String overrideLibraries);

    static {
        // JREUtils JNI compatibility entry points are implemented by VOID.
        // The JVM lifecycle DSO is loaded explicitly by VoidJvmController.
        // AWT is a JVM startup dependency, not a renderer-menu/runtime-helper dependency.
        // VoidJvmController loads it immediately before embedded JVM startup.
        System.loadLibrary("voidruntime");
    }
}
