package git.artdeell.voidlauncher.controls.model;

import android.graphics.Point;
import android.view.KeyEvent;

import git.artdeell.mojo.LwjglGlfwKeycode;

import org.junit.Test;

import static org.junit.Assert.*;

public class VoidControlLayoutConverterTest {
    @Test
    public void mapsKnownGlfwKeysToAndroidKeycodes() {
        assertEquals(KeyEvent.KEYCODE_A,
                VoidControlLayoutConverter.keyCodeFromGLFW(LwjglGlfwKeycode.GLFW_KEY_A));
        assertEquals(KeyEvent.KEYCODE_SPACE,
                VoidControlLayoutConverter.keyCodeFromGLFW(LwjglGlfwKeycode.GLFW_KEY_SPACE));
        assertEquals(KeyEvent.KEYCODE_ESCAPE,
                VoidControlLayoutConverter.keyCodeFromGLFW(LwjglGlfwKeycode.GLFW_KEY_ESCAPE));
    }

    @Test
    public void mapsUnknownGlfwKeysToUnknownAndroidKeycode() {
        assertEquals(KeyEvent.KEYCODE_UNKNOWN,
                VoidControlLayoutConverter.keyCodeFromGLFW(Integer.MAX_VALUE));
    }

    @Test
    public void preservesNonPositiveSpecialKeycodesDuringArrayConversion() {
        int[] keycodes = {LwjglGlfwKeycode.GLFW_KEY_A, 0, -1};
        VoidControlLayoutConverter.convertKeycodes(keycodes);

        assertEquals(KeyEvent.KEYCODE_A, keycodes[0]);
        assertEquals(0, keycodes[1]);
        assertEquals(-1, keycodes[2]);
    }
}
