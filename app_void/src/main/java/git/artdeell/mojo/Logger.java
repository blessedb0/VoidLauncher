package git.artdeell.mojo;

import androidx.annotation.Keep;

import git.artdeell.voidlauncher.diagnostics.VoidLogger;

import java.io.IOException;
import java.io.UncheckedIOException;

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
        try {
            VoidLogger.begin(logFilePath);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to initialize VOID logger", e);
        }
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
