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
        ShowErrorActivity.RemoteErrorTask remoteErrorTask =
                (ShowErrorActivity.RemoteErrorTask) intent.getSerializableExtra("remoteTask");
        if (remoteErrorTask == null) {
            finish();
            return;
        }
        remoteErrorTask.executeWithActivity(this);
    }
}
