package git.artdeell.voidlauncher.runtime;

import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertFalse;

/** Guards the legacy adapter against reintroducing eager native-library loading. */
public class JREUtilsCompatibilityAdapterTest {
    @Test
    public void legacyJreUtilsCanInitializeWithoutLoadingNativeLibraries() throws Exception {
        Class.forName("git.artdeell.mojo.utils.JREUtils", true,
                getClass().getClassLoader());
    }

    @Test
    public void legacyNativeEntryPointsAreJavaDelegatesToVoidRuntimeBridge() throws Exception {
        Class<?> adapter = Class.forName("git.artdeell.mojo.utils.JREUtils", false,
                getClass().getClassLoader());

        assertJavaDelegate(adapter.getDeclaredMethod("chdir", String.class));
        assertJavaDelegate(adapter.getDeclaredMethod("setLdLibraryPath", String.class));
        assertJavaDelegate(adapter.getDeclaredMethod(
                "setLibraryOverrides", String.class, String.class));
    }

    private static void assertJavaDelegate(Method method) {
        assertFalse(method.getName() + " must delegate to VoidRuntimeBridge, not expose a legacy JNI entry point",
                Modifier.isNative(method.getModifiers()));
    }
}
