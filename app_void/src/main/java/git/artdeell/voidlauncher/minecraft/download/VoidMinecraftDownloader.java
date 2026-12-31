package git.artdeell.voidlauncher.minecraft.download;

import static git.artdeell.voidlauncher.VoidApplication.sExecutorService;

import android.content.res.AssetManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.JsonParseException;
import com.kdt.mcgui.ProgressLayout;


import git.artdeell.mojo.JAssetInfo;
import git.artdeell.mojo.JAssets;
import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.runtime.compat.VoidLegacyRuntimeUpdateAdapter;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.minecraft.VoidLibraryCompatibilityPolicy;
import git.artdeell.voidlauncher.minecraft.VoidNativeLibraryExtractor;
import git.artdeell.voidlauncher.errors.VoidMirrorTamperedException;
import git.artdeell.voidlauncher.minecraft.VoidRepositories;
import git.artdeell.voidlauncher.net.download.VoidDownloadSource;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.io.VoidFiles;
import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.json.VoidJson;
import git.artdeell.voidlauncher.util.VoidText;
import git.artdeell.voidlauncher.version.VoidMinecraftMetadata;
import git.artdeell.voidlauncher.net.VoidFileIntegrity;
import git.artdeell.voidlauncher.net.VoidVerificationException;
import git.artdeell.voidlauncher.net.download.VoidDownloader;
import git.artdeell.voidlauncher.progress.VoidProgressManager;
import git.artdeell.mojo.R;


import git.artdeell.mojo.downloader.TaskMetadata;





import git.artdeell.voidlauncher.errors.VoidPresentableException;
import git.artdeell.voidlauncher.errors.VoidRuntimeSelectionException;
import git.artdeell.mojo.utils.maven.MavenName;
import git.artdeell.mojo.value.DependentLibrary;
import git.artdeell.mojo.value.LibrarySubstitution;
import git.artdeell.mojo.value.ClientInfo;
import git.artdeell.mojo.value.LibraryArtifact;
import git.artdeell.mojo.value.MoJsonRule;
import git.artdeell.mojo.value.NativeLibraryExtractable;
import git.artdeell.mojo.value.SubstitutionMap;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;

public class VoidMinecraftDownloader extends VoidDownloader {

    public static final String MC_RES = "https://resources.download.minecraft.net/";

    private final String mNativeName = "android-"+VoidArchitecture.archAsString(VoidArchitecture.getDeviceArchitecture());

    private static Future<SubstitutionMap> sSubstitutionMapFuture;

    private ArrayList<TaskMetadata> mScheduledDownloadTasks;
    private ArrayList<NativeLibraryExtractable> mDeclaredNatives;
    private LinkedHashSet<DependentLibrary> mAllLibraries;
    private LinkedHashSet<File> mClassPath;
    private SubstitutionMap mSubstitutionMap;
    private File mSourceJarFile; // The source client JAR picked during the inheritance process
    private File mTargetJarFile; // The destination client JAR to which the source will be copied to.

    public VoidMinecraftDownloader() {
        super(ProgressLayout.DOWNLOAD_GAME);
    }

    public static void prepareSubstitutionMap(AssetManager assetManager) {
        sSubstitutionMapFuture = sExecutorService.submit(()->{
            try (InputStream stream = assetManager.open("substitutions.json")) {
                return VoidJson.readFromStream(stream, SubstitutionMap.class).prepare();
            }
        });
    }

    /**
     * Start the game version download process on the global executor service.
     * @param assetManager AssetManager, used for automatic installation of JRE 17 if needed
     * @param version The JMinecraftVersionList.Version from the version list, if available
     * @param realVersion The version ID (necessary)
     * @param listener The download status listener
     */
    public void start(@Nullable AssetManager assetManager, @Nullable JVersionList.Version version,
                      @NonNull String realVersion, // this was there for a reason
                      @NonNull VoidMinecraftMetadata.DoneListener listener) {
        sExecutorService.execute(() -> {
            try {
                downloadGame(assetManager, version, realVersion);
                listener.onDownloadDone(mClassPath.toArray(new File[0]));
            } catch(JsonParseException e) {
                listener.onDownloadFailed(e); // Handled separately from the general case because it subclasses RuntimeException. Ugh.
            } catch(RuntimeException e) {
                throw e; // log fatal errors to Google Play
            } catch (InterruptedException ignored) {
            } catch (Exception e) {
                listener.onDownloadFailed(e);
            }
            VoidProgressManager.submitProgress(ProgressLayout.DOWNLOAD_GAME, -1, -1);
        });
    }

    /**
     * Download the game version.
     * @param assetManager AssetManager, used for automatic installation of JRE 17 if needed
     * @param verInfo The JMinecraftVersionList.Version from the version list, if available
     * @param versionName The version ID (necessary)
     */
    private void downloadGame(AssetManager assetManager, JVersionList.Version verInfo, String versionName)
            throws VoidPresentableException, VoidRuntimeSelectionException, VoidMirrorTamperedException, InterruptedException {
        // Put up a dummy progress line, for the activity to start the service and do all the other necessary
        // work to keep the launcher alive. We will replace this line when we will start downloading stuff.
        VoidProgressManager.submitProgress(ProgressLayout.DOWNLOAD_GAME, 0, R.string.newdl_starting);

        mTargetJarFile = createGameJarPath(versionName);
        mScheduledDownloadTasks = new ArrayList<>();
        mDeclaredNatives = new ArrayList<>();
        mAllLibraries = new LinkedHashSet<>();

        try {
            mSubstitutionMap = sSubstitutionMapFuture.get();
        } catch (Exception e) {
            throw new VoidPresentableException(e, R.string.mjdl_submap_error_title, R.string.mjdl_submap_error_subtitle);
        }

        try {
            downloadAndProcessMetadata(assetManager, verInfo, versionName);

            int downloadLibCount = mAllLibraries.size();
            mClassPath = new LinkedHashSet<>(downloadLibCount);
            growDownloadList(downloadLibCount);

            prepareLibraryDownloads(downloadLibCount);

            mAllLibraries.clear();
            mClassPath.add(mTargetJarFile);

            runDownloads(mScheduledDownloadTasks);

        } catch (VoidVerificationException e) {
            throw new VoidPresentableException(e, R.string.mjdl_download_error_title, R.string.mjdl_download_error_subtitle_2);
        } catch (IOException e) {
            throw new VoidPresentableException(e, R.string.mjdl_download_error_title, R.string.mjdl_download_error_subtitle);
        }

        try {
            ensureJarFileCopy();
        } catch (IOException e) {
            throw new VoidPresentableException(e, R.string.mjdl_disk_error_title, R.string.mjdl_disk_error_subtitle_3);
        }

        try {
            extractNatives(versionName);
        } catch (Exception e) {
            throw new VoidPresentableException(e, R.string.mjdl_native_error_title, R.string.mjdl_native_error_subtitle_2);
        }
    }

    public static File createGameJsonPath(String versionId) {
        return new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).versionsDirectory, versionId + File.separator + versionId + ".json");
    }

    public static File createGameJarPath(String versionId) {
        return new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).versionsDirectory, versionId + File.separator + versionId + ".jar");
    }

    /**
     * Ensure that there is a copy of the client JAR file in the version folder, if a copy is
     * needed.
     * @throws IOException if the copy fails
     */
    private void ensureJarFileCopy() throws IOException, VoidPresentableException {
        if (mSourceJarFile == null) return;
        if (mSourceJarFile.equals(mTargetJarFile)) return;
        if (mTargetJarFile.exists()) return;
        checkedCreateParentDirectory(mTargetJarFile);

        Log.i("NewMCDownloader", "Copying " + mSourceJarFile.getName() + " to " + mTargetJarFile.getAbsolutePath());
        VoidFileIO.copy(mSourceJarFile, mTargetJarFile);
    }

    private void prepareLibraryDownloads(int downloadLibCount) throws VoidPresentableException {
        HashSet<MavenName> processedLibraries = new HashSet<>(downloadLibCount);

        for(DependentLibrary dependentLibrary : mAllLibraries) {
            MavenName name = dependentLibrary.name;
            if(dependentLibrary.rules != null) {
                String ruleSetAction = MoJsonRule.ruleSetCheck(dependentLibrary.rules);
                if(!ruleSetAction.equals("allow")) {
                    // Mark version-wildcard libraries as processed to allow replacing libraries using wildcard
                    if(name.isAnyVersion()) processedLibraries.add(name);
                    continue;
                }
            }

            LibrarySubstitution substitution = mSubstitutionMap.findSubstitution(dependentLibrary.name);
            if(substitution != null) {
                if(substitution.skip) continue;
                dependentLibrary = substitution;
            }

            VoidLibraryCompatibilityPolicy.preprocess(dependentLibrary);

            if(!processedLibraries.add(name.anyVersion())) {
                continue;
            }

            if(name.module.equals("jna") && name.provider.equals("net.java.dev.jna") && !dependentLibrary.replaced) {
                // Special handling for JNA Android natives
                scheduleAarDownload(VoidRepositories.MAVEN_CENTRAL, toVanillaName(dependentLibrary.name));
            }

            if(name.module.equals("asm") && name.provider.equals("org.ow2.asm")) {
                // Refuse to process asm-all when modern, modularized asm is present
                processedLibraries.add(new MavenName("org.ow2.asm", "asm-all"));
            }

            if(dependentLibrary.downloads != null) processLibraryWithDownloads(dependentLibrary);
            else processRawLibrary(dependentLibrary);
        }
    }

    private void extractNatives(String versionName) throws IOException {
        if(mDeclaredNatives.isEmpty()) return;
        int totalCount = mDeclaredNatives.size();

        VoidProgressManager.submitProgress(ProgressLayout.DOWNLOAD_GAME, 0,
                R.string.newdl_extracting_native_libraries, 0, totalCount);

        File targetDirectory = new File(VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()), "natives/"+versionName);
        VoidFiles.ensureDirectory(targetDirectory);
        VoidNativeLibraryExtractor nativesExtractor = new VoidNativeLibraryExtractor(VoidApplication.getInstance(), targetDirectory);
        int extractedCount = 0;
        for(NativeLibraryExtractable extractable : mDeclaredNatives) {
            if(extractable.extractInfo == null) nativesExtractor.extractFromAar(extractable.path);
            else nativesExtractor.extractMoJson(extractable.path, extractable.extractInfo);
            extractedCount++;
            VoidProgressManager.submitProgress(ProgressLayout.DOWNLOAD_GAME, extractedCount * 100 / totalCount,
                    R.string.newdl_extracting_native_libraries, extractedCount, totalCount);
        }
    }

    private File downloadGameJson(JVersionList.Version verInfo) throws IOException, VoidPresentableException, VoidMirrorTamperedException {
        File targetFile = createGameJsonPath(verInfo.id);
        if(verInfo.sha1 == null && targetFile.canRead() && targetFile.isFile())
            return targetFile;
        checkedCreateParentDirectory(targetFile);
        try {
            VoidFileIntegrity.ensureSha1(targetFile, VoidLauncherPreferences.PREF_VERIFY_MANIFEST ? verInfo.sha1 : null, () -> {
                VoidProgressManager.submitProgress(ProgressLayout.DOWNLOAD_GAME, 0,
                        R.string.newdl_downloading_metadata, targetFile.getName());
                VoidDownloadSource.downloadFileMirrored(VoidDownloadSource.DOWNLOAD_CLASS_METADATA, verInfo.url, targetFile);
            });
        }catch (VoidVerificationException e) {
            if(VoidDownloadSource.isMirrored()) throw new VoidMirrorTamperedException();
            else throw e;
        }
        return targetFile;
    }

    private JAssets downloadAssetsIndex(JVersionList.Version verInfo) throws IOException, VoidPresentableException {
        JVersionList.AssetIndex assetIndex = verInfo.assetIndex;
        if(assetIndex == null || verInfo.assets == null) return null;
        File targetFile = new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).assetsDirectory, "indexes"+ File.separator + verInfo.assets + ".json");
        checkedCreateParentDirectory(targetFile);
        VoidFileIntegrity.ensureSha1(targetFile, assetIndex.sha1, ()-> {
            VoidProgressManager.submitProgress(ProgressLayout.DOWNLOAD_GAME, 0,
                    R.string.newdl_downloading_metadata, targetFile.getName());
            VoidDownloadSource.downloadFileMirrored(VoidDownloadSource.DOWNLOAD_CLASS_METADATA, assetIndex.url, targetFile);
        });
        return checkedParseJson(targetFile, JAssets.class);
    }
    
    private ClientInfo getClientInfo(JVersionList.Version verInfo) {
        Map<String, ClientInfo> downloads = verInfo.downloads;
        if(downloads == null) return null;
        return downloads.get("client");
    }

    /**
     * Download (if necessary) and process a version's metadata, scheduling all downloads that this
     * version needs.
     * @param assetManager AssetManager, used for automatic installation of JRE 17 if needed
     * @param verInfo The JMinecraftVersionList.Version from the version list, if available
     * @param versionName The version ID (necessary)
     * @throws IOException if the download of any of the metadata files fails
     */
    private void downloadAndProcessMetadata(AssetManager assetManager, JVersionList.Version verInfo, String versionName)
            throws VoidPresentableException, VoidMirrorTamperedException, VoidRuntimeSelectionException, IOException {
        File versionJsonFile;
        if(verInfo != null) versionJsonFile = downloadGameJson(verInfo);
        else versionJsonFile = createGameJsonPath(versionName);

        if(!versionJsonFile.canRead()) metadataAccessException();
        verInfo = checkedParseJson(versionJsonFile, JVersionList.Version.class);

        try {
            if (assetManager != null)
                VoidLegacyRuntimeUpdateAdapter.updateRuntimeIfNeeded(assetManager, verInfo);
        }catch (IOException e) {
            throw new VoidPresentableException(R.string.mjdl_disk_error_title, R.string.mjdl_disk_error_subtitle_2);
        }

        JAssets assets = downloadAssetsIndex(verInfo);
        if(assets != null) scheduleAssetDownloads(assets, verInfo.assets);

        ClientInfo clientInfo = getClientInfo(verInfo);
        if(clientInfo != null) scheduleGameJarDownload(clientInfo, versionName);

        if(verInfo.libraries != null) {
            mAllLibraries.addAll(Arrays.asList(verInfo.libraries));
        }

        if(verInfo.logging != null) scheduleLoggingAssetDownloadIfNeeded(verInfo.logging);

        if(VoidText.isValidString(verInfo.inheritsFrom)) {
            JVersionList.Version inheritedVersion = VoidMinecraftMetadata.getListedVersion(verInfo.inheritsFrom);
            // Infinite inheritance !?! :noway:
            downloadAndProcessMetadata(assetManager, inheritedVersion, verInfo.inheritsFrom);
        }
    }

    private void growDownloadList(int addedElementCount) {
        mScheduledDownloadTasks.ensureCapacity(mScheduledDownloadTasks.size() + addedElementCount);
    }

    private void scheduleDownload(File targetFile, int downloadClass, String url, String sha1,
                                  long size) throws VoidPresentableException {
        scheduleDownload(targetFile, true, downloadClass, url, sha1, size);
    }

    private void scheduleDownload(File targetFile, boolean createSubdir, int downloadClass, String url, String sha1,
                                  long size) throws VoidPresentableException {
        if(createSubdir) checkedCreateParentDirectory(targetFile);

        if(!VoidText.isValidString(sha1)) sha1 = null;
        URL urlObject = null;
        try {
            if(VoidText.isValidString(url)) urlObject = new URL(url);
        } catch (MalformedURLException e) {
            genericSyntaxException(url + " is not a valid URL");
        }

        TaskMetadata taskMetadata = new TaskMetadata(targetFile, urlObject, size, sha1, downloadClass);
        mScheduledDownloadTasks.add(taskMetadata);
    }

    /**
     * Schedule the download of an AAR library containing the required natives, for later extraction
     * and adding to the library path.
     * @param baseRepository the source Maven repository to download from.
     * @param name the library to get the name from.
     * @throws IOException in case if download scheduling fails.
     */
    private void scheduleAarDownload(String baseRepository, MavenName name) throws VoidPresentableException {
        String path = name.toPath(null, ".aar");
        String downloadUrl = baseRepository + path;
        File targetPath = new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).librariesDirectory, path);
        mDeclaredNatives.add(new NativeLibraryExtractable(targetPath, null));
        scheduleDownload(targetPath, VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES, downloadUrl, null, -1);
    }

    private void submitBareLibrary(String path, String baseUrl) throws VoidPresentableException {
        File artifactPath = new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).librariesDirectory, path);
        if(!mClassPath.add(artifactPath)) {
            Log.w("VoidMinecraftDownloader", "Repeated classpath entry "+ path +" skipped");
            return;
        }
        scheduleDownload(artifactPath,
                VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES,
                baseUrl + path, null, -1
        );
    }

    private File submitArtifact(LibraryArtifact artifact, String subPath) throws VoidPresentableException {
        File artifactPath = new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).librariesDirectory, subPath);
        if(!mClassPath.add(artifactPath)) {
            Log.w("VoidMinecraftDownloader", "Repeated classpath entry " + artifact.path +" skipped");
            return null;
        }
        scheduleDownload(artifactPath,
                VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES,
                artifact.url, artifact.sha1, artifact.size
        );

        return artifactPath;
    }

    private static boolean canIgnoreNatives(MavenName name) {
        return name.provider.equals("com.mojang") && name.module.equals("text2speech");
    }

    private void processNatives(DependentLibrary library) throws VoidPresentableException {
        String libraryClassifier = library.natives.get(mNativeName);
        if(libraryClassifier == null) {
            boolean canIgnore = canIgnoreNatives(library.name);
            if(!canIgnore)
                throw new VoidPresentableException(R.string.mjdl_native_error_title, R.string.mjdl_native_error_subtitle_1, library.name.toString(), mNativeName);
            return;
        }

        LibraryArtifact artifact = library.downloads.classifiers.get(libraryClassifier);
        if(artifact == null)
            genericSyntaxException("library "+library.name +" is missing required classifier "+ libraryClassifier);

        String subPath = artifact.path;
        if(subPath == null) subPath = library.name.toPath(libraryClassifier);

        File artifactPath = submitArtifact(artifact, subPath);
        if(library.extract != null && artifactPath != null) {
            mDeclaredNatives.add(new NativeLibraryExtractable(artifactPath, library.extract));
        }
    }

    private void processLibraryWithDownloads(DependentLibrary library) throws VoidPresentableException {
        DependentLibrary.LibraryDownloads downloads = library.downloads;
        if(downloads.artifact != null) {

            String subPath = downloads.artifact.path;
            if(subPath == null) subPath = library.name.toPath();

            submitArtifact(downloads.artifact, subPath);
        }
        if(library.natives != null && downloads.classifiers != null) processNatives(library);
    }

    private void processRawLibrary(DependentLibrary library) throws VoidPresentableException {
        String path = library.name.toPath();
        String baseUrl = library.url;
        if(baseUrl != null) baseUrl = baseUrl.replace("http://","https://");
        else baseUrl = "https://libraries.minecraft.net/";
        submitBareLibrary(path, baseUrl);
    }

    private void preCreateAssetDirs(File basePath) throws VoidPresentableException {
        char[] chars = new char[] {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
        for (char a : chars) {
            for (char b : chars) {
                checkedCreateDirectoryBasic(new File(basePath, new StringBuilder(2).append(a).append(b).toString()));
            }
        }
    }

    private File getAssetsBasePath(JAssets assets, String indexName) {
        if(assets.virtual) return new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).assetsDirectory, "virtual/"+indexName);
        // TODO: Do this correctly. resources/ should be in the game's CWD
        else if(assets.mapToResources) return VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).obsoleteResourcesDirectory;
        else return new File(VoidRuntimePaths.resolveGameLayout(VoidApplication.getInstance()).assetsDirectory, "objects/");
    }

    private void scheduleAssetDownloads(JAssets assets, String indexName) throws VoidPresentableException {
        if(assets.objects == null) return;
        Set<Map.Entry<String, JAssetInfo>> assetObjects = assets.objects.entrySet();
        growDownloadList(assetObjects.size());
        File basePath = getAssetsBasePath(assets, indexName);
        boolean hashed = !assets.virtual && !assets.mapToResources;

        if(hashed) preCreateAssetDirs(basePath);

        Set<String> hashedAssets = new HashSet<>((int) Math.ceil(assetObjects.size() / 0.75f) + 1);

        for(Map.Entry<String, JAssetInfo> asset : assetObjects) {
            JAssetInfo assetInfo = asset.getValue();
            if(assetInfo == null) {
                continue;
            }

            String hashedPath = new StringBuilder(3 + assetInfo.hash.length())
                    .append(assetInfo.hash.substring(0, 2))
                    .append(File.separator)
                    .append(assetInfo.hash)
                    .toString();

            File targetFile = hashed ? new File(basePath, hashedPath) : new File(basePath, asset.getKey());

            if(!hashed || hashedAssets.add(assetInfo.hash)) scheduleDownload(targetFile,
                    !hashed,
                    VoidDownloadSource.DOWNLOAD_CLASS_ASSETS,
                    MC_RES + hashedPath,
                    assetInfo.hash,
                    assetInfo.size);
        }
        hashedAssets.clear();
    }

    private void scheduleLoggingAssetDownloadIfNeeded(JVersionList.LoggingConfig loggingConfig) throws VoidPresentableException {
        if(loggingConfig.client == null || loggingConfig.client.file == null) return;
        JVersionList.FileProperties loggingFileProperties = loggingConfig.client.file;
        File internalLoggingConfig = new File(new File(VoidRuntimePaths.getDataDirectory(VoidApplication.getInstance()), "security"),
                loggingFileProperties.id.replace("client", "log4j-rce-patch"));
        if(internalLoggingConfig.exists()) return;
        File destination = new File(VoidRuntimePaths.getGameDirectory(VoidApplication.getInstance()), loggingFileProperties.id);
        scheduleDownload(destination,
                VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES,
                loggingFileProperties.url,
                loggingFileProperties.sha1,
                loggingFileProperties.size
        );
    }

    private void scheduleGameJarDownload(ClientInfo clientInfo, String versionName) throws VoidPresentableException {
        File clientJar = createGameJarPath(versionName);
        growDownloadList(1);
        scheduleDownload(clientJar,
                VoidDownloadSource.DOWNLOAD_CLASS_LIBRARIES,
                clientInfo.url,
                clientInfo.sha1,
                clientInfo.size
        );
        // Store the path of the JAR to copy it into our new version folder later.
        mSourceJarFile = clientJar;
    }

    private static <T> T checkedParseJson(File file, Class<T> targetClass) throws VoidPresentableException {
        try {
            T rv = VoidJson.readFromFile(file, targetClass);
            if(rv == null)
                throw new VoidPresentableException(R.string.mjdl_json_error_title, R.string.mjdl_json_error_subtitle_3);
            return rv;
        } catch (IOException e) {
            throw new VoidPresentableException(R.string.mjdl_disk_error_title, R.string.mjdl_disk_error_subtitle_4);
        } catch (JsonParseException e) {
            throw new VoidPresentableException(R.string.mjdl_json_error_title, R.string.mjdl_json_error_subtitle_3);
        }
    }

    private static void checkedCreateDirectoryBasic(File targetFile) throws VoidPresentableException {
        if(!targetFile.isDirectory() && !targetFile.mkdirs())
            throw new VoidPresentableException(R.string.mjdl_disk_error_title, R.string.mjdl_disk_error_subtitle_1, targetFile.getAbsolutePath());
    }

    private static void checkedCreateParentDirectory(File targetFile) throws VoidPresentableException {
        File parent = targetFile.getParentFile();
        if(parent != null) checkedCreateDirectoryBasic(parent);
    }

    private void genericSyntaxException(String info) throws VoidPresentableException {
        throw new VoidPresentableException(R.string.mjdl_json_error_title, R.string.mjdl_json_error_subtitle_2, info);
    }

    private void metadataAccessException() throws VoidPresentableException {
        throw new VoidPresentableException(R.string.mjdl_json_error_title, R.string.mjdl_json_error_subtitle_1);
    }

    private static MavenName toVanillaName(MavenName name){
        int suffix = name.version.indexOf("-mojang");
        if(suffix == -1) return name;
        return new MavenName(name.provider, name.module, name.version.substring(0, suffix), name.extra);
    }
}
