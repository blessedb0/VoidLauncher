package git.artdeell.voidlauncher.instances.model;

import git.artdeell.voidlauncher.instances.ui.VoidInstanceIconProvider;

import java.io.File;

/** VOID-owned base model for the persisted and displayed Minecraft instance. */
public class VoidDisplayInstance {
    protected transient File mInstanceRoot;
    public String name;
    public String versionId;
    public String icon;

    public void attachStorageRoot(File instanceRoot) {
        if (instanceRoot == null) throw new IllegalArgumentException("instanceRoot == null");
        this.mInstanceRoot = instanceRoot;
    }

    public File getStorageRoot() {
        return mInstanceRoot;
    }

    public void sanitize() {
        if (!VoidInstanceIconProvider.hasStaticIcon(icon)) {
            icon = VoidInstanceIconProvider.FALLBACK_ICON_NAME;
        }
    }

    public VoidDisplayInstance() {
    }

    protected File getInstanceIconLocation() {
        if (mInstanceRoot == null) throw new IllegalStateException("Instance storage is not attached");
        return new File(mInstanceRoot, "icon.webp");
    }
}
