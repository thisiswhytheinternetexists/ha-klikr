package com.etek.bluetoothlib.bluetooth;

/* JADX INFO: loaded from: classes.dex */
public class BufferCache {
    private byte[] mBuffer;
    private int mCurIdx = 0;
    private byte[] mEndByte = new byte[2];
    private int mSize;

    public BufferCache(int size) {
        this.mBuffer = new byte[size];
        this.mSize = size;
        this.mEndByte[0] = 13;
        this.mEndByte[1] = 10;
    }

    public boolean append(byte bData) {
        if (this.mCurIdx >= this.mSize) {
            return false;
        }
        byte[] bArr = this.mBuffer;
        int i = this.mCurIdx;
        this.mCurIdx = i + 1;
        bArr[i] = bData;
        return true;
    }

    public boolean append(byte[] data) {
        if (this.mCurIdx + data.length >= this.mSize) {
            return false;
        }
        for (byte b : data) {
            byte[] bArr = this.mBuffer;
            int i = this.mCurIdx;
            this.mCurIdx = i + 1;
            bArr[i] = b;
        }
        return true;
    }

    public byte[] appendRestSegment(byte bData) {
        byte[] restData;
        if (bData == this.mEndByte[1] && getLastDataByByte() == this.mEndByte[0]) {
            if (append(bData)) {
                restData = getDataBuff();
            } else {
                restData = new byte[this.mSize + 1];
                System.arraycopy(this.mBuffer, 0, restData, 0, this.mSize);
                restData[this.mSize] = bData;
            }
            clear();
            return restData;
        }
        if (isFull()) {
            byte[] restData2 = getDataBuff();
            clear();
            append(bData);
            return restData2;
        }
        append(bData);
        return null;
    }

    public boolean isFull() {
        return this.mCurIdx >= this.mSize;
    }

    public void clear() {
        for (int i = 0; i < this.mCurIdx; i++) {
            this.mBuffer[i] = 0;
        }
        this.mCurIdx = 0;
    }

    public void clear(int startIdx) {
        for (int i = startIdx; i < this.mCurIdx; i++) {
            this.mBuffer[i] = 0;
        }
        this.mCurIdx = startIdx;
    }

    public byte[] getDataBuff() {
        byte[] data = new byte[this.mCurIdx];
        System.arraycopy(this.mBuffer, 0, data, 0, this.mCurIdx);
        return data;
    }

    public byte getLastDataByByte() {
        if (this.mCurIdx > 0) {
            return this.mBuffer[this.mCurIdx - 1];
        }
        return (byte) 0;
    }
}
