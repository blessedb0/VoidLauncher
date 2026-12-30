package git.artdeell.voidlauncher.game.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.util.Log;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.VoidAppInfo;
import git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity;

/** VOID-owned game-session confirmation dialogs and recovery actions. */
public final class VoidGameDialogs {
    private VoidGameDialogs() {
    }

    public static void dialogForceClose(Context context) {
        new AlertDialog.Builder(context)
                .setMessage(R.string.mcn_exit_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    try {
                        Intent intent = new Intent(context, VoidLauncherActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        context.getApplicationContext().startActivity(intent);
                        Process.killProcess(Process.myPid());
                    } catch (Throwable throwable) {
                        Log.w(VoidAppInfo.APP_NAME,
                                "Unable to restart the VOID launcher after game exit", throwable);
                    }
                })
                .show();
    }
}
