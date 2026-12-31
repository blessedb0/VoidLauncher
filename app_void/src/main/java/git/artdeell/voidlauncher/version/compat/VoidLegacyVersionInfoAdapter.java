package git.artdeell.voidlauncher.version.compat;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.json.VoidJson;
import git.artdeell.voidlauncher.version.VoidVersionInfoResolver;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Transitional adapter for callers that still require the historical JVersionList DTO. */
public final class VoidLegacyVersionInfoAdapter {
    private VoidLegacyVersionInfoAdapter() {
    }

    public static JVersionList.Version load(File gameDirectory, String versionId)
            throws IOException {
        return load(gameDirectory, versionId, false);
    }

    public static JVersionList.Version load(File gameDirectory, String versionId,
                                            boolean skipInheriting) throws IOException {
        JVersionList.Version customVersion = readVersion(gameDirectory, versionId);
        if (skipInheriting || customVersion.inheritsFrom == null
                || customVersion.inheritsFrom.equals(customVersion.id)) {
            normalizeJavaVersion(customVersion);
            return customVersion;
        }

        final JVersionList.Version parentVersion;
        try {
            parentVersion = readVersion(gameDirectory, customVersion.inheritsFrom);
        } catch (IOException exception) {
            throw new IOException("Missing source version " + customVersion.inheritsFrom
                    + " required by " + versionId, exception);
        }

        inheritScalarMetadata(parentVersion, customVersion);
        mergeGameArguments(parentVersion, customVersion);
        normalizeJavaVersion(parentVersion);
        return parentVersion;
    }

    private static JVersionList.Version readVersion(File gameDirectory, String versionId)
            throws IOException {
        File versionFile = VoidVersionInfoResolver.resolveVersionFile(gameDirectory, versionId);
        if (!versionFile.isFile() || !versionFile.canRead()) {
            throw new IOException("Minecraft version metadata is unavailable: " + versionId);
        }
        try {
            JVersionList.Version version =
                    VoidJson.GSON.fromJson(VoidFileIO.read(versionFile), JVersionList.Version.class);
            if (version == null) {
                throw new IOException("Minecraft version metadata is empty: " + versionId);
            }
            return version;
        } catch (RuntimeException exception) {
            throw new IOException("Unable to parse Minecraft version metadata: " + versionId,
                    exception);
        }
    }

    private static void inheritScalarMetadata(JVersionList.Version parent,
                                              JVersionList.Version custom) {
        if (custom.assetIndex != null) parent.assetIndex = custom.assetIndex;
        if (custom.assets != null) parent.assets = custom.assets;
        if (custom.id != null) parent.id = custom.id;
        if (custom.mainClass != null) parent.mainClass = custom.mainClass;
        if (custom.minecraftArguments != null) parent.minecraftArguments = custom.minecraftArguments;
        if (custom.releaseTime != null) parent.releaseTime = custom.releaseTime;
        if (custom.time != null) parent.time = custom.time;
        if (custom.type != null) parent.type = custom.type;
        if (custom.environment != null) parent.environment = custom.environment;
        parent.disableRendererChecks = custom.disableRendererChecks;
    }

    private static void mergeGameArguments(JVersionList.Version parent,
                                           JVersionList.Version custom) {
        if (parent.arguments == null || custom.arguments == null
                || parent.arguments.game == null || custom.arguments.game == null) {
            return;
        }

        List<Object> merged = new ArrayList<>(Arrays.asList(parent.arguments.game));
        Object[] customArguments = custom.arguments.game;
        int skipNext = 0;
        for (int index = 0; index < customArguments.length; index++) {
            if (skipNext > 0) {
                skipNext--;
                continue;
            }
            Object argument = customArguments[index];
            if (argument instanceof String) {
                String value = (String) argument;
                if (value.startsWith("--") && merged.contains(value)) {
                    if (index + 1 < customArguments.length) {
                        Object next = customArguments[index + 1];
                        if (next instanceof String && !((String) next).startsWith("--")) {
                            skipNext++;
                        }
                    }
                } else {
                    merged.add(value);
                }
            } else if (!merged.contains(argument)) {
                merged.add(argument);
            }
        }
        parent.arguments.game = merged.toArray(new Object[0]);
    }

    private static void normalizeJavaVersion(JVersionList.Version version) {
        if (version.javaVersion != null && version.javaVersion.majorVersion == 0) {
            version.javaVersion.majorVersion = version.javaVersion.version;
        }
    }
}
