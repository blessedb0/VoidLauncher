package git.artdeell.voidlauncher.errors;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;
import git.artdeell.voidlauncher.util.VoidErrorFormatter;

/** VOID-owned exception that carries localized, user-presentable error context. */
public class VoidPresentableException extends Exception implements VoidContextExecutorTask {
    private static final long serialVersionUID = -7482301619612640658L;

    private final int titleResource;
    private final int subtitleResource;
    private final Object[] subtitleArguments;

    public VoidPresentableException(int subtitleResource) {
        this(R.string.global_error, subtitleResource, (Object[]) null);
    }

    public VoidPresentableException(Throwable cause, int subtitleResource) {
        this(cause, R.string.global_error, subtitleResource);
    }

    public VoidPresentableException(Throwable cause, int subtitleResource, Object... arguments) {
        this(cause, R.string.global_error, subtitleResource, arguments);
    }

    public VoidPresentableException(int titleResource, int subtitleResource) {
        this(titleResource, subtitleResource, (Object[]) null);
    }

    public VoidPresentableException(int titleResource, int subtitleResource, Object... arguments) {
        this.titleResource = titleResource;
        this.subtitleResource = subtitleResource;
        this.subtitleArguments = arguments;
    }

    public VoidPresentableException(Throwable cause, int titleResource, int subtitleResource) {
        this(cause, titleResource, subtitleResource, (Object[]) null);
    }

    public VoidPresentableException(Throwable cause, int titleResource, int subtitleResource,
                                    Object... arguments) {
        super(cause);
        this.titleResource = titleResource;
        this.subtitleResource = subtitleResource;
        this.subtitleArguments = arguments;
    }

    @Override
    public void executeWithApplication(Context context) {
        // Background presentation is handled by VoidErrorPresenter.
    }

    @Override
    public void executeWithActivity(Activity activity) {
        String subtitle = subtitleArguments != null
                ? activity.getString(subtitleResource, subtitleArguments)
                : activity.getString(subtitleResource);
        Throwable cause = getCause();
        if (cause == null) {
            new AlertDialog.Builder(activity)
                    .setTitle(titleResource)
                    .setMessage(subtitle)
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> { })
                    .show();
            return;
        }

        String stackTrace = VoidErrorFormatter.stackTraceToString(cause);
        String message = subtitle + "\n\n" + (cause.getMessage() == null ? stackTrace : cause.getMessage());
        new AlertDialog.Builder(activity)
                .setTitle(titleResource)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> { })
                .setNeutralButton(android.R.string.copy, (dialog, which) -> {
                    ClipboardManager manager = (ClipboardManager)
                            activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (manager != null) {
                        manager.setPrimaryClip(ClipData.newPlainText("error", stackTrace));
                    }
                })
                .show();
    }
}
