package git.artdeell.mojo.input.gamepad;

import android.util.Log;

import com.google.gson.JsonParseException;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.utils.FileUtils;

import java.io.File;
import java.io.IOException;

public class GamepadMapStore {
    private static final File STORE_FILE = new File(Tools.DIR_DATA, "gamepad_map.json");
    private static GamepadMapStore sMapStore;
    private GamepadMap mInMenuMap;
    private GamepadMap mInGameMap;
    private static GamepadMapStore createDefault() {
        GamepadMapStore mapStore = new GamepadMapStore();
        mapStore.mInGameMap = GamepadMap.getDefaultGameMap();
        mapStore.mInMenuMap = GamepadMap.getDefaultMenuMap();
        return mapStore;
    }

    private static synchronized void loadIfNecessary() {
        if (sMapStore != null) return;
        load();
    }

    public static synchronized void load() {
        GamepadMapStore mapStore = null;
        if(STORE_FILE.exists() && STORE_FILE.canRead()) {
            try {
                String storeFileContent = Tools.read(STORE_FILE);
                mapStore = Tools.GLOBAL_GSON.fromJson(storeFileContent, GamepadMapStore.class);
            } catch (JsonParseException | IOException e) {
                Log.w("GamepadMapStore", "Map store failed to load!", e);
            }
        }
        if (mapStore == null) {
            mapStore = createDefault();
        } else {
            if (mapStore.mInGameMap == null || !mapStore.mInGameMap.isUsable()) {
                mapStore.mInGameMap = GamepadMap.getDefaultGameMap();
            }
            if (mapStore.mInMenuMap == null || !mapStore.mInMenuMap.isUsable()) {
                mapStore.mInMenuMap = GamepadMap.getDefaultMenuMap();
            }
        }
        sMapStore = mapStore;
    }

    public static synchronized void save() throws IOException {
        if(sMapStore == null) throw new RuntimeException("Must load map store first!");
        FileUtils.ensureParentDirectory(STORE_FILE);
        String jsonData = Tools.GLOBAL_GSON.toJson(sMapStore);
        Tools.write(STORE_FILE, jsonData);
    }

    public static synchronized GamepadMap getGameMap() {
        loadIfNecessary();
        return sMapStore.mInGameMap;
    }

    public static synchronized GamepadMap getMenuMap() {
        loadIfNecessary();
        return sMapStore.mInMenuMap;
    }
}
