package git.artdeell.mojo.game.platform;

/**
 * Binary/source compatibility facade for components that still reference the
 * historical platform class. The implementation and shared static state live
 * in the VOID namespace.
 *
 * @deprecated Use {@link git.blessed.voidlauncher.platform.Platform}.
 */
@Deprecated
public class Platform extends git.blessed.voidlauncher.platform.Platform {
    // Inherits the VOID-owned implementation and its shared static state.
}
