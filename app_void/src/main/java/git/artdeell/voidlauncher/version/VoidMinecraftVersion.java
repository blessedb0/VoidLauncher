package git.artdeell.voidlauncher.version;

import androidx.annotation.Keep;

import java.util.Map;

/** VOID-owned subset of the Mojang version metadata schema required by the game bootstrap. */
@Keep
public final class VoidMinecraftVersion {
    public String id;
    public String inheritsFrom;
    public String mainClass;
    public String minecraftArguments;
    public String assets;
    public String type;
    public String releaseTime;
    public String time;
    public boolean disableRendererChecks;
    public JavaVersion javaVersion;
    public Logging logging;
    public Arguments arguments;
    public AssetIndex assetIndex;
    public Map<String, String> environment;

    @Keep
    public static final class JavaVersion {
        public String component;
        public int majorVersion;
        public int version;
    }

    @Keep
    public static final class Logging {
        public ClientLogging client;
    }

    @Keep
    public static final class ClientLogging {
        public String argument;
        public FileInfo file;
        public String type;
    }

    @Keep
    public static final class FileInfo {
        public String id;
        public String url;
        public String sha1;
        public long size;
    }

    @Keep
    public static final class Arguments {
        public Object[] game;
        public Object[] jvm;
    }

    @Keep
    public static final class AssetIndex {
        public String id;
        public String sha1;
        public String url;
        public long size;
        public long totalSize;
    }
}
