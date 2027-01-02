package git.artdeell.voidlauncher.game.ui;

import git.artdeell.voidlauncher.game.ui.VoidGameCursorView;
import git.artdeell.voidlauncher.game.ui.VoidGameView;


import git.artdeell.voidlauncher.game.ui.VoidGameDialogs;
import static git.artdeell.mojo.game.platform.Platform.PLATFORM;
import static git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_ENABLE_GYRO;
import static git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_SUSTAINED_PERFORMANCE;
import static git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_USE_ALTERNATE_SURFACE;
import static git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_VIRTUAL_MOUSE_START;
import static git.artdeell.voidlauncher.preferences.VoidLauncherPreferences.PREF_ZINK_PREFER_SYSTEM_DRIVER;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Keep;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.kdt.LoggerView;

import git.artdeell.voidlauncher.ui.base.VoidBaseActivity;
import git.artdeell.mojo.CallbackBridge;
import git.artdeell.voidlauncher.game.renderer.VoidGameRenderer;
import git.artdeell.voidruntime.VoidRuntimeBridge;
import git.artdeell.voidlauncher.input.VoidKeycodeMapper;
import git.artdeell.voidlauncher.diagnostics.VoidLogger;
import git.artdeell.mojo.Tools;

import git.artdeell.mojo.input.ControlButtonMenuListener;
import git.artdeell.mojo.input.ControlData;
import git.artdeell.mojo.input.ControlDrawerData;
import git.artdeell.mojo.input.ControlJoystickData;
import git.artdeell.mojo.input.ControlLayout;
import git.artdeell.mojo.input.CustomControls;
import git.artdeell.mojo.input.EditorExitable;
import git.artdeell.mojo.input.keyboard.TouchCharInput;
import git.artdeell.mojo.input.mouse.GyroControl;
import git.artdeell.mojo.input.mouse.HotbarView;
import git.artdeell.voidlauncher.instances.model.VoidInstance;

import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;
import git.artdeell.voidlauncher.concurrent.VoidMainThread;
import git.artdeell.mojo.game.platform.Platform;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.mojo.prefs.QuickSettingSideDialog;
import git.artdeell.voidlauncher.game.service.VoidGameService;
import git.artdeell.voidlauncher.assets.VoidAssetManager;
import git.artdeell.voidlauncher.minecraft.options.VoidMinecraftOptions;
import git.artdeell.voidlauncher.auth.accounts.Account;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.game.launch.VoidGameRunner;
import git.artdeell.voidlauncher.errors.VoidErrorPresenter;
import git.artdeell.voidlauncher.ui.dialogs.VoidLifecycleAlertDialog;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;
import git.artdeell.voidlauncher.ui.VoidDisplayUnits;
import git.artdeell.voidlauncher.util.VoidReferences;
import git.artdeell.voidlauncher.diagnostics.VoidLauncherDiagnostics;
import git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.Objects;

import git.artdeell.mojo.R;

public class VoidGameActivity extends VoidBaseActivity implements ControlButtonMenuListener, EditorExitable, ServiceConnection {
    public static final String INTENT_LAUNCH_VERSION = "intent_version";
    public static final String INTENT_LAUNCH_CLASSPATH = "intent_classpath";
    public static final String INTENT_LAUNCH_REQUESTED_AT = "intent_launch_requested_at";

    public static TouchCharInput touchCharInput;
    private VoidGameView launcherGLView;
    private static WeakReference<VoidGameCursorView> weakCursor;
    private LoggerView loggerView;
    private DrawerLayout drawerLayout;
    private ListView navDrawer;
    private View mDrawerPullButton;
    private GyroControl mGyroControl = null;
    private ControlLayout mControlLayout;
    private HotbarView mHotbarView;
    private View mLoadingScreen;
    private VoidGameRenderer mVoidGameRenderer;
    private long mLoadingSessionGeneration;
    private volatile boolean mFirstGameFramePresented;
    private boolean mGameActivityResumed;
    private boolean mLoadingScreenDismissalStarted;
    private long mGameActivityCreatedAtMs;
    private long mPlayRequestedAtMs;

    VoidInstance instance;
    Account account;

    private ArrayAdapter<String> gameActionArrayAdapter;
    private AdapterView.OnItemClickListener gameActionClickListener;
    public ArrayAdapter<String> ingameControlsEditorArrayAdapter;
    public AdapterView.OnItemClickListener ingameControlsEditorListener;
    private VoidGameService.LocalBinder mServiceBinder;

    private QuickSettingSideDialog mQuickSettingSideDialog;

    public static int mForcedPanningHeight = 0;
    public static int mImeHeight = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mGameActivityCreatedAtMs = SystemClock.elapsedRealtime();
        mPlayRequestedAtMs = getIntent().getLongExtra(INTENT_LAUNCH_REQUESTED_AT, 0L);
        if (mPlayRequestedAtMs > 0L) {
            Log.i("VOID-BOOT-TIME", "play_to_game_activity_ms="
                    + (mGameActivityCreatedAtMs - mPlayRequestedAtMs));
        }
        initializeLaunchLogger();
        try {
            mLoadingSessionGeneration = VoidRuntimeBridge.beginGameSession(this);
        } catch (UnsatisfiedLinkError unavailableCallback) {
            mLoadingSessionGeneration = 0L;
            Log.w("VoidGameActivity", "First-frame JNI callback is unavailable; continuing without overlay",
                    unavailableCallback);
        }
        if (mLoadingSessionGeneration <= 0) {
            // First-frame notification is optional UI telemetry: the game process must
            // remain launchable even if the loading-overlay callback cannot be registered.
            Log.w("VoidGameActivity", "First-frame callback unavailable; continuing without the loading overlay");
            VoidLogger.append("[VOID-BOOT] WARNING: first-frame callback unavailable; continuing game launch");
        }
        Log.i("VOID-BOOT-TIME", "first_frame_overlay_enabled="
                + (mLoadingSessionGeneration > 0));
        instance = VoidApplication.getInstance().getInstanceRepository().loadSelectedInstanceModel();
        account = VoidApplication.getInstance().getAccountRepository().getCurrent();
        if(instance == null) {
            VoidLogger.append("[VOID-BOOT] FATAL: selected Minecraft instance could not be loaded");
            Toast.makeText(this, R.string.instance_dir_missing, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        if (account == null) {
            VoidLogger.append("[VOID-BOOT] FATAL: no current account is available in the game process");
            Toast.makeText(this, R.string.no_saved_accounts, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        mVoidGameRenderer = new VoidGameRenderer(instance.getLaunchRenderer());

        if (!PREF_ZINK_PREFER_SYSTEM_DRIVER) {
            mVoidGameRenderer.overrideVulkanDriver();
        } else {
            // A previous game session may have configured Turnip in this process.
            // Clear it so GLFW selects the system Vulkan loader for this session.
            VoidRuntimeBridge.configureCustomVulkanDriver(null, null);
            VoidRuntimeBridge.setQglConfigPath(null);
        }

        try {
            VoidAssetManager.extractDefaultSettings(this, instance.getGameDirectory());
            VoidMinecraftOptions.load(instance.getGameDirectory());
        } catch (IOException exception) {
            VoidErrorPresenter.showDownloadError(this, exception);
            finish();
            return;
        }

        Intent gameServiceIntent = new Intent(this, VoidGameService.class);
        // Start the service a bit early
        ContextCompat.startForegroundService(this, gameServiceIntent);
        initLayout(R.layout.activity_basemain);

        Platform.initialize(this, launcherGLView);

        mGyroControl = new GyroControl(this);

        // Enabling this on TextureView results in a broken white result
        if(PREF_USE_ALTERNATE_SURFACE) getWindow().setBackgroundDrawable(null);
        else getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));

        // Set the sustained performance mode for available APIs
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
            getWindow().setSustainedPerformanceMode(PREF_SUSTAINED_PERFORMANCE);

        // This is required on Android 10 for the insets listener
        // https://issuetracker.google.com/issues/266331465
        boolean androidCompat = Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q;
        if(androidCompat)
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        // Make keyboard pan the activity so the user sees what they're typing
        ViewCompat.setOnApplyWindowInsetsListener(getWindow().getDecorView(), (view, insets) -> {
            if(launcherGLView.getRenderSurface() == null)
                return insets;
            ViewPropertyAnimator animSurface = launcherGLView.getRenderSurface().animate()
                    .setDuration(100);
            ViewPropertyAnimator animCursor = launcherGLView.getCursorView().animate()
                    .setDuration(100);
            if(!insets.isVisible(WindowInsetsCompat.Type.ime())){
                animSurface.translationY(0).start();
                animCursor.translationY(0).start();
                mImeHeight = 0;
                if(androidCompat) {
                    // AndroidX keeps SystemUI visible for some reason after IME session
                    view.postDelayed(() -> {
                        view.setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN);
                    }, 150);
                }
                return insets;
            }
            if(mForcedPanningHeight == 0 && !VoidLauncherPreferences.PREF_KEYBOARD_AUTOPANNING)
                return insets;
            mImeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            int translationY;
            // Autopanning (if keyboardPan wasn't clicked)
            if(mForcedPanningHeight == 0) {
                translationY = VoidDisplayUnits.getTranslationFromCursorY(
                        (int)(Platform.cursorY * launcherGLView.getCursorRatioY() + 100),
                        launcherGLView.getHeight(),
                        mImeHeight,
                        0
                );
            } else
                translationY = mForcedPanningHeight == -1 ? mImeHeight : Math.clamp(mImeHeight - mForcedPanningHeight, 0, mImeHeight);
            animSurface.translationY(-translationY).start();
            animCursor.translationY(-translationY).start();
            return insets;
        });

        ingameControlsEditorArrayAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, getResources().getStringArray(R.array.menu_customcontrol));
        ingameControlsEditorListener = (parent, view, position, id) -> {
            switch(position) {
                case 0: mControlLayout.addControlButton(new ControlData("New")); break;
                case 1: mControlLayout.addDrawer(new ControlDrawerData()); break;
                case 2: mControlLayout.addJoystickButton(new ControlJoystickData()); break;
                case 3: mControlLayout.openLoadDialog(); break;
                case 4: mControlLayout.openSaveDialog(this); break;
                case 5: mControlLayout.openSetDefaultDialog(); break;
                case 6: mControlLayout.openExitDialog(this);
            }
        };

        // Recompute the gui scale when options are changed
        VoidMinecraftOptions.MCOptionListener optionListener = () -> VoidMinecraftOptions.getMcScale(launcherGLView.getWidth(), launcherGLView.getHeight());
        VoidMinecraftOptions.addListener(optionListener);
        mControlLayout.setModifiable(false);

        // Set the activity for the executor. Must do this here, or else the VOID error presenter may not
        // execute the correct method
        VoidContextExecutor.setActivity(this);
        //Now, attach to the service. The game will only start when this happens, to make sure that we know the right state.
        bindService(gameServiceIntent, this, 0);
    }

    private void initializeLaunchLogger() {
        try {
            File latestLogFile = new File(VoidRuntimePaths.getGameHome(this), "latestlog.txt");
            if (!latestLogFile.exists() && !latestLogFile.createNewFile()) {
                throw new IOException("Failed to create a new log file");
            }
            VoidLogger.begin(latestLogFile.getAbsolutePath());
            Log.i("VOID-BOOT", "Launch diagnostics initialized: " + latestLogFile.getAbsolutePath());
        } catch (Throwable error) {
            Log.e("VoidGameActivity", "Unable to initialize launch diagnostics before startup", error);
        }
    }

    protected void initLayout(int resId) {
        setContentView(resId);
        bindValues();
        mControlLayout.setMenuListener(this);

        mDrawerPullButton.setOnClickListener(v -> onClickedMenu());
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        launcherGLView.getCursorView().setCursorScale(VoidLauncherPreferences.PREF_MOUSESCALE);
        weakCursor = new WeakReference<>(launcherGLView.getCursorView());

        try {
            Intent activityIntent = getIntent();
            Bundle extras = Objects.requireNonNull(activityIntent.getExtras());
            String version = extras.getString(INTENT_LAUNCH_VERSION);
            File[] classpath = (File[]) extras.getSerializable(INTENT_LAUNCH_CLASSPATH);

            activityIntent.removeExtra(INTENT_LAUNCH_VERSION);
            activityIntent.removeExtra(INTENT_LAUNCH_CLASSPATH);
            activityIntent.removeExtra(INTENT_LAUNCH_REQUESTED_AT);

            setIntent(activityIntent);

            setTitle("Void Laucher (" + version + ")");

            // Menu
            gameActionArrayAdapter = new ArrayAdapter<>(this,
                    R.layout.item_void_game_menu, R.id.void_game_menu_text,
                    getResources().getStringArray(R.array.menu_ingame));
            gameActionClickListener = (parent, view, position, id) -> {
                switch(position) {
                     case 0: VoidGameDialogs.dialogForceClose(VoidGameActivity.this); break;
                     case 1: openLogOutput(); break;
                     case 2: dialogSendCustomKey(); break;
                     case 3: openQuickSettings(); break;
                     case 4: openCustomControls(); break;
                }
                drawerLayout.closeDrawers();
            };
            navDrawer.setAdapter(gameActionArrayAdapter);
            navDrawer.setOnItemClickListener(gameActionClickListener);
            drawerLayout.closeDrawers();

            launcherGLView.setSurfaceReadyListener(() -> {
                try {
                    VoidMainThread.post(() -> { if(PREF_VIRTUAL_MOUSE_START) launcherGLView.getCursorView().setVisibility(View.VISIBLE); });
                    if(version == null || classpath == null) {
                        VoidMainThread.post(()->{
                            Toast.makeText(this, R.string.main_please_restart, Toast.LENGTH_LONG).show();
                            finish();
                        });
                        return;
                    }
                    startCraft(version, classpath);
                }catch (Throwable e){
                    dismissLoadingScreenForFailure();
                    VoidErrorPresenter.showDownloadError(this, e);
                }
            });
        } catch (Throwable e) {
            dismissLoadingScreenForFailure();
            VoidErrorPresenter.showDownloadError(this, e);
        }
    }

    private void loadControls() {
        try {
            // Load keys
            mControlLayout.loadLayout(instance.getLaunchControls());
        } catch(IOException e) {
            try {
                Log.w("MainActivity", "Unable to load the control file, loading the default now", e);
                mControlLayout.loadLayout(VoidRuntimePaths.resolveGameLayout(this).defaultControlLayout.getAbsolutePath());
            } catch (IOException ioException) {
                VoidErrorPresenter.showDownloadError(this, ioException);
            }
        } catch (Throwable th) {
            VoidErrorPresenter.showDownloadError(this, th);
        }
        mDrawerPullButton.setVisibility(mControlLayout.hasMenuButton() ? View.GONE : View.VISIBLE);
        mControlLayout.toggleControlVisible();
    }

    @Override
    public void onAttachedToWindow() {
        // Post to get the correct display dimensions after layout.
        mControlLayout.post(()->{
            Tools.getDisplayMetrics(this);
            loadControls();
        });
    }

    /** Boilerplate binding */
    private void bindValues(){
        mControlLayout = findViewById(R.id.main_control_layout);
        launcherGLView = findViewById(R.id.main_game_render_view);
        drawerLayout = findViewById(R.id.main_drawer_options);
        navDrawer = findViewById(R.id.main_navigation_view);
        loggerView = findViewById(R.id.mainLoggerView);
        touchCharInput = findViewById(R.id.mainTouchCharInput);
        mDrawerPullButton = findViewById(R.id.drawer_button);
        mHotbarView = findViewById(R.id.hotbar_view);
        mLoadingScreen = findViewById(R.id.main_loading_screen);
        if (mLoadingScreen != null
                && !VoidLoadingScreenPolicy.shouldShowLoadingOverlay(mLoadingSessionGeneration > 0)) {
            mLoadingScreen.setVisibility(View.GONE);
            mLoadingScreen = null;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isFinishing()) return;
        VoidContextExecutor.setActivity(this);
        mGameActivityResumed = true;
        if (mFirstGameFramePresented) hideLoadingScreen();
        if(PREF_ENABLE_GYRO) mGyroControl.enable();
        PLATFORM.setHovered(true);
    }

    @Override
    protected void onPause() {
        mGameActivityResumed = false;
        VoidContextExecutor.clearActivity(this);
        if (mGyroControl != null) mGyroControl.disable();
        // Avoid going through the JNI each time.
        if (Platform.isGrabbing()){
            CallbackBridge.sendKeyPress(KeyEvent.KEYCODE_ESCAPE);
        }
        if(mQuickSettingSideDialog != null) {
            mQuickSettingSideDialog.cancel();
        }
        PLATFORM.setHovered(false);
        super.onPause();
    }

    @Override
    protected void onStart() {
        super.onStart();
        PLATFORM.setVisible(true);
    }

    @Override
    protected void onStop() {
        PLATFORM.setVisible(false);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        Platform.clearGenericGamepad();
        if (mLoadingSessionGeneration > 0) {
            VoidRuntimeBridge.endGameSession(mLoadingSessionGeneration);
            mLoadingSessionGeneration = 0;
        }
        VoidRuntimeEnvironment.stopJreLogCapture();
        VoidContextExecutor.clearActivity(this);
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        if(mGyroControl != null) mGyroControl.updateOrientation();
        // Layout resize is practically guaranteed on a configuration change, and `onConfigurationChanged`
        // does not implicitly start a layout. So, request a layout and expect the screen dimensions to be valid after the]
        // post.
        if(mControlLayout == null) return;
        mControlLayout.requestLayout();
        mControlLayout.post(()->{
            // Child of mControlLayout, so refreshing size here is correct
            launcherGLView.refreshSize();
            mControlLayout.refreshControlButtonPositions();
        });
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        if (mFirstGameFramePresented && mGameActivityResumed) hideLoadingScreen();
        if(launcherGLView != null)  // Useful when backing out of the app
            VoidMainThread.postDelayed(() -> launcherGLView.refreshSize(), 500);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
            // Reload PREF_DEFAULTCTRL_PATH
            // If the storage root got unmounted/unreadable we won't be able to load the file anyway,
            // and MissingStorageActivity will be started.
            if (VoidStoragePaths.getGameStorageRoot(this) == null) return;
            VoidLauncherPreferences.loadPreferences(getApplicationContext());
            try {
                mControlLayout.loadLayout(VoidLauncherPreferences.PREF_DEFAULTCTRL_PATH);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private final java.util.concurrent.atomic.AtomicBoolean mGameLaunchStarted =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    /**
     * Surface callbacks are delivered on Android's main thread. JVM bootstrap is long-running,
     * and VOID lifecycle dialogs explicitly reject main-thread blocking. Run launch on a worker
     * and marshal UI/error handling back to the main thread.
     */
    private void startCraft(String versionId, File[] classpath) {
        if (!mGameLaunchStarted.compareAndSet(false, true)) {
            Log.w("VoidGameActivity", "Ignoring duplicate game surface-ready launch callback");
            return;
        }
        if (mPlayRequestedAtMs > 0L) {
            Log.i("VOID-BOOT-TIME", "play_to_surface_ready_ms="
                    + (SystemClock.elapsedRealtime() - mPlayRequestedAtMs));
        }

        // VoidGameView.realStart() already dispatches this callback on its dedicated
        // "JVM Main thread". Do not create a second launch thread here: the JVM bootstrap
        // and renderer setup must stay on the surface-ready launch thread used by 1.3.5.
        try {
            runCraft(versionId, classpath);
        } catch (Throwable error) {
            Log.e("VoidGameActivity", "Minecraft launch failed", error);
            VoidMainThread.post(() -> {
                dismissLoadingScreenForFailure();
                VoidErrorPresenter.showDownloadError(this, error);
            });
        } finally {
            VoidGameService.LocalBinder binder = mServiceBinder;
            if (binder != null) VoidMainThread.post(() -> binder.isActive = false);
        }
    }

    private void runCraft(String versionId, File[] classpath) throws Throwable {
        VoidLogger.append("--------- Starting game with Launcher Debug!");
        VoidLauncherDiagnostics.printLauncherInfo(versionId, instance.getLaunchArgs(), mVoidGameRenderer.getCurrentRenderer(), this);
        VoidRuntimeEnvironment.redirectAndPrintJreLog();
        VoidGameRunner.launchGame(this, account, instance, versionId, classpath, mVoidGameRenderer);
    }

    private void dialogSendCustomKey() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle(R.string.control_customkey);
        dialog.setItems(VoidKeycodeMapper.generateKeyNames(), (dInterface, position) -> VoidKeycodeMapper.executeKeyIndex(position));
        dialog.show();
    }

    boolean isInEditor;
    private void openCustomControls() {
        if(ingameControlsEditorListener == null || ingameControlsEditorArrayAdapter == null) return;

        mControlLayout.setModifiable(true);
        navDrawer.setAdapter(ingameControlsEditorArrayAdapter);
        navDrawer.setOnItemClickListener(ingameControlsEditorListener);
        mDrawerPullButton.setVisibility(View.VISIBLE);
        isInEditor = true;
    }

    private void openLogOutput() {
        loggerView.setVisibility(View.VISIBLE);
    }

    private void openQuickSettings() {
        if(mQuickSettingSideDialog == null) {
            mQuickSettingSideDialog = new QuickSettingSideDialog(this, mControlLayout) {
                @Override
                public void onResolutionChanged() {
                    launcherGLView.refreshSize();
                    mHotbarView.onResolutionChanged();
                }

                @Override
                public void onGyroStateChanged() {
                    mGyroControl.updateOrientation();
                    if (PREF_ENABLE_GYRO) {
                        mGyroControl.enable();
                    } else {
                        mGyroControl.disable();
                    }
                }

                @Override
                public void onButtonTransparencyChanged() {
                    mControlLayout.updateButtonOpacity();
                }
            };
        }
        mQuickSettingSideDialog.appear(true);
    }

    public static void toggleMouse(Context ctx) {
        // Avoid going through the JNI each time.
        if (Platform.isGrabbing()) return;
        VoidGameCursorView cursorView = VoidReferences.dereference(weakCursor);
        if(cursorView == null) return;
        int toastString = 0;
        switch (cursorView.getVisibility()) {
            case View.GONE:
            case View.INVISIBLE:
                toastString = R.string.control_mouseon;
                cursorView.setVisibility(View.VISIBLE);
                break;
            case View.VISIBLE:
                toastString = R.string.control_mouseoff;
                cursorView.setVisibility(View.GONE);
                break;
        }

        if(toastString != 0) Toast.makeText(ctx, toastString, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if(isInEditor) {
            if(event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                if(event.getAction() == KeyEvent.ACTION_DOWN) mControlLayout.askToExit(this);
                return true;
            }
            return super.dispatchKeyEvent(event);
        }
        boolean handleEvent;
        if(!(handleEvent = launcherGLView.processKeyEvent(event))) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && !touchCharInput.isEnabled()) {
                if(event.getAction() != KeyEvent.ACTION_UP) return true; // We eat it anyway
                CallbackBridge.sendKeyPress(KeyEvent.KEYCODE_ESCAPE);
                return true;
            }
        }
        return handleEvent;
    }

    public static void switchKeyboardState(boolean panning) {
        if(touchCharInput != null) {
            touchCharInput.switchKeyboardState();
            VoidGameActivity.mForcedPanningHeight = panning ? -1 : 0;
        }
    }
    public static void toggleKeyboardState(boolean state, int panningHeight) {
        if(touchCharInput != null) {
            touchCharInput.setKeyboardState(state);
            VoidGameActivity.mForcedPanningHeight = panningHeight;
        }
    }

    /** Called once by VOID runtime after GLFW successfully presents the first game frame. */
    @Keep
    public void onVoidFirstFrameFromNative(long generation) {
        // Publish the first-present state on the calling native/render thread before
        // posting UI work. The embedded JVM can return immediately after swapBuffers;
        // a main-thread-only assignment would race the launch thread and misclassify
        // a successfully presented game as an early startup exit.
        if (generation != mLoadingSessionGeneration) return;
        mFirstGameFramePresented = true;
        Log.i("VOID-BOOT", "First Minecraft frame presented; session_generation=" + generation);
        runOnUiThread(() -> {
            if (generation != mLoadingSessionGeneration || isFinishing() || isDestroyed())
                return;
            if (mPlayRequestedAtMs > 0L) {
                Log.i("VOID-BOOT-TIME", "play_to_first_frame_ms="
                        + (SystemClock.elapsedRealtime() - mPlayRequestedAtMs));
            }
            Log.i("VOID-BOOT-TIME", "first_game_frame_after_activity_ms="
                    + (SystemClock.elapsedRealtime() - mGameActivityCreatedAtMs));
            if (mGameActivityResumed)
                hideLoadingScreen();
        });
    }

    /** True when the native GLFW first-present callback was registered for this session. */
    public boolean isFirstFrameTrackingAvailable() {
        return mLoadingSessionGeneration > 0L;
    }

    /** Safe to read from the launch worker after the embedded JVM returns. */
    public boolean hasPresentedFirstGameFrame() {
        return mFirstGameFramePresented;
    }

    /** Keep the game Activity alive and explain an early JVM return instead of killing VOID. */
    public void reportMinecraftReturnedBeforeFirstFrame(long elapsedMs) {
        Log.e("VOID-BOOT", "Minecraft main returned before the first successful GLFW frame ("
                + elapsedMs + " ms)");
        try {
            VoidLogger.append("[VOID-BOOT] FATAL: Minecraft main returned before first frame; "
                    + "elapsed_ms=" + elapsedMs);
        } catch (RuntimeException | LinkageError loggingFailure) {
            Log.e("VOID-BOOT", "Unable to persist early-return diagnostic", loggingFailure);
        }
        dismissLoadingScreenForFailure();
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            new AlertDialog.Builder(this)
                    .setTitle("Minecraft não iniciou")
                    .setMessage("Minecraft encerrou durante a inicialização antes de apresentar o primeiro frame. "
                            + "A janela do jogo não foi confirmada e o VOID permaneceu aberto. "
                            + "Consulte latestlog.txt e o log do Android para identificar o primeiro erro da JVM ou do renderer.")
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> { })
                    .show();
        });
    }

    /** Update the cinematic launch overlay from the background bootstrap thread. */
    public void updateLoadingStatus(int statusResource, int detailResource) {
        VoidMainThread.post(() -> {
            final View screen = mLoadingScreen;
            if (screen == null || mLoadingScreenDismissalStarted || isFinishing() || isDestroyed()) {
                return;
            }
            TextView status = screen.findViewById(R.id.main_loading_screen_text);
            TextView detail = screen.findViewById(R.id.main_loading_screen_warning);
            if (status != null) animateLoadingLabel(status, getString(statusResource));
            if (detail != null) animateLoadingLabel(detail, getString(detailResource));
        });
    }

    private void animateLoadingLabel(TextView target, String text) {
        if (text.contentEquals(target.getText())) return;
        target.animate().cancel();
        target.setAlpha(1f);
        target.animate().alpha(0f).setDuration(110L).withEndAction(() -> {
            if (mLoadingScreen == null || mLoadingScreenDismissalStarted
                    || target.getParent() == null) return;
            target.setText(text);
            target.animate().alpha(1f).setDuration(180L).start();
        }).start();
    }

    public void hideLoadingScreen(){
        // GLFW initializes before its first frame; wait for the successful EGL swap callback.
        if (!VoidLoadingScreenPolicy.canDismissOnBackendReady(
                PLATFORM instanceof git.artdeell.mojo.game.platform.backend.GLFWBackend,
                mFirstGameFramePresented)) return;
        dismissLoadingScreen(getString(R.string.loading_screen_booted, PLATFORM.backendName()));
    }

    private void dismissLoadingScreenForFailure() {
        runOnUiThread(() -> dismissLoadingScreen("Minecraft could not be started"));
    }

    private void dismissLoadingScreen(String statusText) {
        final View loadingScreen = mLoadingScreen;
        if (loadingScreen == null || mLoadingScreenDismissalStarted)
            return;
        mLoadingScreenDismissalStarted = true;
        ((TextView) loadingScreen.findViewById(R.id.main_loading_screen_text))
                .setText(statusText);
        loadingScreen.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction(() -> {
                    if (loadingScreen.getParent() instanceof ViewGroup) {
                        ((ViewGroup) loadingScreen.getParent()).removeView(loadingScreen);
                    }
                    if (mLoadingScreen == loadingScreen)
                        mLoadingScreen = null;
                })
                .start();
    }

    @Override
    public void onClickedMenu() {
        drawerLayout.openDrawer(navDrawer);
        navDrawer.requestLayout();
    }

    @Override
    public void exitEditor() {
        try {
            mControlLayout.loadLayout((CustomControls)null);
            mControlLayout.setModifiable(false);
            System.gc();
            mControlLayout.loadLayout(instance.getLaunchControls());
            mDrawerPullButton.setVisibility(mControlLayout.hasMenuButton() ? View.GONE : View.VISIBLE);
        } catch (Exception e) {
            VoidErrorPresenter.showDownloadError(this,e);
        }

        navDrawer.setAdapter(gameActionArrayAdapter);
        navDrawer.setOnItemClickListener(gameActionClickListener);
        isInEditor = false;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        VoidGameService.LocalBinder localBinder = (VoidGameService.LocalBinder) service;
        mServiceBinder = localBinder;
        launcherGLView.start(localBinder.isActive);
        localBinder.isActive = true;
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {

    }

    /*
     * Android 14 (or some devices, at least) seems to dispatch the the captured mouse events as trackball events
     * due to a bug(?) somewhere(????)
     */
    @RequiresApi(api = Build.VERSION_CODES.O)
    private boolean checkCaptureDispatchConditions(MotionEvent event) {
        int eventSource = event.getSource();
        // On my device, the mouse sends events as a relative mouse device.
        // Not comparing with == here because apparently `eventSource` is a mask that can
        // sometimes indicate multiple sources, like in the case of InputDevice.SOURCE_TOUCHPAD
        // (which is *also* an InputDevice.SOURCE_MOUSE when controlling a cursor)
        return (eventSource & InputDevice.SOURCE_MOUSE_RELATIVE) != 0 ||
                (eventSource & InputDevice.SOURCE_MOUSE) != 0;
    }

    @Override
    public boolean dispatchTrackballEvent(MotionEvent ev) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && checkCaptureDispatchConditions(ev))
            return launcherGLView.dispatchCapturedPointerEvent(ev);
        else return super.dispatchTrackballEvent(ev);
    }
}
