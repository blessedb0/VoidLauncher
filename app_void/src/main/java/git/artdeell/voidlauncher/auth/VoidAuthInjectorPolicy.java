package git.artdeell.voidlauncher.auth;

/** VOID-owned policy for optional authentication-injector availability probes. */
public final class VoidAuthInjectorPolicy {
    private VoidAuthInjectorPolicy() { }

    /**
     * A completed negative probe may select the local fallback. A null result means the
     * probe timed out or was not run; it must preserve the user's configured provider.
     */
    public static boolean shouldFallbackToLocal(Boolean injectorAvailable) {
        return Boolean.FALSE.equals(injectorAvailable);
    }
}
