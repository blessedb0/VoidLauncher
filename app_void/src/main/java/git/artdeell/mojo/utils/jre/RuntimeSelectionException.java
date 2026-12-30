package git.artdeell.mojo.utils.jre;

import git.artdeell.voidlauncher.errors.VoidRuntimeSelectionException;

/** @deprecated Use the VOID-owned runtime selection exception. */
@Deprecated
public class RuntimeSelectionException extends VoidRuntimeSelectionException {
    public static final int RUNTIME_STATE_INSTALLATION_FAILED =
            VoidRuntimeSelectionException.RUNTIME_STATE_INSTALLATION_FAILED;
    public static final int RUNTIME_STATE_SELECTION_FAILED =
            VoidRuntimeSelectionException.RUNTIME_STATE_SELECTION_FAILED;
    public static final int RUNTIME_STATE_INTERNAL_RUNTIME_MISSING =
            VoidRuntimeSelectionException.RUNTIME_STATE_INTERNAL_RUNTIME_MISSING;

    public RuntimeSelectionException(int runtimeState, int runtimeRequiredVersion) {
        super(runtimeState, runtimeRequiredVersion);
    }
}
