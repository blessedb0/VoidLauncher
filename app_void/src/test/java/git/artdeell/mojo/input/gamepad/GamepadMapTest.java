package git.artdeell.mojo.input.gamepad;

import org.junit.Test;

import static org.junit.Assert.*;

public class GamepadMapTest {
    @Test
    public void rejectsIncompleteDeserializedMap() {
        assertFalse(new GamepadMap().isUsable());
    }

    @Test
    public void acceptsDefaultGameAndMenuMaps() {
        assertTrue(GamepadMap.getDefaultGameMap().isUsable());
        assertTrue(GamepadMap.getDefaultMenuMap().isUsable());
    }

    @Test
    public void rejectsEmptyOrOversizedKeycodeArrays() {
        GamepadMap empty = GamepadMap.getDefaultGameMap();
        empty.BUTTON_A.keycodes = new int[0];
        assertFalse(empty.isUsable());

        GamepadMap oversized = GamepadMap.getDefaultMenuMap();
        oversized.BUTTON_B.keycodes = new int[5];
        assertFalse(oversized.isUsable());
    }
}
