package git.artdeell.mojo.utils.lifecycle;

import android.content.Context;

import git.artdeell.voidlauncher.ui.launcher.VoidContextAwareDoneListener;

/** @deprecated Use the VOID-owned metadata download completion listener. */
@Deprecated
public class ContextAwareDoneListener extends VoidContextAwareDoneListener
        implements ContextExecutorTask {
    public ContextAwareDoneListener(Context baseContext, String versionId) {
        super(baseContext, versionId);
    }
}
