package git.artdeell.voidlauncher.controls.model;

import git.artdeell.mojo.input.ControlData;
import git.artdeell.mojo.input.ControlDrawerData;
import git.artdeell.mojo.input.CustomControls;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** VOID-owned validation and normalization for the persisted control-layout model. */
public final class VoidControlLayoutSanitizer {
    private VoidControlLayoutSanitizer() { }

    private static final int MAX_FORMULA_LENGTH = 512;
    private static final int MAX_CONTROL_ENTRIES = 256;
    private static final int MAX_DRAWER_ENTRIES = 64;
    private static final int MAX_JOYSTICK_ENTRIES = 16;
    private static final int MAX_DRAWER_BUTTONS = 64;
    private static final float MAX_CONTROL_DIMENSION_PX = 32768f;
    private static final float MAX_STROKE_WIDTH_DP = 128f;

    private static boolean isValidFormula(String formula) {
        return formula != null && !formula.trim().isEmpty()
                && formula.length() <= MAX_FORMULA_LENGTH
                && !formula.contains("Infinity") && !formula.contains("NaN");
    }

    private static boolean isFinite(float value) {
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }

    private static boolean isFinitePositive(float value) {
        return isFinite(value) && value > 0f;
    }

    static boolean isSaneProperties(int[] keycodes, float width, float height,
                                    float opacity, float strokeWidth, float cornerRadius,
                                    String dynamicX, String dynamicY) {
        if (keycodes == null || keycodes.length != 4
                || !isFinitePositive(width) || !isFinitePositive(height)
                || width > MAX_CONTROL_DIMENSION_PX || height > MAX_CONTROL_DIMENSION_PX) {
            return false;
        }
        if (!isFinite(opacity) || opacity < 0f || opacity > 1f
                || !isFinite(strokeWidth) || strokeWidth < 0f || strokeWidth > MAX_STROKE_WIDTH_DP
                || !isFinite(cornerRadius) || cornerRadius < 0f || cornerRadius > 100f) {
            return false;
        }
        return isValidFormula(dynamicX) && isValidFormula(dynamicY);
    }

    private static boolean isSaneData(ControlData controlData) {
        if (controlData == null || controlData.keycodes == null
                || controlData.keycodes.length != 4) return false;
        if (!isFinite(controlData.opacity) || controlData.opacity < 0f || controlData.opacity > 1f
                || !isFinite(controlData.strokeWidth) || controlData.strokeWidth < 0f
                || !isFinite(controlData.cornerRadius)
                || controlData.cornerRadius < 0f || controlData.cornerRadius > 100f) {
            return false;
        }
        return isSaneProperties(controlData.keycodes, controlData.getWidth(),
                controlData.getHeight(), controlData.opacity, controlData.strokeWidth,
                controlData.cornerRadius, controlData.dynamicX, controlData.dynamicY);
    }

    static boolean isValidDrawerOrientation(ControlDrawerData.Orientation orientation) {
        return orientation != null;
    }

    private static boolean checkEntry(Object entry) {
        if (entry == null) return false;
        if (entry instanceof ControlData) {
            return isSaneData((ControlData) entry);
        }
        if (entry instanceof ControlDrawerData) {
            ControlDrawerData drawerData = (ControlDrawerData) entry;
            if (!isSaneData(drawerData.properties)) return false;
            if (!isValidDrawerOrientation(drawerData.orientation)) {
                drawerData.orientation = ControlDrawerData.Orientation.LEFT;
            }
            if (drawerData.buttonProperties == null) {
                drawerData.buttonProperties = new ArrayList<>();
            }
            sanitizeList(drawerData.buttonProperties);
            trimList(drawerData.buttonProperties, MAX_DRAWER_BUTTONS);
            return true;
        }
        return false;
    }

    private static boolean sanitizeList(List<?> entries) {
        if (entries == null) return false;
        boolean changed = false;
        Iterator<?> iterator = entries.iterator();
        while (iterator.hasNext()) {
            if (!checkEntry(iterator.next())) {
                changed = true;
                iterator.remove();
            }
        }
        return changed;
    }

    static boolean trimList(List<?> entries, int maximum) {
        if (entries == null || maximum < 0) return false;
        boolean changed = false;
        while (entries.size() > maximum) {
            entries.remove(entries.size() - 1);
            changed = true;
        }
        return changed;
    }

    public static boolean sanitizeLayout(CustomControls controls) {
        if (controls == null) return false;
        boolean changed = false;
        if (controls.mControlDataList == null) {
            controls.mControlDataList = new ArrayList<>();
            changed = true;
        }
        if (controls.mDrawerDataList == null) {
            controls.mDrawerDataList = new ArrayList<>();
            changed = true;
        }
        if (controls.mJoystickDataList == null) {
            controls.mJoystickDataList = new ArrayList<>();
            changed = true;
        }
        if (sanitizeList(controls.mControlDataList)) changed = true;
        if (sanitizeList(controls.mDrawerDataList)) changed = true;
        if (sanitizeList(controls.mJoystickDataList)) changed = true;
        if (trimList(controls.mControlDataList, MAX_CONTROL_ENTRIES)) changed = true;
        if (trimList(controls.mDrawerDataList, MAX_DRAWER_ENTRIES)) changed = true;
        if (trimList(controls.mJoystickDataList, MAX_JOYSTICK_ENTRIES)) changed = true;
        return changed;
    }
}
