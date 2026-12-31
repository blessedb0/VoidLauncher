package git.artdeell.voidlauncher.diagnostics;

import android.content.Context;
import android.os.Build;

import git.artdeell.voidlauncher.diagnostics.VoidLogger;
import git.artdeell.mojo.game.renderer.RenderSpec;
import git.artdeell.voidlauncher.graphics.VoidGpuInfo;
import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.VoidBuildInfo;
import git.artdeell.voidlauncher.memory.VoidDeviceMemory;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;

/** VOID-owned launcher and game-session diagnostic logging. */
public final class VoidLauncherDiagnostics {
    private VoidLauncherDiagnostics() {
    }

    static String formatJavaArgumentsForLog(String javaArguments) {
        return javaArguments == null || javaArguments.trim().isEmpty()
                ? "none" : "[redacted]";
    }

    static String formatRendererForLog(RenderSpec renderer) {
        if (renderer == null) return "unavailable";
        try {
            String tag = renderer.tag();
            String name = renderer.name();
            if (isBlank(tag) && isBlank(name)) return "unknown";
            if (isBlank(tag)) return name;
            if (isBlank(name)) return tag;
            return tag + " (" + name + ")";
        } catch (RuntimeException exception) {
            return "unavailable";
        }
    }

    static String formatTotalMemoryForLog(Context context) {
        try {
            int memoryMegabytes = VoidDeviceMemory.getTotalMemoryMegabytes(context);
            return memoryMegabytes < 0 ? "unavailable" : memoryMegabytes + " Mb";
        } catch (RuntimeException exception) {
            return "unavailable";
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void printLauncherInfo(String gameVersion, String javaArguments,
                                         RenderSpec renderer, Context context) {
        VoidLogger.append("Info: Launcher version: " + VoidBuildInfo.VERSION_NAME);
        VoidLogger.append("Info: Build type: " + VoidBuildInfo.BUILD_TYPE);
        VoidLogger.append("Info: Architecture: "
                + VoidArchitecture.archAsString(VoidArchitecture.getDeviceArchitecture()));
        VoidLogger.append("Info: Device model: " + Build.MANUFACTURER + " " + Build.MODEL);
        VoidLogger.append("Info: API version: " + Build.VERSION.SDK_INT);
        VoidLogger.append("Info: Selected game version: " + gameVersion);
        VoidLogger.append("Info: Custom Java arguments: " + formatJavaArgumentsForLog(javaArguments));
        VoidGpuInfo.Info info = VoidGpuInfo.getInfo();
        VoidLogger.append("Info: Total RAM on device: " + formatTotalMemoryForLog(context));
        VoidLogger.append("Info: RAM allocated: "
                + VoidLauncherPreferences.PREF_RAM_ALLOCATION + " Mb");
        VoidLogger.append("Info: Graphics device: " + info.vendor + " " + info.renderer
                + " (OpenGL ES " + info.glesMajorVersion + ")");
        VoidLogger.append("Info: Selected renderer: " + formatRendererForLog(renderer));
    }
}
