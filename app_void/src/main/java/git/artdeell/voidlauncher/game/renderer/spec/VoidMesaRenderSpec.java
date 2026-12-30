package git.artdeell.voidlauncher.game.renderer.spec;

import static android.os.Build.VERSION.SDK_INT;

import android.content.Context;
import android.util.Log;

import git.artdeell.mojo.BuildConfig;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.utils.GpuUtils;
import git.artdeell.mojo.utils.plugins.LibraryPlugin;
import git.artdeell.mojoexec.MojoExec;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidruntime.VoidRuntimeBridge;

import java.io.File;
import java.util.Map;

/**
 * VOID-owned Mesa, Zink and Freedreno renderer specifications.
 *
 * Renderer loading is routed through VoidRuntimeBridge. The compatibility
 * MojoExec renderer implementation is retained only as a source facade.
 */
public class VoidMesaRenderSpec implements VoidRenderSpec {
    private static final String TAG = "VoidMesaRenderSpec";

    @Override
    public String library() {
        return "libEGL_mesa.so";
    }

    @Override
    public void setupEnvironment(Context context, Map<String, String> envMap) {
        envMap.put("MESA_GLSL_CACHE_DIR", Tools.DIR_CACHE.getAbsolutePath());
    }

    protected boolean hasMesa() {
        return SDK_INT >= 29 && new File(Tools.NATIVE_LIB_DIR, library()).isFile();
    }

    @Override
    public boolean compatibleDevice(Context context) {
        return hasMesa() && GpuUtils.checkChromebook(context.getPackageManager());
    }

    @Override
    public String name() {
        return "Mesa";
    }

    @Override
    public int displayName() {
        return R.string.mcl_setting_renderer_mesa_desktop;
    }

    @Override
    public String tag() {
        return Renderers.MESA_RENDERER;
    }

    protected final boolean prepareLegacyMesaEgl(String path, boolean isolatedNamespace) {
        boolean prepared = MojoExec.prepareEgl(path, isolatedNamespace, false, 3);
        if (!prepared)
            return false;
        if (!VoidRuntimeBridge.configureEglLibrary(path, isolatedNamespace)) {
            Log.e(TAG, "Legacy Mesa loaded but VOID EGL dispatch could not be configured");
            return false;
        }
        return true;
    }

    /**
     * Production Mesa retains its isolated namespace. EGL and the GLES client
     * are acquired from the same namespace so GLFW never receives an unrelated
     * or uninitialized client handle.
     */
    @Override
    public boolean setupRenderer() {
        final boolean isolatedNamespace = !BuildConfig.VOID_MESA_CANDIDATE;
        File rendererLibrary = new File(Tools.NATIVE_LIB_DIR, library());
        String rendererPath = rendererLibrary.getAbsolutePath();
        if (!rendererLibrary.isFile()) {
            Log.e(TAG, "Mesa EGL library is missing: " + rendererPath);
            return false;
        }
        if (!VoidRuntimeBridge.configureEglLibrary(library(), isolatedNamespace)) {
            Log.e(TAG, "Could not configure Mesa EGL provider");
            return false;
        }

        if (isolatedNamespace) {
            if (!VoidRuntimeBridge.prepareIsolatedEgl()) {
                Log.w(TAG, "VOID isolated Mesa EGL unavailable; trying compatibility backend");
                return prepareLegacyMesaEgl(library(), true);
            }
            if (!VoidRuntimeBridge.prepareIsolatedGlesClient(rendererPath)) {
                Log.w(TAG, "VOID isolated Mesa GLES client unavailable; trying compatibility backend");
                return prepareLegacyMesaEgl(library(), true);
            }
            return true;
        }

        if (!VoidRuntimeBridge.prepareGlesClient(rendererPath)) {
            Log.w(TAG, "VOID app-namespace Mesa client unavailable; trying compatibility backend");
            return prepareLegacyMesaEgl(library(), false);
        }
        return true;
    }

    public static class ZinkRenderSpec extends VoidMesaRenderSpec {
        @Override
        public String name() {
            return "ZINK";
        }

        @Override
        public String tag() {
            return Renderers.ZINK_RENDERER;
        }

        @Override
        public int displayName() {
            return R.string.mcl_setting_renderer_vulkan_zink;
        }

        @Override
        public void setupEnvironment(Context context, Map<String, String> envMap) {
            envMap.put("MESA_LOADER_DRIVER_OVERRIDE", "zink");
            // Keep the existing mobile-driver compatibility contract unchanged.
            envMap.put("MESA_GLSL_VERSION_OVERRIDE", "460");
            envMap.put("MESA_GL_VERSION_OVERRIDE", "4.6");
            super.setupEnvironment(context, envMap);
        }

        @Override
        public boolean setupRenderer() {
            if (!VoidRuntimeBridge.preloadVulkan()) {
                Log.e(TAG, "VOID Vulkan loader could not be prepared for Zink");
                return false;
            }
            return super.setupRenderer();
        }

        @Override
        public boolean compatibleDevice(Context context) {
            return hasMesa() && GpuUtils.checkVulkanSupport(context.getPackageManager());
        }
    }

    public static class FreedrenoRenderSpec extends VoidMesaRenderSpec {
        @Override
        public String name() {
            return "Freedreno";
        }

        @Override
        public int displayName() {
            return R.string.mcl_setting_renderer_freedreno_kgsl;
        }

        @Override
        public String tag() {
            return Renderers.FREEDRENO_RENDERER;
        }

        @Override
        public boolean compatibleDevice(Context context) {
            /*
             * The VOID-controlled official Mesa 26.3.2 package is built with
             * Gallium Zink plus Turnip/KGSL, not Gallium Freedreno/KGSL.
             * Do not advertise this direct renderer until a compatible,
             * separately audited Gallium build is packaged.
             */
            return false;
        }

        @Override
        public void setupEnvironment(Context context, Map<String, String> envMap) {
            if (VoidLauncherPreferences.PREF_FREEDRENO_SYSMEM)
                envMap.put("FD_MESA_DEBUG", "sysmem");
            if (VoidLauncherPreferences.PREF_UBWC_WORKAROUND)
                envMap.put("FD_DEV_FEATURES", "enable_tp_ubwc_flag_hint=1");
            envMap.put("MESA_LOADER_DRIVER_OVERRIDE", "kgsl");
            if (GpuUtils.getGlInfo().isAdreno500Lower()) {
                envMap.put("MESA_GL_VERSION_OVERRIDE", "3.3");
                envMap.put("MESA_GLSL_VERSION_OVERRIDE", "330");
            }
            super.setupEnvironment(context, envMap);
        }
    }

    public static class ExtMesaRenderSpec extends VoidMesaRenderSpec {
        private LibraryPlugin provider;

        protected String plugin() {
            return LibraryPlugin.ID_MESA_PLUGIN;
        }

        @Override
        public String name() {
            return "Mesa (external)";
        }

        @Override
        public String librarySearchPath() {
            return provider != null ? provider.getLibraryPath() : null;
        }

        @Override
        public String tag() {
            return Renderers.MESA_RENDERER_EXT;
        }

        @Override
        public int displayName() {
            return R.string.mcl_setting_renderer_mesa_desktop_ext;
        }

        private boolean discover(Context context) {
            if (provider == null)
                provider = LibraryPlugin.discoverPlugin(context, plugin());
            return provider != null;
        }

        @Override
        public boolean compatibleDevice(Context context) {
            return discover(context) && provider.checkLibraries(library());
        }

        @Override
        public void setupEnvironment(Context context, Map<String, String> envMap) {
            discover(context);
            super.setupEnvironment(context, envMap);
        }

        @Override
        public boolean setupRenderer() {
            if (provider == null)
                return false;
            String path = provider.resolveAbsolutePath(library());
            if (path == null || path.isEmpty())
                return false;
            if (!VoidRuntimeBridge.configureEglLibrary(path, true)) {
                Log.e(TAG, "Could not configure external Mesa EGL provider: " + path);
                return false;
            }
            if (!VoidRuntimeBridge.prepareIsolatedEgl()) {
                Log.w(TAG, "VOID isolated external Mesa EGL unavailable; trying compatibility backend");
                return prepareLegacyMesaEgl(path, true);
            }
            if (!VoidRuntimeBridge.prepareIsolatedGlesClient(path)) {
                Log.w(TAG, "VOID isolated external Mesa GLES client unavailable; trying compatibility backend");
                return prepareLegacyMesaEgl(path, true);
            }
            return true;
        }
    }

    public static class LegacyZinkRenderSpec extends ExtMesaRenderSpec {
        @Override
        protected String plugin() {
            return LibraryPlugin.ID_ZINK_PLUGIN;
        }

        @Override
        public String name() {
            return "ZINK (Legacy)";
        }

        @Override
        public String tag() {
            return Renderers.LEGACYZINK_RENDERER;
        }

        @Override
        public int displayName() {
            return R.string.mcl_setting_renderer_vulkan_lzink;
        }

        @Override
        public void setupEnvironment(Context context, Map<String, String> envMap) {
            super.setupEnvironment(context, envMap);
            envMap.put("MESA_GL_VERSION_OVERRIDE", "4.3");
            envMap.put("MESA_GLSL_VERSION_OVERRIDE", "460");
            envMap.put("MESA_LOADER_DRIVER_OVERRIDE", "zink");
        }

        @Override
        public boolean setupRenderer() {
            if (!VoidRuntimeBridge.preloadVulkan()) {
                Log.e(TAG, "VOID Vulkan loader could not be prepared for legacy Zink");
                return false;
            }
            return super.setupRenderer();
        }

        @Override
        public boolean compatibleDevice(Context context) {
            return GpuUtils.checkVulkanSupport(context.getPackageManager())
                    && super.compatibleDevice(context);
        }

        @Override
        public String library() {
            return "libEGL_legacy.so";
        }
    }
}
