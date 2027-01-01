package git.artdeell.voidlauncher.ui.launcher;

import git.artdeell.voidlauncher.ui.base.VoidBaseActivity;
import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.navigation.VoidNavigation;

import static android.content.res.Configuration.ORIENTATION_PORTRAIT;
import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.system.Os;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentContainerView;
import androidx.fragment.app.FragmentManager;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.voidlauncher.auth.accounts.Account;
import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.ui.home.VoidHomeFragment;
import git.artdeell.voidlauncher.ui.home.VoidHomeHost;
import git.artdeell.voidlauncher.ui.auth.MicrosoftLoginFragment;
import git.artdeell.voidlauncher.ui.auth.SelectAuthFragment;
import git.artdeell.voidlauncher.ui.auth.VoidAccountSpinner;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.controls.ui.VoidCustomControlsActivity;
import git.artdeell.voidlauncher.ui.auth.VoidAuthenticationHost;
import git.artdeell.voidlauncher.auth.AuthType;
import git.artdeell.voidlauncher.instances.model.VoidInstance;
import git.artdeell.voidlauncher.instances.install.VoidInstanceInstaller;

import git.artdeell.voidlauncher.ui.launcher.VoidContextAwareDoneListener;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;
import git.artdeell.voidlauncher.concurrent.VoidMainThread;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.util.VoidText;
import git.artdeell.voidlauncher.cache.VoidIconCacheJanitor;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.ui.preferences.VoidPreferenceFragment;
import git.artdeell.voidlauncher.ui.preferences.VoidPreferenceHost;
import git.artdeell.voidlauncher.progress.VoidTaskCountListener;
import git.artdeell.voidlauncher.progress.VoidProgressManager;
import git.artdeell.voidlauncher.ui.VoidNavigationController;
import git.artdeell.voidlauncher.progress.VoidProgressServiceKeeper;
import git.artdeell.voidlauncher.version.VoidVersionCatalogDownloader;
import git.artdeell.voidlauncher.version.VoidMinecraftMetadata;
import git.artdeell.voidlauncher.minecraft.download.VoidMinecraftDownloader;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;
import git.artdeell.voidlauncher.state.VoidExtraKeys;
import git.artdeell.voidlauncher.state.VoidExtraListener;
import git.artdeell.voidlauncher.state.VoidExtraStore;
import git.artdeell.voidlauncher.diagnostics.VoidStartupDiagnostics;

public class VoidLauncherActivity extends VoidBaseActivity implements VoidPreferenceHost, VoidHomeHost, VoidAuthenticationHost {
    public static final String SETTING_FRAGMENT_TAG = "SETTINGS_FRAGMENT";

    private FragmentContainerView mFragmentView;
    private ImageButton mSettingsButton;
    private VoidNavigationController mVoidNavigationController;
    private ProgressLayout mProgressLayout;
    private VoidProgressServiceKeeper mProgressServiceKeeper;
    private NotificationManager mNotificationManager;
    private boolean mFragmentCallbacksRegistered;
    private boolean mVersionCatalogLoading;
    private boolean mLaunchPendingVersionCatalog;
    private ActivityResultLauncher<String> mRequestPermissionLauncher;

    /* Allows to switch from one button "type" to another */
    private final FragmentManager.FragmentLifecycleCallbacks mFragmentCallbackListener = new FragmentManager.FragmentLifecycleCallbacks() {
        @Override
        public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
            if (mSettingsButton != null) {
                mSettingsButton.setImageDrawable(ContextCompat.getDrawable(getBaseContext(), f instanceof VoidHomeFragment
                        ? R.drawable.void_ic_settings : R.drawable.void_ic_display));
            }
            updateVoidNavigationSelection(f);
        }
    };

    /* Listener for the settings fragment */
    private final View.OnClickListener mSettingButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if(manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if(fragment instanceof VoidHomeFragment){
            VoidNavigation.swapFragment(this, VoidPreferenceFragment.class, SETTING_FRAGMENT_TAG, null);
        } else{
            // The setting button doubles as a home button now
            VoidNavigation.backToMainMenu(this);
        }
    };

    private final VoidExtraListener<Boolean> mLaunchGameListener = (key, value) -> {
        launchSelectedInstance();
        return false;
    };

    /** Direct VOID home-screen action; the event listener remains as a compatibility adapter. */
    private void launchSelectedInstance() {
        final long playRequestedAtMs = SystemClock.elapsedRealtime();
        if(!ProgressLayout.ensureNoOngoingTasks(this)) return;

        VoidInstance selectedInstance = VoidApplication.getInstance().getInstanceRepository().loadSelectedInstanceModel();

        if(selectedInstance == null) {
            Toast.makeText(this, R.string.no_instance, Toast.LENGTH_LONG).show();
            return;
        }

        if(selectedInstance.installer != null) {
            selectedInstance.installer.start();
            return;
        }

        if (!VoidText.isValidString(selectedInstance.versionId)){
            Toast.makeText(this, R.string.error_no_version, Toast.LENGTH_LONG).show();
            return;
        }

        if(VoidApplication.getInstance().getAccountRepository().getCurrent() == null){
            Toast.makeText(this, R.string.no_saved_accounts, Toast.LENGTH_LONG).show();
            onAuthenticationMethodRequested();
            return;
        }
        boolean latestAlias = VoidInstance.VERSION_LATEST_RELEASE.equals(selectedInstance.versionId)
                || VoidInstance.VERSION_LATEST_SNAPSHOT.equals(selectedInstance.versionId);
        if (latestAlias && VoidMinecraftMetadata.getManifest() == null) {
            loadVersionCatalog(true);
            Toast.makeText(this, "Carregando a lista de versões do Minecraft...", Toast.LENGTH_SHORT).show();
            return;
        }

        String normalizedVersionId = VoidMinecraftMetadata.normalizeVersionId(selectedInstance.versionId);
        if (!VoidText.isValidString(normalizedVersionId)) {
            Toast.makeText(this, R.string.error_no_version, Toast.LENGTH_LONG).show();
            return;
        }

        JVersionList.Version mcVersion = VoidMinecraftMetadata.getListedVersion(normalizedVersionId);
        // Installed mod-loader profiles may not be present in Mojang's public manifest.
        // The downloader can process their local JSON directly, including inherited metadata.
        java.io.File localVersionMetadata = VoidMinecraftDownloader.createGameJsonPath(normalizedVersionId);
        boolean hasLocalMetadata = localVersionMetadata.isFile() && localVersionMetadata.canRead();
        if (mcVersion == null && !hasLocalMetadata) {
            if (VoidMinecraftMetadata.getManifest() == null) {
                loadVersionCatalog(true);
                Toast.makeText(this, "Carregando a lista de versões do Minecraft...", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.error_no_version, Toast.LENGTH_LONG).show();
            }
            return;
        }
        new VoidMinecraftDownloader().start(
                this.getAssets(),
                mcVersion,
                normalizedVersionId,
                new VoidContextAwareDoneListener(this, normalizedVersionId, playRequestedAtMs)
        );
        return;
    
    }


    /** Load the Minecraft manifest once and resume a queued Play action only after it is ready. */
    private void loadVersionCatalog(boolean launchWhenReady) {
        if (launchWhenReady) mLaunchPendingVersionCatalog = true;
        if (mVersionCatalogLoading) return;
        mVersionCatalogLoading = true;
        new VoidVersionCatalogDownloader().getVersionList(versions -> runOnUiThread(() -> {
            mVersionCatalogLoading = false;
            if (versions != null) {
                VoidExtraStore.setValue(VoidExtraKeys.RELEASE_TABLE, versions);
            } else {
                VoidExtraStore.removeValue(VoidExtraKeys.RELEASE_TABLE);
            }
            if (!mLaunchPendingVersionCatalog) return;
            mLaunchPendingVersionCatalog = false;
            if (versions == null) {
                Toast.makeText(this, R.string.error_no_version, Toast.LENGTH_LONG).show();
                return;
            }
            launchSelectedInstance();
        }));
    }

    @Override
    public void requestGameLaunch() {
        launchSelectedInstance();
    }

    @Override
    public void refreshAccountSpinner() {
        VoidAccountSpinner spinner = findViewById(R.id.account_spinner);
        if (spinner != null) spinner.reloadAccounts();
    }

    @Override
    public void onAuthorizationCode(AuthType authType, String authorizationResult) {
        VoidAccountSpinner spinner = findViewById(R.id.account_spinner);
        if (spinner != null) spinner.onAuthorizationCode(authType, authorizationResult);
    }

    @Override
    public boolean onLocalAccountRequested(String username) {
        VoidAccountSpinner spinner = findViewById(R.id.account_spinner);
        return spinner != null && spinner.onLocalAccountRequested(username);
    }

    @Override
    public void onAuthenticationMethodRequested() {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof VoidHomeFragment)) return;
        VoidNavigation.swapFragment(this, SelectAuthFragment.class, SelectAuthFragment.TAG, null);
    }

    private final VoidTaskCountListener mDoubleLaunchPreventionListener = taskCount -> {
        // Hide the notification that starts the game if there are tasks executing.
        // Prevents the user from trying to launch the game with tasks ongoing.
        if(taskCount > 0) {
            VoidMainThread.post(() ->
                    mNotificationManager.cancel(VoidNotificationManager.NOTIFICATION_ID_GAME_START)
            );
        }
        return false;
    };
    @Override
    protected boolean shouldIgnoreNotch() {
        return getResources().getConfiguration().orientation == ORIENTATION_PORTRAIT;
    }

    @Override
    public boolean setFullscreen() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        long activityStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.onCreate");
        super.onCreate(savedInstanceState);
        VoidStartupDiagnostics.end("LauncherActivity.baseActivity", activityStartedAt);
        long contentStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.setContentView");
        setContentView(R.layout.activity_void_launcher);
        VoidStartupDiagnostics.end("LauncherActivity.setContentView", contentStartedAt);
        long substitutionStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.prepareSubstitutionMap");
        VoidMinecraftDownloader.prepareSubstitutionMap(getAssets());
        VoidStartupDiagnostics.end("LauncherActivity.prepareSubstitutionMap", substitutionStartedAt);

        try {
            Os.setenv("TMPDIR", VoidRuntimePaths.getCacheDirectory(this).getAbsolutePath(), true);
        } catch (Exception e) {
            // TMPDIR is an optimization for temporary native files, not a reason
            // to abort the entire launcher when Android rejects the environment update.
            Log.w("VoidLauncherActivity", "Unable to configure TMPDIR; using the platform default", e);
        }

        long cacheStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.scheduleIconCacheJanitor");
        VoidIconCacheJanitor.runJanitor();
        VoidStartupDiagnostics.end("LauncherActivity.scheduleIconCacheJanitor", cacheStartedAt);

        getWindow().setBackgroundDrawable(null);
        long bindViewsStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.bindViews");
        bindViews();
        VoidStartupDiagnostics.end("LauncherActivity.bindViews", bindViewsStartedAt);
        mRequestPermissionLauncher = this.registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isAllowed -> {
                    if(!isAllowed) VoidMainThread.post(() -> Toast.makeText(this, R.string.notification_permission_toast, Toast.LENGTH_LONG).show());
                }
        );
        checkNotificationPermission();

        mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        VoidProgressManager.addTaskCountListener(mDoubleLaunchPreventionListener);
        VoidProgressManager.addTaskCountListener((mProgressServiceKeeper = new VoidProgressServiceKeeper(this)));

        mSettingsButton.setOnClickListener(mSettingButtonListener);
        long navigationStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.bindNavigation");
        bindVoidNavigation();
        VoidStartupDiagnostics.end("LauncherActivity.bindNavigation", navigationStartedAt);
        VoidProgressManager.addTaskCountListener(mProgressLayout);

        VoidExtraStore.addListener(VoidExtraKeys.LAUNCH_GAME, mLaunchGameListener);

        long catalogStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.scheduleVersionCatalog");
        loadVersionCatalog(false);
        VoidStartupDiagnostics.end("LauncherActivity.scheduleVersionCatalog", catalogStartedAt);

        mProgressLayout.observe(ProgressLayout.DOWNLOAD_GAME);
        mProgressLayout.observe(ProgressLayout.UNPACK_RUNTIME);
        mProgressLayout.observe(ProgressLayout.INSTALL_MODPACK);
        mProgressLayout.observe(ProgressLayout.AUTHENTICATE);
        mProgressLayout.observe(ProgressLayout.DOWNLOAD_VERSION_LIST);
        mProgressLayout.observe(ProgressLayout.INSTANCE_INSTALL);
        mProgressLayout.observe(ProgressLayout.DATA_MIGRATION);
        VoidStartupDiagnostics.end("LauncherActivity.onCreate", activityStartedAt);
    }

    @Override
    protected void onResume() {
        long resumeStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.onResume");
        super.onResume();
        if (isFinishing()) {
            VoidStartupDiagnostics.end("LauncherActivity.onResume.finishing", resumeStartedAt);
            return;
        }
        VoidContextExecutor.setActivity(this);
        long installCheckStartedAt = VoidStartupDiagnostics.begin("LauncherActivity.postInstallCheck");
        VoidInstanceInstaller.postInstallCheck(this);
        VoidStartupDiagnostics.end("LauncherActivity.postInstallCheck", installCheckStartedAt);
        VoidStartupDiagnostics.end("LauncherActivity.onResume", resumeStartedAt);
    }

    @Override
    protected void onPause() {
        super.onPause();
        VoidContextExecutor.clearActivity(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!mFragmentCallbacksRegistered) {
            getSupportFragmentManager().registerFragmentLifecycleCallbacks(mFragmentCallbackListener, true);
            mFragmentCallbacksRegistered = true;
        }
    }

    @Override
    protected void onStop() {
        if (mFragmentCallbacksRegistered) {
            getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(mFragmentCallbackListener);
            mFragmentCallbacksRegistered = false;
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (mProgressLayout != null) {
            mProgressLayout.cleanUpObservers();
            VoidProgressManager.removeTaskCountListener(mProgressLayout);
        }
        if (mProgressServiceKeeper != null) {
            VoidProgressManager.removeTaskCountListener(mProgressServiceKeeper);
        }
        VoidProgressManager.removeTaskCountListener(mDoubleLaunchPreventionListener);
        VoidExtraStore.removeListener(VoidExtraKeys.LAUNCH_GAME, mLaunchGameListener);
        VoidContextExecutor.clearActivity(this);
        super.onDestroy();
    }

    /** Custom implementation to feel more natural when a backstack isn't present */
    @Override
    public void onBackPressed() {
        MicrosoftLoginFragment fragment = (MicrosoftLoginFragment) getVisibleFragment(MicrosoftLoginFragment.TAG);
        if(fragment != null){
            if(fragment.canGoBack()){
                fragment.goBack();
                return;
            }
        }

        super.onBackPressed();
    }

    @SuppressWarnings("SameParameterValue")
    private Fragment getVisibleFragment(String tag){
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(tag);
        if(fragment != null && fragment.isVisible()) {
            return fragment;
        }
        return null;
    }

    @SuppressWarnings("unused")
    private Fragment getVisibleFragment(int id){
        Fragment fragment = getSupportFragmentManager().findFragmentById(id);
        if(fragment != null && fragment.isVisible()) {
            return fragment;
        }
        return null;
    }

    @Override
    public void askForPermission(int minApi, final String permission) {
        if(Build.VERSION.SDK_INT < minApi) return;
        mRequestPermissionLauncher.launch(permission);
    }
    @Override
    public boolean checkForPermission(int minApi, final String permission) {
        return Build.VERSION.SDK_INT < minApi ||
                ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_DENIED;
    }
    @Override
    public boolean checkForPermissionRationale(int minApi, final String permission) {
        return checkForPermission(minApi, permission) || ActivityCompat.shouldShowRequestPermissionRationale(this, permission);
    }

    @Override
    public void onPreferenceBackRequested() {
        onBackPressed();
    }

    private void checkNotificationPermission() {
        if(VoidLauncherPreferences.PREF_SKIP_NOTIFICATION_PERMISSION_CHECK ||
            this.checkForPermission(33, Manifest.permission.POST_NOTIFICATIONS)) {
            return;
        }
        showNotificationPermissionReasoning();
    }

    // Call async
    private void checkPreviousInstalls(){
        final String[] packages = {"git.artdeell.mojo", "git.artdeell.mojo.debug", "git.artdeell.mojo.pub"};
        for(String s : packages){
            Intent i = getPackageManager().getLaunchIntentForPackage(s);
            if(i == null) continue;
            VoidMainThread.post(() ->
                    new AlertDialog.Builder(this)
                        .setTitle(R.string.migration_progress_warning_title)
                        .setMessage(R.string.migration_notice)
                        .setPositiveButton(android.R.string.ok, (d, button) -> VoidLauncherPreferences.DEFAULT_PREF.edit().putBoolean("migrationNotice", false).apply())
                        .setOnDismissListener(d -> VoidLauncherPreferences.PREF_MIGRATION_NOTICE = false)
                        .show());
            break;
        }
    }

    private void showNotificationPermissionReasoning() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.notification_permission_dialog_title)
                .setMessage(R.string.notification_permission_dialog_text)
                .setPositiveButton(android.R.string.ok, (d, w) ->
                        askForPermission(33, Manifest.permission.POST_NOTIFICATIONS))
                .setNegativeButton(android.R.string.cancel, (d, w)-> handleNoNotificationPermission())
                .show();
    }

    private void handleNoNotificationPermission() {
        VoidLauncherPreferences.PREF_SKIP_NOTIFICATION_PERMISSION_CHECK = true;
        VoidLauncherPreferences.DEFAULT_PREF.edit()
                .putBoolean(VoidLauncherPreferences.PREF_KEY_SKIP_NOTIFICATION_CHECK, true)
                .apply();
    }

    /**
     * Keep the landscape sidebar in sync with the fragment actually displayed.
     * The selected state must never be hard-coded to Home while the Store is open.
     */
    private void updateVoidNavigationSelection(@NonNull Fragment fragment) {
        if (mVoidNavigationController == null) return;
        int selectedItem = fragment instanceof VoidHomeFragment ? R.id.void_nav_home
                : fragment instanceof git.artdeell.voidlauncher.store.ui.VoidStoreFragment ? R.id.void_nav_store
                : fragment instanceof VoidPreferenceFragment ? R.id.void_nav_settings
                : fragment instanceof git.artdeell.voidlauncher.instances.ui.VoidInstanceEditorFragment
                        || fragment instanceof git.artdeell.voidlauncher.instances.ui.VoidProfileTypeSelectFragment
                        ? R.id.void_nav_instances
                : View.NO_ID;
        mVoidNavigationController.select(selectedItem);
    }

    /** Bind the VOID-owned navigation controller to the existing launcher actions. */
    private void bindVoidNavigation() {
        mVoidNavigationController = new VoidNavigationController(findViewById(android.R.id.content));
        mVoidNavigationController.bind(new VoidNavigationController.Actions() {
            @Override public void onHome() {
                Fragment current = getSupportFragmentManager().findFragmentById(mFragmentView.getId());
                if (!(current instanceof VoidHomeFragment)) mSettingsButton.performClick();
            }
            @Override public void onInstances() {
                Fragment current = getSupportFragmentManager().findFragmentById(mFragmentView.getId());
                if (current instanceof VoidHomeFragment) {
                    ((VoidHomeFragment) current).openInstanceManager();
                } else {
                    Toast.makeText(VoidLauncherActivity.this, R.string.void_return_home_for_instances, Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onStore() {
                VoidNavigation.swapFragment(VoidLauncherActivity.this, git.artdeell.voidlauncher.store.ui.VoidStoreFragment.class,
                        git.artdeell.voidlauncher.store.ui.VoidStoreFragment.TAG, null);
            }
            @Override public void onControls() {
                startActivity(new Intent(VoidLauncherActivity.this, VoidCustomControlsActivity.class));
            }
            @Override public void onSettings() {
                mSettingsButton.performClick();
            }
        });
    }

    private void bindViews(){
        mFragmentView = findViewById(R.id.container_fragment);
        mSettingsButton = findViewById(R.id.setting_button);
        mProgressLayout = findViewById(R.id.progress_layout);
    }
}
