package git.artdeell.voidlauncher.ui;

/** VOID-owned display unit and even-resolution calculations. */
public final class VoidDisplayUnits {
    private VoidDisplayUnits() {
    }

    public static float dpToPx(float dp, float density) {
        return dp * density;
    }

    public static float pxToDp(float px, float density) {
        return px / density;
    }

    public static int getTranslationFromCursorY(int cursorY, int viewHeight,
                                                int imeHeight, int padding) {
        int visibleHeight = viewHeight - imeHeight;
        if (cursorY < visibleHeight) return 0;
        return Math.min(imeHeight, cursorY - visibleHeight + padding);
    }

    public static int getDisplayFriendlyResolution(int displaySideResolution, float scaling) {
        int resolution = (int) (displaySideResolution * scaling);
        if (resolution % 2 != 0) resolution--;
        return resolution;
    }
}
