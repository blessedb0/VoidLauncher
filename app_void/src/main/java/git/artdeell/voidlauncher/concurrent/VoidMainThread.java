package git.artdeell.voidlauncher.concurrent;

/** @deprecated Use git.blessed.voidlauncher.concurrent.VoidMainThread. */
@Deprecated
public final class VoidMainThread {
    private VoidMainThread() { }
    public static void post(Runnable runnable) { git.blessed.voidlauncher.concurrent.VoidMainThread.post(runnable); }
    public static boolean postDelayed(Runnable runnable, long delayMillis) { return git.blessed.voidlauncher.concurrent.VoidMainThread.postDelayed(runnable, delayMillis); }
}
