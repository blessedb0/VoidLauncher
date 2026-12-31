package git.artdeell.mojo;

import androidx.annotation.Keep;

import java.io.IOException;

import git.artdeell.voidlauncher.diagnostics.VoidLogger;

/**
 * Compatibility facade for older launcher code.
 * All logging is implemented by the VOID-owned native logger.
 */
@Keep
@Deprecated
public final class Logger {
    private Logger() {
    }

    @Keep
    public interface eventLogListener {
        void onEventLogged(String text);
    }

    public static void appendToLog(String text) {
        VoidLogger.append(text);
    }

    public static void begin(String logFilePath) {
        try {
            VoidLogger.begin(logFilePath);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to initialize VOID logging", exception);
        }
    }

    public static void setLogListener(eventLogListener listener) {
        VoidLogger.setListener(listener == null ? null : listener::onEventLogged);
    }
}
