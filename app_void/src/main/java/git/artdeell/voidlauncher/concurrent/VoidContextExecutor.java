package git.artdeell.voidlauncher.concurrent;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.view.View;
import android.view.Window;

import git.artdeell.voidlauncher.util.VoidReferences;

import java.lang.ref.WeakReference;

/** VOID-owned context-aware task dispatcher. */
public final class VoidContextExecutor {
    private static volatile WeakReference<Application> sApplication;
    private static volatile WeakReference<Activity> sActivity;

    private VoidContextExecutor() {
    }

    public static void execute(VoidContextExecutorTask task) {
        if (task == null) throw new IllegalArgumentException("task == null");
        VoidMainThread.post(() -> executeOnMainThread(task));
    }

    public static void executeActivity(VoidActivityRunnable task) {
        if (task == null) throw new IllegalArgumentException("task == null");
        VoidMainThread.post(() -> {
            Activity activity = VoidReferences.dereference(sActivity);
            if (isUsableActivity(activity)) task.executeWithActivity(activity);
            else clearActivity(activity);
        });
    }

    private static void executeOnMainThread(VoidContextExecutorTask task) {
        Activity activity = VoidReferences.dereference(sActivity);
        if (isUsableActivity(activity)) {
            task.executeWithActivity(activity);
            return;
        }
        clearActivity(activity);
        Application application = VoidReferences.dereference(sApplication);
        if (application != null) {
            task.executeWithApplication(application);
        } else {
            throw new IllegalStateException(
                    "VoidContextExecutor.execute() called before Application.onCreate");
        }
    }

    private static boolean isUsableActivity(Activity activity) {
        if (activity == null || activity.isFinishing()) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed()) {
            return false;
        }
        Window window = activity.getWindow();
        if (window == null) return false;
        View decor = window.getDecorView();
        return decor != null && decor.getWindowToken() != null;
    }

    public static synchronized void setActivity(Activity activity) {
        sActivity = activity == null ? null : new WeakReference<>(activity);
    }

    public static synchronized void clearActivity() {
        WeakReference<Activity> reference = sActivity;
        if (reference != null) reference.clear();
        sActivity = null;
    }

    /** Clears the registration only if it still belongs to the supplied Activity. */
    public static synchronized void clearActivity(Activity activity) {
        WeakReference<Activity> reference = sActivity;
        if (reference != null && reference.get() == activity) {
            reference.clear();
            sActivity = null;
        }
    }

    public static synchronized void setApplication(Application application) {
        if (application == null) throw new IllegalArgumentException("application == null");
        sApplication = new WeakReference<>(application);
    }

    public static synchronized void clearApplication() {
        WeakReference<Application> reference = sApplication;
        if (reference != null) reference.clear();
        sApplication = null;
    }
}
