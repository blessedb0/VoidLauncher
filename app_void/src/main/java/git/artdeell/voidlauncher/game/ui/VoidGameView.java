package git.artdeell.voidlauncher.game.ui;

import static git.artdeell.mojo.CallbackBridge.windowRate;
import git.artdeell.voidlauncher.game.ui.VoidGameActivity;
import git.artdeell.voidlauncher.game.input.VoidTouchEventProcessor;
import git.artdeell.voidlauncher.game.input.VoidAndroidPointerCapture;
import git.artdeell.voidlauncher.game.input.VoidInGUIEventProcessor;
import git.artdeell.voidlauncher.game.input.VoidInGameEventProcessor;
import git.artdeell.voidlauncher.game.ui.VoidGameCursorView;
import static git.artdeell.mojo.CallbackBridge.sendMouseButton;
import static git.artdeell.mojo.CallbackBridge.windowHeight;
import static git.artdeell.mojo.CallbackBridge.windowWidth;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.hardware.input.InputManager;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Display;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.RequiresApi;

import git.artdeell.mojo.CallbackBridge;
import git.artdeell.voidlauncher.game.ui.VoidGameCursorView;
import git.artdeell.voidlauncher.game.input.VoidTouchEventProcessor;
import git.artdeell.voidlauncher.game.input.VoidInGUIEventProcessor;
import git.artdeell.voidlauncher.game.input.VoidInGameEventProcessor;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.input.ControlLayout;
import git.artdeell.mojo.input.gamepad.Gamepad;
import git.artdeell.mojo.game.platform.cursor.PlatformCursorImplementor;
import java.lang.ref.WeakReference;
import git.artdeell.mojo.game.platform.input.PlatformGrabListener;
import git.artdeell.mojo.game.platform.Platform;

import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.voidlauncher.game.render.VoidSurfaceProvider;
import git.artdeell.voidlauncher.game.render.VoidSurfaceViewSurfaceProvider;
import git.artdeell.voidlauncher.game.render.VoidTextureViewSurfaceProvider;
import git.artdeell.voidlauncher.minecraft.options.VoidMinecraftOptions;

import git.artdeell.mojo.R;
import git.artdeell.voidruntime.VoidRuntimeBridge;

import static git.artdeell.mojo.game.platform.Platform.PLATFORM;

/**
 * Class dealing with showing minecraft surface and taking inputs to dispatch them to minecraft
 */
public class VoidGameView extends FrameLayout implements PlatformGrabListener, VoidSurfaceProvider.SurfaceCallback {
    private static final Object PLATFORM_VIEW_LOCK = new Object();
    private static WeakReference<VoidGameView> sActiveGameView = new WeakReference<>(null);
    private static WeakReference<VoidGameCursorView> sActiveCursorView = new WeakReference<>(null);
    private static boolean sGrabListenerRegistered;

    private InputManager mInputDeviceManager;
    private final InputManager.InputDeviceListener mGamepadDeviceListener =
            new InputManager.InputDeviceListener() {
                @Override public void onInputDeviceAdded(int deviceId) { }

                @Override public void onInputDeviceChanged(int deviceId) {
                    // Android can keep the same device ID while its reported
                    // capabilities change (for example after a reconnect or
                    // mode switch). Drop the cached adapter so the next input
                    // event builds it from the refreshed InputDevice descriptor.
                    Platform.removeGenericGamepadForDevice(deviceId);
                }

                @Override public void onInputDeviceRemoved(int deviceId) {
                    Platform.removeGenericGamepadForDevice(deviceId);
                }
            };

    private static final PlatformGrabListener GRAB_LISTENER = isGrabbing -> {
        VoidGameView activeView;
        synchronized (PLATFORM_VIEW_LOCK) {
            activeView = sActiveGameView.get();
        }
        if (activeView != null && activeView.isAttachedToWindow()) {
            activeView.onGrabState(isGrabbing);
        }
    };

    private static final PlatformCursorImplementor CURSOR_PROXY = new PlatformCursorImplementor() {
        private VoidGameCursorView getActiveCursor() {
            synchronized (PLATFORM_VIEW_LOCK) {
                return sActiveCursorView.get();
            }
        }

        @Override public void onGrabState(boolean isGrabbing) {
            VoidGameCursorView cursor = getActiveCursor();
            if (cursor != null) cursor.onGrabState(isGrabbing);
        }

        @Override public void onCursorPosition() {
            VoidGameCursorView cursor = getActiveCursor();
            if (cursor != null) cursor.onCursorPosition();
        }

        @Override public void onCursorChanged() {
            VoidGameCursorView cursor = getActiveCursor();
            if (cursor != null) cursor.onCursorChanged();
        }
    };


    /* Sensitivity, adjusted according to screen size. AppCompat may inflate this view
       with a ContextWrapper, so unwrap safely instead of assuming getContext() is Activity. */
    private static double calculateSensitivityFactor(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper && !(current instanceof Activity)) {
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == null || base == current) break;
            current = base;
        }
        int heightPixels;
        if (current instanceof Activity) {
            heightPixels = Tools.getDisplayMetrics((Activity) current).heightPixels;
        } else {
            heightPixels = context.getResources().getDisplayMetrics().heightPixels;
        }
        if (heightPixels <= 0) heightPixels = 1080;
        return 1.4 * (1080f / heightPixels);
    }

    private final double mSensitivityFactor = calculateSensitivityFactor(getContext());

    private final VoidSurfaceProvider mSurfaceProvider = LauncherPreferences.PREF_USE_ALTERNATE_SURFACE ? new VoidSurfaceViewSurfaceProvider() : new VoidTextureViewSurfaceProvider();
    private boolean mRefreshOnly = true;
    /* Surface ready listener, used by the activity to launch minecraft */
    SurfaceReadyListener mSurfaceReadyListener = null;
    final Object mSurfaceReadyListenerLock = new Object();
    /* View holding the surface, either a SurfaceView or a TextureView */
    View mSurface;
    VoidGameCursorView mCursorView;

    private final VoidInGameEventProcessor mIngameProcessor = new VoidInGameEventProcessor(this, mSensitivityFactor);
    private final VoidInGUIEventProcessor mInGUIProcessor = new VoidInGUIEventProcessor(this);
    private VoidTouchEventProcessor mCurrentTouchProcessor = mInGUIProcessor;
    private VoidAndroidPointerCapture mPointerCapture;
    private boolean mLastGrabState = false;
    double cursorRatioX = 0;
    double cursorRatioY = 0;

    public View getRenderSurface() {
        return mSurface;
    }

    public VoidGameCursorView getCursorView() {
        return mCursorView;
    }

    public VoidGameView(Context context) {
        this(context, null);
    }

    public VoidGameView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setFocusable(true);
        setFocusableInTouchMode(true);

    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        synchronized (PLATFORM_VIEW_LOCK) {
            sActiveGameView = new WeakReference<>(this);
            if (mCursorView != null) sActiveCursorView = new WeakReference<>(mCursorView);
            if (!sGrabListenerRegistered) {
                Platform.addGrabListener(GRAB_LISTENER);
                sGrabListenerRegistered = true;
            }
        }
        Platform.setCursorImplementor(CURSOR_PROXY);
        if (mInputDeviceManager == null) {
            mInputDeviceManager = (InputManager)
                    getContext().getSystemService(Context.INPUT_SERVICE);
            if (mInputDeviceManager != null) {
                mInputDeviceManager.registerInputDeviceListener(mGamepadDeviceListener, null);
            }
        }
        Platform.removeGenericGamepadIfDisconnected();
        if (Tools.isAndroid8OrHigher() && mCursorView != null) setUpPointerCapture();
        boolean grabbing = Platform.isGrabbing();
        if (mCursorView != null) mCursorView.onGrabState(grabbing);
        onGrabState(grabbing);
    }

    @Override
    protected void onDetachedFromWindow() {
        mCurrentTouchProcessor.prepareForSwitching();
        if (mPointerCapture != null) {
            mPointerCapture.detach();
            mPointerCapture = null;
        }
        if (mInputDeviceManager != null) {
            mInputDeviceManager.unregisterInputDeviceListener(mGamepadDeviceListener);
            mInputDeviceManager = null;
        }
        synchronized (PLATFORM_VIEW_LOCK) {
            if (sActiveGameView.get() == this) sActiveGameView = new WeakReference<>(null);
            if (sActiveCursorView.get() == mCursorView) sActiveCursorView = new WeakReference<>(null);
        }
        super.onDetachedFromWindow();
    }

    // This is required to actually get the CursorView object
    @Override
    public void onFinishInflate(){
        super.onFinishInflate();
        mCursorView = findViewById(R.id.main_cursorview);
        synchronized (PLATFORM_VIEW_LOCK) {
            sActiveCursorView = new WeakReference<>(mCursorView);
        }
        Platform.setCursorImplementor(CURSOR_PROXY);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void setUpPointerCapture() {
        if (mPointerCapture != null || mCursorView == null) return;
        mPointerCapture = new VoidAndroidPointerCapture(mCursorView, this);
    }

    /** Initialize the view and all its settings
     * @param isAlreadyRunning set to true to tell the view that the game is already running
     *                         (only updates the window without calling the start listener)
     */
    public void start(boolean isAlreadyRunning) {
        if (Tools.isAndroid8OrHigher()) setUpPointerCapture();
        mInGUIProcessor.setAbstractTouchpad(mCursorView);
        mRefreshOnly = isAlreadyRunning;
        mSurface = mSurfaceProvider.create(getContext(), this);
        this.addView(mSurface);
        this.mCursorView.bringToFront();
        this.requestFocus();
    }

    /**
     * The touch event for both grabbed an non-grabbed mouse state on the touch screen
     * Does not cover the virtual mouse touchpad
     */
    @Override
    @SuppressWarnings("accessibility")
    public boolean onTouchEvent(MotionEvent e) {
        // Kinda need to send this back to the layout
        if(((ControlLayout)getParent()).getModifiable()) return false;
        // Looking for a mouse to handle, won't have an effect if no mouse exists.
        for (int i = 0; i < e.getPointerCount(); i++) {
            int toolType = e.getToolType(i);
            if(toolType == MotionEvent.TOOL_TYPE_MOUSE) {
                if(Tools.isAndroid8OrHigher() &&
                        mPointerCapture != null) {
                    mPointerCapture.handleAutomaticCapture();
                    return true;
                }
            }else if(toolType != MotionEvent.TOOL_TYPE_STYLUS) continue;

            // Mouse found
            // Avoid going through the JNI each time.
            if(Platform.isGrabbing()) return false;
            Platform.cursorX = e.getX(i) / cursorRatioX;
            Platform.cursorY = e.getY(i) / cursorRatioY;
            Platform.sendCursorPosition();
            return true; //mouse event handled successfully
        }
        if (mIngameProcessor == null || mInGUIProcessor == null) return true;
        boolean ret = mCurrentTouchProcessor.processTouchEvent(e);
        // Keep cursor on screen if panning with IME inset
        if(LauncherPreferences.PREF_KEYBOARD_AUTOPANNING && VoidGameActivity.mImeHeight > 0){
            int translationY = Tools.getTranslationFromCursorY(
                    (int) (Platform.cursorY * cursorRatioY + 100),
                    getHeight(),
                    VoidGameActivity.mImeHeight,
                    0
            );
            // If the view was force panned (KeyboardPan keycode) apply an animation instead of immediate override
            // This fixes weird jumps when the user moves the cursor first time after pressing that keycode
            if(VoidGameActivity.mForcedPanningHeight != 0) {
                mSurface.animate().setDuration(100).translationY(-translationY).start();
                mCursorView.animate().setDuration(100).translationY(-translationY).start();
                VoidGameActivity.mForcedPanningHeight = 0;
            } else {
                mSurface.setTranslationY(-translationY);
                mCursorView.setTranslationY(-translationY);
            }
        }
        return ret;
    }

    /**
     * The event for mouse/joystick movements.
     * Note that the mouse motion here is a fallback in case if AndroidPointerCapture has not
     * grabbed the mouse yet (or if it's not supported)
     */
    @SuppressLint("NewApi")
    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        int mouseCursorIndex = -1;

        if(Gamepad.isGamepadEvent(event)){
            if (event.getDevice() == null) return false;
            git.artdeell.mojo.game.platform.input.PlatformGamepad gamepad =
                    Platform.getPlatformGamepad();
            if (gamepad == null) {
                Platform.createGenericGamepad(event.getDevice(), mCursorView);
                gamepad = Platform.getPlatformGamepad();
            }
            // Minimal/headless startup can intentionally decline to create the
            // Android adapter. Do not dereference a null gamepad in that state.
            if (gamepad == null) return false;
            gamepad.sendMotionEvent(event);
            return true;
        }

        for(int i = 0; i < event.getPointerCount(); i++) {
            if(event.getToolType(i) != MotionEvent.TOOL_TYPE_MOUSE && event.getToolType(i) != MotionEvent.TOOL_TYPE_STYLUS ) continue;
            // Mouse found
            mouseCursorIndex = i;
            break;
        }
        if(mouseCursorIndex == -1) return false; // we cant consoom that, theres no mice!

        switch(event.getActionMasked()) {
            case MotionEvent.ACTION_HOVER_MOVE:
                Platform.cursorX = event.getX(mouseCursorIndex) / cursorRatioX;
                Platform.cursorY = event.getY(mouseCursorIndex) / cursorRatioY;
                Platform.sendCursorPosition();
                return true;
            case MotionEvent.ACTION_SCROLL:
                CallbackBridge.sendScroll(event.getAxisValue(MotionEvent.AXIS_HSCROLL), event.getAxisValue(MotionEvent.AXIS_VSCROLL));
                return true;
            case MotionEvent.ACTION_BUTTON_PRESS: sendMouseButton(event.getActionButton(),true); return true;
            case MotionEvent.ACTION_BUTTON_RELEASE: sendMouseButton(event.getActionButton(),false); return true;
            default:
                return false;
        }
    }

    /** The event for keyboard/ gamepad button inputs */
    public boolean processKeyEvent(KeyEvent event) {
        //Log.i("KeyEvent", event.toString());

        //Filtering useless events by order of probability
        int eventKeycode = event.getKeyCode();
        if(eventKeycode == KeyEvent.KEYCODE_UNKNOWN) return true;
        if(eventKeycode == KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        if(eventKeycode == KeyEvent.KEYCODE_VOLUME_UP) return false;
        if(event.getRepeatCount() != 0) return true;
        int action = event.getAction();
        if(action == KeyEvent.ACTION_MULTIPLE) return true;
        // Ignore the cancelled up events. They occur when the user switches layouts.
        // In accordance with https://developer.android.com/reference/android/view/KeyEvent#FLAG_CANCELED
        if(action == KeyEvent.ACTION_UP &&
                (event.getFlags() & KeyEvent.FLAG_CANCELED) != 0) return true;

        //Sometimes, key events comes from SOME keys of the software keyboard
        //Even weirder, is is unknown why a key or another is selected to trigger a keyEvent
        if((event.getFlags() & KeyEvent.FLAG_SOFT_KEYBOARD) == KeyEvent.FLAG_SOFT_KEYBOARD){
            if(eventKeycode == KeyEvent.KEYCODE_ENTER) return true; //We already listen to it.
            VoidGameActivity.touchCharInput.dispatchKeyEvent(event);
            return true;
        }

        //Sometimes, key events may come from the mouse
        if(event.getDevice() != null
                && ( (event.getSource() & InputDevice.SOURCE_MOUSE_RELATIVE) == InputDevice.SOURCE_MOUSE_RELATIVE
                ||   (event.getSource() & InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE)  ){

            if(eventKeycode == KeyEvent.KEYCODE_BACK){
                sendMouseButton(MotionEvent.BUTTON_SECONDARY, event.getAction() == KeyEvent.ACTION_DOWN);
                return true;
            }
        }

        if(Gamepad.isGamepadEvent(event)){
            if (event.getDevice() == null) return false;
            git.artdeell.mojo.game.platform.input.PlatformGamepad gamepad =
                    Platform.getPlatformGamepad();
            if (gamepad == null) {
                Platform.createGenericGamepad(event.getDevice(), mCursorView);
                gamepad = Platform.getPlatformGamepad();
            }
            // A gamepad event may arrive before Platform has an Android host
            // adapter (or while it is in minimal mode).
            if (gamepad == null) return false;
            gamepad.sendKeyEvent(event);
            return true;
        }

        CallbackBridge.setModifiers(event);
        char codepoint = action == KeyEvent.ACTION_DOWN ? (char) event.getUnicodeChar(event.getMetaState()) : 0;
        if(PLATFORM.sendKeyEvent(eventKeycode, action == KeyEvent.ACTION_DOWN ? 1 : 0, CallbackBridge.getCurrentMods(), codepoint))
            return true;

        // Some events will be generated an infinite number of times when no consumed
        return (event.getFlags() & KeyEvent.FLAG_FALLBACK) == KeyEvent.FLAG_FALLBACK;
    }

    /** Called when the size need to be set at any point during the surface lifecycle **/
    public void refreshSize(){
        refreshSize(false);
    }

    /** Same as refreshSize, but allows you to force an immediate size update **/
    public void refreshSize(boolean immediate) {
        if(isInLayout() && !immediate) {
            post(this::refreshSize);
            return;
        }
        // Use the width and height of the View instead of display dimensions to avoid
        // getting squiched/stretched due to inconsistencies between the layout and
        // screen dimensions.
        int newWidth = Tools.getDisplayFriendlyRes(getWidth(), LauncherPreferences.PREF_SCALE_FACTOR);
        int newHeight = Tools.getDisplayFriendlyRes(getHeight(), LauncherPreferences.PREF_SCALE_FACTOR);
        if (newHeight < 1 || newWidth < 1) {
            Log.e("MGLSurface", String.format("Impossible resolution : %dx%d", newWidth, newHeight));
            return;
        }
        windowWidth = newWidth;
        windowHeight = newHeight;

        // Update cursor ratio values
        // Mouse events are sent in the full view coordinate space, the game accepts them only in the window space
        this.cursorRatioX = (double) getWidth() / windowWidth;
        this.cursorRatioY = (double) getHeight() / windowHeight;

        if(mSurface == null){
            Log.w("MGLSurface", "Attempt to refresh size on null surface");
            return;
        }
        Display current = mSurface.getDisplay();
        // Default to 60Hz update rate if we can't fetch Display object
        windowRate = current != null ? current.getRefreshRate() : 60f;
        VoidRuntimeBridge.setDisplayParams(windowWidth, windowHeight, windowRate);
        mSurfaceProvider.updateSize();
    }

    private void realStart(){
        // Initial size set. Request immedate refresh, otherwise the initial width and height for the game
        // may be broken/unknown.
        refreshSize(true);

        //Load Minecraft options:
        VoidMinecraftOptions.set("fullscreen", "off");
        VoidMinecraftOptions.set("overrideWidth", String.valueOf(windowWidth));
        VoidMinecraftOptions.set("overrideHeight", String.valueOf(windowHeight));
        VoidMinecraftOptions.save();
        VoidMinecraftOptions.getMcScale(windowWidth, windowHeight);

        new Thread(() -> {
            try {
                // Wait until the listener is attached
                SurfaceReadyListener listener;
                synchronized (mSurfaceReadyListenerLock) {
                    // Object.wait() may wake spuriously. Do not dereference the
                    // listener until the setter has actually published it.
                    while (mSurfaceReadyListener == null) {
                        mSurfaceReadyListenerLock.wait();
                    }
                    listener = mSurfaceReadyListener;
                }

                listener.isReady();
            } catch (Throwable e) {
                Tools.showError(getContext(), e, true);
            }
        }, "JVM Main thread").start();
    }

    @Override
    public void onGrabState(boolean isGrabbing) {
        if(mLastGrabState != isGrabbing) {
            Log.i("MGLSurface", "Grabbing state changed! " + mLastGrabState + " -> " + isGrabbing);
            mCurrentTouchProcessor.prepareForSwitching();
            mCurrentTouchProcessor = pickEventProcessor(isGrabbing);
            mLastGrabState = isGrabbing;
        }
    }

    private VoidTouchEventProcessor pickEventProcessor(boolean isGrabbing) {
        return isGrabbing ? mIngameProcessor : mInGUIProcessor;
    }

    private void updateGrabState(boolean isGrabbing) {

    }

    @Override
    public void onSurfaceAvailable(Surface surface) {
        Platform.updateSurface(surface);
        if(mRefreshOnly) return;
        realStart();
        mRefreshOnly = true;
    }

    @Override
    public void onSurfaceResized() {
        if(PLATFORM != null)
            PLATFORM.surfaceUpdated();
    }

    @Override
    public void onSurfaceDestroyed() {
        if(PLATFORM != null)
            PLATFORM.surfaceDestroyed();
    }

    /** A small interface called when the listener is ready for the first time */
    public interface SurfaceReadyListener {
        void isReady();
    }

    public void setSurfaceReadyListener(SurfaceReadyListener listener){
        synchronized (mSurfaceReadyListenerLock) {
            mSurfaceReadyListener = listener;
            mSurfaceReadyListenerLock.notifyAll();
        }
    }
    public static int getWindowWidth(){
        return windowWidth;
    }
    public static int getWindowHeight(){
        return windowHeight;
    }
    public static float getWindowRate(){
        return windowRate;
    }
    public double getCursorRatioX(){
        return cursorRatioX;
    }

    public double getCursorRatioY() {
        return cursorRatioY;
    }
    public VoidSurfaceProvider getSurfaceProvider() {
        return mSurfaceProvider;
    }
}
