package git.artdeell.voidlauncher.net.download;

import java.io.File;
import java.net.URL;

/** VOID-owned description of a file required by the Minecraft runtime. */
public class VoidTaskMetadata {
    public File path;
    public URL url;
    public final int mirrorType;
    public long size;
    public String sha1Hash;

    public VoidTaskMetadata(File path, URL url, int mirrorType) {
        this.path = path;
        this.url = url;
        this.mirrorType = mirrorType;
        this.size = -1L;
    }

    public VoidTaskMetadata(File path, URL url, long size, String sha1Hash, int mirrorType) {
        this(path, url, mirrorType);
        this.sha1Hash = sha1Hash;
        this.size = size;
    }

    @Override
    public String toString() {
        return "VoidTaskMetadata{url=" + url + ", path=" + path
                + ", sha1=" + sha1Hash + ", size=" + size + "}";
    }
}
