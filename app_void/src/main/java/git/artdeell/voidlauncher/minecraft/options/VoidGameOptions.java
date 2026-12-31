package git.artdeell.voidlauncher.minecraft.options;

import android.util.Log;

import git.artdeell.voidlauncher.graphics.VoidGpuInfo;

import java.io.File;
import java.util.Locale;

/** VOID-owned launcher compatibility adjustments for Minecraft's options.txt. */
public final class VoidGameOptions {
    private VoidGameOptions() {
    }

    public static int parseIntDefault(String value, int defaultValue) {
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    /**
     * Preserves the launcher's established compatibility behavior while using the VOID options
     * store. This method is intentionally separate from performance tuning.
     */
    public static void fixOptions(File gameDirectory, boolean isLtw) {
        try {
            VoidMinecraftOptions.load(gameDirectory);
        } catch (Exception exception) {
            Log.e("VoidGameOptions", "Failed to load Minecraft options", exception);
        }

        if (isLtw) fixDeathCloud();
        disableFullscreen();
        disableNarrator();
        enableSmoothLighting();

        try {
            VoidMinecraftOptions.save();
        } catch (Exception exception) {
            Log.e("VoidGameOptions", "Failed to save Minecraft options", exception);
        }
    }

    private static void fixDeathCloud() {
        VoidGpuInfo.Info info = VoidGpuInfo.getInfo();
        if (!info.isArm()) return;
        int cloudRange = parseIntDefault(VoidMinecraftOptions.get("cloudRange"), 128);
        if (cloudRange <= 64) return;
        VoidMinecraftOptions.set("cloudRange", "64");
    }

    private static void disableNarrator() {
        if (parseIntDefault(VoidMinecraftOptions.get("narrator"), 0) == 0) return;
        VoidMinecraftOptions.set("narrator", "0");
    }

    private static void disableFullscreen() {
        String fullscreen = VoidMinecraftOptions.get("fullscreen");
        if (fullscreen == null) return;
        if ("true".equals(fullscreen)) VoidMinecraftOptions.set("fullscreen", "false");
        else if ("1".equals(fullscreen)) VoidMinecraftOptions.set("fullscreen", "0");
    }

    private static void enableSmoothLighting() {
        String ambientOcclusion = VoidMinecraftOptions.get("ao");
        if (ambientOcclusion == null) return;
        String normalized = ambientOcclusion.trim().toLowerCase(Locale.ROOT);
        if ("0".equals(normalized)) VoidMinecraftOptions.set("ao", "1");
        else if ("false".equals(normalized)) VoidMinecraftOptions.set("ao", "true");
    }
}
