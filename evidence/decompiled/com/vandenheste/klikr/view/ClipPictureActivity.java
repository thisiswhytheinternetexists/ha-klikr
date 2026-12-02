package com.vandenheste.klikr.view;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.widget.ClipView;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class ClipPictureActivity extends Activity implements View.OnTouchListener, View.OnClickListener {
    private Bitmap bitmap;
    ClipView clipview;
    ImageView srcPic;
    Button sure;
    Matrix matrix = new Matrix();
    Matrix savedMatrix = new Matrix();
    final int NONE = 0;
    final int DRAG = 1;
    final int ZOOM = 2;
    private final String TAG = "11";
    int mode = 0;
    PointF start = new PointF();
    PointF mid = new PointF();
    float oldDist = 1.0f;
    private String filePath = null;
    int statusBarHeight = 0;
    int titleBarHeight = 0;

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.clip_picture);
        this.filePath = getFilesDir().getAbsolutePath();
        this.srcPic = (ImageView) findViewById(R.id.src_pic);
        this.srcPic.setOnTouchListener(this);
        this.sure = (Button) findViewById(R.id.sure);
        this.sure.setOnClickListener(this);
        String path = getIntent().getStringExtra("path");
        if (path != null) {
            this.bitmap = BitmapFactory.decodeFile(path);
            this.srcPic.setImageBitmap(this.bitmap);
        }
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View v, MotionEvent event) {
        ImageView view = (ImageView) v;
        switch (event.getAction() & 255) {
            case 0:
                this.savedMatrix.set(this.matrix);
                this.start.set(event.getX(), event.getY());
                Log.d("11", "mode=DRAG");
                this.mode = 1;
                break;
            case 1:
            case 6:
                this.mode = 0;
                Log.d("11", "mode=NONE");
                break;
            case 2:
                if (this.mode == 1) {
                    this.matrix.set(this.savedMatrix);
                    this.matrix.postTranslate(event.getX() - this.start.x, event.getY() - this.start.y);
                } else if (this.mode == 2) {
                    float newDist = spacing(event);
                    Log.d("11", "newDist=" + newDist);
                    if (newDist > 10.0f) {
                        this.matrix.set(this.savedMatrix);
                        float scale = newDist / this.oldDist;
                        this.matrix.postScale(scale, scale, this.mid.x, this.mid.y);
                    }
                }
                break;
            case 5:
                this.oldDist = spacing(event);
                Log.d("11", "oldDist=" + this.oldDist);
                if (this.oldDist > 10.0f) {
                    this.savedMatrix.set(this.matrix);
                    midPoint(this.mid, event);
                    this.mode = 2;
                    Log.d("11", "mode=ZOOM");
                }
                break;
        }
        view.setImageMatrix(this.matrix);
        return true;
    }

    private float spacing(MotionEvent event) {
        float x = event.getX(0) - event.getX(1);
        float y = event.getY(0) - event.getY(1);
        return (float) Math.sqrt((x * x) + (y * y));
    }

    private void midPoint(PointF point, MotionEvent event) {
        float x = event.getX(0) + event.getX(1);
        float y = event.getY(0) + event.getY(1);
        point.set(x / 2.0f, y / 2.0f);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        Bitmap fianBitmap = getBitmap();
        String fileName = "room" + System.currentTimeMillis() + ".jpg";
        String path = saveFile(fianBitmap, fileName);
        Intent intent = new Intent();
        intent.putExtra("bitmap", path);
        setResult(-1, intent);
        finish();
    }

    private Bitmap getBitmap() {
        getBarHeight();
        Bitmap screenShoot = takeScreenShot();
        this.clipview = (ClipView) findViewById(R.id.clipview);
        int width = this.clipview.getWidth();
        int height = this.clipview.getHeight();
        Bitmap finalBitmap = Bitmap.createBitmap(screenShoot, (width - (height / 2)) / 2, (height / 4) + this.titleBarHeight + this.statusBarHeight, height / 2, height / 2);
        return finalBitmap;
    }

    public String saveFile(Bitmap bm, String fileName) {
        try {
            File dirFile = new File(getFilesDir().getAbsolutePath() + "/");
            if (!dirFile.exists()) {
                dirFile.mkdir();
            }
            File myCaptureFile = new File(dirFile, fileName);
            BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(myCaptureFile));
            bm.compress(Bitmap.CompressFormat.JPEG, 100, bos);
            bos.flush();
            bos.close();
            String path = myCaptureFile.getAbsolutePath();
            return path;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void getBarHeight() {
        Rect frame = new Rect();
        getWindow().getDecorView().getWindowVisibleDisplayFrame(frame);
        this.statusBarHeight = frame.top;
        int contenttop = getWindow().findViewById(android.R.id.content).getTop();
        this.titleBarHeight = contenttop - this.statusBarHeight;
        Log.v("11", "statusBarHeight = " + this.statusBarHeight + ", titleBarHeight = " + this.titleBarHeight);
    }

    private Bitmap takeScreenShot() {
        View view = getWindow().getDecorView();
        view.setDrawingCacheEnabled(true);
        view.buildDrawingCache();
        return view.getDrawingCache();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (this.bitmap != null) {
            this.bitmap.recycle();
            this.bitmap = null;
        }
        super.onDestroy();
    }
}
