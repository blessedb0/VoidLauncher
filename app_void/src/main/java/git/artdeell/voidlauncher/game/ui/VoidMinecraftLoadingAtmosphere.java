package git.artdeell.voidlauncher.game.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.LinearGradient;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

/**
 * Lightweight Minecraft-inspired loading atmosphere.
 *
 * The world silhouette is a static local vector; this view adds slowly drifting
 * fog banks and sparse square particles without creating another Surface or
 * running a separate rendering thread.
 */
public final class VoidMinecraftLoadingAtmosphere extends View {
    private static final int FRAME_DELAY_MS = 48;
    private static final int PARTICLE_COUNT = 26;

    private final Paint fogPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint horizonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vignettePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path fogPath = new Path();
    private long animationStartMs;
    private boolean animationEnabled;

    public VoidMinecraftLoadingAtmosphere(Context context) {
        this(context, null);
    }

    public VoidMinecraftLoadingAtmosphere(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VoidMinecraftLoadingAtmosphere(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setWillNotDraw(false);
        particlePaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animationStartMs = SystemClock.uptimeMillis();
        animationEnabled = isShown();
        if (animationEnabled) postInvalidateOnAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        animationEnabled = false;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        animationEnabled = visibility == VISIBLE && isAttachedToWindow()
                && getWindowVisibility() == VISIBLE && isShown();
        if (animationEnabled) {
            animationStartMs = SystemClock.uptimeMillis();
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        animationEnabled = visibility == VISIBLE && getVisibility() == VISIBLE
                && isAttachedToWindow() && isShown();
        if (animationEnabled) postInvalidateOnAnimation();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (width <= 0 || height <= 0) return;
        horizonPaint.setShader(new LinearGradient(
                0f, height * 0.30f, 0f, height * 0.96f,
                new int[]{0x00000000, 0x18DDE5EE, 0x00000000},
                new float[]{0f, 0.54f, 1f}, Shader.TileMode.CLAMP));
        vignettePaint.setShader(new RadialGradient(
                width * 0.5f, height * 0.46f, Math.max(width, height) * 0.82f,
                new int[]{0x00000000, 0x10000000, 0xC9000000},
                new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!animationEnabled || getWidth() <= 0 || getHeight() <= 0) return;

        final float width = getWidth();
        final float height = getHeight();
        final float seconds = (SystemClock.uptimeMillis() - animationStartMs) / 1000f;

        // Cached gradients add cinematic depth without per-frame shader allocation.
        canvas.drawRect(0f, 0f, width, height, horizonPaint);
        drawFogBank(canvas, width, height, seconds, 0.54f, 0.025f, 0.012f, 24);
        drawFogBank(canvas, width, height, seconds, 0.68f, 0.035f, -0.009f, 34);
        drawFogBank(canvas, width, height, seconds, 0.82f, 0.022f, 0.007f, 28);
        drawParticles(canvas, width, height, seconds);
        canvas.drawRect(0f, 0f, width, height, vignettePaint);

        if (isShown() && getAlpha() > 0.01f) {
            postInvalidateDelayed(FRAME_DELAY_MS);
        }
    }

    private void drawFogBank(Canvas canvas, float width, float height, float seconds,
                             float baseY, float amplitude, float speed, int alpha) {
        float drift = (float) Math.sin(seconds * speed * 8f) * width * 0.055f;
        float swell = (float) Math.sin(seconds * speed * 13f + baseY * 9f) * height * amplitude;
        float y = height * baseY + swell;

        fogPath.reset();
        fogPath.moveTo(-width * 0.12f + drift, y + height * 0.045f);
        fogPath.cubicTo(width * 0.12f + drift, y - height * 0.045f,
                width * 0.28f + drift, y + height * 0.035f,
                width * 0.48f + drift, y - height * 0.012f);
        fogPath.cubicTo(width * 0.69f + drift, y - height * 0.06f,
                width * 0.82f + drift, y + height * 0.035f,
                width * 1.12f + drift, y - height * 0.01f);
        fogPath.lineTo(width * 1.12f + drift, y + height * 0.105f);
        fogPath.cubicTo(width * 0.78f + drift, y + height * 0.145f,
                width * 0.35f + drift, y + height * 0.09f,
                -width * 0.12f + drift, y + height * 0.13f);
        fogPath.close();

        fogPaint.setColor(Color.argb(alpha, 218, 224, 230));
        canvas.drawPath(fogPath, fogPaint);
    }

    private void drawParticles(Canvas canvas, float width, float height, float seconds) {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            // Deterministic distribution avoids random allocation or per-frame RNG.
            float seed = (i * 0.6180339f) % 1f;
            float speed = 0.004f + (i % 5) * 0.0012f;
            float x = ((seed + seconds * speed) % 1f) * width;
            float ySeed = ((i * 0.381966f) % 1f);
            float y = height * (0.24f + ySeed * 0.63f)
                    + (float) Math.sin(seconds * (0.22f + i * 0.013f) + i) * height * 0.012f;
            float size = 1.5f + (i % 3);
            int alpha = 42 + (i % 4) * 17;
            particlePaint.setColor(Color.argb(alpha, 232, 237, 242));
            canvas.drawRect(x, y, x + size, y + size, particlePaint);
        }
    }
}
