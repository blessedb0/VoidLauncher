package git.artdeell.voidlauncher.errors;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidRuntimeSelectionExceptionTest {
    @Test
    public void exposesImmutableFailureDetailsForCompatibilityAdapters() {
        VoidRuntimeSelectionException exception = new VoidRuntimeSelectionException(
                VoidRuntimeSelectionException.RUNTIME_STATE_INSTALLATION_FAILED, 21);

        assertEquals(VoidRuntimeSelectionException.RUNTIME_STATE_INSTALLATION_FAILED,
                exception.getRuntimeState());
        assertEquals(21, exception.getRuntimeVersion());
    }
}
