package git.artdeell.voidlauncher.controls.model;

import git.artdeell.mojo.input.CustomControls;
import git.artdeell.mojo.input.ControlDrawerData;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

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
        assertFalse(VoidControlLayoutSanitizer.isSaneProperties(
                new int[5], 50f, 50f, 1f, 0f, 0f, "0", "0"));
        assertFalse(VoidControlLayoutSanitizer.isSaneProperties(
                new int[4], 50f, 50f, Float.NaN, 0f, 0f, "0", "0"));
        assertFalse(VoidControlLayoutSanitizer.isSaneProperties(
                new int[4], Float.POSITIVE_INFINITY, 50f, 1f, 0f, 0f, "0", "0"));
        assertFalse(VoidControlLayoutSanitizer.isSaneProperties(
                new int[4], 50f, 50f, 1f, 129f, 0f, "0", "0"));
        assertTrue(VoidControlLayoutSanitizer.isSaneProperties(
                new int[4], 50f, 50f, 1f, 0f, 0f, "0", "0"));
    }

    @Test
    public void recognizesMissingDrawerOrientationAsInvalid() {
        assertFalse(VoidControlLayoutSanitizer.isValidDrawerOrientation(null));
        assertTrue(VoidControlLayoutSanitizer.isValidDrawerOrientation(
                ControlDrawerData.Orientation.LEFT));
    }

    @Test
    public void trimsOversizedControlCollections() {
        List<Integer> entries = new ArrayList<>();
        for (int i = 0; i < 300; i++) entries.add(i);

        assertTrue(VoidControlLayoutSanitizer.trimList(entries, 256));
        assertEquals(256, entries.size());
        assertEquals(Integer.valueOf(255), entries.get(255));
    }

    @Test
    public void acceptsNullAsNoOp() {
        assertFalse(VoidControlLayoutSanitizer.sanitizeLayout(null));
    }
}
