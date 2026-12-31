package git.artdeell.voidlauncher.controls.ui;

import java.text.Normalizer;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Filename policy for imported control layouts. */
public final class VoidControlFileNamePolicy {
    private static final int MAX_LENGTH = 64;
    private static final int MAX_UTF8_BYTES = 200;

    private VoidControlFileNamePolicy() { }

    /**
     * Produces a safe display/storage name from an external document name.
     * Path separators and control characters are never retained.
     */
    public static String sanitize(String input) {
        if (input == null) return "";
        String value = Normalizer.normalize(input, Normalizer.Form.NFKC).trim();
        if (value.toLowerCase(Locale.ROOT).endsWith(".json")) {
            value = value.substring(0, value.length() - 5);
        }

        StringBuilder safe = new StringBuilder();
        boolean previousReplacement = false;
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (Character.isLetterOrDigit(codePoint) || codePoint == ' '
                    || codePoint == '_' || codePoint == '-' || codePoint == '.') {
                safe.appendCodePoint(codePoint);
                previousReplacement = false;
            } else if (!previousReplacement) {
                safe.append('_');
                previousReplacement = true;
            }
        }

        String result = safe.toString().trim();
        while (result.startsWith(".")) result = result.substring(1);
        while (result.endsWith(".") || result.endsWith(" ")) {
            result = result.substring(0, result.length() - 1);
        }
        while (result.contains("..")) result = result.replace("..", ".");
        while (result.codePointCount(0, result.length()) > MAX_LENGTH
                || result.getBytes(StandardCharsets.UTF_8).length > MAX_UTF8_BYTES) {
            int end = result.offsetByCodePoints(0, result.codePointCount(0, result.length()) - 1);
            result = result.substring(0, end).trim();
        }
        while (result.endsWith(".") || result.endsWith(" ")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    /** Returns true only when the supplied value is already a safe canonical filename stem. */
    public static boolean isValid(String value) {
        if (value == null || value.isEmpty() || value.codePointCount(0, value.length()) > MAX_LENGTH
                || value.getBytes(StandardCharsets.UTF_8).length > MAX_UTF8_BYTES
                || value.startsWith(".") || value.endsWith(".") || value.endsWith(" ")
                || value.contains("..") || value.toLowerCase(Locale.ROOT).endsWith(".json")) return false;
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (!(Character.isLetterOrDigit(codePoint) || codePoint == ' '
                    || codePoint == '_' || codePoint == '-' || codePoint == '.')) {
                return false;
            }
        }
        return true;
    }
}
