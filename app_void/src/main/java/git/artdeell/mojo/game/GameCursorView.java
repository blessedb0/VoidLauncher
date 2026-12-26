package git.artdeell.mojo.game;

/** Compatibility view class; cursor rendering is maintained by VOID. */
@Deprecated
public class GameCursorView extends git.artdeell.voidlauncher.game.ui.VoidGameCursorView {
    public GameCursorView(android.content.Context context) { super(context); }
    public GameCursorView(android.content.Context context, android.util.AttributeSet attrs) { super(context, attrs); }
    public GameCursorView(android.content.Context context, android.util.AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }
    public GameCursorView(android.content.Context context, android.util.AttributeSet attrs,
                          int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }
}
