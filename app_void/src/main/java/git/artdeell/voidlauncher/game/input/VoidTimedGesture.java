package git.artdeell.voidlauncher.game.input;

import android.os.Handler;

/** VOID-owned lifecycle for delayed gestures. */
public abstract class VoidTimedGesture implements Runnable {
    public interface Scheduler {
        void postDelayed(Runnable runnable, int delayMs);
        void removeCallbacks(Runnable runnable);
    }

    private final Scheduler scheduler;
    private boolean active;

    protected VoidTimedGesture(Handler handler) {
        if (handler == null) throw new IllegalArgumentException("Handler is required");
        scheduler = new Scheduler() {
            @Override public void postDelayed(Runnable runnable, int delayMs) {
                handler.postDelayed(runnable, delayMs);
            }
            @Override public void removeCallbacks(Runnable runnable) {
                handler.removeCallbacks(runnable);
            }
        };
    }

    protected VoidTimedGesture(Scheduler scheduler) {
        if (scheduler == null) throw new IllegalArgumentException("Scheduler is required");
        this.scheduler = scheduler;
    }

    public final boolean submit() {
        if (active) return false;
        active = true;
        scheduler.postDelayed(this, getGestureDelay());
        return true;
    }

    public final void cancel(boolean isSwitching) {
        if (!active) return;
        scheduler.removeCallbacks(this);
        onGestureCancelled(isSwitching);
        active = false;
    }

    @Override
    public final void run() {
        if (!active) return;
        if (checkAndTrigger()) return;
        active = false;
        onGestureCancelled(false);
    }

    protected abstract int getGestureDelay();
    public abstract boolean checkAndTrigger();
    public abstract void onGestureCancelled(boolean isSwitching);
}
