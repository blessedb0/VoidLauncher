package git.artdeell.voidlauncher.assets;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.diagnostics.VoidStartupDiagnostics;
import git.artdeell.voidlauncher.io.VoidAssetFiles;
import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.runtime.VoidRuntimeManager;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/** VOID-owned installer for bundled runtime and launcher components. */
public final class VoidAssetManager {
    private static final String TAG = "VoidAssetManager";

    private VoidAssetManager() {
    }

    /** Installs the bundled Java 8 runtime when its embedded version differs from the installed one. */
    public static void unpackRuntime(AssetManager assets) {
        Context context = VoidApplication.getInstance();
        File runtimeRoot = VoidRuntimePaths.getRuntimeRoot(context);
        String installedVersion = VoidRuntimeManager.readInternalRuntimeVersion(runtimeRoot, "Internal");
        String bundledVersion = null;
        try (InputStream versionStream = assets.open("components/jre/version")) {
            bundledVersion = VoidFileIO.read(versionStream);
        } catch (IOException exception) {
            Log.e("JREAuto", "JRE was not included on this APK.", exception);
        }

        String exactJreName = VoidRuntimeManager.getExactJreName(runtimeRoot, 8);
        if (installedVersion == null && exactJreName != null && !"Internal".equals(exactJreName)) return;
        if (bundledVersion == null || bundledVersion.equals(installedVersion)) return;

        final String versionToInstall = bundledVersion;
        VoidApplication.sExecutorService.execute(() -> {
            long installStartedAt = VoidStartupDiagnostics.begin("AssetManager.runtimeInstall.worker");
            try (InputStream universalArchive = assets.open("components/jre/universal.tar.xz");
                 InputStream architectureArchive = assets.open(
                         "components/jre/bin-" + VoidArchitecture.archAsString(
                                 VoidArchitecture.getDeviceArchitecture()) + ".tar.xz")) {
                VoidRuntimeManager.installRuntimeNamedBinpack(
                        runtimeRoot,
                        VoidRuntimePaths.getNativeLibraryDirectory(context).getAbsolutePath(),
                        universalArchive,
                        architectureArchive,
                        "Internal",
                        versionToInstall
                );
            } catch (Exception exception) {
                // A recoverable extraction failure must not escape the worker and kill the launcher.
                Log.e("JREAuto", "Internal JRE unpack failed", exception);
            } finally {
                VoidStartupDiagnostics.end("AssetManager.runtimeInstall.worker", installStartedAt);
            }
        });
    }

    /** Unpacks files that are not version-tracked components. */
    public static void unpackSingleFiles(Context context) {
        ProgressLayout.setProgress(ProgressLayout.EXTRACT_SINGLE_FILES, 0);
        VoidApplication.sExecutorService.execute(() -> {
            long singleFilesStartedAt = VoidStartupDiagnostics.begin("AssetManager.singleFiles.worker");
            try {
                VoidRuntimePaths.GameLayout layout = VoidRuntimePaths.resolveGameLayout(context);
                VoidAssetFiles.copy(context.getAssets(), "default.json",
                        new File(layout.controlMapsDirectory, "default.json"), false);
                VoidAssetFiles.copy(context.getAssets(), "launcher_profiles.json",
                        new File(layout.gameDirectory, "launcher_profiles.json"), false);
                VoidAssetFiles.copy(context.getAssets(), "resolv.conf",
                        VoidRuntimePaths.getResolverConfiguration(context), false);
            } catch (Exception exception) {
                Log.e(TAG, "Failed to unpack critical components", exception);
            } finally {
                ProgressLayout.clearProgress(ProgressLayout.EXTRACT_SINGLE_FILES);
                VoidStartupDiagnostics.end("AssetManager.singleFiles.worker", singleFilesStartedAt);
            }
        });
    }

    public static void unpackComponents(Context context) {
        ProgressLayout.setProgress(ProgressLayout.EXTRACT_COMPONENTS, 0);
        VoidApplication.sExecutorService.execute(() -> {
            long componentsStartedAt = VoidStartupDiagnostics.begin("AssetManager.components.worker");
            try {
                tryUnpackComponent(context, "caciocavallo", false);
                tryUnpackComponent(context, "caciocavallo17", false);
                tryUnpackComponent(context, "security", true);
                tryUnpackComponent(context, "forge_installer", true);
                tryUnpackComponent(context, "authlib-injector", true);
                tryUnpackComponent(context, "noblocklist", true);
            } catch (RuntimeException exception) {
                Log.e(TAG, "Component extraction worker failed", exception);
            } finally {
                ProgressLayout.clearProgress(ProgressLayout.EXTRACT_COMPONENTS);
                VoidStartupDiagnostics.end("AssetManager.components.worker", componentsStartedAt);
            }
        });
    }

    public static void extractDefaultSettings(Context context, File gameDirectory) throws IOException {
        VoidAssetFiles.copy(context.getAssets(), "options.txt",
                new File(gameDirectory, "options.txt"), false);
    }

    private static String readInstalledComponentVersion(File componentRoot) {
        try {
            return VoidFileIO.read(new File(componentRoot, "version"));
        } catch (IOException ignored) {
            return null;
        }
    }

    private static String readBundledComponentVersion(AssetManager assets, String componentName) {
        try (InputStream input = assets.open("components/" + componentName + "/version")) {
            return VoidFileIO.read(input);
        } catch (IOException ignored) {
            return null;
        }
    }

    private static void tryUnpackComponent(Context context, String component,
                                           boolean privateDirectory) {
        try {
            unpackComponent(context, component, privateDirectory);
        } catch (Exception exception) {
            Log.e("AssetUnpacker", "Failed to unpack component " + component, exception);
        }
    }

    private static void unpackComponent(Context context, String component,
                                        boolean privateDirectory) throws IOException {
        AssetManager assets = context.getAssets();
        File componentRoot = privateDirectory
                ? VoidRuntimePaths.getDataDirectory(context)
                : VoidRuntimePaths.getGameHome(context);
        File componentTarget = new File(componentRoot, component);
        String installedVersion = readInstalledComponentVersion(componentTarget);
        String bundledVersion = readBundledComponentVersion(assets, component);

        if (installedVersion != null && installedVersion.equals(bundledVersion)) {
            Log.i("AssetUnpacker", "Component " + component + " is up-to-date, continuing...");
            return;
        }
        if (bundledVersion == null) {
            throw new IOException("Bundled component version is missing: " + component);
        }

        Log.i("AssetUnpacker", "Updating " + component);
        if (componentTarget.exists()) deleteDirectory(componentTarget);
        if (!componentTarget.mkdirs() && !componentTarget.isDirectory()) {
            throw new IOException("Failed to create directory for " + component);
        }

        String componentSource = "components/" + component;
        String[] files = assets.list(componentSource);
        if (files == null) {
            throw new IOException("Unable to list bundled component assets: " + component);
        }
        for (String fileName : files) {
            if ("version".equals(fileName)) continue;
            String sourcePath = componentSource + "/" + fileName;
            VoidAssetFiles.copy(assets, sourcePath, new File(componentTarget, fileName), true);
        }

        // Write the version marker last so interrupted extraction is retried next launch.
        VoidFileIO.write(new File(componentTarget, "version"), bundledVersion);
    }

    private static void deleteDirectory(File directory) throws IOException {
        File[] children = directory.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory()) deleteDirectory(child);
                else if (!child.delete()) throw new IOException("Unable to delete " + child);
            }
        }
        if (!directory.delete()) throw new IOException("Unable to delete " + directory);
    }
}
