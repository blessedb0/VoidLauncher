package git.artdeell.voidlauncher.runtime;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Builds the launcher's default JVM system properties without depending on Mojo Tools. */
public final class VoidJavaArgumentBuilder {
    private VoidJavaArgumentBuilder() {
    }

    public static List<String> build(String runtimeHome, List<String> userArguments,
                                     int ramAllocationMegabytes, File cacheDirectory,
                                     File nativeLibraryDirectory, File gameHome,
                                     File gameDirectory, File accountDirectory,
                                     String androidRelease, String timeZone,
                                     File resolverConfiguration) {
        if (userArguments == null) throw new IllegalArgumentException("userArguments == null");
        if (cacheDirectory == null || nativeLibraryDirectory == null || gameHome == null
                || gameDirectory == null || accountDirectory == null || resolverConfiguration == null) {
            throw new IllegalArgumentException("JVM argument paths must not be null");
        }

        userArguments.add(0, "-Xms" + ramAllocationMegabytes + "M");
        userArguments.add(0, "-Xmx" + ramAllocationMegabytes + "M");

        ArrayList<String> defaults = new ArrayList<>(20);
        defaults.add("-Djava.home=" + runtimeHome);
        defaults.add("-Djava.io.tmpdir=" + cacheDirectory.getAbsolutePath());
        defaults.add("-Djna.boot.library.path=" + nativeLibraryDirectory.getAbsolutePath());
        defaults.add("-Duser.home=" + gameHome.getAbsolutePath());
        defaults.add("-Duser.language=en");
        defaults.add("-Duser.country=US");
        defaults.add("-Dos.name=Linux");
        defaults.add("-Dos.version=Android-" + androidRelease);
        // Keep the historic property names while existing mod/runtime consumers migrate.
        defaults.add("-Dmojo.path.game=" + gameDirectory.getAbsolutePath());
        defaults.add("-Dmojo.path.account=" + accountDirectory.getAbsolutePath());
        defaults.add("-Duser.timezone=" + timeZone);
        defaults.add("-Dorg.lwjgl.vulkan.libname=libvulkan.so");
        defaults.add("-Dorg.lwjgl.spvc.libname=spirv-cross-c-shared");
        defaults.add("-Dorg.lwjgl.sdl.libname="
                + new File(nativeLibraryDirectory, "libSDL3.so").getAbsolutePath());
        defaults.add("-Dorg.lwjgl.system.allocator=system");
        defaults.add("-Dext.net.resolvPath=" + resolverConfiguration.getAbsolutePath());
        defaults.add("-Dlog4j2.formatMsgNoLookups=true");
        defaults.add("-Dfml.earlyprogresswindow=false");
        defaults.add("-Dloader.disable_forked_guis=true");
        defaults.add("-Djdk.lang.Process.launchMechanism=FORK");

        ArrayList<String> additionalArguments = new ArrayList<>(defaults.size());
        for (String argument : defaults) {
            int equals = argument.indexOf('=');
            if (equals < 0) continue;
            String propertyName = argument.substring(0, equals);
            String propertyAssignmentPrefix = propertyName + "=";
            boolean overridden = false;
            for (String userArgument : userArguments) {
                if (userArgument != null && (userArgument.equals(propertyName)
                        || userArgument.startsWith(propertyAssignmentPrefix))) {
                    overridden = true;
                    break;
                }
            }
            if (!overridden) additionalArguments.add(argument);
        }
        userArguments.addAll(additionalArguments);
        return userArguments;
    }
}
