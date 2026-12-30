package git.artdeell.voidlauncher.concurrent;

import android.os.Handler;
import android.os.Looper;

/** VOID-owned main-thread dispatcher. */
public final class VoidMainThread {
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private VoidMainThread() {
    }

    public static void post(Runnable runnable) {
        if (runnable == null) throw new IllegalArgumentException("runnable == null");
        MAIN_HANDLER.post(runnable);
    }
}
