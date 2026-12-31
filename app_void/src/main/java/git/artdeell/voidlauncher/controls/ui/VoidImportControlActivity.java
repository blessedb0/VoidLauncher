package git.artdeell.voidlauncher.controls.ui;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

import android.app.Activity;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.OperationCanceledException;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import git.artdeell.mojo.input.LayoutBitmaps;
import git.artdeell.voidlauncher.controls.model.VoidControlLayoutConverter;

import android.graphics.Point;
import android.util.DisplayMetrics;


import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * An activity dedicated to importing control files.
 */
public class VoidImportControlActivity extends Activity {
    private static final String TAG = "VoidImportControl";
    // LayoutBitmaps already rejects raw JSON larger than 25 MiB. Apply the same
    // upper bound to every imported representation before parsing it.
    private static final long MAX_IMPORT_BYTES = VoidControlLayoutImportValidator.MAX_COMPRESSED_BYTES;

    private Uri mUriData;
    private boolean mHasIntentChanged = true;
    private volatile boolean mIsFileVerified = false;
    private volatile File mImportedTempFile;
    private volatile long mImportGeneration = 0L;
    private CancellationSignal mImportCancellationSignal;

    private EditText mEditText;
    private boolean mUiInitialized;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ensureUiInitialized();
    }

    /**
     * Storage permission may require a round trip to Settings. Re-run this from
     * onPostResume so a cold-start import can finish initialization after grant.
     */
    private boolean ensureUiInitialized() {
        if (mUiInitialized) return true;
        if (!Tools.checkStorageInteractive(this)) return false;

        Tools.initStorageConstants(getApplicationContext());
        setContentView(R.layout.activity_import_control);
        mEditText = findViewById(R.id.editText_import_control_file_name);
        mUiInitialized = mEditText != null;
        return mUiInitialized;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null) setIntent(intent);
        synchronized (this) {
            cancelActiveImport();
            mImportGeneration++;
            discardPendingImport();
            mHasIntentChanged = true;
        }
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        if (!ensureUiInitialized()) return;
        if (!mHasIntentChanged) return;

        mIsFileVerified = false;
        getUriData();
        if (mUriData == null) {
            finishAndRemoveTask();
            return;
        }

        final Uri sourceUri = mUriData;
        final long generation;
        final CancellationSignal cancellationSignal = new CancellationSignal();
        synchronized (this) {
            cancelActiveImport();
            generation = ++mImportGeneration;
            discardPendingImport();
            mImportCancellationSignal = cancellationSignal;
        }
        mEditText.setText(trimFileName(Tools.getFileName(this, sourceUri)));
        mHasIntentChanged = false;
        // Resolve display metrics on the main thread before the import worker starts.
        DisplayMetrics displayMetrics = Tools.getDisplayMetrics(this);
        final Point importViewport = new Point(displayMetrics.widthPixels, displayMetrics.heightPixels);

        new Thread(() -> {
            File tempFile = null;
            try {
                File directory = new File(Tools.CTRLMAP_PATH);
                if (!directory.isDirectory() && !directory.mkdirs()) {
                    throw new IOException("Unable to create control-layout directory");
                }
                tempFile = File.createTempFile(".void-control-import-", ".json", directory);
                importControlFile(sourceUri, tempFile, cancellationSignal);
                if (!verify(tempFile, importViewport)) {
                    throw new IOException("Imported control layout failed validation");
                }

                // A newer intent may have arrived while the provider was being read.
                synchronized (VoidImportControlActivity.this) {
                    if (generation != mImportGeneration || isFinishing() || isDestroyed()) {
                        deleteTemporaryFile(tempFile);
                        return;
                    }
                    mImportedTempFile = tempFile;
                    mIsFileVerified = true;
                }
            } catch (IOException | SecurityException e) {
                deleteTemporaryFile(tempFile);
                Log.w(TAG, "Unable to import control layout", e);
                runOnUiThread(() -> {
                    if (generation != mImportGeneration || isFinishing() || isDestroyed()) return;
                    Toast.makeText(
                            VoidImportControlActivity.this,
                            getText(R.string.import_control_invalid_file),
                            Toast.LENGTH_SHORT).show();
                    finishAndRemoveTask();
                });
            } finally {
                synchronized (VoidImportControlActivity.this) {
                    if (mImportCancellationSignal == cancellationSignal) {
                        mImportCancellationSignal = null;
                    }
                }
            }
        }, "VoidControlImport").start();

        Tools.MAIN_HANDLER.postDelayed(() -> {
            if (generation != mImportGeneration || isFinishing() || isDestroyed()) return;
            InputMethodManager imm = (InputMethodManager)
                    getApplicationContext().getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null && mEditText != null) {
                imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, 0);
                mEditText.setSelection(mEditText.getText().length());
            }
        }, 100);
    }

    public void startImport(View view) {
        String fileName = VoidControlFileNamePolicy.sanitize(mEditText.getText().toString());
        if (!VoidControlFileNamePolicy.isValid(fileName)) {
            Toast.makeText(this, getText(R.string.import_control_invalid_name), Toast.LENGTH_SHORT).show();
            return;
        }
        File tempFile = mImportedTempFile;
        if (!mIsFileVerified || tempFile == null || !tempFile.isFile()) {
            Toast.makeText(this, getText(R.string.import_control_verifying_file), Toast.LENGTH_LONG).show();
            return;
        }

        final File targetFile;
        try {
            targetFile = new VoidControlLayoutFileStore(new File(Tools.CTRLMAP_PATH))
                    .resolveLayoutFile(fileName);
        } catch (IOException e) {
            Toast.makeText(this, getText(R.string.import_control_invalid_name), Toast.LENGTH_SHORT).show();
            return;
        }
        boolean reservedTarget = false;
        try {
            // Reserve the destination atomically so two import activities cannot
            // both pass an exists() check and overwrite one another.
            if (!targetFile.createNewFile()) {
                Toast.makeText(this, getText(R.string.import_control_invalid_name), Toast.LENGTH_SHORT).show();
                return;
            }
            reservedTarget = true;
            if (!tempFile.renameTo(targetFile)) {
                targetFile.delete();
                Toast.makeText(this, getText(R.string.import_control_invalid_name), Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (IOException | SecurityException e) {
            if (reservedTarget) deleteTemporaryFile(targetFile);
            Log.w(TAG, "Unable to publish imported control layout", e);
            Toast.makeText(this, getText(R.string.import_control_invalid_name), Toast.LENGTH_SHORT).show();
            return;
        }
        mImportedTempFile = null;
        mIsFileVerified = false;
        Toast.makeText(getApplicationContext(), getText(R.string.import_control_done), Toast.LENGTH_SHORT).show();
        finishAndRemoveTask();
    }

    private void importControlFile(Uri sourceUri, File destination,
                                   CancellationSignal cancellationSignal) throws IOException {
        try (AssetFileDescriptor descriptor = getContentResolver()
                .openAssetFileDescriptor(sourceUri, "r", cancellationSignal)) {
            if (descriptor == null) throw new IOException("Selected document could not be opened");
            try (InputStream input = descriptor.createInputStream();
                 FileOutputStream output = new FileOutputStream(destination, false)) {
                byte[] buffer = new byte[8192];
                long totalBytes = 0L;
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (count == 0) continue;
                    if (totalBytes > MAX_IMPORT_BYTES - count) {
                        throw new IOException("Control layout exceeds the import size limit");
                    }
                    output.write(buffer, 0, count);
                    totalBytes += count;
                }
                output.flush();
                output.getFD().sync();
            }
        } catch (IOException | SecurityException | OperationCanceledException e) {
            deleteTemporaryFile(destination);
            if (e instanceof IOException) throw (IOException) e;
            throw new IOException("Permission denied while reading control layout", e);
        }
    }

    private static void deleteTemporaryFile(File file) {
        if (file != null && file.exists() && !file.delete()) {
            Log.w(TAG, "Unable to remove temporary control import");
        }
    }

    private void cancelActiveImport() {
        CancellationSignal active = mImportCancellationSignal;
        mImportCancellationSignal = null;
        if (active != null) active.cancel();
    }

    private void discardPendingImport() {
        File pending = mImportedTempFile;
        mImportedTempFile = null;
        mIsFileVerified = false;
        deleteTemporaryFile(pending);
    }

    @Override
    protected void onDestroy() {
        synchronized (this) {
            cancelActiveImport();
            mImportGeneration++;
            discardPendingImport();
        }
        super.onDestroy();
    }

    private static String trimFileName(String fileName) {
        return VoidControlFileNamePolicy.sanitize(fileName);
    }

    private void getUriData() {
        mUriData = getIntent().getData();
        if (mUriData != null) return;

        Object stream = getIntent().getParcelableExtra(Intent.EXTRA_STREAM);
        if (stream instanceof Uri) {
            mUriData = (Uri) stream;
            return;
        }

        if (getIntent().getClipData() != null && getIntent().getClipData().getItemCount() > 0) {
            mUriData = getIntent().getClipData().getItemAt(0).getUri();
        }
    }

    private boolean verify(File file, Point viewport) {
        try {
            // LayoutBitmaps performs the archive preflight before decoding, so the
            // import path must not decompress the same archive twice.
            LayoutBitmaps.ControlsContainer layout = LayoutBitmaps.load(file);
            // Run the real version converter before publishing the imported file.
            // This accepts supported v1/v2 layouts without a version field and
            // rejects malformed or unsupported versions before they enter storage.
            return VoidControlLayoutConverter.internalLoad(viewport, layout.mControlsJson) != null;
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Failed to validate layout", e);
            return false;
        }
    }
}
