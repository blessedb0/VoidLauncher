package git.artdeell.voidlauncher.util;

/** VOID-owned string helpers shared by launcher UI and runtime configuration. */
public final class VoidText {
    private VoidText() {
    }

    public static String extractUntilCharacter(String input, String marker, char terminator) {
        int markerStart = input.indexOf(marker);
        if (markerStart == -1) return null;
        markerStart += marker.length();
        int terminatorIndex = input.indexOf(terminator, markerStart);
        if (terminatorIndex == -1) return null;
        return input.substring(markerStart, terminatorIndex);
    }

    public static boolean isValidString(String value) {
        return value != null && !value.isEmpty();
    }

    public static String validOrNullString(String value) {
        return isValidString(value) ? value : null;
    }
}
