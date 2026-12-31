package git.artdeell.voidruntime;

import java.util.concurrent.atomic.AtomicInteger;

public final class FakeActivity {
    private final AtomicInteger callbackCount = new AtomicInteger();
    private volatile long lastGeneration;

    public void onVoidFirstFrameFromNative(long generation) {
        lastGeneration = generation;
        callbackCount.incrementAndGet();
    }

    public int callbackCount() {
        return callbackCount.get();
    }

    public long lastGeneration() {
        return lastGeneration;
    }
}
