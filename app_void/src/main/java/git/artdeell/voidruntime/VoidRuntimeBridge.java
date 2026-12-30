package git.artdeell.voidruntime;

/**
 * VOID-owned Android runtime helpers independent from the renderer API.
 * The existing launcher preference still controls the affinity behavior.
 */
public final class VoidRuntimeBridge {
    /** Compatibility bridge until the input JNI callback is registered under VOID. */
    public static void sendKeyPress(int androidKeyCode) {
        git.artdeell.mojo.CallbackBridge.sendKeyPress(androidKeyCode);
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

    /** Configure the optional Vulkan driver and its isolated library search path. */
    public static native void configureCustomVulkanDriver(String libraryName, String librarySearchPath);

    /** Set the optional Qualcomm Vulkan driver configuration file path. */
    public static native void setQglConfigPath(String configPath);

    /** Load and retain the selected system or custom Vulkan loader through VOID. */
    public static native boolean preloadVulkan();

    /** Load the GLES client into the same isolated namespace as the EGL provider. */
    public static native boolean prepareIsolatedGlesClient(String libraryPath);
}
