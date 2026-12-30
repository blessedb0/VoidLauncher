package git.artdeell.mojo.utils.maven;

import git.artdeell.voidlauncher.minecraft.VoidMavenCoordinate;

/** @deprecated Use the VOID-owned Maven coordinate model. */
@Deprecated
public class MavenName extends VoidMavenCoordinate {
    public MavenName(String provider, String module, String version, String extra) {
        super(provider, module, version, extra);
    }

    public MavenName(String provider, String module, String version) {
        super(provider, module, version);
    }

    public MavenName(String provider, String module) {
        super(provider, module);
    }

    public static MavenName parse(String coordinate) {
        VoidMavenCoordinate parsed = VoidMavenCoordinate.parse(coordinate);
        return new MavenName(parsed.provider, parsed.module, parsed.version, parsed.extra);
    }

    @Override
    public MavenName anyVersion() {
        return new MavenName(provider, module, null, extra);
    }
}
