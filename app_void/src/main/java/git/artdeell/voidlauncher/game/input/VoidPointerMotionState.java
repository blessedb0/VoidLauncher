package git.artdeell.voidlauncher.game.input;

/** Pure Java pointer-delta state, independent of Android event objects. */
public final class VoidPointerMotionState {
    private static final int INVALID_POINTER_ID = -1;

    private final float[] motionVector = new float[2];
    private boolean tracking;
    private int trackedPointerId = INVALID_POINTER_ID;
    private int pointerCount;
    private float lastX;
    private float lastY;

    public void begin(int pointerId, int pointerCount, float x, float y) {
        if (pointerCount <= 0 || pointerId == INVALID_POINTER_ID) {
            cancel();
            return;
        }
        tracking = true;
        trackedPointerId = pointerId;
        this.pointerCount = pointerCount;
        lastX = x;
        lastY = y;
        motionVector[0] = 0f;
        motionVector[1] = 0f;
    }

    /**
     * Updates the delta when the tracked pointer and pointer count are stable.
     * A pointer change or count transition rebases the state and returns false.
     */
    public boolean update(int pointerId, int pointerCount, float x, float y) {
        if (!tracking || pointerId != trackedPointerId || pointerCount != this.pointerCount
                || pointerCount <= 0) {
            begin(pointerId, pointerCount, x, y);
            return false;
        }
        motionVector[0] = x - lastX;
        motionVector[1] = y - lastY;
        lastX = x;
        lastY = y;
        return true;
    }

    public void cancel() {
        tracking = false;
        trackedPointerId = INVALID_POINTER_ID;
        pointerCount = 0;
        lastX = 0f;
        lastY = 0f;
        motionVector[0] = 0f;
        motionVector[1] = 0f;
    }

    public int getTrackedPointerId() {
        return trackedPointerId;
    }

    public float[] getMotionVector() {
        return motionVector;
    }
}
