package git.artdeell.voidlauncher.diagnostics;

import androidx.annotation.Keep;

import git.artdeell.mojo.Logger;

/** VOID-facing log API; JNI storage remains behind the legacy native bridge during migration. */
public final class VoidLogger {
    private VoidLogger() {
    }

    public static void append(String message) {
        Logger.appendToLog(message);
    }

    public static void begin(String logFilePath) {
        Logger.begin(logFilePath);
    }

    public static void setListener(Logger.eventLogListener listener) {
        Logger.setLogListener(listener);
    }
}
