package git.artdeell.voidlauncher.minecraft.options;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class VoidMinecraftOptionsTest {
    @Test
    public void parsesBracketedListValues() {
        assertEquals(Arrays.asList("a", " b", " c"),
                VoidMinecraftOptions.parseListValue("[a, b, c]"));
    }

    @Test
    public void preservesUnbracketedLegacyValues() {
        assertEquals(Collections.singletonList("single"),
                VoidMinecraftOptions.parseListValue("single"));
    }

    @Test
    public void returnsEmptyListForMissingOrEmptyValues() {
        assertEquals(Collections.emptyList(), VoidMinecraftOptions.parseListValue(null));
        assertEquals(Collections.emptyList(), VoidMinecraftOptions.parseListValue(""));
        assertEquals(Collections.emptyList(), VoidMinecraftOptions.parseListValue("[]"));
    }

    @Test
    public void reloadsOnlyForOptionsFileEvents() {
        assertEquals(true, VoidMinecraftOptions.shouldReloadForFileEvent("options.txt"));
        assertEquals(false, VoidMinecraftOptions.shouldReloadForFileEvent("options.txt.tmp"));
        assertEquals(false, VoidMinecraftOptions.shouldReloadForFileEvent("other.txt"));
        assertEquals(false, VoidMinecraftOptions.shouldReloadForFileEvent(null));
    }

    @Test
    public void keepsEmbeddedCommasAsLegacySeparateEntries() {
        List<String> parsed = VoidMinecraftOptions.parseListValue("[one,two,three]");
        assertEquals(Arrays.asList("one", "two", "three"), parsed);
    }
}
