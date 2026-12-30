package git.artdeell.voidlauncher.instances.data;

import git.artdeell.voidlauncher.instances.model.VoidInstance;

/** VOID-owned callback contract for configuring a newly created instance. */
@FunctionalInterface
public interface VoidInstanceSetter {
    void setInstanceProperties(VoidInstance instance);
}
