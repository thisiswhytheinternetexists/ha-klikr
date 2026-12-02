package com.etek.bluetoothlib.bluetooth;

import android.util.Log;
import com.etek.bluetoothlib.util.BodyTonerCmdFormaterListener;
import com.etek.bluetoothlib.util.XByteFormat;
import com.etek.bluetoothlib.xlib.XData;
import com.etek.bluetoothlib.xlib.XLog;
import com.etek.bluetoothlib.xlib.XRange;

/* JADX INFO: loaded from: classes.dex */
public class BodyTonerCmdFormater {
    public static final int kBtCmdMinLength = 3;
    private static final byte shellEndCh1 = 13;
    private static final byte shellEndCh2 = 10;
    private XData _rcvBuf;
    private static final String TAG = BodyTonerCmdFormater.class.getSimpleName();
    private static int pushReceivedZeroCount = 0;
    public static boolean isShellAskSync = false;
    private boolean isShellCmdMode = false;
    private boolean isShellWork = false;
    private BodyTonerCmdFormaterListener _listener = null;

    public boolean isShellCmdMode() {
        return this.isShellCmdMode;
    }

    public static int getPushReceivedZeroCount() {
        return pushReceivedZeroCount;
    }

    public static void setPushReceivedZeroCountZero() {
        pushReceivedZeroCount = 0;
    }

    public void setShellCmdMode(boolean isShllCmdMode, boolean isShellWork) {
        XLog.i(TAG, "*************** setShellCmdMode isShllCmdMode :" + isShllCmdMode);
        pushReceivedZeroCount = 0;
        this.isShellCmdMode = isShllCmdMode;
        this.isShellWork = isShellWork;
        clear();
    }

    public void registerListener(BodyTonerCmdFormaterListener listener) {
        this._listener = listener;
    }

    public void clear() {
        this._rcvBuf.clear();
    }

    public void pushReceivedData(byte[] data, String macAddr) {
        if (data != null && data.length > 0) {
            XLog.i(TAG, "*************** pushReceivedData src :" + XByteFormat.bytesToStr(data, 0, data.length));
            XLog.i(TAG, "pushReceivedData isShellCmdMode  :" + new String(data));
            this._rcvBuf.append(data, 0, data.length);
            if (this._rcvBuf.length() > 512 && this._rcvBuf.data() != null) {
                boolean isAllZero = true;
                byte[] c = this._rcvBuf.data();
                int i = 0;
                while (true) {
                    if (i >= 512) {
                        break;
                    }
                    if (c[i] == 0) {
                        i++;
                    } else {
                        isAllZero = false;
                        break;
                    }
                }
                if (isAllZero) {
                    this._rcvBuf.replace(0, 512, null);
                    pushReceivedZeroCount++;
                }
            }
        }
        XLog.i(TAG, "pushReceivedData _rcvBuf.length():" + this._rcvBuf.length());
        while (this._rcvBuf.length() >= 1) {
            byte[] c2 = this._rcvBuf.data();
            if (c2 != null) {
                XLog.i(TAG, "pushReceivedData shell 2:" + XByteFormat.bytesToStr(c2, 0, c2.length));
            }
            XRange r = fetchShell(c2);
            XLog.i(TAG, "pushReceivedData shell 3 r.location:" + r.location + "  r.length:" + r.length);
            if (r.length > 0) {
                XLog.v(TAG, "FETCHED: shell range:" + r.location + "," + r.length);
                notifyReceivedCommand(this._rcvBuf.subData(r.location, r.length), macAddr);
                r.location = 0;
                this._rcvBuf.replace(r.location, r.length, null);
            } else {
                return;
            }
        }
    }

    private final XRange fetch(byte[] c) {
        int n = 0;
        int nMax = c.length;
        XRange r = new XRange();
        int _maxLen = 40;
        while (true) {
            if (n >= nMax) {
                break;
            }
            if (85 == c[n] && n + 1 < nMax) {
                int len = c[n + 1] & 255;
                if (Utils.isCheckUpdateData && n + 2 < nMax) {
                    if (c[n + 2] > 51) {
                        n += 2;
                        Log.d(TAG, "fetch continue len" + len + " n:" + n);
                    } else if (c[n + 2] == 7 || c[n + 2] == 31) {
                        _maxLen = 132;
                    }
                }
                if (n + len + 3 > nMax && len < _maxLen) {
                    r.length = 0;
                    break;
                }
                if (n + len + 3 <= nMax) {
                    byte crc = BLTDeviceCommandConstants.btCrc(c, n + 1, len + 1);
                    Log.d(TAG, "fetch crc:" + ((int) crc) + " = " + ((int) c[n + len + 2]));
                    if (crc == c[n + len + 2]) {
                        r.location = n + 2;
                        r.length = len;
                        break;
                    }
                }
            }
            n++;
        }
        return r;
    }

    private final XRange fetchShell(byte[] c) {
        int n = 0;
        int nMax = c.length;
        XRange r = new XRange();
        r.location = 0;
        while (true) {
            if (n >= nMax) {
                break;
            }
            if (c[n] != 0) {
                r.location = n;
                break;
            }
            n++;
        }
        Log.d(TAG, "fetch isShellAskSync:" + isShellAskSync + " isShellWork:" + this.isShellWork);
        while (true) {
            if (n >= nMax) {
                break;
            }
            if (13 == c[n]) {
                if (n + 1 < nMax && 10 == c[n + 1]) {
                    r.length = n + 2;
                } else if (!this.isShellWork || isShellAskSync) {
                    r.length = n + 1;
                }
            } else if (10 == c[n] && n > 0 && c[n - 1] == 63) {
                if (n + 1 < nMax && 10 == c[n + 1]) {
                    r.location = n - 1;
                    r.length = n + 2;
                }
            } else {
                if (isShellAskSync && c[n] == 63) {
                    isShellAskSync = false;
                    r.location = n;
                    r.length = n + 1;
                    break;
                }
                if (n >= 511) {
                    r.length = n + 1;
                    break;
                }
                n++;
            }
        }
        if (isShellAskSync && r.length > 0) {
            isShellAskSync = false;
        }
        return r;
    }

    private void notifyReceivedCommand(byte[] data, String macAddr) {
        XLog.v(TAG, "  notifyReceivedCommand _listener:" + this._listener);
        if (this._listener != null) {
            this._listener.OnCommandReady(data, macAddr);
        }
    }

    public BodyTonerCmdFormater() {
        this._rcvBuf = null;
        this._rcvBuf = new XData();
    }

    private byte[][] parseDataToArray(byte[] value) {
        int n = 0;
        if (value.length <= 5) {
            return new byte[][]{value};
        }
        for (byte b : value) {
            if (b == 85) {
                n++;
            }
        }
        if (n > 0) {
            byte[][] dataArray = new byte[n][];
            int n2 = 0;
            for (int i = 0; i < value.length; i++) {
                if (value[i] == 85) {
                    int j = i + 1;
                    while (j < value.length && value[j] != 85) {
                        j++;
                    }
                    Log.d(TAG, " parseDataToArray i:" + i + " j:" + j + " dec:" + (j - i) + " n:" + n2);
                    if (i != j) {
                        dataArray[n2] = new byte[j - i];
                        Log.d(TAG, " parseDataToArray  dec:" + (j - i) + " n:" + n2);
                        System.arraycopy(value, i, dataArray[n2], 0, j - i);
                    } else {
                        dataArray[n2] = null;
                    }
                    n2++;
                }
            }
            return dataArray;
        }
        return (byte[][]) null;
    }
}
