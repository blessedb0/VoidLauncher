package git.artdeell.voidlauncher.game.input;

import android.os.Handler;

/** Base class for VOID gestures that validate accumulated pointer travel. */
public abstract class VoidDistanceGesture extends VoidTimedGesture {
    protected float gestureTravelX;
    protected float gestureTravelY;

    protected VoidDistanceGesture(Handler handler) {
        super(handler);
    }

    protected VoidDistanceGesture(Scheduler scheduler) {
        super(scheduler);
    }

    public void inputEvent() {
        if (!shouldSubmitGesture()) return;
        if (submit()) {
            gestureTravelX = 0f;
            gestureTravelY = 0f;
            onGestureSubmitted();
        }
    }

    public void setMotion(float deltaX, float deltaY) {
        gestureTravelX += deltaX;
        gestureTravelY += deltaY;
    }

    protected boolean travelBelowThreshold(float threshold) {
        return Math.hypot(gestureTravelX, gestureTravelY) <= threshold;
    }

    protected abstract void onGestureSubmitted();
    protected abstract boolean shouldSubmitGesture();
}
