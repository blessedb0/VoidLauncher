package git.artdeell.voidlauncher.storage;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidStoragePermissionPolicyTest {
    @Test
    public void requestsLegacyPermissionOnlyOnApi23Through28() {
        assertFalse(VoidStoragePermissionPolicy.requiresLegacyPermission(21, false));
        assertFalse(VoidStoragePermissionPolicy.requiresLegacyPermission(22, false));
        assertTrue(VoidStoragePermissionPolicy.requiresLegacyPermission(23, false));
        assertTrue(VoidStoragePermissionPolicy.requiresLegacyPermission(28, false));
        assertFalse(VoidStoragePermissionPolicy.requiresLegacyPermission(29, false));
        assertFalse(VoidStoragePermissionPolicy.requiresLegacyPermission(36, false));
    }

    @Test
    public void skipsPermissionRequestWhenAlreadyGranted() {
        for (int api = 21; api <= 36; api++) {
            assertFalse(VoidStoragePermissionPolicy.requiresLegacyPermission(api, true));
        }
    }
}
