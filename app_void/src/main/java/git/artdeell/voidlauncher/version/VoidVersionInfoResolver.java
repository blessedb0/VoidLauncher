package git.artdeell.voidlauncher.version;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.json.VoidJson;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Resolves a Minecraft version JSON and its launcher-supported inheritance rules. */
public final class VoidVersionInfoResolver {
    private VoidVersionInfoResolver() {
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

    public static VoidMinecraftVersion loadVoid(File gameDirectory, String versionId)
            throws IOException {
        return loadVoid(gameDirectory, versionId, false);
    }

    public static VoidMinecraftVersion loadVoid(File gameDirectory, String versionId,
                                                boolean skipInheriting) throws IOException {
        VoidMinecraftVersion customVersion = readVoidVersion(gameDirectory, versionId);
        if (skipInheriting || customVersion.inheritsFrom == null
                || customVersion.inheritsFrom.equals(customVersion.id)) {
            normalizeJavaVersion(customVersion);
            return customVersion;
        }

        final VoidMinecraftVersion parentVersion;
        try {
            parentVersion = readVoidVersion(gameDirectory, customVersion.inheritsFrom);
        } catch (IOException exception) {
            throw new IOException("Missing source version " + customVersion.inheritsFrom
                    + " required by " + versionId, exception);
        }

        inheritScalarMetadata(parentVersion, customVersion);
        mergeGameArguments(parentVersion, customVersion);
        normalizeJavaVersion(parentVersion);
        return parentVersion;
    }

    private static VoidMinecraftVersion readVoidVersion(File gameDirectory, String versionId)
            throws IOException {
        File versionFile = resolveVersionFile(gameDirectory, versionId);
        if (!versionFile.isFile() || !versionFile.canRead()) {
            throw new IOException("Minecraft version metadata is unavailable: " + versionId);
        }
        try {
            VoidMinecraftVersion version =
                    VoidJson.GSON.fromJson(VoidFileIO.read(versionFile), VoidMinecraftVersion.class);
            if (version == null) {
                throw new IOException("Minecraft version metadata is empty: " + versionId);
            }
            return version;
        } catch (RuntimeException exception) {
            throw new IOException("Unable to parse Minecraft version metadata: " + versionId,
                    exception);
        }
    }

    private static void inheritScalarMetadata(VoidMinecraftVersion parent,
                                              VoidMinecraftVersion custom) {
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

    private static void mergeGameArguments(VoidMinecraftVersion parent,
                                           VoidMinecraftVersion custom) {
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

    private static void normalizeJavaVersion(VoidMinecraftVersion version) {
        if (version.javaVersion != null && version.javaVersion.majorVersion == 0) {
            version.javaVersion.majorVersion = version.javaVersion.version;
        }
    }

    private static JVersionList.Version readVersion(File gameDirectory, String versionId)
            throws IOException {
        File versionFile = resolveVersionFile(gameDirectory, versionId);
        if (!versionFile.isFile() || !versionFile.canRead()) {
            throw new IOException("Minecraft version metadata is unavailable: " + versionId);
        }
        try {
            JVersionList.Version version =
                    VoidJson.GSON.fromJson(VoidFileIO.read(versionFile), JVersionList.Version.class);
            if (version == null) throw new IOException("Minecraft version metadata is empty: " + versionId);
            return version;
        } catch (RuntimeException exception) {
            throw new IOException("Unable to parse Minecraft version metadata: " + versionId,
                    exception);
        }
    }

    private static File resolveVersionFile(File gameDirectory, String versionId)
            throws IOException {
        if (gameDirectory == null) throw new IllegalArgumentException("gameDirectory == null");
        if (versionId == null || versionId.trim().isEmpty()
                || ".".equals(versionId) || "..".equals(versionId)
                || versionId.indexOf('/') >= 0 || versionId.indexOf('\\') >= 0
                || versionId.indexOf(0) >= 0) {
            throw new IOException("Invalid Minecraft version identifier");
        }

        File versionsRoot = new File(gameDirectory, "versions").getCanonicalFile();
        File candidate = new File(new File(versionsRoot, versionId), versionId + ".json")
                .getCanonicalFile();
        String rootPath = versionsRoot.getPath() + File.separator;
        if (!candidate.getPath().startsWith(rootPath)) {
            throw new IOException("Minecraft version metadata escapes the versions directory");
        }
        return candidate;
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
        // The historical resolver always copied this primitive field, including false.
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
            // LabyMod 4 stores the major version in the legacy "version" field.
            version.javaVersion.majorVersion = version.javaVersion.version;
        }
    }
}
