package git.artdeell.voidlauncher.game.input;

import git.artdeell.voidlauncher.game.ui.VoidGameView;

import android.view.MotionEvent;
import android.view.View;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.input.mouse.LeftClickGesture;


import git.artdeell.mojo.prefs.LauncherPreferences;

import git.artdeell.mojo.CallbackBridge;

public class VoidInGUIEventProcessor extends VoidTouchEventProcessor {
    public static final float FINGER_SCROLL_THRESHOLD = Tools.dpToPx(6);
    public static final float FINGER_STILL_THRESHOLD = Tools.dpToPx(5);
    private static final float TAP_SLOP_SQUARE_PX = Tools.dpToPx(2500);
    private final VoidTapDetector mSingleTapDetector;
    private View mTouchpad;
    private boolean mIsMouseDown = false;
    private float mStartX, mStartY;
    private boolean mHasMoveStart;
    private final VoidScroller mScroller = new VoidScroller(FINGER_SCROLL_THRESHOLD, CallbackBridge::sendScroll);

    public VoidInGUIEventProcessor(VoidGameView hostView) {
        super(hostView);
        mSingleTapDetector = new VoidTapDetector(1, VoidTapDetector.DETECTION_METHOD_BOTH, 300L, TAP_SLOP_SQUARE_PX);
    }

    @Override
    public boolean processTouchEvent(MotionEvent motionEvent) {
        boolean singleTap = mSingleTapDetector.onTouchEvent(motionEvent);

        switch (motionEvent.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                mTracker.startTracking(motionEvent);
                if(!touchpadDisplayed()) {
                    sendTouchCoordinates(motionEvent.getX(), motionEvent.getY());
                    setMoveStart(motionEvent, 0);
                }
                break;

            case MotionEvent.ACTION_MOVE:
                int pointerCount = motionEvent.getPointerCount();
                int pointerIndex = mTracker.trackEvent(motionEvent);
                if(pointerCount == 1 || LauncherPreferences.PREF_DISABLE_GESTURES) {
                    if(touchpadDisplayed()) {
                        applyMoveVector(mTracker.getMotionVector());
                    } else {
                        float mainPointerX = motionEvent.getX(pointerIndex);
                        float mainPointerY = motionEvent.getY(pointerIndex);
                        sendTouchCoordinates(mainPointerX, mainPointerY);

                        if(!mIsMouseDown) {
                            if(LauncherPreferences.PREF_DISABLE_GESTURES) {
                                enableMouse();
                            }else {
                                if (!hasStartedMoving()) setMoveStart(motionEvent, pointerIndex);
                                if(!LeftClickGesture.isFingerStill(mStartX, mStartY, mainPointerX, mainPointerY, FINGER_STILL_THRESHOLD))
                                    enableMouse();
                            }
                        }

                    }
                } else {
                    if (mIsMouseDown) disableMouse();
                    mScroller.performScroll(mTracker.getMotionVector());
                }
                break;

            case MotionEvent.ACTION_CANCEL:
                mSingleTapDetector.reset();
                // The cancelled stream has the same pointer/button cleanup as ACTION_UP.
            case MotionEvent.ACTION_UP:
                mScroller.resetScrollOvershoot();
                mTracker.cancelTracking();

                if(singleTap && !mIsMouseDown) CallbackBridge.performClick(MotionEvent.BUTTON_PRIMARY);

                if(mIsMouseDown) disableMouse();
                resetMove();
        }


        return true;
    }

    private boolean touchpadDisplayed() {
        return mTouchpad != null && mTouchpad.getVisibility() == View.VISIBLE;
    }

    public void setAbstractTouchpad(View touchpad) {
        mTouchpad = touchpad;
    }

    private void enableMouse() {
        CallbackBridge.sendMouseButton(MotionEvent.BUTTON_PRIMARY, true);
        mIsMouseDown = true;
    }

    private void disableMouse() {
        CallbackBridge.sendMouseButton(MotionEvent.BUTTON_PRIMARY, false);
        mIsMouseDown = false;
    }

    private void setMoveStart(MotionEvent event, int pointerIndex) {
        mStartX = event.getX(pointerIndex);
        mStartY = event.getY(pointerIndex);
        mHasMoveStart = true;
    }

    private void resetMove() {
        mStartX = mStartY = 0f;
        mHasMoveStart = false;
    }

    private boolean hasStartedMoving() {
        return mHasMoveStart;
    }

    @Override
    public void prepareForSwitching() {
        super.prepareForSwitching();
        mSingleTapDetector.reset();
        mScroller.resetScrollOvershoot();
        resetMove();
        if(mIsMouseDown) disableMouse();
    }
}
