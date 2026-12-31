package git.artdeell.voidlauncher.errors;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class VoidRuntimeLoadExceptionTest {
    @Test
    public void preservesNativeLoadStageAndErrorCode() {
        VoidRuntimeLoadException exception =
                new VoidRuntimeLoadException("JVM creation failed", 1, -3);

        assertEquals(1, exception.getLoadStage());
        assertEquals(-3, exception.getErrorCode());
        assertEquals("JVM creation failed", exception.getMessage());
    }

    @Test
    public void preservesUnderlyingFailureCause() {
        IllegalStateException cause = new IllegalStateException("native setup failed");
        VoidRuntimeLoadException exception =
                new VoidRuntimeLoadException("JVM setup failed", 2, -1, cause);

        assertSame(cause, exception.getCause());
    }
}
