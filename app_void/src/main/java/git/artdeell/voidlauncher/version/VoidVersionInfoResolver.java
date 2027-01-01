package git.artdeell.voidlauncher.version;

import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.json.VoidJson;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Resolves metadata from the launcher's global .minecraft directory, never an instance world directory. */
public final class VoidVersionInfoResolver {
    private VoidVersionInfoResolver() {
    }

    public static VoidMinecraftVersion loadVoid(File minecraftDirectory, String versionId)
            throws IOException {
        return loadVoid(minecraftDirectory, versionId, false);
    }

    public static VoidMinecraftVersion loadVoid(File minecraftDirectory, String versionId,
                                                boolean skipInheriting) throws IOException {
        VoidMinecraftVersion customVersion = readVoidVersion(minecraftDirectory, versionId);
        if (skipInheriting || customVersion.inheritsFrom == null
                || customVersion.inheritsFrom.equals(customVersion.id)) {
            normalizeJavaVersion(customVersion);
            return customVersion;
        }

        final VoidMinecraftVersion parentVersion;
        try {
            parentVersion = readVoidVersion(minecraftDirectory, customVersion.inheritsFrom);
        } catch (IOException exception) {
            throw new IOException("Missing source version " + customVersion.inheritsFrom
                    + " required by " + versionId, exception);
        }

        inheritScalarMetadata(parentVersion, customVersion);
        mergeGameArguments(parentVersion, customVersion);
        normalizeJavaVersion(parentVersion);
        return parentVersion;
    }

    private static VoidMinecraftVersion readVoidVersion(File minecraftDirectory, String versionId)
            throws IOException {
        File versionFile = resolveVersionFile(minecraftDirectory, versionId);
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
        if (custom.arguments == null || custom.arguments.game == null) {
            return;
        }

        // A child may introduce structured game arguments even when its parent
        // only uses the legacy minecraftArguments field (or has no arguments object).
        // Preserve any inherited JVM arguments while creating the missing container.
        if (parent.arguments == null) {
            parent.arguments = new VoidMinecraftVersion.Arguments();
        }
        if (parent.arguments.game == null || parent.arguments.game.length == 0) {
            parent.arguments.game = Arrays.copyOf(custom.arguments.game,
                    custom.arguments.game.length);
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

    public static File resolveVersionFile(File minecraftDirectory, String versionId)
            throws IOException {
        if (minecraftDirectory == null) throw new IllegalArgumentException("minecraftDirectory == null");
        if (versionId == null || versionId.trim().isEmpty()
                || ".".equals(versionId) || "..".equals(versionId)
                || versionId.indexOf('/') >= 0 || versionId.indexOf('\\') >= 0
                || versionId.indexOf(0) >= 0) {
            throw new IOException("Invalid Minecraft version identifier");
        }

        File versionsRoot = new File(minecraftDirectory, "versions").getCanonicalFile();
        File candidate = new File(new File(versionsRoot, versionId), versionId + ".json")
                .getCanonicalFile();
        String rootPath = versionsRoot.getPath() + File.separator;
        if (!candidate.getPath().startsWith(rootPath)) {
            throw new IOException("Minecraft version metadata escapes the versions directory");
        }
        return candidate;
    }


}