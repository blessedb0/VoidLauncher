package git.artdeell.voidlauncher.controls.ui;

import org.junit.Test;
import static org.junit.Assert.*;

public class VoidControlFileNamePolicyTest {
    @Test public void removesJsonSuffixWithoutChangingNameCase() {
        assertEquals("My Layout", VoidControlFileNamePolicy.sanitize("My Layout.JSON"));
    }

    @Test public void replacesPathSeparatorsAndUnsafeCharacters() {
        assertEquals(".._secret", VoidControlFileNamePolicy.sanitize("../secret"));
        assertEquals("layout_name", VoidControlFileNamePolicy.sanitize("layout\\name"));
    }

    @Test public void normalizesUnicodeAndPreservesLetters() {
        assertEquals("Café", VoidControlFileNamePolicy.sanitize("Cafe\u0301"));
    }

    @Test public void rejectsEmptyAndDotOnlyNames() {
        assertEquals("", VoidControlFileNamePolicy.sanitize("../"));
        assertFalse(VoidControlFileNamePolicy.isValid(""));
        assertFalse(VoidControlFileNamePolicy.isValid("."));
        assertFalse(VoidControlFileNamePolicy.isValid(".."));
    }

    @Test public void enforcesCanonicalSafeNames() {
        assertTrue(VoidControlFileNamePolicy.isValid("Meu Layout_2.0"));
        assertFalse(VoidControlFileNamePolicy.isValid("folder/name"));
        assertFalse(VoidControlFileNamePolicy.isValid("name.json"));
        assertFalse(VoidControlFileNamePolicy.isValid("name."));
        assertFalse(VoidControlFileNamePolicy.isValid("name..backup"));
    }

    @Test public void capsNameLength() {
        String sanitized = VoidControlFileNamePolicy.sanitize(new String(new char[100]).replace('\0', 'a'));
        assertEquals(64, sanitized.length());
        assertTrue(VoidControlFileNamePolicy.isValid(sanitized));
    }
}
