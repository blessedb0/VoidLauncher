package git.artdeell.voidlauncher.memory;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidMemoryHoleFinderTest {
    @Test
    public void findsLargestGapBeforeAddressLimit() {
        VoidMemoryHoleFinder finder = new VoidMemoryHoleFinder(1000L);
        finder.process(100L, 200L, "");
        finder.process(400L, 500L, "");
        finder.process(900L, 950L, "");
        finder.process(1000L, 1000L, "");

        assertEquals(400L, finder.getLargestHole());
    }

    @Test
    public void clampsMappingsAtAddressLimitAndStops() {
        VoidMemoryHoleFinder finder = new VoidMemoryHoleFinder(1000L);
        assertEquals(true, finder.process(900L, 1200L, ""));
        assertEquals(false, finder.process(1200L, 1300L, ""));
        assertEquals(900L, finder.getLargestHole());
    }

    @Test
    public void ignoresInvalidRanges() {
        VoidMemoryHoleFinder finder = new VoidMemoryHoleFinder(1000L);
        finder.process(200L, 100L, "");
        finder.process(100L, 200L, "");
        assertEquals(100L, finder.getLargestHole());
    }
}
