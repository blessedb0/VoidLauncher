package git.artdeell.mojo.utils;

import git.artdeell.mojo.utils.lifecycle.ContextExecutorTask;
import git.artdeell.voidlauncher.errors.VoidPresentableException;

/** @deprecated Use the VOID-owned presentable exception. */
@Deprecated
public class PresentableException extends VoidPresentableException implements ContextExecutorTask {
    private static final long serialVersionUID = -7482301619612640658L;

    public PresentableException(int subtitleResource) {
        super(subtitleResource);
    }

    public PresentableException(Throwable cause, int subtitleResource) {
        super(cause, subtitleResource);
    }

    public PresentableException(Throwable cause, int subtitleResource, Object... arguments) {
        super(cause, subtitleResource, arguments);
    }

    public PresentableException(int titleResource, int subtitleResource) {
        super(titleResource, subtitleResource);
    }

    public PresentableException(int titleResource, int subtitleResource, Object... arguments) {
        super(titleResource, subtitleResource, arguments);
    }

    public PresentableException(Throwable cause, int titleResource, int subtitleResource) {
        super(cause, titleResource, subtitleResource);
    }

    public PresentableException(Throwable cause, int titleResource, int subtitleResource,
                                Object... arguments) {
        super(cause, titleResource, subtitleResource, arguments);
    }
}
