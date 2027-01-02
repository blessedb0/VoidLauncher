package git.artdeell.voidlauncher.game.renderer.spec;

import android.content.Context;
import android.util.Log;

import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.blessed.voidlauncher.renderer.VoidGLESProvider;
import git.blessed.voidlauncher.renderer.VoidRenderers;

import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment;

import java.io.File;
import java.util.Map;

import git.artdeell.mojo.R;
import git.artdeell.voidruntime.VoidRuntimeBridge;

/**
 * Base GLES RenderSpec. Represents a desktop OpenGL wrapper running on-top of {@link GLESProvider}
 */
public abstract class VoidGLESRenderSpec implements git.artdeell.mojo.game.renderer.RenderSpec {
    private boolean nsBypass = false;
    private String eglLibraryPath = "libEGL.so";
    protected abstract int glesVersion();
    public void setupEnvironment(Context context, Map<String, String> envMap) {
        VoidGLESProvider provider = VoidGLESProvider.select(context, VoidLauncherPreferences.PREF_USE_ANGLE);
        Log.i("GLESRenderSpec", "Using GLESProvider: " + provider.type());
        provider.setEnvironment(envMap);
        this.nsBypass = provider.requiresNamespace();
        this.eglLibraryPath = provider.eglPath();
        Log.i("GLESRenderSpec", "Selected GLES provider: " + provider.type()
                + " (" + eglLibraryPath + "), isolated=" + nsBypass);
        // GLFW and renderer libraries may resolve through separate Android linker namespaces.
        // Use process-wide variables so GLFW can select the requested GLES client and version
        // without depending on an external renderer-specific loader.
        envMap.put("VOID_FORCE_GLES_CONTEXT", "1");
        envMap.put("VOID_GLES_VERSION", Integer.toString(glesVersion()));
        if (VoidLauncherPreferences.PREF_DUMP_SHADERS)
            envMap.put("LIBGL_VGPU_DUMP", "1");
        envMap.put("force_glsl_extensions_warn", "true");
        envMap.put("allow_higher_compat_version", "true");
        envMap.put("allow_glsl_extension_directive_midshader", "true");
        // Prevent OptiFine (and other error-reporting stuff in Minecraft) from balooning the log
        envMap.put("LIBGL_NOERROR", "1");
    }
    /**
     * Validate the EGL provider selected by GLESProvider. The GLES renderer client
     * (for example libltw.so) is a separate DSO and must never be used as EGL path.
     */
    static String requireEglProviderPath(String configuredEglPath) {
        if (configuredEglPath == null || configuredEglPath.trim().isEmpty()) {
            throw new IllegalStateException("EGL provider path was not configured");
        }
        return configuredEglPath;
    }

    public boolean setupRenderer() {
        final String providerPath;
        try {
            providerPath = requireEglProviderPath(eglLibraryPath);
        } catch (IllegalStateException error) {
            Log.e("GLESRenderSpec", "Cannot prepare renderer without an EGL provider", error);
            return false;
        }
        boolean eglConfigured = VoidRuntimeBridge.configureEglLibrary(providerPath, nsBypass);
        if (!eglConfigured) {
            Log.e("GLESRenderSpec", "Failed to configure EGL provider: " + providerPath);
            return false;
        }

        File rendererLibrary = new File(VoidRuntimePaths.getNativeLibraryDirectory(VoidApplication.getInstance()), library());
        String rendererPath = rendererLibrary.getAbsolutePath();
        if (!rendererLibrary.isFile()) {
            Log.e("GLESRenderSpec", "Selected renderer library is missing: " + rendererPath);
            return false;
        }

        if (nsBypass) {
            boolean eglPrepared = VoidRuntimeBridge.prepareIsolatedEgl();
            if (!eglPrepared) {
                Log.e("GLESRenderSpec", "VOID isolated EGL provider could not be prepared; refusing legacy loader fallback");
                return false;
            }

            boolean clientPrepared = VoidRuntimeBridge.prepareIsolatedGlesClient(rendererPath);
            if (!clientPrepared) {
                Log.e("GLESRenderSpec", "VOID isolated GLES client could not be prepared; refusing legacy loader fallback");
                return false;
            }

            Log.i("GLESRenderSpec", "Prepared isolated EGL and GLES client through VOID: " + rendererPath);
            return true;
        }

        boolean prepared = VoidRuntimeBridge.prepareGlesClient(rendererPath);
        if (!prepared) {
            Log.e("GLESRenderSpec", "VOID GLES client could not be prepared in the app namespace");
            return false;
        }
        Log.i("GLESRenderSpec", "Prepared renderer EGL/GLES provider " + rendererPath + ": " + prepared);
        return prepared;
    }

    public static class LTWRenderSpec extends VoidGLESRenderSpec {
        public boolean compatibleDevice(Context context) {
            return VoidRuntimeEnvironment.getDetectedOpenGlesVersion() >= 3 && new File(Tools.NATIVE_LIB_DIR, this.library()).exists();
        }
        public String name() {
            return "OpenLTW";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_ltw;
        }
        public String tag() {
            return git.artdeell.mojo.game.renderer.def.VoidRenderers.LTW;
        }
        public String library() {
            return "libltw.so";
        }
        protected int glesVersion() {
            return 3;
        }
    }

    public static class GL4ESRenderSpec extends VoidGLESRenderSpec {
        public boolean compatibleDevice(Context context) {
            return true;
        }
        public String name() {
            return "GL4ES";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_gles2_4;
        }
        public String tag() {
            return git.artdeell.mojo.game.renderer.def.VoidRenderers.GL4ES;
        }
        public String library() {
            return "libgl4es_114.so";
        }
        protected int glesVersion() {
            return 2;
        }
    }
}
