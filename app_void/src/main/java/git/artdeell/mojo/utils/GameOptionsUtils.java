package git.artdeell.mojo.utils;

import git.artdeell.voidlauncher.minecraft.options.VoidGameOptions;

/** @deprecated Use the VOID-owned option parsing helpers. */
@Deprecated
public final class GameOptionsUtils {
    private GameOptionsUtils() {
    }

    public static int parseIntDefault(String value, int defaultValue) {
        return VoidGameOptions.parseIntDefault(value, defaultValue);
    }

    /**
     * Compatibility no-op. VOID never rewrites a player's Minecraft graphics preferences
     * during launch; the game reads the options file exactly as the player configured it.
     */
    @Deprecated
    public static void fixOptions(boolean isLtw) {
        // Intentionally empty.
    }
}
