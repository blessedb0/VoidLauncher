package git.artdeell.voidlauncher.storage;

import org.junit.Test;

import java.io.File;

import static org.junit.Assert.assertEquals;

public class VoidRuntimePathsTest {
    @Test
    public void resolvesAllLegacyGamePathsFromOneVoidOwnedLayout() {
        File gameHome = new File("/tmp/void-game-root");
        VoidRuntimePaths.GameLayout layout = VoidRuntimePaths.resolveGameLayout(gameHome);
        File gameDirectory = new File(gameHome, ".minecraft");

        assertEquals(gameHome, layout.gameHome);
        assertEquals(gameDirectory, layout.gameDirectory);
        assertEquals(new File(gameDirectory, "versions"), layout.versionsDirectory);
        assertEquals(new File(gameDirectory, "libraries"), layout.librariesDirectory);
        assertEquals(new File(gameDirectory, "crash-reports"), layout.crashReportsDirectory);
        assertEquals(new File(gameDirectory, "assets"), layout.assetsDirectory);
        assertEquals(new File(gameDirectory, "resources"), layout.obsoleteResourcesDirectory);
        assertEquals(new File(gameHome, "controlmap"), layout.controlMapsDirectory);
        assertEquals(new File(gameHome, "controlmap/default.json"), layout.defaultControlLayout);
    }
}
