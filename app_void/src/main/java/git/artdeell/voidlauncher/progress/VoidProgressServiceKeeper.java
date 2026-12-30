package git.artdeell.voidlauncher.progress;

import android.content.Context;

/** Starts the VOID foreground service while tracked tasks remain active. */
public class VoidProgressServiceKeeper implements VoidTaskCountListener {
    private final Context context;

    public VoidProgressServiceKeeper(Context context) {
        this.context = context == null ? null : context.getApplicationContext();
    }

    @Override
    public boolean onUpdateTaskCount(int taskCount) {
        if (taskCount > 0) VoidProgressService.startService(context);
        return false;
    }
}
