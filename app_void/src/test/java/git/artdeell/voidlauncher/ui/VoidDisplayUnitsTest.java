package git.artdeell.voidlauncher.ui;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidDisplayUnitsTest {
    @Test
    public void convertsDensityUnits() {
        assertEquals(24.0f, VoidDisplayUnits.dpToPx(12.0f, 2.0f), 0.0f);
        assertEquals(12.0f, VoidDisplayUnits.pxToDp(24.0f, 2.0f), 0.0f);
    }

    @Test
    public void calculatesKeyboardTranslationFromVisibleViewport() {
        assertEquals(0, VoidDisplayUnits.getTranslationFromCursorY(400, 800, 300, 12));
        assertEquals(212, VoidDisplayUnits.getTranslationFromCursorY(700, 800, 300, 12));
        assertEquals(300, VoidDisplayUnits.getTranslationFromCursorY(1200, 800, 300, 12));
    }

    @Test
    public void roundsScaledResolutionDownToEvenPixels() {
        assertEquals(800, VoidDisplayUnits.getDisplayFriendlyResolution(1001, 0.8f));
        assertEquals(640, VoidDisplayUnits.getDisplayFriendlyResolution(640, 1.0f));
        assertEquals(798, VoidDisplayUnits.getDisplayFriendlyResolution(999, 0.8f));
    }
}
