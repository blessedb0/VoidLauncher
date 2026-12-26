package git.artdeell.mojo.game;

/** Compatibility view class; the Android Minecraft surface/input view is VOID-owned. */
@Deprecated
public class GameView extends git.artdeell.voidlauncher.game.ui.VoidGameView {
    public GameView(android.content.Context context) { super(context); }
    public GameView(android.content.Context context, android.util.AttributeSet attrs) { super(context, attrs); }
}
