package git.artdeell.voidlauncher.controls.gamepad;

import com.google.gson.Gson;

import git.artdeell.mojo.input.gamepad.GamepadMap;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class VoidGamepadMapRepositoryTest {
    @Rule public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void lazilyProvidesCompleteDefaults() throws Exception {
        VoidGamepadMapRepository repository = new VoidGamepadMapRepository(
                new File(temporaryFolder.getRoot(), "gamepad_map.json"), new Gson());
        assertTrue(repository.getGameMap().isUsable());
        assertTrue(repository.getMenuMap().isUsable());
    }

    @Test
    public void savesAndReloadsTheExistingJsonFieldSchema() throws Exception {
        File file = new File(temporaryFolder.getRoot(), "gamepad_map.json");
        VoidGamepadMapRepository repository = new VoidGamepadMapRepository(file, new Gson());
        GamepadMap game = repository.getGameMap();
        game.BUTTON_A.keycodes[0] = 123;
        repository.save();

        String json = new String(java.nio.file.Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        assertTrue(json.contains("\"mInGameMap\""));
        assertTrue(json.contains("\"mInMenuMap\""));

        VoidGamepadMapRepository restored = new VoidGamepadMapRepository(file, new Gson());
        restored.load();
        assertEquals(123, restored.getGameMap().BUTTON_A.keycodes[0]);
        assertTrue(restored.getMenuMap().isUsable());
    }


    @Test
    public void refusesToPersistAnIncompleteMapping() throws Exception {
        File file = new File(temporaryFolder.getRoot(), "gamepad_map.json");
        VoidGamepadMapRepository repository = new VoidGamepadMapRepository(file, new Gson());
        repository.getGameMap().BUTTON_A.keycodes = null;

        try {
            repository.save();
            fail("Expected incomplete gamepad mapping to be rejected");
        } catch (IOException expected) {
            assertFalse(file.exists());
        }
    }

    @Test
    public void refusesToReplaceDirectoryWithGamepadMapFile() throws Exception {
        File directory = new File(temporaryFolder.getRoot(), "gamepad_map.json");
        assertTrue(directory.mkdir());
        VoidGamepadMapRepository repository = new VoidGamepadMapRepository(directory, new Gson());

        try {
            repository.save();
            fail("Expected directory destination to be rejected");
        } catch (IOException expected) {
            assertTrue(directory.isDirectory());
        }
    }

    @Test
    public void malformedPersistenceFallsBackToDefaults() throws Exception {
        File file = new File(temporaryFolder.getRoot(), "gamepad_map.json");
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write("{not-json".getBytes(StandardCharsets.UTF_8));
        }
        VoidGamepadMapRepository repository = new VoidGamepadMapRepository(file, new Gson());
        repository.load();
        assertTrue(repository.getGameMap().isUsable());
        assertTrue(repository.getMenuMap().isUsable());
    }

    @Test
    public void oversizedPersistenceFallsBackToDefaults() throws Exception {
        File file = new File(temporaryFolder.getRoot(), "gamepad_map.json");
        try (FileOutputStream output = new FileOutputStream(file)) {
            byte[] block = new byte[8192];
            for (int i = 0; i < 40; i++) output.write(block);
        }
        VoidGamepadMapRepository repository = new VoidGamepadMapRepository(file, new Gson());
        repository.load();
        assertTrue(repository.getGameMap().isUsable());
        assertTrue(repository.getMenuMap().isUsable());
    }
}
