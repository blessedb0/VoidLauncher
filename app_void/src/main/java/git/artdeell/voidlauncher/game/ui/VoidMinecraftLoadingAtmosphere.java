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
 * The local vector supplies the static taiga scene. This view adds cached,
 * low-cost fog, a softly pulsing cyan crystal and sparse square particles.
 * It reuses the Activity window and never creates another Surface or thread.
 */
public final class VoidMinecraftLoadingAtmosphere extends View {
    private static final int FRAME_DELAY_MS = 48;
    private static final int PARTICLE_COUNT = 26;

    private final Paint fogPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint horizonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vignettePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crystalGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crystalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crystalFacetPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path fogPath = new Path();
    private final Path crystalPath = new Path();
    private final Path crystalFacetPath = new Path();
    private long animationStartMs;
    private boolean animationEnabled;
    private float crystalCenterX;
    private float crystalCenterY;
    private float crystalRadius;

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
        crystalPaint.setStyle(Paint.Style.FILL);
        crystalFacetPaint.setStyle(Paint.Style.FILL);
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
                new int[]{0x00000000, 0x183F91B8, 0x00000000},
                new float[]{0f, 0.54f, 1f}, Shader.TileMode.CLAMP));
        vignettePaint.setShader(new RadialGradient(
                width * 0.5f, height * 0.46f, Math.max(width, height) * 0.82f,
                new int[]{0x00000000, 0x18000000, 0xD9000000},
                new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));

        crystalCenterX = width * 0.715f;
        crystalCenterY = height * 0.405f;
        crystalRadius = Math.min(width, height) * 0.052f;
        crystalGlowPaint.setShader(new RadialGradient(
                crystalCenterX, crystalCenterY, crystalRadius * 5.8f,
                new int[]{0x6652C9F2, 0x2243A9D5, 0x0043A9D5},
                new float[]{0f, 0.34f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!animationEnabled || getWidth() <= 0 || getHeight() <= 0) return;

        final float width = getWidth();
        final float height = getHeight();
        final float seconds = (SystemClock.uptimeMillis() - animationStartMs) / 1000f;

        // All shaders and paths are cached; drawing performs no per-frame object allocation.
        canvas.drawRect(0f, 0f, width, height, horizonPaint);
        drawFogBank(canvas, width, height, seconds, 0.58f, 0.018f, 0.010f, 18);
        drawFogBank(canvas, width, height, seconds, 0.72f, 0.026f, -0.008f, 26);
        drawFogBank(canvas, width, height, seconds, 0.84f, 0.018f, 0.006f, 22);
        drawCrystal(canvas, seconds);
        drawParticles(canvas, width, height, seconds);
        canvas.drawRect(0f, 0f, width, height, vignettePaint);

        if (isShown() && getAlpha() > 0.01f) {
            postInvalidateDelayed(FRAME_DELAY_MS);
        }
    }

    private void drawCrystal(Canvas canvas, float seconds) {
        float pulse = 0.88f + (float) Math.sin(seconds * 1.15f) * 0.12f;
        canvas.save();
        canvas.scale(pulse, pulse, crystalCenterX, crystalCenterY);
        canvas.drawCircle(crystalCenterX, crystalCenterY, crystalRadius * 5.8f,
                crystalGlowPaint);

        crystalPath.reset();
        crystalPath.moveTo(crystalCenterX, crystalCenterY - crystalRadius);
        crystalPath.lineTo(crystalCenterX + crystalRadius * 0.72f, crystalCenterY - crystalRadius * 0.18f);
        crystalPath.lineTo(crystalCenterX + crystalRadius * 0.48f, crystalCenterY + crystalRadius * 0.78f);
        crystalPath.lineTo(crystalCenterX, crystalCenterY + crystalRadius);
        crystalPath.lineTo(crystalCenterX - crystalRadius * 0.48f, crystalCenterY + crystalRadius * 0.78f);
        crystalPath.lineTo(crystalCenterX - crystalRadius * 0.72f, crystalCenterY - crystalRadius * 0.18f);
        crystalPath.close();
        crystalPaint.setColor(Color.argb(218, 111, 211, 245));
        canvas.drawPath(crystalPath, crystalPaint);

        crystalFacetPath.reset();
        crystalFacetPath.moveTo(crystalCenterX, crystalCenterY - crystalRadius);
        crystalFacetPath.lineTo(crystalCenterX, crystalCenterY + crystalRadius);
        crystalFacetPath.lineTo(crystalCenterX - crystalRadius * 0.48f, crystalCenterY + crystalRadius * 0.78f);
        crystalFacetPath.lineTo(crystalCenterX - crystalRadius * 0.72f, crystalCenterY - crystalRadius * 0.18f);
        crystalFacetPath.close();
        crystalFacetPaint.setColor(0xAAE1F8FF);
        canvas.drawPath(crystalFacetPath, crystalFacetPaint);
        canvas.restore();
    }

    private void drawFogBank(Canvas canvas, float width, float height, float seconds,
                             float baseY, float amplitude, float speed, int alpha) {
        float drift = (float) Math.sin(seconds * speed * 8f) * width * 0.045f;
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

        fogPaint.setColor(Color.argb(alpha, 164, 190, 207));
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
            if (i % 5 == 0) {
                particlePaint.setColor(Color.argb(alpha + 18, 112, 211, 245));
            } else {
                particlePaint.setColor(Color.argb(alpha, 220, 232, 240));
            }
            canvas.drawRect(x, y, x + size, y + size, particlePaint);
        }
    }
}
