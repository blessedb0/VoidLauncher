package git.artdeell.mojo.game;

/** Compatibility adapter; GUI touch processing is implemented by VOID. */
@Deprecated
public class InGUIEventProcessor
        extends git.artdeell.voidlauncher.game.input.VoidInGUIEventProcessor {
    public InGUIEventProcessor(GameView hostView) { super(hostView); }
}
