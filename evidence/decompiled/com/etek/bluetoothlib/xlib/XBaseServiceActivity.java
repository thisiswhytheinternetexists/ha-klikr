package com.etek.bluetoothlib.xlib;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.support.v7.app.ActionBarActivity;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public abstract class XBaseServiceActivity extends ActionBarActivity {
    private static final String LOG_TAG = "BaseServiceActivity";
    public static final int MSG_REGISTER_CLIENT = 1;
    public static final int MSG_UNREGISTER_CLIENT = 2;
    public Messenger mMessenger;
    private boolean mIsBound = false;
    private Messenger mService = null;
    private ServiceConnection mConnection = new ServiceConnection() { // from class: com.etek.bluetoothlib.xlib.XBaseServiceActivity.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) {
            XBaseServiceActivity.this.mService = new Messenger(service);
            try {
                Message msg = Message.obtain((Handler) null, 1);
                msg.replyTo = XBaseServiceActivity.this.mMessenger;
                XBaseServiceActivity.this.mService.send(msg);
            } catch (RemoteException e) {
            }
            Log.d("XBase", "onServiceConnection");
            XBaseServiceActivity.this.onServiceConnection(className, service);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            XBaseServiceActivity.this.mService = null;
            onServiceDisconnected(className);
        }
    };

    protected abstract Messenger createMessengerToHandleMessagesFromService();

    protected abstract void onServiceConnection(ComponentName componentName, IBinder iBinder);

    public abstract void onServiceDisconnected(ComponentName componentName);

    public boolean isBound() {
        return this.mIsBound;
    }

    public void doBindService(Intent theServiceIntent) {
        bindService(theServiceIntent, this.mConnection, 1);
        this.mIsBound = true;
    }

    public void doUnbindService() {
        if (this.mIsBound) {
            if (this.mService != null) {
                try {
                    Message msg = Message.obtain((Handler) null, 2);
                    msg.replyTo = this.mMessenger;
                    this.mService.send(msg);
                } catch (RemoteException e) {
                }
            }
            unbindService(this.mConnection);
            this.mIsBound = false;
            Log.v(LOG_TAG, "doUnbindService");
        }
    }

    public boolean sendMessageToService(int what, int arg1, int arg2, Object obj, Bundle data) {
        boolean b = true;
        if (!isBound() || this.mService == null) {
            return false;
        }
        try {
            Message msg = Message.obtain();
            msg.what = what;
            msg.arg1 = arg1;
            msg.arg2 = arg2;
            msg.obj = obj;
            msg.setData(data);
            this.mService.send(msg);
        } catch (RemoteException e) {
            b = false;
        }
        return b;
    }
}
