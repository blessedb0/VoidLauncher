package git.artdeell.voidlauncher.storage.provider;

import android.annotation.TargetApi;
import android.content.ContentResolver;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.graphics.Point;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import android.provider.DocumentsContract.Root;
import android.provider.DocumentsProvider;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructStat;
import android.util.Log;
import android.webkit.MimeTypeMap;

import androidx.annotation.Nullable;

import git.artdeell.mojo.R;
import git.artdeell.voidlauncher.VoidBuildInfo;
import git.artdeell.voidlauncher.storage.VoidStoragePaths;
import git.artdeell.voidlauncher.storage.VoidDocumentPathPolicy;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

/**
 * VOID-owned Storage Access Framework provider for the launcher's game directory.
 * Absolute-path document IDs are retained for URI compatibility with existing clients.
 */
public class VoidFolderProvider extends DocumentsProvider {
    private static final String TAG = "VoidFolderProvider";
    private static final String ALL_MIME_TYPES = "*/*";
    private static final List<String> BLOCKED_PACKAGES =
            Collections.singletonList("com.dnamobile.modlymodmanager");

    private static final String[] DEFAULT_ROOT_PROJECTION = new String[]{
            Root.COLUMN_ROOT_ID,
            Root.COLUMN_MIME_TYPES,
            Root.COLUMN_FLAGS,
            Root.COLUMN_ICON,
            Root.COLUMN_TITLE,
            Root.COLUMN_SUMMARY,
            Root.COLUMN_DOCUMENT_ID,
            Root.COLUMN_AVAILABLE_BYTES
    };

    private static final String[] DEFAULT_DOCUMENT_PROJECTION = new String[]{
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_LAST_MODIFIED,
            Document.COLUMN_FLAGS,
            Document.COLUMN_SIZE
    };

    private File baseDirectory;
    private ContentResolver contentResolver;
    private String storageProviderAuthority;

    @Override
    public boolean onCreate() {
        if (getContext() == null) return false;
        baseDirectory = VoidStoragePaths.getGameStorageRoot(getContext());
        if (baseDirectory == null || (!baseDirectory.exists() && !baseDirectory.mkdirs())
                || !baseDirectory.isDirectory() || isSymbolicLink(baseDirectory)) {
            return false;
        }
        contentResolver = getContext().getContentResolver();
        storageProviderAuthority = getContext().getString(R.string.storageProviderAuthorities);
        return storageProviderAuthority != null && !storageProviderAuthority.isEmpty();
    }

    @Override
    public Cursor queryRoots(String[] projection) {
        enforceCallerAllowed();
        MatrixCursor result = new MatrixCursor(
                projection != null ? projection : DEFAULT_ROOT_PROJECTION);
        String applicationName = getContext().getString(R.string.app_short_name);
        String summary = VoidBuildInfo.VERSION_NAME;
        if (VoidBuildInfo.DEBUG) {
            summary = "(" + getContext().getString(R.string.generic_debug) + ") " + summary;
        }

        MatrixCursor.RowBuilder row = result.newRow();
        addIfRequested(result, row, Root.COLUMN_ROOT_ID, getDocIdForFile(baseDirectory));
        addIfRequested(result, row, Root.COLUMN_DOCUMENT_ID, getDocIdForFile(baseDirectory));
        addIfRequested(result, row, Root.COLUMN_SUMMARY, summary);
        addIfRequested(result, row, Root.COLUMN_FLAGS,
                Root.FLAG_SUPPORTS_CREATE | Root.FLAG_SUPPORTS_SEARCH | Root.FLAG_SUPPORTS_IS_CHILD);
        addIfRequested(result, row, Root.COLUMN_TITLE, applicationName);
        addIfRequested(result, row, Root.COLUMN_MIME_TYPES, ALL_MIME_TYPES);
        addIfRequested(result, row, Root.COLUMN_AVAILABLE_BYTES, baseDirectory.getFreeSpace());
        addIfRequested(result, row, Root.COLUMN_ICON, R.mipmap.ic_launcher);
        return result;
    }

    @Override
    public Cursor queryDocument(String documentId, String[] projection)
            throws FileNotFoundException {
        enforceCallerAllowed();
        MatrixCursor result = new MatrixCursor(
                projection != null ? projection : DEFAULT_DOCUMENT_PROJECTION);
        includeFile(result, documentId, null);
        result.setNotificationUri(contentResolver, createUriForDocId(documentId));
        return result;
    }

    @Override
    public Cursor queryChildDocuments(String parentDocumentId, String[] projection,
                                      String sortOrder) throws FileNotFoundException {
        enforceCallerAllowed();
        MatrixCursor result = new MatrixCursor(
                projection != null ? projection : DEFAULT_DOCUMENT_PROJECTION);
        File parent = getFileForDocId(parentDocumentId);
        if (!parent.isDirectory()) throw new FileNotFoundException("Not a directory: " + parent);
        File[] children = parent.listFiles();
        if (children == null) {
            throw new FileNotFoundException("Unable to list files in " + parent.getAbsolutePath());
        }
        for (File child : children) {
            if (isWithinBase(child) && !isSymbolicLink(child)) includeFile(result, null, child);
        }
        result.setNotificationUri(contentResolver, createUriForDocId(parentDocumentId));
        return result;
    }

    @Override
    public ParcelFileDescriptor openDocument(String documentId, String mode,
                                              CancellationSignal signal)
            throws FileNotFoundException {
        enforceCallerAllowed();
        File file = getFileForDocId(documentId);
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode(mode));
    }

    @Override
    public AssetFileDescriptor openDocumentThumbnail(String documentId, Point sizeHint,
                                                       CancellationSignal signal)
            throws FileNotFoundException {
        enforceCallerAllowed();
        File file = getFileForDocId(documentId);
        ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(
                file, ParcelFileDescriptor.MODE_READ_ONLY);
        return new AssetFileDescriptor(descriptor, 0, file.length());
    }

    @Override
    public String createDocument(String parentDocumentId, String mimeType, String displayName)
            throws FileNotFoundException {
        enforceCallerAllowed();
        File parent = getFileForDocId(parentDocumentId);
        if (!parent.isDirectory()) throw new FileNotFoundException("Parent is not a directory");
        validateDisplayName(displayName);

        File candidate = new File(parent, displayName);
        ensureWithinBase(candidate);
        int suffix = 2;
        while (candidate.exists()) {
            candidate = new File(parent, displayName + " (" + suffix++ + ")");
            ensureWithinBase(candidate);
        }

        try {
            boolean created = Document.MIME_TYPE_DIR.equals(mimeType)
                    ? candidate.mkdir() : candidate.createNewFile();
            if (!created) {
                throw new FileNotFoundException("Failed to create document " + candidate.getPath());
            }
        } catch (IOException exception) {
            FileNotFoundException failure =
                    new FileNotFoundException("Failed to create document " + candidate.getPath());
            failure.initCause(exception);
            throw failure;
        }

        notifyChange(createUriForDocId(parentDocumentId));
        return getDocIdForFile(candidate);
    }

    @Override
    public String renameDocument(String documentId, String displayName)
            throws FileNotFoundException {
        enforceCallerAllowed();
        File source = getFileForDocId(documentId);
        File parent = source.getParentFile();
        if (parent == null || sameFile(source, baseDirectory)) {
            throw new FileNotFoundException("Cannot rename storage root");
        }
        validateDisplayName(displayName);

        File target = new File(parent, displayName);
        ensureWithinBase(target);
        if (target.exists() && !sameFile(target, source)) {
            throw new FileNotFoundException("Target already exists: " + target.getPath());
        }
        if (!sameFile(target, source) && !source.renameTo(target)) {
            throw new FileNotFoundException("Couldn't rename document " + documentId);
        }
        notifyChange(createUriForFile(parent));
        return getDocIdForFile(target);
    }

    @Override
    public String moveDocument(String sourceDocumentId, String sourceParentDocumentId,
                               String targetParentDocumentId) throws FileNotFoundException {
        enforceCallerAllowed();
        File source = getFileForDocId(sourceDocumentId);
        File sourceParent = getFileForDocId(sourceParentDocumentId);
        File targetParent = getFileForDocId(targetParentDocumentId);
        if (!source.isFile() && !source.isDirectory()) {
            throw new FileNotFoundException("Source document is unavailable");
        }
        if (!sourceParent.isDirectory() || !targetParent.isDirectory()
                || !sameFile(source.getParentFile(), sourceParent)) {
            throw new FileNotFoundException("Invalid source or target parent");
        }

        File target = new File(targetParent, source.getName());
        ensureWithinBase(target);
        if (target.exists() && !sameFile(target, source)) {
            throw new FileNotFoundException("Target already exists: " + target.getPath());
        }
        if (!sameFile(target, source) && !source.renameTo(target)) {
            throw new FileNotFoundException("Failed to move document " + source.getPath());
        }
        notifyChange(createUriForFile(sourceParent));
        notifyChange(createUriForFile(targetParent));
        return getDocIdForFile(target);
    }

    @Override
    public void removeDocument(String documentId, String parentDocumentId)
            throws FileNotFoundException {
        enforceCallerAllowed();
        File file = getFileForDocId(documentId);
        File parent = getFileForDocId(parentDocumentId);
        if (!sameFile(file.getParentFile(), parent)) {
            throw new FileNotFoundException("Document is not a direct child of the supplied parent");
        }
        deleteDocument(documentId);
    }

    @Override
    public void deleteDocument(String documentId) throws FileNotFoundException {
        enforceCallerAllowed();
        File file = getFileForDocId(documentId);
        if (sameFile(file, baseDirectory)) {
            throw new FileNotFoundException("Cannot delete storage root");
        }
        File parent = file.getParentFile();
        deleteWithinBase(file);
        if (parent != null) notifyChange(createUriForFile(parent));
    }

    @Override
    public String getDocumentType(String documentId) throws FileNotFoundException {
        enforceCallerAllowed();
        Log.i(TAG, "getDocumentType(" + documentId + ")");
        return getMimeType(getFileForDocId(documentId));
    }

    @Override
    public Cursor querySearchDocuments(String rootId, String query, String[] projection)
            throws FileNotFoundException {
        enforceCallerAllowed();
        MatrixCursor result = new MatrixCursor(
                projection != null ? projection : DEFAULT_DOCUMENT_PROJECTION);
        File parent = getFileForDocId(rootId);
        LinkedList<File> pending = new LinkedList<>();
        pending.add(parent);
        String normalizedQuery = query == null ? "" : query.toLowerCase(Locale.ROOT);
        final int maxSearchResults = 50;

        while (!pending.isEmpty() && result.getCount() < maxSearchResults) {
            File file = pending.removeFirst();
            if (!isWithinBase(file) || isSymbolicLink(file)) continue;
            if (file.isDirectory()) {
                File[] listing = file.listFiles();
                if (listing != null) Collections.addAll(pending, listing);
            } else if (file.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                includeFile(result, null, file);
            }
        }
        return result;
    }

    @Override
    public boolean isChildDocument(String parentDocumentId, String documentId) {
        try {
            enforceCallerAllowed();
            File parent = getFileForDocId(parentDocumentId);
            File child = getFileForDocId(documentId);
            return VoidDocumentPathPolicy.isDescendant(parent, child);
        } catch (IOException | SecurityException exception) {
            return false;
        }
    }

    @Override
    @TargetApi(26)
    public DocumentsContract.Path findDocumentPath(@Nullable String parentDocumentId,
                                                   String childDocumentId)
            throws FileNotFoundException {
        enforceCallerAllowed();
        File source = parentDocumentId == null
                ? baseDirectory : getFileForDocId(parentDocumentId);
        File destination = getFileForDocId(childDocumentId);
        if (!isWithinBase(destination)) {
            throw new FileNotFoundException("Document is outside launcher storage");
        }

        List<String> pathIds = new ArrayList<>();
        File current = destination;
        while (current != null && !sameFile(current, source)) {
            pathIds.add(getDocIdForFile(current));
            current = current.getParentFile();
        }
        if (current == null) {
            throw new FileNotFoundException("Document is not below the requested parent");
        }
        pathIds.add(getDocIdForFile(source));
        Collections.reverse(pathIds);
        return new DocumentsContract.Path(getDocIdForFile(source), pathIds);
    }

    private void includeFile(MatrixCursor result, String documentId, File suppliedFile)
            throws FileNotFoundException {
        File file;
        String resolvedDocumentId;
        if (documentId == null) {
            if (suppliedFile == null) throw new FileNotFoundException("Missing document file");
            ensureWithinBase(suppliedFile);
            file = suppliedFile;
            resolvedDocumentId = getDocIdForFile(file);
        } else {
            file = getFileForDocId(documentId);
            resolvedDocumentId = documentId;
        }

        int flags = 0;
        if (file.isDirectory()) {
            if (file.canWrite()) flags |= Document.FLAG_DIR_SUPPORTS_CREATE;
        } else if (file.canWrite()) {
            flags |= Document.FLAG_SUPPORTS_WRITE;
        }
        File parent = file.getParentFile();
        if (parent != null && parent.canWrite()) flags |= Document.FLAG_SUPPORTS_DELETE;

        String mimeType = getMimeType(file);
        if (mimeType.startsWith("image/")) flags |= Document.FLAG_SUPPORTS_THUMBNAIL;

        MatrixCursor.RowBuilder row = result.newRow();
        addIfRequested(result, row, Document.COLUMN_DOCUMENT_ID, resolvedDocumentId);
        addIfRequested(result, row, Document.COLUMN_DISPLAY_NAME, file.getName());
        addIfRequested(result, row, Document.COLUMN_SIZE, file.length());
        addIfRequested(result, row, Document.COLUMN_MIME_TYPE, mimeType);
        addIfRequested(result, row, Document.COLUMN_LAST_MODIFIED, file.lastModified());
        addIfRequested(result, row, Document.COLUMN_FLAGS, flags);
        addIfRequested(result, row, Document.COLUMN_ICON, R.mipmap.ic_launcher);
    }

    private File getFileForDocId(String documentId) throws FileNotFoundException {
        if (documentId == null || documentId.isEmpty()) {
            throw new FileNotFoundException("Empty document ID");
        }
        File file = new File(documentId);
        if (!file.exists()) throw new FileNotFoundException(file.getAbsolutePath() + " not found");
        ensureWithinBase(file);
        if (isSymbolicLink(file)) {
            throw new FileNotFoundException("Symbolic-link documents are not supported");
        }
        return file;
    }

    private void ensureWithinBase(File file) throws FileNotFoundException {
        if (!isWithinBase(file)) {
            throw new FileNotFoundException("Document is outside launcher storage");
        }
    }

    private boolean isWithinBase(File file) {
        if (baseDirectory == null || file == null) return false;
        try {
            return VoidDocumentPathPolicy.isWithinRoot(baseDirectory, file);
        } catch (IOException | SecurityException exception) {
            return false;
        }
    }

    private static boolean isSymbolicLink(File file) {
        try {
            StructStat stat = Os.lstat(file.getAbsolutePath());
            return (stat.st_mode & OsConstants.S_IFMT) == OsConstants.S_IFLNK;
        } catch (ErrnoException | SecurityException exception) {
            return true;
        }
    }

    private void enforceCallerAllowed() {
        String caller = getCallingPackage();
        if (BLOCKED_PACKAGES.contains(caller)) {
            throw new SecurityException("Storage access is not available to this caller");
        }
    }

    private static void validateDisplayName(String displayName) throws FileNotFoundException {
        if (!VoidDocumentPathPolicy.isValidDisplayName(displayName)) {
            throw new FileNotFoundException("Invalid document display name");
        }
    }

    private static boolean sameFile(File first, File second) {
        if (first == null || second == null) return false;
        try {
            return first.getCanonicalPath().equals(second.getCanonicalPath());
        } catch (IOException | SecurityException exception) {
            return false;
        }
    }

    private void deleteWithinBase(File file) throws FileNotFoundException {
        if (!isWithinBase(file) || isSymbolicLink(file)) {
            // Symlinks are unlinked, never traversed, even when their target is inside the root.
            if (file.delete()) return;
            throw new FileNotFoundException("Unable to unlink external path");
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children == null) {
                throw new FileNotFoundException("Unable to list directory " + file.getPath());
            }
            for (File child : children) deleteWithinBase(child);
        }
        if (!file.delete()) {
            throw new FileNotFoundException("Failed to delete document " + file.getPath());
        }
    }

    private static String getDocIdForFile(File file) {
        return file.getAbsolutePath();
    }

    private static String getMimeType(File file) {
        if (file.isDirectory()) return Document.MIME_TYPE_DIR;
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot >= 0) {
            String extension = name.substring(lastDot + 1).toLowerCase(Locale.ROOT);
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
            if (mime != null) return mime;
        }
        return "application/octet-stream";
    }

    private static void addIfRequested(MatrixCursor cursor, MatrixCursor.RowBuilder row,
                                       String column, Object value) {
        if (cursor.getColumnIndex(column) >= 0) row.add(column, value);
    }

    private Uri createUriForDocId(String documentId) throws FileNotFoundException {
        return createUriForFile(getFileForDocId(documentId));
    }

    private Uri createUriForFile(File file) {
        return DocumentsContract.buildDocumentUri(storageProviderAuthority, file.getAbsolutePath());
    }

    private void notifyChange(Uri uri) {
        contentResolver.notifyChange(uri, null);
    }
}
