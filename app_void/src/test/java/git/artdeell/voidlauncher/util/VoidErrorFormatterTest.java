package git.artdeell.voidlauncher.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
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
        assertEquals("null", VoidErrorFormatter.stackTraceToString(null));
        assertEquals("null", VoidErrorFormatter.stackTraceToString(null, 128));
    }

    @Test
    public void boundsLargeExceptionMessagesDuringFormatting() {
        StringBuilder message = new StringBuilder(1024 * 1024);
        for (int i = 0; i < 1024 * 1024; i++) message.append('x');

        String result = VoidErrorFormatter.stackTraceToString(
                new IllegalStateException(message.toString()), 1024);

        assertTrue(result.length() <= 1024 + 64);
        assertTrue(result.endsWith("[Error report truncated]"));
    }

    @Test
    public void preservesSmallStackTraces() {
        String result = VoidErrorFormatter.stackTraceToString(
                new IllegalStateException("small failure"), 4096);
        assertTrue(result.contains("java.lang.IllegalStateException: small failure"));
        assertTrue(!result.contains("[Error report truncated]"));
    }
}
