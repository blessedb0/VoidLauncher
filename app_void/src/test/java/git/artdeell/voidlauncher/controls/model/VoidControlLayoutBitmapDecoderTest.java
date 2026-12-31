package git.artdeell.voidlauncher.controls.model;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class VoidControlLayoutBitmapDecoderTest {
    @Test
    public void readsBitmapPayloadWithinLimit() throws Exception {
        byte[] source = {1, 2, 3, 4};
        assertArrayEquals(source, VoidControlLayoutBitmapDecoder.readBounded(
                new ByteArrayInputStream(source), 4));
    }

    @Test
    public void rejectsBitmapPayloadBeyondLimit() throws Exception {
        byte[] source = {1, 2, 3, 4, 5};
        try {
            VoidControlLayoutBitmapDecoder.readBounded(new ByteArrayInputStream(source), 4);
            fail("Expected oversized bitmap payload to be rejected");
        } catch (IOException expected) {
            // Expected.
        }
    }

    @Test
    public void enforcesAggregateDecodedPixelBudget() throws Exception {
        VoidControlLayoutBitmapDecoder.Session session =
                new VoidControlLayoutBitmapDecoder.Session();
        session.reserveDecodedPixels(8L * 1024L * 1024L);
        session.reserveDecodedPixels(8L * 1024L * 1024L);
        assertEquals(16L * 1024L * 1024L, session.getDecodedPixelsForTests());
        try {
            session.reserveDecodedPixels(1L);
            fail("Expected aggregate bitmap pixel budget to be enforced");
        } catch (IOException expected) {
            // Expected.
        }
    }
}
