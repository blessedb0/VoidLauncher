package git.artdeell.voidlauncher.instances.model;

import android.graphics.Bitmap;
import android.os.Build;
import android.util.Log;

import git.artdeell.voidlauncher.util.VoidText;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.instances.DisplayInstance;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.instances.data.VoidInstanceRepository;
import git.artdeell.voidlauncher.instances.install.VoidInstanceInstaller;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** VOID-owned persisted instance model and launch-configuration behavior. */
public class VoidInstance extends DisplayInstance {
    public static final int ARGS_MODE_REPLACE = 0;
    public static final int ARGS_MODE_MERGE_DEFAULT_FIRST = 1;
    public static final int ARGS_MODE_MERGE_INSTANCE_FIRST = 2;
    public static final int ARGS_MODE_LAST = ARGS_MODE_MERGE_INSTANCE_FIRST;

    public static final String VERSION_LATEST_RELEASE = "latest_release";
    public static final String VERSION_LATEST_SNAPSHOT = "latest_snapshot";

    public VoidInstanceInstaller installer;
    public String renderer;
    public String jvmArgs;
    public int argsMode;
    public String selectedRuntime;
    public String controlLayout;
    public boolean sharedData;
    protected transient VoidInstanceRepository mRepository;

    public VoidInstance() {
    }

    public void attachRepository(VoidInstanceRepository repository) {
        if (repository == null) throw new IllegalArgumentException("repository == null");
        mRepository = repository;
    }

    @Override
    public void sanitize() {
        super.sanitize();
        if (argsMode > ARGS_MODE_LAST) {
            argsMode = ARGS_MODE_REPLACE;
            jvmArgs = null;
        }
    }

    public void write() throws IOException {
        if (mRepository == null) {
            throw new IllegalStateException("Instance is not attached to a VOID instance repository");
        }
        mRepository.write(this);
    }

    public void maybeWrite() {
        try {
            write();
        } catch (IOException exception) {
            Log.e("VoidInstance", "Failed to persist instance", exception);
        }
    }

    public void encodeNewIcon(Bitmap bitmap) throws IOException {
        if (bitmap == null) throw new IllegalArgumentException("bitmap == null");
        File iconFile = getInstanceIconLocation();
        try (FileOutputStream output = new FileOutputStream(iconFile)) {
            bitmap.compress(
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.R
                            ? Bitmap.CompressFormat.WEBP
                            : Bitmap.CompressFormat.WEBP_LOSSY,
                    60,
                    output
            );
        }
    }

    public String getLaunchRenderer() {
        if (VoidText.isValidString(renderer)) return renderer;
        return VoidLauncherPreferences.PREF_RENDERER;
    }

    public String getLaunchArgs() {
        if (!VoidText.isValidString(jvmArgs)) return VoidVoidLauncherPreferences.PREF_CUSTOM_JAVA_ARGS;
        switch (argsMode) {
            case ARGS_MODE_REPLACE:
                return jvmArgs;
            case ARGS_MODE_MERGE_DEFAULT_FIRST:
                return VoidVoidLauncherPreferences.PREF_CUSTOM_JAVA_ARGS + " " + jvmArgs;
            case ARGS_MODE_MERGE_INSTANCE_FIRST:
                return jvmArgs + " " + VoidLauncherPreferences.PREF_CUSTOM_JAVA_ARGS;
            default:
                throw new IllegalStateException("Unknown argsMode: " + argsMode);
        }
    }

    public String getLaunchControls() {
        if (!VoidText.isValidString(controlLayout)) return VoidVoidLauncherPreferences.PREF_DEFAULTCTRL_PATH;
        return new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).controlMapsDirectory, controlLayout).getAbsolutePath();
    }

    public File getGameDirectory() {
        if (sharedData) {
            if (mRepository == null) {
                throw new IllegalStateException("Instance is not attached to a VOID instance repository");
            }
            return mRepository.getSharedDataDirectory();
        }
        return getStorageRoot();
    }
}
