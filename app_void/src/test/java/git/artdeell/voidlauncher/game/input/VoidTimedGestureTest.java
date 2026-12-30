package git.artdeell.voidlauncher.game.input;

import org.junit.Test;

import static org.junit.Assert.*;

public class VoidTimedGestureTest {
    private static final class FakeScheduler implements VoidTimedGesture.Scheduler {
        Runnable pending;
        int delay;
        int removed;

        @Override public void postDelayed(Runnable runnable, int delayMs) {
            pending = runnable;
            delay = delayMs;
        }

        @Override public void removeCallbacks(Runnable runnable) {
            if (pending == runnable) pending = null;
            removed++;
        }
    }

    private static final class RecordingGesture extends VoidTimedGesture {
        int submittedDelay = 40;
        int triggers;
        int cancellations;
        boolean triggerKeepsActive;

        RecordingGesture(FakeScheduler scheduler) { super(scheduler); }
        @Override protected int getGestureDelay() { return submittedDelay; }
        @Override public boolean checkAndTrigger() {
            triggers++;
            return triggerKeepsActive;
        }
        @Override public void onGestureCancelled(boolean isSwitching) { cancellations++; }
    }

    @Test
    public void submitsOnlyOnceUntilCancelled() {
        FakeScheduler scheduler = new FakeScheduler();
        RecordingGesture gesture = new RecordingGesture(scheduler);

        assertTrue(gesture.submit());
        assertFalse(gesture.submit());
        assertEquals(40, scheduler.delay);
        gesture.cancel(true);
        assertNull(scheduler.pending);
        assertEquals(1, scheduler.removed);
        assertEquals(1, gesture.cancellations);
        assertTrue(gesture.submit());
    }

    @Test
    public void completedCheckCanRemainActiveUntilExplicitCancellation() {
        FakeScheduler scheduler = new FakeScheduler();
        RecordingGesture gesture = new RecordingGesture(scheduler);
        gesture.triggerKeepsActive = true;

        gesture.submit();
        scheduler.pending.run();
        assertEquals(1, gesture.triggers);
        assertEquals(0, gesture.cancellations);
        assertFalse(gesture.submit());

        gesture.cancel(false);
        assertEquals(1, gesture.cancellations);
    }

    @Test
    public void failedCheckEndsGestureAndNotifiesCancellation() {
        FakeScheduler scheduler = new FakeScheduler();
        RecordingGesture gesture = new RecordingGesture(scheduler);

        gesture.submit();
        scheduler.pending.run();

        assertEquals(1, gesture.triggers);
        assertEquals(1, gesture.cancellations);
        assertTrue(gesture.submit());
    }
}
