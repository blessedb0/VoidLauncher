package git.artdeell.voidlauncher.io;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidMimeTypeResolverTest {
    @Test
    public void guessesCommonTypesFromFileNames() {
        assertEquals("image/png", VoidMimeTypeResolver.guessFromName("screenshot.png"));
        assertEquals("text/plain", VoidMimeTypeResolver.guessFromName("readme.txt"));
    }

    @Test
    public void usesWildcardForUnknownOrMissingNames() {
        assertEquals("*/*", VoidMimeTypeResolver.guessFromName("unknown.void-format"));
        assertEquals("*/*", VoidMimeTypeResolver.guessFromName(null));
    }
}
