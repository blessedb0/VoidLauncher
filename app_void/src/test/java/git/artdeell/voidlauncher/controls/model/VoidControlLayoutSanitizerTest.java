package git.artdeell.voidlauncher.controls.model;

import git.artdeell.mojo.input.CustomControls;
import git.artdeell.mojo.input.ControlData;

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
    public void rejectsOversizedKeycodeArraysAndNonFiniteProperties() {
        CustomControls controls = new CustomControls();
        ControlData oversizedKeys = new ControlData();
        oversizedKeys.keycodes = new int[5];
        controls.mControlDataList.add(oversizedKeys);

        ControlData invalidOpacity = new ControlData();
        invalidOpacity.opacity = Float.NaN;
        controls.mControlDataList.add(invalidOpacity);

        assertTrue(VoidControlLayoutSanitizer.sanitizeLayout(controls));
        assertTrue(controls.mControlDataList.isEmpty());
    }

    @Test
    public void acceptsNullAsNoOp() {
        assertFalse(VoidControlLayoutSanitizer.sanitizeLayout(null));
    }
}
