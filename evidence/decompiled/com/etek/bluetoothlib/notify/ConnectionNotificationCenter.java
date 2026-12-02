package com.etek.bluetoothlib.notify;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class ConnectionNotificationCenter {
    private static ConnectionNotificationCenter mDefaultNotificationCenter = null;
    private HashMap mMap = new HashMap();

    public static ConnectionNotificationCenter defaultCenter() {
        if (mDefaultNotificationCenter == null) {
            mDefaultNotificationCenter = new ConnectionNotificationCenter();
        }
        return mDefaultNotificationCenter;
    }

    public void addObserver(Object key, Handler handler) {
        this.mMap.put(key, handler);
    }

    public void removeObserver(Object key) {
        this.mMap.remove(key);
    }

    public void reset() {
        this.mMap.clear();
    }

    public void notify(int what, int arg1, int arg2, Object obj) {
        for (Map.Entry entry : this.mMap.entrySet()) {
            Handler handler = (Handler) entry.getValue();
            if (handler != null) {
                handler.obtainMessage(what, arg1, arg2, obj).sendToTarget();
            }
        }
    }

    public void notify(int what, int arg1, int arg2, Object obj, Bundle data) {
        for (Map.Entry entry : this.mMap.entrySet()) {
            Handler handler = (Handler) entry.getValue();
            if (handler != null) {
                Message msg = handler.obtainMessage(what, arg1, arg2, obj);
                msg.setData(data);
                msg.sendToTarget();
            }
        }
    }

    public void notify(int what, int arg1, int arg2) {
        for (Map.Entry entry : this.mMap.entrySet()) {
            Handler handler = (Handler) entry.getValue();
            if (handler != null) {
                handler.obtainMessage(what, arg1, arg2).sendToTarget();
            }
        }
    }

    public void notify(int what) {
        for (Map.Entry entry : this.mMap.entrySet()) {
            Handler handler = (Handler) entry.getValue();
            if (handler != null) {
                handler.obtainMessage(what).sendToTarget();
            }
        }
    }

    public void sendMessage(int what, Bundle bundle) {
        Message msg;
        for (Map.Entry entry : this.mMap.entrySet()) {
            Handler handler = (Handler) entry.getValue();
            if (handler != null && (msg = handler.obtainMessage(what)) != null) {
                msg.setData(bundle);
                handler.sendMessage(msg);
            }
        }
    }

    protected ConnectionNotificationCenter() {
        reset();
    }
}
