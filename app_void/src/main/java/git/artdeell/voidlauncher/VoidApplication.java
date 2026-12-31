package git.artdeell.voidlauncher;

import android.app.Application;
import android.app.ActivityManager;
import android.os.Build;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Environment;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import git.artdeell.voidlauncher.VoidBuildInfo;
import git.artdeell.voidlauncher.auth.accounts.VoidAccountRepository;
import git.artdeell.voidlauncher.instances.data.VoidInstanceRepository;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;

import git.artdeell.voidlauncher.ui.VoidFatalErrorActivity;
import git.artdeell.voidlauncher.errors.VoidCrashReporter;
import git.artdeell.voidlauncher.errors.VoidCrashReportText;
import git.artdeell.voidlauncher.diagnostics.VoidStartupDiagnostics;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.locale.VoidLocaleManager;
import git.artdeell.voidlauncher.assets.VoidAssetManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class VoidApplication extends Application {
    private static volatile VoidApplication sInstance;
    private volatile VoidAccountRepository mAccountRepository;
    private volatile VoidInstanceRepository mInstanceRepository;

    public static VoidApplication getInstance() {
        VoidApplication instance = sInstance;
        if (instance == null) throw new IllegalStateException("VoidApplication has not been created");
        return instance;
    }

    public VoidInstanceRepository getInstanceRepository() {
        VoidInstanceRepository repository = mInstanceRepository;
        if (repository != null) return repository;
        synchronized (this) {
            repository = mInstanceRepository;
            if (repository == null) {
                SharedPreferences preferences = VoidLauncherPreferences.DEFAULT_PREF;
                if (preferences == null) {
                    preferences = PreferenceManager.getDefaultSharedPreferences(this);
                    VoidLauncherPreferences.DEFAULT_PREF = preferences;
                }
                File gameHome = VoidStoragePaths.getGameStorageRoot(this);
                if (gameHome == null) {
                    File externalStorage = Environment.getExternalStorageDirectory();
                    if (externalStorage != null) {
                        // Keep discovering the pre-scoped-storage directory while it is unavailable.
                        gameHome = new File(externalStorage, VoidStoragePaths.LEGACY_GAME_DIRECTORY);
                    }
                }
                if (gameHome == null) gameHome = new File(getFilesDir(), "game");
                repository = new VoidInstanceRepository(gameHome, preferences);
                mInstanceRepository = repository;
            }
        }
        return repository;
    }

    public VoidAccountRepository getAccountRepository() {
        VoidAccountRepository repository = mAccountRepository;
        if (repository != null) return repository;
        synchronized (this) {
            repository = mAccountRepository;
            if (repository == null) {
                SharedPreferences preferences = VoidLauncherPreferences.DEFAULT_PREF;
                if (preferences == null) {
                    preferences = PreferenceManager.getDefaultSharedPreferences(this);
                    VoidLauncherPreferences.DEFAULT_PREF = preferences;
                }
                File accountDirectory = VoidRuntimePaths.getAccountDirectory(this);
                File cacheDirectory = getCacheDir();
                repository = new VoidAccountRepository(accountDirectory, cacheDirectory, preferences);
                mAccountRepository = repository;
            }
        }
        return repository;
    }

    public static final String CRASH_REPORT_TAG = "VoidCrashReport";
    public static final ExecutorService sExecutorService = new ThreadPoolExecutor(4, 4, 500,
            TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());

    private String getCurrentProcessName() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return Application.getProcessName();
        }

        ActivityManager manager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        if (manager != null) {
            try {
                int pid = android.os.Process.myPid();
                java.util.List<ActivityManager.RunningAppProcessInfo> processes =
                        manager.getRunningAppProcesses();
                if (processes != null) {
                    for (ActivityManager.RunningAppProcessInfo process : processes) {
                        if (process.pid == pid) return process.processName;
                    }
                }
            } catch (SecurityException ignored) {
                // Fall through to the per-process procfs source.
            }
        }

        try (FileInputStream input = new FileInputStream("/proc/self/cmdline")) {
            byte[] buffer = new byte[256];
            int count = input.read(buffer);
            if (count > 0) {
                int length = 0;
                while (length < count && buffer[length] != 0) length++;
                if (length > 0) return new String(buffer, 0, length, StandardCharsets.UTF_8);
            }
        } catch (IOException | SecurityException ignored) {
        }
        return null;
    }

    private void installFatalErrorHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                VoidCrashReporter.CrashReport report = VoidCrashReporter.save(this, throwable);
                VoidFatalErrorActivity.showError(
                        this,
                        report.file.getAbsolutePath(),
                        report.savedSuccessfully,
                        VoidCrashReportText.summarize(throwable)
                );
            } catch (Throwable presentationFailure) {
                Log.e(CRASH_REPORT_TAG, "Unable to open fatal error UI: "
                        + VoidCrashReportText.summarize(presentationFailure));
            } finally {
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        });
    }

    @Override
    public void onCreate() {
        long startupStartedAt = VoidStartupDiagnostics.begin("Application.onCreate");
        super.onCreate();
        sInstance = this;

        // The crash UI runs in a dedicated lightweight process. Do not unpack runtimes,
        // initialize launcher repositories, or install another fatal-error handler there.
        String processName = getCurrentProcessName();
        if (VoidProcessIdentity.isCrashProcess(getPackageName(), processName)) {
            VoidStartupDiagnostics.end("Application.onCreate.crashProcess", startupStartedAt);
            return;
        }
        VoidStartupDiagnostics.end("Application.processIdentity", startupStartedAt);

        long preferencesStartedAt = VoidStartupDiagnostics.begin("Application.preferences");
        if (VoidLauncherPreferences.DEFAULT_PREF == null) {
            VoidLauncherPreferences.DEFAULT_PREF = PreferenceManager.getDefaultSharedPreferences(this);
        }
        VoidStartupDiagnostics.end("Application.preferences", preferencesStartedAt);
        VoidContextExecutor.setApplication(this);
        // Disable fatal errors on gplay so the platform can collect crash data.
        //noinspection ConstantValue
        if (!VoidBuildInfo.BUILD_TYPE.equals("gplay")) installFatalErrorHandler();

        try {
            long bootstrapStartedAt = VoidStartupDiagnostics.begin("Application.bootstrap");
            if (VoidStoragePaths.getGameStorageRoot(this) != null) {
                VoidLauncherPreferences.loadPreferences(this);
            }

            // Force x86 lib directory for Asus x86 based zenfones.
            if (VoidArchitecture.isx86Device() && VoidArchitecture.is32BitsDevice()) {
                String originalJNIDirectory = getApplicationInfo().nativeLibraryDir;
                getApplicationInfo().nativeLibraryDir = originalJNIDirectory.substring(0,
                        originalJNIDirectory.lastIndexOf("/"))
                        .concat("/x86");
            }
            // The launcher process owns runtime installation. Game and GUI-installer processes
            // consume the installed runtime and must not race a second extraction into the same tree.
            long runtimeScheduleStartedAt = VoidStartupDiagnostics.begin("Application.scheduleRuntimeInstall");
            if (VoidProcessIdentity.isLauncherProcess(getPackageName(), processName)) {
                VoidAssetManager.unpackRuntime(getAssets());
            }
            VoidStartupDiagnostics.end("Application.scheduleRuntimeInstall", runtimeScheduleStartedAt);
            VoidStartupDiagnostics.end("Application.bootstrap", bootstrapStartedAt);
            VoidStartupDiagnostics.end("Application.onCreate", startupStartedAt);
        } catch (Throwable throwable) {
            VoidStartupDiagnostics.end("Application.onCreate.failed", startupStartedAt);
            try {
                VoidCrashReporter.CrashReport report = VoidCrashReporter.save(this, throwable);
                Intent ferrorIntent = new Intent(this, VoidFatalErrorActivity.class);
                ferrorIntent.putExtra("savePath", report.file.getAbsolutePath());
                ferrorIntent.putExtra("reportSaved", report.savedSuccessfully);
                ferrorIntent.putExtra("errorSummary", VoidCrashReportText.summarize(throwable));
                ferrorIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(ferrorIntent);
            } catch (Throwable presentationFailure) {
                Log.e(CRASH_REPORT_TAG, "Unable to open startup error UI: "
                        + VoidCrashReportText.summarize(presentationFailure));
            } finally {
                // The startup process is partially initialized; keep the crash UI isolated and
                // force a clean Application.onCreate() if the user chooses to restart.
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        }
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        if (sInstance == this) sInstance = null;
        VoidContextExecutor.clearApplication();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(VoidLocaleManager.setLocale(base));
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        VoidLocaleManager.setLocale(this);
    }
}
