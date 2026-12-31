package git.artdeell.voidlauncher;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidProcessIdentityTest {
    @Test
    public void recognizesOnlyTheCrashProcessForTheInstalledPackage() {
        assertTrue(VoidProcessIdentity.isCrashProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:crash"));
        assertTrue(VoidProcessIdentity.isCrashProcess(
                "git.artdeell.mjlaunch.debug", "git.artdeell.mjlaunch.debug:crash"));
        assertFalse(VoidProcessIdentity.isCrashProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:launcher"));
        assertFalse(VoidProcessIdentity.isCrashProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:crash.extra"));
    }

    @Test
    public void rejectsMissingProcessIdentity() {
        assertFalse(VoidProcessIdentity.isCrashProcess(null, "app:crash"));
        assertFalse(VoidProcessIdentity.isCrashProcess("app", null));
        assertFalse(VoidProcessIdentity.isCrashProcess("", "app:crash"));
    }
}
