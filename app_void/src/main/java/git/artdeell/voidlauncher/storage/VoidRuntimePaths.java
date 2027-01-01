package git.artdeell.voidlauncher.storage;

import android.content.Context;

import java.io.File;

/** Resolves application-owned runtime, account and game paths without Tools globals. */
public final class VoidRuntimePaths {
    private VoidRuntimePaths() {
    }

    public static File getGameHome(Context context) {
        if (context == null) throw new IllegalArgumentException("context == null");
        File root = VoidStoragePaths.getGameStorageRoot(context);
        if (root == null) throw new IllegalStateException("Game storage is unavailable");
        return root;
    }

    /**
     * Returns the launcher's global .minecraft directory (versions/libraries/assets).
     * This is intentionally distinct from VoidInstance.getGameDirectory(), which points
     * to the selected instance's saves, mods and configuration directory.
     */
    public static File getGameDirectory(Context context) {
        return resolveGameLayout(context).gameDirectory;
    }

    public static GameLayout resolveGameLayout(Context context) {
        return resolveGameLayout(getGameHome(context));
    }

    public static GameLayout resolveGameLayout(File gameHome) {
        if (gameHome == null) throw new IllegalArgumentException("gameHome == null");
        File gameDirectory = new File(gameHome, ".minecraft");
        return new GameLayout(
                gameHome,
                gameDirectory,
                new File(gameDirectory, "versions"),
                new File(gameDirectory, "libraries"),
                new File(gameDirectory, "crash-reports"),
                new File(gameDirectory, "assets"),
                new File(gameDirectory, "resources"),
                new File(gameHome, "controlmap"),
                new File(new File(gameHome, "controlmap"), "default.json")
        );
    }

    public static final class GameLayout {
        public final File gameHome;
        public final File gameDirectory;
        public final File versionsDirectory;
        public final File librariesDirectory;
        public final File crashReportsDirectory;
        public final File assetsDirectory;
        public final File obsoleteResourcesDirectory;
        public final File controlMapsDirectory;
        public final File defaultControlLayout;

        private GameLayout(File gameHome, File gameDirectory, File versionsDirectory,
                           File librariesDirectory, File crashReportsDirectory,
                           File assetsDirectory, File obsoleteResourcesDirectory,
                           File controlMapsDirectory, File defaultControlLayout) {
            this.gameHome = gameHome;
            this.gameDirectory = gameDirectory;
            this.versionsDirectory = versionsDirectory;
            this.librariesDirectory = librariesDirectory;
            this.crashReportsDirectory = crashReportsDirectory;
            this.assetsDirectory = assetsDirectory;
            this.obsoleteResourcesDirectory = obsoleteResourcesDirectory;
            this.controlMapsDirectory = controlMapsDirectory;
            this.defaultControlLayout = defaultControlLayout;
        }
    }



    public static File getAccountDirectory(Context context) {
        return new File(getDataDirectory(context), "accounts");
    }

    public static File getRuntimeRoot(Context context) {
        return new File(getDataDirectory(context), "runtimes");
    }

    public static File getCacheDirectory(Context context) {
        if (context == null) throw new IllegalArgumentException("context == null");
        return context.getCacheDir();
    }

    public static File getDataDirectory(Context context) {
        if (context == null) throw new IllegalArgumentException("context == null");
        File dataDirectory = context.getFilesDir().getParentFile();
        if (dataDirectory == null) throw new IllegalStateException("Application data directory is unavailable");
        return dataDirectory;
    }

    public static File getNativeLibraryDirectory(Context context) {
        if (context == null) throw new IllegalArgumentException("context == null");
        String nativeLibraryDirectory = context.getApplicationInfo().nativeLibraryDir;
        if (nativeLibraryDirectory == null) throw new IllegalStateException("Native library directory is unavailable");
        return new File(nativeLibraryDirectory);
    }

    public static File getResolverConfiguration(Context context) {
        return new File(getDataDirectory(context), "resolv.conf");
    }
}
