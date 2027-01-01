package git.artdeell.voidlauncher.game.ui;

/** Keeps the loading overlay visible until GLFW has presented a real frame. */
public final class VoidLoadingScreenPolicy {
    private VoidLoadingScreenPolicy() { }

    /** The first-frame callback is an overlay feature, never a Minecraft launch prerequisite. */
    public static boolean shouldShowLoadingOverlay(boolean firstFrameCallbackAvailable) {
        return firstFrameCallbackAvailable;
    }

    public static boolean canDismissOnBackendReady(boolean glfwBackend, boolean firstFramePresented) {
        return !glfwBackend || firstFramePresented;
    }
}
