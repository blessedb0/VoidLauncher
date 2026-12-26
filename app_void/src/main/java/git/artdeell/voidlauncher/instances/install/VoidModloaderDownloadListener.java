package git.artdeell.voidlauncher.instances.install;

import java.io.File;

/** VOID-owned completion contract for modloader downloads and installations. */
public interface VoidModloaderDownloadListener {
    void onDownloadFinished(File downloadedFile);
    void onDataNotAvailable();
    void onDownloadError(Exception exception);
}
