package git.artdeell.voidlauncher.notifications;

import android.app.PendingIntent;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidNotificationManagerTest {
    @Test
    public void updateCurrentIsAlwaysEnabled() {
        assertTrue((VoidNotificationManager.pendingIntentFlagsForApi(22)
                & PendingIntent.FLAG_UPDATE_CURRENT) != 0);
        assertTrue((VoidNotificationManager.pendingIntentFlagsForApi(35)
                & PendingIntent.FLAG_UPDATE_CURRENT) != 0);
    }

    @Test
    public void immutableFlagStartsAtMarshmallow() {
        assertFalse((VoidNotificationManager.pendingIntentFlagsForApi(22)
                & PendingIntent.FLAG_IMMUTABLE) != 0);
        assertTrue((VoidNotificationManager.pendingIntentFlagsForApi(23)
                & PendingIntent.FLAG_IMMUTABLE) != 0);
    }

    @Test
    public void flagsContainNoUnexpectedBits() {
        assertEquals(PendingIntent.FLAG_UPDATE_CURRENT,
                VoidNotificationManager.pendingIntentFlagsForApi(22));
        assertEquals(PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE,
                VoidNotificationManager.pendingIntentFlagsForApi(23));
    }
}
