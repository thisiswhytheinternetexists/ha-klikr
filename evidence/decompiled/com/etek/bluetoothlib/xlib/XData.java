package com.etek.bluetoothlib.xlib;

/* JADX INFO: loaded from: classes.dex */
public class XData {
    private byte[] raw;

    public XData() {
        this.raw = null;
        this.raw = null;
    }

    public XData(byte[] src, long offset, long length) {
        this.raw = null;
        if (length > 0 && src.length > 0 && offset < src.length) {
            long len = length;
            len = offset + length > ((long) src.length) ? ((long) src.length) - offset : len;
            this.raw = new byte[(int) len];
            System.arraycopy(src, (int) offset, this.raw, 0, (int) len);
        }
    }

    public long length() {
        if (this.raw == null) {
            return 0L;
        }
        long len = this.raw.length;
        return len;
    }

    public final byte[] data() {
        return this.raw;
    }

    public final byte[] subData(int location, int length) {
        if (this.raw != null && length > 0 && location >= 0 && this.raw.length > location) {
            int len = length;
            if (location + length > this.raw.length) {
                len = this.raw.length - location;
            }
            if (len > 0) {
                byte[] dest = new byte[len];
                System.arraycopy(this.raw, location, dest, 0, len);
                return dest;
            }
        }
        return null;
    }

    public void append(byte[] data, int location, int length) {
        if (data != null && data.length != 0 && location >= 0 && location < data.length) {
            int len = length;
            if (location + length > data.length) {
                len = data.length - location;
            }
            if (this.raw == null) {
                this.raw = new byte[len];
                System.arraycopy(data, location, this.raw, 0, len);
                return;
            }
            byte[] dataFinal = new byte[this.raw.length + len];
            if (this.raw.length > 0) {
                System.arraycopy(this.raw, 0, dataFinal, 0, this.raw.length);
            }
            System.arraycopy(data, location, dataFinal, this.raw.length, len);
            this.raw = null;
            this.raw = dataFinal;
        }
    }

    public void replace(int location, int length, byte[] data) {
        if (this.raw != null && length > 0 && location >= 0) {
            if (location < this.raw.length) {
                int lenFinal = location;
                if (data != null) {
                    lenFinal += data.length;
                }
                if (location + length < this.raw.length) {
                    lenFinal += (this.raw.length - location) - length;
                }
                byte[] dataFinal = null;
                if (lenFinal > 0) {
                    dataFinal = new byte[lenFinal];
                }
                if (location > 0) {
                    System.arraycopy(this.raw, 0, dataFinal, 0, location);
                }
                int nCopy = 0 + location;
                if (data != null) {
                    System.arraycopy(data, 0, dataFinal, nCopy, data.length);
                    nCopy += data.length;
                }
                if (location + length < this.raw.length) {
                    System.arraycopy(this.raw, location + length, dataFinal, nCopy, (this.raw.length - location) - length);
                }
                this.raw = null;
                this.raw = dataFinal;
                return;
            }
            return;
        }
        if (this.raw == null && location == 0 && length > 0 && data != null && data.length > 0) {
            byte[] dataFinal2 = new byte[data.length];
            System.arraycopy(data, 0, dataFinal2, 0, data.length);
            this.raw = null;
            this.raw = dataFinal2;
        }
    }

    public void clear() {
        this.raw = null;
    }
}
