package git.artdeell.mojo.game;

/** Compatibility base type; touch processing is implemented by VOID. */
@Deprecated
public abstract class TouchEventProcessor
        extends git.artdeell.voidlauncher.game.input.VoidTouchEventProcessor {
    public TouchEventProcessor(GameView hostView) { super(hostView); }
}
