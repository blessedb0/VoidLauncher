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
    @Test
    public void missingContextDoesNotAbortMemoryDiagnostics() {
        assertEquals("unavailable", VoidLauncherDiagnostics.formatTotalMemoryForLog(null));
    }

    @Test
    public void rendererWithNoUsableMetadataIsUnknown() {
        assertEquals("unknown", VoidLauncherDiagnostics.formatRendererForLog(
                new StubRenderer("  ", null)));
    }

    @Test
    public void rendererWithMissingOptionalNameUsesAvailableTag() {
        assertEquals("void-egl", VoidLauncherDiagnostics.formatRendererForLog(
                new StubRenderer("void-egl", null)));
    }

    @Test
    public void rendererWithBrokenMetadataDoesNotBreakDiagnostics() {
        assertEquals("unavailable", VoidLauncherDiagnostics.formatRendererForLog(
                new StubRenderer("void-egl", "VOID EGL") {
                    @Override
                    public String tag() {
                        throw new IllegalStateException("metadata unavailable");
                    }
                }));
    }

    private static class StubRenderer implements git.artdeell.mojo.game.renderer.RenderSpec {
        private final String tag;
        private final String name;

        StubRenderer(String tag, String name) {
            this.tag = tag;
            this.name = name;
        }

        @Override public boolean compatibleDevice(android.content.Context context) { return true; }
        @Override public String name() { return name; }
        @Override public int displayName() { return 0; }
        @Override public String tag() { return tag; }
        @Override public String library() { return null; }
        @Override public void setupEnvironment(android.content.Context context, java.util.Map<String, String> envMap) { }
        @Override public boolean setupRenderer() { return true; }
    }

}

