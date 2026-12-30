package git.artdeell.voidlauncher.runtime;

import java.util.ArrayList;

/** VOID-owned parser for user-supplied JVM arguments. */
public final class VoidJavaArgumentParser {
    private static final String[] SEPARATORS = {
            "-XX:-", "-XX:+", "-XX:", "--", "-D", "-X", "-javaagent:", "-verbose"
    };

    private VoidJavaArgumentParser() {
    }

    public static ArrayList<String> parse(String arguments) {
        ArrayList<String> parsedArguments = new ArrayList<>();
        if (arguments == null || arguments.trim().isEmpty()) return parsedArguments;
        arguments = arguments.trim().replace(" ", "");

        for (String prefix : SEPARATORS) {
            while (true) {
                int start = arguments.indexOf(prefix);
                if (start == -1) break;

                int end = -1;
                for (String separator : SEPARATORS) {
                    int candidate = arguments.indexOf(separator, start + prefix.length());
                    if (candidate == -1) continue;
                    if (end == -1 || candidate < end) end = candidate;
                }
                if (end == -1) end = arguments.length();

                String parsed = arguments.substring(start, end);
                arguments = arguments.substring(0, start) + arguments.substring(end);

                if (parsed.indexOf('=') == parsed.lastIndexOf('=')) {
                    int size = parsedArguments.size();
                    if (size > 0) {
                        String previous = parsedArguments.get(size - 1);
                        if (previous.endsWith(",") || parsed.contains(",")) {
                            parsedArguments.set(size - 1, previous + parsed);
                            continue;
                        }
                    }
                    parsedArguments.add(parsed);
                } else if (parsed.startsWith("--") && parsed.indexOf('=') != -1) {
                    parsedArguments.add(parsed);
                }
            }
        }
        return parsedArguments;
    }
}
