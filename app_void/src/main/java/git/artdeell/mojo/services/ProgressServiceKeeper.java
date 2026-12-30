package git.artdeell.mojo.services;

import android.content.Context;

import git.artdeell.voidlauncher.progress.VoidProgressServiceKeeper;

/** @deprecated Use the VOID-owned progress service keeper. */
@Deprecated
public class ProgressServiceKeeper extends VoidProgressServiceKeeper {
    public ProgressServiceKeeper(Context context) {
        super(context);
    }
}
