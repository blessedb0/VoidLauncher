package git.artdeell.voidlauncher.memory;

import android.app.ActivityManager;
import android.content.Context;

/** VOID-owned Android memory and address-space measurements. */
public final class VoidDeviceMemory {
    private static final long BYTES_PER_MEGABYTE = 1024L * 1024L;

    private VoidDeviceMemory() {
    }

    public static int getTotalMemoryMegabytes(Context context) {
        ActivityManager.MemoryInfo memoryInfo = getMemoryInfo(context);
        return memoryInfo == null ? -1 : toMegabytes(memoryInfo.totalMem);
    }

    public static int getAvailableMemoryMegabytes(Context context) {
        ActivityManager.MemoryInfo memoryInfo = getMemoryInfo(context);
        return memoryInfo == null ? -1 : toMegabytes(memoryInfo.availMem);
    }

    public static int getLargestContiguousAddressSpaceMegabytes() {
        try {
            VoidMemoryHoleFinder finder = new VoidMemoryHoleFinder();
            new VoidProcessMapsParser(finder).run();
            long largestHole = finder.getLargestHole();
            return largestHole < 0 ? -1 : toMegabytes(largestHole);
        } catch (Exception exception) {
            return -1;
        }
    }

    private static ActivityManager.MemoryInfo getMemoryInfo(Context context) {
        if (context == null) return null;
        Object service = context.getSystemService(Context.ACTIVITY_SERVICE);
        if (!(service instanceof ActivityManager)) return null;
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        ((ActivityManager) service).getMemoryInfo(memoryInfo);
        return memoryInfo;
    }

    private static int toMegabytes(long bytes) {
        long megabytes = bytes / BYTES_PER_MEGABYTE;
        return megabytes > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) megabytes;
    }
}
