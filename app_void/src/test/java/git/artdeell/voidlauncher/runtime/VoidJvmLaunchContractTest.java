package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class VoidJvmLaunchContractTest {

    @Test
    public void nativeExitCallbackRegistrationReportsAvailabilityToJava() throws Exception {
        assertEquals(boolean.class, VoidJvmController.class
                .getDeclaredMethod("nativeSetupExit", android.content.Context.class)
                .getReturnType());
    }

    @Test
    public void acceptsCompleteLaunchRequest() {
        assertNull(VoidJvmLaunchContract.validate(
                "jre-17", Collections.singletonList("/game/libraries/client.jar"),
                "net.minecraft.client.main.Main"));
    }

    @Test
    public void rejectsMissingRuntimeBeforeNativeBootstrap() {
        VoidJvmLaunchContract.Failure failure = VoidJvmLaunchContract.validate(
                null, Collections.singletonList("/game/libraries/client.jar"),
                "net.minecraft.client.main.Main");
        assertEquals(0, failure.loadStage);
        assertEquals("No Java runtime was selected for Minecraft", failure.message);
    }

    @Test
    public void rejectsEmptyClasspathBeforeCreatingJvm() {
        VoidJvmLaunchContract.Failure failure = VoidJvmLaunchContract.validate(
                "jre-17", Collections.emptyList(), "net.minecraft.client.main.Main");
        assertEquals(5, failure.loadStage);
        assertEquals("Minecraft classpath is empty; required game libraries were not resolved",
                failure.message);
    }

    @Test
    public void rejectsNullAndBlankClasspathEntries() {
        for (String entry : Arrays.asList(null, "", "   ")) {
            VoidJvmLaunchContract.Failure failure = VoidJvmLaunchContract.validate(
                    "jre-17", Collections.singletonList(entry),
                    "net.minecraft.client.main.Main");
            assertEquals(5, failure.loadStage);
        }
    }

    @Test
    public void rejectsMissingMainClassInVersionMetadata() {
        VoidJvmLaunchContract.Failure failure = VoidJvmLaunchContract.validate(
                "jre-17", Collections.singletonList("/game/libraries/client.jar"), " ");
        assertEquals(6, failure.loadStage);
        assertEquals("Minecraft version metadata does not define a main class",
                failure.message);
    }
}
