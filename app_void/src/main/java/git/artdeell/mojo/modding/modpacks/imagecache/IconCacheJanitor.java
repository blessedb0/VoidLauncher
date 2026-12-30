package git.artdeell.mojo.modding.modpacks.imagecache;

/** @deprecated Use the VOID-owned icon cache janitor. */
@Deprecated
public class IconCacheJanitor implements Runnable {
    public static final long CACHE_SIZE_LIMIT =
            git.artdeell.voidlauncher.cache.VoidIconCacheJanitor.CACHE_SIZE_LIMIT;
    public static final long CACHE_BRINGDOWN =
            git.artdeell.voidlauncher.cache.VoidIconCacheJanitor.CACHE_BRINGDOWN;

    private IconCacheJanitor() {
    }

    @Override
    public void run() {
        git.artdeell.voidlauncher.cache.VoidIconCacheJanitor.runJanitor();
    }

    public static void runJanitor() {
        git.artdeell.voidlauncher.cache.VoidIconCacheJanitor.runJanitor();
    }

    public static void waitForJanitorToFinish() {
        git.artdeell.voidlauncher.cache.VoidIconCacheJanitor.waitForJanitorToFinish();
    }
}
