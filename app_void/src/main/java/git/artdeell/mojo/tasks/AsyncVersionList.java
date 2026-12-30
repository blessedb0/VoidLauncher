package git.artdeell.mojo.tasks;

import androidx.annotation.Nullable;

import git.artdeell.voidlauncher.version.VoidVersionCatalogDownloader;

/** @deprecated Use the VOID-owned version catalog downloader. */
@Deprecated
public class AsyncVersionList {
    public void getVersionList(@Nullable VersionDoneListener listener) {
        new VoidVersionCatalogDownloader().getVersionList(listener);
    }

    public interface VersionDoneListener extends VoidVersionCatalogDownloader.VersionDoneListener {
    }
}
