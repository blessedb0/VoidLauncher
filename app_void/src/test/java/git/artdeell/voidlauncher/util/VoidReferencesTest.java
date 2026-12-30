package git.artdeell.voidlauncher.util;

import org.junit.Test;

import java.lang.ref.WeakReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class VoidReferencesTest {
    @Test
    public void safelyDereferencesNullableReferences() {
        assertNull(VoidReferences.dereference(null));
        String value = "VOID";
        assertEquals(value, VoidReferences.dereference(new WeakReference<>(value)));
    }
}
