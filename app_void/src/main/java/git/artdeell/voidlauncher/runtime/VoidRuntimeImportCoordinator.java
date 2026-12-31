package git.artdeell.voidlauncher.runtime;

import android.content.Context;
import android.net.Uri;

import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.errors.VoidErrorPresenter;
import git.artdeell.voidlauncher.io.VoidContentUriFiles;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.IOException;
import java.io.InputStream;

/** VOID-owned asynchronous import flow for user-selected Java runtime archives. */
public final class VoidRuntimeImportCoordinator {
    private VoidRuntimeImportCoordinator() {
    }

    public static void importFromUri(Context context, Uri uri) {
        if (context == null) throw new IllegalArgumentException("context == null");
        if (uri == null) throw new IllegalArgumentException("uri == null");
        Context applicationContext = context.getApplicationContext();
        Context safeContext = applicationContext == null ? context : applicationContext;

        VoidApplication.sExecutorService.execute(() -> {
            try {
                String name = VoidContentUriFiles.getFileName(safeContext, uri);
                if (name == null || name.trim().isEmpty()) {
                    throw new IOException("Selected runtime archive has no file name");
                }
                InputStream input = safeContext.getContentResolver().openInputStream(uri);
                if (input == null) throw new IOException("Unable to open selected runtime archive");
                VoidRuntimeManager.installRuntimeNamed(
                        VoidRuntimePaths.getRuntimeRoot(safeContext),
                        VoidRuntimePaths.getNativeLibraryDirectory(safeContext).getAbsolutePath(),
                        input, name);
            } catch (Exception exception) {
                VoidErrorPresenter.showDownloadError(safeContext, exception);
            }
        });
    }
}
