package com.vandenheste.klikr.view;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.google.zxing.Result;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.qrcode.camera.CameraManager;
import com.vandenheste.klikr.utils.qrcode.decode.DecodeThread;
import com.vandenheste.klikr.utils.qrcode.utils.BeepManager;
import com.vandenheste.klikr.utils.qrcode.utils.CaptureActivityHandler;
import com.vandenheste.klikr.utils.qrcode.utils.InactivityTimer;
import com.vandenheste.klikr.view.dialog.LoadingBar;
import com.zhy.android.percent.support.PercentRelativeLayout;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class CaptureActivity extends BaseActivity implements SurfaceHolder.Callback {
    private static final String TAG = CaptureActivity.class.getSimpleName();
    private BeepManager beepManager;
    private CameraManager cameraManager;
    private CaptureActivityHandler handler;
    private InactivityTimer inactivityTimer;
    private ImageView leftMenu;
    private LoadingBar loadingBar;
    private PercentRelativeLayout scanContainer;
    private RelativeLayout scanCropView;
    private ImageView scanLine;
    private TextView tvTitle;
    private SurfaceView scanPreview = null;
    private Rect mCropRect = null;
    private boolean isHasSurface = false;

    public Handler getHandler() {
        return this.handler;
    }

    public CameraManager getCameraManager() {
        return this.cameraManager;
    }

    @Override // com.vandenheste.klikr.view.BaseActivity, android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        Window window = getWindow();
        window.addFlags(128);
        setContentView(R.layout.activity_capture);
        this.leftMenu = (ImageView) findViewById(R.id.left_menu);
        this.tvTitle = (TextView) findViewById(R.id.tv_title);
        this.scanPreview = (SurfaceView) findViewById(R.id.capture_preview);
        this.scanContainer = (PercentRelativeLayout) findViewById(R.id.capture_container);
        this.scanCropView = (RelativeLayout) findViewById(R.id.capture_crop_view);
        this.scanLine = (ImageView) findViewById(R.id.capture_scan_line);
        this.inactivityTimer = new InactivityTimer(this);
        this.beepManager = new BeepManager(this);
        TranslateAnimation animation = new TranslateAnimation(2, 0.0f, 2, 0.0f, 2, 0.0f, 2, 0.9f);
        animation.setDuration(4500L);
        animation.setRepeatCount(-1);
        animation.setRepeatMode(1);
        this.scanLine.startAnimation(animation);
        this.loadingBar = new LoadingBar(this);
        this.leftMenu.setImageResource(R.drawable.back_icon);
        this.leftMenu.setBackgroundResource(R.drawable.back_btn);
        this.tvTitle.setText(R.string.home_share_receive_title);
        this.leftMenu.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.CaptureActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CaptureActivity.this.finish();
            }
        });
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        this.cameraManager = new CameraManager(getApplication());
        this.handler = null;
        if (this.isHasSurface) {
            initCamera(this.scanPreview.getHolder());
        } else {
            this.scanPreview.getHolder().addCallback(this);
        }
        this.inactivityTimer.onResume();
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        if (this.handler != null) {
            this.handler.quitSynchronously();
            this.handler = null;
        }
        this.inactivityTimer.onPause();
        this.beepManager.close();
        this.cameraManager.closeDriver();
        if (!this.isHasSurface) {
            this.scanPreview.getHolder().removeCallback(this);
        }
        super.onPause();
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        this.inactivityTimer.shutdown();
        super.onDestroy();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder holder) {
        if (holder == null) {
            Log.e(TAG, "*** WARNING *** surfaceCreated() gave us a null surface!");
        }
        if (!this.isHasSurface) {
            this.isHasSurface = true;
            initCamera(holder);
        }
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder holder) {
        this.isHasSurface = false;
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    public void handleDecode(Result rawResult, Bundle bundle) {
        this.inactivityTimer.onActivity();
        this.beepManager.playBeepSoundAndVibrate();
        ParseQuery<ParseObject> query = ParseQuery.getQuery("qrdata");
        query.whereEqualTo("dataname", rawResult.getText());
        query.findInBackground(new FindCallback<ParseObject>() { // from class: com.vandenheste.klikr.view.CaptureActivity.2
            @Override // com.parse.ParseCallback2
            public void done(List<ParseObject> scoreList, ParseException e) {
                if (e == null) {
                    Log.d("score", "Retrieved " + scoreList.size() + " scores");
                    if (scoreList != null && scoreList.size() > 0) {
                        String datainfo = scoreList.get(0).getString("datainfo");
                        Intent intent = new Intent();
                        intent.putExtra("result", datainfo);
                        CaptureActivity.this.setResult(1111, intent);
                        CaptureActivity.this.finish();
                        return;
                    }
                    return;
                }
                Log.d("score", "Error: " + e.getMessage());
            }
        });
    }

    private void initCamera(SurfaceHolder surfaceHolder) {
        if (surfaceHolder == null) {
            throw new IllegalStateException("No SurfaceHolder provided");
        }
        if (this.cameraManager.isOpen()) {
            Log.w(TAG, "initCamera() while already open -- late SurfaceView callback?");
            return;
        }
        try {
            this.cameraManager.openDriver(surfaceHolder);
            if (this.handler == null) {
                this.handler = new CaptureActivityHandler(this, this.cameraManager, DecodeThread.ALL_MODE);
            }
            initCrop();
        } catch (IOException ioe) {
            Log.w(TAG, ioe);
            displayFrameworkBugMessageAndExit();
        } catch (RuntimeException e) {
            Log.w(TAG, "Unexpected error initializing camera", e);
            displayFrameworkBugMessageAndExit();
        }
    }

    private void displayFrameworkBugMessageAndExit() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.app_name));
        builder.setMessage("Error,please check your camera");
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.vandenheste.klikr.view.CaptureActivity.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                CaptureActivity.this.finish();
            }
        });
        builder.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vandenheste.klikr.view.CaptureActivity.4
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                CaptureActivity.this.finish();
            }
        });
        if (!isFinishing()) {
            builder.show();
        }
    }

    public void restartPreviewAfterDelay(long delayMS) {
        if (this.handler != null) {
            this.handler.sendEmptyMessageDelayed(R.id.restart_preview, delayMS);
        }
    }

    public Rect getCropRect() {
        return this.mCropRect;
    }

    private void initCrop() {
        int cameraWidth = this.cameraManager.getCameraResolution().y;
        int cameraHeight = this.cameraManager.getCameraResolution().x;
        int[] location = new int[2];
        this.scanCropView.getLocationInWindow(location);
        int cropLeft = location[0];
        int cropTop = location[1] - getStatusBarHeight();
        int cropWidth = this.scanCropView.getWidth();
        int cropHeight = this.scanCropView.getHeight();
        int containerWidth = this.scanContainer.getWidth();
        int containerHeight = this.scanContainer.getHeight();
        int x = (cropLeft * cameraWidth) / containerWidth;
        int y = (cropTop * cameraHeight) / containerHeight;
        int width = (cropWidth * cameraWidth) / containerWidth;
        int height = (cropHeight * cameraHeight) / containerHeight;
        this.mCropRect = new Rect(x, y, width + x, height + y);
    }

    private int getStatusBarHeight() {
        try {
            Class<?> c = Class.forName("com.android.internal.R$dimen");
            Object obj = c.newInstance();
            Field field = c.getField("status_bar_height");
            int x = Integer.parseInt(field.get(obj).toString());
            return getResources().getDimensionPixelSize(x);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
    }
}
