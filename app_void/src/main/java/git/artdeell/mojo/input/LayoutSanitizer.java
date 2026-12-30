package git.artdeell.mojo.input;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class LayoutSanitizer {

    private static boolean isValidFormula(String formula) {
        return formula != null && !formula.trim().isEmpty()
                && !formula.contains("Infinity") && !formula.contains("NaN");
    }

    private static boolean isSaneData(ControlData controlData) {
        if (controlData == null || controlData.keycodes == null) return false;
        float width = controlData.getWidth();
        float height = controlData.getHeight();
        if (Float.isNaN(width) || Float.isInfinite(width) || width <= 0f
                || Float.isNaN(height) || Float.isInfinite(height) || height <= 0f) {
            return false;
        }
        return isValidFormula(controlData.dynamicX) && isValidFormula(controlData.dynamicY);
    }

    private static boolean checkEntry(Object entry) {
        if (entry == null) return false;
        if (entry instanceof ControlData) {
            return isSaneData((ControlData) entry);
        } else if (entry instanceof ControlDrawerData) {
            ControlDrawerData drawerData = (ControlDrawerData) entry;
            if (!isSaneData(drawerData.properties)) return false;
            if (drawerData.buttonProperties == null) {
                drawerData.buttonProperties = new ArrayList<>();
            }
            sanitizeList(drawerData.buttonProperties);
            return true;
        }
        // Malformed or unknown entries are discarded rather than crashing layout loading.
        return false;
    }

    private static boolean sanitizeList(List<?> controlDataList) {
        if (controlDataList == null) return false;
        boolean madeChanges = false;
        Iterator<?> iterator = controlDataList.iterator();
        while (iterator.hasNext()) {
            if (!checkEntry(iterator.next())) {
                madeChanges = true;
                iterator.remove();
            }
        }
        return madeChanges;
    }

    /**
     * Check all buttons in a control layout and ensure they contain values valid enough
     * to be displayed. Missing collections are restored as empty lists for compatibility.
     *
     * @param controls the original control layout.
     * @return whether the sanitization process made any changes to the layout
     */
    public static boolean sanitizeLayout(CustomControls controls) {
        if (controls == null) return false;
        boolean madeChanges = false;
        if (controls.mControlDataList == null) {
            controls.mControlDataList = new ArrayList<>();
            madeChanges = true;
        }
        if (controls.mDrawerDataList == null) {
            controls.mDrawerDataList = new ArrayList<>();
            madeChanges = true;
        }
        if (controls.mJoystickDataList == null) {
            controls.mJoystickDataList = new ArrayList<>();
            madeChanges = true;
        }
        if (sanitizeList(controls.mControlDataList)) madeChanges = true;
        if (sanitizeList(controls.mDrawerDataList)) madeChanges = true;
        if (sanitizeList(controls.mJoystickDataList)) madeChanges = true;
        return madeChanges;
    }
}
