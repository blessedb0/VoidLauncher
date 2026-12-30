package git.artdeell.voidlauncher.input;

import android.view.KeyEvent;

import git.artdeell.voidruntime.VoidRuntimeBridge;

import java.util.Arrays;

/** VOID-owned Android-to-LWJGL key index mapping. */
public final class VoidKeycodeMapper {
    private static final int KEYCODE_COUNT = 106;
    private static final int[] ANDROID_KEYCODES = new int[KEYCODE_COUNT];
    private static String[] androidKeyNames;
    private static int nextIndex;

    static {
        add(KeyEvent.KEYCODE_UNKNOWN);
        add(KeyEvent.KEYCODE_BACK);
        add(KeyEvent.KEYCODE_0);
        add(KeyEvent.KEYCODE_1);
        add(KeyEvent.KEYCODE_2);
        add(KeyEvent.KEYCODE_3);
        add(KeyEvent.KEYCODE_4);
        add(KeyEvent.KEYCODE_5);
        add(KeyEvent.KEYCODE_6);
        add(KeyEvent.KEYCODE_7);
        add(KeyEvent.KEYCODE_8);
        add(KeyEvent.KEYCODE_9);
        add(KeyEvent.KEYCODE_POUND);
        add(KeyEvent.KEYCODE_DPAD_UP);
        add(KeyEvent.KEYCODE_DPAD_DOWN);
        add(KeyEvent.KEYCODE_DPAD_LEFT);
        add(KeyEvent.KEYCODE_DPAD_RIGHT);
        add(KeyEvent.KEYCODE_A);
        add(KeyEvent.KEYCODE_B);
        add(KeyEvent.KEYCODE_C);
        add(KeyEvent.KEYCODE_D);
        add(KeyEvent.KEYCODE_E);
        add(KeyEvent.KEYCODE_F);
        add(KeyEvent.KEYCODE_G);
        add(KeyEvent.KEYCODE_H);
        add(KeyEvent.KEYCODE_I);
        add(KeyEvent.KEYCODE_J);
        add(KeyEvent.KEYCODE_K);
        add(KeyEvent.KEYCODE_L);
        add(KeyEvent.KEYCODE_M);
        add(KeyEvent.KEYCODE_N);
        add(KeyEvent.KEYCODE_O);
        add(KeyEvent.KEYCODE_P);
        add(KeyEvent.KEYCODE_Q);
        add(KeyEvent.KEYCODE_R);
        add(KeyEvent.KEYCODE_S);
        add(KeyEvent.KEYCODE_T);
        add(KeyEvent.KEYCODE_U);
        add(KeyEvent.KEYCODE_V);
        add(KeyEvent.KEYCODE_W);
        add(KeyEvent.KEYCODE_X);
        add(KeyEvent.KEYCODE_Y);
        add(KeyEvent.KEYCODE_Z);
        add(KeyEvent.KEYCODE_COMMA);
        add(KeyEvent.KEYCODE_PERIOD);
        add(KeyEvent.KEYCODE_ALT_LEFT);
        add(KeyEvent.KEYCODE_ALT_RIGHT);
        add(KeyEvent.KEYCODE_SHIFT_LEFT);
        add(KeyEvent.KEYCODE_SHIFT_RIGHT);
        add(KeyEvent.KEYCODE_TAB);
        add(KeyEvent.KEYCODE_SPACE);
        add(KeyEvent.KEYCODE_ENTER);
        add(KeyEvent.KEYCODE_DEL);
        add(KeyEvent.KEYCODE_GRAVE);
        add(KeyEvent.KEYCODE_MINUS);
        add(KeyEvent.KEYCODE_EQUALS);
        add(KeyEvent.KEYCODE_LEFT_BRACKET);
        add(KeyEvent.KEYCODE_RIGHT_BRACKET);
        add(KeyEvent.KEYCODE_BACKSLASH);
        add(KeyEvent.KEYCODE_SEMICOLON);
        add(KeyEvent.KEYCODE_APOSTROPHE);
        add(KeyEvent.KEYCODE_SLASH);
        add(KeyEvent.KEYCODE_AT);
        add(KeyEvent.KEYCODE_PLUS);
        add(KeyEvent.KEYCODE_PAGE_UP);
        add(KeyEvent.KEYCODE_PAGE_DOWN);
        add(KeyEvent.KEYCODE_ESCAPE);
        add(KeyEvent.KEYCODE_CTRL_LEFT);
        add(KeyEvent.KEYCODE_CTRL_RIGHT);
        add(KeyEvent.KEYCODE_CAPS_LOCK);
        add(KeyEvent.KEYCODE_BREAK);
        add(KeyEvent.KEYCODE_MOVE_HOME);
        add(KeyEvent.KEYCODE_MOVE_END);
        add(KeyEvent.KEYCODE_INSERT);
        add(KeyEvent.KEYCODE_F1);
        add(KeyEvent.KEYCODE_F2);
        add(KeyEvent.KEYCODE_F3);
        add(KeyEvent.KEYCODE_F4);
        add(KeyEvent.KEYCODE_F5);
        add(KeyEvent.KEYCODE_F6);
        add(KeyEvent.KEYCODE_F7);
        add(KeyEvent.KEYCODE_F8);
        add(KeyEvent.KEYCODE_F9);
        add(KeyEvent.KEYCODE_F10);
        add(KeyEvent.KEYCODE_F11);
        add(KeyEvent.KEYCODE_F12);
        add(KeyEvent.KEYCODE_NUM_LOCK);
        add(KeyEvent.KEYCODE_NUMPAD_0);
        add(KeyEvent.KEYCODE_NUMPAD_1);
        add(KeyEvent.KEYCODE_NUMPAD_2);
        add(KeyEvent.KEYCODE_NUMPAD_3);
        add(KeyEvent.KEYCODE_NUMPAD_4);
        add(KeyEvent.KEYCODE_NUMPAD_5);
        add(KeyEvent.KEYCODE_NUMPAD_6);
        add(KeyEvent.KEYCODE_NUMPAD_7);
        add(KeyEvent.KEYCODE_NUMPAD_8);
        add(KeyEvent.KEYCODE_NUMPAD_9);
        add(KeyEvent.KEYCODE_NUMPAD_DIVIDE);
        add(KeyEvent.KEYCODE_NUMPAD_MULTIPLY);
        add(KeyEvent.KEYCODE_NUMPAD_SUBTRACT);
        add(KeyEvent.KEYCODE_NUMPAD_ADD);
        add(KeyEvent.KEYCODE_NUMPAD_DOT);
        add(KeyEvent.KEYCODE_NUMPAD_COMMA);
        add(KeyEvent.KEYCODE_NUMPAD_ENTER);
        add(KeyEvent.KEYCODE_NUMPAD_EQUALS);
    }

    private VoidKeycodeMapper() {
    }

    private static void add(int androidKeyCode) {
        if (nextIndex >= ANDROID_KEYCODES.length) {
            throw new ExceptionInInitializerError("VOID keycode mapping exceeds declared capacity");
        }
        ANDROID_KEYCODES[nextIndex++] = androidKeyCode;
    }

    public static String[] generateKeyNames() {
        if (androidKeyNames == null) {
            androidKeyNames = new String[nextIndex];
            for (int i = 0; i < nextIndex; i++) {
                androidKeyNames[i] = KeyEvent.keyCodeToString(ANDROID_KEYCODES[i])
                        .replace("KEYCODE_", "");
            }
        }
        return androidKeyNames.clone();
    }

    public static void executeKeyIndex(int index) {
        VoidRuntimeBridge.sendKeyPress(getValueByIndex(index));
    }

    public static int getValueByIndex(int index) {
        if (index < 0 || index >= nextIndex) return ANDROID_KEYCODES[0];
        return ANDROID_KEYCODES[index];
    }

    public static int getIndexByValue(int androidKeyCode) {
        int index = Arrays.binarySearch(ANDROID_KEYCODES, 0, nextIndex, androidKeyCode);
        return index < 1 ? 0 : index;
    }
}
