package git.artdeell.voidlauncher.util;

import java.io.PrintWriter;
import java.io.Writer;

/** VOID-owned exception formatting utilities. */
public final class VoidErrorFormatter {
    private static final String TRUNCATION_MARKER = "\n[Error report truncated]";

    private VoidErrorFormatter() {
    }

    public static String stackTraceToString(Throwable throwable) {
        if (throwable == null) return "null";
        BoundedWriter output = new BoundedWriter(Integer.MAX_VALUE);
        try (PrintWriter writer = new PrintWriter(output)) {
            throwable.printStackTrace(writer);
        }
        return output.toString();
    }

    /** Formats without ever retaining more than maxChars plus the truncation marker. */
    public static String stackTraceToString(Throwable throwable, int maxChars) {
        if (throwable == null) return "null";
        BoundedWriter output = new BoundedWriter(Math.max(1, maxChars));
        try (PrintWriter writer = new PrintWriter(output)) {
            throwable.printStackTrace(writer);
        }
        return output.toString();
    }

    private static final class BoundedWriter extends Writer {
        private final StringBuilder buffer;
        private final int maxChars;
        private boolean truncated;

        BoundedWriter(int maxChars) {
            this.maxChars = maxChars;
            this.buffer = new StringBuilder(Math.min(maxChars, 8192));
        }

        @Override
        public void write(char[] chars, int offset, int length) {
            int available = maxChars - buffer.length();
            int count = Math.min(Math.max(available, 0), length);
            if (count > 0) buffer.append(chars, offset, count);
            if (count < length) truncated = true;
        }

        @Override
        public void write(String value, int offset, int length) {
            int available = maxChars - buffer.length();
            int count = Math.min(Math.max(available, 0), length);
            if (count > 0) buffer.append(value, offset, count);
            if (count < length) truncated = true;
        }

        @Override
        public void write(int value) {
            if (buffer.length() < maxChars) buffer.append((char) value);
            else truncated = true;
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }

        @Override
        public String toString() {
            return truncated ? buffer.append(TRUNCATION_MARKER).toString() : buffer.toString();
        }
    }
}
