package git.artdeell.voidlauncher.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.annotation.Keep;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.diagnostics.VoidLogSharing;
import git.artdeell.voidlauncher.concurrent.VoidMainThread;
import git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity;

import java.util.concurrent.CountDownLatch;

/** VOID-owned presentation and dispatch for Minecraft process exit results. */
@Keep
public class VoidExitActivity extends AppCompatActivity {
    @SuppressLint("StringFormatInvalid")
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int code = -1;
        boolean isSignal = false;
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            code = extras.getInt("code", -1);
            isSignal = extras.getBoolean("isSignal", false);
        }

        String message = isSignal
                ? getString(R.string.mcn_abort_title)
                : getString(R.string.mcn_exit_title, code);

        new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton(R.string.main_share_logs, (dialog, which) -> VoidLogSharing.shareLatestLog(this))
                .setOnDismissListener(dialog -> finish())
                .show();
    }

    /** Kept as the single native-facing exit contract; the legacy class delegates here. */
    @Keep
    public static void showExitMessage(Context context, int code, boolean isSignal) {
        Log.i("VOID-EXIT", "Java JVM exit callback received: code=" + code + ", signal=" + isSignal);
        if (!isSignal && code == 0) {
            if (context != null) {
                Intent restart = new Intent(context, VoidLauncherActivity.class);
                restart.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                context.startActivity(restart);
                Log.i("VOID-EXIT", "Launcher restart Activity request submitted after normal JVM exit");
            }
            System.exit(0);
            return;
        }

        if (context == null) {
            Log.e("VoidExitActivity", "Cannot display Minecraft exit information without a Context");
            System.exit(0);
            return;
        }

        Log.w("VOID-EXIT", "Scheduling Minecraft exit dialog: code=" + code + ", signal=" + isSignal);
        CountDownLatch launched = new CountDownLatch(1);
        Runnable launchDialog = () -> {
            try {
                Intent intent = new Intent(context, VoidExitActivity.class);
                intent.putExtra("code", code);
                intent.putExtra("isSignal", isSignal);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } finally {
                launched.countDown();
            }
        };

        if (Looper.myLooper() == Looper.getMainLooper()) {
            launchDialog.run();
        } else {
            VoidMainThread.post(launchDialog);
            boolean interrupted = false;
            while (true) {
                try {
                    launched.await();
                    break;
                } catch (InterruptedException exception) {
                    interrupted = true;
                }
            }
            if (interrupted) Thread.currentThread().interrupt();
        }
        System.exit(0);
    }
}
