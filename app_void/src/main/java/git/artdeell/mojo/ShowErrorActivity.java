package git.artdeell.mojo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import git.artdeell.voidlauncher.ui.VoidShowErrorActivity;
import git.artdeell.mojo.utils.lifecycle.ContextExecutorTask;
import git.artdeell.mojo.utils.NotificationUtils;

import java.io.Serializable;

/** @deprecated Background error presentation is implemented by VOID. */
@Deprecated
public class ShowErrorActivity extends VoidShowErrorActivity {
    private static final String ERROR_ACTIVITY_REMOTE_TASK = "remoteTask";

    public static class RemoteErrorTask implements ContextExecutorTask, Serializable {
        private final Throwable mThrowable;
        private final String mRolledMsg;

        public RemoteErrorTask(Throwable throwable, String rolledMessage) {
            this.mThrowable = throwable;
            this.mRolledMsg = rolledMessage;
        }

        @Override
        public void executeWithActivity(Activity activity) {
            if (mThrowable instanceof ContextExecutorTask) {
                ((ContextExecutorTask) mThrowable).executeWithActivity(activity);
            } else {
                Tools.showError(activity, mRolledMsg, mThrowable,
                        activity instanceof VoidShowErrorActivity);
            }
        }

        @Override
        public void executeWithApplication(Context context) {
            Intent showErrorIntent = new Intent(context, VoidShowErrorActivity.class);
            showErrorIntent.putExtra(ERROR_ACTIVITY_REMOTE_TASK, this);
            NotificationUtils.sendBasicNotification(context,
                    R.string.notif_error_occured,
                    R.string.notif_error_occured_desc,
                    showErrorIntent,
                    NotificationUtils.PENDINGINTENT_CODE_SHOW_ERROR,
                    NotificationUtils.NOTIFICATION_ID_SHOW_ERROR);
        }
    }

    public static void installRemoteDialogHandling(Activity callerActivity,
                                                    @NonNull AlertDialog.Builder builder) {
        if (callerActivity instanceof VoidShowErrorActivity) {
            builder.setOnDismissListener(dialog -> callerActivity.finish());
        }
    }
}
