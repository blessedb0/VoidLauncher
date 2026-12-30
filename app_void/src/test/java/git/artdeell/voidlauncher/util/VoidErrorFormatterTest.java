package git.artdeell.voidlauncher.util;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class VoidErrorFormatterTest {
    @Test
    public void formatsThrowableStackTrace() {
        String formatted = VoidErrorFormatter.stackTraceToString(
                new IllegalStateException("VOID runtime failure"));

        assertTrue(formatted.contains("IllegalStateException"));
        assertTrue(formatted.contains("VOID runtime failure"));
    }

    @Test
    public void handlesNullThrowable() {
        assertTrue("null".equals(VoidErrorFormatter.stackTraceToString(null)));
    }
}
