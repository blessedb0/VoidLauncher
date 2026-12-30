package git.artdeell.voidlauncher.net.download;

import java.io.IOException;

/** Metadata that must be resolved before the download can be scheduled. */
public interface VoidAcquireableTaskMetadata {
    void acquireMetadata() throws IOException;
}
