package git.artdeell.voidlauncher.game.renderer.spec;

import android.content.Context;
import android.util.Log;

import git.artdeell.mojo.Tools;

import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.game.renderer.extra.GLESProvider;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment;

import java.io.File;
import java.util.Map;

import git.artdeell.mojo.R;
import git.artdeell.mojoexec.MojoExec;
import git.artdeell.voidruntime.VoidRuntimeBridge;

/**
 * Base GLES RenderSpec. Represents a desktop OpenGL wrapper running on-top of {@link GLESProvider}
 */
public abstract class VoidGLESRenderSpec implements git.artdeell.mojo.game.renderer.RenderSpec {
    private boolean nsBypass = false;
    private String eglLibraryPath = "libEGL.so";
    protected abstract int glesVersion();
    public void setupEnvironment(Context context, Map<String, String> envMap) {
        GLESProvider provider = GLESProvider.getGlesProvider(context, VoidLauncherPreferences.PREF_USE_ANGLE);
        Log.i("GLESRenderSpec", "Using GLESProvider: " + provider.type());
        provider.setEnvironment(envMap);
        this.nsBypass = provider.requiresNamespace();
        this.eglLibraryPath = provider.eglPath();
        Log.i("GLESRenderSpec", "Selected GLES provider: " + provider.type()
                + " (" + eglLibraryPath + "), isolated=" + nsBypass);
        // GLFW and renderer libraries may resolve through separate Android linker namespaces.
        // Use process-wide variables so GLFW can select the requested GLES client and version
        // without depending on MojoExec's render-spec structure.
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
     * Resolve the EGL provider selected by GLESProvider. The renderer client
     * (for example libltw.so or libgl4es_114.so) is a separate library and must
     * never be passed to the EGL loader.
     */
    static String requireEglProviderPath(String configuredEglPath) {
        if (configuredEglPath == null || configuredEglPath.trim().isEmpty()) {
            throw new IllegalStateException("EGL provider path was not configured");
        }
        return configuredEglPath;
    }

    private boolean prepareLegacyRenderer(boolean isolatedNamespace) {
        final String providerPath;
        try {
            providerPath = requireEglProviderPath(eglLibraryPath);
        } catch (IllegalStateException error) {
            Log.e("GLESRenderSpec", "Cannot prepare compatibility renderer without an EGL provider", error);
            return false;
        }

        // MojoExec is retained only as a compatibility loader. It must receive
        // the EGL provider path, never the selected GLES renderer client path.
        boolean prepared = MojoExec.prepareEgl(providerPath, isolatedNamespace, true, glesVersion());
        if (!prepared)
            return false;
        if (!VoidRuntimeBridge.configureEglLibrary(providerPath, isolatedNamespace)) {
            Log.e("GLESRenderSpec", "Compatibility EGL provider loaded but VOID EGL dispatch could not be configured: "
                    + providerPath);
            return false;
        }
        return true;
    }

    public boolean setupRenderer() {
        boolean eglConfigured = VoidRuntimeBridge.configureEglLibrary(eglLibraryPath, nsBypass);
        if (!eglConfigured) {
            Log.e("GLESRenderSpec", "Failed to configure EGL provider: " + eglLibraryPath);
            return false;
        }

        File rendererLibrary = new File(Tools.NATIVE_LIB_DIR, library());
        String rendererPath = rendererLibrary.getAbsolutePath();
        if (!rendererLibrary.isFile()) {
            Log.e("GLESRenderSpec", "Selected renderer library is missing: " + rendererPath);
            return false;
        }

        if (nsBypass) {
            boolean eglPrepared = VoidRuntimeBridge.prepareIsolatedEgl();
            if (!eglPrepared) {
                Log.w("GLESRenderSpec", "VOID isolated EGL provider unavailable; trying compatibility backend");
                boolean fallback = prepareLegacyRenderer(true);
                Log.i("GLESRenderSpec", "Prepared legacy isolated EGL/GLES renderer " + name() + ": " + fallback);
                return fallback;
            }

            boolean clientPrepared = VoidRuntimeBridge.prepareIsolatedGlesClient(rendererPath);
            if (!clientPrepared) {
                Log.w("GLESRenderSpec", "VOID isolated GLES client unavailable; trying compatibility backend");
                boolean fallback = prepareLegacyRenderer(true);
                Log.i("GLESRenderSpec", "Prepared legacy isolated EGL/GLES renderer " + name() + ": " + fallback);
                return fallback;
            }

            Log.i("GLESRenderSpec", "Prepared isolated EGL and GLES client through VOID: " + rendererPath);
            return true;
        }

        boolean prepared = VoidRuntimeBridge.prepareGlesClient(rendererPath);
        if (!prepared) {
            Log.w("GLESRenderSpec", "VOID GLES client unavailable; trying app-namespace compatibility backend");
            prepared = prepareLegacyRenderer(false);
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
            return git.artdeell.mojo.game.renderer.def.Renderers.LTW_RENDERER;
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
            return git.artdeell.mojo.game.renderer.def.Renderers.GL4ES_RENDERER;
        }
        public String library() {
            return "libgl4es_114.so";
        }
        protected int glesVersion() {
            return 2;
        }
    }
}
