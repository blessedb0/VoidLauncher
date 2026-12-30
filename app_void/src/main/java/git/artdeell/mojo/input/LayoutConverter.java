package git.artdeell.mojo.input;

import android.graphics.Point;

import com.google.gson.JsonSyntaxException;

import git.artdeell.voidlauncher.controls.model.VoidControlLayoutConverter;

import java.io.IOException;

/** @deprecated Layout conversion is owned by VOID; this class preserves old call sites. */
@Deprecated
public final class LayoutConverter {
    private LayoutConverter() { }

    public static CustomControls loadAndConvertIfNecessary(Point size, String jsonPath)
            throws IOException, JsonSyntaxException {
        return VoidControlLayoutConverter.loadAndConvertIfNecessary(size, jsonPath);
    }

    public static CustomControls internalLoad(Point size, String jsonLayoutData)
            throws JsonSyntaxException {
        return VoidControlLayoutConverter.internalLoad(size, jsonLayoutData);
    }

    public static void convertV6_7Layout(CustomControls layout) {
        VoidControlLayoutConverter.convertV6_7Layout(layout);
    }

    static int computeStrokeWidth(float widthInPercent, float width, float height) {
        return VoidControlLayoutConverter.computeStrokeWidth(widthInPercent, width, height);
    }
}
