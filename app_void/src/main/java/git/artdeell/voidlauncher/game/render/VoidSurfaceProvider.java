package git.artdeell.voidlauncher.game.render;

import git.artdeell.mojo.game.render.SurfaceProvider;

import android.content.Context;
import android.view.Surface;
import android.view.View;

public interface VoidSurfaceProvider extends SurfaceProvider {
    View create(Context context, SurfaceCallback callback);
    void updateSize();

    interface SurfaceCallback {
        void onSurfaceAvailable(Surface surface);
        void onSurfaceResized();
        void onSurfaceDestroyed();
    }
}
