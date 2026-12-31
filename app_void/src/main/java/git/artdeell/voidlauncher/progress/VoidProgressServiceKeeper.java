package git.artdeell.voidlauncher.progress;

import android.content.Context;

/** Starts the VOID foreground service while tracked tasks remain active. */
public class VoidProgressServiceKeeper implements VoidTaskCountListener {
    private final Context context;

    public VoidProgressServiceKeeper(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context == null");
        }
        Context applicationContext = context.getApplicationContext();
        this.context = applicationContext == null ? context : applicationContext;
    }

    @Override
    public boolean onUpdateTaskCount(int taskCount) {
        if (taskCount > 0) VoidProgressService.startService(context);
        return false;
    }
}
