package git.artdeell.voidlauncher.util;

import java.util.List;

/** VOID-owned collection helpers. */
public final class VoidCollections {
    private VoidCollections() {
    }

    /** Clears a list when mutable and silently leaves immutable lists unchanged. */
    public static void clearQuietly(List<?> list) {
        try {
            list.clear();
        } catch (UnsupportedOperationException ignored) {
            // A caller may provide an immutable view.
        }
    }
}
