package git.artdeell.mojo.utils;

import android.content.Context;
import android.content.Intent;

import git.artdeell.voidlauncher.notifications.VoidNotificationManager;

/** @deprecated Use the VOID-owned notification manager. */
@Deprecated
public final class NotificationUtils {
    public static final int NOTIFICATION_ID_PROGRESS_SERVICE = VoidNotificationManager.NOTIFICATION_ID_PROGRESS_SERVICE;
    public static final int NOTIFICATION_ID_GAME_SERVICE = VoidNotificationManager.NOTIFICATION_ID_GAME_SERVICE;
    public static final int NOTIFICATION_ID_DOWNLOAD_LISTENER = VoidNotificationManager.NOTIFICATION_ID_DOWNLOAD_LISTENER;
    public static final int NOTIFICATION_ID_SHOW_ERROR = VoidNotificationManager.NOTIFICATION_ID_SHOW_ERROR;
    public static final int NOTIFICATION_ID_GAME_START = VoidNotificationManager.NOTIFICATION_ID_GAME_START;

    public static final int PENDINGINTENT_CODE_KILL_PROGRESS_SERVICE = VoidNotificationManager.PENDINGINTENT_CODE_KILL_PROGRESS_SERVICE;
    public static final int PENDINGINTENT_CODE_KILL_GAME_SERVICE = VoidNotificationManager.PENDINGINTENT_CODE_KILL_GAME_SERVICE;
    public static final int PENDINGINTENT_CODE_DOWNLOAD_SERVICE = VoidNotificationManager.PENDINGINTENT_CODE_DOWNLOAD_SERVICE;
    public static final int PENDINGINTENT_CODE_SHOW_ERROR = VoidNotificationManager.PENDINGINTENT_CODE_SHOW_ERROR;
    public static final int PENDINGINTENT_CODE_GAME_START = VoidNotificationManager.PENDINGINTENT_CODE_GAME_START;

    private NotificationUtils() {
    }

    public static void sendBasicNotification(Context context, int contentTitle, int contentText,
                                             Intent actionIntent, int pendingIntentCode,
                                             int notificationId) {
        VoidNotificationManager.sendBasicNotification(
                context, contentTitle, contentText, actionIntent, pendingIntentCode, notificationId);
    }
}
