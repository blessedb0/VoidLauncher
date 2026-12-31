package git.artdeell.voidlauncher.runtime.compat;

import android.content.res.AssetManager;

import git.artdeell.mojo.JVersionList;
import git.artdeell.mojo.utils.jre.RuntimeSelectionException;
import git.artdeell.voidlauncher.errors.VoidRuntimeSelectionException;
import git.artdeell.voidlauncher.runtime.VoidRuntimeUpdateCoordinator;

import java.io.IOException;

/** Transitional adapter for callers that still pass the historical version manifest DTO. */
@Deprecated
public final class VoidLegacyRuntimeUpdateAdapter {
    private VoidLegacyRuntimeUpdateAdapter() {
    }

    public static void updateRuntimeIfNeeded(AssetManager assets,
                                             JVersionList.Version versionInfo)
            throws IOException, RuntimeSelectionException {
        if (versionInfo == null || versionInfo.javaVersion == null
                || "jre-legacy".equalsIgnoreCase(versionInfo.javaVersion.component)) return;
        try {
            VoidRuntimeUpdateCoordinator.updateRuntimeIfNeeded(
                    assets, versionInfo.javaVersion.majorVersion);
        } catch (VoidRuntimeSelectionException exception) {
            RuntimeSelectionException compatibilityException = new RuntimeSelectionException(
                    exception.getRuntimeState(), exception.getRuntimeVersion());
            if (exception.getCause() != null) compatibilityException.initCause(exception.getCause());
            throw compatibilityException;
        }
    }
}
