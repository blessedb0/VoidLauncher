package git.artdeell.voidlauncher.net.download;


import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.io.VoidFiles;
import git.artdeell.voidlauncher.net.VoidFileIntegrity;
import git.artdeell.voidlauncher.net.VoidHttpDownloader;
import git.artdeell.voidlauncher.net.VoidVerificationException;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.progress.VoidDownloadFeedback;
import git.artdeell.voidlauncher.progress.VoidProgressManager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** VOID-owned concurrent file download and integrity-verification engine. */
public abstract class VoidDownloader {
    private static final int DOWNLOAD_THREADS = 6;
    private static final int METADATA_THREADS = 4;
    private static final int DOWNLOAD_BUFFER_SIZE = 64 * 1024;
    private static final int MAX_VERIFICATION_ATTEMPTS = 5;
    private static final double ONE_MEGABYTE = 1024d * 1024d;

    private final String progressKey;
    private final AtomicLong downloadedBytes = new AtomicLong();
    private final AtomicLong transferredBytes = new AtomicLong();
    private final AtomicInteger completedFiles = new AtomicInteger();
    private volatile long totalSize;
    private volatile int totalFiles;
    private volatile boolean sizeProgress;
    private final long startTimeNanos = System.nanoTime();

    protected VoidDownloader(String progressKey) {
        this.progressKey = progressKey;
    }

    protected final void runDownloads(List<? extends VoidTaskMetadata> tasks)
            throws IOException, InterruptedException {
        if (tasks == null || tasks.isEmpty()) return;
        totalFiles = tasks.size();
        downloadedBytes.set(0L);
        transferredBytes.set(0L);
        completedFiles.set(0);

        completeMetadata(tasks);
        totalSize = 0L;
        sizeProgress = true;
        for (VoidTaskMetadata task : tasks) {
            if (task.size <= 0L) {
                sizeProgress = false;
            } else {
                totalSize += task.size;
            }
        }
        if (totalSize <= 0L) sizeProgress = false;

        VoidProgressManager.submitProgress(
                progressKey, 0, R.string.newerdl_downloading_files_count, 0, totalFiles, getSpeed());

        ExecutorService executor = Executors.newFixedThreadPool(DOWNLOAD_THREADS);
        ExecutorCompletionService<Void> completion = new ExecutorCompletionService<>(executor);
        List<Future<Void>> futures = new ArrayList<>(tasks.size());
        try {
            for (VoidTaskMetadata task : tasks) {
                futures.add(completion.submit(() -> {
                    downloadTask(task);
                    int done = completedFiles.incrementAndGet();
                    reportProgress(done);
                    return null;
                }));
            }

            for (int i = 0; i < tasks.size(); i++) {
                try {
                    completion.take().get();
                } catch (ExecutionException exception) {
                    cancelAll(futures);
                    Throwable cause = exception.getCause();
                    if (cause instanceof IOException) throw (IOException) cause;
                    throw new IOException("Minecraft file download failed", cause);
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private void completeMetadata(List<? extends VoidTaskMetadata> tasks)
            throws IOException, InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(METADATA_THREADS);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (VoidTaskMetadata task : tasks) {
                if (needsMetadata(task)) {
                    futures.add(executor.submit(() -> {
                        acquireMetadata(task);
                        return null;
                    }));
                }
            }
            executor.shutdown();
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    if (cause instanceof IOException) throw (IOException) cause;
                    throw new IOException("Unable to resolve Minecraft download metadata", cause);
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean needsMetadata(VoidTaskMetadata task) {
        if (task instanceof VoidAcquireableTaskMetadata) return true;
        if (task.url == null) return false;
        if (task.size <= 0L) return true;
        if (task.sha1Hash == null && VoidLauncherPreferences.PREF_VERIFY_FILES
                && task.mirrorType == VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES) {
            File file = task.path;
            return !(VoidLauncherPreferences.PREF_RAPID_START && file != null
                    && file.isFile() && file.length() == task.size);
        }
        return false;
    }

    private void acquireMetadata(VoidTaskMetadata task) throws IOException {
        if (task instanceof VoidAcquireableTaskMetadata) {
            ((VoidAcquireableTaskMetadata) task).acquireMetadata();
        }
        if (task.url == null) return;

        String metadataUrl = VoidDownloadSource.getMirrorMapping(
                task.mirrorType, task.url.toString());
        if (task.size <= 0L) {
            task.size = VoidHttpDownloader.getContentLength(metadataUrl);
        }
        if (task.sha1Hash == null && VoidLauncherPreferences.PREF_VERIFY_FILES
                && task.mirrorType == VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES) {
            File file = task.path;
            boolean rapidStartCanSkip = VoidLauncherPreferences.PREF_RAPID_START
                    && file != null && file.isFile() && task.size > 0L
                    && file.length() == task.size;
            if (!rapidStartCanSkip) {
                try {
                    String checksum = VoidHttpDownloader.downloadString(metadataUrl + ".sha1").trim();
                    if (!checksum.isEmpty()) task.sha1Hash = checksum.split("\\s+")[0];
                } catch (IOException ignored) {
                    // A missing checksum does not prevent a successful HTTP download.
                }
            }
        }
    }

    private void downloadTask(VoidTaskMetadata task) throws IOException {
        File output = task.path;
        if (output == null) throw new IOException("Download destination is missing");
        if (isExistingFileValid(task)) {
            downloadedBytes.addAndGet(output.length());
            return;
        }
        if (task.url == null) {
            throw new VoidVerificationException("No download URL is available for " + output);
        }

        VoidFiles.ensureParentDirectory(output);
        String downloadUrl = VoidDownloadSource.getMirrorMapping(
                task.mirrorType, task.url.toString());

        byte[] transferBuffer = new byte[DOWNLOAD_BUFFER_SIZE];
        for (int attempt = 0; attempt < MAX_VERIFICATION_ATTEMPTS; attempt++) {
            AtomicLong attemptBytes = new AtomicLong();
            try {
                VoidHttpDownloader.downloadFileMonitored(
                        downloadUrl,
                        output,
                        transferBuffer,
                        (currentBytes, maximumBytes) -> {
                            long delta = currentBytes - attemptBytes.getAndSet(currentBytes);
                            if (delta > 0L) {
                                downloadedBytes.addAndGet(delta);
                                transferredBytes.addAndGet(delta);
                                reportProgress(completedFiles.get());
                            }
                        }
                );
            } catch (IOException exception) {
                downloadedBytes.addAndGet(-attemptBytes.get());
                transferredBytes.addAndGet(-attemptBytes.get());
                throw exception;
            }

            boolean sizeMatches = task.size <= 0L || output.length() == task.size;
            boolean hashMatches;
            try {
                hashMatches = task.sha1Hash == null
                        || VoidFileIntegrity.matchesSha1(output, task.sha1Hash);
            } catch (IOException exception) {
                downloadedBytes.addAndGet(-attemptBytes.get());
                transferredBytes.addAndGet(-attemptBytes.get());
                throw exception;
            }
            if (sizeMatches && hashMatches) return;

            downloadedBytes.addAndGet(-attemptBytes.get());
            transferredBytes.addAndGet(-attemptBytes.get());
            if (attempt == MAX_VERIFICATION_ATTEMPTS - 1) {
                throw new VoidVerificationException(
                        "Downloaded file failed integrity verification: " + output);
            }
        }
    }

    private boolean isExistingFileValid(VoidTaskMetadata task) throws IOException {
        File file = task.path;
        if (file == null || !file.isFile()) return false;
        if (!VoidLauncherPreferences.PREF_VERIFY_FILES) return true;
        if (task.size > 0L && file.length() != task.size) return false;
        if (VoidLauncherPreferences.PREF_RAPID_START && task.size > 0L) return true;
        return task.sha1Hash == null || VoidFileIntegrity.matchesSha1(file, task.sha1Hash);
    }

    private void reportProgress(int completed) {
        double speed = getSpeed();
        if (sizeProgress) {
            double downloadedMegabytes = downloadedBytes.get() / ONE_MEGABYTE;
            double totalMegabytes = totalSize / ONE_MEGABYTE;
            int progress = totalMegabytes <= 0d ? 0
                    : (int) Math.min(100d, downloadedMegabytes / totalMegabytes * 100d);
            VoidProgressManager.submitProgress(
                    progressKey,
                    progress,
                    R.string.newerdl_downloading_files_size,
                    downloadedMegabytes,
                    totalMegabytes,
                    speed
            );
        } else {
            int progress = totalFiles == 0 ? 100 : (int) (completed * 100f / totalFiles);
            VoidProgressManager.submitProgress(
                    progressKey,
                    progress,
                    R.string.newerdl_downloading_files_count,
                    completed,
                    totalFiles,
                    speed
            );
        }
    }

    private double getSpeed() {
        double elapsedSeconds = (System.nanoTime() - startTimeNanos) / 1_000_000_000d;
        if (elapsedSeconds <= 0d) return 0d;
        return transferredBytes.get() / ONE_MEGABYTE / elapsedSeconds;
    }

    private static void cancelAll(List<Future<Void>> futures) {
        for (Future<Void> future : futures) future.cancel(true);
    }
}
