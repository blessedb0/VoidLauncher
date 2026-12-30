package git.artdeell.voidlauncher.game.input;

import android.os.Handler;
import android.view.MotionEvent;

import git.artdeell.mojo.CallbackBridge;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.prefs.LauncherPreferences;

/** VOID implementation of the long-press primary-click gesture. */
public final class VoidLeftClickGesture extends VoidDistanceGesture {
    public static final int FINGER_STILL_THRESHOLD = (int) Tools.dpToPx(9);
    private boolean mouseActivated;

    public VoidLeftClickGesture(Handler handler) {
        super(handler);
    }

    @Override protected void onGestureSubmitted() { }

    @Override protected boolean shouldSubmitGesture() {
        return true;
    }

    @Override protected int getGestureDelay() {
        return LauncherPreferences.PREF_LONGPRESS_TRIGGER;
    }

    @Override public boolean checkAndTrigger() {
        if (travelBelowThreshold(FINGER_STILL_THRESHOLD)) {
            CallbackBridge.sendMouseButton(MotionEvent.BUTTON_PRIMARY, true);
            mouseActivated = true;
        }
        return true;
    }

    @Override public void onGestureCancelled(boolean isSwitching) {
        if (mouseActivated) {
            CallbackBridge.sendMouseButton(MotionEvent.BUTTON_PRIMARY, false);
            mouseActivated = false;
        }
    }

    public static boolean isFingerStill(float startX, float startY,
                                        float endX, float endY, float threshold) {
        return Math.hypot(endX - startX, endY - startY) <= threshold;
    }
}
