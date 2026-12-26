package git.artdeell.voidlauncher.instances.install;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Process-local registry for installation tasks that outlive a fragment view. */
public final class VoidModloaderTaskRegistry {
    private static final ConcurrentMap<String, VoidModloaderListenerProxy> TASKS = new ConcurrentHashMap<>();
    private VoidModloaderTaskRegistry() {}

    public static VoidModloaderListenerProxy get(String key) {
        return key == null || key.isEmpty() ? null : TASKS.get(key);
    }

    public static void set(String key, VoidModloaderListenerProxy proxy) {
        if (key == null || key.isEmpty()) throw new IllegalArgumentException("A non-empty task key is required");
        if (proxy == null) TASKS.remove(key);
        else TASKS.put(key, proxy);
    }

    public static void clear() { TASKS.clear(); }
}
