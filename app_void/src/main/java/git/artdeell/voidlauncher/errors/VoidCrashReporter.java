package git.artdeell.voidlauncher.errors;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.AtomicFile;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import git.artdeell.voidlauncher.VoidBuildInfo;
import git.artdeell.voidlauncher.VoidAppInfo;
import git.artdeell.voidlauncher.io.VoidFiles;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;
import git.artdeell.voidlauncher.util.VoidErrorFormatter;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** VOID-owned crash report persistence. */
public final class VoidCrashReporter {
    private static final String TAG = "VoidCrashReport";
    private static final int MAX_STACK_TRACE_CHARS = 256 * 1024;

    private VoidCrashReporter() {
    }

    /**
     * Serializes same-process writes and takes an OS file lock for writers in other
     * Android processes. AtomicFile protects replacement; the lock prevents two
     * processes from racing its backup/rename sequence.
     */
    public static synchronized CrashReport save(Context context, Throwable throwable) {
        File gameHome = null;
        File crashRoot = null;
        boolean storageAllowed = false;
        try {
            gameHome = VoidStoragePaths.getGameStorageRoot(context);
            storageAllowed = (Build.VERSION.SDK_INT < 23 || Build.VERSION.SDK_INT >= 29
                    || ActivityCompat.checkSelfPermission(context,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
                    && gameHome != null;
            crashRoot = storageAllowed ? gameHome : VoidRuntimePaths.getDataDirectory(context);
        } catch (Throwable pathFailure) {
            Log.e(TAG, "Unable to resolve primary crash-report storage: "
                    + VoidCrashReportText.summarize(pathFailure));
        }
        if (crashRoot == null) {
            try {
                crashRoot = VoidRuntimePaths.getCacheDirectory(context);
            } catch (Throwable cacheFailure) {
                Log.e(TAG, "Unable to resolve fallback crash-report storage: "
                        + VoidCrashReportText.summarize(cacheFailure));
            }
        }
        if (crashRoot == null) {
            return new CrashReport(new File("latestcrash.txt"), false);
        }

        CrashReport primary = writeCrashReport(crashRoot, throwable);
        if (primary.savedSuccessfully) return primary;

        // A full or unavailable shared-storage volume must not prevent a private fallback.
        try {
            File cacheRoot = VoidRuntimePaths.getCacheDirectory(context);
            if (cacheRoot != null && !cacheRoot.equals(crashRoot)) {
                CrashReport fallback = writeCrashReport(cacheRoot, throwable);
                if (fallback.savedSuccessfully) return fallback;
            }
        } catch (Throwable cacheFailure) {
            Log.e(TAG, "Unable to persist fallback crash report: "
                    + VoidCrashReportText.summarize(cacheFailure));
        }
        return primary;
    }

    private static CrashReport writeCrashReport(File crashRoot, Throwable throwable) {
        File crashFile = new File(crashRoot, "latestcrash.txt");
        File lockFile = new File(crashRoot, ".latestcrash.lock");
        try {
            VoidFiles.ensureParentDirectory(crashFile);
            try (RandomAccessFile lockHandle = new RandomAccessFile(lockFile, "rw");
                 FileLock ignored = acquireCrashReportLock(lockHandle.getChannel())) {
                AtomicFile atomicFile = new AtomicFile(crashFile);
                FileOutputStream stream = null;
                boolean committed = false;
                try {
                    stream = atomicFile.startWrite();
                    BufferedWriter output = new BufferedWriter(
                            new OutputStreamWriter(stream, StandardCharsets.UTF_8));
                    output.append(VoidAppInfo.APP_NAME).append(" crash report\n");
                    SimpleDateFormat dateFormat = new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss z", Locale.US);
                    output.append(" - Time: ").append(dateFormat.format(new Date())).append("\n");
                    output.append(" - Device: ").append(Build.PRODUCT).append(" ")
                            .append(Build.MODEL).append("\n");
                    output.append(" - Android version: ").append(Build.VERSION.RELEASE).append("\n");
                    output.append(" - Launcher version: ").append(VoidBuildInfo.VERSION_NAME).append("\n");
                    output.append(" - Build type: ").append(VoidBuildInfo.BUILD_TYPE).append("\n");
                    output.append(" - Crash stack trace:\n");
                    output.append(VoidErrorFormatter.stackTraceToString(
                            throwable, MAX_STACK_TRACE_CHARS));
                    output.flush();
                    stream.getFD().sync();
                    atomicFile.finishWrite(stream);
                    committed = true;
                    return new CrashReport(crashFile, true);
                } finally {
                    if (!committed && stream != null) {
                        atomicFile.failWrite(stream);
                    }
                }
            }
        } catch (Throwable saveFailure) {
            Log.e(TAG, "Unable to persist crash report: "
                    + VoidCrashReportText.summarize(saveFailure));
            return new CrashReport(crashFile, false);
        }
    }

    private static FileLock acquireCrashReportLock(FileChannel channel) throws java.io.IOException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        do {
            try {
                FileLock lock = channel.tryLock();
                if (lock != null) return lock;
            } catch (OverlappingFileLockException ignored) {
                // Another writer in this process owns the lock; wait only within the deadline.
            }
            if (Thread.currentThread().isInterrupted()) {
                throw new java.io.IOException("Interrupted while waiting for crash-report lock");
            }
            try {
                Thread.sleep(25L);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new java.io.IOException("Interrupted while waiting for crash-report lock", exception);
            }
        } while (System.nanoTime() < deadline);
        throw new java.io.IOException("Timed out waiting for crash-report lock");
    }

    public static final class CrashReport {
        public final File file;
        public final boolean savedSuccessfully;

        private CrashReport(File file, boolean savedSuccessfully) {
            this.file = file;
            this.savedSuccessfully = savedSuccessfully;
        }
    }
}
