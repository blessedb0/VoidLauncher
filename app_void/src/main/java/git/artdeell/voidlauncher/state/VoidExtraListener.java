package git.artdeell.voidlauncher.state;

import androidx.annotation.NonNull;

/** Listener for a value change in the VOID process state store. */
public interface VoidExtraListener<T> {
    boolean onValueSet(String key, @NonNull T value);
}
