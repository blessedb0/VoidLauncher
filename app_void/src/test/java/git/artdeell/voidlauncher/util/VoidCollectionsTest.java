package git.artdeell.voidlauncher.util;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class VoidCollectionsTest {
    @Test
    public void clearsMutableLists() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        VoidCollections.clearQuietly(values);
        assertEquals(0, values.size());
    }

    @Test
    public void ignoresImmutableLists() {
        List<String> values = Collections.unmodifiableList(Arrays.asList("a", "b"));
        VoidCollections.clearQuietly(values);
        assertEquals(2, values.size());
    }
}
