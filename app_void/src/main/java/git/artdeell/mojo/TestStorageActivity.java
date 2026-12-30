package git.artdeell.mojo;

import android.content.Context;

import git.artdeell.voidlauncher.storage.ui.VoidStoragePermissionActivity;

/** @deprecated The launcher entry point is now owned by VOID. */
@Deprecated
public class TestStorageActivity extends VoidStoragePermissionActivity {
    public static boolean isStorageAllowed(Context context) {
        return VoidStoragePermissionActivity.isStorageAllowed(context);
    }
}
