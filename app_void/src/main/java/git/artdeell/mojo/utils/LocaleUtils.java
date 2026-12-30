package git.artdeell.mojo.utils;

import android.content.Context;
import android.content.ContextWrapper;

import git.artdeell.voidlauncher.locale.VoidLocaleManager;

/** @deprecated Use the VOID-owned locale manager. */
@Deprecated
public class LocaleUtils extends ContextWrapper {
    public LocaleUtils(Context base) {
        super(base);
    }

    public static ContextWrapper setLocale(Context context) {
        return new LocaleUtils(VoidLocaleManager.setLocale(context));
    }
}
