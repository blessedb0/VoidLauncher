package git.artdeell.voidlauncher.ui.base;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Build;
import android.util.DisplayMetrics;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import git.artdeell.voidlauncher.ui.window.VoidWindowController;
import git.artdeell.mojo.Tools;
import git.artdeell.voidlauncher.storage.ui.VoidMissingStorageActivity;
import git.artdeell.voidlauncher.locale.VoidLocaleManager;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;
import git.artdeell.voidlauncher.storage.VoidStoragePermissionPolicy;
import git.artdeell.voidlauncher.storage.ui.VoidStoragePermissionActivity;
import git.artdeell.voidlauncher.diagnostics.VoidStartupDiagnostics;

import static git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_IGNORE_NOTCH;

/** VOID-owned base Activity lifecycle and platform integration. */
public abstract class VoidBaseActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(VoidLocaleManager.setLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        VoidLocaleManager.setLocale(this);
        VoidWindowController.setInsetsMode(this, setFullscreen(), shouldIgnoreNotch());
        DisplayMetrics metrics = VoidWindowController.getDisplayMetrics(this);
        Tools.currentDisplayMetrics = metrics;
    }

    /** @return Whether the activity should be set as a fullscreen one */
    public boolean setFullscreen() {
        return true;
    }

    @Override
    public void startActivity(Intent intent) {
        super.startActivity(intent);
    }

    @Override
    protected void onResume() {
        long resumeStartedAt = VoidStartupDiagnostics.begin("BaseActivity.onResume");
        super.onResume();
        long storageStartedAt = VoidStartupDiagnostics.begin("BaseActivity.ensureStorageAvailable");
        ensureStorageAvailable();
        VoidStartupDiagnostics.end("BaseActivity.ensureStorageAvailable", storageStartedAt);
        VoidStartupDiagnostics.end("BaseActivity.onResume", resumeStartedAt);
    }

    private boolean ensureStorageAvailable() {
        boolean permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                || VoidStoragePermissionActivity.isStorageAllowed(this);
        if (VoidStoragePermissionPolicy.requiresLegacyPermission(Build.VERSION.SDK_INT, permissionGranted)) {
            startActivity(new Intent(this, VoidStoragePermissionActivity.class));
            finish();
            return false;
        }
        if (VoidStoragePaths.getGameStorageRoot(this) == null) {
            startActivity(new Intent(this, VoidMissingStorageActivity.class));
            finish();
            return false;
        }
        return true;
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        VoidWindowController.setInsetsMode(this, setFullscreen(), shouldIgnoreNotch());
        DisplayMetrics metrics = VoidWindowController.getDisplayMetrics(this);
        Tools.currentDisplayMetrics = metrics;
    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode) {
        super.onMultiWindowModeChanged(isInMultiWindowMode);
        onMultiWindowModeChangedInner();
    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode, @NonNull Configuration newConfig) {
        super.onMultiWindowModeChanged(isInMultiWindowMode, newConfig);
        onMultiWindowModeChangedInner();
    }

    private void onMultiWindowModeChangedInner() {
        boolean wantsFullscreen = setFullscreen();
        if (wantsFullscreen) {
            VoidWindowController.setInsetsMode(this, true, shouldIgnoreNotch());
        }
    }

    /** @return Whether or not the notch should be ignored */
    protected boolean shouldIgnoreNotch() {
        return PREF_IGNORE_NOTCH;
    }
}
