package git.artdeell.voidlauncher.errors;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Bounded crash-report text access; never sends an exception graph through Binder. */
public final class VoidCrashReportText {
    public static final int MAX_REPORT_CHARS = 256 * 1024;
    private static final int MAX_SUMMARY_CHARS = 1024;

    private VoidCrashReportText() {
    }

    public static String limitSummary(String message) {
        if (message == null || message.trim().isEmpty()) return "Unknown launcher error.";
        if (message.length() <= MAX_SUMMARY_CHARS) return message;
        return message.substring(0, MAX_SUMMARY_CHARS - 1) + "…";
    }

    public static String summarize(Throwable throwable) {
        if (throwable == null) return "Unknown launcher error.";
        String prefix = throwable.getClass().getName();
        String message;
        try {
            message = throwable.getMessage();
        } catch (Throwable ignored) {
            message = null;
        }
        if (message == null || message.trim().isEmpty()) {
            if (prefix.length() <= MAX_SUMMARY_CHARS) return prefix;
            return prefix.substring(0, MAX_SUMMARY_CHARS - 1) + "…";
        }
        String separator = ": ";
        int available = MAX_SUMMARY_CHARS - prefix.length() - separator.length();
        if (available >= 0 && message.length() <= available) return prefix + separator + message;
        int messageChars = MAX_SUMMARY_CHARS - prefix.length() - separator.length() - 1;
        if (messageChars < 0) {
            return prefix.substring(0, MAX_SUMMARY_CHARS - 1) + "…";
        }
        return prefix + separator + message.substring(0, Math.min(message.length(), messageChars)) + "…";
    }

    public static String read(File file, String fallback) {
        if (file == null) return safeFallback(fallback);
        try {
            if (!file.isFile() || !file.canRead()) return safeFallback(fallback);
        } catch (SecurityException exception) {
            return safeFallback(fallback);
        }
        StringBuilder result = new StringBuilder();
        char[] buffer = new char[4096];
        try (InputStreamReader reader = new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8)) {
            int count;
            while (result.length() < MAX_REPORT_CHARS
                    && (count = reader.read(buffer, 0,
                    Math.min(buffer.length, MAX_REPORT_CHARS - result.length()))) != -1) {
                result.append(buffer, 0, count);
            }
            if (result.length() == MAX_REPORT_CHARS && reader.read() != -1) {
                result.append("\n[Crash report truncated]");
            }
            return result.length() == 0 ? safeFallback(fallback) : result.toString();
        } catch (IOException | SecurityException exception) {
            return safeFallback(fallback);
        }
    }

    private static String safeFallback(String fallback) {
        if (fallback == null || fallback.trim().isEmpty()) return "Crash report is unavailable.";
        if (fallback.length() <= MAX_SUMMARY_CHARS) return fallback;
        return fallback.substring(0, MAX_SUMMARY_CHARS - 1) + "…";
    }
}
