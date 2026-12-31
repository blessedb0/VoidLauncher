package git.artdeell.voidlauncher.diagnostics;

import androidx.annotation.Keep;


/** VOID-owned process logger; independent from the legacy Mojo JNI logger. */
@Keep
public final class VoidLogger {
    private VoidLogger() {
    }

    @Keep
    public interface EventLogListener {
        void onEventLogged(String text);
    }

    static {
        System.loadLibrary("voidruntime");
    }

    public static native void append(String message);

    public static native void begin(String logFilePath);

    public static native void setListener(EventLogListener listener);

    /** Compatibility adapter for listeners still declared by the legacy logger API. */
    @Deprecated
    public static void setListener(git.artdeell.mojo.Logger.eventLogListener listener) {
        setListener(listener == null ? (EventLogListener) null : listener::onEventLogged);
    }
}
