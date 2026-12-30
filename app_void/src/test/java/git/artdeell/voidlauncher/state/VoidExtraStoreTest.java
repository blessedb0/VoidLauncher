package git.artdeell.voidlauncher.state;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class VoidExtraStoreTest {
    @Before
    public void clearBefore() {
        VoidExtraStore.removeAllValues();
        VoidExtraStore.removeAllListeners();
    }

    @After
    public void clearAfter() {
        VoidExtraStore.removeAllValues();
        VoidExtraStore.removeAllListeners();
    }

    @Test
    public void storesReadsAndConsumesValues() {
        VoidExtraStore.setValue("state", "ready");
        assertEquals("ready", VoidExtraStore.getValue("state"));
        assertEquals("ready", VoidExtraStore.getValue("state", "default"));
        assertEquals("ready", VoidExtraStore.consumeValue("state"));
        assertNull(VoidExtraStore.getValue("state"));
        assertEquals("default", VoidExtraStore.getValue("state", "default"));
    }

    @Test
    public void notifiesListenersAndRemovesOneShotListeners() {
        AtomicInteger calls = new AtomicInteger();
        VoidExtraListener<String> listener = (key, value) -> {
            assertEquals("state", key);
            assertEquals("ready", value);
            calls.incrementAndGet();
            return true;
        };
        VoidExtraStore.addListener("state", listener);

        VoidExtraStore.setValue("state", "ready");
        VoidExtraStore.setValue("state", "ready-again");

        assertEquals(1, calls.get());
    }

    @Test
    public void ignoresNullKeysAndValues() {
        VoidExtraStore.setValue(null, "value");
        VoidExtraStore.setValue("key", null);
        assertNull(VoidExtraStore.getValue("key"));
    }
}
