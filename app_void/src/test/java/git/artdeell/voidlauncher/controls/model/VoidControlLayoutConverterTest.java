package git.artdeell.voidlauncher.controls.model;

import android.graphics.Point;
import android.view.KeyEvent;

import git.artdeell.mojo.LwjglGlfwKeycode;

import org.junit.Test;

import static org.junit.Assert.*;

public class VoidControlLayoutConverterTest {

    @Test
    public void rejectsNonObjectLayoutRoots() {
        try {
            VoidControlLayoutConverter.internalLoad(new Point(1920, 1080), "[]");
            fail("Expected a non-object root to be rejected");
        } catch (com.google.gson.JsonSyntaxException expected) {
            assertTrue(expected.getMessage().contains("root"));
        }
    }

    @Test
    public void rejectsMalformedVersionValues() {
        try {
            VoidControlLayoutConverter.internalLoad(
                    new Point(1920, 1080), "{\\"version\\":\\"invalid\\"}");
            fail("Expected malformed version to be rejected");
        } catch (com.google.gson.JsonSyntaxException expected) {
            assertTrue(expected.getMessage().contains("version"));
        }
    }

    @Test
    public void rejectsLayoutsNewerThanSupportedSchema() {
        try {
            VoidControlLayoutConverter.internalLoad(
                    new Point(1920, 1080), "{\\"version\\":10}");
            fail("Expected a newer layout schema to be rejected");
        } catch (com.google.gson.JsonSyntaxException expected) {
            assertTrue(expected.getMessage().contains("too new"));
        }
    }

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
