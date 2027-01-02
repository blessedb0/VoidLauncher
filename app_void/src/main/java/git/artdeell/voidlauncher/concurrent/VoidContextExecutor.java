package git.artdeell.voidlauncher.concurrent;

import android.app.Activity;
import android.app.Application;

/** @deprecated Use git.blessed.voidlauncher.concurrent.VoidContextExecutor. */
@Deprecated
public final class VoidContextExecutor {
    private VoidContextExecutor() { }
    public static void execute(VoidContextExecutorTask task) { git.blessed.voidlauncher.concurrent.VoidContextExecutor.execute(task); }
    public static void executeActivity(VoidActivityRunnable task) { git.blessed.voidlauncher.concurrent.VoidContextExecutor.executeActivity(task); }
    public static void setActivity(Activity activity) { git.blessed.voidlauncher.concurrent.VoidContextExecutor.setActivity(activity); }
    public static void clearActivity() { git.blessed.voidlauncher.concurrent.VoidContextExecutor.clearActivity(); }
    public static void clearActivity(Activity activity) { git.blessed.voidlauncher.concurrent.VoidContextExecutor.clearActivity(activity); }
    public static void setApplication(Application application) { git.blessed.voidlauncher.concurrent.VoidContextExecutor.setApplication(application); }
    public static void clearApplication() { git.blessed.voidlauncher.concurrent.VoidContextExecutor.clearApplication(); }
}
