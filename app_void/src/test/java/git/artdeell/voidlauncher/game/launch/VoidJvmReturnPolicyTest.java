package git.artdeell.voidlauncher.game.launch;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class VoidJvmReturnPolicyTest {
    @Test
    public void trackedSessionReturningBeforeFirstFrameIsAnEarlyLaunchFailure() {
        assertTrue(VoidJvmReturnPolicy.shouldReportEarlyReturn(true, false));
    }

    @Test
    public void trackedSessionReturningAfterFirstFrameIsANormalSessionEnd() {
        assertFalse(VoidJvmReturnPolicy.shouldReportEarlyReturn(true, true));
    }

    @Test
    public void missingTrackingPreservesLegacyReturnBehavior() {
        assertFalse(VoidJvmReturnPolicy.shouldReportEarlyReturn(false, false));
        assertFalse(VoidJvmReturnPolicy.shouldReportEarlyReturn(false, true));
    }
}
