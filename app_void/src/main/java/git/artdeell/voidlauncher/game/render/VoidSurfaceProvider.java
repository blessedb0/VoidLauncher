package git.artdeell.voidlauncher.game.render;

import android.content.Context;
import android.view.Surface;
import android.view.View;

/** VOID-owned Android surface lifecycle contract. */
public interface VoidSurfaceProvider {
    View create(Context context, SurfaceCallback callback);
    void updateSize();

    interface SurfaceCallback {
        void onSurfaceAvailable(Surface surface);
        void onSurfaceResized();
        void onSurfaceDestroyed();
    }
}
