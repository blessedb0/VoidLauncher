package git.artdeell.voidlauncher.io;

import android.content.res.AssetManager;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/** VOID-owned asset extraction using the shared file I/O implementation. */
public final class VoidAssetFiles {
    private VoidAssetFiles() {
    }

    public static void copy(AssetManager assets, String assetName, File destination,
                            boolean overwrite) throws IOException {
        if (assets == null) throw new IllegalArgumentException("assets == null");
        if (assetName == null) throw new IllegalArgumentException("assetName == null");
        if (destination == null) throw new IllegalArgumentException("destination == null");
        if (!overwrite && destination.exists()) return;

        try (InputStream input = assets.open(assetName)) {
            VoidFileIO.write(input, destination);
        }
    }
}
