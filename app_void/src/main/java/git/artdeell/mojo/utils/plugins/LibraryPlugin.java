package git.artdeell.mojo.utils.plugins;

import android.content.Context;

import git.artdeell.voidlauncher.plugins.VoidLibraryPlugin;

import java.io.File;

/** @deprecated Use the VOID-owned native plugin discovery API. */
@Deprecated
public class LibraryPlugin {
    public static final String ID_ANGLE_PLUGIN = VoidLibraryPlugin.ID_ANGLE_PLUGIN;
    public static final String ID_FFMPEG_PLUGIN = VoidLibraryPlugin.ID_FFMPEG_PLUGIN;
    public static final String ID_ZINK_PLUGIN = VoidLibraryPlugin.ID_ZINK_PLUGIN;
    public static final String ID_NATIVES_PLUGIN = VoidLibraryPlugin.ID_NATIVES_PLUGIN;
    public static final String ID_MESA_PLUGIN = VoidLibraryPlugin.ID_MESA_PLUGIN;

    private final VoidLibraryPlugin delegate;

    private LibraryPlugin(VoidLibraryPlugin delegate) {
        this.delegate = delegate;
    }

    public static LibraryPlugin discoverPlugin(Context context, String packageId) {
        VoidLibraryPlugin plugin = VoidLibraryPlugin.discover(context, packageId);
        return plugin == null ? null : new LibraryPlugin(plugin);
    }

    public String getId() {
        return delegate.getId();
    }

    public String getLibraryPath() {
        return delegate.getLibraryPath();
    }

    public String resolveAbsolutePath(String library) {
        return delegate.resolveAbsolutePath(library);
    }

    public File resolve(String library) {
        return delegate.resolve(library);
    }

    public boolean checkLibraries(String... libraries) {
        return delegate.checkLibraries(libraries);
    }
}
