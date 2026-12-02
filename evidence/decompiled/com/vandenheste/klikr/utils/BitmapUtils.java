package com.vandenheste.klikr.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.Environment;
import com.etek.bluetoothlib.util.KLog;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class BitmapUtils {
    private static String file_str = Environment.getExternalStorageDirectory().getPath();
    private static final String tempPath = file_str + "/Klikr/";

    public static File compressBmpToFile(Bitmap bmp, String filepath) {
        KLog.d("bmp.outWidth = " + bmp.getWidth());
        KLog.d("bmp.outHeight = " + bmp.getHeight());
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int options = 90;
        bmp.compress(Bitmap.CompressFormat.JPEG, 90, baos);
        while (baos.toByteArray().length / 1024 > 500) {
            baos.reset();
            options -= 5;
            bmp.compress(Bitmap.CompressFormat.JPEG, options, baos);
        }
        try {
            FileOutputStream fos = new FileOutputStream(new File(filepath));
            fos.write(baos.toByteArray());
            fos.flush();
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        bmp.recycle();
        return new File(filepath);
    }

    public static File compressImageFromFile(String srcPath) {
        try {
            File newfold = new File(tempPath);
            if (!newfold.exists()) {
                newfold.mkdirs();
            }
            BitmapFactory.Options newOpts = new BitmapFactory.Options();
            newOpts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(srcPath, newOpts);
            newOpts.inJustDecodeBounds = false;
            int w = newOpts.outWidth;
            int h = newOpts.outHeight;
            int be = 1;
            if (w >= h && w > 720.0f) {
                be = (int) (newOpts.outWidth / 720.0f);
            } else if (w < h && h > 1280.0f) {
                be = (int) (newOpts.outHeight / 1280.0f);
            }
            if (be <= 0) {
                be = 1;
            }
            newOpts.inSampleSize = be;
            newOpts.inPreferredConfig = Bitmap.Config.RGB_565;
            newOpts.inPurgeable = true;
            newOpts.inInputShareable = true;
            Bitmap bitmap = BitmapFactory.decodeFile(srcPath, newOpts);
            File recreate = new File(srcPath);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
            if (baos.toByteArray().length / 1024 > 50) {
                return compressBmpToFile(bitmap, srcPath);
            }
            FileOutputStream fos = new FileOutputStream(recreate);
            fos.write(baos.toByteArray());
            fos.flush();
            fos.close();
            return recreate;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static File compressImageFromFile(String srcPath, float width) {
        try {
            File newfold = new File(tempPath);
            if (!newfold.exists()) {
                newfold.mkdirs();
            }
            BitmapFactory.Options newOpts = new BitmapFactory.Options();
            newOpts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(srcPath, newOpts);
            newOpts.inJustDecodeBounds = false;
            int w = newOpts.outWidth;
            int h = newOpts.outHeight;
            float percent = 0.0f;
            if (w >= h && w > width) {
                percent = width / (w * 1.0f);
            } else if (w < h && h > width) {
                percent = width / (h * 1.0f);
            }
            newOpts.inPreferredConfig = Bitmap.Config.RGB_565;
            newOpts.inPurgeable = true;
            newOpts.inInputShareable = true;
            Bitmap bitmap = scale(BitmapFactory.decodeFile(srcPath, newOpts), percent);
            File recreate = new File(srcPath);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
            if (baos.toByteArray().length / 1024 > 50) {
                return compressBmpToFile(bitmap, srcPath);
            }
            FileOutputStream fos = new FileOutputStream(recreate);
            fos.write(baos.toByteArray());
            fos.flush();
            fos.close();
            return recreate;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static byte[] bmpToByteArray(Bitmap bmp, boolean needRecycle) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, output);
        if (needRecycle) {
            bmp.recycle();
        }
        byte[] result = output.toByteArray();
        try {
            output.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static Bitmap scale(Bitmap bitmap, float scale) {
        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        Bitmap resizeBmp = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        return resizeBmp;
    }
}
