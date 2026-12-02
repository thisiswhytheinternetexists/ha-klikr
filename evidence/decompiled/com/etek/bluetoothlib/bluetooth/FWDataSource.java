package com.etek.bluetoothlib.bluetooth;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import com.etek.bluetoothlib.xlib.XLog;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class FWDataSource {
    private static final String TAG = "FWDataSource";
    private Context mContext;
    private String mFileLocal;
    private String mFileRead;
    private byte[] mSaveRead;
    public static int MAX_BLOCK_UPGRADE = 128;
    private static int VERSION_LENGTH = 5;
    private static FWDataSource mObj = null;
    private String mVersion = null;
    private byte[] mFWData = null;
    private int mPieces = 0;

    public static FWDataSource getInstance() {
        if (mObj == null) {
            mObj = new FWDataSource();
        }
        return mObj;
    }

    protected FWDataSource() {
    }

    public void setContext(Context cxt) {
        this.mContext = cxt;
    }

    public boolean load(String upk, Context context) {
        try {
            MAX_BLOCK_UPGRADE = 128;
            VERSION_LENGTH = 5;
            InputStream in = context.getResources().getAssets().open(upk);
            int length = in.available();
            this.mFWData = null;
            this.mFWData = new byte[length];
            in.read(this.mFWData);
            int length2 = length - VERSION_LENGTH;
            this.mPieces = length2 / MAX_BLOCK_UPGRADE;
            if (length2 % MAX_BLOCK_UPGRADE > 0) {
                this.mPieces++;
            }
            this.mVersion = String.format("%02d%02d%02d%02d%02d", Byte.valueOf(this.mFWData[0]), Byte.valueOf(this.mFWData[1]), Byte.valueOf(this.mFWData[2]), Byte.valueOf(this.mFWData[3]), Byte.valueOf(this.mFWData[4]));
            XLog.v(TAG, "FWVersion:" + this.mVersion);
            return this.mPieces > 0;
        } catch (IOException e) {
            Log.e(TAG, "load " + upk + "fail!", e);
            return false;
        }
    }

    public boolean load(String upk, int maxBlock, int verLen) {
        MAX_BLOCK_UPGRADE = maxBlock;
        VERSION_LENGTH = verLen;
        if (this.mContext == null) {
            return false;
        }
        try {
            InputStream in = this.mContext.getResources().getAssets().open(upk);
            int length = in.available();
            this.mFWData = null;
            this.mFWData = new byte[length];
            in.read(this.mFWData);
            int length2 = length - VERSION_LENGTH;
            this.mPieces = length2 / MAX_BLOCK_UPGRADE;
            if (length2 % MAX_BLOCK_UPGRADE > 0) {
                this.mPieces++;
            }
            this.mVersion = String.format("%02d%02d%02d%02d%02d", Byte.valueOf(this.mFWData[0]), Byte.valueOf(this.mFWData[1]), Byte.valueOf(this.mFWData[2]), Byte.valueOf(this.mFWData[3]), Byte.valueOf(this.mFWData[4]));
            Log.d(TAG, "FWVersion:" + this.mVersion);
            return this.mPieces > 0;
        } catch (IOException e) {
            Log.d(TAG, "load " + upk + "fail!", e);
            return false;
        }
    }

    public int getFWSize() {
        if (this.mFWData == null) {
            return 0;
        }
        int size = this.mFWData.length - VERSION_LENGTH;
        return size;
    }

    public String getVersion() {
        return this.mVersion;
    }

    public boolean getVersionBytes(byte[] dst, int offset, int len) {
        if (this.mFWData == null || VERSION_LENGTH != len) {
            return false;
        }
        System.arraycopy(this.mFWData, 0, dst, offset, len);
        return true;
    }

    public int getMaxPieces() {
        return this.mPieces;
    }

    public int getFWDataPart(int index, byte[] dst, int offset, int length) {
        if (this.mFWData != null && this.mPieces > 0) {
            int nOffset = (MAX_BLOCK_UPGRADE * index) + VERSION_LENGTH;
            int nLength = MAX_BLOCK_UPGRADE;
            if (nOffset + nLength >= this.mFWData.length) {
                nLength = this.mFWData.length - nOffset;
            }
            if (dst.length < length) {
                return 0;
            }
            System.arraycopy(this.mFWData, nOffset, dst, offset, nLength);
            return nLength;
        }
        return 0;
    }

    public void saveData2SD(String fileRead, String fileLocal, byte[] data) {
        this.mFileRead = fileRead;
        this.mFileLocal = fileLocal;
        this.mSaveRead = data;
        new SAveDAta2SDThread().start();
    }

    private class SAveDAta2SDThread extends Thread {
        private SAveDAta2SDThread() {
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                if (Environment.getExternalStorageState().equals("mounted")) {
                    String sdpath = Environment.getExternalStorageDirectory() + "/";
                    String savePath = sdpath + "bluetens";
                    File file = new File(savePath);
                    if (!file.exists()) {
                        file.mkdir();
                    }
                    if (FWDataSource.this.mFileRead != null && FWDataSource.this.mSaveRead != null) {
                        FWDataSource.this.saveFile(savePath, FWDataSource.this.mFileRead, FWDataSource.this.mSaveRead, 0);
                    }
                    if (FWDataSource.this.mFileLocal != null) {
                        FWDataSource.this.saveFile(savePath, FWDataSource.this.mFileLocal, FWDataSource.this.mFWData, FWDataSource.VERSION_LENGTH);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public boolean saveFile(String savePath, String fileName, byte[] data, int offset) {
        try {
            File _file = new File(savePath, fileName);
            FileOutputStream fos = new FileOutputStream(_file);
            fos.write(data, offset, data.length - offset);
            fos.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean checkDataByFWData(byte[] data) {
        if (data.length >= this.mFWData.length - VERSION_LENGTH) {
            int count = 0;
            for (int i = 0; i < this.mFWData.length - VERSION_LENGTH; i++) {
                if (data[i] != this.mFWData[VERSION_LENGTH + i]) {
                    count++;
                    Log.d(TAG, " checkDataByFWData i:" + i + " read:" + ((int) data[i]) + " write:" + ((int) this.mFWData[VERSION_LENGTH + i]));
                }
            }
            Log.d(TAG, "checkDataByFWData  count:" + count);
            if (count == 0) {
                return true;
            }
        }
        return false;
    }
}
