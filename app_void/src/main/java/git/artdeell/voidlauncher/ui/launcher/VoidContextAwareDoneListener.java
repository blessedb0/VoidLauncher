package git.artdeell.voidlauncher.ui.launcher;

import git.artdeell.mojo.R;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;
import git.artdeell.voidlauncher.errors.VoidErrorPresenter;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;
import git.artdeell.voidlauncher.game.ui.VoidGameActivity;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;
import git.artdeell.voidlauncher.progress.VoidProgressManager;
import git.artdeell.voidlauncher.version.VoidMinecraftMetadata;

import java.io.File;

/** VOID-owned bridge from Minecraft metadata downloads to game launch. */
public class VoidContextAwareDoneListener implements VoidMinecraftMetadata.DoneListener, VoidContextExecutorTask {
    private final String normalizedVersionId;
    private final long launchRequestedAtMs;
    private File[] classpath;

    public VoidContextAwareDoneListener(Context baseContext, String versionId) {
        this(baseContext, versionId, SystemClock.elapsedRealtime());
    }

    public VoidContextAwareDoneListener(Context baseContext, String versionId,
                                        long launchRequestedAtMs) {
        normalizedVersionId = versionId;
        this.launchRequestedAtMs = launchRequestedAtMs;
    }

    private Intent createGameStartIntent(Context context) {
        Intent intent = new Intent(context, VoidGameActivity.class);
        intent.putExtra(VoidGameActivity.INTENT_LAUNCH_VERSION, normalizedVersionId);
        intent.putExtra(VoidGameActivity.INTENT_LAUNCH_CLASSPATH, classpath);
        intent.putExtra(VoidGameActivity.INTENT_LAUNCH_REQUESTED_AT, launchRequestedAtMs);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return intent;
    }

    @Override
    public void onDownloadDone(File[] downloadedClasspath) {
        classpath = downloadedClasspath;
        Log.i("VOID-BOOT-TIME", "play_to_download_complete_ms="
                + (SystemClock.elapsedRealtime() - launchRequestedAtMs));
        VoidProgressManager.waitUntilDone(() -> VoidContextExecutor.execute(this));
    }

    @Override
    public void onDownloadFailed(Throwable throwable) {
        VoidErrorPresenter.showDownloadError(VoidApplication.getInstance(), throwable);
    }

    @Override
    public void executeWithActivity(Activity activity) {
        try {
            Log.i("VOID-BOOT", "Starting Minecraft Activity in :game; retaining launcher task entry for recovery");
            activity.startActivity(createGameStartIntent(activity));
            // The launcher runs in :launcher and Minecraft runs in :game. Stop the
            // launcher process to release its memory, but keep its Activity record in
            // the task so Android can recreate the launcher if :game exits before the
            // native JVM exit callback can bring it back.
            Log.i("VOID-BOOT", "Game Activity handoff submitted; releasing :launcher process without finishing its task entry");
            android.os.Process.killProcess(android.os.Process.myPid());
        } catch (Throwable throwable) {
            VoidErrorPresenter.showDownloadError(activity, throwable);
        }
    }

    @Override
    public void executeWithApplication(Context context) {
        VoidNotificationManager.sendBasicNotification(
                context,
                R.string.notif_download_finished,
                R.string.notif_download_finished_desc,
                createGameStartIntent(context),
                VoidNotificationManager.PENDINGINTENT_CODE_GAME_START,
                VoidNotificationManager.NOTIFICATION_ID_GAME_START
        );
    }
}
