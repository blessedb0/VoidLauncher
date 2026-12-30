package git.artdeell.voidlauncher.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class VoidTextTest {
    @Test
    public void validatesStringsWithoutTreatingWhitespaceAsEmpty() {
        assertFalse(VoidText.isValidString(null));
        assertFalse(VoidText.isValidString(""));
        assertTrue(VoidText.isValidString(" "));
        assertTrue(VoidText.isValidString("VOID"));
    }

    @Test
    public void convertsInvalidStringsToNull() {
        assertNull(VoidText.validOrNullString(null));
        assertNull(VoidText.validOrNullString(""));
        assertEquals("VOID", VoidText.validOrNullString("VOID"));
    }

    @Test
    public void extractsTextBetweenMarkerAndTerminator() {
        assertEquals("1.21.1", VoidText.extractUntilCharacter(
                "version=1.21.1;loader=fabric", "version=", ';'));
        assertNull(VoidText.extractUntilCharacter("no marker", "version=", ';'));
        assertNull(VoidText.extractUntilCharacter("version=1.21.1", "version=", ';'));
    }
}
