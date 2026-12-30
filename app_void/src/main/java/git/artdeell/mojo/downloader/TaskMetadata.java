package git.artdeell.mojo.downloader;

import androidx.annotation.NonNull;

import git.artdeell.voidlauncher.net.download.VoidTaskMetadata;

import java.io.File;
import java.net.URL;

/** @deprecated Use the VOID-owned download metadata model. */
@Deprecated
public class TaskMetadata extends VoidTaskMetadata {
    public TaskMetadata(File path, URL url, int mirrorType) {
        super(path, url, mirrorType);
    }

    public TaskMetadata(File path, URL url, long size, String hash, int mirrorType) {
        super(path, url, size, hash, mirrorType);
    }

    @NonNull
    @Override
    public String toString() {
        return "TaskMetadata{\nurl=" + url + ";\npath=" + path
                + "\nhash=" + sha1Hash + ";\nsize=" + size + "\n}";
    }
}
