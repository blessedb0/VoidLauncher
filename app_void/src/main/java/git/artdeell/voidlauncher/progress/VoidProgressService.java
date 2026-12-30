package git.artdeell.voidlauncher.progress;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.concurrent.VoidMainThread;
import git.artdeell.voidlauncher.notifications.VoidNotificationChannels;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;

/** Keeps the launcher process alive while VOID-tracked background tasks are active. */
public class VoidProgressService extends Service implements VoidTaskCountListener {
    private NotificationManagerCompat notificationManager;
    private NotificationCompat.Builder notificationBuilder;

    public static void startService(Context context) {
        Intent intent = new Intent(context, VoidProgressService.class);
        ContextCompat.startForegroundService(context, intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        VoidNotificationChannels.ensureCreated(getApplicationContext());
        notificationManager = NotificationManagerCompat.from(getApplicationContext());
        Intent killIntent = new Intent(getApplicationContext(), VoidProgressService.class);
        killIntent.putExtra("kill", true);
        PendingIntent pendingKillIntent = PendingIntent.getService(
                this,
                VoidNotificationManager.PENDINGINTENT_CODE_KILL_PROGRESS_SERVICE,
                killIntent,
                Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0
        );
        notificationBuilder = new NotificationCompat.Builder(
                this, getString(R.string.notif_channel_id))
                .setContentTitle(getString(R.string.lazy_service_default_title))
                .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                        getString(R.string.notification_terminate), pendingKillIntent)
                .setSmallIcon(R.drawable.void_notif_icon)
                .setNotificationSilent();
    }

    @SuppressLint("StringFormatInvalid")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getBooleanExtra("kill", false)) {
            stopSelf();
            Process.killProcess(Process.myPid());
            return START_NOT_STICKY;
        }

        Log.d("VoidProgressService", "Started");
        notificationBuilder.setContentText(
                getString(R.string.progresslayout_tasks_in_progress, VoidProgressManager.getTaskCount()));
        Notification notification = notificationBuilder.build();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(VoidNotificationManager.NOTIFICATION_ID_PROGRESS_SERVICE,
                    notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MANIFEST);
        } else {
            startForeground(VoidNotificationManager.NOTIFICATION_ID_PROGRESS_SERVICE, notification);
        }
        if (VoidProgressManager.getTaskCount() < 1) stopSelf();
        else VoidProgressManager.addTaskCountListener(this, false);
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        VoidProgressManager.removeTaskCountListener(this);
        super.onDestroy();
    }

    @Override
    public boolean onUpdateTaskCount(int taskCount) {
        VoidMainThread.post(() -> {
            if (taskCount > 0) {
                notificationBuilder.setContentText(
                        getString(R.string.progresslayout_tasks_in_progress, taskCount));
                notificationManager.notify(
                        VoidNotificationManager.NOTIFICATION_ID_PROGRESS_SERVICE,
                        notificationBuilder.build());
            } else {
                stopSelf();
            }
        });
        return false;
    }

    @Override
    public void onTimeout(int startId, int foregroundServiceType) {
        super.onTimeout(startId, foregroundServiceType);
        stopForeground(true);
        stopSelf();
    }
}
