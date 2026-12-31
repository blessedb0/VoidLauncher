package git.artdeell.voidlauncher.storage;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeNoException;

public class VoidDocumentPathPolicyTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void acceptsRootAndDescendantsButRejectsSiblingPrefixes() throws Exception {
        File root = temporaryFolder.newFolder("game");
        File child = new File(root, "worlds");
        assertTrue(child.mkdir());
        File sibling = temporaryFolder.newFolder("game-backup");

        assertTrue(VoidDocumentPathPolicy.isWithinRoot(root, root));
        assertTrue(VoidDocumentPathPolicy.isWithinRoot(root, child));
        assertFalse(VoidDocumentPathPolicy.isWithinRoot(root, sibling));
    }

    @Test
    public void rejectsTraversalOutsideRoot() throws Exception {
        File root = temporaryFolder.newFolder("root");
        File traversal = new File(root, "../outside");
        assertFalse(VoidDocumentPathPolicy.isWithinRoot(root, traversal));
    }

    @Test
    public void rejectsSymlinkEscapingTheProviderRoot() throws Exception {
        File root = temporaryFolder.newFolder("root");
        File outside = temporaryFolder.newFolder("outside");
        File link = new File(root, "external-link");
        try {
            Files.createSymbolicLink(link.toPath(), outside.toPath());
        } catch (UnsupportedOperationException | SecurityException | java.io.IOException exception) {
            assumeNoException(exception);
        }
        assertFalse(VoidDocumentPathPolicy.isWithinRoot(root, link));
        assertTrue(VoidDocumentPathPolicy.isSymbolicLink(link));
    }

    @Test
    public void validatesDisplayNamesAsSinglePathSegments() {
        assertTrue(VoidDocumentPathPolicy.isValidDisplayName("world.zip"));
        assertFalse(VoidDocumentPathPolicy.isValidDisplayName(""));
        assertFalse(VoidDocumentPathPolicy.isValidDisplayName("."));
        assertFalse(VoidDocumentPathPolicy.isValidDisplayName(".."));
        assertFalse(VoidDocumentPathPolicy.isValidDisplayName("../outside"));
        assertFalse(VoidDocumentPathPolicy.isValidDisplayName("folder\\file"));
    }

    @Test
    public void descendantCheckAcceptsNestedChildrenButRejectsSiblingPrefix() throws Exception {
        File root = temporaryFolder.newFolder("parent");
        File child = new File(root, "child");
        assertTrue(child.mkdir());
        File nested = new File(child, "nested");
        assertTrue(nested.mkdir());
        File sibling = temporaryFolder.newFolder("parent-other");
        assertTrue(VoidDocumentPathPolicy.isDescendant(root, child));
        assertTrue(VoidDocumentPathPolicy.isDescendant(root, nested));
        assertFalse(VoidDocumentPathPolicy.isDescendant(root, sibling));
    }
}
