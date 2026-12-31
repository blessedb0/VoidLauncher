package git.artdeell.voidlauncher;

/** Pure Android process-name policy shared by application startup and tests. */
public final class VoidProcessIdentity {
    private static final String CRASH_PROCESS_SUFFIX = ":crash";

    private VoidProcessIdentity() {
    }

    public static boolean isCrashProcess(String packageName, String processName) {
        return packageName != null && !packageName.isEmpty()
                && processName != null
                && processName.equals(packageName + CRASH_PROCESS_SUFFIX);
    }
}
