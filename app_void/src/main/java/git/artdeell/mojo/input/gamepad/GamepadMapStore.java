package git.artdeell.mojo.input.gamepad;

import git.artdeell.mojo.Tools;
import git.artdeell.voidlauncher.controls.gamepad.VoidGamepadMapRepository;

import java.io.File;
import java.io.IOException;

/**
 * Source-compatible adapter for existing gamepad consumers.
 * Persistence and validation are owned by VoidGamepadMapRepository.
 */
public final class GamepadMapStore {
    private static final VoidGamepadMapRepository REPOSITORY =
            new VoidGamepadMapRepository(
                    new File(Tools.DIR_DATA, "gamepad_map.json"),
                    Tools.GLOBAL_GSON);

    private GamepadMapStore() { }

    public static void load() {
        REPOSITORY.load();
    }

    public static void save() throws IOException {
        REPOSITORY.save();
    }

    public static GamepadMap getGameMap() {
        return REPOSITORY.getGameMap();
    }

    public static GamepadMap getMenuMap() {
        return REPOSITORY.getMenuMap();
    }
}
