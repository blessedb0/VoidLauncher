package git.artdeell.voidlauncher.input;

import android.view.Choreographer;
import android.view.KeyEvent;

import git.artdeell.voidruntime.VoidRuntimeBridge;

/** VOID-owned Android input state and event dispatch for the active game platform. */
public final class VoidInputBridge {
    private static volatile boolean holdingAlt;
    private static volatile boolean holdingCapsLock;
    private static volatile boolean holdingControl;
    private static volatile boolean holdingNumLock;
    private static volatile boolean holdingShift;

    private VoidInputBridge() {
    }

    public static void performClick(int button) {
        double originalX = VoidRuntimeBridge.getCursorX();
        double originalY = VoidRuntimeBridge.getCursorY();
        VoidRuntimeBridge.sendMouseButtonEvent(button, 1, getCurrentModifiers());
        Choreographer.getInstance().postFrameCallbackDelayed(frameTimeNanos -> {
            VoidRuntimeBridge.setCursorPosition(originalX, originalY);
            VoidRuntimeBridge.sendMouseButtonEvent(button, 0, getCurrentModifiers());
        }, 33L);
    }

    public static void sendKeyPress(int keyCode) {
        int modifiers = getCurrentModifiers();
        VoidRuntimeBridge.sendKeyEvent(keyCode, true, modifiers);
        VoidRuntimeBridge.sendKeyEvent(keyCode, false, getCurrentModifiers());
    }

    public static void sendMouseButton(int button, boolean pressed) {
        sendMouseKeycode(button, getCurrentModifiers(), pressed);
    }

    public static void sendMouseKeycode(int button, int modifiers, boolean pressed) {
        VoidRuntimeBridge.sendMouseButtonEvent(button, pressed ? 1 : 0, modifiers);
    }

    public static void sendScroll(double xOffset, double yOffset) {
        VoidRuntimeBridge.sendScrollEvent(xOffset, yOffset);
    }

    public static int getCurrentModifiers() {
        int modifiers = 0;
        if (holdingAlt) modifiers |= VoidInputModifiers.ALT;
        if (holdingCapsLock) modifiers |= VoidInputModifiers.CAPS_LOCK;
        if (holdingControl) modifiers |= VoidInputModifiers.CONTROL;
        if (holdingNumLock) modifiers |= VoidInputModifiers.NUM_LOCK;
        if (holdingShift) modifiers |= VoidInputModifiers.SHIFT;
        return modifiers;
    }

    public static void setModifiers(KeyEvent event) {
        if (event == null) return;
        holdingAlt = event.isAltPressed();
        holdingCapsLock = event.isCapsLockOn();
        holdingControl = event.isCtrlPressed();
        holdingNumLock = event.isNumLockOn();
        holdingShift = event.isShiftPressed();
    }

    public static void setModifier(int keyCode, boolean pressed) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_SHIFT_LEFT:
            case KeyEvent.KEYCODE_SHIFT_RIGHT:
                holdingShift = pressed;
                break;
            case KeyEvent.KEYCODE_CTRL_LEFT:
            case KeyEvent.KEYCODE_CTRL_RIGHT:
                holdingControl = pressed;
                break;
            case KeyEvent.KEYCODE_ALT_LEFT:
            case KeyEvent.KEYCODE_ALT_RIGHT:
                holdingAlt = pressed;
                break;
            case KeyEvent.KEYCODE_CAPS_LOCK:
                holdingCapsLock = pressed;
                break;
            case KeyEvent.KEYCODE_NUM_LOCK:
                holdingNumLock = pressed;
                break;
            default:
                break;
        }
    }
}
