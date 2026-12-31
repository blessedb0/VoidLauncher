package git.artdeell.voidlauncher.instances.data;

import git.artdeell.mojo.instances.DisplayInstance;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceSetter;
import git.artdeell.voidlauncher.testing.TestSharedPreferences;
import git.artdeell.voidlauncher.instances.model.VoidDisplayInstance;
import git.artdeell.voidlauncher.instances.model.VoidInstance;

import org.junit.Test;

import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class VoidInstanceRepositoryTest {
    @Test
    public void createsLoadsRenamesAndWritesInstanceWithoutChangingMetadataLayout() throws Exception {
        File gameHome = temporaryDirectory("void-instances");
        TestSharedPreferences preferences = new TestSharedPreferences();
        VoidInstanceRepository repository = new VoidInstanceRepository(gameHome, preferences);

        Instance created = repository.createDefaultInstance();
        assertEquals(Instance.VERSION_LATEST_RELEASE, created.versionId);
        assertTrue(created.sharedData);
        assertTrue(new File(created.getStorageRoot(), "mojo_instance.json").isFile());

        repository.setSelectedInstance(created);
        VoidInstanceRepository.DisplaySnapshot display = repository.loadDisplay();
        assertEquals(1, display.list.size());
        assertEquals(0, display.selectedIndex);

        Instance selected = repository.loadSelectedInstance();
        assertNotNull(selected);
        selected.name = "Updated";
        selected.write();
        assertEquals("Updated", repository.loadSelectedInstance().name);

        repository.renameInstanceDirectory(selected, "My World");
        Instance renamed = repository.loadSelectedInstance();
        assertNotNull(renamed);
        assertEquals("My_World", renamed.getStorageRoot().getName());
        assertEquals("Updated", renamed.name);
        assertEquals(new File(gameHome, "shared_dir"), renamed.getGameDirectory());
    }

    @Test
    public void metadataAndSelectionUseLegacyKeys() throws Exception {
        File gameHome = temporaryDirectory("void-instance-contract");
        TestSharedPreferences preferences = new TestSharedPreferences();
        VoidInstanceRepository repository = new VoidInstanceRepository(gameHome, preferences);
        Instance instance = repository.createInstance(value -> {
            value.versionId = "1.20.1";
            value.name = "Existing";
        }, null);

        repository.setSelectedInstance(instance);

        assertEquals(instance.getStorageRoot().getName(), preferences.getString("currentInstance", null));
        assertTrue(VoidInstanceRepository.metadataLocation(instance.getStorageRoot()).isFile());
        VoidDisplayInstance display = repository.loadDisplay().list.get(0);
        assertEquals("Existing", display.name);
    }

    @Test
    public void instanceNamesCannotEscapeTheRepositoryDirectory() throws Exception {
        File gameHome = temporaryDirectory("void-instance-path");
        VoidInstanceRepository repository = new VoidInstanceRepository(
                gameHome, new TestSharedPreferences());
        Instance instance = repository.createInstance(value -> value.versionId = "1.20.1", "..");
        File instances = new File(gameHome, "instances");
        assertEquals(instances.getCanonicalFile(), instance.getStorageRoot().getCanonicalFile().getParentFile());

        repository.renameInstanceDirectory(instance, "..");
        assertEquals(instances.getCanonicalFile(), instance.getStorageRoot().getCanonicalFile().getParentFile());
    }

    @Test
    public void metadataReplacementKeepsExistingInstanceReadable() throws Exception {
        File gameHome = temporaryDirectory("void-instance-atomic");
        VoidInstanceRepository repository = new VoidInstanceRepository(
                gameHome, new TestSharedPreferences());
        Instance instance = repository.createDefaultInstance();
        repository.setSelectedInstance(instance);
        instance.name = "Atomic update";
        instance.write();

        Instance reloaded = repository.loadSelectedInstance();
        assertNotNull(reloaded);
        assertEquals("Atomic update", reloaded.name);
        File[] files = instance.getStorageRoot().listFiles();
        assertNotNull(files);
        for (File file : files) {
            assertTrue(!file.getName().startsWith(".void-instance-"));
        }
    }

    @Test
    public void ignoresOversizedInstanceMetadata() throws Exception {
        File gameHome = temporaryDirectory("void-instance-large");
        VoidInstanceRepository repository = new VoidInstanceRepository(
                gameHome, new TestSharedPreferences());
        Instance instance = repository.createDefaultInstance();
        File metadata = VoidInstanceRepository.metadataLocation(instance.getStorageRoot());
        byte[] chunk = new byte[8192];
        java.util.Arrays.fill(chunk, (byte) ' ');
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(metadata)) {
            for (int i = 0; i < 513; i++) output.write(chunk);
        }
        assertEquals(0, repository.loadAllInstances().size());
    }

    @Test
    public void deletingSelectedInstanceClearsLegacySelectionKey() throws Exception {
        File gameHome = temporaryDirectory("void-instance-delete");
        TestSharedPreferences preferences = new TestSharedPreferences();
        VoidInstanceRepository repository = new VoidInstanceRepository(gameHome, preferences);
        Instance instance = repository.createDefaultInstance();
        repository.setSelectedInstance(instance);

        repository.removeInstance(instance);

        assertTrue(!instance.getStorageRoot().exists());
        assertEquals(null, preferences.getString("currentInstance", null));
    }

    @Test
    public void selectedInstancePreferenceCannotEscapeInstancesDirectory() throws Exception {
        File gameHome = temporaryDirectory("void-instance-selection-boundary");
        TestSharedPreferences preferences = new TestSharedPreferences();
        preferences.edit().putString("currentInstance", "../outside").commit();
        VoidInstanceRepository repository = new VoidInstanceRepository(gameHome, preferences);

        assertEquals(null, repository.loadSelectedInstance());
    }

    @Test
    public void usesVoidOwnedInstanceCreationContract() throws Exception {
        File gameHome = temporaryDirectory("void-instance-contract-owner");
        VoidInstanceRepository repository = new VoidInstanceRepository(
                gameHome, new TestSharedPreferences());
        VoidInstanceSetter setter = instance -> {
            instance.versionId = "1.21.1";
            instance.name = "VOID contract";
        };

        Instance created = repository.createInstance(setter, "void");
        assertEquals("1.21.1", created.versionId);
        assertEquals("VOID contract", created.name);
    }

    @Test
    public void legacyModelClassesDelegateToVoidOwnedImplementations() {
        Instance instance = new Instance();
        DisplayInstance display = new DisplayInstance();

        assertTrue(instance instanceof VoidInstance);
        assertTrue(display instanceof VoidDisplayInstance);
    }

    @Test
    public void legacyInstanceSetterBridgesIntoVoidModelContract() throws Exception {
        File gameHome = temporaryDirectory("void-legacy-instance-setter");
        VoidInstanceRepository repository = new VoidInstanceRepository(
                gameHome, new TestSharedPreferences());
        InstanceSetter legacySetter = instance -> {
            instance.name = "Legacy adapter";
            instance.versionId = "1.21.1";
        };

        Instance created = repository.createInstance(legacySetter, "legacy");
        assertEquals("Legacy adapter", created.name);
        assertEquals("1.21.1", created.versionId);
    }

    @Test
    public void exposesVoidOwnedRepositoryModelApi() throws Exception {
        File gameHome = temporaryDirectory("void-instance-model-api");
        TestSharedPreferences preferences = new TestSharedPreferences();
        VoidInstanceRepository repository = new VoidInstanceRepository(gameHome, preferences);

        VoidInstance created = repository.createInstanceModel(value -> {
            value.name = "Native VOID model";
            value.versionId = "1.21.1";
        }, "void-model");
        repository.setSelectedInstance(created);

        VoidInstance selected = repository.loadSelectedInstanceModel();
        assertNotNull(selected);
        assertEquals("Native VOID model", selected.name);
        assertEquals(1, repository.loadAllInstanceModels().size());
    }


    @Test
    public void savingAnUnchangedInstanceNameDoesNotRenameItsDirectoryAgain() throws Exception {
        File gameHome = temporaryDirectory("void-instance-same-name");
        VoidInstanceRepository repository = new VoidInstanceRepository(
                gameHome, new TestSharedPreferences());
        Instance instance = repository.createDefaultInstance();

        repository.renameInstanceDirectory(instance, "My World");
        File renamedRoot = instance.getStorageRoot();
        assertEquals("My_World", renamedRoot.getName());

        repository.renameInstanceDirectory(instance, "My World");

        assertEquals(renamedRoot.getAbsoluteFile(), instance.getStorageRoot().getAbsoluteFile());
        assertEquals("My_World", instance.getStorageRoot().getName());
    }

    private static File temporaryDirectory(String prefix) throws Exception {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new java.io.IOException("Unable to create temporary test directory");
        }
        return directory;
    }
}
