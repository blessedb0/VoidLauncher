package git.artdeell.voidlauncher.storage;

/** Pure API-level policy for the launcher's legacy shared-storage permission gate. */
public final class VoidStoragePermissionPolicy {
    private static final int FIRST_RUNTIME_PERMISSION_API = 23;
    private static final int SCOPED_STORAGE_API = 29;

    private VoidStoragePermissionPolicy() {
    }

    public static boolean requiresLegacyPermission(int sdkInt, boolean storagePermissionGranted) {
        return sdkInt >= FIRST_RUNTIME_PERMISSION_API
                && sdkInt < SCOPED_STORAGE_API
                && !storagePermissionGranted;
    }
}
