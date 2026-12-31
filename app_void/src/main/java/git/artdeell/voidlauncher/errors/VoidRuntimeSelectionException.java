package git.artdeell.voidlauncher.errors;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;

/** VOID-owned user-presentable Java runtime selection/install failure. */
public class VoidRuntimeSelectionException extends Exception implements VoidContextExecutorTask {
    private static final long serialVersionUID = -7482301619612640658L;

    public static final int RUNTIME_STATE_INSTALLATION_FAILED = 0;
    public static final int RUNTIME_STATE_SELECTION_FAILED = 1;
    public static final int RUNTIME_STATE_INTERNAL_RUNTIME_MISSING = 2;

    private final int runtimeState;
    private final int runtimeVersion;

    public VoidRuntimeSelectionException(int runtimeState, int runtimeRequiredVersion) {
        this.runtimeState = runtimeState;
        this.runtimeVersion = runtimeRequiredVersion;
    }

    public int getRuntimeState() {
        return runtimeState;
    }

    public int getRuntimeVersion() {
        return runtimeVersion;
    }

    @Override
    public void executeWithActivity(Activity activity) {
        int messageResource;
        switch (runtimeState) {
            case RUNTIME_STATE_INSTALLATION_FAILED:
                messageResource = R.string.runtime_error_install_failed;
                break;
            case RUNTIME_STATE_INTERNAL_RUNTIME_MISSING:
                messageResource = R.string.runtime_error_missing;
                break;
            case RUNTIME_STATE_SELECTION_FAILED:
                messageResource = R.string.multirt_nocompatiblert;
                break;
            default:
                throw new IllegalStateException("Unknown runtime state: " + runtimeState);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(R.string.runtime_error_title)
                .setMessage(activity.getString(messageResource, runtimeVersion))
                .setPositiveButton(android.R.string.ok, (dialog, which) -> { });
        if (runtimeState == RUNTIME_STATE_INSTALLATION_FAILED || getCause() != null) {
            builder.setNegativeButton(R.string.error_show_more, (dialog, which) -> {
                if (getCause() != null) {
                    VoidErrorPresenter.showDownloadError(activity, getCause());
                }
            });
        }
        builder.show();
    }

    @Override
    public void executeWithApplication(Context context) {
        // Background presentation is handled by VoidErrorPresenter.
    }
}
