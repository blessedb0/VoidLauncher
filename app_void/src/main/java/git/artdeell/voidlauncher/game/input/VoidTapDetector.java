package git.artdeell.voidlauncher.game.input;

import android.view.MotionEvent;

/** Android adapter that converts qualifying pointer events into a tap sequence. */
public final class VoidTapDetector {
    public static final int DETECTION_METHOD_DOWN = VoidTapSequenceState.DETECTION_METHOD_DOWN;
    public static final int DETECTION_METHOD_UP = VoidTapSequenceState.DETECTION_METHOD_UP;
    public static final int DETECTION_METHOD_BOTH = VoidTapSequenceState.DETECTION_METHOD_BOTH;

    private final int detectionMethod;
    private final VoidTapSequenceState state;

    public VoidTapDetector(int tapCount, int detectionMethod,
                           long maxDeltaMs, double maxDistanceSquared) {
        if (detectionMethod < DETECTION_METHOD_DOWN || detectionMethod > DETECTION_METHOD_BOTH) {
            throw new IllegalArgumentException("Unknown tap detection method");
        }
        this.detectionMethod = detectionMethod;
        state = new VoidTapSequenceState(tapCount, detectionMethod, maxDeltaMs, maxDistanceSquared);
    }

    public boolean onTouchEvent(MotionEvent event) {
        if (event == null) {
            reset();
            return false;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_CANCEL) {
            reset();
            return false;
        }

        int pointerIndex = -1;
        if ((detectionMethod & DETECTION_METHOD_DOWN) != 0) {
            if (action == MotionEvent.ACTION_DOWN) pointerIndex = 0;
            else if (action == MotionEvent.ACTION_POINTER_DOWN) pointerIndex = event.getActionIndex();
        }
        if ((detectionMethod & DETECTION_METHOD_UP) != 0) {
            if (action == MotionEvent.ACTION_UP) pointerIndex = 0;
            else if (action == MotionEvent.ACTION_POINTER_UP) pointerIndex = event.getActionIndex();
        }
        if (pointerIndex < 0 || pointerIndex >= event.getPointerCount()) return false;

        return state.record(action == MotionEvent.ACTION_UP
                        || action == MotionEvent.ACTION_POINTER_UP,
                event.getX(pointerIndex), event.getY(pointerIndex), event.getEventTime());
    }

    public void reset() {
        state.reset();
    }
}
