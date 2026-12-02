package com.etek.bluetoothlib.xlib;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import com.etek.bluetoothlib.notify.ControlNotificationCenter;
import com.etek.bluetoothlib.notify.ControlNotify;

/* JADX INFO: loaded from: classes.dex */
public class XBaseServiceBind {
    private static final String LOG_TAG = "XBaseServiceBind";
    public static final int MSG_REGISTER_CLIENT = 1;
    public static final int MSG_UNREGISTER_CLIENT = 2;
    private Context mContext;
    private Messenger mMessenger;
    private Handler mServerConnectHandler;
    private boolean mIsBound = false;
    private Messenger mService = null;
    private ServiceConnection mConnection = new ServiceConnection() { // from class: com.etek.bluetoothlib.xlib.XBaseServiceBind.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) {
            XBaseServiceBind.this.mService = new Messenger(service);
            try {
                Message msg = Message.obtain((Handler) null, 1);
                msg.replyTo = XBaseServiceBind.this.mMessenger;
                XBaseServiceBind.this.mService.send(msg);
            } catch (RemoteException e) {
            }
            XBaseServiceBind.this.onServiceConnection(className, service, XBaseServiceBind.this.mServerConnectHandler);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            XBaseServiceBind.this.mService = null;
            onServiceDisconnected(className);
        }
    };

    public XBaseServiceBind(Context cxt, Handler messageHandleFromService, Handler serverConnectHandler) {
        this.mMessenger = null;
        this.mContext = cxt;
        this.mServerConnectHandler = serverConnectHandler;
        this.mMessenger = createMessengerToHandleMessagesFromService(messageHandleFromService);
    }

    public Messenger createMessengerToHandleMessagesFromService(Handler target) {
        Messenger aNewMessenger = new Messenger(target);
        return aNewMessenger;
    }

    protected void onServiceConnection(ComponentName className, IBinder service, Handler handler) {
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.reset();
        ctlNotifyCenter.addObserver(this.mContext, handler);
        sendMessageToService(ControlNotify.CTL_NOTIFY_CHECK_BT_ENABLED, 0, 0, null, null);
    }

    public void onServiceDisconnected(ComponentName className) {
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.reset();
    }

    public boolean isBound() {
        return this.mIsBound;
    }

    public void doBindService(Intent theServiceIntent) {
        this.mContext.bindService(theServiceIntent, this.mConnection, 1);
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
            this.mContext.unbindService(this.mConnection);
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

    public void doDiscovery() {
        XLog.d(LOG_TAG, "doDiscovery()");
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(160, 1, 0);
    }

    public void stopDiscovery() {
        XLog.d(LOG_TAG, "stopDiscovery()");
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(160, 0, 0);
    }

    public void connectMac(String macAddr, boolean isConnect) {
        XLog.d(LOG_TAG, "connectMac() macAddr:" + macAddr + " isConnect:" + isConnect);
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        if (isConnect) {
            ctlNotifyCenter.notify(161, 1, 0, macAddr);
        } else {
            ctlNotifyCenter.notify(161, 0, 0, macAddr);
        }
    }
}
