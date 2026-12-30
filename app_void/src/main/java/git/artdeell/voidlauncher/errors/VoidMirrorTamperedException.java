package git.artdeell.voidlauncher.errors;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.Html;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;

/** User decision required when a configured mirror returns an invalid manifest. */
public class VoidMirrorTamperedException extends Exception implements VoidContextExecutorTask {
    private static final long serialVersionUID = -7482301619612640658L;

    @Override
    public void executeWithActivity(Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(R.string.dl_tampered_manifest_title)
                .setMessage(Html.fromHtml(activity.getString(R.string.dl_tampered_manifest)))
                .setNeutralButton(android.R.string.cancel, (dialog, which) -> { })
                .setPositiveButton(R.string.dl_switch_to_official_site, (dialog, which) -> {
                    VoidLauncherPreferences.DEFAULT_PREF.edit()
                            .putString("downloadSource", "default").apply();
                    VoidLauncherPreferences.PREF_DOWNLOAD_SOURCE = "default";
                })
                .setNegativeButton(R.string.dl_turn_off_manifest_checks, (dialog, which) -> {
                    VoidLauncherPreferences.DEFAULT_PREF.edit()
                            .putBoolean("verifyManifest", false).apply();
                    VoidLauncherPreferences.PREF_VERIFY_MANIFEST = false;
                });
        builder.show();
    }

    @Override
    public void executeWithApplication(Context context) {
        // The generic VOID error presenter emits a notification when no activity is available.
    }
}
