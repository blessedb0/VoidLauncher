package git.artdeell.voidlauncher.instances.install;

import java.io.File;
import java.util.Objects;

/** Replays a completed installation result when the receiving fragment reattaches. */
public class VoidModloaderListenerProxy implements VoidModloaderDownloadListener {
    public static final int PROXY_RESULT_NONE = -1;
    public static final int PROXY_RESULT_FINISHED = 0;
    public static final int PROXY_RESULT_NOT_AVAILABLE = 1;
    public static final int PROXY_RESULT_ERROR = 2;

    private VoidModloaderDownloadListener destinationListener;
    private Object pendingResult;
    private int pendingResultType = PROXY_RESULT_NONE;

    @Override public synchronized void onDownloadFinished(File downloadedFile) {
        dispatch(PROXY_RESULT_FINISHED, downloadedFile);
    }
    @Override public synchronized void onDataNotAvailable() {
        dispatch(PROXY_RESULT_NOT_AVAILABLE, null);
    }
    @Override public synchronized void onDownloadError(Exception exception) {
        dispatch(PROXY_RESULT_ERROR, Objects.requireNonNull(exception, "exception"));
    }

    public synchronized void attachListener(VoidModloaderDownloadListener listener) {
        Objects.requireNonNull(listener, "listener");
        destinationListener = listener;
        int resultType = pendingResultType;
        Object result = pendingResult;
        pendingResultType = PROXY_RESULT_NONE;
        pendingResult = null;
        deliver(listener, resultType, result);
    }

    public synchronized void detachListener() {
        destinationListener = null;
    }

    private void dispatch(int resultType, Object result) {
        if (destinationListener == null) {
            pendingResultType = resultType;
            pendingResult = result;
        } else {
            deliver(destinationListener, resultType, result);
        }
    }

    private static void deliver(VoidModloaderDownloadListener listener, int resultType, Object result) {
        switch (resultType) {
            case PROXY_RESULT_FINISHED: listener.onDownloadFinished((File) result); break;
            case PROXY_RESULT_NOT_AVAILABLE: listener.onDataNotAvailable(); break;
            case PROXY_RESULT_ERROR: listener.onDownloadError((Exception) result); break;
            default: break;
        }
    }
}
