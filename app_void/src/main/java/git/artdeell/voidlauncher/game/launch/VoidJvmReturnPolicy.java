package git.artdeell.voidlauncher.game.launch;

/** Distinguishes a completed Minecraft session from a JVM that exited during startup. */
public final class VoidJvmReturnPolicy {
    /**
     * Without native first-frame tracking, a normal JVM return during the first
     * fifteen seconds is much more likely to be a failed startup than a player
     * intentionally ending a session. Keep VOID alive and surface diagnostics.
     *
     * A tracked backend remains governed by the actual successful first-frame signal.
     */
    static final long UNTRACKED_STARTUP_WINDOW_MS = 15_000L;

    private VoidJvmReturnPolicy() { }

    /**
     * Legacy two-argument contract retained for callers/tests that need to express
     * only the native tracking state. No timing inference is possible here.
     */
    public static boolean shouldReportEarlyReturn(boolean trackingAvailable,
                                                  boolean firstFramePresented) {
        return trackingAvailable && !firstFramePresented;
    }

    /**
     * Classify a JVM return before a frame. If the backend cannot provide first-frame
     * telemetry, use a bounded startup window as a conservative fallback rather than
     * immediately terminating the entire game process.
     */
    public static boolean shouldReportEarlyReturn(boolean trackingAvailable,
                                                  boolean firstFramePresented,
                                                  long elapsedMs) {
        if (trackingAvailable) return !firstFramePresented;
        return elapsedMs >= 0L && elapsedMs <= UNTRACKED_STARTUP_WINDOW_MS;
    }
}
