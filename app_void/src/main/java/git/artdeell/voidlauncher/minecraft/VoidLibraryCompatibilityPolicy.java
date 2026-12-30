package git.artdeell.voidlauncher.minecraft;

import android.util.Log;

import git.artdeell.mojo.utils.maven.MavenName;
import git.artdeell.mojo.value.DependentLibrary;
import git.artdeell.mojo.value.LibraryArtifact;

/** VOID-owned compatibility overrides for problematic Minecraft library versions. */
public final class VoidLibraryCompatibilityPolicy {
    private VoidLibraryCompatibilityPolicy() {
    }

    public static void preprocess(DependentLibrary library) {
        if (library == null || library.name == null || library.name.version == null) return;
        MavenName originalName = library.name;
        String[] version = originalName.version.split("\\.");
        if (version.length < 2) return;

        if ("jna".equals(originalName.module)
                && "net.java.dev.jna".equals(originalName.provider)) {
            if (Integer.parseInt(version[0]) >= 5 && Integer.parseInt(version[1]) >= 13) return;
            Log.d("VOID", "Replacing incompatible library " + originalName + " with JNA 5.13.0");
            ensureArtifact(library);
            library.name = new MavenName(originalName.provider, originalName.module, "5.13.0");
            library.downloads.artifact.path = "net/java/dev/jna/jna/5.13.0/jna-5.13.0.jar";
            library.downloads.artifact.sha1 = "1200e7ebeedbe0d10062093f32925a912020e747";
            library.downloads.artifact.url = VoidRepositories.MAVEN_CENTRAL
                    + "net/java/dev/jna/jna/5.13.0/jna-5.13.0.jar";
            library.downloads.artifact.size = 1879325;
            library.replaced = true;
        } else if ("oshi-core".equals(originalName.module)
                && "com.github.oshi".equals(originalName.provider)) {
            if (Integer.parseInt(version[0]) != 6 || Integer.parseInt(version[1]) != 2) return;
            Log.d("VOID", "Replacing incompatible library " + originalName + " with OSHI 6.3.0");
            ensureArtifact(library);
            library.name = new MavenName(originalName.provider, originalName.module, "6.3.0");
            library.downloads.artifact.path = "com/github/oshi/oshi-core/6.3.0/oshi-core-6.3.0.jar";
            library.downloads.artifact.sha1 = "9e98cf55be371cafdb9c70c35d04ec2a8c2b42ac";
            library.downloads.artifact.url = VoidRepositories.MAVEN_CENTRAL
                    + "com/github/oshi/oshi-core/6.3.0/oshi-core-6.3.0.jar";
            library.downloads.artifact.size = 957945;
            library.replaced = true;
        }
    }

    private static void ensureArtifact(DependentLibrary library) {
        if (library.downloads == null || library.downloads.artifact == null) {
            library.downloads = new DependentLibrary.LibraryDownloads(new LibraryArtifact());
        }
    }
}
