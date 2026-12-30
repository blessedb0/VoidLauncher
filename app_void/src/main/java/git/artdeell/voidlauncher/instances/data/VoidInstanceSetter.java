package git.artdeell.voidlauncher.instances.data;

import git.artdeell.mojo.instances.Instance;

/** VOID-owned callback contract for configuring a newly created instance. */
@FunctionalInterface
public interface VoidInstanceSetter {
    void setInstanceProperties(Instance instance);
}
