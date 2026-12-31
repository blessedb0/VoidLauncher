package git.artdeell.voidlauncher.instances.install;

import git.artdeell.voidlauncher.instances.model.VoidInstance;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import android.os.Bundle;

import com.kdt.mcgui.ProgressLayout;

import git.blessed.voidlauncher.awt.AWTActivity;
import git.artdeell.voidlauncher.ui.launcher.VoidLauncherActivity;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.mojo.Tools;

import git.artdeell.voidlauncher.concurrent.VoidContextExecutor;
import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;
import git.artdeell.voidlauncher.concurrent.VoidMainThread;
import git.artdeell.mojo.modding.optifine.OFDownloadPageScraper;
import git.artdeell.voidlauncher.progress.VoidDownloaderProgressWrapper;
import git.artdeell.voidlauncher.net.VoidFileIntegrity;
import git.artdeell.mojo.utils.DownloadUtils;
import git.artdeell.mojo.utils.JSONUtils;
import git.artdeell.voidlauncher.notifications.VoidNotificationManager;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import git.artdeell.mojo.R;

public class VoidInstanceInstaller implements VoidContextExecutorTask {
    private static File getLastInstallInfo() {
        return new File(VoidRuntimePaths.getCacheDirectory(VoidApplication.getInstance()), "last_installer.json");
    }

    private static final String[] TRUSTED_URLS = new String[] {
            "https://maven.neoforged.net/releases/net/neoforged/neoforge/",
            "https://maven.minecraftforge.net/net/minecraftforge/forge/",
            "https://optifine.net/adloadx"
    };

    public String installerJar;
    private transient File installerJarFile;
    private transient String mTransformedUrl;
    public List<String> commandLineArgs;
    public String installerUrlTransformer;
    public String installerDownloadUrl;
    public String installerSha1;

    private File installerJar() {
        if(installerJarFile == null) return installerJarFile = new File(installerJar);
        return installerJarFile;
    }

    private String installerDownloadUrl() throws IOException{
        if(mTransformedUrl != null) return mTransformedUrl;
        String newUrl;
        if ("optifine".equals(installerUrlTransformer)) {
            newUrl = OFDownloadPageScraper.run(installerDownloadUrl);
        }else {
            newUrl = installerDownloadUrl;
        }
        mTransformedUrl = newUrl;
        return newUrl;
    }

    private void writeLastInstaller() throws IOException {
        JSONUtils.writeToFile(getLastInstallInfo(), this);
    }

    public void threadedStart() throws IOException {
        try {
            final byte[] buffer = new byte[8192];
            final VoidDownloaderProgressWrapper wrapper = new VoidDownloaderProgressWrapper(
                    R.string.mcl_launch_downloading_progress, ProgressLayout.INSTANCE_INSTALL
            );
            wrapper.extraString = installerJar().getName();
            VoidFileIntegrity.ensureSha1(installerJar(), installerSha1, ()->{
                DownloadUtils.downloadFileMonitored(installerDownloadUrl(), installerJar(), buffer, wrapper);
            });
            VoidContextExecutor.execute(this);
        } finally {
            ProgressLayout.clearProgress(ProgressLayout.INSTANCE_INSTALL);
        }
    }

    public static void postInstallCheck(AssetManager assetManager) throws IOException {
        File lastInstallInfo = getLastInstallInfo();
        if (!lastInstallInfo.exists() || !lastInstallInfo.isFile()) return;
        VoidInstanceInstaller lastInstaller = JSONUtils.readFromFile(lastInstallInfo, VoidInstanceInstaller.class);
        boolean ignored = lastInstaller.installerJar().delete();
        if (!lastInstallInfo.delete()) throw new IOException("Failed to delete mod installer info");
        String targetVersionId = VoidProfileWatcher.consumePendingVersion(assetManager);
        if(targetVersionId == null) return;
        for(VoidInstance instance : VoidApplication.getInstance().getInstanceRepository().loadAllInstanceModels()) {
            if(!lastInstaller.equals(instance.installer)) continue;
            instance.installer = null;
            instance.versionId = targetVersionId;
            instance.write();
        }
    }

    public static void postInstallCheck(Context context) {
        try {
            VoidInstanceInstaller.postInstallCheck(context.getAssets());
        }catch (Exception e) {
            Tools.showError(context, e);
            File lastInstallInfo = getLastInstallInfo();
            if (lastInstallInfo.isFile()) {
                boolean ignored = lastInstallInfo.delete();
            }
        }
    }

    public void start() {
        ProgressLayout.setProgress(ProgressLayout.INSTANCE_INSTALL, 0);
        VoidApplication.sExecutorService.execute(()->{
            try {
                threadedStart();
            }catch (Exception e) {
                Tools.showErrorRemote(e);
            }
        });
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof VoidInstanceInstaller)) return false;
        VoidInstanceInstaller that = (VoidInstanceInstaller) object;
        return Objects.equals(installerJar, that.installerJar) &&
                Objects.equals(commandLineArgs, that.commandLineArgs) &&
                Objects.equals(installerDownloadUrl, that.installerDownloadUrl) &&
                Objects.equals(installerUrlTransformer, that.installerUrlTransformer) &&
                Objects.equals(installerSha1, that.installerSha1);
    }

    @Override
    public int hashCode() {
        return Objects.hash(installerJar, commandLineArgs, installerDownloadUrl, installerUrlTransformer, installerSha1);
    }

    private boolean isTrustedInstaller() {
        for(String frontTrusted : TRUSTED_URLS) {
            if(installerDownloadUrl.startsWith(frontTrusted)) return true;
        }
        return false;
    }

    @Override
    public void executeWithActivity(Activity activity) {
        try {
            VoidProfileWatcher.installDefaultProfiles(activity.getAssets());
            writeLastInstaller();
        }catch (Exception e) {
            Tools.showError(activity, e);
            return;
        }
        Intent intent = new Intent(activity, AWTActivity.class);
        Bundle extras = new Bundle();
        extras.putStringArrayList("javaArgs", new ArrayList<>(commandLineArgs));
        extras.putString("modPath", installerJar);
        extras.putBoolean("trusted", isTrustedInstaller());
        intent.putExtras(extras);
        activity.startActivity(intent);
    }

    @Override
    public void executeWithApplication(Context context) {
        VoidMainThread.post(() -> VoidNotificationManager.sendBasicNotification(context,
                R.string.modpack_install_notification_title,
                R.string.modpack_install_notification_success,
                new Intent(context, VoidLauncherActivity.class),
                VoidNotificationManager.PENDINGINTENT_CODE_DOWNLOAD_SERVICE,
                VoidNotificationManager.NOTIFICATION_ID_DOWNLOAD_LISTENER
        ));
    }
}
