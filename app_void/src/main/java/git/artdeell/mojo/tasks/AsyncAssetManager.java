package git.artdeell.mojo.tasks;

import android.content.Context;
import android.content.res.AssetManager;

import git.artdeell.mojo.Tools;
import git.artdeell.voidlauncher.assets.VoidAssetManager;

import java.io.File;
import java.io.IOException;

/** @deprecated Use the VOID-owned asset manager. */
@Deprecated
public final class AsyncAssetManager {
    private AsyncAssetManager() {
    }

    public static void unpackRuntime(AssetManager assets) {
        VoidAssetManager.unpackRuntime(assets);
    }

    public static void unpackSingleFiles(Context context) {
        VoidAssetManager.unpackSingleFiles(context);
    }

    public static void unpackComponents(Context context) {
        VoidAssetManager.unpackComponents(context);
    }

    public static void extractDefaultSettings(Context context, File gameDirectory) {
        try {
            VoidAssetManager.extractDefaultSettings(context, gameDirectory);
        } catch (IOException exception) {
            Tools.showError(context, exception);
        }
    }
}
