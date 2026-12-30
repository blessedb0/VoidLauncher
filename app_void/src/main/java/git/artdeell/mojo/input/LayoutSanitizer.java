package git.artdeell.mojo.input;

import git.artdeell.voidlauncher.controls.model.VoidControlLayoutSanitizer;

/** @deprecated Control-layout validation is owned by VOID. */
@Deprecated
public final class LayoutSanitizer {
    private LayoutSanitizer() { }

    public static boolean sanitizeLayout(CustomControls controls) {
        return VoidControlLayoutSanitizer.sanitizeLayout(controls);
    }
}
