package git.artdeell.voidlauncher.platform;

import git.blessed.voidlauncher.platform.Platform;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Ensures the legacy platform name resolves to the VOID-owned implementation. */
public class VoidPlatformNamespaceTest {
    @Test
    public void legacyFacadeInheritsVoidImplementationAndSharedState() throws Exception {
        Class<?> legacy = Class.forName("git.artdeell.mojo.game.platform.Platform");
        assertTrue(Platform.class.isAssignableFrom(legacy));

        Field platform = legacy.getField("PLATFORM");
        assertEquals(Platform.class, platform.getDeclaringClass());
        assertTrue(Modifier.isStatic(platform.getModifiers()));

        Field cursorX = legacy.getField("cursorX");
        assertEquals(Platform.class, cursorX.getDeclaringClass());
    }

    @Test
    public void legacyFacadeInheritsPublicPlatformOperations() throws Exception {
        Class<?> legacy = Class.forName("git.artdeell.mojo.game.platform.Platform");
        Method initialize = legacy.getMethod(
                "initialize",
                android.app.Activity.class,
                git.artdeell.voidlauncher.game.ui.VoidGameView.class);
        assertEquals(Platform.class, initialize.getDeclaringClass());
    }
}
