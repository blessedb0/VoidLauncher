package git.artdeell.voidlauncher.io;

import java.io.File;
import java.io.IOException;

/** VOID-owned filesystem path and directory utilities. */
public final class VoidFiles {
    private VoidFiles() {
    }

    public static boolean exists(String filePath) {
        return new File(filePath).exists();
    }

    /** Returns a clean basename for filesystem paths and URL-like strings. */
    public static String getFileName(String pathOrUrl) {
        int queryIndex = pathOrUrl.indexOf('?');
        int fragmentIndex = pathOrUrl.indexOf('#');
        int end = pathOrUrl.length();
        if (queryIndex >= 0) end = Math.min(end, queryIndex);
        if (fragmentIndex >= 0) end = Math.min(end, fragmentIndex);
        String path = pathOrUrl.substring(0, end);
        int separator = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\\\'));
        return path.substring(separator + 1);
    }

    public static String removeExtension(String pathOrUrl) {
        int lastDotIndex = pathOrUrl.lastIndexOf('.');
        if (lastDotIndex == -1) return pathOrUrl;
        return pathOrUrl.substring(0, lastDotIndex);
    }

    public static boolean ensureDirectorySilently(File targetDirectory) {
        if (targetDirectory.isFile()) return false;
        if (targetDirectory.exists()) return targetDirectory.canWrite();
        return targetDirectory.mkdirs();
    }

    public static boolean ensureParentDirectorySilently(File targetFile) {
        File parent = targetFile.getParentFile();
        if (parent == null) return false;
        return ensureDirectorySilently(parent);
    }

    public static void ensureDirectory(File targetDirectory) throws IOException {
        if (targetDirectory.isFile()) throw new IOException("Target directory is a file");
        if (targetDirectory.exists()) {
            if (!targetDirectory.canWrite()) throw new IOException("Target directory is not writable");
        } else if (!targetDirectory.mkdirs() && !targetDirectory.isDirectory()) {
            throw new IOException("Unable to create target directory");
        }
    }

    public static void ensureParentDirectory(File targetFile) throws IOException {
        File parent = targetFile.getParentFile();
        if (parent == null) throw new IOException("targetFile does not have a parent");
        ensureDirectory(parent);
    }

    public static String escapeFileName(String name) {
        return name.trim().replaceAll("[\\\\/:*?\"<>| \\t\\n!]", "_");
    }
}
