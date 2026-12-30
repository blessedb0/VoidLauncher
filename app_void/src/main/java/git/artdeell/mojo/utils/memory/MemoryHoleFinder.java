package git.artdeell.mojo.utils.memory;

/** @deprecated Use the VOID-owned memory hole finder. */
@Deprecated
public class MemoryHoleFinder extends git.artdeell.voidlauncher.memory.VoidMemoryHoleFinder
        implements SelfMapsParser.Callback {
    public MemoryHoleFinder() {
        super();
    }
}
