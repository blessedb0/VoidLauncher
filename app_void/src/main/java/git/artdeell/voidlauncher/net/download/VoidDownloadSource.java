package git.artdeell.voidlauncher.net.download;

import java.net.MalformedURLException;
import java.io.File;
import java.io.IOException;

import git.artdeell.voidlauncher.net.VoidHttpDownloader;

/** VOID-owned Minecraft repository and mirror URL policy. */
public final class VoidDownloadSource {
    public static final int DOWNLOAD_CLASS_NONE = -1;
    public static final int DOWNLOAD_CLASS_LIBRARIES = 0;
    public static final int DOWNLOAD_CLASS_METADATA = 1;
    public static final int DOWNLOAD_CLASS_ASSETS = 2;

    private static final String URL_PROTOCOL_TAIL = "://";
    private static final String[] BMCLAPI = {
            "https://bmclapi2.bangbang93.com/maven",
            "https://bmclapi2.bangbang93.com",
            "https://bmclapi2.bangbang93.com/assets"
    };

    private VoidDownloadSource() {
    }

    public static void downloadFileMirrored(int downloadClass, String originalUrl, File outputFile)
            throws IOException {
        String mappedUrl = getMirrorMapping(downloadClass, originalUrl);
        VoidHttpDownloader.downloadFile(mappedUrl, outputFile);
    }

    public static boolean isMirrored() {
        return !"default".equals(
                git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_DOWNLOAD_SOURCE);
    }

    public static String getMirrorMapping(int downloadClass, String originalUrl)
            throws MalformedURLException {
        if (downloadClass == DOWNLOAD_CLASS_NONE) return originalUrl;
        String source = git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_DOWNLOAD_SOURCE;
        String[] mirrorSettings = "bmclapi".equals(source) ? BMCLAPI : null;
        if (mirrorSettings == null) return originalUrl;

        int urlTail = getBaseUrlTail(originalUrl);
        String baseUrl = originalUrl.substring(0, urlTail);
        String path = originalUrl.substring(urlTail);
        switch (downloadClass) {
            case DOWNLOAD_CLASS_ASSETS:
            case DOWNLOAD_CLASS_METADATA:
                baseUrl = mirrorSettings[downloadClass];
                break;
            case DOWNLOAD_CLASS_LIBRARIES:
                if (baseUrl.endsWith("libraries.minecraft.net")) {
                    baseUrl = mirrorSettings[downloadClass];
                }
                break;
            default:
                break;
        }
        return baseUrl + path;
    }

    private static int getBaseUrlTail(String url) throws MalformedURLException {
        int protocolNameEnd = url.indexOf(URL_PROTOCOL_TAIL);
        if (protocolNameEnd == -1) {
            throw new MalformedURLException("No protocol, or non path-based URL");
        }
        protocolNameEnd += URL_PROTOCOL_TAIL.length();
        int hostnameEnd = url.indexOf('/', protocolNameEnd);
        if (protocolNameEnd >= url.length() || hostnameEnd == protocolNameEnd) {
            throw new MalformedURLException("No hostname");
        }
        return hostnameEnd == -1 ? url.length() : hostnameEnd;
    }
}
