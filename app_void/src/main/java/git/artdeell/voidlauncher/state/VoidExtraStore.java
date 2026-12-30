package git.artdeell.voidlauncher.state;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/** VOID-owned thread-safe process state store with weakly held listeners. */
public final class VoidExtraStore {
    private static final Map<String, Object> VALUES = new ConcurrentHashMap<>();
    private static final Map<String, ConcurrentLinkedQueue<WeakReference<VoidExtraListener>>> LISTENERS =
            new ConcurrentHashMap<>();

    private VoidExtraStore() {
    }

    public static void setValue(String key, Object value) {
        if (key == null || value == null) return;
        VALUES.put(key, value);
        ConcurrentLinkedQueue<WeakReference<VoidExtraListener>> listeners = LISTENERS.get(key);
        if (listeners == null) return;

        for (WeakReference<VoidExtraListener> reference : listeners) {
            VoidExtraListener listener = reference.get();
            if (listener == null) {
                listeners.remove(reference);
            } else if (listener.onValueSet(key, value)) {
                removeListener(key, listener);
            }
        }
    }

    public static Object getValue(String key) {
        return VALUES.get(key);
    }

    public static Object getValue(String key, Object defaultValue) {
        Object value = VALUES.get(key);
        return value != null ? value : defaultValue;
    }

    public static void removeValue(String key) {
        VALUES.remove(key);
    }

    public static Object consumeValue(String key) {
        return VALUES.remove(key);
    }

    public static void removeAllValues() {
        VALUES.clear();
    }

    public static void addListener(String key, VoidExtraListener listener) {
        if (key == null || listener == null) return;
        LISTENERS.computeIfAbsent(key, ignored -> new ConcurrentLinkedQueue<>())
                .add(new WeakReference<>(listener));
    }

    public static void removeListener(String key, VoidExtraListener listener) {
        ConcurrentLinkedQueue<WeakReference<VoidExtraListener>> listeners = LISTENERS.get(key);
        if (listeners == null) return;
        for (WeakReference<VoidExtraListener> reference : listeners) {
            VoidExtraListener current = reference.get();
            if (current == null || current == listener) listeners.remove(reference);
        }
    }

    public static void removeAllListenersForKey(String key) {
        ConcurrentLinkedQueue<WeakReference<VoidExtraListener>> listeners = LISTENERS.get(key);
        if (listeners != null) listeners.clear();
    }

    public static void removeAllListeners() {
        LISTENERS.clear();
    }
}
