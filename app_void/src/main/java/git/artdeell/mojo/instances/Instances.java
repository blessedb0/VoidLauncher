package git.artdeell.mojo.instances;

import git.artdeell.mojo.Tools;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.instances.data.VoidInstanceRepository;
import git.artdeell.voidlauncher.instances.model.VoidDisplayInstance;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Compatibility facade. Instance discovery, selection and persistence are
 * implemented by the VOID-owned VoidInstanceRepository.
 */
@Deprecated
public final class Instances {
    public static final File SHARED_DATA_DIRECTORY = new File(Tools.DIR_GAME_HOME, "shared_dir");

    public final List<DisplayInstance> list;
    public final int selectedIndex;

    private Instances(VoidInstanceRepository.DisplaySnapshot snapshot) {
        ArrayList<DisplayInstance> compatibilityList = new ArrayList<>(snapshot.list.size());
        for (VoidDisplayInstance model : snapshot.list) {
            DisplayInstance adapter = new DisplayInstance();
            adapter.name = model.name;
            adapter.versionId = model.versionId;
            adapter.icon = model.icon;
            adapter.attachStorageRoot(model.getStorageRoot());
            compatibilityList.add(adapter);
        }
        this.list = Collections.unmodifiableList(compatibilityList);
        this.selectedIndex = snapshot.selectedIndex;
    }

    private static VoidInstanceRepository repository() {
        return VoidApplication.getInstance().getInstanceRepository();
    }

    public static Instances loadDisplay() throws IOException {
        return new Instances(repository().loadDisplay());
    }

    public static List<Instance> loadAllInstances() throws IOException {
        return repository().loadAllInstances();
    }

    protected static File metadataLocation(File instanceDir) {
        return VoidInstanceRepository.metadataLocation(instanceDir);
    }

    public static void setSelectedInstance(DisplayInstance instance) {
        repository().setSelectedInstance(instance);
    }

    public static void removeInstance(Instance instance) throws IOException {
        repository().removeInstance(instance);
    }

    public static Instance createDefaultInstance() throws IOException {
        return repository().createDefaultInstance();
    }

    public static Instance createInstance(InstanceSetter instanceSetter, String namePrefix) throws IOException {
        return repository().createInstance(instanceSetter, namePrefix);
    }

    public static Instance loadSelectedInstance() {
        return repository().loadSelectedInstance();
    }

    public static void renameInstanceDirectory(Instance instance, String newName) {
        repository().renameInstanceDirectory(instance, newName);
    }
}
