package git.artdeell.voidlauncher.game.input;

import git.artdeell.voidlauncher.game.ui.VoidGameView;

import android.view.MotionEvent;

import androidx.annotation.CallSuper;

import git.artdeell.mojo.game.platform.Platform;
import git.artdeell.mojo.input.mouse.PointerTracker;
import git.artdeell.mojo.prefs.LauncherPreferences;

public abstract class VoidTouchEventProcessor {
    protected final PointerTracker mTracker = new PointerTracker();
    private final VoidGameView mHostView;
    public VoidTouchEventProcessor(VoidGameView hostView) {
        mHostView = hostView;
    }

    protected void sendTouchCoordinates(float x, float y) {
        Platform.cursorX = x / mHostView.getCursorRatioX();
        Platform.cursorY = y / mHostView.getCursorRatioY();
        Platform.sendCursorPosition();
    }

    protected void applyMoveVector(float[] vector) {
        applyMoveVector(vector[0], vector[1]);
    }

    protected void applyMoveVector(float x, float y) {
        Platform.cursorX += x * LauncherPreferences.PREF_MOUSESPEED;
        Platform.cursorY += y * LauncherPreferences.PREF_MOUSESPEED;
        Platform.sendCursorPosition();
    }

    @CallSuper
    public void prepareForSwitching() {
        // Ensure that the tracker is in a cold start state when the processor stops being used
        mTracker.cancelTracking();
    }

    abstract public boolean processTouchEvent(MotionEvent motionEvent);
}
