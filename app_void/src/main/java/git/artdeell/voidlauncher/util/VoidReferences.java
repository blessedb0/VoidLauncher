package git.artdeell.voidlauncher.util;

import java.lang.ref.WeakReference;

/** VOID-owned weak-reference access helpers. */
public final class VoidReferences {
    private VoidReferences() {
    }

    public static <T> T dereference(WeakReference<T> reference) {
        return reference == null ? null : reference.get();
    }
}
