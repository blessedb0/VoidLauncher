package git.artdeell.mojo.instances;

import git.artdeell.voidlauncher.instances.data.VoidInstanceSetter;
import git.artdeell.voidlauncher.instances.model.VoidInstance;

/** @deprecated Use the VOID-owned instance creation callback contract. */
@Deprecated
@FunctionalInterface
public interface InstanceSetter extends VoidInstanceSetter {
    void setInstanceProperties(Instance instance);

    @Override
    default void setInstanceProperties(VoidInstance instance) {
        if (!(instance instanceof Instance)) {
            throw new IllegalArgumentException("Legacy setter requires a compatibility Instance model");
        }
        setInstanceProperties((Instance) instance);
    }
}
