package com.vandenheste.klikr.presenter;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;
import com.etek.bluetoothlib.bluetooth.BluetensShell;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.notify.ControlNotificationCenter;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.xlib.XLog;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.view.SearchDevicesActivity;
import com.vandenheste.klikr.view.SelectDeviceTypeActivity;

/* JADX INFO: loaded from: classes.dex */
public class SearchDevicePresenter {
    private BluetensShell bluetensShell;
    private SearchDevicesActivity context;
    public final String TAG = "SearchDevicePresenter";
    private final int REQUEST_ENABLE_BT = 1;
    private String mDefBluensMac = null;
    private final String mNewBluetensName = "xjb2";
    private Handler mControlNotifyHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.SearchDevicePresenter.1
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message msg) {
            XLog.v("SearchDevicePresenter", "mControlNotifyHandler sendMessageToService:" + msg.what);
            SearchDevicePresenter.this.context.sendMessageToService(msg.what, msg.arg1, msg.arg2, msg.obj, msg.getData());
            switch (msg.what) {
                case 161:
                    if (msg.arg1 == 0 || 1 == msg.arg1) {
                    }
                    break;
            }
            return false;
        }
    });
    private byte STOP_TYPE_NONE = 0;
    private byte STOP_TYPE_USER_STOP = 1;
    private byte STOP_TYPE_TIME_OVER = 2;
    private byte STOP_TYPE_DEVICES_STOP = 3;
    private byte STOP_TYPE_CONNECT_FINAL = 4;
    private byte STOP_TYPE_READ_DATA_FINAL = 5;
    private byte STOP_TYPE_UPDATE = 6;
    private byte mBluetensStopType = this.STOP_TYPE_NONE;
    private final Handler mConnectionHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.SearchDevicePresenter.2
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message msg) {
            XLog.v("SearchDevicePresenter", "mConnectionHandler :" + msg.what);
            switch (msg.what) {
                case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                    XLog.e("SearchDevicePresenter", "ConnectionNotify.CONN_NOTIFY_DISCOVERY");
                    NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                    int nMax = mNewDevices.count();
                    for (int n = 0; n < nMax; n++) {
                        NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n);
                        BluetoothDevice bd = extBD.bluetoothDevice;
                        String name = bd.getName();
                        String address = bd.getAddress();
                        if (name != null && !name.isEmpty()) {
                            if (SearchDevicePresenter.this.mDefBluensMac != null && !SearchDevicePresenter.this.mDefBluensMac.isEmpty()) {
                                if (SearchDevicePresenter.this.mDefBluensMac.equals(address)) {
                                    BleControl.stopDiscovery();
                                    BleControl.connectMac(SearchDevicePresenter.this.mDefBluensMac);
                                }
                            } else if (name.contains("xjb2")) {
                                SearchDevicePresenter.this.mDefBluensMac = address;
                                BleControl.connectMac(SearchDevicePresenter.this.mDefBluensMac);
                            }
                        }
                    }
                    break;
                case 1011:
                    if (msg.arg1 == 0) {
                    }
                    if (msg.arg1 != 0) {
                        BleControl.stopDiscovery();
                        SearchDevicePresenter.this.mBluetensStopType = SearchDevicePresenter.this.STOP_TYPE_NONE;
                        Log.d("SearchDevicePresenter", "连接成功");
                        BleControl.disconnecttMac(SearchDevicePresenter.this.mDefBluensMac);
                        SearchDevicePresenter.this.connectSuccess();
                    }
                    break;
            }
            return false;
        }
    });

    public SearchDevicePresenter(SearchDevicesActivity context) {
        this.context = context;
    }

    public class IncomingHandler extends Handler {
        public IncomingHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
            connNotifyCenter.notify(msg.what, msg.arg1, msg.arg2, msg.obj, msg.getData());
            XLog.v("SearchDevicePresenter", "IncomingHandler :" + msg.what);
            switch (msg.what) {
                case 1000:
                    if (msg.arg1 == 0) {
                        Intent enableBtIntent = new Intent("android.bluetooth.adapter.action.REQUEST_ENABLE");
                        SearchDevicePresenter.this.context.startActivityForResult(enableBtIntent, 1);
                    } else {
                        KLog.d("BleControl", "doDiscovery");
                        BleControl.doDiscovery();
                    }
                    break;
                case 1011:
                    XLog.e("SearchDevicePresenter", "CONN_NOTIFY_CONNECTION arg1:" + msg.arg1 + " " + ((String) msg.obj));
                    if (1 == msg.arg1 || msg.arg1 == 0) {
                    }
                    break;
                case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                    Bundle bundle = msg.getData();
                    if (bundle != null) {
                    }
                    break;
            }
        }
    }

    public IncomingHandler getIncomHanlder() {
        return new IncomingHandler();
    }

    public void serviceConntection() {
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.reset();
        ctlNotifyCenter.addObserver(this, this.mControlNotifyHandler);
    }

    public void serviceDisconnected() {
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.reset();
    }

    public void activityResult(int requestCode, int resultCode, Intent data) {
        Log.d("SearchDevicePresenter", "onActivityResult");
        if (requestCode == 1 && resultCode == 0) {
            Toast.makeText(this.context, R.string.bluetooth_not_enable, 1).show();
        } else {
            this.context.sendMessageToService(160, 0, 0, null, null);
        }
    }

    public void connectSuccess() {
        Intent intent = new Intent(this.context, (Class<?>) SelectDeviceTypeActivity.class);
        intent.putExtra("room_id", this.context.getRoomId());
        this.context.startActivity(intent);
        this.context.finish();
    }
}
