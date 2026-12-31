package git.artdeell.mojo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import git.artdeell.voidlauncher.ui.VoidShowErrorActivity;
import git.artdeell.mojo.utils.lifecycle.ContextExecutorTask;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;
import git.artdeell.voidlauncher.errors.VoidCrashReportText;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;
import git.artdeell.voidlauncher.ui.VoidRemoteErrorActivity;
import git.artdeell.voidlauncher.util.VoidErrorFormatter;

import java.io.Serializable;

/** @deprecated Background error presentation is implemented by VOID. */
@Deprecated
public class ShowErrorActivity extends VoidShowErrorActivity {
    public static class RemoteErrorTask implements ContextExecutorTask, Serializable {
        private final Throwable mThrowable;
        private final String mRolledMsg;

        public RemoteErrorTask(Throwable throwable, String rolledMessage) {
            this.mThrowable = throwable;
            this.mRolledMsg = rolledMessage;
        }

        @Override
        public void executeWithActivity(Activity activity) {
            if (mThrowable instanceof VoidContextExecutorTask) {
                ((VoidContextExecutorTask) mThrowable).executeWithActivity(activity);
            } else {
                Tools.showError(activity, mRolledMsg, mThrowable,
                        activity instanceof VoidShowErrorActivity);
            }
        }

        @Override
        public void executeWithApplication(Context context) {
            Intent showErrorIntent = new Intent(context, VoidRemoteErrorActivity.class);
            String message = VoidCrashReportText.limitSummary(mRolledMsg != null
                    ? mRolledMsg : VoidCrashReportText.summarize(mThrowable));
            String stackTrace = mThrowable == null
                    ? message : VoidErrorFormatter.stackTraceToString(mThrowable, 64 * 1024);
            showErrorIntent.putExtra("void.remote.error.title", R.string.global_error);
            showErrorIntent.putExtra("void.remote.error.message", message);
            showErrorIntent.putExtra("void.remote.error.stack", stackTrace);
            showErrorIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            VoidNotificationManager.sendBasicNotification(context,
                    R.string.notif_error_occured,
                    R.string.notif_error_occured_desc,
                    showErrorIntent,
                    VoidNotificationManager.PENDINGINTENT_CODE_SHOW_ERROR,
                    VoidNotificationManager.NOTIFICATION_ID_SHOW_ERROR);
        }
    }

    public static void installRemoteDialogHandling(Activity callerActivity,
                                                    @NonNull AlertDialog.Builder builder) {
        if (callerActivity instanceof VoidShowErrorActivity) {
            builder.setOnDismissListener(dialog -> callerActivity.finish());
        }
    }
}
