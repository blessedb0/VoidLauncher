package git.artdeell.mojo.utils;

import java.io.File;
import java.io.IOException;

/** @deprecated Use the VOID-owned filesystem utilities. */
@Deprecated
public final class FileUtils {
    public FileUtils() {
    }

    public static boolean exists(String filePath) {
        return git.artdeell.voidlauncher.io.VoidFiles.exists(filePath);
    }

    public static String getFileName(String pathOrUrl) {
        int lastSlashIndex = pathOrUrl.lastIndexOf('/');
        if (lastSlashIndex == -1) return pathOrUrl;
        return pathOrUrl.substring(lastSlashIndex);
    }

    public static String removeExtension(String pathOrUrl) {
        return git.artdeell.voidlauncher.io.VoidFiles.removeExtension(pathOrUrl);
    }

    public static boolean ensureDirectorySilently(File targetFile) {
        return git.artdeell.voidlauncher.io.VoidFiles.ensureDirectorySilently(targetFile);
    }

    public static boolean ensureParentDirectorySilently(File targetFile) {
        return git.artdeell.voidlauncher.io.VoidFiles.ensureParentDirectorySilently(targetFile);
    }

    public static void ensureDirectory(File targetFile) throws IOException {
        git.artdeell.voidlauncher.io.VoidFiles.ensureDirectory(targetFile);
    }

    public static void ensureParentDirectory(File targetFile) throws IOException {
        git.artdeell.voidlauncher.io.VoidFiles.ensureParentDirectory(targetFile);
    }

    public static String escapeFileName(String name) {
        return git.artdeell.voidlauncher.io.VoidFiles.escapeFileName(name);
    }
}
