package git.artdeell.voidlauncher.controls.model;

import git.artdeell.mojo.input.ControlData;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class VoidControlDataLazyInitializationTest {
    @Test
    public void modelConstructionDoesNotInitializeAndroidDisplayState() {
        ControlData control = new ControlData("test", new int[]{29});

        assertEquals("test", control.name);
        assertTrue(control.containsKeycode(29));
    }
}
