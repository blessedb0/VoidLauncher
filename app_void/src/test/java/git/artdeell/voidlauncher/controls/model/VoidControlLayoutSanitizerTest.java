package git.artdeell.voidlauncher.controls.model;

import git.artdeell.mojo.input.CustomControls;

import org.junit.Test;

import static org.junit.Assert.*;

public class VoidControlLayoutSanitizerTest {
    @Test
    public void normalizesMissingCollections() {
        CustomControls controls = new CustomControls();
        controls.mControlDataList = null;
        controls.mDrawerDataList = null;
        controls.mJoystickDataList = null;

        assertTrue(VoidControlLayoutSanitizer.sanitizeLayout(controls));
        assertNotNull(controls.mControlDataList);
        assertNotNull(controls.mDrawerDataList);
        assertNotNull(controls.mJoystickDataList);
    }

    @Test
    public void removesNullEntriesFromAllCollections() {
        CustomControls controls = new CustomControls();
        controls.mControlDataList.add(null);
        controls.mDrawerDataList.add(null);
        controls.mJoystickDataList.add(null);

        assertTrue(VoidControlLayoutSanitizer.sanitizeLayout(controls));
        assertTrue(controls.mControlDataList.isEmpty());
        assertTrue(controls.mDrawerDataList.isEmpty());
        assertTrue(controls.mJoystickDataList.isEmpty());
    }

    @Test
    public void acceptsNullAsNoOp() {
        assertFalse(VoidControlLayoutSanitizer.sanitizeLayout(null));
    }
}
