package git.artdeell.voidlauncher.cache;

import android.util.Log;

import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/** VOID-owned bounded cleanup for downloaded mod icons. */
public final class VoidIconCacheJanitor {
    public static final long CACHE_SIZE_LIMIT = 104857600L;
    public static final long CACHE_BRINGDOWN = 52428800L;

    private static final Object LOCK = new Object();
    private static Future<?> sJanitorFuture;
    private static boolean sJanitorRan;

    private VoidIconCacheJanitor() {
    }

    public static void runJanitor() {
        synchronized (LOCK) {
            if (sJanitorFuture != null || sJanitorRan) return;
            File cacheDirectory = new File(
                    VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()),
                    "mod_icons");
            sJanitorFuture = VoidApplication.sExecutorService.submit(() -> {
                try {
                    int removed = cleanup(cacheDirectory, CACHE_SIZE_LIMIT, CACHE_BRINGDOWN);
                    Log.i("VoidIconCacheJanitor", "Removed " + removed + " cached icon files");
                } finally {
                    synchronized (LOCK) {
                        sJanitorFuture = null;
                        sJanitorRan = true;
                    }
                }
            });
        }
    }

    public static void waitForJanitorToFinish() {
        Future<?> future;
        synchronized (LOCK) {
            future = sJanitorFuture;
        }
        if (future == null) return;
        try {
            future.get();
        } catch (ExecutionException exception) {
            throw new RuntimeException("Icon cache cleanup failed", exception.getCause());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting for icon cache cleanup", exception);
        }
    }

    static int cleanup(File cacheDirectory, long sizeLimit, long bringdown) {
        if (cacheDirectory == null || !cacheDirectory.isDirectory() || !cacheDirectory.canRead()) return 0;
        File[] files = cacheDirectory.listFiles();
        if (files == null) return 0;

        List<File> writableFiles = new ArrayList<>(files.length);
        long totalSize = 0L;
        for (File file : files) {
            if (!file.isFile() || !file.canRead()) continue;
            totalSize += file.length();
            if (file.canWrite()) writableFiles.add(file);
        }
        if (totalSize < sizeLimit) return 0;

        Collections.sort(writableFiles, Comparator.comparingLong(File::lastModified));
        int removed = 0;
        for (File file : writableFiles) {
            if (totalSize < bringdown) break;
            long fileSize = file.length();
            if (file.delete()) {
                totalSize -= fileSize;
                removed++;
            }
        }
        return removed;
    }
}
