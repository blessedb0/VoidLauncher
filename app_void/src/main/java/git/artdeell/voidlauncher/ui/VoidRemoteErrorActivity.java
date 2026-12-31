package git.artdeell.voidlauncher.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.errors.VoidCrashReportText;
import git.artdeell.voidlauncher.util.VoidErrorFormatter;

import java.io.Serializable;

/** Displays a bounded background error report opened from its notification. */
public class VoidRemoteErrorActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String message = getIntent().getStringExtra("void.remote.error.message");
        String stackTrace = getIntent().getStringExtra("void.remote.error.stack");
        int titleResource = getIntent().getIntExtra(
                "void.remote.error.title", R.string.mc_download_failed);

        // Keep compatibility with notifications created by older launcher builds.
        if (message == null || stackTrace == null) {
            try {
                Serializable legacy = getIntent().getSerializableExtra("void.remote.error");
                if (legacy instanceof Throwable) {
                    Throwable throwable = (Throwable) legacy;
                    message = VoidCrashReportText.summarize(throwable);
                    stackTrace = VoidErrorFormatter.stackTraceToString(throwable, 64 * 1024);
                }
            } catch (RuntimeException ignored) {
                // A malformed legacy notification must not crash the lightweight error process.
            }
        }

        if (message == null || stackTrace == null) {
            finish();
            return;
        }
        message = VoidCrashReportText.limitSummary(message);
        final int maxStackChars = 64 * 1024;
        if (stackTrace.length() > maxStackChars) {
            stackTrace = stackTrace.substring(0, maxStackChars) + "\n[Error report truncated]";
        }
        final String reportText = stackTrace;

        // PendingIntent extras are an IPC boundary; never let an invalid resource ID
        // crash the isolated error process while it is trying to display a report.
        try {
            if (!"string".equals(getResources().getResourceTypeName(titleResource))) {
                titleResource = R.string.mc_download_failed;
            }
        } catch (android.content.res.Resources.NotFoundException ignored) {
            titleResource = R.string.mc_download_failed;
        }

        new AlertDialog.Builder(this)
                .setTitle(titleResource)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> finish())
                .setNeutralButton(android.R.string.copy, (dialog, which) -> {
                    ClipboardManager manager = (ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (manager != null) {
                        manager.setPrimaryClip(ClipData.newPlainText("error", reportText));
                    }
                    finish();
                })
                .setCancelable(true)
                .show();
    }
}
