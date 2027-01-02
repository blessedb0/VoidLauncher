package git.artdeell.voidlauncher.game.launch;

/** Distinguishes a completed Minecraft session from a JVM that exited before rendering. */
public final class VoidJvmReturnPolicy {
    private VoidJvmReturnPolicy() { }

    /**
     * Only classify a return as a failed launch when first-frame tracking was registered.
     * If tracking is unavailable, preserve the legacy return behavior rather than
     * incorrectly rejecting a backend that cannot publish GLFW presentation telemetry.
     */
    public static boolean shouldReportEarlyReturn(boolean trackingAvailable,
                                                  boolean firstFramePresented) {
        return trackingAvailable && !firstFramePresented;
    }
}
