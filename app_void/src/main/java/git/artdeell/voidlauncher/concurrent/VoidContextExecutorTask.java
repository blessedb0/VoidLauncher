package git.artdeell.voidlauncher.concurrent;

import android.content.Context;

/** Work that can fall back to application context when no activity is available. */
public interface VoidContextExecutorTask extends VoidActivityRunnable {
    void executeWithApplication(Context context);
}
