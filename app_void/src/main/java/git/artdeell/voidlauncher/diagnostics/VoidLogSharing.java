package git.artdeell.voidlauncher.diagnostics;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.widget.Toast;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.io.VoidMimeTypeResolver;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;

import java.io.File;

/** VOID-owned sharing flow for the current Minecraft launcher log. */
public final class VoidLogSharing {
    private VoidLogSharing() {
    }

    public static void shareLatestLog(Context context) {
        if (context == null) throw new IllegalArgumentException("context == null");
        File gameHome = VoidStoragePaths.getGameStorageRoot(context);
        if (gameHome == null) {
            Toast.makeText(context, "Game storage is unavailable.", Toast.LENGTH_LONG).show();
            return;
        }

        File logFile = new File(gameHome, "latestlog.txt");
        if (!logFile.isFile() || !logFile.canRead()) {
            Toast.makeText(context, "The latest game log is unavailable.", Toast.LENGTH_LONG).show();
            return;
        }

        String authority = context.getString(R.string.storageProviderAuthorities);
        Uri contentUri = DocumentsContract.buildDocumentUri(authority, logFile.getAbsolutePath());
        Intent sendIntent = new Intent(Intent.ACTION_SEND)
                .setType(VoidMimeTypeResolver.getMimeType(logFile))
                .putExtra(Intent.EXTRA_STREAM, contentUri);
        sendIntent.setClipData(
                ClipData.newUri(context.getContentResolver(), logFile.getName(), contentUri));
        sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);

        Intent chooser = Intent.createChooser(sendIntent, logFile.getName());
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(chooser);
        } catch (ActivityNotFoundException | SecurityException exception) {
            Toast.makeText(context, "No application can share the latest game log.", Toast.LENGTH_LONG).show();
        }
    }
}
