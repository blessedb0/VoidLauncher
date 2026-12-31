package git.artdeell.mojo;

import androidx.annotation.Keep;

import git.artdeell.voidlauncher.diagnostics.VoidLogger;

/**
 * Source-compatible adapter for callers that still use the historical logger API.
 * Log storage, stdout/stderr capture and listener dispatch are implemented by VOID.
 */
@Keep
@Deprecated
public class Logger {
    public static void appendToLog(String text) {
        VoidLogger.append(text);
    }

    public static void begin(String logFilePath) {
        VoidLogger.begin(logFilePath);
    }

    @Keep
    public interface eventLogListener {
        void onEventLogged(String text);
    }

    public static void setLogListener(eventLogListener listener) {
        VoidLogger.setListener(
                listener == null ? null : listener::onEventLogged);
    }
}
