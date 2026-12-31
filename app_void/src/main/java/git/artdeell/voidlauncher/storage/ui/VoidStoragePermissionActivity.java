package git.artdeell.voidlauncher.storage.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import git.artdeell.voidlauncher.assets.VoidAssetManager;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;
import git.artdeell.voidlauncher.storage.VoidStoragePermissionPolicy;
import git.artdeell.voidlauncher.ui.VoidMissingStorageActivity;
import git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity;

import java.util.Map;

/** VOID-owned pre-launch permission and game-storage gate. */
public class VoidStoragePermissionActivity extends ComponentActivity {
    private ActivityResultLauncher<String[]> storagePermissionLauncher;
    private AlertDialog permissionRequestDialog;
    private boolean permissionsRequired;
    private boolean permissionDialogShown;
    private boolean permissionRequestInFlight;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            permissionDialogShown = savedInstanceState.getBoolean("permissionDialogShown", false);
            permissionRequestInFlight = savedInstanceState.getBoolean("permissionRequestInFlight", false);
        }
        storagePermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                this::onStoragePermissionResult
        );

        permissionsRequired = VoidStoragePermissionPolicy.requiresLegacyPermission(
                Build.VERSION.SDK_INT, isStorageAllowed(this));
        if (!permissionsRequired) continueToLauncher();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean("permissionDialogShown", permissionDialogShown);
        outState.putBoolean("permissionRequestInFlight", permissionRequestInFlight);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!permissionsRequired || permissionRequestInFlight) return;
        if (isStorageAllowed(this)) {
            permissionsRequired = false;
            continueToLauncher();
            return;
        }
        if (!permissionDialogShown) requestStoragePermission();
        else showRerequestDialog();
    }

    @Override
    protected void onPause() {
        if (permissionRequestDialog != null) {
            permissionRequestDialog.dismiss();
            permissionRequestDialog = null;
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (permissionRequestDialog != null) {
            permissionRequestDialog.dismiss();
            permissionRequestDialog = null;
        }
        super.onDestroy();
    }

    public static boolean isStorageAllowed(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestStoragePermission() {
        permissionRequestInFlight = true;
        storagePermissionLauncher.launch(new String[]{
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
        });
    }

    private void onStoragePermissionResult(Map<String, Boolean> results) {
        permissionRequestInFlight = false;
        if (isFinishing() || isDestroyed()) return;
        boolean granted = Boolean.TRUE.equals(results.get(Manifest.permission.WRITE_EXTERNAL_STORAGE))
                && Boolean.TRUE.equals(results.get(Manifest.permission.READ_EXTERNAL_STORAGE));
        if (granted || isStorageAllowed(this)) {
            permissionsRequired = false;
            continueToLauncher();
        } else {
            permissionDialogShown = true;
            showRerequestDialog();
        }
    }

    private void showRerequestDialog() {
        if (isFinishing() || isDestroyed()) return;
        if (permissionRequestDialog != null) permissionRequestDialog.dismiss();
        permissionRequestDialog = new AlertDialog.Builder(this)
                .setTitle(git.artdeell.mojo.R.string.global_error)
                .setMessage(git.artdeell.mojo.R.string.toast_permission_denied)
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> requestStoragePermission())
                .show();
    }

    private void continueToLauncher() {
        if (isFinishing()) return;
        if (VoidStoragePaths.getGameStorageRoot(this) == null) {
            startActivity(new Intent(this, VoidMissingStorageActivity.class));
            finish();
            return;
        }

        VoidLauncherPreferences.loadPreferences(this);
        VoidAssetManager.unpackComponents(this);
        VoidAssetManager.unpackSingleFiles(this);

        startActivity(new Intent(this, VoidLauncherActivity.class));
        finish();
    }
}
