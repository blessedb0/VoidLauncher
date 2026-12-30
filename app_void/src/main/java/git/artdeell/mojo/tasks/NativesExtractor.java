package git.artdeell.mojo.tasks;

import git.artdeell.mojo.value.ExtractSettings;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.minecraft.VoidNativeLibraryExtractor;

import java.io.File;
import java.io.IOException;

/** @deprecated Use the VOID-owned native library extractor. */
@Deprecated
public class NativesExtractor {
    private final VoidNativeLibraryExtractor delegate;

    public NativesExtractor(File destinationDirectory) {
        delegate = new VoidNativeLibraryExtractor(
                VoidApplication.getInstance(), destinationDirectory);
    }

    public void extractFromAar(File source) throws IOException {
        delegate.extractFromAar(source);
    }

    public void extractMoJson(File source, ExtractSettings settings) throws IOException {
        delegate.extractMoJson(source, settings);
    }
}
