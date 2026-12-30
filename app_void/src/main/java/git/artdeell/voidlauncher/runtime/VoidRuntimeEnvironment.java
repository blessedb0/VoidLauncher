package git.artdeell.voidlauncher.runtime;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Builds the process environment required by an Android-hosted JVM. */
public final class VoidRuntimeEnvironment {
    private VoidRuntimeEnvironment() {
    }

    public static String buildLibraryPath(File vmPath, File nativeLibraryDirectory,
                                          List<String> additionalDirectories) {
        Objects.requireNonNull(vmPath, "vmPath");
        Objects.requireNonNull(nativeLibraryDirectory, "nativeLibraryDirectory");
        File vmDirectory = Objects.requireNonNull(vmPath.getParentFile(), "vmDirectory");
        File librariesDirectory = Objects.requireNonNull(vmDirectory.getParentFile(), "librariesDirectory");

        StringBuilder path = new StringBuilder()
                .append(librariesDirectory.getAbsolutePath()).append(':')
                .append(nativeLibraryDirectory.getAbsolutePath()).append(':')
                .append(vmDirectory.getAbsolutePath()).append(':')
                .append(new File(librariesDirectory, "jli").getAbsolutePath());
        if (additionalDirectories != null) {
            for (String directory : additionalDirectories) {
                if (directory != null && !directory.isEmpty()) path.append(':').append(directory);
            }
        }
        return path.toString();
    }

    public static Map<String, String> buildImmutableEnvironment(File javaHome,
                                                                 File userHome,
                                                                 File temporaryDirectory) {
        Objects.requireNonNull(javaHome, "javaHome");
        Objects.requireNonNull(userHome, "userHome");
        Objects.requireNonNull(temporaryDirectory, "temporaryDirectory");
        LinkedHashMap<String, String> environment = new LinkedHashMap<>();
        environment.put("JAVA_HOME", javaHome.getAbsolutePath());
        environment.put("HOME", userHome.getAbsolutePath());
        environment.put("TMPDIR", temporaryDirectory.getAbsolutePath());
        return environment;
    }
}
