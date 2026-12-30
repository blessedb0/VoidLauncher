package git.artdeell.voidlauncher.controls.ui;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import git.artdeell.mojo.input.LayoutBitmaps;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * An activity dedicated to importing control files.
 */
@SuppressWarnings("IOStreamConstructor")
public class VoidImportControlActivity extends Activity {

    private Uri mUriData;
    private boolean mHasIntentChanged = true;
    private volatile boolean mIsFileVerified = false;
    private volatile File mImportedTempFile;

    private EditText mEditText;

    
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(Tools.checkStorageInteractive(this)) {
            Tools.initStorageConstants(getApplicationContext());
        }else {
            // Return early, no initialization needed.
            return;
        }

        setContentView(R.layout.activity_import_control);
        mEditText = findViewById(R.id.editText_import_control_file_name);
    }

    /**
     * Override the previous loaded intent
     * @param intent the intent used to replace the old one.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        if(intent != null) setIntent(intent);
        mHasIntentChanged = true;
    }

    /**
     * Update all over again if the intent changed.
     */
    @Override
    protected void onPostResume() {
        super.onPostResume();
        if(!Tools.checkStorageInteractive(this)) {
            // Don't try to read the file as when this check fails, external storage paths
            // are no longer valid (likely unmounted).
            // checkStorageInteractive() will finish this activity for us.
            return;
        }
        if(!mHasIntentChanged) return;
        mIsFileVerified = false;
        getUriData();
        if(mUriData == null) {
            finishAndRemoveTask();
            return;
        }
        final Uri sourceUri = mUriData;
        mImportedTempFile = null;
        mEditText.setText(trimFileName(Tools.getFileName(this, sourceUri)));
        mHasIntentChanged = false;

        // Copy into a unique temporary file so stale or concurrent imports cannot be mistaken
        // for the currently selected document.
        new Thread(() -> {
            File tempFile = null;
            try {
                File directory = new File(Tools.CTRLMAP_PATH);
                if (!directory.isDirectory() && !directory.mkdirs()) {
                    throw new IOException("Unable to create control-layout directory");
                }
                tempFile = File.createTempFile(".void-control-import-", ".json", directory);
                if (!importControlFile(sourceUri, tempFile) || !verify(tempFile)) {
                    throw new IOException("Imported control layout failed validation");
                }
                mImportedTempFile = tempFile;
                mIsFileVerified = true;
            } catch (IOException e) {
                if (tempFile != null && tempFile.exists() && !tempFile.delete()) {
                    Log.w("VoidImportControlActivity", "Unable to remove failed temporary import");
                }
                Log.w("VoidImportControlActivity", "Unable to import control layout", e);
                runOnUiThread(() -> {
                    Toast.makeText(
                            VoidImportControlActivity.this,
                            getText(R.string.import_control_invalid_file),
                            Toast.LENGTH_SHORT).show();
                    finishAndRemoveTask();
                });
            }
        }, "VoidControlImport").start();

        //Auto show the keyboard
        Tools.MAIN_HANDLER.postDelayed(() -> {
            InputMethodManager imm = (InputMethodManager) getApplicationContext().getSystemService(INPUT_METHOD_SERVICE);
            imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, 0);
            mEditText.setSelection(mEditText.getText().length());
        }, 100);
    }

    /**
     * Start the import.
     * @param view the view which called the function
     */
    public void startImport(View view) {
        String fileName = VoidControlFileNamePolicy.sanitize(mEditText.getText().toString());
        if (!VoidControlFileNamePolicy.isValid(fileName)) {
            Toast.makeText(this, getText(R.string.import_control_invalid_name), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!mIsFileVerified || mImportedTempFile == null || !mImportedTempFile.isFile()) {
            Toast.makeText(this, getText(R.string.import_control_verifying_file), Toast.LENGTH_LONG).show();
            return;
        }

        File targetFile = new File(Tools.CTRLMAP_PATH, fileName + ".json");
        if (targetFile.exists() || !mImportedTempFile.renameTo(targetFile)) {
            Toast.makeText(this, getText(R.string.import_control_invalid_name), Toast.LENGTH_SHORT).show();
            return;
        }
        mImportedTempFile = null;
        Toast.makeText(getApplicationContext(), getText(R.string.import_control_done), Toast.LENGTH_SHORT).show();
        finishAndRemoveTask();
    }

    /**
     * Copy a the file from the Intent data with a provided name into the controlmap folder.
     */
    private boolean importControlFile(Uri sourceUri, File destination) {
        try (InputStream input = getContentResolver().openInputStream(sourceUri);
             OutputStream output = new FileOutputStream(destination, false)) {
            if (input == null) return false;
            IOUtils.copy(input, output);
            output.flush();
            return true;
        } catch (IOException e) {
            Log.w("VoidImportControlActivity", "Failed to copy selected control layout", e);
            if (destination.exists() && !destination.delete()) {
                Log.w("VoidImportControlActivity", "Unable to remove incomplete temporary import");
            }
            return false;
        }
    }

    /** Normalize the external display name before showing it in the editable field. */
    private static String trimFileName(String fileName) {
        return VoidControlFileNamePolicy.sanitize(fileName);
    }

    /**
     * Tries to get an Uri from the various sources
     */
    private void getUriData(){
        mUriData = getIntent().getData();
        if(mUriData != null) return;
        try {
            mUriData = getIntent().getClipData().getItemAt(0).getUri();
        }catch (Exception ignored){}
    }

    /**
     * Verify if the control file is valid
     * @return Whether the control file is valid
     */
    private static boolean verify(File file) {
        try {
            LayoutBitmaps.ControlsContainer layout = LayoutBitmaps.load(file);
            JSONObject layoutJobj = new JSONObject(layout.mControlsJson);
            return layoutJobj.has("version") && layoutJobj.has("mControlDataList");
        }catch (IOException | JSONException e) {
            Log.w("VoidImportControlActivity", "Failed to validate layout", e);
            return false;
        }
    }

}
