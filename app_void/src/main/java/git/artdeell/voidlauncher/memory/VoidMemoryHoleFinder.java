package git.artdeell.voidlauncher.memory;

/** Finds the largest unmapped address interval below a caller-supplied address limit. */
public class VoidMemoryHoleFinder implements VoidProcessMapsParser.Callback {
    private long previousEnd;
    private long largestHole = -1;
    private final long addressingLimit;

    public VoidMemoryHoleFinder() {
        this(git.artdeell.voidlauncher.VoidArchitecture.getAddressSpaceLimit());
    }

    public VoidMemoryHoleFinder(long addressingLimit) {
        if (addressingLimit <= 0) throw new IllegalArgumentException("addressingLimit must be positive");
        this.addressingLimit = addressingLimit;
    }

    @Override
    public boolean process(long begin, long end, String wholeLine) {
        if (begin < 0 || end < begin) return true;
        if (begin >= addressingLimit) begin = addressingLimit;
        long holeSize = begin - previousEnd;
        if (holeSize > largestHole) largestHole = holeSize;
        if (begin == addressingLimit) return false;
        previousEnd = Math.min(end, addressingLimit);
        return true;
    }

    public long getLargestHole() {
        return largestHole;
    }
}
