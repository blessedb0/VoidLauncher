package git.artdeell.voidlauncher.controls.model;

import git.artdeell.mojo.input.ControlData;
import git.artdeell.mojo.input.ControlDrawerData;
import git.artdeell.mojo.input.ControlJoystickData;
import git.artdeell.mojo.input.CustomControls;
import git.artdeell.mojo.input.LayoutBitmaps;

import android.graphics.Point;
import android.view.KeyEvent;

import com.google.gson.JsonSyntaxException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import git.artdeell.mojo.LwjglGlfwKeycode;
import git.artdeell.mojo.Tools;
import git.artdeell.voidlauncher.json.VoidJson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class VoidControlLayoutConverter {

    private static final int TARGET_VERSION = 9;

    public static CustomControls loadAndConvertIfNecessary(Point size, String jsonPath) throws IOException, JsonSyntaxException{
        File jsonFile = new File(jsonPath);
        LayoutBitmaps.ControlsContainer container = LayoutBitmaps.load(jsonFile);
        LayoutBitmaps layoutBitmaps = container.mLayoutZip;
        CustomControls controls = internalLoad(size, container.mControlsJson);
        if(controls == null) throw new IOException("Unsupported control layout version");
        controls.mLayoutBitmaps = layoutBitmaps;
        return controls;
    }

    public static CustomControls internalLoad(Point size, String jsonLayoutData) throws JsonSyntaxException {
        if (jsonLayoutData == null) {
            throw new JsonSyntaxException("Control layout data is null");
        }
        try {
            // Gson handles the current document schema without relying on Android's
            // org.json implementation. The legacy JSONObject path is limited to v1/v2.
            JsonElement root = JsonParser.parseString(jsonLayoutData);
            if (root == null || !root.isJsonObject()) {
                throw new JsonSyntaxException("Control layout root must be a JSON object");
            }
            JsonObject rootObject = root.getAsJsonObject();
            final int version;
            try {
                version = rootObject.has("version")
                        ? rootObject.get("version").getAsInt()
                        : 1;
            } catch (RuntimeException invalidVersion) {
                throw new JsonSyntaxException("Invalid control layout version", invalidVersion);
            }
            if (version == 1 || version == 2) {
                JSONObject legacyLayout = new JSONObject(jsonLayoutData);
                if (version == 1) {
                    // Fixed conversion, layout object is completely rebuilt.
                    return convertV1Layout(size, legacyLayout);
                }
                // Almost-fixed conversion due to data structure changes.
                return convertV2Layout(size, legacyLayout);
            }

            // On version 3 and above, the data structure is pretty much fixed. Changes were
            // only made to fix bugs or improve scalability.

            CustomControls layout = VoidJson.GSON.fromJson(jsonLayoutData, CustomControls.class);
            if (layout == null) throw new JsonSyntaxException("Control layout data is empty");
            if (layout.version < 3) {
                throw new JsonSyntaxException("Unsupported control layout version: " + layout.version);
            }
            VoidControlLayoutSanitizer.sanitizeLayout(layout);

            if(layout.version > TARGET_VERSION)
                throw new JsonSyntaxException("Layout version " +layout.version+ " is too new, only up to "+TARGET_VERSION +" is supported");

            if(layout.version == 3 || layout.version == 4 || layout.version == 5)
                convertV3_4Layout(layout);

            if(layout.version == 6 || layout.version == 7)
                convertV6_7Layout(layout);

            if(layout.version == 8)
                convertV8Layout(layout);

            // Version migrations can change dimensions and derived stroke widths.
            // Re-apply the policy after conversion so migrated values cannot bypass
            // the same bounds enforced on the incoming document.
            VoidControlLayoutSanitizer.sanitizeLayout(layout);
            return layout;


        } catch (JsonSyntaxException e) {
            throw e;
        } catch (JSONException | RuntimeException e) {
            throw new JsonSyntaxException("Failed to load the layout. Maybe it's corrupted?", e);
        }
    }


    /**
     * Normalize the layout to v8 from v6/7. An issue from the joystick height and position has to be fixed.
     * @param layout The layout object to upgrade
     */
    public static void convertV6_7Layout(CustomControls layout) {
        for (ControlJoystickData data : layout.mJoystickDataList) {
            if (data.getHeight() > data.getWidth()) {
                // Make the size square, adjust the dynamic position related to height
                float ratio = data.getHeight() / data.getWidth();

                data.dynamicX = data.dynamicX.replace("${height}", "(" + ratio + " * ${height})");
                data.dynamicY = data.dynamicY.replace("${height}", "(" + ratio + " * ${height})") +  " + (" + (ratio-1) + " * ${height})";

                data.setHeight(data.getWidth());
            }
        }
        layout.version = 8;
    }

    /**
     * Normalize the layout to v6 from v3/4: The stroke width is no longer dependant on the button size
     */
    private static void convertV3_4Layout(CustomControls layout) {
        for (ControlData data : layout.mControlDataList) {
            convertStrokeWidth(data);
        }

        for (ControlDrawerData data : layout.mDrawerDataList) {
            convertStrokeWidth(data.properties);
            for (ControlData subButtonData : data.buttonProperties) {
                convertStrokeWidth(subButtonData);
            }
        }
        layout.version = 6;
    }

    private static CustomControls convertV2Layout(Point size, JSONObject oldLayoutJson) throws JSONException {
        requireValidSize(size);
        CustomControls layout = VoidJson.GSON.fromJson(oldLayoutJson.toString(), CustomControls.class);
        if (layout == null) throw new JSONException("V2 control layout is empty");
        if (layout.mJoystickDataList == null) layout.mJoystickDataList = new ArrayList<>();
        if (!layout.mJoystickDataList.isEmpty()) {
            throw new JSONException("V2 control layouts cannot contain joystick data");
        }
        JSONArray layoutMainArray = oldLayoutJson.getJSONArray("mControlDataList");
        layout.mControlDataList = new ArrayList<>(layoutMainArray.length());
        for (int i = 0; i < layoutMainArray.length(); i++) {
            JSONObject button = layoutMainArray.getJSONObject(i);
            ControlData n_button = VoidJson.GSON.fromJson(button.toString(), ControlData.class);
            if (n_button == null) throw new JSONException("Control button is empty");
            if (!Tools.isValidString(n_button.dynamicX) && button.has("x")) {
                double buttonC = button.getDouble("x");
                double ratio = buttonC / size.x;
                n_button.dynamicX = ratio + " * ${screen_width}";
            }
            if (!Tools.isValidString(n_button.dynamicY) && button.has("y")) {
                double buttonC = button.getDouble("y");
                double ratio = buttonC / size.y;
                n_button.dynamicY = ratio + " * ${screen_height}";
            }
            convertKeycodes(n_button.keycodes);
            convertStrokeWidth(n_button);
            layout.mControlDataList.add(n_button);
        }
        JSONArray layoutDrawerArray = oldLayoutJson.getJSONArray("mDrawerDataList");
        layout.mDrawerDataList = new ArrayList<>();
        for (int i = 0; i < layoutDrawerArray.length(); i++) {
            JSONObject button = layoutDrawerArray.getJSONObject(i);
            JSONObject buttonProperties = button.getJSONObject("properties");
            ControlDrawerData n_button = VoidJson.GSON.fromJson(button.toString(), ControlDrawerData.class);
            if (n_button == null || n_button.properties == null) {
                throw new JSONException("Drawer properties are missing");
            }
            if (n_button.buttonProperties == null) n_button.buttonProperties = new ArrayList<>();
            if (!Tools.isValidString(n_button.properties.dynamicX) && buttonProperties.has("x")) {
                double buttonC = buttonProperties.getDouble("x");
                double ratio = buttonC / size.x;
                n_button.properties.dynamicX = ratio + " * ${screen_width}";
            }
            if (!Tools.isValidString(n_button.properties.dynamicY) && buttonProperties.has("y")) {
                double buttonC = buttonProperties.getDouble("y");
                double ratio = buttonC / size.y;
                n_button.properties.dynamicY = ratio + " * ${screen_height}";
            }

            convertKeycodes(n_button.properties.keycodes);
            convertStrokeWidth(n_button.properties);
            for (ControlData subButton : n_button.buttonProperties) {
                if (subButton == null) continue;
                convertKeycodes(subButton.keycodes);
                convertStrokeWidth(subButton);
            }
            layout.mDrawerDataList.add(n_button);
        }

        layout.version = 9;
        VoidControlLayoutSanitizer.sanitizeLayout(layout);
        return layout;
    }

    private static CustomControls convertV1Layout(Point size, JSONObject oldLayoutJson) throws JSONException {
        requireValidSize(size);
        CustomControls empty = new CustomControls();
        JSONArray layoutMainArray = oldLayoutJson.getJSONArray("mControlDataList");
        for (int i = 0; i < layoutMainArray.length(); i++) {
            JSONObject button = layoutMainArray.getJSONObject(i);
            ControlData n_button = new ControlData();
            int[] keycodes = new int[]{
                    KeyEvent.KEYCODE_UNKNOWN, KeyEvent.KEYCODE_UNKNOWN,
                    KeyEvent.KEYCODE_UNKNOWN, KeyEvent.KEYCODE_UNKNOWN
            };
            // v1 files may contain either dynamic formulas or legacy x/y
            // coordinates. Missing formula fields must not abort before the
            // coordinate fallback below can run.
            n_button.dynamicX = button.optString("dynamicX", "");
            n_button.dynamicY = button.optString("dynamicY", "");
            if (!Tools.isValidString(n_button.dynamicX) && button.has("x")) {
                double buttonC = button.getDouble("x");
                double ratio = buttonC / size.x;
                n_button.dynamicX = ratio + " * ${screen_width}";
            }
            if (!Tools.isValidString(n_button.dynamicY) && button.has("y")) {
                double buttonC = button.getDouble("y");
                double ratio = buttonC / size.y;
                n_button.dynamicY = ratio + " * ${screen_height}";
            }
            n_button.name = button.optString("name", "button");
            n_button.opacity = 1f - (button.optInt("transparency", 0) / 100f);
            n_button.passThruEnabled = button.optBoolean("passThruEnabled", false);
            n_button.isToggle = button.optBoolean("isToggle", false);
            n_button.setHeight(button.optInt("height", 50));
            n_button.setWidth(button.optInt("width", 50));
            n_button.bgColor = 0x4d000000;
            n_button.strokeWidth = 0;
            if (button.optBoolean("isRound", false)) {
                n_button.cornerRadius = 35f;
            }
            int next_idx = 0;
            if (button.optBoolean("holdShift", false)) {
                keycodes[next_idx] = KeyEvent.KEYCODE_SHIFT_LEFT;
                next_idx++;
            }
            if (button.optBoolean("holdCtrl", false)) {
                keycodes[next_idx] = KeyEvent.KEYCODE_CTRL_LEFT;
                next_idx++;
            }
            if (button.optBoolean("holdAlt", false)) {
                keycodes[next_idx] = KeyEvent.KEYCODE_ALT_LEFT;
                next_idx++;
            }
            keycodes[next_idx] = keyCodeFromGLFW(button.optInt("keycode", 0));
            n_button.keycodes = keycodes;
            empty.mControlDataList.add(n_button);
        }
        empty.scaledAt = (float) oldLayoutJson.optDouble("scaledAt", 100d);
        empty.version = 9;
        VoidControlLayoutSanitizer.sanitizeLayout(empty);
        return empty;
    }

    /**
     * Upgrade v8 layout to v9. Switched button keycodes from GLFW to Android
     */
    private static void convertV8Layout(CustomControls layout) {
        if(layout.mControlDataList != null){
            for(ControlData data : layout.mControlDataList){
                convertKeycodes(data.keycodes);
            }
        }
        if(layout.mDrawerDataList != null){
            for(ControlDrawerData drawerData : layout.mDrawerDataList){
                convertKeycodes(drawerData.properties.keycodes);
                if(drawerData.buttonProperties != null){
                    for(ControlData data : drawerData.buttonProperties){
                        convertKeycodes(data.keycodes);
                    }
                }
            }
        }
        if(layout.mJoystickDataList != null){
            for(ControlJoystickData data : layout.mJoystickDataList){
                convertKeycodes(data.keycodes);
            }
        }
        layout.version = 9;
    }

    static void convertKeycodes(int[] keycodes){
        if (keycodes == null) return;
        for(int i = 0; i < keycodes.length; i++){
            if(keycodes[i] > 0)
                keycodes[i] = keyCodeFromGLFW(keycodes[i]);
        }
    }


    private static void convertStrokeWidth(ControlData data) {
        data.strokeWidth = Tools.pxToDp(computeStrokeWidth(data.strokeWidth, data.getWidth(), data.getHeight()));
    }

    /**
     * Convert a size percentage into a px size, used by older layout versions
     */
    public static int computeStrokeWidth(float widthInPercent, float width, float height) {
        float maxSize = Math.max(width, height);
        return (int) ((maxSize / 2) * (widthInPercent / 100));
    }

    private static final Map<Integer, Integer> GLFW_TO_ANDROID_KEYCODES = createKeycodeMap();

    private static Map<Integer, Integer> createKeycodeMap() {
        Map<Integer, Integer> map = new HashMap<>();
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_SPACE, KeyEvent.KEYCODE_SPACE);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_APOSTROPHE, KeyEvent.KEYCODE_APOSTROPHE);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_COMMA, KeyEvent.KEYCODE_COMMA);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_MINUS, KeyEvent.KEYCODE_MINUS);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_PERIOD, KeyEvent.KEYCODE_PERIOD);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_SLASH, KeyEvent.KEYCODE_SLASH);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_0, KeyEvent.KEYCODE_0);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_1, KeyEvent.KEYCODE_1);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_2, KeyEvent.KEYCODE_2);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_3, KeyEvent.KEYCODE_3);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_4, KeyEvent.KEYCODE_4);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_5, KeyEvent.KEYCODE_5);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_6, KeyEvent.KEYCODE_6);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_7, KeyEvent.KEYCODE_7);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_8, KeyEvent.KEYCODE_8);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_9, KeyEvent.KEYCODE_9);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_SEMICOLON, KeyEvent.KEYCODE_SEMICOLON);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_EQUAL, KeyEvent.KEYCODE_EQUALS);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_A, KeyEvent.KEYCODE_A);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_B, KeyEvent.KEYCODE_B);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_C, KeyEvent.KEYCODE_C);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_D, KeyEvent.KEYCODE_D);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_E, KeyEvent.KEYCODE_E);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F, KeyEvent.KEYCODE_F);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_G, KeyEvent.KEYCODE_G);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_H, KeyEvent.KEYCODE_H);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_I, KeyEvent.KEYCODE_I);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_J, KeyEvent.KEYCODE_J);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_K, KeyEvent.KEYCODE_K);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_L, KeyEvent.KEYCODE_L);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_M, KeyEvent.KEYCODE_M);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_N, KeyEvent.KEYCODE_N);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_O, KeyEvent.KEYCODE_O);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_P, KeyEvent.KEYCODE_P);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_Q, KeyEvent.KEYCODE_Q);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_R, KeyEvent.KEYCODE_R);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_S, KeyEvent.KEYCODE_S);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_T, KeyEvent.KEYCODE_T);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_U, KeyEvent.KEYCODE_U);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_V, KeyEvent.KEYCODE_V);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_W, KeyEvent.KEYCODE_W);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_X, KeyEvent.KEYCODE_X);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_Y, KeyEvent.KEYCODE_Y);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_Z, KeyEvent.KEYCODE_Z);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_LEFT_BRACKET, KeyEvent.KEYCODE_LEFT_BRACKET);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_BACKSLASH, KeyEvent.KEYCODE_BACKSLASH);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_RIGHT_BRACKET, KeyEvent.KEYCODE_RIGHT_BRACKET);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_GRAVE_ACCENT, KeyEvent.KEYCODE_GRAVE);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_ESCAPE, KeyEvent.KEYCODE_ESCAPE);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_ENTER, KeyEvent.KEYCODE_ENTER);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_TAB, KeyEvent.KEYCODE_TAB);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_BACKSPACE, KeyEvent.KEYCODE_DEL);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_INSERT, KeyEvent.KEYCODE_INSERT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_DELETE, KeyEvent.KEYCODE_FORWARD_DEL);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_RIGHT, KeyEvent.KEYCODE_DPAD_RIGHT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_LEFT, KeyEvent.KEYCODE_DPAD_LEFT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_UP, KeyEvent.KEYCODE_DPAD_UP);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_DOWN, KeyEvent.KEYCODE_DPAD_DOWN);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_PAGE_UP, KeyEvent.KEYCODE_PAGE_UP);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_PAGE_DOWN, KeyEvent.KEYCODE_PAGE_DOWN);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_HOME, KeyEvent.KEYCODE_MOVE_HOME);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_END, KeyEvent.KEYCODE_MOVE_END);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_CAPS_LOCK, KeyEvent.KEYCODE_CAPS_LOCK);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_SCROLL_LOCK, KeyEvent.KEYCODE_SCROLL_LOCK);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_NUM_LOCK, KeyEvent.KEYCODE_NUM_LOCK);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_PRINT_SCREEN, KeyEvent.KEYCODE_SYSRQ);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_PAUSE, KeyEvent.KEYCODE_BREAK);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F1, KeyEvent.KEYCODE_F1);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F2, KeyEvent.KEYCODE_F2);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F3, KeyEvent.KEYCODE_F3);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F4, KeyEvent.KEYCODE_F4);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F5, KeyEvent.KEYCODE_F5);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F6, KeyEvent.KEYCODE_F6);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F7, KeyEvent.KEYCODE_F7);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F8, KeyEvent.KEYCODE_F8);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F9, KeyEvent.KEYCODE_F9);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F10, KeyEvent.KEYCODE_F10);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F11, KeyEvent.KEYCODE_F11);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_F12, KeyEvent.KEYCODE_F12);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_0, KeyEvent.KEYCODE_NUMPAD_0);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_1, KeyEvent.KEYCODE_NUMPAD_1);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_2, KeyEvent.KEYCODE_NUMPAD_2);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_3, KeyEvent.KEYCODE_NUMPAD_3);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_4, KeyEvent.KEYCODE_NUMPAD_4);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_5, KeyEvent.KEYCODE_NUMPAD_5);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_6, KeyEvent.KEYCODE_NUMPAD_6);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_7, KeyEvent.KEYCODE_NUMPAD_7);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_8, KeyEvent.KEYCODE_NUMPAD_8);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_9, KeyEvent.KEYCODE_NUMPAD_9);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_DECIMAL, KeyEvent.KEYCODE_NUMPAD_DOT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_DIVIDE, KeyEvent.KEYCODE_NUMPAD_DIVIDE);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_SUBTRACT, KeyEvent.KEYCODE_NUMPAD_SUBTRACT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_ADD, KeyEvent.KEYCODE_NUMPAD_ADD);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_KP_EQUAL, KeyEvent.KEYCODE_NUMPAD_EQUALS);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_LEFT_SHIFT, KeyEvent.KEYCODE_SHIFT_LEFT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_LEFT_CONTROL, KeyEvent.KEYCODE_CTRL_LEFT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_LEFT_ALT, KeyEvent.KEYCODE_ALT_LEFT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_RIGHT_SHIFT, KeyEvent.KEYCODE_SHIFT_RIGHT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_RIGHT_CONTROL, KeyEvent.KEYCODE_CTRL_RIGHT);
        map.put((int) LwjglGlfwKeycode.GLFW_KEY_RIGHT_ALT, KeyEvent.KEYCODE_ALT_RIGHT);
        return Collections.unmodifiableMap(map);
    }

    static int keyCodeFromGLFW(int keycode) {
        Integer androidKeycode = GLFW_TO_ANDROID_KEYCODES.get(keycode);
        return androidKeycode == null ? KeyEvent.KEYCODE_UNKNOWN : androidKeycode;
    }

    private static void requireValidSize(Point size) throws JSONException {
        if (size == null || size.x <= 0 || size.y <= 0) {
            throw new JSONException("A positive control-layout viewport is required");
        }
    }
}
