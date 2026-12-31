package git.artdeell.voidlauncher.errors;

import android.content.Context;

import androidx.annotation.NonNull;

import git.artdeell.mojo.R;

/** VOID-owned error contract for embedded Java runtime initialization. */
public final class VoidRuntimeLoadException extends Exception {
    private final int loadStage;
    private final int errorCode;

    public VoidRuntimeLoadException(String errorInfo, int loadStage, int errorCode) {
        this(errorInfo, loadStage, errorCode, null);
    }

    public VoidRuntimeLoadException(String errorInfo, int loadStage, int errorCode,
                                    Throwable cause) {
        super(errorInfo, cause);
        this.loadStage = loadStage;
        this.errorCode = errorCode;
    }

    public int getLoadStage() {
        return loadStage;
    }

    public int getErrorCode() {
        return errorCode;
    }

    private static int getLoadStageResource(int loadStage) {
        switch (loadStage) {
            case -1: return R.string.vml_err_nomem;
            case 0: return R.string.vml_fail_load_runtime;
            case 1: return R.string.vml_fail_create_runtime;
            case 2: return R.string.vml_fail_find_hooks_native;
            case 3: return R.string.vml_fail_find_hooks;
            case 4: return R.string.vml_fail_insert_hooks;
            case 5: return R.string.vml_fail_load_classpath;
            case 6: return R.string.vml_fail_run_main;
            default: return R.string.vml_huh;
        }
    }

    private static int getErrorCodeResource(int errorCode) {
        switch (errorCode) {
            case 0: return R.string.vml_err_ok;
            case -2: return R.string.vml_err_detached;
            case -3: return R.string.vml_err_version;
            case -4: return R.string.vml_err_nomem;
            case -5: return R.string.vml_err_exists;
            case -6: return R.string.vml_err_inval;
            case -1:
            default: return R.string.vml_err_unknown;
        }
    }

    @NonNull
    public String toString(Context context) {
        int stageResource = getLoadStageResource(loadStage);
        switch (loadStage) {
            case 0:
                return context.getString(stageResource, getMessage());
            case 1:
            case 4:
                return context.getString(stageResource,
                        context.getString(getErrorCodeResource(errorCode)));
            default:
                return context.getString(stageResource);
        }
    }
}
