package git.artdeell.voidruntime;

import android.app.Activity;

import androidx.annotation.Keep;

/**
 * VOID-owned Android runtime helpers independent from the renderer API.
 * The existing launcher preference still controls the affinity behavior.
 */
@Keep
public final class VoidRuntimeBridge {
    /** VOID input dispatch through the active game platform. */
    public static void sendKeyPress(int androidKeyCode) {
        git.artdeell.voidlauncher.input.VoidInputBridge.sendKeyPress(androidKeyCode);
    }

    public static void sendKeyEvent(int keyCode, boolean pressed, int modifiers) {
        git.blessed.voidlauncher.platform.Platform.PLATFORM
                .sendKeyEvent(keyCode, pressed, modifiers);
    }

    public static void sendMouseButtonEvent(int button, int action, int modifiers) {
        git.blessed.voidlauncher.platform.Platform.PLATFORM
                .sendMouseButtonEvent(button, action, modifiers);
    }

    public static void sendScrollEvent(double xOffset, double yOffset) {
        git.blessed.voidlauncher.platform.Platform.PLATFORM.sendScrollEvent(xOffset, yOffset);
    }

    public static double getCursorX() {
        return git.blessed.voidlauncher.platform.Platform.cursorX;
    }

    public static double getCursorY() {
        return git.blessed.voidlauncher.platform.Platform.cursorY;
    }

    public static void setCursorPosition(double x, double y) {
        git.blessed.voidlauncher.platform.Platform.cursorX = x;
        git.blessed.voidlauncher.platform.Platform.cursorY = y;
    }

    static {
        System.loadLibrary("voidruntime");
    }

    private VoidRuntimeBridge() {
        // Utility class.
    }

    /**
     * Configure whether the EGL context thread should be pinned to the fastest
     * CPU core available through Android's cpufreq sysfs interface.
     */
    /** Register the active game Activity for a one-shot successful first-frame notification. */
    @Keep
    public static native long beginGameSession(Activity activity);

    /** Clear the first-frame callback when the matching game Activity is destroyed. */
    @Keep
    public static native void endGameSession(long generation);

    public static native void setBigCoreAffinityEnabled(boolean enabled);

    /** Configure the EGL implementation independently from the GLES client library. */
    public static native boolean configureEglLibrary(String libraryPath, boolean isolatedNamespace);

    /** Preload the selected EGL library through VOID's isolated namespace provider. */
    public static native boolean prepareIsolatedEgl();

    /** Load a GLES client library in the application linker namespace. */
    public static native boolean prepareGlesClient(String libraryPath);

    /** Update the synthetic Android monitor mode used by GLFW. */
    public static native void setDisplayParams(int width, int height, float refreshRate);

    /** Configure the native-library search path used by the Android linker namespace. */
    public static native void setNativeLibraryDir(String directory);

    /** Update Android's dynamic-linker search path through the VOID native bridge. */
    public static native void updateLdLibraryPath(String libraryPath);

    /** Change the native process working directory through the VOID runtime bridge. */
    public static native int changeWorkingDirectory(String directory);

    /** Configure exact native-library overrides consumed by the VOID/JVM compatibility hook. */
    public static native void setLibraryOverrides(String directory, String libraries);

    /** Configure the optional Vulkan driver and its isolated library search path. */
    public static native void configureCustomVulkanDriver(String libraryName, String librarySearchPath);

    /** Set the optional Qualcomm Vulkan driver configuration file path. */
    public static native void setQglConfigPath(String configPath);

    /** Load and retain the selected system or custom Vulkan loader through VOID. */
    public static native boolean preloadVulkan();

    /** Load the GLES client into the same isolated namespace as the EGL provider. */
    public static native boolean prepareIsolatedGlesClient(String libraryPath);
}
