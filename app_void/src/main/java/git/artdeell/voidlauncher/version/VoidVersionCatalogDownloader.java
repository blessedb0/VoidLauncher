package git.artdeell.voidlauncher.version;

import android.util.Log;

import androidx.annotation.Nullable;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.errors.VoidErrorPresenter;
import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.json.VoidJson;
import git.artdeell.voidlauncher.net.VoidHttpDownloader;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.File;
import java.io.IOException;

/** VOID-owned cached downloader for the Minecraft version manifest. */
public final class VoidVersionCatalogDownloader {
    private static final String TAG = "VoidVersionCatalog";
    private static final int MAX_RETRIES = 5;
    private static final long CACHE_MAX_AGE_MS = 86400000L;
    private static final int MAX_MANIFEST_BYTES = 8 * 1024 * 1024;

    public void getVersionList(@Nullable VersionDoneListener listener) {
        VoidApplication.sExecutorService.execute(() -> getVersionListAsync(listener, 0));
    }

    private void getVersionListAsync(VersionDoneListener listener, int retries) {
        try {
            JVersionList versionList = downloadCachedManifest();
            if (listener != null) listener.onVersionDone(versionList);
        } catch (IOException | ManifestParseException exception) {
            if (retries < MAX_RETRIES && !Thread.currentThread().isInterrupted()) {
                getVersionListAsync(listener, retries + 1);
                return;
            }
            if (listener != null) listener.onVersionDone(null);
            VoidErrorPresenter.showDownloadError(VoidApplication.getInstance(), exception);
        }
    }

    private JVersionList downloadCachedManifest() throws IOException, ManifestParseException {
        File cacheFile = new File(
                new File(VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()),
                        "string_cache"),
                "version_list"
        );

        if (cacheFile.isFile() && cacheFile.canRead()
                && System.currentTimeMillis() < cacheFile.lastModified() + CACHE_MAX_AGE_MS) {
            try {
                return parseManifest(VoidFileIO.read(cacheFile));
            } catch (IOException | ManifestParseException exception) {
                Log.i(TAG, "Cached version manifest is unreadable or invalid; downloading a fresh copy", exception);
            }
        }

        String repository = VoidLauncherPreferences.PREF_VERSION_REPOS;
        if (repository == null || repository.trim().isEmpty()) {
            throw new IOException("Minecraft version manifest URL is not configured");
        }
        String json = repository.regionMatches(true, 0, "https://", 0, 8)
                ? VoidHttpDownloader.downloadHttpsString(repository, MAX_MANIFEST_BYTES)
                : VoidHttpDownloader.downloadString(repository);
        JVersionList parsed = parseManifest(json);

        try {
            VoidFileIO.write(cacheFile, json);
        } catch (IOException exception) {
            Log.i(TAG, "Unable to cache the downloaded version manifest", exception);
        }
        return parsed;
    }

    private static JVersionList parseManifest(String json) throws ManifestParseException {
        try {
            JVersionList manifest = VoidJson.GSON.fromJson(json, JVersionList.class);
            if (manifest == null || manifest.versions == null || manifest.latest == null) {
                throw new IllegalStateException("Version manifest is missing required fields");
            }
            return manifest;
        } catch (Exception exception) {
            throw new ManifestParseException(exception);
        }
    }

    public interface VersionDoneListener {
        void onVersionDone(JVersionList versions);
    }

    public static final class ManifestParseException extends Exception {
        private ManifestParseException(Throwable cause) {
            super(cause);
        }
    }
}
