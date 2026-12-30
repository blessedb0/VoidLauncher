package git.artdeell.voidlauncher.game.input;

import android.view.MotionEvent;

/** Android MotionEvent adapter for VOID's pointer-motion state. */
public final class VoidPointerTracker {
    private final VoidPointerMotionState state = new VoidPointerMotionState();

    public void startTracking(MotionEvent event) {
        if (event == null || event.getPointerCount() <= 0) {
            state.cancel();
            return;
        }
        state.begin(event.getPointerId(0), event.getPointerCount(), event.getX(0), event.getY(0));
    }

    public void cancelTracking() {
        state.cancel();
    }

    /** Returns the current index of the tracked pointer, or -1 when no pointer is available. */
    public int trackEvent(MotionEvent event) {
        if (event == null || event.getPointerCount() <= 0) {
            state.cancel();
            return -1;
        }

        int pointerIndex = event.findPointerIndex(state.getTrackedPointerId());
        if (pointerIndex < 0) {
            state.begin(event.getPointerId(0), event.getPointerCount(), event.getX(0), event.getY(0));
            return 0;
        }

        state.update(event.getPointerId(pointerIndex), event.getPointerCount(),
                event.getX(pointerIndex), event.getY(pointerIndex));
        return pointerIndex;
    }

    /** Returns a reusable two-element vector; callers must not retain it across events. */
    public float[] getMotionVector() {
        return state.getMotionVector();
    }
}
