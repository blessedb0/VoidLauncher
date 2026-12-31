package git.artdeell.voidlauncher.game.ui;

/** Keeps the loading overlay visible until GLFW has presented a real frame. */
public final class VoidLoadingScreenPolicy {
    private VoidLoadingScreenPolicy() { }

    public static boolean canDismissOnBackendReady(boolean glfwBackend, boolean firstFramePresented) {
        return !glfwBackend || firstFramePresented;
    }
}
