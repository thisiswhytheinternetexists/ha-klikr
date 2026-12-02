package com.etek.bluetoothlib.xlib;

import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public abstract class XBaseService extends Service {
    private static final String LOG_TAG = "BaseService";
    public static final int MSG_BLE_CONN = 12;
    public static final int MSG_BLE_UNCONN = 11;
    public static final String MSG_CONNECT_BLE = "android.bluetooth.adapter.action.STATE_CHANGED";
    public static final int MSG_REGISTER_CLIENT = 1;
    public static final int MSG_UNREGISTER_CLIENT = 2;
    Messenger mMessenger;
    private NotificationManager mNM = null;
    private boolean mFirstNotification = true;
    ArrayList<Messenger> mClients = new ArrayList<>();
    private Object mSafeSyncObject = new Object();
    private BroadcastReceiver mConnectivityChangeReceiver = new BroadcastReceiver() { // from class: com.etek.bluetoothlib.xlib.XBaseService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.v(XBaseService.LOG_TAG, "mConnectivityChangeReceiver action:" + action);
            if (XBaseService.MSG_CONNECT_BLE.equals(action)) {
                int state = intent.getIntExtra("android.bluetooth.adapter.extra.STATE", 0);
                Log.v(XBaseService.LOG_TAG, "mConnectivityChangeReceiver ACTION_STATE_CHANGED state:" + state);
                if (state == 12) {
                    XBaseService.this.sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_BLE_STATE_CHANGED, 1, 0, "");
                } else if (state == 10) {
                    XBaseService.this.sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_BLE_STATE_CHANGED, 0, 0, "");
                }
            }
        }
    };

    protected abstract void onClientRegister(Object obj);

    protected abstract void onClientUnregister(Object obj);

    protected abstract void onIncomingMsgHandling(Message message);

    class IncomingHandler extends Handler {
        public IncomingHandler(Looper looper) {
            super(looper);
        }

        public IncomingHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Log.v(XBaseService.LOG_TAG, "IncomingHandler:msg.what=" + msg.what);
            switch (msg.what) {
                case 1:
                    XBaseService.this.mClients.clear();
                    XBaseService.this.mClients.add(msg.replyTo);
                    XBaseService.this.onClientRegister(msg.replyTo);
                    break;
                case 2:
                    XBaseService.this.mClients.remove(msg.replyTo);
                    XBaseService.this.onClientUnregister(msg.replyTo);
                    break;
                default:
                    XBaseService.this.onIncomingMsgHandling(msg);
                    break;
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        Log.v(LOG_TAG, "onCreate");
        this.mNM = (NotificationManager) getSystemService("notification");
        IntentFilter connFilter = new IntentFilter();
        connFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        connFilter.addAction(MSG_CONNECT_BLE);
        registerReceiver(this.mConnectivityChangeReceiver, connFilter);
        IncomingHandler incomingHandler = new IncomingHandler();
        this.mMessenger = new Messenger(incomingHandler);
    }

    @Override // android.app.Service
    public void onDestroy() {
        unregisterReceiver(this.mConnectivityChangeReceiver);
        super.onDestroy();
    }

    @Override // android.app.Service
    public void onStart(Intent intent, int startId) {
        Log.v(LOG_TAG, "onStart");
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        Log.v(LOG_TAG, "onBind");
        return this.mMessenger.getBinder();
    }

    protected void sendMessageToActivity(int what, int arg1, int arg2) {
        for (int i = this.mClients.size() - 1; i >= 0; i--) {
            try {
                this.mClients.get(i).send(Message.obtain(null, what, arg1, arg2));
            } catch (RemoteException e) {
                this.mClients.remove(i);
            }
        }
    }

    protected void sendMessageToActivity(int what, int arg1, int arg2, Object obj) {
        for (int i = this.mClients.size() - 1; i >= 0; i--) {
            try {
                Message msg = Message.obtain();
                msg.what = what;
                msg.arg1 = arg1;
                msg.arg2 = arg2;
                msg.obj = obj;
                this.mClients.get(i).send(msg);
            } catch (RemoteException e) {
                this.mClients.remove(i);
            }
        }
    }

    protected void sendMessageToActivity(int what, int arg1, int arg2, Object obj, Bundle data) {
        for (int i = this.mClients.size() - 1; i >= 0; i--) {
            try {
                Message msg = Message.obtain();
                msg.what = what;
                msg.arg1 = arg1;
                msg.arg2 = arg2;
                msg.obj = obj;
                msg.setData(data);
                this.mClients.get(i).send(msg);
            } catch (RemoteException e) {
                this.mClients.remove(i);
            }
        }
    }

    protected void startRenderActivity(String classNameActivity) {
        Intent newIntent = new Intent(classNameActivity);
        newIntent.setFlags(268435456);
        startActivity(newIntent);
    }
}
