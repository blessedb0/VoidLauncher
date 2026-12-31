package git.artdeell.voidlauncher;

/** VOID-facing adapter for Gradle build metadata while the Android namespace is migrated. */
public final class VoidBuildInfo {
    public static final String VERSION_NAME = git.artdeell.mojo.BuildConfig.VERSION_NAME;
    public static final String BUILD_TYPE = git.artdeell.mojo.BuildConfig.BUILD_TYPE;
    public static final boolean DEBUG = git.artdeell.mojo.BuildConfig.DEBUG;

    private VoidBuildInfo() {
    }
}
