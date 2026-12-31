package git.artdeell.voidlauncher.runtime;

import java.util.List;
import java.util.ListIterator;

/** Normalizes and filters JVM arguments for the Android-hosted Java runtime. */
public final class VoidJavaArgumentPreprocessor {
    private VoidJavaArgumentPreprocessor() {
    }

    public static void addX86SignalWorkaround(List<String> arguments, int sdkInt, boolean isX86) {
        if (arguments == null) throw new IllegalArgumentException("arguments == null");
        if (sdkInt == 23 && isX86) arguments.add("-Xrs");
    }

    public static boolean preprocess(List<String> arguments) {
        if (arguments == null) throw new IllegalArgumentException("arguments == null");
        ListIterator<String> iterator = arguments.listIterator();
        boolean hasJavaAgent = false;

        while (iterator.hasNext()) {
            String argument = iterator.next();
            switch (argument) {
                case "-p":
                    argument = "--module-path";
                case "--add-reads":
                case "--add-exports":
                case "--add-opens":
                case "--add-modules":
                case "--limit-modules":
                case "--module-path":
                case "--patch-module":
                case "--upgrade-module-path":
                    iterator.remove();
                    if (!iterator.hasNext()) break;
                    String value = iterator.next();
                    if (value.startsWith("-")) {
                        // The next token is another option, not this option's value.
                        // Rewind so the next iteration can process that switch.
                        iterator.previous();
                        break;
                    }
                    iterator.remove();
                    iterator.add(argument + "=" + value);
                    break;
                case "-d32":
                case "-d64":
                case "-Xint":
                case "-XX:+UseTransparentHugePages":
                case "-XX:+UseLargePagesInMetaspace":
                case "-XX:+UseLargePages":
                    iterator.remove();
                    break;
                case "-cp":
                    iterator.remove();
                    if (iterator.hasNext()) {
                        String classpathValue = iterator.next();
                        if (classpathValue.startsWith("-")) {
                            // Preserve and process the next option instead of consuming it as a path.
                            iterator.previous();
                        } else {
                            iterator.remove();
                        }
                    }
                    break;
                default:
                    if (argument.startsWith("-Xms") || argument.startsWith("-Xmx")
                            || argument.startsWith("-XX:ActiveProcessorCount")) {
                        iterator.remove();
                    }
                    if (!hasJavaAgent && argument.startsWith("-javaagent:")) {
                        hasJavaAgent = true;
                    }
            }
        }
        return hasJavaAgent;
    }
}
