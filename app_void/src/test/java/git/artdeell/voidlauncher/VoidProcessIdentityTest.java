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
    public void identifiesSecondaryRuntimeProcessesWithoutMatchingLookalikes() {
        assertTrue(VoidProcessIdentity.isSecondaryRuntimeProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:game"));
        assertTrue(VoidProcessIdentity.isSecondaryRuntimeProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:gui_installer"));
        assertFalse(VoidProcessIdentity.isSecondaryRuntimeProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:launcher"));
        assertFalse(VoidProcessIdentity.isSecondaryRuntimeProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:game.extra"));
    }

    @Test
    public void assignsBundledRuntimeInstallationOnlyToLauncherProcess() {
        assertTrue(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:launcher"));
        assertTrue(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch"));
        assertTrue(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch.debug", "git.artdeell.mjlaunch.debug"));
        assertFalse(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:launcher.extra"));
        assertFalse(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:crash"));
        assertFalse(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:game"));
        assertFalse(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch", "git.artdeell.mjlaunch:gui_installer"));
        assertFalse(VoidProcessIdentity.isLauncherProcess(
                "git.artdeell.mjlaunch", null));
        assertFalse(VoidProcessIdentity.isLauncherProcess("", ""));
        assertFalse(VoidProcessIdentity.isLauncherProcess(null, "app"));
    }

    @Test
    public void rejectsMissingProcessIdentity() {
        assertFalse(VoidProcessIdentity.isCrashProcess(null, "app:crash"));
        assertFalse(VoidProcessIdentity.isCrashProcess("app", null));
        assertFalse(VoidProcessIdentity.isCrashProcess("", "app:crash"));
    }
}
