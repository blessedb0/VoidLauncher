package git.artdeell.voidlauncher.io;

import android.provider.DocumentsContract;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLConnection;

/** VOID-owned MIME type detection for local files and document-provider paths. */
public final class VoidMimeTypeResolver {
    private VoidMimeTypeResolver() {
    }

    public static String getMimeType(File file) {
        if (file == null) return "*/*";
        if (file.isDirectory()) return DocumentsContract.Document.MIME_TYPE_DIR;
        String mimeType = null;
        try (FileInputStream input = new FileInputStream(file);
             BufferedInputStream buffered = new BufferedInputStream(input)) {
            mimeType = URLConnection.guessContentTypeFromStream(buffered);
        } catch (IOException exception) {
            Log.w("VoidMimeTypeResolver", "Unable to determine MIME type from file contents", exception);
        }
        return mimeType != null ? mimeType : guessFromName(file.getName());
    }

    public static String guessFromName(String fileName) {
        String mimeType = fileName == null ? null : URLConnection.guessContentTypeFromName(fileName);
        return mimeType == null ? "*/*" : mimeType;
    }
}
