package git.artdeell.voidlauncher.ui.auth;

import git.artdeell.voidlauncher.auth.AuthType;

/** Direct activity contract for authentication flows; no global event-bus keys are needed. */
public interface VoidAuthenticationHost {
    void onAuthorizationCode(AuthType authType, String authorizationResult);
    boolean onLocalAccountRequested(String username);
    void onAuthenticationMethodRequested();
}
