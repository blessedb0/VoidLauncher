package git.artdeell.voidlauncher.game.input;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class VoidScrollerTest {
    @Test
    public void accumulatesFractionalMotionUntilAFullScrollStep() {
        List<float[]> sent = new ArrayList<>();
        VoidScroller scroller = new VoidScroller(10f, (x, y) -> sent.add(new float[]{x, y}));

        scroller.performScroll(5f, 0f);
        assertTrue(sent.isEmpty());
        scroller.performScroll(5f, 0f);

        assertEquals(1, sent.size());
        assertEquals(1f, sent.get(0)[0], 0f);
        assertEquals(0f, sent.get(0)[1], 0f);
    }

    @Test
    public void preservesNegativeAndVerticalScrollFractions() {
        List<float[]> sent = new ArrayList<>();
        VoidScroller scroller = new VoidScroller(10f, (x, y) -> sent.add(new float[]{x, y}));

        scroller.performScroll(-10f, 20f);

        assertEquals(1, sent.size());
        assertEquals(-1f, sent.get(0)[0], 0f);
        assertEquals(2f, sent.get(0)[1], 0f);
    }

    @Test
    public void resetDiscardsFractionalOvershoot() {
        List<float[]> sent = new ArrayList<>();
        VoidScroller scroller = new VoidScroller(10f, (x, y) -> sent.add(new float[]{x, y}));

        scroller.performScroll(5f, 0f);
        scroller.resetScrollOvershoot();
        scroller.performScroll(5f, 0f);

        assertTrue(sent.isEmpty());
    }

    @Test
    public void ignoresNonFiniteMotionAndClearsRemainder() {
        List<float[]> sent = new ArrayList<>();
        VoidScroller scroller = new VoidScroller(10f, (x, y) -> sent.add(new float[]{x, y}));

        scroller.performScroll(5f, 0f);
        scroller.performScroll(Float.NaN, 0f);
        scroller.performScroll(5f, 0f);

        assertTrue(sent.isEmpty());
    }
}
