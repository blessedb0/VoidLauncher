package git.artdeell.mojo.utils.lifecycle;

import android.app.Activity;
import android.app.Application;

import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;

/** @deprecated Use the VOID-owned context execution framework. */
@Deprecated
public final class ContextExecutor {
    private ContextExecutor() {
    }

    public static void execute(ContextExecutorTask task) {
        VoidContextExecutor.execute(task);
    }

    public static void executeActivity(ActivityRunnable task) {
        VoidContextExecutor.executeActivity(task);
    }

    public static void setActivity(Activity activity) {
        VoidContextExecutor.setActivity(activity);
    }

    public static void clearActivity() {
        VoidContextExecutor.clearActivity();
    }

    public static void setApplication(Application application) {
        VoidContextExecutor.setApplication(application);
    }

    public static void clearApplication() {
        VoidContextExecutor.clearApplication();
    }
}
