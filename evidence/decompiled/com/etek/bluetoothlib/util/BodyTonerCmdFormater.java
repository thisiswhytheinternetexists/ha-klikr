package com.etek.bluetoothlib.util;

import android.util.Log;
import com.etek.bluetoothlib.xlib.XData;
import com.etek.bluetoothlib.xlib.XLog;
import com.etek.bluetoothlib.xlib.XRange;

/* JADX INFO: loaded from: classes.dex */
public class BodyTonerCmdFormater {
    private static final String TAG = BodyTonerCmdFormater.class.getSimpleName();
    public static boolean isShellAskSync = false;
    public static final int kBtCmdMinLength = 1;
    private XData _rcvBuf;
    private byte shellEndCh1 = 13;
    private byte shellEndCh2 = 10;
    private BodyTonerCmdFormaterListener _listener = null;

    public void registerListener(BodyTonerCmdFormaterListener listener) {
        this._listener = listener;
    }

    public void clear() {
        this._rcvBuf.clear();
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
        while (true) {
            if (n >= nMax) {
                break;
            }
            if (this.shellEndCh1 == c[n]) {
                if (n + 1 < nMax && this.shellEndCh2 == c[n + 1]) {
                    r.length = n + 2;
                } else {
                    r.length = n + 1;
                }
            } else if (this.shellEndCh2 == c[n] && n > 0 && c[n - 1] == 63) {
                if (n + 1 < nMax && this.shellEndCh2 == c[n + 1]) {
                    r.location = n - 1;
                    r.length = n + 2;
                }
            } else {
                if (n >= 511) {
                    r.length = n + 1;
                    break;
                }
                n++;
            }
        }
        return r;
    }

    public void pushReceivedData(byte[] data, String macAddr) {
        if (data != null && data.length > 0) {
            XLog.i(TAG, "pushReceivedData:" + XByteFormat.bytesToStr(data, 0, data.length));
            this._rcvBuf.append(data, 0, data.length);
        }
        XLog.i(TAG, "pushReceivedData _rcvBuf.length():" + this._rcvBuf.length());
        while (this._rcvBuf.length() >= 1) {
            byte[] c = this._rcvBuf.data();
            if (c != null) {
                XLog.i(TAG, "pushReceivedData shell 2:" + XByteFormat.bytesToStr(c, 0, c.length));
            }
            XRange r = fetchShell(c);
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

    public void pushReceivedDataNotification(byte[] data, String macAddr) {
        Log.d(TAG, "pushReceivedDataNotification: data:" + data);
        if (data != null && data.length > 0) {
            notifyReceivedCommand(data, macAddr);
        }
    }

    private final XRange fetch(byte[] c) {
        int n = 0;
        int nMax = c.length;
        XRange r = new XRange();
        while (true) {
            if (n >= nMax) {
                break;
            }
            if (85 == c[n] && n + 1 < nMax) {
                byte len = c[n + 1];
                if (n + len + 3 > nMax && len < 40) {
                    r.length = 0;
                    break;
                }
                if (n + len + 3 <= nMax) {
                    byte crc = DeviceCommand.btCrc(c, n + 1, len + 1);
                    if (crc == c[n + len + 2]) {
                        r.location = n + 2;
                        r.length = len;
                        break;
                    }
                } else {
                    continue;
                }
            }
            n++;
        }
        return r;
    }

    private void notifyReceivedCommand(byte[] data, String macAddr) {
        if (this._listener != null) {
            this._listener.OnCommandReady(data, macAddr);
        }
    }

    public BodyTonerCmdFormater() {
        this._rcvBuf = null;
        this._rcvBuf = new XData();
    }
}
