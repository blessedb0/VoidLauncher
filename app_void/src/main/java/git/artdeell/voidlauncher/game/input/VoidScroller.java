package git.artdeell.voidlauncher.game.input;

/** VOID-owned scroll accumulator with fractional-delta carry between touch events. */
public final class VoidScroller {
    public interface ScrollSink {
        void sendScroll(float horizontal, float vertical);
    }

    private final float threshold;
    private final ScrollSink sink;
    private float horizontalRemainder;
    private float verticalRemainder;

    public VoidScroller(float threshold, ScrollSink sink) {
        if (Float.isNaN(threshold) || Float.isInfinite(threshold) || threshold <= 0f || sink == null) {
            throw new IllegalArgumentException("A positive threshold and scroll sink are required");
        }
        this.threshold = threshold;
        this.sink = sink;
    }

    public void performScroll(float deltaX, float deltaY) {
        if (Float.isNaN(deltaX) || Float.isInfinite(deltaX)
                || Float.isNaN(deltaY) || Float.isInfinite(deltaY)) {
            resetScrollOvershoot();
            return;
        }

        float horizontal = (deltaX / threshold) + horizontalRemainder;
        float vertical = (deltaY / threshold) + verticalRemainder;
        int horizontalSteps = (int) horizontal;
        int verticalSteps = (int) vertical;
        if (horizontalSteps != 0 || verticalSteps != 0) {
            sink.sendScroll(horizontal, vertical);
        }
        horizontalRemainder = horizontal - horizontalSteps;
        verticalRemainder = vertical - verticalSteps;
    }

    public void performScroll(float[] vector) {
        if (vector == null || vector.length < 2) {
            throw new IllegalArgumentException("A two-component motion vector is required");
        }
        performScroll(vector[0], vector[1]);
    }

    public void resetScrollOvershoot() {
        horizontalRemainder = 0f;
        verticalRemainder = 0f;
    }
}
