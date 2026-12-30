package git.artdeell.voidlauncher.storage.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import git.artdeell.mojo.R;

/** VOID-owned explanation screen for unavailable game storage. */
public class VoidMissingStorageActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.storage_test_no_sdcard);
    }
}
