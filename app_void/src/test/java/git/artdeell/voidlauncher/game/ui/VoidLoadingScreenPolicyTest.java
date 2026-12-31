package git.artdeell.voidlauncher.game.ui;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class VoidLoadingScreenPolicyTest {
    @Test
    public void glfwBackendInitializationCannotDismissBeforeFirstFrame() {
        assertFalse(VoidLoadingScreenPolicy.canDismissOnBackendReady(true, false));
    }

    @Test
    public void glfwBackendCanDismissAfterSuccessfulFirstFrame() {
        assertTrue(VoidLoadingScreenPolicy.canDismissOnBackendReady(true, true));
    }

    @Test
    public void nonGlfwBackendsKeepTheirExistingInitializationBehavior() {
        assertTrue(VoidLoadingScreenPolicy.canDismissOnBackendReady(false, false));
        assertTrue(VoidLoadingScreenPolicy.canDismissOnBackendReady(false, true));
    }
}
