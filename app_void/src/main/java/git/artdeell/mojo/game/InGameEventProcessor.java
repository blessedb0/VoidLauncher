package git.artdeell.mojo.game;

/** Compatibility adapter; in-game touch processing is implemented by VOID. */
@Deprecated
public class InGameEventProcessor
        extends git.artdeell.voidlauncher.game.input.VoidInGameEventProcessor {
    public InGameEventProcessor(GameView hostView, double sensitivity) { super(hostView, sensitivity); }
}
