package git.artdeell.voidlauncher.locale;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import androidx.preference.PreferenceManager;

import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;

import java.util.Locale;

/** VOID-owned locale selection and Android configuration application. */
public final class VoidLocaleManager {
    private VoidLocaleManager() {
    }

    public static ContextWrapper setLocale(Context context) {
        if (VoidLauncherPreferences.DEFAULT_PREF == null) {
            VoidLauncherPreferences.DEFAULT_PREF = PreferenceManager.getDefaultSharedPreferences(context);
            // Storage paths are not initialized yet; read only the early locale preference.
            VoidLauncherPreferences.PREF_FORCE_ENGLISH =
                    VoidLauncherPreferences.DEFAULT_PREF.getBoolean("force_english", false);
        }

        if (VoidLauncherPreferences.PREF_FORCE_ENGLISH) {
            Resources resources = context.getResources();
            Configuration configuration = resources.getConfiguration();
            configuration.setLocale(Locale.ENGLISH);
            Locale.setDefault(Locale.ENGLISH);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                LocaleList locales = new LocaleList(Locale.ENGLISH);
                LocaleList.setDefault(locales);
                configuration.setLocales(locales);
            }
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                context = context.createConfigurationContext(configuration);
            }
        }
        return new ContextWrapper(context);
    }
}
