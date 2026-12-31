package git.artdeell.voidlauncher.storage;

import java.io.File;
import java.io.IOException;

/** Canonical-path and display-name rules for the exported game-storage document provider. */
public final class VoidDocumentPathPolicy {
    private VoidDocumentPathPolicy() {
    }

    public static boolean isWithinRoot(File root, File candidate) throws IOException {
        if (root == null || candidate == null) return false;
        String rootPath = root.getCanonicalPath();
        String candidatePath = candidate.getCanonicalPath();
        return candidatePath.equals(rootPath)
                || candidatePath.startsWith(rootPath + File.separator);
    }

    public static boolean isDirectChild(File parent, File child) throws IOException {
        if (parent == null || child == null) return false;
        String parentPath = parent.getCanonicalPath();
        String childPath = child.getCanonicalPath();
        return childPath.startsWith(parentPath + File.separator);
    }

    public static boolean isSymbolicLink(File file) {
        if (file == null) return false;
        try {
            return !file.getCanonicalFile().equals(file.getAbsoluteFile());
        } catch (IOException | SecurityException exception) {
            return true;
        }
    }

    public static boolean isValidDisplayName(String name) {
        return name != null && !name.isEmpty()
                && !".".equals(name) && !"..".equals(name)
                && name.indexOf('/') < 0 && name.indexOf('\\') < 0
                && name.indexOf('\0') < 0;
    }
}
