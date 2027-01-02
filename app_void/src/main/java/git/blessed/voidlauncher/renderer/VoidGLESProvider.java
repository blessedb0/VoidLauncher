package git.blessed.voidlauncher.renderer;

import android.content.Context;

import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.plugins.VoidLibraryPlugin;

import java.io.File;
import java.util.Map;

/** VOID-owned selection and environment contract for Android GLES providers. */
public interface VoidGLESProvider {
    String ANGLE_EGL = "libEGL_angle.so";
    String ANGLE_GLES = "libGLESv2_angle.so";
    String NATIVE_EGL = "libEGL.so";
    String NATIVE_GLES = "libGLESv2.so";
    String ENV_EGL = "LIBGL_EGL";
    String ENV_GLES = "LIBGL_GLES";

    static VoidGLESProvider select(Context context, boolean preferAngle) {
        if (!preferAngle) return new NativeProvider();
        VoidLibraryPlugin external = VoidLibraryPlugin.discover(context, VoidLibraryPlugin.ID_ANGLE_PLUGIN);
        VoidGLESProvider candidate = new ExternalAngleProvider(external);
        if (candidate.supported()) return candidate;
        candidate = new SystemAngleProvider();
        return candidate.supported() ? candidate : new NativeProvider();
    }

    String type();
    String eglPath();
    String glesPath();
    File egl();
    File gles();
    boolean supported();
    boolean requiresNamespace();

    default void setEnvironment(Map<String, String> environment) {
        environment.put(ENV_EGL, eglPath());
        environment.put(ENV_GLES, glesPath());
    }

    final class NativeProvider implements VoidGLESProvider {
        public String type() { return "Native OpenGL ES Driver"; }
        public String eglPath() { return NATIVE_EGL; }
        public String glesPath() { return NATIVE_GLES; }
        public File egl() { return null; }
        public File gles() { return null; }
        public void setEnvironment(Map<String, String> environment) { }
        public boolean supported() { return true; }
        public boolean requiresNamespace() { return false; }
    }

    final class SystemAngleProvider implements VoidGLESProvider {
        private static final String BASE_PATH = VoidArchitecture.is64BitsDevice() ? "/system/lib64/" : "/system/lib/";
        public String type() { return "System ANGLE"; }
        public String eglPath() { return egl().getAbsolutePath(); }
        public String glesPath() { return gles().getAbsolutePath(); }
        public File egl() { return new File(BASE_PATH, ANGLE_EGL); }
        public File gles() { return new File(BASE_PATH, ANGLE_GLES); }
        public boolean supported() { return egl().isFile() && gles().isFile(); }
        public boolean requiresNamespace() { return true; }
    }

    final class ExternalAngleProvider implements VoidGLESProvider {
        private final VoidLibraryPlugin plugin;
        ExternalAngleProvider(VoidLibraryPlugin plugin) { this.plugin = plugin; }
        public String type() { return "External ANGLE"; }
        public String eglPath() { return egl().getAbsolutePath(); }
        public String glesPath() { return gles().getAbsolutePath(); }
        public File egl() { return plugin == null ? null : plugin.resolve(ANGLE_EGL); }
        public File gles() { return plugin == null ? null : plugin.resolve(ANGLE_GLES); }
        public boolean supported() { return plugin != null && plugin.checkLibraries(ANGLE_EGL, ANGLE_GLES); }
        public boolean requiresNamespace() { return false; }
    }
}
