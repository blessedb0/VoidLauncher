package git.artdeell.voidlauncher.runtime;

import java.io.File;
import java.util.List;

/** Builds AWT compatibility arguments for the bundled CacioCavallo distributions. */
public final class VoidCacioArguments {
    private VoidCacioArguments() {
    }

    public static boolean append(List<String> arguments, boolean java8,
                                 File gameHome, int canvasWidth, int canvasHeight) {
        if (arguments == null) throw new IllegalArgumentException("arguments == null");
        if (gameHome == null) throw new IllegalArgumentException("gameHome == null");

        arguments.add("-Djava.awt.headless=false");
        arguments.add("-Dcacio.managed.screensize=" + canvasWidth + "x" + canvasHeight);
        arguments.add("-Dcacio.font.fontmanager=sun.awt.X11FontManager");
        arguments.add("-Dcacio.font.fontscaler=sun.font.FreetypeFontScaler");
        arguments.add("-Dswing.defaultlaf=javax.swing.plaf.metal.MetalLookAndFeel");

        if (java8) {
            arguments.add("-Dawt.toolkit=net.java.openjdk.cacio.ctc.CTCToolkit");
            arguments.add("-Djava.awt.graphicsenv=net.java.openjdk.cacio.ctc.CTCGraphicsEnvironment");
            arguments.add(createJava8Classpath(gameHome).toString());
            return false;
        }

        File agentDirectory = new File(gameHome, "caciocavallo17");
        File[] jars = agentDirectory.listFiles((file, name) -> name.endsWith(".jar"));
        if (jars == null || jars.length == 0) return false;

        arguments.add("-javaagent:" + jars[0].getAbsolutePath());
        arguments.add("-Dawt.toolkit=com.github.caciocavallosilano.cacio.ctc.CTCToolkit");
        arguments.add("-Djava.awt.graphicsenv=com.github.caciocavallosilano.cacio.ctc.CTCGraphicsEnvironment");
        arguments.add("--add-exports=java.desktop/java.awt=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/java.awt.peer=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/sun.awt.image=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/sun.java2d=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/java.awt.dnd.peer=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/sun.awt=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/sun.awt.event=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/sun.awt.datatransfer=ALL-UNNAMED");
        arguments.add("--add-exports=java.desktop/sun.font=ALL-UNNAMED");
        arguments.add("--add-exports=java.base/sun.security.action=ALL-UNNAMED");
        arguments.add("--add-opens=java.base/java.util=ALL-UNNAMED");
        arguments.add("--add-opens=java.desktop/java.awt=ALL-UNNAMED");
        arguments.add("--add-opens=java.desktop/sun.font=ALL-UNNAMED");
        arguments.add("--add-opens=java.desktop/sun.java2d=ALL-UNNAMED");
        arguments.add("--add-opens=java.base/java.lang.reflect=ALL-UNNAMED");
        return true;
    }

    private static StringBuilder createJava8Classpath(File gameHome) {
        StringBuilder classpath = new StringBuilder("-Xbootclasspath/p");
        File cacioDirectory = new File(gameHome, "caciocavallo");
        File[] files = cacioDirectory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().endsWith(".jar")) {
                    classpath.append(':').append(file.getAbsolutePath());
                }
            }
        }
        return classpath;
    }
}
