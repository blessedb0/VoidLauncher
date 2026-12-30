package git.artdeell.voidlauncher.runtime;

import java.io.File;

/** Resolves the platform-specific HotSpot VM library inside an installed runtime. */
public final class VoidJavaVmLocator {
    private VoidJavaVmLocator() {
    }

    public static File findVmPath(File runtimeHome, String runtimeArchitecture) {
        if (runtimeHome == null || !runtimeHome.isDirectory()) return null;
        File generic = findVmForArchitecture(runtimeHome, null);
        if (generic != null) return generic;
        if (runtimeArchitecture == null) return null;

        if ("i386".equals(runtimeArchitecture)
                || "i486".equals(runtimeArchitecture)
                || "i586".equals(runtimeArchitecture)) {
            File vm = findVmForArchitecture(runtimeHome, "i386");
            if (vm == null) vm = findVmForArchitecture(runtimeHome, "i486");
            if (vm == null) vm = findVmForArchitecture(runtimeHome, "i586");
            return vm;
        }
        return findVmForArchitecture(runtimeHome, runtimeArchitecture);
    }

    private static File findVmForArchitecture(File runtimeHome, String architecture) {
        File server = getVmPath(runtimeHome, architecture, "server");
        if (server.isFile()) return server;
        File client = getVmPath(runtimeHome, architecture, "client");
        return client.isFile() ? client : null;
    }

    private static File getVmPath(File runtimeHome, String architecture, String flavor) {
        if (architecture != null) {
            return new File(runtimeHome, "lib/" + architecture + "/" + flavor + "/libjvm.so");
        }
        return new File(runtimeHome, "lib/" + flavor + "/libjvm.so");
    }
}
