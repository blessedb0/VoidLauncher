package git.artdeell.mojo.downloader;

import git.artdeell.voidlauncher.net.download.VoidAcquireableTaskMetadata;

/** @deprecated Use the VOID-owned acquireable metadata contract. */
@Deprecated
public abstract class AcquireableTaskMetadata extends TaskMetadata
        implements VoidAcquireableTaskMetadata {
    public AcquireableTaskMetadata(int mirrorType) {
        super(null, null, mirrorType);
    }
}
