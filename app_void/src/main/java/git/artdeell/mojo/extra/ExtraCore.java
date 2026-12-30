package git.artdeell.mojo.extra;

/** @deprecated Use the VOID-owned process state store. */
@Deprecated
public final class ExtraCore {
    private ExtraCore() {
    }

    public static void setValue(String key, Object value) {
        git.artdeell.voidlauncher.state.VoidExtraStore.setValue(key, value);
    }

    public static Object getValue(String key) {
        return git.artdeell.voidlauncher.state.VoidExtraStore.getValue(key);
    }

    public static Object getValue(String key, Object defaultValue) {
        return git.artdeell.voidlauncher.state.VoidExtraStore.getValue(key, defaultValue);
    }

    public static void removeValue(String key) {
        git.artdeell.voidlauncher.state.VoidExtraStore.removeValue(key);
    }

    public static Object consumeValue(String key) {
        return git.artdeell.voidlauncher.state.VoidExtraStore.consumeValue(key);
    }

    public static void removeAllValues() {
        git.artdeell.voidlauncher.state.VoidExtraStore.removeAllValues();
    }

    public static void addExtraListener(String key, ExtraListener listener) {
        git.artdeell.voidlauncher.state.VoidExtraStore.addListener(key, listener);
    }

    public static void removeExtraListenerFromValue(String key, ExtraListener listener) {
        git.artdeell.voidlauncher.state.VoidExtraStore.removeListener(key, listener);
    }

    public static void removeAllExtraListenersFromValue(String key) {
        git.artdeell.voidlauncher.state.VoidExtraStore.removeAllListenersForKey(key);
    }

    public static void removeAllExtraListeners() {
        git.artdeell.voidlauncher.state.VoidExtraStore.removeAllListeners();
    }
}
