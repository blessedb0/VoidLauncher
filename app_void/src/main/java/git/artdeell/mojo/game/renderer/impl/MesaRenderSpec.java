package git.artdeell.mojo.game.renderer.impl;

/**
 * @deprecated Compatibility facade. Active Mesa, Zink and Freedreno renderer
 * implementations are owned by VOID.
 */
@Deprecated
public class MesaRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidMesaRenderSpec {
    public static class ZinkRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidMesaRenderSpec.ZinkRenderSpec {}
    public static class FreedrenoRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidMesaRenderSpec.FreedrenoRenderSpec {}
    public static class ExtMesaRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidMesaRenderSpec.ExtMesaRenderSpec {}
    public static class LegacyZinkRenderSpec extends git.artdeell.voidlauncher.game.renderer.spec.VoidMesaRenderSpec.LegacyZinkRenderSpec {}
}
