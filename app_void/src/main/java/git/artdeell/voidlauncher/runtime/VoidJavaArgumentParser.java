package git.artdeell.voidlauncher.runtime;

import java.util.ArrayList;

/** VOID-owned tokenizer for user-supplied JVM arguments. */
public final class VoidJavaArgumentParser {
    private static final String[] OPTION_PREFIXES = {
            "-javaagent:", "-XX:-", "-XX:+", "-XX:", "--", "-D", "-X", "-verbose"
    };

    private VoidJavaArgumentParser() {
    }

    public static ArrayList<String> parse(String arguments) {
        ArrayList<String> parsedArguments = new ArrayList<>();
        if (arguments == null || arguments.trim().isEmpty()) return parsedArguments;

        StringBuilder current = new StringBuilder();
        char quote = 0;
        boolean escaped = false;

        for (int i = 0; i < arguments.length(); i++) {
            char character = arguments.charAt(i);

            if (escaped) {
                current.append(character);
                escaped = false;
                continue;
            }
            if (character == '\\') {
                current.append(character);
                escaped = true;
                continue;
            }
            if (quote != 0) {
                current.append(character);
                if (character == quote) quote = 0;
                continue;
            }
            if (character == '"' || character == 39) {
                quote = character;
                current.append(character);
                continue;
            }
            if (Character.isWhitespace(character)) {
                appendArgument(parsedArguments, current);
                continue;
            }
            if (current.length() > 0 && beginsNewOption(arguments, i)) {
                appendArgument(parsedArguments, current);
            }
            current.append(character);
        }

        appendArgument(parsedArguments, current);
        return parsedArguments;
    }

    private static boolean beginsNewOption(String input, int index) {
        char previous = input.charAt(index - 1);
        if (previous == '/' || previous == '\\' || previous == ':'
                || previous == '=' || previous == '?' || previous == '&') {
            return false;
        }
        for (String prefix : OPTION_PREFIXES) {
            if (input.startsWith(prefix, index)) return true;
        }
        return false;
    }

    private static void appendArgument(ArrayList<String> destination, StringBuilder current) {
        if (current.length() == 0) return;
        destination.add(current.toString());
        current.setLength(0);
    }
}
