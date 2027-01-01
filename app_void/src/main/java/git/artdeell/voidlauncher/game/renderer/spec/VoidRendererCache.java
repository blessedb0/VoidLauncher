package git.artdeell.voidlauncher.game.renderer.spec;

import git.artdeell.mojo.game.renderer.def.Renderers;


import android.content.Context;
import git.artdeell.voidlauncher.game.renderer.VoidGameRenderer;
import android.content.res.Resources;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Compatible renderers cache. Used for the UI renderer list
 */
public class VoidRendererCache {
    private static final String TAG = "VoidRendererCache";
    private static VoidRendererCache sCompatibleRenderers;

    public final List<String> rendererIds;
    public final String[] rendererDisplayNames;

    public VoidRendererCache(List<String> rendererIds, String[] rendererDisplayNames) {
        this.rendererIds = rendererIds;
        this.rendererDisplayNames = rendererDisplayNames;
    }

    /**
     * Return a list of renderers compatible with the current device
     * Don't forget to clean the cache when the list isn't needed anymore
     *
     * @param context application context
     * @return RenderersList containing all compatible renderers
     */
    public static VoidRendererCache getCompatibleRenderers(Context context) {
        if (sCompatibleRenderers != null) return sCompatibleRenderers;
        Resources resources = context.getResources();
        // This is the list that controls em all!
        String[] renderers = {
                Renderers.GL4ES_RENDERER, Renderers.LTW_RENDERER, Renderers.ZINK_RENDERER,
                Renderers.FREEDRENO_RENDERER, Renderers.MESA_RENDERER, Renderers.MESA_RENDERER_EXT,
                Renderers.LEGACYZINK_RENDERER
        };
        ArrayList<String> rendererIds = new ArrayList<>(renderers.length);
        ArrayList<String> rendererNames = new ArrayList<>(rendererIds);
        for (String renderer : renderers) {
            git.artdeell.mojo.game.renderer.RenderSpec r = VoidGameRenderer.getKnownRenderer(renderer);
            if (r == null) {
                Log.w(TAG, "Skipping renderer with no registered implementation: " + renderer);
                continue;
            }
            try {
                if (!r.compatibleDevice(context)) continue;
                rendererIds.add(renderer);
                rendererNames.add(resources.getString(r.displayName()));
            } catch (RuntimeException | LinkageError error) {
                // Renderer discovery runs while ordinary instance/settings screens are being
                // created. A broken optional backend must not crash the whole launcher UI.
                Log.e(TAG, "Skipping renderer whose compatibility check failed: " + renderer, error);
            }
        }
        rendererIds.trimToSize();
        rendererNames.trimToSize();
        return (sCompatibleRenderers = new VoidRendererCache(rendererIds, rendererNames.toArray(new String[0])));
    }

    /**
     * Destroy compatible renderers cache
     */
    public static void releaseRendererCache() {
        if (sCompatibleRenderers == null) return;
        sCompatibleRenderers.rendererIds.clear();
        sCompatibleRenderers = null;
    }
}
