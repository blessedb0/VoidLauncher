package git.artdeell.voidlauncher.memory;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class VoidProcessMapsParserTest {
    @Test
    public void parsesHexAddressRangesAndPreservesOriginalLine() {
        List<String> lines = new ArrayList<>();
        List<long[]> ranges = new ArrayList<>();

        boolean keepReading = VoidProcessMapsParser.processLine(
                "7f000000-7f001000 r-xp 00000000 00:00 0", (begin, end, line) -> {
                    ranges.add(new long[]{begin, end});
                    lines.add(line);
                    return true;
                });

        assertTrue(keepReading);
        assertEquals(1, ranges.size());
        assertEquals(0x7f000000L, ranges.get(0)[0]);
        assertEquals(0x7f001000L, ranges.get(0)[1]);
        assertEquals("7f000000-7f001000 r-xp 00000000 00:00 0", lines.get(0));
    }

    @Test
    public void skipsMalformedAndReversedAddressRanges() {
        List<Long> ranges = new ArrayList<>();
        VoidProcessMapsParser.Callback callback = (begin, end, line) -> {
            ranges.add(begin);
            return true;
        };

        VoidProcessMapsParser.processLine("not-a-range", callback);
        VoidProcessMapsParser.processLine("xyz-100 r--p", callback);
        VoidProcessMapsParser.processLine("200-100 r--p", callback);
        VoidProcessMapsParser.processLine("100-200 r--p", callback);

        assertEquals(1, ranges.size());
        assertEquals(Long.valueOf(0x100L), ranges.get(0));
    }

    @Test
    public void stopsWhenCallbackRequestsTermination() {
        final int[] calls = {0};
        boolean keepReading = VoidProcessMapsParser.processLine(
                "100-200 r--p", (begin, end, line) -> {
                    calls[0]++;
                    return false;
                });

        assertEquals(1, calls[0]);
        assertEquals(false, keepReading);
    }
}
