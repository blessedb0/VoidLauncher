package git.artdeell.voidruntime;

public final class VoidRuntimeBridge {
    static {
        System.load(System.getProperty("void.test.library"));
    }

    public static native long beginGameSession(Object activity);
    public static native void endGameSession(long generation);
    public static native void notifyFromWorker();

    private VoidRuntimeBridge() {
    }
}
