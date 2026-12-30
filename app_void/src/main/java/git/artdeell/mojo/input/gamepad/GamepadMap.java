package git.artdeell.mojo.input.gamepad;

import android.view.KeyEvent;

public class GamepadMap {


    public static final short MOUSE_SCROLL_DOWN = -1;
    public static final short MOUSE_SCROLL_UP = -2;
    // Made mouse keycodes their own specials because managing special keycodes above 0
    // proved to be complicated
    public static final short MOUSE_LEFT = -3;
    public static final short MOUSE_MIDDLE = -4;
    public static final short MOUSE_RIGHT = -5;
    // Workaround, because GLFW_KEY_UNKNOWN and GLFW_MOUSE_BUTTON_LEFT are both 0
    public static final short UNSPECIFIED = -6;

    /*
    This class is just here to store the mapping
    can be modified to create re-mappable controls I guess

    Be warned, you should define ALL keys if you want to avoid a non defined exception
   */

    public GamepadButton BUTTON_A, BUTTON_B, BUTTON_X, BUTTON_Y, BUTTON_START, BUTTON_SELECT,
                         TRIGGER_RIGHT, TRIGGER_LEFT, SHOULDER_RIGHT, SHOULDER_LEFT, THUMBSTICK_RIGHT,
                         THUMBSTICK_LEFT, DPAD_UP, DPAD_DOWN, DPAD_RIGHT, DPAD_LEFT;

    public GamepadEmulatedButton DIRECTION_FORWARD, DIRECTION_BACKWARD, DIRECTION_RIGHT, DIRECTION_LEFT;

    /*
     * Sets all buttons to a not pressed state, sending an input if needed
     */
    public void resetPressedState() {
        reset(BUTTON_A);
        reset(BUTTON_B);
        reset(BUTTON_X);
        reset(BUTTON_Y);
        reset(BUTTON_START);
        reset(BUTTON_SELECT);
        reset(TRIGGER_LEFT);
        reset(TRIGGER_RIGHT);
        reset(SHOULDER_LEFT);
        reset(SHOULDER_RIGHT);
        reset(THUMBSTICK_LEFT);
        reset(THUMBSTICK_RIGHT);
        reset(DPAD_UP);
        reset(DPAD_RIGHT);
        reset(DPAD_DOWN);
        reset(DPAD_LEFT);
        reset(DIRECTION_FORWARD);
        reset(DIRECTION_BACKWARD);
        reset(DIRECTION_RIGHT);
        reset(DIRECTION_LEFT);
    }

    private static void reset(GamepadEmulatedButton button) {
        if (button != null) button.resetButtonState();
    }

    private static boolean hasKeycodes(GamepadEmulatedButton button) {
        return button != null && button.keycodes != null
                && button.keycodes.length > 0 && button.keycodes.length <= 4;
    }

    /** Returns false for partially deserialized maps that cannot safely process input. */
    public boolean isUsable() {
        return hasKeycodes(BUTTON_A) && hasKeycodes(BUTTON_B)
                && hasKeycodes(BUTTON_X) && hasKeycodes(BUTTON_Y)
                && hasKeycodes(BUTTON_START) && hasKeycodes(BUTTON_SELECT)
                && hasKeycodes(TRIGGER_LEFT) && hasKeycodes(TRIGGER_RIGHT)
                && hasKeycodes(SHOULDER_LEFT) && hasKeycodes(SHOULDER_RIGHT)
                && hasKeycodes(THUMBSTICK_LEFT) && hasKeycodes(THUMBSTICK_RIGHT)
                && hasKeycodes(DPAD_UP) && hasKeycodes(DPAD_DOWN)
                && hasKeycodes(DPAD_LEFT) && hasKeycodes(DPAD_RIGHT)
                && hasKeycodes(DIRECTION_FORWARD) && hasKeycodes(DIRECTION_BACKWARD)
                && hasKeycodes(DIRECTION_LEFT) && hasKeycodes(DIRECTION_RIGHT);
    }

    private static GamepadMap createAndInitializeButtons() {
        GamepadMap gamepadMap = new GamepadMap();
        gamepadMap.BUTTON_A = new GamepadButton();
        gamepadMap.BUTTON_B = new GamepadButton();
        gamepadMap.BUTTON_X = new GamepadButton();
        gamepadMap.BUTTON_Y = new GamepadButton();

        gamepadMap.BUTTON_START = new GamepadButton();
        gamepadMap.BUTTON_SELECT = new GamepadButton();

        gamepadMap.TRIGGER_RIGHT = new GamepadButton();
        gamepadMap.TRIGGER_LEFT = new GamepadButton();

        gamepadMap.SHOULDER_RIGHT = new GamepadButton();
        gamepadMap.SHOULDER_LEFT = new GamepadButton();

        gamepadMap.DIRECTION_FORWARD = new GamepadEmulatedButton();
        gamepadMap.DIRECTION_BACKWARD = new GamepadEmulatedButton();
        gamepadMap.DIRECTION_RIGHT = new GamepadEmulatedButton();
        gamepadMap.DIRECTION_LEFT = new GamepadEmulatedButton();

        gamepadMap.THUMBSTICK_RIGHT = new GamepadButton();
        gamepadMap.THUMBSTICK_LEFT = new GamepadButton();

        gamepadMap.DPAD_UP = new GamepadButton();
        gamepadMap.DPAD_RIGHT = new GamepadButton();
        gamepadMap.DPAD_DOWN = new GamepadButton();
        gamepadMap.DPAD_LEFT = new GamepadButton();
        return gamepadMap;
    }

    /*
     * Returns a pre-done mapping used when the mouse is grabbed by the game.
     */
    public static GamepadMap getDefaultGameMap(){
        GamepadMap gameMap = GamepadMap.createEmptyMap();

        gameMap.BUTTON_A.keycodes[0] = KeyEvent.KEYCODE_SPACE;
        gameMap.BUTTON_B.keycodes[0] = KeyEvent.KEYCODE_Q;
        gameMap.BUTTON_X.keycodes[0] = KeyEvent.KEYCODE_E;
        gameMap.BUTTON_Y.keycodes[0] = KeyEvent.KEYCODE_F;

        gameMap.DIRECTION_FORWARD.keycodes[0] = KeyEvent.KEYCODE_W;
        gameMap.DIRECTION_BACKWARD.keycodes[0] = KeyEvent.KEYCODE_S;
        gameMap.DIRECTION_RIGHT.keycodes[0] = KeyEvent.KEYCODE_D;
        gameMap.DIRECTION_LEFT.keycodes[0] = KeyEvent.KEYCODE_A;

        gameMap.DPAD_UP.keycodes[0] = KeyEvent.KEYCODE_SHIFT_LEFT;
        gameMap.DPAD_DOWN.keycodes[0] = KeyEvent.KEYCODE_O;    //For mods ?
        gameMap.DPAD_RIGHT.keycodes[0] = KeyEvent.KEYCODE_K;   //For mods ?
        gameMap.DPAD_LEFT.keycodes[0] = KeyEvent.KEYCODE_J;    //For mods ?

        gameMap.SHOULDER_LEFT.keycodes[0] = GamepadMap.MOUSE_SCROLL_UP;
        gameMap.SHOULDER_RIGHT.keycodes[0] = GamepadMap.MOUSE_SCROLL_DOWN;

        gameMap.TRIGGER_LEFT.keycodes[0] = GamepadMap.MOUSE_RIGHT;
        gameMap.TRIGGER_RIGHT.keycodes[0] = GamepadMap.MOUSE_LEFT;

        gameMap.THUMBSTICK_LEFT.keycodes[0] = KeyEvent.KEYCODE_CTRL_LEFT;
        gameMap.THUMBSTICK_RIGHT.keycodes[0] = KeyEvent.KEYCODE_SHIFT_LEFT;
        gameMap.THUMBSTICK_RIGHT.isToggleable = true;

        gameMap.BUTTON_START.keycodes[0] = KeyEvent.KEYCODE_ESCAPE;
        gameMap.BUTTON_SELECT.keycodes[0] = KeyEvent.KEYCODE_TAB;

        return gameMap;
    }

    /*
     * Returns a pre-done mapping used when the mouse is NOT grabbed by the game.
     */
    public static GamepadMap getDefaultMenuMap(){
        GamepadMap menuMap = GamepadMap.createEmptyMap();

        menuMap.BUTTON_A.keycodes[0] = GamepadMap.MOUSE_LEFT;
        menuMap.BUTTON_B.keycodes[0] = KeyEvent.KEYCODE_ESCAPE;
        menuMap.BUTTON_X.keycodes[0] = GamepadMap.MOUSE_RIGHT;
        {
            int[] keycodes = menuMap.BUTTON_Y.keycodes;
            keycodes[0] = KeyEvent.KEYCODE_SHIFT_LEFT;
            keycodes[1] = GamepadMap.MOUSE_RIGHT;
        }

        {
            int[] keycodes = menuMap.DIRECTION_FORWARD.keycodes;
            keycodes[0] = keycodes[1] = keycodes[2] = keycodes[3] = GamepadMap.MOUSE_SCROLL_UP;
        }
        {
            int[] keycodes = menuMap.DIRECTION_BACKWARD.keycodes;
            keycodes[0] = keycodes[1] = keycodes[2] = keycodes[3] = GamepadMap.MOUSE_SCROLL_DOWN;
        }

        menuMap.DPAD_DOWN.keycodes[0] = KeyEvent.KEYCODE_O; //For mods ?
        menuMap.DPAD_RIGHT.keycodes[0] = KeyEvent.KEYCODE_K; //For mods ?
        menuMap.DPAD_LEFT.keycodes[0] = KeyEvent.KEYCODE_J; //For mods ?

        menuMap.SHOULDER_LEFT.keycodes[0] = GamepadMap.MOUSE_SCROLL_UP;
        menuMap.SHOULDER_RIGHT.keycodes[0] = GamepadMap.MOUSE_SCROLL_DOWN;

        menuMap.BUTTON_SELECT.keycodes[0] = KeyEvent.KEYCODE_ESCAPE;

        return menuMap;
    }

    /*
     * Returns all GamepadEmulatedButtons of the controller key map.
     */
    public GamepadEmulatedButton[] getButtons(){
        return new GamepadEmulatedButton[]{ BUTTON_A, BUTTON_B, BUTTON_X, BUTTON_Y,
                                    BUTTON_SELECT, BUTTON_START,
                                    TRIGGER_LEFT, TRIGGER_RIGHT,
                                    SHOULDER_LEFT, SHOULDER_RIGHT,
                                    THUMBSTICK_LEFT, THUMBSTICK_RIGHT,
                                    DPAD_UP, DPAD_RIGHT, DPAD_DOWN, DPAD_LEFT,
                                    DIRECTION_FORWARD, DIRECTION_BACKWARD,
                                    DIRECTION_LEFT, DIRECTION_RIGHT};
    }

    /*
     * Returns an pre-initialized GamepadMap with only empty keycodes
     */
    @SuppressWarnings("unused") public static GamepadMap createEmptyMap(){
        GamepadMap emptyMap = createAndInitializeButtons();
        for(GamepadEmulatedButton button : emptyMap.getButtons())
            button.keycodes = new int[] {UNSPECIFIED, UNSPECIFIED, UNSPECIFIED, UNSPECIFIED};
        return emptyMap;
    }

    public static String[] getSpecialKeycodeNames() {
        return new String[] {"UNSPECIFIED", "MOUSE_RIGHT", "MOUSE_MIDDLE", "MOUSE_LEFT", "SCROLL_UP", "SCROLL_DOWN"};
    }
}
