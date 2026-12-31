package git.artdeell.voidlauncher.minecraft.options;

/** VOID-owned, side-effect-free parsing helpers for Minecraft option values. */
public final class VoidGameOptions {
    private VoidGameOptions() {
    }

    public static int parseIntDefault(String value, int defaultValue) {
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }
}
