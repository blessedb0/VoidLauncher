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
import git.artdeell.voidlauncher.util.VoidErrorFormatter;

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

        boolean storageAllowed = extras.getBoolean("storageAllow", false);
        Throwable throwable = (Throwable) extras.getSerializable("throwable");
        String stackTrace = throwable != null
                ? VoidErrorFormatter.stackTraceToString(throwable) : "<null>";
        String savePath = extras.getString("savePath");
        String errorHeader = storageAllowed
                ? "Crash stack trace saved to " + savePath + "."
                : "Storage permission is required to save crash stack trace!";

        new AlertDialog.Builder(this)
                .setTitle(R.string.error_fatal)
                .setMessage(errorHeader + "\n\n" + stackTrace)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> finish())
                .setNegativeButton(R.string.global_restart,
                        (dialog, which) -> startActivity(new Intent(
                                VoidFatalErrorActivity.this, VoidLauncherActivity.class)))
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
                                 boolean storageAllowed, Throwable throwable) {
        Intent intent = new Intent(context, VoidFatalErrorActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("throwable", throwable);
        intent.putExtra("savePath", savePath);
        intent.putExtra("storageAllow", storageAllowed);
        context.startActivity(intent);
    }
}
