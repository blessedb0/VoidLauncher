package git.artdeell.voidlauncher.runtime;

import android.content.res.AssetManager;
import android.util.Log;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.JVersionList;
import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.instances.model.VoidInstance;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.mojo.utils.jre.RuntimeSelectionException;
import git.artdeell.voidlauncher.errors.VoidRuntimeSelectionException;
import git.artdeell.voidlauncher.progress.VoidDownloadFeedback;
import git.artdeell.voidlauncher.progress.VoidProgressManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * VOID-owned selection and update coordinator for application-managed Java runtimes.
 *
 * The current Mojolauncher-hosted feed and its existing certificate are intentionally retained
 * until a VOID-controlled build and signing pipeline can replace both as one migration.
 */
public final class VoidRuntimeUpdateCoordinator {
    private static final String LEGACY_RUNTIME_FEED =
            "https://mojolauncher.github.io/jre-download/";
    private static final long UPDATE_INTERVAL_SECONDS = 259200L;

    private VoidRuntimeUpdateCoordinator() { }

    /** @deprecated Pass the required Java major version to the VOID runtime API. */
    @Deprecated
    public static void updateRuntimeIfNeeded(AssetManager assets, JVersionList.Version versionInfo)
            throws IOException, RuntimeSelectionException {
        if (versionInfo == null || versionInfo.javaVersion == null
                || "jre-legacy".equalsIgnoreCase(versionInfo.javaVersion.component)) return;
        try {
            updateRuntimeIfNeeded(assets, versionInfo.javaVersion.majorVersion);
        } catch (VoidRuntimeSelectionException exception) {
            RuntimeSelectionException compatibilityException = new RuntimeSelectionException(
                    exception.getRuntimeState(), exception.getRuntimeVersion());
            if (exception.getCause() != null) compatibilityException.initCause(exception.getCause());
            throw compatibilityException;
        }
    }

    public static void updateRuntimeIfNeeded(AssetManager assets, int requiredVersion)
            throws IOException, VoidRuntimeSelectionException {
        if (requiredVersion < 1) return;
        File runtimeRoot = runtimeRoot();
        VoidInstance instance = VoidApplication.getInstance()
                .getInstanceRepository().loadSelectedInstanceModel();
        if (instance == null) {
            throw new VoidRuntimeSelectionException(
                    VoidRuntimeSelectionException.RUNTIME_STATE_SELECTION_FAILED, requiredVersion);
        }
        String selectedName = VoidRuntimeManager.resolveSelectedRuntime(
                runtimeRoot, instance.selectedRuntime, VoidLauncherPreferences.PREF_DEFAULT_RUNTIME);
        VoidRuntimeDescriptor selectedRuntime = VoidRuntimeManager.read(runtimeRoot, selectedName);

        if (selectedRuntime.javaVersion >= requiredVersion) {
            InternalRuntime managed = getInternalRuntime(selectedRuntime);
            if (managed != null) checkInternalRuntime(assets, runtimeRoot, managed);
            return;
        }

        Ranked<VoidRuntimeDescriptor> nearestInstalled =
                nearestInstalledRuntime(runtimeRoot, requiredVersion);
        Ranked<InternalRuntime> nearestManaged = nearestManagedRuntime(requiredVersion);
        Ranked<?> selection;
        if (nearestManaged == null) selection = nearestInstalled;
        else if (nearestInstalled == null || nearestManaged.rank <= nearestInstalled.rank) {
            selection = nearestManaged;
        } else {
            selection = nearestInstalled;
        }

        if (selection == null) {
            throw new VoidRuntimeSelectionException(
                    VoidRuntimeSelectionException.RUNTIME_STATE_SELECTION_FAILED, requiredVersion);
        }

        String appropriateRuntime;
        InternalRuntime managed;
        Object value = selection.value;
        if (value instanceof VoidRuntimeDescriptor) {
            VoidRuntimeDescriptor runtime = (VoidRuntimeDescriptor) value;
            appropriateRuntime = runtime.name;
            managed = getInternalRuntime(runtime);
        } else if (value instanceof InternalRuntime) {
            managed = (InternalRuntime) value;
            appropriateRuntime = managed.name;
        } else {
            throw new IllegalStateException("Unexpected runtime selection type: "
                    + value.getClass().getName());
        }

        if (managed != null) checkInternalRuntime(assets, runtimeRoot, managed);
        instance.selectedRuntime = appropriateRuntime;
        instance.write();
    }

    private static File runtimeRoot() {
        return VoidRuntimePaths.getRuntimeRoot(VoidApplication.getInstance());
    }

    private static String getRemoteRuntimeVersion(InternalRuntime runtime) throws IOException {
        return VoidRuntimeDownloader.downloadString(LEGACY_RUNTIME_FEED + runtime.path + "/version");
    }

    private static boolean isUpdateCheckRecent(File runtimeRoot, InternalRuntime runtime) {
        long lastUpdate = VoidRuntimeManager.readLastUpdateTime(runtimeRoot, runtime.name);
        long now = System.currentTimeMillis() / 1000L;
        return lastUpdate != -1 && now - lastUpdate < UPDATE_INTERVAL_SECONDS;
    }

    private static void writeLastUpdateTime(File runtimeRoot, InternalRuntime runtime) {
        VoidRuntimeManager.writeLastUpdateTime(runtimeRoot, runtime.name,
                System.currentTimeMillis() / 1000L);
    }

    private static void checkInternalRuntime(AssetManager assets, File runtimeRoot,
                                             InternalRuntime runtime)
            throws VoidRuntimeSelectionException {
        String installedVersion =
                VoidRuntimeManager.readInternalRuntimeVersion(runtimeRoot, runtime.name);
        if (installedVersion != null && isUpdateCheckRecent(runtimeRoot, runtime)) return;

        final String remoteVersion;
        try {
            remoteVersion = getRemoteRuntimeVersion(runtime);
        } catch (IOException e) {
            Log.i("VoidRuntimeUpdate", "Unable to query the runtime feed", e);
            if (installedVersion == null) {
                throw new VoidRuntimeSelectionException(
                        VoidRuntimeSelectionException.RUNTIME_STATE_INTERNAL_RUNTIME_MISSING,
                        runtime.majorVersion);
            }
            return;
        }

        if (!remoteVersion.equals(installedVersion)) {
            unpackInternalRuntime(assets, runtimeRoot, runtime, remoteVersion);
        }
        writeLastUpdateTime(runtimeRoot, runtime);
    }

    private static void unpackInternalRuntime(AssetManager assets, File runtimeRoot,
                                              InternalRuntime runtime, String signedManifest)
            throws VoidRuntimeSelectionException {
        Map<String, byte[]> signatures =
                VoidRuntimeSignatureVerifier.decodeSignatureBundle(signedManifest);
        String platformArchive = "bin-" + VoidArchitecture.archAsString(
                VoidArchitecture.getDeviceArchitecture()) + ".tar.xz";
        if (!signatures.containsKey("universal.tar.xz")
                || !signatures.containsKey(platformArchive)) {
            throwInstallFailure(runtime, null);
        }

        File universalCache = null;
        File platformCache = null;
        try {
            VoidRuntimeSignatureVerifier verifier =
                    VoidRuntimeSignatureVerifier.create(assets);
            universalCache = File.createTempFile("void-jre-", "-universal",
                    VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()));
            platformCache = File.createTempFile("void-jre-", "-platform",
                    VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()));

            RuntimeArchiveDownloader downloader =
                    new RuntimeArchiveDownloader(signatures, runtime, verifier);
            boolean universalVerified = downloader.downloadAndVerify(
                    "universal.tar.xz", universalCache, R.string.downloading_java_runtime_uni);
            boolean platformVerified = universalVerified && downloader.downloadAndVerify(
                    platformArchive, platformCache, R.string.downloading_java_runtime_platform);
            if (!platformVerified) throwInstallFailure(runtime, null);

            try (FileInputStream universal = new FileInputStream(universalCache);
                 FileInputStream platform = new FileInputStream(platformCache)) {
                VoidRuntimeManager.installRuntimeNamedBinpack(runtimeRoot,
                        VoidRuntimePaths.getNativeLibraryDirectory(VoidApplication.getInstance()).getAbsolutePath(),
                        universal, platform, runtime.name, signedManifest);
                VoidRuntimeManager.forceReread(runtimeRoot, runtime.name);
            }
        } catch (IOException e) {
            throwInstallFailure(runtime, e);
        } finally {
            ProgressLayout.clearProgress(ProgressLayout.UNPACK_RUNTIME);
            deleteTemporaryFile(universalCache);
            deleteTemporaryFile(platformCache);
        }
    }

    private static void deleteTemporaryFile(File file) {
        if (file != null && file.isFile() && !file.delete()) {
            Log.w("VoidRuntimeUpdate", "Unable to remove temporary file " + file.getAbsolutePath());
        }
    }

    private static void throwInstallFailure(InternalRuntime runtime, Throwable cause)
            throws VoidRuntimeSelectionException {
        RuntimeSelectionException exception = new RuntimeSelectionException(
                VoidRuntimeSelectionException.RUNTIME_STATE_INSTALLATION_FAILED, runtime.majorVersion);
        if (cause != null) exception.initCause(cause);
        throw exception;
    }

    private static InternalRuntime getInternalRuntime(VoidRuntimeDescriptor runtime) {
        for (InternalRuntime managed : InternalRuntime.values()) {
            if (managed.name.equals(runtime.name)) return managed;
        }
        return null;
    }

    private static Ranked<VoidRuntimeDescriptor> nearestInstalledRuntime(File runtimeRoot,
                                                                         int targetVersion) {
        List<VoidRuntimeDescriptor> runtimes = VoidRuntimeManager.getRuntimes(runtimeRoot);
        VoidRuntimeDescriptor selected = null;
        int smallestDelta = Integer.MAX_VALUE;
        for (VoidRuntimeDescriptor runtime : runtimes) {
            if (runtime.javaVersion < targetVersion) continue;
            int delta = runtime.javaVersion - targetVersion;
            if (delta < smallestDelta) {
                selected = runtime;
                smallestDelta = delta;
            }
        }
        return selected == null ? null : new Ranked<VoidRuntimeDescriptor>(selected, smallestDelta);
    }

    private static Ranked<InternalRuntime> nearestManagedRuntime(int targetVersion) {
        InternalRuntime selected = null;
        int smallestDelta = Integer.MAX_VALUE;
        for (InternalRuntime runtime : InternalRuntime.values()) {
            if (runtime.majorVersion < targetVersion) continue;
            int delta = runtime.majorVersion - targetVersion;
            if (delta < smallestDelta) {
                selected = runtime;
                smallestDelta = delta;
            }
        }
        return selected == null ? null : new Ranked<InternalRuntime>(selected, smallestDelta);
    }

    private static final class Ranked<T> {
        final T value;
        final int rank;
        Ranked(T value, int rank) {
            this.value = value;
            this.rank = rank;
        }
    }

    private static final class RuntimeArchiveDownloader {
        private final Map<String, byte[]> signatures;
        private final String runtimePath;
        private final byte[] downloadBuffer = new byte[8192];
        private final VoidRuntimeSignatureVerifier verifier;

        RuntimeArchiveDownloader(Map<String, byte[]> signatures, InternalRuntime runtime,
                                  VoidRuntimeSignatureVerifier verifier) {
            this.signatures = new HashMap<String, byte[]>(signatures);
            this.runtimePath = LEGACY_RUNTIME_FEED + runtime.path + "/";
            this.verifier = verifier;
        }

        boolean downloadAndVerify(String component, File output, int progressString)
                throws IOException {
            VoidRuntimeDownloader.downloadFileMonitored(runtimePath + component, output, downloadBuffer,
                    new RuntimeDownloadProgress(progressString, ProgressLayout.UNPACK_RUNTIME));
            try (FileInputStream input = new FileInputStream(output)) {
                return verifier.verify(input, signatures.get(component));
            }
        }
    }

    private static final class RuntimeDownloadProgress implements VoidDownloadFeedback {
        private final int progressString;
        private final String progressRecord;

        RuntimeDownloadProgress(int progressString, String progressRecord) {
            this.progressString = progressString;
            this.progressRecord = progressRecord;
        }

        @Override
        public void updateProgress(int current, int maximum) {
            Object[] values = new Object[] {
                    current / (1024f * 1024f),
                    maximum <= 0 ? 0 : maximum / (1024f * 1024f)
            };
            int percentage = maximum <= 0 ? 0
                    : (int) Math.max((float) current / maximum * 100f, 0f);
            VoidProgressManager.submitProgress(progressRecord, percentage, progressString, values);
        }
    }

    private enum InternalRuntime {
        JRE_17(17, "Internal-17", "components/jre-new"),
        JRE_21(21, "Internal-21", "components/jre-21"),
        JRE_25(25, "Internal-25", "components/jre-25");

        final int majorVersion;
        final String name;
        final String path;

        InternalRuntime(int majorVersion, String name, String path) {
            this.majorVersion = majorVersion;
            this.name = name;
            this.path = path;
        }
    }
}
