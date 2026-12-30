package git.artdeell.voidlauncher.minecraft;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VoidMavenCoordinateTest {
    @Test
    public void parsesAndFormatsCoordinates() {
        VoidMavenCoordinate coordinate =
                VoidMavenCoordinate.parse("org.lwjgl:lwjgl:3.3.1:natives-linux");

        assertEquals("org.lwjgl", coordinate.provider);
        assertEquals("lwjgl", coordinate.module);
        assertEquals("3.3.1", coordinate.version);
        assertEquals("natives-linux", coordinate.extra);
        assertEquals("org.lwjgl:lwjgl:3.3.1:natives-linux", coordinate.toString());
        assertEquals("org/lwjgl/lwjgl/3.3.1/lwjgl-3.3.1-natives-linux.jar", coordinate.toPath());
    }

    @Test
    public void supportsWildcardVersionsAndVersionIndependentKeys() {
        VoidMavenCoordinate coordinate = VoidMavenCoordinate.parse("org.lwjgl:lwjgl:*");
        assertTrue(coordinate.isAnyVersion());
        assertEquals("org.lwjgl:lwjgl:*", coordinate.toString());
        assertEquals(coordinate, VoidMavenCoordinate.parse("org.lwjgl:lwjgl:3.3.1").anyVersion());
        assertFalse(VoidMavenCoordinate.parse("org.lwjgl:lwjgl:3.3.1").isAnyVersion());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsIncompleteCoordinates() {
        VoidMavenCoordinate.parse("org.lwjgl:lwjgl");
    }
}
