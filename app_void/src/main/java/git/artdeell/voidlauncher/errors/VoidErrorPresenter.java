package git.artdeell.voidlauncher.errors;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.Context;

import androidx.appcompat.app.AlertDialog;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;
import git.artdeell.voidlauncher.ui.VoidRemoteErrorActivity;
import git.artdeell.voidlauncher.util.VoidErrorFormatter;
import git.artdeell.voidlauncher.errors.VoidCrashReportText;

/** VOID-owned foreground dialog/background notification error presentation. */
public final class VoidErrorPresenter {
    private VoidErrorPresenter() {
    }

    public static void showDownloadError(Context context, Throwable throwable) {
        if (context == null) throw new IllegalArgumentException("context == null");
        VoidContextExecutor.execute(new ErrorTask(throwable));
    }

    private static final class ErrorTask implements VoidContextExecutorTask {
        private final Throwable throwable;

        private ErrorTask(Throwable throwable) {
            this.throwable = throwable;
        }

        @Override
        public void executeWithActivity(Activity activity) {
            if (throwable instanceof VoidContextExecutorTask) {
                ((VoidContextExecutorTask) throwable).executeWithActivity(activity);
                return;
            }
            String stackTrace = throwable == null
                    ? VoidCrashReportText.summarize(null)
                    : VoidErrorFormatter.stackTraceToString(throwable);
            String message = VoidCrashReportText.summarize(throwable);
            new AlertDialog.Builder(activity)
                    .setTitle(R.string.mc_download_failed)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> { })
                    .setNeutralButton(android.R.string.copy, (dialog, which) -> {
                        ClipboardManager manager = (ClipboardManager)
                                activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (manager != null) {
                            manager.setPrimaryClip(ClipData.newPlainText("error", stackTrace));
                        }
                    })
                    .show();
        }

        @Override
        public void executeWithApplication(Context context) {
            Intent intent = new Intent(context, VoidRemoteErrorActivity.class);
            String stackTrace = throwable == null
                    ? VoidCrashReportText.summarize(null)
                    : VoidErrorFormatter.stackTraceToString(throwable);
            final int maxStackChars = 64 * 1024;
            if (stackTrace.length() > maxStackChars) {
                stackTrace = stackTrace.substring(0, maxStackChars) + "\n[Error report truncated]";
            }
            intent.putExtra("void.remote.error.message", VoidCrashReportText.summarize(throwable));
            intent.putExtra("void.remote.error.stack", stackTrace);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            VoidNotificationManager.sendBasicNotification(
                    context,
                    R.string.notif_error_occured,
                    R.string.notif_error_occured_desc,
                    intent,
                    VoidNotificationManager.PENDINGINTENT_CODE_SHOW_ERROR,
                    VoidNotificationManager.NOTIFICATION_ID_SHOW_ERROR
            );
        }
    }
}
