package git.artdeell.voidlauncher.game.input;

/** Pure tap-sequence state machine, with Android MotionEvent handling kept in its adapter. */
public final class VoidTapSequenceState {
    public static final int DETECTION_METHOD_DOWN = 0x1;
    public static final int DETECTION_METHOD_UP = 0x2;
    public static final int DETECTION_METHOD_BOTH = 0x3;

    private static final long MIN_DELTA_MS = -1L;

    private final int targetEventCount;
    private final int detectionMethod;
    private final long maxDeltaMs;
    private final double maxDistanceSquared;

    private int currentEventCount;
    private boolean expectingUpEvent;
    private long lastEventTime;
    private float lastX = 9999f;
    private float lastY = 9999f;

    public VoidTapSequenceState(int tapCount, int detectionMethod,
                                long maxDeltaMs, double maxDistanceSquared) {
        if (tapCount <= 0 || (detectionMethod & DETECTION_METHOD_BOTH) == 0
                || maxDeltaMs < 0L || maxDistanceSquared < 0d
                || Double.isNaN(maxDistanceSquared) || Double.isInfinite(maxDistanceSquared)) {
            throw new IllegalArgumentException("Invalid tap detection configuration");
        }
        this.detectionMethod = detectionMethod;
        targetEventCount = detectionMethod == DETECTION_METHOD_BOTH ? tapCount * 2 : tapCount;
        this.maxDeltaMs = maxDeltaMs;
        this.maxDistanceSquared = maxDistanceSquared;
    }

    /** Records one qualifying down/up event and returns true when the sequence completes. */
    public boolean record(boolean isUpEvent, float x, float y, long eventTime) {
        long deltaTime = eventTime - lastEventTime;
        long deltaX = (long) lastX - (long) x;
        long deltaY = (long) lastY - (long) y;
        double distanceSquared = (double) deltaX * deltaX + (double) deltaY * deltaY;
        boolean sequenceInvalid = currentEventCount > 0
                && (deltaTime < MIN_DELTA_MS || deltaTime > maxDeltaMs
                || distanceSquared > maxDistanceSquared);

        if (detectionMethod == DETECTION_METHOD_BOTH) {
            if (isUpEvent) {
                // An up event without a matching down, or an expired/moved press, is ignored.
                if (!expectingUpEvent || sequenceInvalid) {
                    reset();
                    return false;
                }
                expectingUpEvent = false;
            } else {
                // A repeated down starts a new candidate rather than completing an old one.
                if (expectingUpEvent || sequenceInvalid) currentEventCount = 0;
                expectingUpEvent = true;
            }
        } else if (sequenceInvalid) {
            currentEventCount = 0;
        }

        lastEventTime = eventTime;
        lastX = x;
        lastY = y;
        currentEventCount++;
        if (currentEventCount >= targetEventCount) {
            reset();
            return true;
        }
        return false;
    }

    public void reset() {
        currentEventCount = 0;
        expectingUpEvent = false;
        lastEventTime = 0L;
        lastX = 9999f;
        lastY = 9999f;
    }
}
