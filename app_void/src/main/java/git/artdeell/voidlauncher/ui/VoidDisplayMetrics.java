package git.artdeell.voidlauncher.ui;

import android.app.Activity;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;

import java.util.Objects;

/** VOID-owned physical/window display metrics resolver. */
public final class VoidDisplayMetrics {
    private static volatile DisplayMetrics currentDisplayMetrics;

    private VoidDisplayMetrics() {
    }

    public static DisplayMetrics getDisplayMetrics(Activity activity) {
        DisplayMetrics metrics;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && (activity.isInMultiWindowMode() || activity.isInPictureInPictureMode())) {
            metrics = activity.getResources().getDisplayMetrics();
        } else {
            metrics = new DisplayMetrics();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Objects.requireNonNull(activity.getDisplay()).getRealMetrics(metrics);
            } else {
                activity.getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
            }
        }
        currentDisplayMetrics = metrics;
        return metrics;
    }

    public static DisplayMetrics getCurrentDisplayMetrics() {
        return currentDisplayMetrics;
    }
}
