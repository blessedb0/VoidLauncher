package git.artdeell.voidlauncher.minecraft;

import androidx.annotation.NonNull;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/** VOID-owned Maven coordinate parser and path resolver. */
public class VoidMavenCoordinate {
    public final String provider;
    public final String module;
    public final String version;
    public final String extra;

    public VoidMavenCoordinate(String provider, String module, String version, String extra) {
        this.provider = provider;
        this.module = module;
        this.version = version;
        this.extra = extra;
    }

    public VoidMavenCoordinate(String provider, String module, String version) {
        this(provider, module, version, null);
    }

    public VoidMavenCoordinate(String provider, String module) {
        this(provider, module, null);
    }

    public static VoidMavenCoordinate parse(String coordinate) {
        String[] components = new String[4];
        int start = 0;
        int end = coordinate.indexOf(':');
        int componentIndex = 0;

        while (end != -1 && componentIndex < 3) {
            components[componentIndex] = coordinate.substring(start, end);
            start = end + 1;
            end = coordinate.indexOf(':', start);
            componentIndex++;
        }
        components[componentIndex] = coordinate.substring(start);

        if (componentIndex < 2) {
            throw new IllegalArgumentException("Not a valid Maven coordinate");
        }

        String resolvedVersion = components[2];
        if ("*".equals(resolvedVersion)) resolvedVersion = null;
        return new VoidMavenCoordinate(components[0], components[1], resolvedVersion, components[3]);
    }

    public VoidMavenCoordinate anyVersion() {
        return new VoidMavenCoordinate(provider, module, null, extra);
    }

    public boolean isAnyVersion() {
        return version == null;
    }

    public String toPath(String suffix, @NotNull String fileExtension) {
        StringBuilder path = new StringBuilder()
                .append(provider.replace('.', '/'))
                .append('/').append(module)
                .append('/').append(version)
                .append('/').append(module).append('-').append(version);
        if (extra != null) path.append('-').append(extra.replace(':', '-'));
        if (suffix != null) path.append('-').append(suffix);
        return path.append(fileExtension).toString();
    }

    public String toPath(String suffix) {
        return toPath(suffix, ".jar");
    }

    public String toPath() {
        return toPath(null, ".jar");
    }

    @NonNull
    @Override
    public String toString() {
        String resolvedVersion = version != null ? version : "*";
        StringBuilder coordinate = new StringBuilder()
                .append(provider).append(':').append(module).append(':').append(resolvedVersion);
        if (extra != null) coordinate.append(':').append(extra);
        return coordinate.toString();
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof VoidMavenCoordinate)) return false;
        VoidMavenCoordinate other = (VoidMavenCoordinate) object;
        return Objects.equals(provider, other.provider)
                && Objects.equals(module, other.module)
                && Objects.equals(version, other.version)
                && Objects.equals(extra, other.extra);
    }

    @Override
    public int hashCode() {
        return Objects.hash(provider, module, version, extra);
    }
}
