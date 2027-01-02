package git.artdeell.voidlauncher.runtime;

import java.util.List;

/** Pure validation rules for the embedded Minecraft JVM entry contract. */
final class VoidJvmLaunchContract {
    static final class Failure {
        final int loadStage;
        final String message;

        Failure(int loadStage, String message) {
            this.loadStage = loadStage;
            this.message = message;
        }
    }

    private VoidJvmLaunchContract() { }

    static Failure validate(String runtimeName, List<String> classpathEntries,
                            String mainClass) {
        if (runtimeName == null || runtimeName.trim().isEmpty()) {
            return new Failure(0, "No Java runtime was selected for Minecraft");
        }
        if (classpathEntries == null || classpathEntries.isEmpty()) {
            return new Failure(5, "Minecraft classpath is empty; required game libraries were not resolved");
        }
        for (int i = 0; i < classpathEntries.size(); i++) {
            String entry = classpathEntries.get(i);
            if (entry == null || entry.trim().isEmpty()) {
                return new Failure(5, "Minecraft classpath contains an empty archive entry at index " + i);
            }
        }
        if (mainClass == null || mainClass.trim().isEmpty()) {
            return new Failure(6, "Minecraft version metadata does not define a main class");
        }
        return null;
    }
}
