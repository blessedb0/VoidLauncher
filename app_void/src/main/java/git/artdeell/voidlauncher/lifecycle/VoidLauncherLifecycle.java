package git.artdeell.voidlauncher.lifecycle;

import android.content.Context;
import android.content.Intent;

import git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity;

/** VOID-owned launcher task and process lifecycle operations. */
public final class VoidLauncherLifecycle {
    private VoidLauncherLifecycle() {
    }

    public static void restartLauncherActivity(Context context) {
        if (context == null) throw new IllegalArgumentException("context == null");
        Intent intent = new Intent(context, VoidLauncherActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        Context applicationContext = context.getApplicationContext();
        (applicationContext == null ? context : applicationContext).startActivity(intent);
    }

    public static void terminateCurrentProcess() {
        android.os.Process.killProcess(android.os.Process.myPid());
    }
}
