package git.artdeell.mojo.utils.lifecycle;

import git.artdeell.voidlauncher.concurrent.VoidContextExecutorTask;

/** @deprecated Use the VOID-owned context task contract. */
@Deprecated
public interface ContextExecutorTask extends ActivityRunnable, VoidContextExecutorTask {
}
