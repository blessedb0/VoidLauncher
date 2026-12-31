package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class VoidJavaArgumentParserTest {
    @Test
    public void parsesCommonJvmArgumentFamilies() {
        ArrayList<String> parsed = VoidJavaArgumentParser.parse(
                "-Xmx2048M -Dfoo=bar --add-opens=java.base/java.util=ALL-UNNAMED "
                        + "-javaagent:/tmp/agent.jar");

        assertTrue(parsed.contains("-Xmx2048M"));
        assertTrue(parsed.contains("-Dfoo=bar"));
        assertTrue(parsed.contains("--add-opens=java.base/java.util=ALL-UNNAMED"));
        assertTrue(parsed.contains("-javaagent:/tmp/agent.jar"));
        assertEquals(4, parsed.size());
    }

    @Test
    public void preservesRepeatedArgumentsInsteadOfRemovingAllMatchingText() {
        ArrayList<String> parsed = VoidJavaArgumentParser.parse("-Xmx1G -Xmx1G");

        assertEquals(2, parsed.size());
        assertEquals("-Xmx1G", parsed.get(0));
        assertEquals("-Xmx1G", parsed.get(1));
    }

    @Test
    public void preservesOriginalArgumentOrder() {
        ArrayList<String> parsed = VoidJavaArgumentParser.parse(
                "-Xmx2G -Dfirst=1 -XX:+UseG1GC -Dsecond=2");

        assertEquals(4, parsed.size());
        assertEquals("-Xmx2G", parsed.get(0));
        assertEquals("-Dfirst=1", parsed.get(1));
        assertEquals("-XX:+UseG1GC", parsed.get(2));
        assertEquals("-Dsecond=2", parsed.get(3));
    }

    @Test
    public void splitsAdjacentOptionsWithoutReorderingThem() {
        ArrayList<String> parsed = VoidJavaArgumentParser.parse(
                "-Xmx2G-Dfoo=bar-XX:+UseG1GC");

        assertEquals(3, parsed.size());
        assertEquals("-Xmx2G", parsed.get(0));
        assertEquals("-Dfoo=bar", parsed.get(1));
        assertEquals("-XX:+UseG1GC", parsed.get(2));
    }

    @Test
    public void preservesMultipleEqualsAndQuotedWhitespace() {
        String quotedPath = "-Dpath=" + '"' + "/data/with space/-Xmx1G" + '"';
        ArrayList<String> parsed = VoidJavaArgumentParser.parse(
                "-Dfoo=bar=baz " + quotedPath);

        assertEquals(2, parsed.size());
        assertEquals("-Dfoo=bar=baz", parsed.get(0));
        assertEquals(quotedPath, parsed.get(1));
    }

    @Test
    public void handlesNullAndBlankInput() {
        assertTrue(VoidJavaArgumentParser.parse(null).isEmpty());
        assertTrue(VoidJavaArgumentParser.parse("  \n  ").isEmpty());
    }

    @Test
    public void recognizesPositiveAndNegativeHotspotFlags() {
        ArrayList<String> parsed = VoidJavaArgumentParser.parse(
                "-XX:+UseG1GC -XX:-UseBiasedLocking");
        assertTrue(parsed.contains("-XX:+UseG1GC"));
        assertTrue(parsed.contains("-XX:-UseBiasedLocking"));
    }
}
