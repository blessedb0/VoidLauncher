package git.artdeell.mojo;

import android.content.Context;

import androidx.annotation.Keep;

import git.artdeell.voidlauncher.ui.VoidExitActivity;

/** @deprecated Native exit callbacks are implemented by VOID. */
@Keep
@Deprecated
public class ExitActivity extends VoidExitActivity {
    /** JNI compatibility entry point; preserve this exact class and method signature. */
    @Keep
    @SuppressWarnings("unused")
    public static void showExitMessage(Context context, int code, boolean isSignal) {
        VoidExitActivity.showExitMessage(context, code, isSignal);
    }
}
