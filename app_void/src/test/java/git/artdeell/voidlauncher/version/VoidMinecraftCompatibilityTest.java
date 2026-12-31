package git.artdeell.voidlauncher.version;

import git.artdeell.voidlauncher.state.VoidExtraKeys;
import git.artdeell.voidlauncher.state.VoidExtraStore;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidMinecraftCompatibilityTest {
    @After
    public void clearOpenGlSelection() {
        VoidExtraStore.removeValue(VoidExtraKeys.OPEN_GL_VERSION);
    }

    @Test
    public void selectsLegacyOpenGlForVersionsBeforeThreshold() {
        VoidMinecraftCompatibility.selectOpenGlVersion(null,
                version("2011-06-07T22:00:00+00:00"));
        assertEquals("1", VoidExtraStore.getValue(VoidExtraKeys.OPEN_GL_VERSION));
    }

    @Test
    public void selectsModernOpenGlForVersionsAtOrAfterThreshold() {
        VoidMinecraftCompatibility.selectOpenGlVersion(null,
                version("2011-06-08T00:00:00+00:00"));
        assertEquals("2", VoidExtraStore.getValue(VoidExtraKeys.OPEN_GL_VERSION));
    }

    @Test
    public void fallsBackToModernOpenGlForMissingOrMalformedDates() {
        VoidMinecraftCompatibility.selectOpenGlVersion(null, version(null));
        assertEquals("2", VoidExtraStore.getValue(VoidExtraKeys.OPEN_GL_VERSION));

        VoidMinecraftCompatibility.selectOpenGlVersion(null, version("not-a-date"));
        assertEquals("2", VoidExtraStore.getValue(VoidExtraKeys.OPEN_GL_VERSION));
    }

    private static git.artdeell.mojo.JVersionList.Version version(String time) {
        git.artdeell.mojo.JVersionList.Version version =
                new git.artdeell.mojo.JVersionList.Version();
        version.time = time;
        return version;
    }
}
