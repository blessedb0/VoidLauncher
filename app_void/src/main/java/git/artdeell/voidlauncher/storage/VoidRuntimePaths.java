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

    public static File getGameDirectory(Context context) {
        return new File(getGameHome(context), ".minecraft");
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
