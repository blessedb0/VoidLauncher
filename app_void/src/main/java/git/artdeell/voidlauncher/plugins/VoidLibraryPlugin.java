package git.artdeell.voidlauncher.plugins;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import java.io.File;

/** VOID-owned discovery and path resolution for optional native-library plugins. */
public final class VoidLibraryPlugin {
    // These package identifiers are retained for compatibility with installed plugin packages.
    public static final String ID_ANGLE_PLUGIN = "git.mojo.angle";
    public static final String ID_FFMPEG_PLUGIN = "git.mojo.ffmpeg";
    public static final String ID_ZINK_PLUGIN = "git.mojo.zink";
    public static final String ID_NATIVES_PLUGIN = "git.mojo.natives";
    public static final String ID_MESA_PLUGIN = "git.mojo.mesa";

    private static final String TAG = "VoidLibraryPlugin";
    private final String packageId;
    private final String libraryPath;

    private VoidLibraryPlugin(String packageId, String libraryPath) {
        this.packageId = packageId;
        this.libraryPath = libraryPath;
    }

    public static VoidLibraryPlugin discover(Context context, String packageId) {
        if (context == null || packageId == null || packageId.isEmpty()) return null;
        try {
            PackageInfo plugin = context.getPackageManager().getPackageInfo(
                    packageId, PackageManager.GET_SHARED_LIBRARY_FILES);
            if (plugin.applicationInfo == null || plugin.applicationInfo.nativeLibraryDir == null) {
                return null;
            }
            return new VoidLibraryPlugin(packageId, plugin.applicationInfo.nativeLibraryDir);
        } catch (PackageManager.NameNotFoundException exception) {
            Log.i(TAG, "Optional plugin is not installed: " + packageId);
            return null;
        } catch (Exception exception) {
            Log.w(TAG, "Unable to discover optional plugin " + packageId, exception);
            return null;
        }
    }

    public String getId() {
        return packageId;
    }

    public String getLibraryPath() {
        return libraryPath;
    }

    public String resolveAbsolutePath(String library) {
        return new File(libraryPath, library).getAbsolutePath();
    }

    public File resolve(String library) {
        return new File(libraryPath, library);
    }

    public boolean checkLibraries(String... libraries) {
        for (String library : libraries) {
            if (!resolve(library).isFile()) return false;
        }
        return true;
    }
}
