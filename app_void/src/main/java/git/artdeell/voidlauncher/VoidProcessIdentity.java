package git.artdeell.voidlauncher;

/** Pure Android process-name policy shared by application startup and tests. */
public final class VoidProcessIdentity {
    private static final String CRASH_PROCESS_SUFFIX = ":crash";

    private VoidProcessIdentity() {
    }

    public static boolean isCrashProcess(String packageName, String processName) {
        return isProcess(packageName, processName, CRASH_PROCESS_SUFFIX);
    }

    public static boolean isLauncherProcess(String packageName, String processName) {
        return packageName != null && !packageName.isEmpty()
                && processName != null
                && (processName.equals(packageName)
                || processName.equals(packageName + ":launcher"));
    }

    public static boolean isSecondaryRuntimeProcess(String packageName, String processName) {
        return isProcess(packageName, processName, ":game")
                || isProcess(packageName, processName, ":gui_installer");
    }

    private static boolean isProcess(String packageName, String processName, String suffix) {
        return packageName != null && !packageName.isEmpty()
                && processName != null
                && processName.equals(packageName + suffix);
    }
}
