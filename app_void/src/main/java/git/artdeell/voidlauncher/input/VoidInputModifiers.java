package git.artdeell.voidlauncher.input;

/** GLFW-compatible modifier bit flags used by VOID input dispatch. */
public final class VoidInputModifiers {
    public static final int SHIFT = 0x1;
    public static final int CONTROL = 0x2;
    public static final int ALT = 0x4;
    public static final int SUPER = 0x8;
    public static final int CAPS_LOCK = 0x10;
    public static final int NUM_LOCK = 0x20;

    private VoidInputModifiers() {
    }
}
