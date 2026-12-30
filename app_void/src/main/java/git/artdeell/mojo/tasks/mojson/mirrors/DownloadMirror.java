package git.artdeell.mojo.tasks.mojson.mirrors;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;

/** @deprecated Use the VOID-owned download source policy. */
@Deprecated
public final class DownloadMirror {
    public static final int DOWNLOAD_CLASS_NONE =
            git.artdeell.voidlauncher.net.download.VoidDownloadSource.DOWNLOAD_CLASS_NONE;
    public static final int DOWNLOAD_CLASS_LIBRARIES =
            git.artdeell.voidlauncher.net.download.VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES;
    public static final int DOWNLOAD_CLASS_METADATA =
            git.artdeell.voidlauncher.net.download.VoidDownloadSource.DOWNLOAD_CLASS_METADATA;
    public static final int DOWNLOAD_CLASS_ASSETS =
            git.artdeell.voidlauncher.net.download.VoidDownloadSource.DOWNLOAD_CLASS_ASSETS;

    private DownloadMirror() {
    }

    public static void downloadFileMirrored(int downloadClass, String urlInput,
                                            File outputFile) throws IOException {
        String mappedUrl = getMirrorMapping(downloadClass, urlInput);
        git.artdeell.voidlauncher.net.VoidHttpDownloader.downloadFile(mappedUrl, outputFile);
    }

    public static boolean isMirrored() {
        return git.artdeell.voidlauncher.net.download.VoidDownloadSource.isMirrored();
    }

    public static String getMirrorMapping(int downloadClass, String mojangUrl)
            throws MalformedURLException {
        return git.artdeell.voidlauncher.net.download.VoidDownloadSource
                .getMirrorMapping(downloadClass, mojangUrl);
    }
}
