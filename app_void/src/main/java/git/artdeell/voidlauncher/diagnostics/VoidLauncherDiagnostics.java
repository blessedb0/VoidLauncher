package git.artdeell.voidlauncher.diagnostics;

import android.content.Context;
import android.os.Build;

import git.artdeell.mojo.Logger;
import git.artdeell.mojo.game.platform.RenderSpec;
import git.artdeell.mojo.utils.GpuUtils;
import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.VoidBuildInfo;
import git.artdeell.voidlauncher.memory.VoidDeviceMemory;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;

/** VOID-owned launcher and game-session diagnostic logging. */
public final class VoidLauncherDiagnostics {
    private VoidLauncherDiagnostics() {
    }

    public static void printLauncherInfo(String gameVersion, String javaArguments,
                                         RenderSpec renderer, Context context) {
        Logger.appendToLog("Info: Launcher version: " + VoidBuildInfo.VERSION_NAME);
        Logger.appendToLog("Info: Build type: " + VoidBuildInfo.BUILD_TYPE);
        Logger.appendToLog("Info: Architecture: "
                + VoidArchitecture.archAsString(VoidArchitecture.getDeviceArchitecture()));
        Logger.appendToLog("Info: Device model: " + Build.MANUFACTURER + " " + Build.MODEL);
        Logger.appendToLog("Info: API version: " + Build.VERSION.SDK_INT);
        Logger.appendToLog("Info: Selected game version: " + gameVersion);
        Logger.appendToLog("Info: Custom Java arguments: \"" + javaArguments + "\"");
        GpuUtils.GLInfo info = GpuUtils.getGlInfo();
        Logger.appendToLog("Info: Total RAM on device: "
                + VoidDeviceMemory.getTotalMemoryMegabytes(context) + " Mb");
        Logger.appendToLog("Info: RAM allocated: "
                + VoidLauncherPreferences.PREF_RAM_ALLOCATION + " Mb");
        Logger.appendToLog("Info: Graphics device: " + info.vendor + " " + info.renderer
                + " (OpenGL ES " + info.glesMajorVersion + ")");
        Logger.appendToLog("Info: Selected renderer: " + renderer.tag()
                + " (" + renderer.name() + ")");
    }
}
