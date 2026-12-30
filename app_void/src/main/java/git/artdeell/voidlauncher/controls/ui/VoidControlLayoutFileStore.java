package git.artdeell.voidlauncher.controls.ui;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** VOID-owned path and transactional persistence boundary for control layouts. */
public final class VoidControlLayoutFileStore {
    public interface LayoutWriter {
        void write(File temporaryFile) throws IOException;
    }

    private final File requestedDirectory;

    public VoidControlLayoutFileStore(File directory) {
        if (directory == null) throw new IllegalArgumentException("Directory is required");
        requestedDirectory = directory;
    }

    public File resolveLayoutFile(String requestedName) throws IOException {
        String safeName = VoidControlFileNamePolicy.sanitize(requestedName);
        if (!VoidControlFileNamePolicy.isValid(safeName)) {
            throw new IOException("Invalid control layout name");
        }
        if (!requestedDirectory.isDirectory()
                && !requestedDirectory.mkdirs() && !requestedDirectory.isDirectory()) {
            throw new IOException("Unable to create control-layout directory");
        }

        File canonicalDirectory = requestedDirectory.getCanonicalFile();
        File expected = new File(canonicalDirectory, safeName + ".json");
        File target = expected.getCanonicalFile();
        if (!expected.equals(target) || !canonicalDirectory.equals(target.getParentFile())) {
            throw new IOException("Control layout path escapes its storage directory");
        }
        if (target.exists() && !target.isFile()) {
            throw new IOException("Control layout destination is not a regular file");
        }
        return target;
    }

    public File saveAtomically(String requestedName, LayoutWriter writer) throws IOException {
        if (writer == null) throw new IllegalArgumentException("Layout writer is required");
        File target = resolveLayoutFile(requestedName);
        File directory = target.getParentFile();
        File temporary = File.createTempFile(".void-control-save-", ".tmp", directory);
        File backup = null;
        boolean targetMovedToBackup = false;
        try {
            writer.write(temporary);
            if (!temporary.isFile() || temporary.length() <= 0L) {
                throw new IOException("Control layout writer produced no data");
            }
            try (FileOutputStream sync = new FileOutputStream(temporary, true)) {
                sync.getFD().sync();
            }

            if (target.exists()) {
                backup = File.createTempFile(".void-control-backup-", ".tmp", directory);
                if (!backup.delete() || !target.renameTo(backup)) {
                    throw new IOException("Unable to preserve the previous control layout");
                }
                targetMovedToBackup = true;
            }

            if (!temporary.renameTo(target)) {
                if (targetMovedToBackup && backup != null && backup.renameTo(target)) {
                    targetMovedToBackup = false;
                }
                throw new IOException("Unable to publish the control layout");
            }

            targetMovedToBackup = false;
            if (backup != null && backup.exists()) backup.delete();
            return target;
        } finally {
            if (temporary.exists()) temporary.delete();
            if (backup != null && backup.exists()) {
                if (targetMovedToBackup && !target.exists()) backup.renameTo(target);
                else backup.delete();
            }
        }
    }
}
