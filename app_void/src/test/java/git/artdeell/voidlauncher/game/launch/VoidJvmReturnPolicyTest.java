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
    public void missingTrackingAndImmediateJvmReturnIsAnEarlyLaunchFailure() {
        assertTrue(VoidJvmReturnPolicy.shouldReportEarlyReturn(false, false, 1000L));
    }

    @Test
    public void missingTrackingAndLongRunningSessionCanEndNormally() {
        assertFalse(VoidJvmReturnPolicy.shouldReportEarlyReturn(false, false, 15001L));
    }

    @Test
    public void trackedSessionStillUsesFirstFrameAsTheSourceOfTruth() {
        assertTrue(VoidJvmReturnPolicy.shouldReportEarlyReturn(true, false, 30000L));
        assertFalse(VoidJvmReturnPolicy.shouldReportEarlyReturn(true, true, 1000L));
    }

    @Test
    public void negativeElapsedTimeIsNotTreatedAsAnImmediateReturn() {
        assertFalse(VoidJvmReturnPolicy.shouldReportEarlyReturn(false, false, -1L));
    }
}
