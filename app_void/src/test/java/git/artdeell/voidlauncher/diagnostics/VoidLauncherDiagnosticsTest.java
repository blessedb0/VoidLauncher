package git.artdeell.voidlauncher.diagnostics;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidLauncherDiagnosticsTest {
    @Test
    public void nullArgumentsAreReportedAsNone() {
        assertEquals("none", VoidLauncherDiagnostics.formatJavaArgumentsForLog(null));
    }

    @Test
    public void blankArgumentsAreReportedAsNone() {
        assertEquals("none", VoidLauncherDiagnostics.formatJavaArgumentsForLog("  \t\n"));
    }

    @Test
    public void nonEmptyArgumentsAreRedacted() {
        assertEquals("[redacted]", VoidLauncherDiagnostics.formatJavaArgumentsForLog(
                "-Dauth.token=secret -Dservice.url=https://example.invalid?a=1"));
    }
    @Test
    public void missingRendererIsReportedAsUnavailable() {
        assertEquals("unavailable", VoidLauncherDiagnostics.formatRendererForLog(null));
    }
}

