package git.artdeell.voidlauncher.util;

import java.io.PrintWriter;
import java.io.StringWriter;

/** VOID-owned exception formatting utilities. */
public final class VoidErrorFormatter {
    private VoidErrorFormatter() {
    }

    public static String stackTraceToString(Throwable throwable) {
        if (throwable == null) return "null";
        StringWriter output = new StringWriter();
        try (PrintWriter writer = new PrintWriter(output)) {
            throwable.printStackTrace(writer);
        }
        return output.toString();
    }
}
