package git.artdeell.voidlauncher.navigation;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import git.artdeell.mojo.R;

/** VOID-owned fragment navigation primitives for the launcher activity. */
public final class VoidNavigation {
    private VoidNavigation() {
    }

    public static void swapFragment(FragmentActivity activity,
                                    Class<? extends Fragment> fragmentClass,
                                    @Nullable String fragmentTag,
                                    @Nullable Bundle arguments) {
        activity.getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .addToBackStack(fragmentClass.getName())
                .replace(R.id.container_fragment, fragmentClass, arguments, fragmentTag)
                .commit();
    }

    public static void backToMainMenu(FragmentActivity activity) {
        activity.getSupportFragmentManager().popBackStack(
                null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    }

    public static void removeCurrentFragment(FragmentActivity activity) {
        activity.getSupportFragmentManager().popBackStack();
    }
}
