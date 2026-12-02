package com.vandenheste.klikr.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.widget.ImageView;
import com.etek.bluetoothlib.util.KLog;

/* JADX INFO: loaded from: classes.dex */
public class BitmapLoader {
    private Handler handler = new Handler();

    public void loadImg(String path, ImageView imageView) {
        backgroundTask(path, imageView);
    }

    private void backgroundTask(final String path, final ImageView iv) {
        new Thread(new Runnable() { // from class: com.vandenheste.klikr.utils.BitmapLoader.1
            @Override // java.lang.Runnable
            public void run() {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = false;
                options.inPreferredConfig = Bitmap.Config.RGB_565;
                options.inPurgeable = true;
                options.inInputShareable = true;
                Bitmap bitmap = BitmapFactory.decodeFile(path, options);
                KLog.d("bmp.outWidth = " + bitmap.getWidth());
                BitmapLoader.this.setImage(iv, bitmap);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setImage(final ImageView imageView, final Bitmap bitmap) {
        KLog.d("bmp.outWidth = " + bitmap.getWidth());
        this.handler.post(new Runnable() { // from class: com.vandenheste.klikr.utils.BitmapLoader.2
            @Override // java.lang.Runnable
            public void run() {
                imageView.setImageBitmap(bitmap);
            }
        });
    }
}
