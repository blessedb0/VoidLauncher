package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidJavaArgumentPreprocessorTest {
    @Test
    public void normalizesModuleOptionsAndRemovesUnsupportedArguments() {
        List<String> arguments = new ArrayList<>(Arrays.asList(
                "-p", "mods",
                "--add-opens", "java.base/java.util=ALL-UNNAMED",
                "-javaagent:/tmp/agent.jar",
                "-Xmx4G", "-Xms1G",
                "-cp", "libraries/*",
                "-d64", "-Xint"
        ));

        assertTrue(VoidJavaArgumentPreprocessor.preprocess(arguments));

        assertTrue(arguments.contains("--module-path=mods"));
        assertTrue(arguments.contains("--add-opens=java.base/java.util=ALL-UNNAMED"));
        assertTrue(arguments.contains("-javaagent:/tmp/agent.jar"));
        assertFalse(arguments.contains("-p"));
        assertFalse(arguments.contains("mods"));
        assertFalse(arguments.contains("-cp"));
        assertFalse(arguments.contains("libraries/*"));
        assertFalse(arguments.contains("-d64"));
        assertFalse(arguments.contains("-Xint"));
        assertFalse(arguments.contains("-Xmx4G"));
        assertFalse(arguments.contains("-Xms1G"));
    }

    @Test
    public void reportsWhenNoJavaAgentIsPresent() {
        List<String> arguments = new ArrayList<>(Arrays.asList("-Dexample=true"));
        assertFalse(VoidJavaArgumentPreprocessor.preprocess(arguments));
    }

    @Test
    public void addsX86SignalWorkaroundOnlyOnAndroidMarshmallowX86() {
        List<String> arguments = new ArrayList<>();
        VoidJavaArgumentPreprocessor.addX86SignalWorkaround(arguments, 23, true);
        assertTrue(arguments.contains("-Xrs"));

        List<String> otherSdk = new ArrayList<>();
        VoidJavaArgumentPreprocessor.addX86SignalWorkaround(otherSdk, 24, true);
        assertTrue(otherSdk.isEmpty());

        List<String> otherArchitecture = new ArrayList<>();
        VoidJavaArgumentPreprocessor.addX86SignalWorkaround(otherArchitecture, 23, false);
        assertTrue(otherArchitecture.isEmpty());
    }

    @Test
    public void removesDanglingModuleAndClasspathSwitchesSafely() {
        List<String> arguments = new ArrayList<>(Arrays.asList("--add-exports", "-cp"));
        assertFalse(VoidJavaArgumentPreprocessor.preprocess(arguments));
        assertTrue(arguments.isEmpty());
    }
}
