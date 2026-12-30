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
}
