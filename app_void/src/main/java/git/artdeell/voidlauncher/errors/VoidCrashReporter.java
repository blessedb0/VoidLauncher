package git.artdeell.voidlauncher.errors;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import git.artdeell.voidlauncher.VoidBuildInfo;
import git.artdeell.voidlauncher.VoidAppInfo;
import git.artdeell.voidlauncher.io.VoidFiles;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;

import android.util.AtomicFile;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** VOID-owned crash report persistence. */
public final class VoidCrashReporter {
    private static final String TAG = "VoidCrashReport";

    private VoidCrashReporter() {
    }

    public static CrashReport save(Context context, Throwable throwable) {
        File gameHome = null;
        File crashRoot = null;
        boolean storageAllowed = false;
        try {
            gameHome = VoidStoragePaths.getGameStorageRoot(context);
            storageAllowed = (Build.VERSION.SDK_INT < 23 || Build.VERSION.SDK_INT >= 29
                    || ActivityCompat.checkSelfPermission(context,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
                    && gameHome != null;
            crashRoot = storageAllowed ? gameHome : VoidRuntimePaths.getDataDirectory(context);
        } catch (Throwable pathFailure) {
            Log.e(TAG, "Unable to resolve primary crash-report storage", pathFailure);
        }
        if (crashRoot == null) {
            try {
                crashRoot = context.getCacheDir();
            } catch (Throwable cacheFailure) {
                Log.e(TAG, "Unable to resolve fallback crash-report storage", cacheFailure);
            }
        }
        if (crashRoot == null) {
            return new CrashReport(new File("latestcrash.txt"), storageAllowed, false);
        }
        File crashFile = new File(crashRoot, "latestcrash.txt");

        boolean savedSuccessfully = false;
        try {
            VoidFiles.ensureParentDirectory(crashFile);
            AtomicFile atomicFile = new AtomicFile(crashFile);
            FileOutputStream stream = null;
            boolean committed = false;
            try {
                stream = atomicFile.startWrite();
                BufferedWriter output = new BufferedWriter(
                        new OutputStreamWriter(stream, StandardCharsets.UTF_8));
                output.append(VoidAppInfo.APP_NAME).append(" crash report\n");
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US);
                output.append(" - Time: ").append(dateFormat.format(new Date())).append("\n");
                output.append(" - Device: ").append(Build.PRODUCT).append(" ").append(Build.MODEL).append("\n");
                output.append(" - Android version: ").append(Build.VERSION.RELEASE).append("\n");
                output.append(" - Launcher version: ").append(VoidBuildInfo.VERSION_NAME).append("\n");
                output.append(" - Build type: ").append(VoidBuildInfo.BUILD_TYPE).append("\n");
                output.append(" - Crash stack trace:\n");
                output.append(Log.getStackTraceString(throwable));
                output.flush();
                stream.getFD().sync();
                atomicFile.finishWrite(stream);
                committed = true;
                savedSuccessfully = true;
            } finally {
                if (!committed && stream != null) {
                    atomicFile.failWrite(stream);
                }
            }
        } catch (Throwable saveFailure) {
            Log.e(TAG, "Exception while saving crash stack trace", saveFailure);
            Log.e(TAG, "Original crash stack trace", throwable);
        }
        return new CrashReport(crashFile, storageAllowed, savedSuccessfully);
    }

    public static final class CrashReport {
        public final File file;
        public final boolean storageAllowed;
        public final boolean savedSuccessfully;

        private CrashReport(File file, boolean storageAllowed, boolean savedSuccessfully) {
            this.file = file;
            this.storageAllowed = storageAllowed;
            this.savedSuccessfully = savedSuccessfully;
        }
    }
}
