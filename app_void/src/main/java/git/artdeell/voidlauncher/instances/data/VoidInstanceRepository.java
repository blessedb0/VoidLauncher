package git.artdeell.voidlauncher.instances.data;

import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import git.artdeell.voidlauncher.instances.model.VoidDisplayInstance;
import git.artdeell.voidlauncher.instances.model.VoidInstance;
import git.artdeell.mojo.instances.Instance;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * VOID-owned storage and selection repository for Minecraft instances.
 *
 * Existing per-instance metadata remains in the original mojo_instance.json
 * format and folder layout, and the currentInstance preference is preserved.
 */
public final class VoidInstanceRepository {
    private static final String METADATA_FILE = "mojo_instance.json";
    private static final String SELECTED_INSTANCE_KEY = "currentInstance";
    private static final int MAX_INSTANCE_METADATA_CHARS = 4 * 1024 * 1024;

    private final File instancesDirectory;
    private final File sharedDataDirectory;
    private final SharedPreferences preferences;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public VoidInstanceRepository(File gameHome, SharedPreferences preferences) {
        if (gameHome == null) throw new IllegalArgumentException("gameHome == null");
        if (preferences == null) throw new IllegalArgumentException("preferences == null");
        this.instancesDirectory = new File(gameHome, "instances");
        this.sharedDataDirectory = new File(gameHome, "shared_dir");
        this.preferences = preferences;
    }

    public File getSharedDataDirectory() {
        return sharedDataDirectory;
    }

    public static File metadataLocation(File instanceDirectory) {
        return new File(instanceDirectory, METADATA_FILE);
    }

    public synchronized DisplaySnapshot loadDisplay() throws IOException {
        int[] selection = new int[] { -1 };
        List<VoidDisplayInstance> loaded = loadInstances(VoidDisplayInstance.class, selection);
        if (loaded.isEmpty()) {
            createFirstTimeInstance();
            return loadDisplay();
        }
        if (selection[0] == -1) {
            setSelectedInstance(loaded.get(0));
            selection[0] = 0;
        }
        return new DisplaySnapshot(Collections.unmodifiableList(loaded), selection[0]);
    }

    /** VOID-owned model API; the legacy method below remains for compatibility. */
    public synchronized List<VoidInstance> loadAllInstanceModels() throws IOException {
        List<Instance> legacyInstances = loadInstances(Instance.class, null);
        ArrayList<VoidInstance> result = new ArrayList<>(legacyInstances.size());
        result.addAll(legacyInstances);
        return Collections.unmodifiableList(result);
    }

    @Deprecated
    public synchronized List<Instance> loadAllInstances() throws IOException {
        List<VoidInstance> models = loadAllInstanceModels();
        ArrayList<Instance> compatibilityInstances = new ArrayList<>(models.size());
        for (VoidInstance model : models) compatibilityInstances.add((Instance) model);
        return Collections.unmodifiableList(compatibilityInstances);
    }

    public synchronized VoidInstance loadSelectedInstanceModel() {
        File selectedRoot = selectedInstanceLocation();
        if (selectedRoot == null) return null;
        Instance compatibilityInstance = read(selectedRoot, Instance.class);
        if (compatibilityInstance == null) return null;
        compatibilityInstance.sanitize();
        return compatibilityInstance;
    }

    @Deprecated
    public synchronized Instance loadSelectedInstance() {
        return (Instance) loadSelectedInstanceModel();
    }

    public synchronized void setSelectedInstance(VoidDisplayInstance instance) {
        if (instance == null || !isValidInstanceDirectory(instance.getStorageRoot())) {
            throw new IllegalArgumentException("Instance must belong to this repository");
        }
        preferences.edit().putString(SELECTED_INSTANCE_KEY, instance.getStorageRoot().getName()).apply();
    }

    public synchronized void removeInstance(VoidInstance instance) throws IOException {
        if (instance == null || !isValidInstanceDirectory(instance.getStorageRoot())) return;
        String directoryName = instance.getStorageRoot().getName();
        org.apache.commons.io.FileUtils.deleteDirectory(instance.getStorageRoot());
        if (directoryName.equals(preferences.getString(SELECTED_INSTANCE_KEY, ""))) {
            preferences.edit().remove(SELECTED_INSTANCE_KEY).apply();
        }
    }

    public synchronized VoidInstance createDefaultInstanceModel() throws IOException {
        return createInstanceModel(instance -> {
            instance.sharedData = true;
            instance.versionId = VoidInstance.VERSION_LATEST_RELEASE;
        }, null);
    }

    public synchronized VoidInstance createInstanceModel(VoidInstanceSetter setter, String namePrefix)
            throws IOException {
        if (setter == null) throw new IllegalArgumentException("setter == null");
        ensureDirectory(instancesDirectory);
        File root = findNewInstanceRoot(namePrefix);
        ensureDirectory(root);
        Instance compatibilityInstance = new Instance();
        compatibilityInstance.attachStorageRoot(root);
        compatibilityInstance.attachRepository(this);
        setter.setInstanceProperties(compatibilityInstance);
        compatibilityInstance.write();
        return compatibilityInstance;
    }

    @Deprecated
    public synchronized Instance createDefaultInstance() throws IOException {
        return (Instance) createDefaultInstanceModel();
    }

    @Deprecated
    public synchronized Instance createInstance(VoidInstanceSetter setter, String namePrefix) throws IOException {
        return (Instance) createInstanceModel(setter, namePrefix);
    }

    public synchronized void renameInstanceDirectory(VoidInstance instance, String newName) {
        if (newName == null || instance == null || instance.getStorageRoot() == null) return;
        String normalized = newName.trim().isEmpty() ? UUID.randomUUID().toString()
                : escapeFileName(newName);
        File original = instance.getStorageRoot();
        if (!isValidInstanceDirectory(original)) {
            throw new IllegalArgumentException("Instance is not a valid repository instance");
        }
        File target = new File(instancesDirectory, normalized);
        // Saving an unchanged display name must not rename the directory to a suffixed path.
        if (target.getAbsoluteFile().equals(original.getAbsoluteFile())) return;
        if (target.exists()) target = findNewInstanceRoot(normalized);

        String originalName = original.getName();
        if (!isOwnedInstanceDirectory(target)) {
            throw new IllegalArgumentException("Instance target is outside the repository directory");
        }
        if (!original.renameTo(target)) {
            throw new IllegalStateException("Failed to rename instance directory");
        }
        instance.attachStorageRoot(target);
        if (originalName.equals(preferences.getString(SELECTED_INSTANCE_KEY, ""))) {
            setSelectedInstance(instance);
        }
    }

    public synchronized void write(VoidInstance instance) throws IOException {
        if (instance == null || instance.getStorageRoot() == null) {
            throw new IllegalStateException("Instance is not attached to persistent storage");
        }
        File root = instance.getStorageRoot();
        if (!isOwnedInstanceDirectory(root) || !root.isDirectory()) {
            throw new IOException("Instance directory is outside the repository");
        }
        File metadata = metadataLocation(root);
        if (!isOwnedMetadataFile(root, metadata)) {
            throw new IOException("Instance metadata file is outside its instance directory");
        }
        if (metadata.isDirectory()) {
            throw new IOException("Instance metadata destination is a directory");
        }
        ensureDirectory(metadata.getParentFile());
        File temporary = File.createTempFile(".void-instance-", ".tmp", root);
        boolean published = false;
        try {
            try (FileOutputStream output = new FileOutputStream(temporary);
                 OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
                gson.toJson(instance, writer);
                writer.flush();
                output.getFD().sync();
            }
            if (!temporary.renameTo(metadata)) {
                throw new IOException("Unable to atomically publish instance metadata");
            }
            published = true;
        } finally {
            if (!published && temporary.exists() && !temporary.delete()) {
                logWarning("Unable to remove temporary instance metadata");
            }
        }
    }

    private void createFirstTimeInstance() throws IOException {
        createInstanceModel(instance -> {
            instance.sharedData = true;
            instance.versionId = "1.12.2";
        }, null);
    }

    private <T extends VoidDisplayInstance> List<T> loadInstances(Class<T> type, int[] selectionDestination)
            throws IOException {
        ensureDirectory(instancesDirectory);
        File[] roots = instancesDirectory.listFiles(this::isValidInstanceDirectory);
        if (roots == null) throw new IOException("Failed to enumerate instance directories");

        File selectedRoot = selectionDestination == null ? null : selectedInstanceLocation();
        ArrayList<T> result = new ArrayList<>(roots.length);
        for (File root : roots) {
            T instance = read(root, type);
            if (instance == null) continue;
            instance.sanitize();
            result.add(instance);
            if (selectionDestination != null && root.equals(selectedRoot)) {
                selectionDestination[0] = result.size() - 1;
            }
        }
        result.trimToSize();
        return result;
    }

    private <T extends VoidDisplayInstance> T read(File root, Class<T> type) {
        if (!isOwnedInstanceDirectory(root)) return null;
        File metadata = metadataLocation(root);
        if (!isOwnedMetadataFile(root, metadata)
                || !metadata.isFile() || metadata.length() > MAX_INSTANCE_METADATA_CHARS) return null;
        try (InputStreamReader reader = new InputStreamReader(
                new FileInputStream(metadata), StandardCharsets.UTF_8)) {
            T instance = gson.fromJson(reader, type);
            if (instance == null) return null;
            instance.attachStorageRoot(root);
            if (instance instanceof Instance) ((Instance) instance).attachRepository(this);
            return instance;
        } catch (IOException | JsonParseException | IllegalStateException exception) {
            logWarning("Failed to read instance " + root.getName(), exception);
            return null;
        }
    }

    private File selectedInstanceLocation() {
        String directoryName = preferences.getString(SELECTED_INSTANCE_KEY, "");
        File root = new File(instancesDirectory, directoryName == null ? "" : directoryName);
        if (!isOwnedInstanceDirectory(root) || !root.isDirectory()) {
            logWarning("Selected instance is outside the repository directory");
            return null;
        }
        if (!metadataLocation(root).isFile()) {
            logError("Selected instance metadata does not exist");
            return null;
        }
        return root;
    }

    private boolean isOwnedInstanceDirectory(File directory) {
        if (directory == null) return false;
        try {
            File parent = directory.getCanonicalFile().getParentFile();
            return parent != null && parent.equals(instancesDirectory.getCanonicalFile());
        } catch (IOException exception) {
            logWarning("Unable to validate instance directory", exception);
            return false;
        }
    }

    private boolean isOwnedMetadataFile(File root, File metadata) {
        if (root == null || metadata == null) return false;
        try {
            File parent = metadata.getCanonicalFile().getParentFile();
            return parent != null && parent.equals(root.getCanonicalFile());
        } catch (IOException exception) {
            logWarning("Unable to validate instance metadata path", exception);
            return false;
        }
    }

    private boolean isValidInstanceDirectory(File directory) {
        if (!isOwnedInstanceDirectory(directory)
                || !directory.canRead() || !directory.canWrite() || !directory.isDirectory()) return false;
        File metadata = metadataLocation(directory);
        return isOwnedMetadataFile(directory, metadata) && metadata.isFile() && metadata.canRead();
    }

    private File findNewInstanceRoot(String prefix) {
        File root;
        String safePrefix = prefix == null ? null : escapeFileName(prefix);
        do {
            String directoryName = UUID.randomUUID().toString();
            if (safePrefix != null && !safePrefix.isEmpty()) directoryName = safePrefix + "-" + directoryName;
            root = new File(instancesDirectory, directoryName);
        } while (root.exists() || !isOwnedInstanceDirectory(root));
        return root;
    }

    private static void ensureDirectory(File directory) throws IOException {
        if (directory == null) throw new IOException("Directory has no parent");
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Unable to create directory: " + directory);
        }
    }

    private static void logWarning(String message) {
        try {
            Log.w("VoidInstanceRepository", message);
        } catch (RuntimeException ignored) {
            // Android's android.util.Log methods are stubs in plain JVM unit tests.
        }
    }

    private static void logWarning(String message, Throwable error) {
        try {
            Log.w("VoidInstanceRepository", message, error);
        } catch (RuntimeException ignored) {
            // Preserve repository error handling when running without Android.
        }
    }

    private static void logError(String message) {
        try {
            Log.e("VoidInstanceRepository", message);
        } catch (RuntimeException ignored) {
            // Preserve repository error handling when running without Android.
        }
    }

    private static String escapeFileName(String name) {
        String normalized = name.trim().replaceAll("[\\\\/:*?\"<>| \\t\\n!]", "_");
        if (normalized.isEmpty() || ".".equals(normalized) || "..".equals(normalized)) {
            return "Instance";
        }
        return normalized.length() > 80 ? normalized.substring(0, 80) : normalized;
    }

    public static final class DisplaySnapshot {
        public final List<VoidDisplayInstance> list;
        public final int selectedIndex;

        private DisplaySnapshot(List<VoidDisplayInstance> list, int selectedIndex) {
            this.list = list;
            this.selectedIndex = selectedIndex;
        }
    }
}
