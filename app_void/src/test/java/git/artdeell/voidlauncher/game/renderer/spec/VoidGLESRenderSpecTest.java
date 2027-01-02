package git.artdeell.voidlauncher.game.renderer.spec;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidGLESRenderSpecTest {
    @Test
    public void compatibilityLoaderUsesConfiguredEglProviderNotRendererClient() {
        String eglProvider = "/system/lib64/libEGL_angle.so";
        String rendererClient = "/data/user/0/example/lib/libltw.so";

        assertEquals(eglProvider,
                VoidGLESRenderSpec.requireEglProviderPath(eglProvider));
        // The renderer client is intentionally not an input to the EGL path resolver.
        org.junit.Assert.assertNotEquals(rendererClient,
                VoidGLESRenderSpec.requireEglProviderPath(eglProvider));
    }

    @Test(expected = IllegalStateException.class)
    public void compatibilityLoaderRejectsMissingEglProvider() {
        VoidGLESRenderSpec.requireEglProviderPath("");
    }
}
