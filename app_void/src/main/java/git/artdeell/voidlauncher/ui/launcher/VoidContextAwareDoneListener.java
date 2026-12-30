package git.artdeell.voidlauncher.ui.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import git.artdeell.mojo.R;
import git.artdeell.mojo.tasks.mojson.MoJsonExtras;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;
import git.artdeell.voidlauncher.errors.VoidErrorPresenter;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;
import git.artdeell.voidlauncher.game.ui.VoidGameActivity;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;
import git.artdeell.voidlauncher.progress.VoidProgressManager;

import java.io.File;

/** VOID-owned bridge from Minecraft metadata downloads to game launch. */
public class VoidContextAwareDoneListener implements MoJsonExtras.DoneListener, VoidContextExecutorTask {
    private final String errorString;
    private final String normalizedVersionId;
    private File[] classpath;

    public VoidContextAwareDoneListener(Context baseContext, String versionId) {
        errorString = baseContext.getString(R.string.mc_download_failed);
        normalizedVersionId = versionId;
    }

    private Intent createGameStartIntent(Context context) {
        Intent intent = new Intent(context, VoidGameActivity.class);
        intent.putExtra(VoidGameActivity.INTENT_LAUNCH_VERSION, normalizedVersionId);
        intent.putExtra(VoidGameActivity.INTENT_LAUNCH_CLASSPATH, classpath);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return intent;
    }

    @Override
    public void onDownloadDone(File[] downloadedClasspath) {
        classpath = downloadedClasspath;
        VoidProgressManager.waitUntilDone(() -> VoidContextExecutor.execute(this));
    }

    @Override
    public void onDownloadFailed(Throwable throwable) {
        VoidErrorPresenter.showDownloadError(VoidApplication.getInstance(), throwable);
    }

    @Override
    public void executeWithActivity(Activity activity) {
        try {
            activity.startActivity(createGameStartIntent(activity));
            activity.finish();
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
