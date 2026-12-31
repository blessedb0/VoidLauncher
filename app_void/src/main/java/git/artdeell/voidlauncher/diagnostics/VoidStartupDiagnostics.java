package git.artdeell.voidlauncher.diagnostics;

import android.os.SystemClock;
import android.util.Log;

import git.artdeell.voidlauncher.VoidBuildInfo;

/** Debug-only timing markers for diagnosing launcher process startup stalls. */
public final class VoidStartupDiagnostics {
    private static final String TAG = "VoidStartup";
    private static final boolean ENABLED = VoidBuildInfo.DEBUG;

    private VoidStartupDiagnostics() {
    }

    public static long begin(String stage) {
        if (!ENABLED) return 0L;
        long startedAt = SystemClock.elapsedRealtime();
        Log.i(TAG, "BEGIN " + stage);
        return startedAt;
    }

    public static void end(String stage, long startedAt) {
        if (!ENABLED || startedAt == 0L) return;
        Log.i(TAG, "END " + stage + " elapsedMs="
                + (SystemClock.elapsedRealtime() - startedAt));
    }
}
