package git.artdeell.mojo.utils.jre;

import android.content.Context;

import git.artdeell.voidlauncher.runtime.VoidJvmController;
import git.artdeell.voidlauncher.runtime.VoidRuntimeDescriptor;

import java.io.File;
import java.util.List;

/**
 * Source-compatible adapter for the historical Mojo JavaRunner API.
 * New launcher code must use {@link VoidJvmController}.
 */
@Deprecated
public final class JavaRunner {
    private JavaRunner() { }

    @Deprecated
    public static File findVmPath(File runtimeHomeDir, String runtimeArch) {
        return VoidJvmController.findVmPath(runtimeHomeDir, runtimeArch);
    }

    @Deprecated
    public static void startJvm(VoidRuntimeDescriptor runtime, List<String> vmArgs,
                                List<String> classpathEntries, String mainClass,
                                List<String> applicationArgs) throws VMLoadException {
        VoidJvmController.startJvm(runtime, vmArgs, classpathEntries, mainClass, applicationArgs);
    }

    @Deprecated
    public static long nativeTransferArguments(String[] args) {
        return VoidJvmController.nativeTransferArguments(args);
    }

    @Deprecated
    public static void nativeFreeArguments(long args) {
        VoidJvmController.nativeFreeArguments(args);
    }

    @Deprecated
    public static boolean nativeLoadJVM(String vmPath, long javaArgsL, String mainClass,
                                        long appArgsL, boolean hasJavaAgents)
            throws VMLoadException {
        return VoidJvmController.nativeLoadJVM(
                vmPath, javaArgsL, mainClass, appArgsL, hasJavaAgents);
    }

    @Deprecated
    public static void nativeSetupExit(Context context) {
        VoidJvmController.nativeSetupExit(context);
    }
}
