package git.artdeell.mojo.game.renderer.impl;

/** Compatibility facade; the GLES renderer implementation is maintained by VOID. */
@Deprecated
public abstract class GLESRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidGLESRenderSpec {
    public static class LTWRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidGLESRenderSpec.LTWRenderSpec {}
    public static class GL4ESRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidGLESRenderSpec.GL4ESRenderSpec {}
}
