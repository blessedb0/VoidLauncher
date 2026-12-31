package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class VoidJavaArgumentBuilderTest {
    @Test
    public void addsDefaultsAndPreservesUserOverrides() throws Exception {
        File root = temporaryDirectory("void-jvm-args");
        File cache = new File(root, "cache");
        File nativeLibraries = new File(root, "lib");
        File gameHome = new File(root, "game");
        File gameDirectory = new File(gameHome, ".minecraft");
        File accountDirectory = new File(root, "accounts");
        File resolver = new File(root, "resolv.conf");
        List<String> userArguments = new ArrayList<>(Arrays.asList(
                "-Duser.language=fr", "-Dcustom.flag=enabled"));

        List<String> result = VoidJavaArgumentBuilder.build(
                new File(root, "runtime").getAbsolutePath(),
                userArguments,
                4096,
                cache,
                nativeLibraries,
                gameHome,
                gameDirectory,
                accountDirectory,
                "15",
                "America/Sao_Paulo",
                resolver
        );

        assertSame(userArguments, result);
        assertEquals("-Xmx4096M", result.get(0));
        assertEquals("-Xms4096M", result.get(1));
        assertTrue(result.contains("-Duser.language=fr"));
        assertFalse(result.contains("-Duser.language=en"));
        assertTrue(result.contains("-Dcustom.flag=enabled"));
        assertTrue(result.contains("-Djava.home=" + new File(root, "runtime").getAbsolutePath()));
        assertTrue(result.contains("-Dmojo.path.game=" + gameDirectory.getAbsolutePath()));
        assertTrue(result.contains("-Dmojo.path.account=" + accountDirectory.getAbsolutePath()));
        assertTrue(result.contains("-Dorg.lwjgl.sdl.libname="
                + new File(nativeLibraries, "libSDL3.so").getAbsolutePath()));
        assertTrue(result.contains("-Dext.net.resolvPath=" + resolver.getAbsolutePath()));
    }

    @Test
    public void onlyExactJvmPropertyKeysOverrideDefaults() throws Exception {
        File root = temporaryDirectory("void-jvm-property-prefix");
        List<String> userArguments = new ArrayList<>(Arrays.asList(
                "-Djava.home.extra=/custom",
                "-Duser.languageX=fr",
                "-Duser.country=CA"));

        List<String> result = VoidJavaArgumentBuilder.build(
                "/runtime", userArguments, 2048,
                new File(root, "cache"), new File(root, "native"),
                new File(root, "home"), new File(root, "game"),
                new File(root, "accounts"), "15", "UTC", new File(root, "resolv.conf"));

        assertTrue(result.contains("-Djava.home=/runtime"));
        assertTrue(result.contains("-Djava.home.extra=/custom"));
        assertTrue(result.contains("-Duser.language=en"));
        assertTrue(result.contains("-Duser.languageX=fr"));
        assertTrue(result.contains("-Duser.country=CA"));
        assertFalse(result.contains("-Duser.country=US"));
    }

    @Test
    public void addsAllDefaultPropertiesWhenNoUserOverridesExist() throws Exception {
        File root = temporaryDirectory("void-jvm-defaults");
        List<String> result = VoidJavaArgumentBuilder.build(
                "/runtime", new ArrayList<>(), 2048,
                new File(root, "cache"), new File(root, "native"),
                new File(root, "home"), new File(root, "game"),
                new File(root, "accounts"), "15", "UTC", new File(root, "resolv.conf"));

        assertTrue(result.contains("-Duser.language=en"));
        assertTrue(result.contains("-Duser.country=US"));
        assertTrue(result.contains("-Dlog4j2.formatMsgNoLookups=true"));
        assertTrue(result.contains("-Dfml.earlyprogresswindow=false"));
        assertTrue(result.contains("-Djdk.lang.Process.launchMechanism=FORK"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNullUserArgumentList() throws Exception {
        File root = temporaryDirectory("void-jvm-null");
        VoidJavaArgumentBuilder.build(
                "/runtime", null, 2048,
                new File(root, "cache"), new File(root, "native"),
                new File(root, "home"), new File(root, "game"),
                new File(root, "accounts"), "15", "UTC", new File(root, "resolv.conf"));
    }

    private static File temporaryDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary directory");
        }
        return directory;
    }
}
