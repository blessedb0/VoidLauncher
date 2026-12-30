package git.artdeell.voidlauncher.game.input;

import org.junit.Test;

import static org.junit.Assert.*;

public class VoidPointerMotionStateTest {
    @Test
    public void tracksRelativeMotionForStablePointer() {
        VoidPointerMotionState state = new VoidPointerMotionState();
        state.begin(4, 1, 10f, 20f);

        assertTrue(state.update(4, 1, 15f, 27f));
        assertEquals(5f, state.getMotionVector()[0], 0f);
        assertEquals(7f, state.getMotionVector()[1], 0f);
    }

    @Test
    public void rebasesWhenPointerCountChanges() {
        VoidPointerMotionState state = new VoidPointerMotionState();
        state.begin(4, 1, 10f, 20f);

        assertFalse(state.update(4, 2, 90f, 100f));
        assertEquals(0f, state.getMotionVector()[0], 0f);
        assertEquals(0f, state.getMotionVector()[1], 0f);
        assertTrue(state.update(4, 2, 95f, 102f));
        assertEquals(5f, state.getMotionVector()[0], 0f);
        assertEquals(2f, state.getMotionVector()[1], 0f);
    }

    @Test
    public void rebasesWhenTrackedPointerChanges() {
        VoidPointerMotionState state = new VoidPointerMotionState();
        state.begin(4, 1, 10f, 20f);

        assertFalse(state.update(9, 1, 100f, 200f));
        assertEquals(9, state.getTrackedPointerId());
        assertEquals(0f, state.getMotionVector()[0], 0f);
    }

    @Test
    public void cancellationClearsMotionAndTracking() {
        VoidPointerMotionState state = new VoidPointerMotionState();
        state.begin(4, 1, 10f, 20f);
        state.update(4, 1, 20f, 30f);

        state.cancel();

        assertEquals(-1, state.getTrackedPointerId());
        assertEquals(0f, state.getMotionVector()[0], 0f);
        assertEquals(0f, state.getMotionVector()[1], 0f);
    }
}
