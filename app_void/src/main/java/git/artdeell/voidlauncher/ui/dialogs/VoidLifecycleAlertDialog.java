package git.artdeell.voidlauncher.ui.dialogs;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;

import git.artdeell.voidlauncher.concurrent.VoidMainThread;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Lifecycle-bound dialog delivery owned by VOID. */
public abstract class VoidLifecycleAlertDialog implements LifecycleEventObserver {
    private Lifecycle lifecycle;
    private AlertDialog dialog;
    private boolean lifecycleEnded;
    private final AtomicBoolean hidden = new AtomicBoolean();

    public void show(Lifecycle lifecycle, Context context, DialogCreator dialogCreator) {
        if (lifecycle == null) throw new IllegalArgumentException("lifecycle == null");
        if (context == null) throw new IllegalArgumentException("context == null");
        if (dialogCreator == null) throw new IllegalArgumentException("dialogCreator == null");
        this.lifecycle = lifecycle;
        lifecycleEnded = false;
        hidden.set(false);

        if (lifecycle.getCurrentState() == Lifecycle.State.DESTROYED) {
            lifecycleEnded = true;
            dispatchDialogHidden();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setOnDismissListener(wrapDismissListener(null));
        dialogCreator.createDialog(this, builder);
        lifecycle.addObserver(this);

        if (lifecycle.getCurrentState() == Lifecycle.State.DESTROYED) {
            lifecycleEnded = true;
            lifecycle.removeObserver(this);
            dispatchDialogHidden();
            return;
        }
        dialog = builder.show();
    }

    protected abstract void dialogHidden(boolean lifecycleEnded);

    protected void dispatchDialogHidden() {
        if (!hidden.compareAndSet(false, true)) return;
        Lifecycle currentLifecycle = lifecycle;
        if (currentLifecycle != null) currentLifecycle.removeObserver(this);
        dialogHidden(lifecycleEnded);
    }

    @Override
    public void onStateChanged(@NonNull LifecycleOwner source, @NonNull Lifecycle.Event event) {
        if (event != Lifecycle.Event.ON_DESTROY) return;
        lifecycleEnded = true;
        AlertDialog currentDialog = dialog;
        if (currentDialog != null && currentDialog.isShowing()) {
            currentDialog.dismiss();
        } else {
            dispatchDialogHidden();
        }
    }

    public DialogInterface.OnDismissListener wrapDismissListener(
            DialogInterface.OnCancelListener cancelListener) {
        return dismissed -> {
            dispatchDialogHidden();
            if (cancelListener != null) cancelListener.onCancel(dismissed);
        };
    }

    public interface DialogCreator {
        void createDialog(VoidLifecycleAlertDialog dialog, AlertDialog.Builder builder);
    }

    /**
     * Shows a dialog on the main thread and waits on the calling worker thread.
     * Blocking the Android main thread is rejected to prevent a UI deadlock.
     */
    public static boolean haltOnDialog(Lifecycle lifecycle, Context context,
                                       DialogCreator dialogCreator) throws InterruptedException {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            throw new IllegalStateException("haltOnDialog cannot block the main thread");
        }

        CountDownLatch completed = new CountDownLatch(1);
        AtomicBoolean endedWithLifecycle = new AtomicBoolean(false);
        AtomicReference<Throwable> showFailure = new AtomicReference<>();
        VoidMainThread.post(() -> {
            try {
                VoidLifecycleAlertDialog lifecycleDialog = new VoidLifecycleAlertDialog() {
                    @Override
                    protected void dialogHidden(boolean wasLifecycleEnded) {
                        endedWithLifecycle.set(wasLifecycleEnded);
                        completed.countDown();
                    }
                };
                lifecycleDialog.show(lifecycle, context, dialogCreator);
            } catch (Throwable throwable) {
                showFailure.set(throwable);
                completed.countDown();
            }
        });
        completed.await();
        if (showFailure.get() != null) {
            throw new IllegalStateException("Unable to show lifecycle-aware dialog", showFailure.get());
        }
        return endedWithLifecycle.get();
    }
}
