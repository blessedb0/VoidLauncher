package git.artdeell.mojo.utils;

import androidx.annotation.NonNull;

import git.artdeell.mojo.CallbackBridge;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.minecraft.options.VoidMinecraftOptions;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.File;
import java.util.List;

/** @deprecated Use the VOID-owned Minecraft options manager. */
@Deprecated
public final class MCOptionUtils {
    private MCOptionUtils() {
    }

    public interface MCOptionListener extends VoidMinecraftOptions.MCOptionListener {
    }

    public static void load() {
        load(VoidRuntimePaths.getGameDirectory(VoidApplication.getInstance()).getAbsolutePath());
    }

    public static void load(@NonNull String folderPath) {
        VoidMinecraftOptions.load(new File(folderPath));
    }

    public static void set(String key, String value) {
        VoidMinecraftOptions.set(key, value);
    }

    public static void set(String key, List<String> values) {
        VoidMinecraftOptions.set(key, values);
    }

    public static String get(String key) {
        return VoidMinecraftOptions.get(key);
    }

    public static List<String> getAsList(String key) {
        return VoidMinecraftOptions.getAsList(key);
    }

    public static void save() {
        VoidMinecraftOptions.save();
    }

    public static int getMcScale() {
        return VoidMinecraftOptions.getMcScale(CallbackBridge.windowWidth, CallbackBridge.windowHeight);
    }

    public static void notifyListeners() {
        VoidMinecraftOptions.notifyListeners();
    }

    public static void addMCOptionListener(MCOptionListener listener) {
        VoidMinecraftOptions.addListener(listener);
    }

    public static void removeMCOptionListener(MCOptionListener listener) {
        VoidMinecraftOptions.removeListener(listener);
    }
}
