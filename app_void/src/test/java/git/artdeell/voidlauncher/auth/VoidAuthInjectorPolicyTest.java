package git.artdeell.voidlauncher.auth;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidAuthInjectorPolicyTest {
    @Test
    public void completedUnavailableProbeUsesLocalFallback() {
        assertTrue(VoidAuthInjectorPolicy.shouldFallbackToLocal(Boolean.FALSE));
    }

    @Test
    public void availableProbeKeepsConfiguredProvider() {
        assertFalse(VoidAuthInjectorPolicy.shouldFallbackToLocal(Boolean.TRUE));
    }

    @Test
    public void timedOutProbeKeepsConfiguredProvider() {
        assertFalse(VoidAuthInjectorPolicy.shouldFallbackToLocal(null));
    }
}
