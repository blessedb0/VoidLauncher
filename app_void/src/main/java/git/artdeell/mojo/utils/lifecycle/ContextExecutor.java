package git.artdeell.mojo.utils.lifecycle;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.view.Window;
import android.view.View;

import git.artdeell.mojo.Tools;

import java.lang.ref.WeakReference;

public class ContextExecutor {
    private static WeakReference<Application> sApplication;
    private static WeakReference<Activity> sActivity;


    /**
     * Schedules a ContextExecutorTask to be executed. For more info on tasks, please read
     * ContextExecutorTask.java
     * @param contextExecutorTask the task to be executed
     */
    public static void execute(ContextExecutorTask contextExecutorTask) {
        Tools.runOnUiThread(()->executeOnUiThread(contextExecutorTask));
    }

    /**
     * Schedules an ActivityRunnable to be executed ONLY if there is an Activity currently attached and in foreground
     * @param activityRunnable the activity runnable
     */
    public static void executeActivity(ActivityRunnable activityRunnable) {
        Tools.runOnUiThread(()->{
            Activity activity = Tools.getWeakReference(sActivity);
            if(isUsableActivity(activity)) activityRunnable.executeWithActivity(activity);
            else clearActivity();
        });
    }

    private static boolean isUsableActivity(Activity activity) {
        if (activity == null || activity.isFinishing()) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed()) return false;
        Window window = activity.getWindow();
        if (window == null) return false;
        View decor = window.getDecorView();
        return decor != null && decor.getWindowToken() != null;
    }

    private static void executeOnUiThread(ContextExecutorTask contextExecutorTask) {
        Activity activity = Tools.getWeakReference(sActivity);
        if(isUsableActivity(activity)) {
            contextExecutorTask.executeWithActivity(activity);
            return;
        }
        clearActivity();
        Application application = Tools.getWeakReference(sApplication);
        if(application != null) {
            contextExecutorTask.executeWithApplication(application);
        }else {
            throw new RuntimeException("ContextExecutor.execute() called before Application.onCreate!");
        }
    }

    /**
     * Set the Activity that this ContextExecutor will use for executing tasks
     * @param activity the activity to be used
     */
    public static void setActivity(Activity activity) {
        sActivity = new WeakReference<>(activity);
    }

    /**
     * Clear the Activity previously set, so thet ContextExecutor won't use it to execute tasks.
     */
    public static void clearActivity() {
        if(sActivity != null)
            sActivity.clear();
    }

    /**
     * Set the Application that will be used to execute tasks if the Activity won't be available.
     * @param application the application to use as the fallback
     */
    public static void setApplication(Application application) {
        sApplication = new WeakReference<>(application);
    }

    /**
     * Clear the Application previously set, so that ContextExecutor will notify the user of a critical error
     * that is executing code after the application is ended by the system.
     */
    public static void clearApplication() {
        if(sApplication != null)
            sApplication.clear();
    }


}
