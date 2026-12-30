package git.artdeell.mojo.utils.memory;

import git.artdeell.voidlauncher.memory.VoidProcessMapsParser;

/** @deprecated Use the VOID-owned process maps parser. */
@Deprecated
public class SelfMapsParser extends VoidProcessMapsParser {
    public SelfMapsParser(Callback callback) {
        super(callback);
    }

    public interface Callback extends VoidProcessMapsParser.Callback {
    }
}
