package git.artdeell.voidlauncher.memory;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Reads Linux process memory mappings without depending on inherited launcher utilities. */
public class VoidProcessMapsParser {
    private final Callback callback;

    public VoidProcessMapsParser(Callback callback) {
        if (callback == null) throw new IllegalArgumentException("callback == null");
        this.callback = callback;
    }

    public void run() throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream("/proc/self/maps"), StandardCharsets.US_ASCII))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!processLine(line, callback)) break;
            }
        }
    }

    static boolean processLine(String line, Callback callback) {
        if (line == null || callback == null) return true;
        int separator = line.indexOf(' ');
        if (separator <= 0) return true;
        int rangeSeparator = line.indexOf('-', 0);
        if (rangeSeparator <= 0 || rangeSeparator >= separator - 1) return true;
        try {
            long begin = Long.parseLong(line.substring(0, rangeSeparator), 16);
            long end = Long.parseLong(line.substring(rangeSeparator + 1, separator), 16);
            if (begin < 0 || end < begin) return true;
            return callback.process(begin, end, line);
        } catch (NumberFormatException ignored) {
            // /proc entries can change while being read; ignore malformed ranges.
            return true;
        }
    }

    public interface Callback {
        boolean process(long startAddress, long endAddress, String wholeLine);
    }
}
