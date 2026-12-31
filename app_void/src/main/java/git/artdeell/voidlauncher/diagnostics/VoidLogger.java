package git.artdeell.voidlauncher.diagnostics;

import androidx.annotation.Keep;

import java.io.IOException;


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

    public static native void begin(String logFilePath) throws IOException;

    public static native void setListener(EventLogListener listener);

}
