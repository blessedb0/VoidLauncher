package git.artdeell.mojo.input;

import org.junit.Test;

import static org.junit.Assert.*;

public class LayoutSanitizerTest {
    @Test
    public void restoresMissingCollectionsFromMalformedLayout() {
        CustomControls controls = new CustomControls();
        controls.mControlDataList = null;
        controls.mDrawerDataList = null;
        controls.mJoystickDataList = null;

        assertTrue(LayoutSanitizer.sanitizeLayout(controls));
        assertNotNull(controls.mControlDataList);
        assertNotNull(controls.mDrawerDataList);
        assertNotNull(controls.mJoystickDataList);
        assertTrue(controls.mControlDataList.isEmpty());
        assertTrue(controls.mDrawerDataList.isEmpty());
        assertTrue(controls.mJoystickDataList.isEmpty());
    }

    @Test
    public void removesNullEntriesWithoutCrashing() {
        CustomControls controls = new CustomControls();
        controls.mControlDataList.add(null);
        controls.mDrawerDataList.add(null);
        controls.mJoystickDataList.add(null);

        assertTrue(LayoutSanitizer.sanitizeLayout(controls));
        assertTrue(controls.mControlDataList.isEmpty());
        assertTrue(controls.mDrawerDataList.isEmpty());
        assertTrue(controls.mJoystickDataList.isEmpty());
    }

    @Test
    public void nullLayoutIsANoOp() {
        assertFalse(LayoutSanitizer.sanitizeLayout(null));
    }
}
