package git.artdeell.voidlauncher.ui.window;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

/** VOID-owned drawable that paints the system-bar and display-cutout inset regions. */
@RequiresApi(29)
public final class VoidInsetBackground extends Drawable {
    private final Rect left = new Rect();
    private final Rect top = new Rect();
    private final Rect right = new Rect();
    private final Rect bottom = new Rect();
    private final Paint paint = new Paint();
    private final Insets insets;

    public VoidInsetBackground(Insets insets, int backgroundColor) {
        this.insets = insets;
        paint.setColor(backgroundColor);
    }

    private void updateBounds(int width, int height) {
        left.set(0, 0, insets.left, height);
        top.set(insets.left, 0, width - insets.right, insets.top);
        right.set(width - insets.right, 0, width, height);
        bottom.set(0, height - insets.bottom, width, height);
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        updateBounds(bounds.width(), bounds.height());
        invalidateSelf();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        canvas.drawRect(left, paint);
        canvas.drawRect(right, paint);
        canvas.drawRect(top, paint);
        canvas.drawRect(bottom, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
