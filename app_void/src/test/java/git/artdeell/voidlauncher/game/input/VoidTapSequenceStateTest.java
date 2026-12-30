package git.artdeell.voidlauncher.game.input;

import org.junit.Test;

import static org.junit.Assert.*;

public class VoidTapSequenceStateTest {
    private static final int BOTH = VoidTapSequenceState.DETECTION_METHOD_BOTH;
    private static final int DOWN = VoidTapSequenceState.DETECTION_METHOD_DOWN;

    @Test
    public void completesTapOnlyAfterDownAndUp() {
        VoidTapSequenceState state = new VoidTapSequenceState(1, BOTH, 300, 2500);
        assertFalse(state.record(false, 10f, 10f, 100));
        assertTrue(state.record(true, 11f, 10f, 180));
    }

    @Test
    public void cancellationClearsAnIncompleteSequence() {
        VoidTapSequenceState state = new VoidTapSequenceState(1, BOTH, 300, 2500);
        assertFalse(state.record(false, 10f, 10f, 100));
        state.reset();
        assertFalse(state.record(true, 10f, 10f, 180));
        assertFalse(state.record(false, 10f, 10f, 220));
        assertTrue(state.record(true, 10f, 10f, 260));
    }

    @Test
    public void rejectsUpEventAfterAnExpiredOrMovedSequence() {
        VoidTapSequenceState state = new VoidTapSequenceState(1, BOTH, 300, 100);
        assertFalse(state.record(false, 0f, 0f, 100));
        assertFalse(state.record(true, 30f, 30f, 500));
    }

    @Test
    public void downOnlyDetectionCompletesOnTheDownEvent() {
        VoidTapSequenceState state = new VoidTapSequenceState(1, DOWN, 300, 2500);
        assertTrue(state.record(false, 10f, 10f, 100));
    }
}
