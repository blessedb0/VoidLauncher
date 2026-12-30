package git.artdeell.mojo.utils;

import git.artdeell.voidlauncher.input.VoidKeycodeMapper;

/** @deprecated Use the VOID-owned Android keycode mapper. */
@Deprecated
public final class KeycodeUtils {
    private KeycodeUtils() {
    }

    public static String[] generateKeyName() {
        return VoidKeycodeMapper.generateKeyNames();
    }

    public static void execKeyIndex(int index) {
        VoidKeycodeMapper.executeKeyIndex(index);
    }

    public static int getValueByIndex(int index) {
        return VoidKeycodeMapper.getValueByIndex(index);
    }

    public static int getIndexByValue(int keyCode) {
        return VoidKeycodeMapper.getIndexByValue(keyCode);
    }
}
