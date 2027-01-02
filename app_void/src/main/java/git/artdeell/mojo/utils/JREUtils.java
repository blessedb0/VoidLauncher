package git.artdeell.mojo.utils;

import android.content.Context;

import git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment;
import git.artdeell.voidruntime.VoidRuntimeBridge;

import java.util.ArrayList;
import java.util.Map;

/**
 * @deprecated Use VOID runtime environment and bridge APIs. This class remains
 * only as a source/binary-compatible adapter for older Java callers.
 */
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

    /**
     * Legacy compatibility adapter. The native implementation belongs to VOID.
     */
    public static int chdir(String path) {
        return VoidRuntimeBridge.changeWorkingDirectory(path);
    }

    /**
     * Legacy compatibility adapter. Defers native library initialization until
     * a caller actually needs the linker-path operation.
     */
    public static void setLdLibraryPath(String ldLibraryPath) {
        VoidRuntimeBridge.updateLdLibraryPath(ldLibraryPath);
    }

    /**
     * Legacy compatibility adapter for VOID's native library override registry.
     */
    public static void setLibraryOverrides(String basePath, String overrideLibraries) {
        VoidRuntimeBridge.setLibraryOverrides(basePath, overrideLibraries);
    }
}
