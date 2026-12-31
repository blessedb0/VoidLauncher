package git.artdeell.voidlauncher.controls.ui;

import git.artdeell.voidlauncher.ui.base.VoidBaseActivity;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.view.Gravity;

import androidx.activity.result.ActivityResultLauncher;
import androidx.drawerlayout.widget.DrawerLayout;


import git.artdeell.mojo.input.ControlData;
import git.artdeell.mojo.input.ControlDrawerData;
import git.artdeell.mojo.input.ControlJoystickData;
import git.artdeell.mojo.input.ControlLayout;
import git.artdeell.mojo.input.EditorExitable;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.mojo.utils.CropperUtils;

import java.io.IOException;


public class VoidCustomControlsActivity extends VoidBaseActivity implements EditorExitable, CropperUtils.CropperReceiver {
    private int dp(float value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
	private DrawerLayout mDrawerLayout;
	private ListView mDrawerNavigationView;
	private ControlLayout mControlLayout;
	private CropperUtils.CropperReceiver mCropperReceiver;
	private ActivityResultLauncher<?> mCropperLauncher;
	private boolean mInitialLayoutLoadScheduled;
	private boolean mInitialLayoutLoaded;
	private View.OnLayoutChangeListener mInitialLayoutListener;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		mCropperLauncher = CropperUtils.registerCropper(this, this);

		setContentView(R.layout.activity_custom_controls);

		mControlLayout = findViewById(R.id.customctrl_controllayout);
		mDrawerLayout = findViewById(R.id.customctrl_drawerlayout);
		mDrawerNavigationView = findViewById(R.id.customctrl_navigation_view);
		View mPullDrawerButton = findViewById(R.id.drawer_button);

		mPullDrawerButton.setOnClickListener(v -> mDrawerLayout.openDrawer(mDrawerNavigationView));
		mDrawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

		TextView drawerHeading = new TextView(this);
        drawerHeading.setText(R.string.void_controls_actions);
        drawerHeading.setTextColor(Color.WHITE);
        drawerHeading.setTextSize(11);
        drawerHeading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        drawerHeading.setLetterSpacing(0.12f);
        drawerHeading.setGravity(Gravity.CENTER_VERTICAL);
        drawerHeading.setPadding(dp(14), dp(18), dp(14), dp(12));
        mDrawerNavigationView.addHeaderView(drawerHeading, null, false);
        mDrawerNavigationView.setDividerHeight(dp(7));
        mDrawerNavigationView.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, getResources().getStringArray(R.array.menu_customcontrol_customactivity)) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView row = (TextView) super.getView(position, convertView, parent);
                row.setTextColor(Color.WHITE);
                row.setTextSize(14);
                row.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(14), dp(10), dp(14), dp(10));
                row.setMinHeight(dp(48));
                GradientDrawable card = new GradientDrawable();
                card.setColor(Color.rgb(30, 30, 30));
                card.setCornerRadius(dp(10));
                row.setBackground(card);
                return row;
            }
        });
		mDrawerNavigationView.setOnItemClickListener((parent, view, position, id) -> {
            // ListView positions include the non-clickable header added above.
            // Convert the adapter position to the actual menu item index.
            int menuPosition = position - mDrawerNavigationView.getHeaderViewsCount();
            if (menuPosition < 0) return;
			switch(menuPosition) {
				case 0: mControlLayout.addControlButton(new ControlData("New")); break;
				case 1: mControlLayout.addDrawer(new ControlDrawerData()); break;
				case 2: mControlLayout.addJoystickButton(new ControlJoystickData()); break;
				case 3: mControlLayout.openLoadDialog(); break;
				case 4: mControlLayout.openSaveDialog(this); break;
				case 5: mControlLayout.openSetDefaultDialog(); break;
				case 6: // Saving the currently shown control
					try {
						Uri contentUri = DocumentsContract.buildDocumentUri(getString(R.string.storageProviderAuthorities), mControlLayout.saveToDirectory(mControlLayout.mLayoutFileName));

						Intent shareIntent = new Intent();
						shareIntent.setAction(Intent.ACTION_SEND);
						shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
						shareIntent.setClipData(ClipData.newUri(
								getContentResolver(), mControlLayout.mLayoutFileName, contentUri));
						shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
						shareIntent.setType("application/json");
						startActivity(Intent.createChooser(shareIntent, mControlLayout.mLayoutFileName));
					}catch (Exception e) {
						Tools.showError(this, e);
					}
					break;
			}
			mDrawerLayout.closeDrawers();
		});
		mControlLayout.setModifiable(true);
	}

	@Override
	public void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (mInitialLayoutLoadScheduled) return;
		mInitialLayoutLoadScheduled = true;
		// Legacy v1/v2 layouts need the measured editor viewport to convert
		// their absolute coordinates. A post() from onAttachedToWindow can run
		// before the first measure/layout pass, leaving a zero-sized viewport.
		mInitialLayoutListener = (view, left, top, right, bottom,
				oldLeft, oldTop, oldRight, oldBottom) -> loadInitialLayoutIfMeasured();
		mControlLayout.addOnLayoutChangeListener(mInitialLayoutListener);
		mControlLayout.post(this::loadInitialLayoutIfMeasured);
	}

	private void loadInitialLayoutIfMeasured() {
		if (mInitialLayoutLoaded) return;
		if (mControlLayout == null || mControlLayout.getWidth() <= 0
				|| mControlLayout.getHeight() <= 0) return;
		if (mInitialLayoutListener != null) {
			mControlLayout.removeOnLayoutChangeListener(mInitialLayoutListener);
			mInitialLayoutListener = null;
		}
		if (isFinishing() || isDestroyed()) return;
		mInitialLayoutLoaded = true;
		try {
			mControlLayout.loadLayout(VoidLauncherPreferences.PREF_DEFAULTCTRL_PATH);
		} catch (IOException | RuntimeException e) {
			if (!isFinishing() && !isDestroyed()) Tools.showError(this, e);
		}
	}

	@Override
	protected void onDestroy() {
		if (mControlLayout != null && mInitialLayoutListener != null) {
			mControlLayout.removeOnLayoutChangeListener(mInitialLayoutListener);
			mInitialLayoutListener = null;
		}
		super.onDestroy();
	}

	public void startCropping(CropperUtils.CropperReceiver cropperReceiver) {
		mCropperReceiver = cropperReceiver;
		CropperUtils.startCropper(mCropperLauncher);
	}

	@Override
	public void onBackPressed() {
		mControlLayout.askToExit(this);
	}

	@Override
	public void exitEditor() {
		super.onBackPressed();
	}

	@Override
	public float getAspectRatio() {
		if(mCropperReceiver != null) return mCropperReceiver.getAspectRatio();
		return 1f;
	}

	@Override
	public int getTargetMaxSide() {
		if(mCropperReceiver != null) return mCropperReceiver.getTargetMaxSide();
		return 128;
	}

	@Override
	public void onCropped(Bitmap contentBitmap) {
		if(mCropperReceiver != null) mCropperReceiver.onCropped(contentBitmap);
	}

	@Override
	public void onFailed(Exception exception) {
		if(mCropperReceiver != null) mCropperReceiver.onFailed(exception);
	}
}
