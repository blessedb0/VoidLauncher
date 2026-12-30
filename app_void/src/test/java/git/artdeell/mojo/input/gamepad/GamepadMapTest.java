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
}
