package git.artdeell.voidlauncher.ui.window;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import androidx.annotation.RequiresApi;

import git.artdeell.mojo.R;

/** VOID-owned Android window, system-bar, cutout and display-metrics controller. */
public final class VoidWindowController {
    private static volatile DisplayMetrics currentDisplayMetrics;

    private VoidWindowController() {
    }

    public static void setInsetsMode(Activity activity, boolean noSystemBars, boolean ignoreNotch) {
        Window window = activity.getWindow();
        View insetView = activity.findViewById(android.R.id.content);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInMultiWindowMode()) {
            noSystemBars = false;
        }

        int backgroundColor = !noSystemBars
                ? activity.getResources().getColor(R.color.background_status_bar)
                : Color.BLACK;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            setCutoutMode(window, ignoreNotch);
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            setLegacyFullscreen(insetView, noSystemBars);
            return;
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            window.setDecorFitsSystemWindows(false);
        }

        WindowInsetsController controller = window.getInsetsController();
        if (controller != null) {
            controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            if (noSystemBars) controller.hide(WindowInsets.Type.systemBars());
            else controller.show(WindowInsets.Type.systemBars());
        }

        boolean fullscreen = noSystemBars;
        insetView.setOnApplyWindowInsetsListener((view, windowInsets) -> {
            int insetMask = 0;
            if (!fullscreen) insetMask |= WindowInsets.Type.systemBars();
            if (!ignoreNotch) insetMask |= WindowInsets.Type.displayCutout();
            if (insetMask != 0) {
                Insets insets = windowInsets.getInsets(insetMask);
                view.setBackground(new VoidInsetBackground(insets, backgroundColor));
                insetView.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            } else {
                insetView.setPadding(0, 0, 0, 0);
                view.setBackground(null);
            }
            return WindowInsets.CONSUMED;
        });
        insetView.requestApplyInsets();
    }

    public static DisplayMetrics getDisplayMetrics(Activity activity) {
        DisplayMetrics metrics = new DisplayMetrics();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && (activity.isInMultiWindowMode() || activity.isInPictureInPictureMode())) {
            metrics = activity.getResources().getDisplayMetrics();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (activity.getDisplay() == null) {
                throw new IllegalStateException("Activity display is unavailable");
            }
            activity.getDisplay().getRealMetrics(metrics);
        } else {
            activity.getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        }
        currentDisplayMetrics = metrics;
        return metrics;
    }

    public static float dpToPx(float dp) {
        DisplayMetrics metrics = currentDisplayMetrics;
        if (metrics == null) throw new IllegalStateException("Display metrics are not initialized");
        return dp * metrics.density;
    }

    public static float pxToDp(float px) {
        DisplayMetrics metrics = currentDisplayMetrics;
        if (metrics == null) throw new IllegalStateException("Display metrics are not initialized");
        return px / metrics.density;
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private static void setCutoutMode(Window window, boolean ignoreNotch) {
        WindowManager.LayoutParams params = window.getAttributes();
        params.layoutInDisplayCutoutMode = ignoreNotch
                ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER;
        window.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
    }

    @SuppressWarnings("deprecation")
    private static void setLegacyFullscreen(View insetView, boolean fullscreen) {
        View.OnSystemUiVisibilityChangeListener listener = visibility -> {
            if (fullscreen && (visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                insetView.setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
            } else if (!fullscreen) {
                insetView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
            }
        };
        listener.onSystemUiVisibilityChange(insetView.getSystemUiVisibility());
        insetView.setOnSystemUiVisibilityChangeListener(listener);
    }
}
