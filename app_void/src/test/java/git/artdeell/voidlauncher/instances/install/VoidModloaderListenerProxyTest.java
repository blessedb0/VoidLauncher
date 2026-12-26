package git.artdeell.voidlauncher.instances.install;

import org.junit.Test;

import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class VoidModloaderListenerProxyTest {
    @Test
    public void replaysPendingSuccessExactlyOnce() {
        VoidModloaderListenerProxy proxy = new VoidModloaderListenerProxy();
        File downloaded = new File("modloader.jar");
        proxy.onDownloadFinished(downloaded);

        RecordingListener first = new RecordingListener();
        proxy.attachListener(first);
        assertEquals(VoidModloaderListenerProxy.PROXY_RESULT_FINISHED, first.result);
        assertSame(downloaded, first.downloadedFile);

        RecordingListener second = new RecordingListener();
        proxy.detachListener();
        proxy.attachListener(second);
        assertEquals(VoidModloaderListenerProxy.PROXY_RESULT_NONE, second.result);
    }

    @Test
    public void sendsNotificationsImmediatelyToAttachedListener() {
        VoidModloaderListenerProxy proxy = new VoidModloaderListenerProxy();
        RecordingListener listener = new RecordingListener();
        proxy.attachListener(listener);

        proxy.onDataNotAvailable();
        assertEquals(VoidModloaderListenerProxy.PROXY_RESULT_NOT_AVAILABLE, listener.result);

        Exception failure = new IllegalStateException("install failed");
        proxy.onDownloadError(failure);
        assertEquals(VoidModloaderListenerProxy.PROXY_RESULT_ERROR, listener.result);
        assertSame(failure, listener.exception);
    }

    @Test
    public void registryRemovesFinishedTaskWhenSetToNull() {
        String key = "void-modloader-test";
        VoidModloaderListenerProxy proxy = new VoidModloaderListenerProxy();
        VoidModloaderTaskRegistry.set(key, proxy);
        assertSame(proxy, VoidModloaderTaskRegistry.get(key));

        VoidModloaderTaskRegistry.set(key, null);
        assertNull(VoidModloaderTaskRegistry.get(key));
    }

    private static final class RecordingListener implements VoidModloaderDownloadListener {
        int result = VoidModloaderListenerProxy.PROXY_RESULT_NONE;
        File downloadedFile;
        Exception exception;

        @Override public void onDownloadFinished(File file) {
            result = VoidModloaderListenerProxy.PROXY_RESULT_FINISHED;
            downloadedFile = file;
        }
        @Override public void onDataNotAvailable() {
            result = VoidModloaderListenerProxy.PROXY_RESULT_NOT_AVAILABLE;
        }
        @Override public void onDownloadError(Exception error) {
            result = VoidModloaderListenerProxy.PROXY_RESULT_ERROR;
            exception = error;
        }
    }
}
