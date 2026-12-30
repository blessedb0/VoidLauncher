package git.artdeell.voidlauncher.device;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;

/** VOID-owned hardware capability checks. */
public final class VoidDeviceCapabilities {
    private VoidDeviceCapabilities() {
    }

    public static boolean hasGyroscope(Context context) {
        if (context == null) return false;
        Object service = context.getSystemService(Context.SENSOR_SERVICE);
        if (!(service instanceof SensorManager)) return false;
        return ((SensorManager) service).getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null;
    }
}
