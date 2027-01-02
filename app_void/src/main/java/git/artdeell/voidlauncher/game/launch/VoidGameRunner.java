package git.artdeell.voidlauncher.game.launch;

import git.artdeell.voidlauncher.runtime.VoidJvmController;
import git.artdeell.voidlauncher.errors.VoidRuntimeLoadException;

import android.content.Context;
import android.util.ArrayMap;
import android.util.Log;
import android.os.SystemClock;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.VoidBuildInfo;
import git.artdeell.voidlauncher.VoidAppInfo;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.concurrent.VoidMainThread;
import git.artdeell.voidlauncher.lifecycle.VoidLauncherLifecycle;
import git.artdeell.voidlauncher.version.VoidMinecraftVersion;
import git.artdeell.voidlauncher.diagnostics.VoidLogger;
import git.artdeell.voidlauncher.memory.VoidDeviceMemory;
import git.artdeell.voidlauncher.auth.accounts.Account;
import git.artdeell.voidlauncher.auth.VoidAuthInjectorPolicy;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.voidlauncher.game.renderer.spec.VoidGLESRenderSpec;
import git.artdeell.voidlauncher.instances.model.VoidInstance;
import git.artdeell.voidlauncher.net.VoidHttpDownloader;
import git.artdeell.voidlauncher.ui.dialogs.VoidLifecycleAlertDialog;
import git.artdeell.voidlauncher.runtime.VoidRuntimeDescriptor;
import git.artdeell.voidlauncher.runtime.VoidRuntimeManager;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.game.renderer.VoidGameRenderer;
import git.artdeell.voidlauncher.game.ui.VoidGameActivity;
import git.artdeell.mojo.game.renderer.RenderSpec;
import git.artdeell.voidlauncher.version.VoidVersionDate;
import git.artdeell.voidlauncher.version.VoidMinecraftCompatibility;
import git.artdeell.voidlauncher.io.VoidFiles;
import git.artdeell.voidlauncher.graphics.VoidGpuInfo;
import git.artdeell.voidlauncher.minecraft.options.VoidGameOptions;
import git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment;
import git.artdeell.voidruntime.VoidRuntimeBridge;
import git.artdeell.voidlauncher.json.VoidJson;
import git.artdeell.voidlauncher.minecraft.options.VoidMinecraftOptions;
import git.artdeell.voidlauncher.plugins.VoidLibraryPlugin;
import git.artdeell.voidlauncher.version.VoidVersionInfoResolver;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import git.artdeell.mojo.R;

public final class VoidGameRunner {
    /**
     * Detect renderer-relevant mods in one directory pass. This avoids repeatedly
     * listing the same mods folder during renderer selection and startup checks.
     */
    private static final class ModCapabilities {
        final boolean hasSodium;
        final boolean hasAngelica;

        ModCapabilities(boolean hasSodium, boolean hasAngelica) {
            this.hasSodium = hasSodium;
            this.hasAngelica = hasAngelica;
        }
    }

    private static File dataDirectory() {
        return VoidRuntimePaths.getDataDirectory(VoidApplication.getInstance());
    }

    private static File runtimeRoot() {
        return VoidRuntimePaths.getRuntimeRoot(VoidApplication.getInstance());
    }

    private static File cacheDirectory() {
        return VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance());
    }

    private static File nativeLibraryDirectory() {
        return VoidRuntimePaths.getNativeLibraryDirectory(VoidApplication.getInstance());
    }

    private static void updateLoadingStatus(AppCompatActivity activity,
                                            int statusResource, int detailResource) {
        if (activity instanceof VoidGameActivity) {
            ((VoidGameActivity) activity).updateLoadingStatus(statusResource, detailResource);
        }
    }

    private static void appendLaunchDiagnosticSafely(String message) {
        try {
            VoidLogger.append(message);
        } catch (RuntimeException | LinkageError loggingFailure) {
            Log.e("VOID-BOOT", "Unable to persist launch diagnostic", loggingFailure);
        }
    }

    private static File librariesDirectory() {
        return VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).librariesDirectory;
    }

    private static File assetsDirectory() {
        return VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).assetsDirectory;
    }

    private static ModCapabilities detectModCapabilities(File gameDir) {
        File modsDir = new File(gameDir, "mods");
        File[] mods = modsDir.listFiles();
        boolean hasSodium = false;
        boolean hasAngelica = false;
        if (mods != null) {
            for (File file : mods) {
                if (!file.isFile()) continue;
                String name = file.getName().toLowerCase(java.util.Locale.ROOT);
                if (!name.endsWith(".jar")) continue;
                if (!hasSodium && (name.contains("sodium") ||
                        name.contains("embeddium") || name.contains("rubidium"))) {
                    hasSodium = true;
                }
                if (!hasAngelica && name.contains("angelica")) {
                    hasAngelica = true;
                }
                if (hasSodium && hasAngelica) break;
            }
        }
        return new ModCapabilities(hasSodium, hasAngelica);
    }

    /**
     * Initialize OpenGL and do checks to see if the GPU of the device is affected by the render
     * distance issue.

     * Currently only checks whether the user has an Adreno GPU capable of OpenGL ES 3.

     * This issue is caused by a very severe limit on the amount of GL buffer names that could be allocated
     * by the Adreno properietary GLES driver.

     * @return whether the GPU is affected by the Large Thin Wrapper render distance issue on vanilla
     */

    private static boolean affectedByRenderDistanceIssue(VoidMinecraftVersion version, File minecraftDirectory) throws ParseException, IOException {
        if(VoidLauncherPreferences.PREF_USE_ANGLE) return false;
        VoidGpuInfo.Info info = VoidGpuInfo.getInfo();
        return info.isAdreno() &&
                info.glesMajorVersion >= 3 &&
                // 1.21.5 fixes the RD issue, released on march 25 2025
                VoidVersionDate.dateBefore(VoidVersionDate.getOriginalReleaseDate(minecraftDirectory, version), 2025, 2, 25);
    }

    private static boolean checkRenderDistance(VoidMinecraftVersion version, boolean hasSodium, File gameDirectory, File minecraftDirectory) throws ParseException, IOException {
        if(!affectedByRenderDistanceIssue(version, minecraftDirectory)) return false;
        if(hasSodium) return false;
        try {
            VoidMinecraftOptions.load(gameDirectory);
        }catch (Exception e) {
            Log.e("Tools", "Failed to load config", e);
        }
        int renderDistance = VoidGameOptions.parseIntDefault(VoidMinecraftOptions.get("renderDistance"),12);
        // 7 is the render distance "magic number" above which MC creates too many buffers
        // for Adreno's OpenGL ES implementation
        return renderDistance > 7;
    }

    private static boolean isGl4esCompatible(VoidMinecraftVersion version, File minecraftDirectory) throws Exception{
        return VoidVersionDate.dateBefore(VoidVersionDate.getOriginalReleaseDate(minecraftDirectory, version), 2025, 1, 7);
    }

    private static boolean isCompatContext(VoidMinecraftVersion version, File minecraftDirectory) throws Exception{
        // Day before the release date of 21w10a, the first OpenGL 3 Core Minecraft version
        return VoidVersionDate.dateBefore(VoidVersionDate.getOriginalReleaseDate(minecraftDirectory, version), 2021, 3, 9);
    }

    private static boolean showDialog(AppCompatActivity activity, int message) throws InterruptedException {
        VoidLifecycleAlertDialog.DialogCreator dialogCreator = ((alertDialog, dialogBuilder) ->
                dialogBuilder.setMessage(activity.getString(message))
                        .setCancelable(false)
                        .setPositiveButton(android.R.string.ok, (d, w)->{}));
        return VoidLifecycleAlertDialog.haltOnDialog(activity.getLifecycle(), activity, dialogCreator);
    }

    // Switch only when the requested renderer is supported. A rejected renderer is a
    // recoverable launch failure: report it and leave the launcher process alive.
    private static boolean switchRendererIfSupported(boolean support,
                                                     RenderSpec renderer,
                                                     VoidGameRenderer gameRenderer,
                                                     VoidInstance instance,
                                                     AppCompatActivity activity,
                                                     int resId) throws InterruptedException, IOException {
        if (!support || renderer == null) {
            Log.e("VOID-BOOT", "Renderer switch rejected: requested backend is unavailable");
            VoidLogger.append("[VOID-BOOT] Renderer switch rejected: backend unavailable");
            showDialog(activity, resId);
            return false;
        }
        instance.renderer = renderer.tag();
        instance.write();
        gameRenderer.setCurrentRenderer(renderer);
        return true;
    }

    public static void launchGame(final AppCompatActivity activity, Account account,
                                  VoidInstance instance, String versionId, File[] classpath, VoidGameRenderer gameRenderer) throws Throwable {
        final long launchPreparationStartedAtMs = SystemClock.elapsedRealtime();
        // The injector availability check is optional network I/O. Start it before local
        // metadata/renderer preparation so DNS and connection latency overlap useful work.
        FutureTask<Boolean> authPreflight = null;
        final String authInjectorUrl = account.authType.injectorUrl;
        final Context applicationContext = activity.getApplicationContext();
        if (authInjectorUrl != null) {
            final Account launchAccount = account;
            authPreflight = new FutureTask<>(() -> performAuthPing(launchAccount));
            Thread authThread = new Thread(authPreflight, "VOID-Auth-Preflight");
            authThread.setDaemon(true);
            authThread.start();
        }

        int freeDeviceMemory = VoidDeviceMemory.getAvailableMemoryMegabytes(activity);
        int localeString;
        int freeAddressSpace = VoidArchitecture.is32BitsDevice() ? VoidDeviceMemory.getLargestContiguousAddressSpaceMegabytes() : -1;
        Log.i("MemStat", "Free RAM: " + freeDeviceMemory + " Addressable: " + freeAddressSpace);
        boolean showAddressMemoryWarning = freeDeviceMemory > freeAddressSpace && freeAddressSpace != -1;
        if(showAddressMemoryWarning) {
            freeDeviceMemory = freeAddressSpace;
            localeString = R.string.address_memory_warning_msg;
        } else {
            localeString = R.string.memory_warning_msg;
        }

        if(VoidLauncherPreferences.PREF_RAM_ALLOCATION > freeDeviceMemory && (showAddressMemoryWarning || VoidLauncherPreferences.PREF_SHOW_MEMORY_WARNING_DIALOG)) {
            int finalDeviceMemory = freeDeviceMemory;
            VoidLifecycleAlertDialog.DialogCreator dialogCreator = (dialog, builder) -> {
                builder.setMessage(activity.getString(localeString, finalDeviceMemory, VoidLauncherPreferences.PREF_RAM_ALLOCATION))
                        .setPositiveButton(android.R.string.ok, (d, w) -> {
                        });

                if (!showAddressMemoryWarning) {
                    builder.setNegativeButton(R.string.option_do_not_show_again, (d, w) -> {
                        VoidLauncherPreferences.DEFAULT_PREF.edit().putBoolean("showMemoryWarning", false).apply();
                        Toast.makeText(activity, R.string.notification_permission_toast, Toast.LENGTH_SHORT).show();
                    });
                }
            };


                if (VoidLifecycleAlertDialog.haltOnDialog(activity.getLifecycle(), activity, dialogCreator)) {
                    return; // If the dialog's lifecycle has ended, return without
                    // actually launching the game, thus giving us the opportunity
                    // to start after the activity is shown again
                }
            }
        File gamedir = instance.getGameDirectory();
        // Instance game data (saves/config/mods) may live in shared_dir or an isolated
        // instance directory. Version JSONs are installed in the launcher's global
        // .minecraft/versions tree, exactly as in the original Mojo launch contract.
        // Keep version metadata rooted in global .minecraft; the instance directory is
        // only the game-data root and does not contain the launcher's versions repository.
        File minecraftDirectory = VoidRuntimePaths.getGameDirectory(activity);
        ModCapabilities modCapabilities = detectModCapabilities(gamedir);
        long metadataStartedAtMs = SystemClock.elapsedRealtime();
        VoidMinecraftVersion versionInfo = VoidVersionInfoResolver.loadVoid(
                minecraftDirectory, versionId);
        Log.i("VOID-BOOT-TIME", "version_metadata_ms="
                + (SystemClock.elapsedRealtime() - metadataStartedAtMs));

        RenderSpec renderer = gameRenderer.getCurrentRenderer();

        if(!versionInfo.disableRendererChecks) {
            // Switch renderer to GL4ES when running a compat context version on LTW
            if(isCompatContext(versionInfo, minecraftDirectory) && !modCapabilities.hasAngelica && renderer instanceof VoidGLESRenderSpec.LTWRenderSpec) {
                if (!switchRendererIfSupported(true, VoidGameRenderer.getKnownRenderer(Renderers.GL4ES_RENDERER), gameRenderer, instance, activity, 0)) return;
            }

            boolean isGl4es = renderer instanceof VoidGLESRenderSpec.GL4ESRenderSpec;
            RenderSpec ltw = VoidGameRenderer.getKnownRenderer(Renderers.LTW_RENDERER);
            boolean ltwSupported = ltw != null && ltw.compatibleDevice(activity);
            // Block Sodium from running with GL4ES on 1.17+
            // Version release metadata is stored in global .minecraft/versions, not the instance game directory.
            if(!isCompatContext(versionInfo, minecraftDirectory) && isGl4es && modCapabilities.hasSodium) {
                if (!switchRendererIfSupported(ltwSupported, ltw, gameRenderer, instance, activity, R.string.compat_sodium_not_supported)) return;
                renderer = gameRenderer.getCurrentRenderer();
            }

            // Switch renderer to LTW when running 1.21.5
            if(!isGl4esCompatible(versionInfo, minecraftDirectory) && isGl4es) {
                if (!switchRendererIfSupported(ltwSupported, ltw, gameRenderer, instance, activity, R.string.compat_version_not_supported)) return;
            }
        }

        // Renderer switches above update VoidGameRenderer; refresh the local reference before
        // applying renderer-specific options and initialization.
        renderer = gameRenderer.getCurrentRenderer();
        boolean hasSodiumMods = modCapabilities.hasSodium;
        boolean isLtw = renderer instanceof VoidGLESRenderSpec.LTWRenderSpec;

        if(isLtw && checkRenderDistance(versionInfo, modCapabilities.hasSodium, gamedir, minecraftDirectory)) {
            // Warn about the driver limitation, but preserve the player's configured render distance.
            if(showDialog(activity, R.string.ltw_render_distance_warning_msg)) return;
        }


        if(isLtw && VoidGpuInfo.getInfo().forcedMsaa) {
            if(showDialog(activity, R.string.ltw_4x_msaa_warning_msg)) return;
        }

        int requiredJavaVersion = 8;
        if(versionInfo.javaVersion != null) requiredJavaVersion = versionInfo.javaVersion.majorVersion;

        VoidRuntimeDescriptor runtime = VoidRuntimeManager.forceReread(
                runtimeRoot(), pickRuntime(instance, requiredJavaVersion));

        // Resolve optional auth fallback only when launch arguments need the result.
        // This lets the bounded network probe overlap memory, metadata and renderer preparation.
        if (authPreflight != null) {
            long authWaitStartedAtMs = SystemClock.elapsedRealtime();
            Boolean injectorAvailable = null;
            try {
                // The probe already overlaps local preparation. A slow response is not
                // evidence that the user's configured authentication provider is offline.
                injectorAvailable = authPreflight.get(500, TimeUnit.MILLISECONDS);
            } catch (TimeoutException timeout) {
                authPreflight.cancel(true);
                Log.w("VoidGameRunner", "Authentication injector preflight exceeded 500 ms; keeping configured provider");
            } catch (ExecutionException exception) {
                throw exception.getCause();
            } catch (InterruptedException exception) {
                authPreflight.cancel(true);
                Thread.currentThread().interrupt();
                throw exception;
            }
            if (VoidAuthInjectorPolicy.shouldFallbackToLocal(injectorAvailable)) {
                account = account.toLocal();
                final String unavailableUrl = authInjectorUrl;
                VoidMainThread.post(() -> Toast.makeText(applicationContext,
                        applicationContext.getString(R.string.warn_auth_type_missing, unavailableUrl),
                        Toast.LENGTH_SHORT).show());
            }
            Log.i("VOID-BOOT-TIME", "auth_preflight_remaining_wait_ms="
                    + (SystemClock.elapsedRealtime() - authWaitStartedAtMs));
        }

        // Pre-process specific files
        disableSplash(gamedir);
        List<String> launchArgs = getMoJsonClientArgs(account, versionInfo, gamedir, minecraftDirectory);

        // Select the appropriate openGL version
        VoidMinecraftCompatibility.selectOpenGlVersion(versionInfo);

        if (classpath == null) {
            throw new IOException("Minecraft classpath was not provided by the version resolver");
        }
        ArrayList<String> launchClassPath = new ArrayList<>(classpath.length);
        for(int i = 0; i < classpath.length; i++) {
            File classpathEntry = classpath[i];
            if (classpathEntry == null) {
                Log.w("VOID-BOOT", "Excluding null Minecraft classpath entry at index " + i);
                continue;
            }
            String entryPath = classpathEntry.getAbsolutePath();
            if(!classpathEntry.isFile() || !classpathEntry.canRead()) {
                // Do not pass nonexistent or unreadable archives to the JVM. The previous
                // implementation logged "Skipped" but still appended the invalid path,
                // leaving class loading to fail later with a misleading bootstrap error.
                Log.w("VOID-BOOT", "Excluding unavailable classpath entry: "
                        + classpathEntry.getName());
                classpath[i] = null;
                continue;
            }
            launchClassPath.add(entryPath);
            // Unreference the classpath entry to avoid retaining it on heap
            classpath[i] = null;
        }
        launchClassPath.trimToSize();

        List<String> javaArgList = new ArrayList<>();

        if (versionInfo.logging != null && versionInfo.logging.client != null && versionInfo.logging.client.file != null) {
            String configFile = new File(new File(dataDirectory(), "security"), versionInfo.logging.client.file.id.replace("client", "log4j-rce-patch")).getAbsolutePath();
            if (!new File(configFile).exists()) {
                configFile = new File(gamedir, versionInfo.logging.client.file.id).getAbsolutePath();
            }
            javaArgList.add("-Dlog4j.configurationFile=" + configFile);
        }

        // This allows some mods to use additional libs provided via plugin so we don't need to bloat our app with uncommon stuff
        String additionalNativesDir;
        VoidLibraryPlugin natives;
        if((natives = VoidLibraryPlugin.discover(activity, VoidLibraryPlugin.ID_NATIVES_PLUGIN)) != null){
            additionalNativesDir = natives.getLibraryPath();
            File dir = new File(additionalNativesDir);
            String[] overrideLibraries = dir.isDirectory()
                    ? dir.list((parent, name) -> new File(parent, name).isFile()
                            && name.toLowerCase(java.util.Locale.ROOT).endsWith(".so"))
                    : null;
            // Always replace the previous process-wide override state, including
            // when this launch has no native plugin or its directory is empty.
            String overrides = overrideLibraries == null
                    ? "" : String.join(" ", overrideLibraries);
            git.artdeell.voidruntime.VoidRuntimeBridge.setLibraryOverrides(
                    additionalNativesDir, overrides);
            additionalNativesDir = ':' + additionalNativesDir;
        } else {
            git.artdeell.voidruntime.VoidRuntimeBridge.setLibraryOverrides("", "");
            additionalNativesDir = "";
        }

        versionInfo.logging = null;

        File versionSpecificNativesDir = new File(cacheDirectory(), "natives/"+versionId);
        // Prefer the launcher's bundled native libraries (especially its patched GLFW)
        // before version-specific natives. Older cached GLFW copies can otherwise win
        // the lookup and keep the inherited Mojo monitor name in Minecraft's F3 display.
        String lwjglLibraryPath = nativeLibraryDirectory().getAbsolutePath();
        if(versionSpecificNativesDir.exists()) {
            String dirPath = versionSpecificNativesDir.getAbsolutePath();
            javaArgList.add("-Djava.library.path="+dirPath+":"+nativeLibraryDirectory().getAbsolutePath()+additionalNativesDir);
            javaArgList.add("-Djna.boot.library.path="+dirPath);
            lwjglLibraryPath += File.pathSeparator + dirPath;
        } else {
            javaArgList.add("-Djava.library.path="+nativeLibraryDirectory().getAbsolutePath()+additionalNativesDir);
        }
        javaArgList.add("-Dorg.lwjgl.librarypath="+lwjglLibraryPath);

        File lwjglExtractDir = new File(cacheDirectory(), "lwjgl_native/"+versionId);
        VoidFiles.ensureDirectory(lwjglExtractDir);
        javaArgList.add("-Dorg.lwjgl.system.SharedLibraryExtractPath="+lwjglExtractDir.getAbsolutePath());

        addAuthlibInjectorArgs(javaArgList, account);
        // NoBlocklist was intentionally removed; keep Minecraft's normal server blocklist.

        mergeMoJsonArgs(javaArgList, getMoJsonJvmArgs(minecraftDirectory, versionId));

        versionInfo.arguments = null;
        versionInfo.minecraftArguments = null;
        versionInfo.assets = null;
        versionInfo.assetIndex = null;

        javaArgList.addAll(VoidRuntimeEnvironment.parseJavaArguments(instance.getLaunchArgs()));

        // Publish the VOID identity through the standard Minecraft launcher properties.
        // These are read by Minecraft's debug/system information instead of the legacy launcher name.
        javaArgList.add("-Dminecraft.launcher.brand=Void Laucher");
        javaArgList.add("-Dminecraft.launcher.version=" + VoidBuildInfo.VERSION_NAME);

        Map<String, String> versionEnvMap = versionInfo.environment;

        // TODO: this should be decoupled from GameRunner completely
        // Apply version/mod environment first. Renderer requirements must take precedence
        // so a version manifest cannot override the selected GLES client or API version.
        VoidRuntimeEnvironment.setGameEnvironment(activity, versionEnvMap);
        Log.i("VOID-BOOT", "Configuring renderer environment for " + renderer.name());
        gameRenderer.setupEnvironment(activity);
        VoidLogger.append("[VOID-BOOT] Renderer environment configured: " + renderer.name());
        File gameWorkingDirectory = instance.getGameDirectory();
        if (!gameWorkingDirectory.isDirectory()) {
            throw new IOException("Minecraft game directory is unavailable: "
                    + gameWorkingDirectory.getAbsolutePath());
        }
        int workingDirectoryResult = VoidRuntimeBridge.changeWorkingDirectory(
                gameWorkingDirectory.getAbsolutePath());
        if (workingDirectoryResult != 0) {
            throw new IOException("VOID could not switch to the Minecraft game directory: "
                    + gameWorkingDirectory.getAbsolutePath());
        }
        Log.i("VOID-BOOT", "Working directory confirmed: "
                + gameWorkingDirectory.getAbsolutePath());
        VoidLogger.append("[VOID-BOOT] Working directory confirmed: "
                + gameWorkingDirectory.getAbsolutePath());

        // Sodium and its derivatives require a modern GLES path. Falling back to GL4ES
        // after LTW fails only produces a later GLFW/EGL failure and a seemingly frozen launch.
        updateLoadingStatus(activity, R.string.void_loading_stage_graphics,
                R.string.void_loading_detail_graphics);
        Log.i("VOID-BOOT", "Preparing native renderer before JVM startup");
        long rendererStartedAtMs = SystemClock.elapsedRealtime();
        if(!gameRenderer.maybeSetupRenderer(!hasSodiumMods)) {
            Log.e("VOID-BOOT", "Selected renderer failed native initialization: " + renderer.name());
            VoidLogger.append("[VOID-BOOT] Renderer initialization failed: " + renderer.name());
            showDialog(activity, R.string.gr_err_renderer_load_Failed);
            return;
        }
        Log.i("VOID-BOOT-TIME", "renderer_prepare_ms="
                + (SystemClock.elapsedRealtime() - rendererStartedAtMs));
        javaArgList.add("-Dorg.lwjgl.opengl.libname=libGLVoid.so");
        javaArgList.add("-Dorg.lwjgl.freetype.libname="+ nativeLibraryDirectory().getAbsolutePath()+"/libfreetype.so");

        updateLoadingStatus(activity, R.string.void_loading_stage_minecraft,
                R.string.void_loading_detail_runtime);
        Log.i("VOID-BOOT", "Native renderer ready; preparing JVM arguments");
        activity.runOnUiThread(() -> Toast.makeText(activity, activity.getString(R.string.autoram_info_msg,VoidLauncherPreferences.PREF_RAM_ALLOCATION), Toast.LENGTH_SHORT).show());

        // Minecraft arguments may contain access tokens and account identifiers.
        // Keep diagnostics useful without ever serializing argument values.
        Log.i("VOID-BOOT", "Prepared " + launchArgs.size()
                + " Minecraft launch arguments for " + versionId);

        String mainClass = versionInfo.mainClass;

        try {
            Log.i("VOID-BOOT", "Entering JVM bootstrap for " + versionId
                    + " with main class " + mainClass + " and runtime " + runtime.name);
            VoidLogger.append("[VOID-BOOT] Entering JVM bootstrap: " + versionId
                    + ", mainClass=" + mainClass + ", runtime=" + runtime.name);
            if (!VoidJvmController.nativeSetupExit(activity.getApplicationContext())) {
                throw new VoidRuntimeLoadException(
                        "VOID could not register the JVM exit callback. Minecraft was not started "
                                + "to prevent silent process termination.",
                        6, -1);
            }
            Log.i("VOID-BOOT", "Native JVM exit callback registered");
            updateLoadingStatus(activity, R.string.void_loading_stage_window,
                    R.string.void_loading_detail_first_frame);
            Log.i("VOID-BOOT-TIME", "launch_preparation_ms="
                    + (SystemClock.elapsedRealtime() - launchPreparationStartedAtMs));
            long jvmExecutionStartedAtMs = SystemClock.elapsedRealtime();
            VoidJvmController.startJvm(runtime, javaArgList, launchClassPath, mainClass, launchArgs);
            long jvmExecutionDurationMs = SystemClock.elapsedRealtime() - jvmExecutionStartedAtMs;
            if (activity instanceof VoidGameActivity
                    && VoidJvmReturnPolicy.shouldReportEarlyReturn(
                    ((VoidGameActivity) activity).isFirstFrameTrackingAvailable(),
                    ((VoidGameActivity) activity).hasPresentedFirstGameFrame(),
                    jvmExecutionDurationMs)) {
                ((VoidGameActivity) activity).reportMinecraftReturnedBeforeFirstFrame(
                        jvmExecutionDurationMs);
                return;
            }
            Log.w("VOID-BOOT", "JVM main returned normally after "
                    + jvmExecutionDurationMs + " ms; handing control back to launcher");
            VoidLogger.append("[VOID-BOOT] JVM main returned normally after "
                    + jvmExecutionDurationMs + " ms; game session ended");
        } catch (VoidRuntimeLoadException e) {
            VoidLifecycleAlertDialog.DialogCreator dialogCreator = (dialog, builder) ->
                builder.setMessage(e.toString(activity)).setPositiveButton(android.R.string.ok, (d, w)->{});

            Log.e("VOID-BOOT", "JVM bootstrap failed", e);
            appendLaunchDiagnosticSafely("[VOID-BOOT] JVM bootstrap failed: " + e.toString());
            VoidLifecycleAlertDialog.haltOnDialog(activity.getLifecycle(), activity, dialogCreator);
            return;
        } catch (LinkageError | RuntimeException e) {
            // Native library loading and JNI class initialization happen inside
            // startJvm(). They can fail before nativeLoadJVM has a chance to
            // translate the problem into VoidRuntimeLoadException. Keep that
            // failure on the launch error path instead of letting it escape and
            // close the game Activity without a useful diagnostic.
            Log.e("VOID-BOOT", "Unexpected JVM/native bootstrap failure", e);
            // Diagnostics must never replace the original bootstrap failure. The logger
            // can touch native/runtime code while the JVM is only partially loaded.
            appendLaunchDiagnosticSafely("[VOID-BOOT] JVM/native bootstrap failure: "
                    + e.getClass().getName() + ": " + e.getMessage());
            VoidLifecycleAlertDialog.DialogCreator dialogCreator = (dialog, builder) ->
                builder.setMessage("VOID could not initialize the Minecraft Java runtime. "
                        + e.getClass().getSimpleName() + ": "
                        + (e.getMessage() == null ? "No additional diagnostic" : e.getMessage()))
                        .setPositiveButton(android.R.string.ok, (d, w)->{});
            VoidLifecycleAlertDialog.haltOnDialog(activity.getLifecycle(), activity, dialogCreator);
            return;
        } finally {
            git.artdeell.voidlauncher.runtime.VoidRuntimeEnvironment.stopJreLogCapture();
        }

        VoidLauncherLifecycle.restartLauncherActivity(activity);
        VoidLauncherLifecycle.terminateCurrentProcess();
    }

    private static void disableSplash(File dir) {
        File configDir = new File(dir, "config");
        if(VoidFiles.ensureDirectorySilently(configDir)) {
            File forgeSplashFile = new File(dir, "config/splash.properties");
            String forgeSplashContent = "enabled=true";
            try {
                if (forgeSplashFile.exists()) {
                    forgeSplashContent = VoidFileIO.read(forgeSplashFile);
                }
                if (forgeSplashContent.contains("enabled=true")) {
                    VoidFileIO.write(forgeSplashFile,
                            forgeSplashContent.replace("enabled=true", "enabled=false"));
                }
            } catch (IOException e) {
                Log.w(VoidAppInfo.APP_NAME, "Could not disable Forge 1.12.2 and below splash screen!", e);
            }
        } else {
            Log.w(VoidAppInfo.APP_NAME, "Failed to create the configuration directory");
        }
    }

    private static boolean performAuthPing(Account account) {
        String injectorUrl = account.authType.injectorUrl;
        if(injectorUrl == null) return true;
        VoidLogger.append("Pinging authentication service...");
        try {
            if (VoidHttpDownloader.pingInjectorUrl(injectorUrl)) return true;
        } catch (IOException exception) {
            Log.w("VoidGameRunner", "Authentication injector endpoint is unavailable", exception);
        }
        VoidLogger.append("Authentication service did not respond, disabling");
        return false;
    }

    private static void addAuthlibInjectorArgs(List<String> javaArgList, Account account) {
        String injectorUrl = account.authType.injectorUrl;
        if(injectorUrl == null) return;
        javaArgList.add("-javaagent:"+dataDirectory().getAbsolutePath()+"/authlib-injector/authlib-injector.jar="+injectorUrl);
    }

    // Skip setting essential flags from the version JSON as we already override them
    private static boolean shouldSkipArg(String arg) {
        final String[] args = {
                "-Djava.library.path=",
                "-Djna.tmpdir=",
                "-Dorg.lwjgl.system.SharedLibraryExtractPath=",
                "-Dio.netty.native.workdir="
        };
        for(String s : args) {
            if(arg.startsWith(s)) return true;
        }
        return false;
    }

    private static void mergeMoJsonArgs(List<String> userArgs, List<String> moJsonArgs) {
        for(String arg : moJsonArgs) {
            if(shouldSkipArg(arg)) continue;
            userArgs.add(arg);
        }
    }

    private static List<String> getMoJsonJvmArgs(File minecraftDirectory, String versionName) throws IOException {
        VoidMinecraftVersion versionInfo = VoidVersionInfoResolver.loadVoid(minecraftDirectory, versionName, true);
        // Parse Forge 1.17+ additional JVM Arguments
        if (versionInfo.arguments == null || versionInfo.arguments.jvm == null) {
            return Collections.emptyList();
        }

        Map<String, String> varArgMap = new ArrayMap<>();
        varArgMap.put("classpath_separator", ":");
        varArgMap.put("library_directory", librariesDirectory().getAbsolutePath());
        varArgMap.put("version_name", versionInfo.id);
        varArgMap.put("natives_directory", nativeLibraryDirectory().getAbsolutePath());

        List<String> clientVmArgs = new ArrayList<>();
        if (versionInfo.arguments != null) {
            for (Object arg : versionInfo.arguments.jvm) {
                if (arg instanceof String) {
                    clientVmArgs.add((String) arg);
                } //TODO: implement (?maybe?)
            }
        }
        return VoidJson.insertJSONValueList(clientVmArgs, varArgMap);
    }

    private static List<String> getMoJsonClientArgs(Account profile, VoidMinecraftVersion versionInfo, File gameDir, File minecraftDirectory) throws ParseException, IOException {
        String username = profile.username;
        String versionName = versionInfo.id;
        if (versionInfo.inheritsFrom != null) {
            versionName = versionInfo.inheritsFrom;
        }

        String userType = "mojang";
        try {
            Date creationDate = VoidVersionDate.getOriginalReleaseDate(minecraftDirectory, versionInfo);
            // Minecraft 22w43a which adds chat reporting (and signing) was released on
            // 26th October 2022. So, if the date is not before that (meaning it is equal or higher)
            // change the userType to MSA to fix the missing signature
            if(creationDate != null && !VoidVersionDate.dateBefore(creationDate, 2022, 9, 26)) {
                userType = "msa";
            }
        }catch (ParseException e) {
            Log.e("CheckForProfileKey", "Failed to determine profile creation date, using \"mojang\"", e);
        }


        Map<String, String> varArgMap = new ArrayMap<>();
        varArgMap.put("auth_session", profile.accessToken); // For legacy versions of MC
        varArgMap.put("auth_access_token", profile.accessToken);
        varArgMap.put("auth_player_name", username);
        varArgMap.put("auth_uuid", profile.profileId.replace("-", ""));
        varArgMap.put("auth_xuid", profile.xuid);
        varArgMap.put("assets_root", assetsDirectory().getAbsolutePath());
        varArgMap.put("assets_index_name", versionInfo.assets);
        varArgMap.put("game_assets", assetsDirectory().getAbsolutePath() + File.separator + "virtual" + File.separator + versionInfo.assets);
        varArgMap.put("game_directory", gameDir.getAbsolutePath());
        varArgMap.put("user_properties", "{}");
        varArgMap.put("user_type", userType);
        varArgMap.put("version_name", versionName);
        varArgMap.put("version_type", versionInfo.type);

        List<String> clientArgs = new ArrayList<>();
        if (versionInfo.arguments != null && versionInfo.arguments.game != null) {
            // Support Minecraft 1.13+
            for (Object arg : versionInfo.arguments.game) {
                if (arg instanceof String) {
                    clientArgs.add((String) arg);
                } //TODO: implement else clause
            }
        }
        if(versionInfo.minecraftArguments != null){
            clientArgs.addAll(splitAndFilterEmpty(versionInfo.minecraftArguments));
        }
        return VoidJson.insertJSONValueList(clientArgs, varArgMap);
    }

    private static List<String> splitAndFilterEmpty(String argStr) {
        List<String> strList = new ArrayList<>();
        for (String arg : argStr.split(" ")) {
            if (!arg.isEmpty()) {
                strList.add(arg);
            }
        }
        return strList;
    }

    public static @NonNull String pickRuntime(VoidInstance instance, int targetJavaVersion) {
        String runtime = VoidRuntimeManager.resolveSelectedRuntime(
                runtimeRoot(),
                instance == null ? null : instance.selectedRuntime,
                VoidLauncherPreferences.PREF_DEFAULT_RUNTIME);
        String profileRuntime = instance.selectedRuntime;
        VoidRuntimeDescriptor pickedRuntime = VoidRuntimeManager.read(
                runtimeRoot(), runtime);
        if(runtime == null || pickedRuntime.javaVersion == 0 || pickedRuntime.javaVersion < targetJavaVersion) {
            String preferredRuntime = VoidRuntimeManager.getNearestJreName(
                    runtimeRoot(), targetJavaVersion);
            if(preferredRuntime == null) throw new RuntimeException("Failed to autopick runtime!");
            if(profileRuntime != null) {
                instance.selectedRuntime = preferredRuntime;
                instance.maybeWrite();
            }
            runtime = preferredRuntime;
        }
        return runtime;
    }
}
