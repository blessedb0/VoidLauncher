package git.artdeell.voidlauncher.game.ui;

import android.content.res.AssetFileDescriptor;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;

import java.io.IOException;

/**
 * Optional, muted VOID launch video.
 *
 * Place the creator-authorized MP4 at:
 * app_void/src/main/assets/void/loading/void_loading.mp4
 *
 * If the asset is not packaged yet, this view stays hidden and the existing
 * vector loading artwork remains as a safe fallback.
 */
public final class VoidLoadingVideoView extends TextureView
        implements TextureView.SurfaceTextureListener,
        MediaPlayer.OnVideoSizeChangedListener {

    public static final String VIDEO_ASSET = "void/loading/void_loading.mp4";
    private static final String TAG = "VoidLoadingVideo";

    private MediaPlayer player;
    private Surface outputSurface;
    private boolean prepared;
    private boolean surfaceAvailable;
    private int videoWidth;
    private int videoHeight;

    public VoidLoadingVideoView(android.content.Context context) {
        this(context, null);
    }

    public VoidLoadingVideoView(android.content.Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VoidLoadingVideoView(android.content.Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOpaque(false);
        setSurfaceTextureListener(this);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (isAvailable()) {
            startPlayback(getSurfaceTexture());
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        releasePlayer();
        super.onDetachedFromWindow();
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        startPlayback(surface);
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        updateVideoTransform(width, height);
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        releasePlayer();
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        // The native Minecraft first-frame callback owns dismissal of the whole overlay.
    }

    private void startPlayback(SurfaceTexture texture) {
        if (texture == null || player != null) return;
        surfaceAvailable = true;

        AssetFileDescriptor descriptor = null;
        try {
            descriptor = getContext().getAssets().openFd(VIDEO_ASSET);
            outputSurface = new Surface(texture);
            player = new MediaPlayer();
            player.setSurface(outputSurface);
            player.setVolume(0f, 0f);
            player.setLooping(true);
            player.setOnVideoSizeChangedListener(this);
            player.setOnPreparedListener(mediaPlayer -> {
                if (player != mediaPlayer || !surfaceAvailable) return;
                prepared = true;
                setVisibility(VISIBLE);
                updateVideoTransform(getWidth(), getHeight());
                mediaPlayer.start();
            });
            player.setOnErrorListener((mediaPlayer, what, extra) -> {
                Log.w(TAG, "Optional launch video failed; keeping static fallback ("
                        + what + ", " + extra + ")");
                setVisibility(GONE);
                releasePlayer();
                return true;
            });
            player.setDataSource(descriptor.getFileDescriptor(),
                    descriptor.getStartOffset(), descriptor.getLength());
            player.prepareAsync();
        } catch (IOException | RuntimeException error) {
            Log.i(TAG, "Optional launch video is not packaged yet; using static fallback", error);
            setVisibility(GONE);
            releasePlayer();
        } finally {
            if (descriptor != null) {
                try {
                    descriptor.close();
                } catch (IOException ignored) {
                    // The media player has its own file descriptor reference.
                }
            }
        }
    }

    @Override
    public void onVideoSizeChanged(MediaPlayer mediaPlayer, int width, int height) {
        videoWidth = width;
        videoHeight = height;
        updateVideoTransform(getWidth(), getHeight());
    }

    private void updateVideoTransform(int viewWidth, int viewHeight) {
        if (!prepared || videoWidth <= 0 || videoHeight <= 0
                || viewWidth <= 0 || viewHeight <= 0) return;

        float scale = Math.max((float) viewWidth / videoWidth,
                (float) viewHeight / videoHeight);
        float scaledWidth = videoWidth * scale;
        float scaledHeight = videoHeight * scale;
        Matrix transform = new Matrix();
        transform.setScale(scale, scale);
        transform.postTranslate((viewWidth - scaledWidth) / 2f,
                (viewHeight - scaledHeight) / 2f);
        setTransform(transform);
    }

    private void releasePlayer() {
        surfaceAvailable = false;
        prepared = false;
        videoWidth = 0;
        videoHeight = 0;
        MediaPlayer current = player;
        player = null;
        if (current != null) {
            current.setOnPreparedListener(null);
            current.setOnVideoSizeChangedListener(null);
            current.setOnErrorListener(null);
            try {
                current.stop();
            } catch (IllegalStateException ignored) {
                // It may not have reached the prepared state.
            }
            current.release();
        }
        if (outputSurface != null) {
            outputSurface.release();
            outputSurface = null;
        }
    }
}
