package git.artdeell.mojo.utils;

import android.content.pm.PackageManager;

import git.artdeell.voidlauncher.graphics.VoidGpuInfo;

/** @deprecated Use the VOID-owned GPU capability query. */
@Deprecated
public final class GpuUtils {
    public static final String GLES_VERSION_PREFIX = VoidGpuInfo.GLES_VERSION_PREFIX;

    private GpuUtils() {
    }

    public static boolean checkVulkanSupport(PackageManager packageManager) {
        return VoidGpuInfo.checkVulkanSupport(packageManager);
    }

    public static boolean checkChromebook(PackageManager packageManager) {
        return VoidGpuInfo.checkChromebook(packageManager);
    }

    public static GLInfo getGlInfo() {
        VoidGpuInfo.Info info = VoidGpuInfo.getInfo();
        return new GLInfo(info.vendor, info.renderer, info.glesMajorVersion, info.forcedMsaa);
    }

    public static class GLInfo extends VoidGpuInfo.Info {
        public GLInfo(String vendor, String renderer, int glesMajorVersion, boolean forcedMsaa) {
            super(vendor, renderer, glesMajorVersion, forcedMsaa);
        }
    }
}
