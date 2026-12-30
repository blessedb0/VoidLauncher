package git.artdeell.voidlauncher.controls.gamepad;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import git.artdeell.mojo.input.gamepad.GamepadMap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/** VOID-owned persistence repository for the existing gamepad mapping schema. */
public final class VoidGamepadMapRepository {
    private static final Logger LOGGER = Logger.getLogger(VoidGamepadMapRepository.class.getName());

    private final File storeFile;
    private final Gson gson;
    private GamepadMap mInMenuMap;
    private GamepadMap mInGameMap;
    private boolean loaded;

    public VoidGamepadMapRepository(File storeFile, Gson gson) {
        if (storeFile == null || gson == null) {
            throw new IllegalArgumentException("Store file and Gson instance are required");
        }
        this.storeFile = storeFile;
        this.gson = gson;
    }

    /** Reloads the persisted mapping, retaining the established JSON field names. */
    public synchronized void load() {
        PersistedMaps persisted = null;
        if (storeFile.isFile() && storeFile.canRead()) {
            try (java.io.Reader reader = new java.io.InputStreamReader(
                    new java.io.FileInputStream(storeFile), StandardCharsets.UTF_8)) {
                persisted = gson.fromJson(reader, PersistedMaps.class);
            } catch (IOException | JsonParseException e) {
                LOGGER.log(Level.WARNING, "Unable to load persisted gamepad mappings; defaults will be used", e);
            }
        }

        mInGameMap = persisted == null ? null : persisted.mInGameMap;
        mInMenuMap = persisted == null ? null : persisted.mInMenuMap;
        if (mInGameMap == null || !mInGameMap.isUsable()) {
            mInGameMap = GamepadMap.getDefaultGameMap();
        }
        if (mInMenuMap == null || !mInMenuMap.isUsable()) {
            mInMenuMap = GamepadMap.getDefaultMenuMap();
        }
        loaded = true;
    }

    public synchronized GamepadMap getGameMap() {
        ensureLoaded();
        return mInGameMap;
    }

    public synchronized GamepadMap getMenuMap() {
        ensureLoaded();
        return mInMenuMap;
    }

    /** Writes a complete sibling file and publishes it without truncating the previous map. */
    public synchronized void save() throws IOException {
        ensureLoaded();
        File parent = storeFile.getAbsoluteFile().getParentFile();
        if (parent == null || (!parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory())) {
            throw new IOException("Unable to create gamepad mapping directory");
        }

        File temporary = File.createTempFile(".void-gamepad-map-", ".tmp", parent);
        File backup = null;
        boolean movedToBackup = false;
        try {
            PersistedMaps persisted = new PersistedMaps();
            persisted.mInGameMap = mInGameMap;
            persisted.mInMenuMap = mInMenuMap;
            try (FileOutputStream output = new FileOutputStream(temporary, false);
                 Writer writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
                gson.toJson(persisted, writer);
                writer.flush();
                output.getFD().sync();
            }

            if (storeFile.exists()) {
                backup = File.createTempFile(".void-gamepad-map-backup-", ".tmp", parent);
                if (!backup.delete() || !storeFile.renameTo(backup)) {
                    throw new IOException("Unable to preserve previous gamepad mapping");
                }
                movedToBackup = true;
            }

            if (!temporary.renameTo(storeFile)) {
                if (movedToBackup && backup != null && backup.renameTo(storeFile)) {
                    movedToBackup = false;
                }
                throw new IOException("Unable to publish gamepad mapping");
            }

            movedToBackup = false;
            if (backup != null && backup.exists()) backup.delete();
        } finally {
            if (temporary.exists()) temporary.delete();
            if (backup != null && backup.exists()) {
                if (movedToBackup && !storeFile.exists()) backup.renameTo(storeFile);
                else backup.delete();
            }
        }
    }

    private void ensureLoaded() {
        if (!loaded) load();
    }

    /** Mirrors the old store's serialized field names for backward compatibility. */
    private static final class PersistedMaps {
        GamepadMap mInMenuMap;
        GamepadMap mInGameMap;
    }
}
