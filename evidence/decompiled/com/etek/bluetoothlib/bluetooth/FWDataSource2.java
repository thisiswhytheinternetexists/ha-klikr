package com.etek.bluetoothlib.bluetooth;

import com.etek.bluetoothlib.util.KLog;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class FWDataSource2 {
    private static final String TAG = "FWDataSource2";
    public static int MAX_BLOCK_UPGRADE = 512;
    private static int VERSION_LENGTH = 0;
    private static FWDataSource2 mObj = null;
    private String mVersion = null;
    private byte[] mFWData = null;
    private int mPieces = 0;

    public static FWDataSource2 getInstance() {
        if (mObj == null) {
            mObj = new FWDataSource2();
        }
        return mObj;
    }

    protected FWDataSource2() {
    }

    public boolean load(String upk) {
        try {
            File file = new File(upk);
            InputStream in = new FileInputStream(file);
            int length = in.available();
            KLog.d(" load length: " + length);
            this.mFWData = null;
            this.mFWData = new byte[length];
            in.read(this.mFWData);
            int length2 = length - VERSION_LENGTH;
            this.mPieces = length2 / MAX_BLOCK_UPGRADE;
            if (length2 % MAX_BLOCK_UPGRADE > 0) {
                this.mPieces++;
            }
            return this.mPieces > 0;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean load(String upk, int maxBlock, int verLen) {
        MAX_BLOCK_UPGRADE = maxBlock;
        VERSION_LENGTH = verLen;
        return load(upk);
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

    public byte[] getFWDataPart(int index, int offset, int length) {
        byte[] _data = null;
        if (this.mFWData != null && this.mPieces > 0) {
            int nOffset = (MAX_BLOCK_UPGRADE * index) + VERSION_LENGTH;
            int nLength = MAX_BLOCK_UPGRADE;
            if (nOffset + nLength >= this.mFWData.length) {
                nLength = this.mFWData.length - nOffset;
            }
            KLog.d(" getFWDataPart nLength: " + nLength);
            _data = new byte[nLength];
            if (_data != null) {
                System.arraycopy(this.mFWData, nOffset, _data, offset, nLength);
            }
        }
        return _data;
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
}
