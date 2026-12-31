package git.artdeell.voidlauncher.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity;
import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.errors.VoidCrashReportText;

import java.io.File;

/** VOID-owned fatal error presentation and recovery actions. */
public class VoidFatalErrorActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            finish();
            return;
        }

        boolean reportSaved = extras.getBoolean("reportSaved", false);
        String savePath = extras.getString("savePath");
        String errorSummary = extras.getString("errorSummary", "The launcher encountered an unexpected error.");
        String stackTrace = reportSaved
                ? VoidCrashReportText.read(new File(savePath == null ? "" : savePath), errorSummary)
                : errorSummary;
        String errorHeader = reportSaved
                ? "Crash stack trace saved to " + savePath + "."
                : "The crash report could not be saved. Showing the available error summary.";

        new AlertDialog.Builder(this)
                .setTitle(R.string.error_fatal)
                .setMessage(errorHeader + "\n\n" + stackTrace)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> finish())
                .setNegativeButton(R.string.global_restart, (dialog, which) -> {
                    Intent restartIntent = new Intent(
                            VoidFatalErrorActivity.this, VoidLauncherActivity.class);
                    restartIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(restartIntent);
                    finish();
                })
                .setNeutralButton(android.R.string.copy, (dialog, which) -> {
                    ClipboardManager manager = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (manager != null) {
                        manager.setPrimaryClip(ClipData.newPlainText("error", stackTrace));
                    }
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    public static void showError(Context context, String savePath,
                                 boolean reportSaved, String errorSummary) {
        Intent intent = new Intent(context, VoidFatalErrorActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("savePath", savePath);
        intent.putExtra("reportSaved", reportSaved);
        intent.putExtra("errorSummary", errorSummary);
        context.startActivity(intent);
    }
}
