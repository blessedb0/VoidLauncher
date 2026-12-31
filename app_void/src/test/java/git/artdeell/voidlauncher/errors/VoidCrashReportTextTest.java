package git.artdeell.voidlauncher.errors;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class VoidCrashReportTextTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void boundsArbitraryRolledMessages() {
        StringBuilder message = new StringBuilder(4096);
        for (int i = 0; i < 4096; i++) message.append('m');
        String bounded = VoidCrashReportText.limitSummary(message.toString());
        assertEquals(1024, bounded.length());
        assertTrue(bounded.endsWith("…"));
    }

    @Test
    public void readsUtf8Report() throws Exception {
        File report = temporaryFolder.newFile("latestcrash.txt");
        Files.write(report.toPath(), "falha de inicialização".getBytes(StandardCharsets.UTF_8));
        assertEquals("falha de inicialização", VoidCrashReportText.read(report, "fallback"));
    }

    @Test
    public void doesNotMarkAnExactlySizedReportAsTruncated() throws Exception {
        File report = temporaryFolder.newFile("exact.txt");
        byte[] content = new byte[VoidCrashReportText.MAX_REPORT_CHARS];
        Arrays.fill(content, (byte) 'x');
        Files.write(report.toPath(), content);
        String loaded = VoidCrashReportText.read(report, "fallback");
        assertEquals(VoidCrashReportText.MAX_REPORT_CHARS, loaded.length());
        assertTrue(!loaded.contains("[Crash report truncated]"));
    }

    @Test
    public void boundsLargeReport() throws Exception {
        File report = temporaryFolder.newFile("large.txt");
        byte[] content = new byte[VoidCrashReportText.MAX_REPORT_CHARS + 64];
        Arrays.fill(content, (byte) 'x');
        Files.write(report.toPath(), content);
        String loaded = VoidCrashReportText.read(report, "fallback");
        assertTrue(loaded.length() <= VoidCrashReportText.MAX_REPORT_CHARS + 32);
        assertTrue(loaded.endsWith("[Crash report truncated]"));
    }

    @Test
    public void usesFallbackWhenReportIsMissing() {
        String fallback = "java.lang.IllegalStateException: unavailable";
        assertEquals(fallback, VoidCrashReportText.read(new File("missing-crash-report"), fallback));
    }

    @Test
    public void handlesThrowableWhoseMessageAccessorFails() {
        Throwable unusual = new FailingMessageException();
        assertEquals(FailingMessageException.class.getName(), VoidCrashReportText.summarize(unusual));
    }

    @Test
    public void boundsFallbackSummaryIncludingEllipsis() {
        String fallback = new String(new char[4096]).replace((char) 0, 'f');
        String loaded = VoidCrashReportText.read(new File("missing-crash-report"), fallback);
        assertEquals(1024, loaded.length());
        assertTrue(loaded.endsWith("…"));
    }

    private static final class FailingMessageException extends RuntimeException {
        @Override
        public String getMessage() {
            throw new IllegalStateException("message unavailable");
        }
    }

    @Test
    public void summarizesThrowableWithoutSerializingIt() {
        assertEquals("java.lang.IllegalStateException: broken",
                VoidCrashReportText.summarize(new IllegalStateException("broken")));
        assertEquals("Unknown launcher error.", VoidCrashReportText.summarize(null));
        String longMessage = new String(new char[10000]).replace((char) 0, 'x');
        assertTrue(VoidCrashReportText.summarize(new IllegalStateException(longMessage)).length() <= 1024);
    }
}
