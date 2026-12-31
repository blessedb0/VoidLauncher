package git.artdeell.voidlauncher.qa;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import git.artdeell.mojo.R;

/** Debug-only emulator fixture for the exact in-game VOID loading overlay. */
public final class VoidLoadingPreviewActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        setContentView(R.layout.activity_basemain);

        View overlay = findViewById(R.id.main_loading_screen);
        View gameView = findViewById(R.id.main_game_render_view);
        ProgressBar progress = findViewById(R.id.main_loading_screen_progress);
        TextView status = findViewById(R.id.main_loading_screen_text);
        TextView warning = findViewById(R.id.main_loading_screen_warning);
        if (overlay == null || gameView == null || progress == null
                || status == null || warning == null) {
            throw new IllegalStateException("VOID loading layout is missing a required view");
        }
        if (overlay.getVisibility() != View.VISIBLE || !progress.isIndeterminate()) {
            throw new IllegalStateException("VOID loading overlay is not in its expected initial state");
        }
        if (overlay.getElevation() <= gameView.getElevation()) {
            throw new IllegalStateException("VOID loading overlay must remain above the game surface");
        }
        overlay.setContentDescription("VOID_LOADING_QA_READY");
        status.setText("Preparing environment");
        warning.setText("INITIALIZING JAVA RUNTIME");
        Log.i("VoidLoadingPreview", "VOID_LOADING_QA_READY");
    }
}
