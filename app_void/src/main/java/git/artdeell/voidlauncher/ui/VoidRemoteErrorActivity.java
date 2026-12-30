package git.artdeell.voidlauncher.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.util.VoidErrorFormatter;

/** Displays a background download error opened from its notification. */
public class VoidRemoteErrorActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Throwable throwable = (Throwable) getIntent().getSerializableExtra("void.remote.error");
        if (throwable == null) {
            finish();
            return;
        }
        String stackTrace = VoidErrorFormatter.stackTraceToString(throwable);
        String message = throwable.getMessage() == null ? stackTrace : throwable.getMessage();
        new AlertDialog.Builder(this)
                .setTitle(R.string.mc_download_failed)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> finish())
                .setNeutralButton(android.R.string.copy, (dialog, which) -> {
                    ClipboardManager manager = (ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (manager != null) {
                        manager.setPrimaryClip(ClipData.newPlainText("error", stackTrace));
                    }
                    finish();
                })
                .setCancelable(true)
                .show();
    }
}
