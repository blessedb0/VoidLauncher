package git.artdeell.voidlauncher.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationManagerCompat;

import git.artdeell.mojo.R;

/** VOID-owned Android notification channel registration. */
public final class VoidNotificationChannels {
    private VoidNotificationChannels() {
    }

    public static void ensureCreated(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel channel = new NotificationChannel(
                context.getString(R.string.notif_channel_id),
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        NotificationManagerCompat.from(context).createNotificationChannel(channel);
    }
}
