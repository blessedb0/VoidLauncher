package git.artdeell.voidlauncher.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import git.artdeell.mojo.ShowErrorActivity;

/** VOID-owned Activity surface for deferred/background error presentation. */
public class VoidShowErrorActivity extends Activity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        if (intent == null) {
            finish();
            return;
        }
        ShowErrorActivity.RemoteErrorTask remoteErrorTask;
        try {
            Object legacyTask = intent.getSerializableExtra("remoteTask");
            if (!(legacyTask instanceof ShowErrorActivity.RemoteErrorTask)) {
                finish();
                return;
            }
            remoteErrorTask = (ShowErrorActivity.RemoteErrorTask) legacyTask;
        } catch (RuntimeException ignored) {
            // Malformed legacy notifications must not crash the launcher process.
            finish();
            return;
        }
        remoteErrorTask.executeWithActivity(this);
    }
}
