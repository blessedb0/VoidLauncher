package git.artdeell.voidlauncher.controls.ui;

import org.junit.Test;
import static org.junit.Assert.*;

public class VoidControlFileNamePolicyTest {
    @Test public void removesJsonSuffixWithoutChangingNameCase() {
        assertEquals("My Layout", VoidControlFileNamePolicy.sanitize("My Layout.JSON"));
    }

    @Test public void replacesPathSeparatorsAndUnsafeCharacters() {
        assertEquals("_secret", VoidControlFileNamePolicy.sanitize("../secret"));
        assertEquals("layout_name", VoidControlFileNamePolicy.sanitize("layout\\name"));
    }

    @Test public void normalizesUnicodeAndPreservesLetters() {
        assertEquals("Café", VoidControlFileNamePolicy.sanitize("Cafe\u0301"));
    }

    @Test public void rejectsEmptyAndDotOnlyNames() {
        assertEquals("", VoidControlFileNamePolicy.sanitize("..."));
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

    @Test public void capsNameLengthWithoutSplittingUnicodeCodePoints() {
        StringBuilder source = new StringBuilder();
        String supplementaryLetter = new String(Character.toChars(0x10400));
        for (int i = 0; i < 70; i++) source.append(supplementaryLetter);

        String sanitized = VoidControlFileNamePolicy.sanitize(source.toString());
        assertEquals(50, sanitized.codePointCount(0, sanitized.length()));
        assertEquals(200, sanitized.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
        assertTrue(VoidControlFileNamePolicy.isValid(sanitized));
    }
}
