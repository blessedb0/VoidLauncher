package git.artdeell.voidlauncher.game.service;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.game.ui.VoidGameActivity;
import git.artdeell.voidlauncher.notifications.VoidNotificationChannels;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;

/** VOID-owned foreground service that persists the active Minecraft game process. */
public class VoidGameService extends Service {
    private final LocalBinder localBinder = new LocalBinder();

    @Override
    public void onCreate() {
        super.onCreate();
        VoidNotificationChannels.ensureCreated(getApplicationContext());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getBooleanExtra("kill", false)) {
            Log.w("VOID-GAME-SERVICE", "Explicit game-process termination requested by notification action");
            stopSelf();
            Process.killProcess(Process.myPid());
            return START_NOT_STICKY;
        }

        Intent killIntent = new Intent(getApplicationContext(), VoidGameService.class);
        killIntent.putExtra("kill", true);
        PendingIntent pendingKillIntent = PendingIntent.getService(
                this,
                VoidNotificationManager.PENDINGINTENT_CODE_KILL_GAME_SERVICE,
                killIntent,
                Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0
        );
        Intent reopenIntent = new Intent(this, VoidGameActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        PendingIntent contentIntent = PendingIntent.getActivity(
                this, 0, reopenIntent, PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(
                this, getString(R.string.notif_channel_id))
                .setContentTitle(getString(R.string.lazy_service_default_title))
                .setContentText(getString(R.string.notification_game_runs))
                .setContentIntent(contentIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                        getString(R.string.notification_terminate), pendingKillIntent)
                .setSmallIcon(R.drawable.void_notif_icon)
                .setNotificationSilent()
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                    VoidNotificationManager.NOTIFICATION_ID_GAME_SERVICE,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MANIFEST
            );
        } else {
            startForeground(VoidNotificationManager.NOTIFICATION_ID_GAME_SERVICE, notification);
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Log.e("VOID-GAME-SERVICE", "Android reported the game task removed; terminating game process");
        stopSelf();
        Process.killProcess(Process.myPid());
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return localBinder;
    }

    public static class LocalBinder extends Binder {
        public boolean isActive;
    }
}
