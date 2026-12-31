package git.artdeell.mojo.utils.lifecycle;

import android.content.Context;
import android.os.Looper;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.Lifecycle;

import git.artdeell.voidlauncher.concurrent.VoidMainThread;
import git.artdeell.voidlauncher.ui.dialogs.VoidLifecycleAlertDialog;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** @deprecated Use VoidLifecycleAlertDialog from VOID-owned UI code. */
@Deprecated
public abstract class LifecycleAwareAlertDialog extends VoidLifecycleAlertDialog {
    public void show(Lifecycle lifecycle, Context context, DialogCreator dialogCreator) {
        super.show(lifecycle, context,
                (ignored, builder) -> dialogCreator.createDialog(this, builder));
    }

    public interface DialogCreator {
        void createDialog(LifecycleAwareAlertDialog dialog, AlertDialog.Builder builder);
    }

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
                LifecycleAwareAlertDialog dialog = new LifecycleAwareAlertDialog() {
                    @Override
                    protected void dialogHidden(boolean wasLifecycleEnded) {
                        endedWithLifecycle.set(wasLifecycleEnded);
                        completed.countDown();
                    }
                };
                dialog.show(lifecycle, context, dialogCreator);
            } catch (Throwable throwable) {
                showFailure.set(throwable);
                completed.countDown();
            }
        });
        completed.await();
        if (showFailure.get() != null) {
            throw new IllegalStateException("Unable to show lifecycle-aware dialog",
                    showFailure.get());
        }
        return endedWithLifecycle.get();
    }
}
