package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidCacioArgumentsTest {
    @Test
    public void buildsJavaEightBootClasspathFromBundledJars() throws Exception {
        File home = temporaryDirectory("void-cacio8");
        File directory = new File(home, "caciocavallo");
        assertTrue(directory.mkdir());
        File jar = new File(directory, "cacio-core.jar");
        assertTrue(jar.createNewFile());
        List<String> arguments = new ArrayList<>();

        boolean hasAgent = VoidCacioArguments.append(arguments, true, home, 1280, 720);

        assertFalse(hasAgent);
        assertTrue(arguments.contains("-Dcacio.managed.screensize=1280x720"));
        assertTrue(arguments.contains("-Dawt.toolkit=net.java.openjdk.cacio.ctc.CTCToolkit"));
        assertTrue(arguments.contains("-Xbootclasspath/p:" + jar.getAbsolutePath()));
    }

    @Test
    public void buildsJavaAgentAndModuleAccessArgumentsForNewerRuntimes() throws Exception {
        File home = temporaryDirectory("void-cacio17");
        File directory = new File(home, "caciocavallo17");
        assertTrue(directory.mkdir());
        File jar = new File(directory, "cacio-agent.jar");
        assertTrue(jar.createNewFile());
        List<String> arguments = new ArrayList<>();

        boolean hasAgent = VoidCacioArguments.append(arguments, false, home, 1920, 1080);

        assertTrue(hasAgent);
        assertTrue(arguments.contains("-javaagent:" + jar.getAbsolutePath()));
        assertTrue(arguments.contains("--add-exports=java.desktop/java.awt=ALL-UNNAMED"));
        assertTrue(arguments.contains("--add-opens=java.desktop/sun.font=ALL-UNNAMED"));
    }

    @Test
    public void reportsMissingNewerRuntimeAgentWithoutInventingOne() throws Exception {
        File home = temporaryDirectory("void-cacio-empty");
        List<String> arguments = new ArrayList<>();

        assertFalse(VoidCacioArguments.append(arguments, false, home, 800, 600));
        assertFalse(arguments.toString().contains("-javaagent:"));
    }

    private static File temporaryDirectory(String prefix) throws IOException {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new IOException("Unable to create temporary directory");
        }
        return directory;
    }
}
