package git.artdeell.voidlauncher.io;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

/** VOID-owned display-name resolution for content-provider URIs. */
public final class VoidContentUriFiles {
    private VoidContentUriFiles() {
    }

    public static String getFileName(Context context, Uri uri) {
        if (uri == null) return null;
        if (context == null) return uri.getLastPathSegment();
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor == null || !cursor.moveToFirst()) return uri.getLastPathSegment();
            int nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (nameColumn < 0) return uri.getLastPathSegment();
            String displayName = cursor.getString(nameColumn);
            return displayName == null ? uri.getLastPathSegment() : displayName;
        } catch (Exception exception) {
            // Some document providers fail while querying metadata; preserve a usable URI fallback.
            return uri.getLastPathSegment();
        }
    }
}
