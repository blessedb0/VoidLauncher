package git.artdeell.voidlauncher.notifications;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import git.artdeell.mojo.R;

/** VOID-owned notification construction and request-code allocation. */
public final class VoidNotificationManager {
    public static final int NOTIFICATION_ID_PROGRESS_SERVICE = 1;
    public static final int NOTIFICATION_ID_GAME_SERVICE = 2;
    public static final int NOTIFICATION_ID_DOWNLOAD_LISTENER = 3;
    public static final int NOTIFICATION_ID_SHOW_ERROR = 4;
    public static final int NOTIFICATION_ID_GAME_START = 5;

    public static final int PENDINGINTENT_CODE_KILL_PROGRESS_SERVICE = 1;
    public static final int PENDINGINTENT_CODE_KILL_GAME_SERVICE = 2;
    public static final int PENDINGINTENT_CODE_DOWNLOAD_SERVICE = 3;
    public static final int PENDINGINTENT_CODE_SHOW_ERROR = 4;
    public static final int PENDINGINTENT_CODE_GAME_START = 5;

    private VoidNotificationManager() {
    }

    static int pendingIntentFlagsForApi(int sdkInt) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (sdkInt >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return flags;
    }

    public static void sendBasicNotification(Context context, int contentTitle, int contentText,
                                             Intent actionIntent, int pendingIntentCode,
                                             int notificationId) {
        PendingIntent pendingIntent = null;
        if (actionIntent != null) {
            int pendingIntentFlags = pendingIntentFlagsForApi(Build.VERSION.SDK_INT);
            pendingIntent = PendingIntent.getActivity(
                    context,
                    pendingIntentCode,
                    actionIntent,
                    pendingIntentFlags
            );
        }

        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context, context.getString(R.string.notif_channel_id));
        if (contentTitle != -1) builder.setContentTitle(context.getString(contentTitle));
        if (contentText != -1) builder.setContentText(context.getString(contentText));
        if (pendingIntent != null) builder.setContentIntent(pendingIntent);
        builder.setSmallIcon(R.drawable.void_notif_icon);
        manager.notify(notificationId, builder.build());
    }
}
