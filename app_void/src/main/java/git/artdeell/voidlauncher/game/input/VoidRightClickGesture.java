package git.artdeell.voidlauncher.game.input;

import android.os.Handler;
import android.view.MotionEvent;

import git.artdeell.mojo.CallbackBridge;

/** VOID implementation of the stationary long-press secondary-click gesture. */
public final class VoidRightClickGesture extends VoidDistanceGesture {
    private boolean gestureEnabled = true;
    private boolean gestureValid = true;

    public VoidRightClickGesture(Handler handler) {
        super(handler);
    }

    @Override protected void onGestureSubmitted() {
        gestureEnabled = false;
        gestureValid = true;
    }

    @Override protected boolean shouldSubmitGesture() {
        return gestureEnabled;
    }

    @Override protected int getGestureDelay() {
        return 150;
    }

    @Override public boolean checkAndTrigger() {
        gestureValid = false;
        return true;
    }

    @Override public void onGestureCancelled(boolean isSwitching) {
        gestureEnabled = true;
        if (!gestureValid || isSwitching) return;
        if (!travelBelowThreshold(VoidLeftClickGesture.FINGER_STILL_THRESHOLD)) return;
        CallbackBridge.sendMouseButton(MotionEvent.BUTTON_SECONDARY, true);
        CallbackBridge.sendMouseButton(MotionEvent.BUTTON_SECONDARY, false);
    }
}
