package git.artdeell.voidlauncher.concurrent;

import android.app.Activity;

/** Work that requires a currently attached foreground activity. */
public interface VoidActivityRunnable {
    void executeWithActivity(Activity activity);
}
