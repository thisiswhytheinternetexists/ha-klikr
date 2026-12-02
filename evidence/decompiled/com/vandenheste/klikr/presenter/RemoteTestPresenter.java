package com.vandenheste.klikr.presenter;

import android.app.Dialog;
import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.xlib.XLog;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.utils.BleTools;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.view.RemoteTestActivity;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class RemoteTestPresenter {
    private RemoteTestActivity context;
    private int count;
    private String dev_local;
    private String email;
    private int ir_type;
    private String macAddr;
    private String pinCode;
    private Dialog progress1;
    private String room_local;
    private long showTime;
    private int type;
    private final String TAG = "RemoteTestPresenter";
    private final String mNewBluetensName = Constant.KlikRName;
    private boolean init = false;
    private byte STOP_TYPE_NONE = 0;
    private byte STOP_TYPE_USER_STOP = 1;
    private byte STOP_TYPE_TIME_OVER = 2;
    private byte STOP_TYPE_DEVICES_STOP = 3;
    private byte STOP_TYPE_CONNECT_FINAL = 4;
    private byte STOP_TYPE_READ_DATA_FINAL = 5;
    private byte STOP_TYPE_UPDATE = 6;
    private byte mBluetensStopType = this.STOP_TYPE_NONE;
    private boolean isConnected = false;
    private final Handler mConnectionHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.RemoteTestPresenter.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message msg) {
            XLog.v("RemoteTestPresenter", "mConnectionHandler :" + msg.what);
            switch (msg.what) {
                case 108:
                default:
                    return false;
                case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                    XLog.e("RemoteTestPresenter", "ConnectionNotify.CONN_NOTIFY_DISCOVERY");
                    NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                    int nMax = mNewDevices.count();
                    RemoteTestPresenter.this.addrList.clear();
                    for (int n = 0; n < nMax; n++) {
                        NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n);
                        BluetoothDevice bd = extBD.bluetoothDevice;
                        String name = bd.getName();
                        String address = bd.getAddress();
                        if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(address)) {
                            if (TextUtils.isEmpty(RemoteTestPresenter.this.macAddr)) {
                                int deviceListExist = MyDbUtils.getDeviceListExist(RemoteTestPresenter.this.context, address, RemoteTestPresenter.this.email);
                                if (Constant.isSelfDeviceName(name) && deviceListExist == 0) {
                                    RemoteTestPresenter.this.addrList.add(address);
                                }
                            } else {
                                BleControl.connectMac(RemoteTestPresenter.this.macAddr);
                                return false;
                            }
                        }
                    }
                    if (!RemoteTestPresenter.this.init) {
                        RemoteTestPresenter.this.init = true;
                        RemoteTestPresenter.this.mConnectionHandler.postDelayed(RemoteTestPresenter.this.check, 5000L);
                    }
                    return false;
                case 1011:
                    if (msg.arg1 == 0) {
                        KLog.d("重连");
                        KLog.d("BleControl", "doDiscovery");
                        BleControl.doDiscovery();
                    }
                    if (msg.arg1 != 0) {
                        BleControl.stopDiscovery();
                        RemoteTestPresenter.this.isConnected = true;
                        RemoteTestPresenter.this.mBluetensStopType = RemoteTestPresenter.this.STOP_TYPE_NONE;
                        if (RemoteTestPresenter.this.type == 0) {
                            BleTools.sendPin(RemoteTestPresenter.this.context, RemoteTestPresenter.this.macAddr);
                        } else {
                            BleTools.sendPin(RemoteTestPresenter.this.macAddr, RemoteTestPresenter.this.pinCode);
                        }
                    }
                    return false;
                case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                    Bundle bundle = msg.getData();
                    if (bundle != null) {
                        byte[] data = bundle.getByteArray("data");
                        String str = new String(data);
                        KLog.d("RemoteTestPresenter", "str = " + str);
                        if (!TextUtils.isEmpty(str) && str.contains("fail")) {
                            if (RemoteTestPresenter.this.type == 0) {
                                BleTools.sendPin(RemoteTestPresenter.this.context, RemoteTestPresenter.this.macAddr);
                            } else {
                                BleTools.sendPin(RemoteTestPresenter.this.macAddr, RemoteTestPresenter.this.pinCode);
                            }
                        }
                    }
                    return false;
            }
        }
    });
    Runnable check = new Runnable() { // from class: com.vandenheste.klikr.presenter.RemoteTestPresenter.2
        @Override // java.lang.Runnable
        public void run() {
            RemoteTestPresenter.this.checkCounts();
            RemoteTestPresenter.this.mConnectionHandler.removeCallbacks(this);
        }
    };
    private List<String> addrList = new ArrayList();

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public void setType(int type) {
        this.type = type;
    }

    public RemoteTestPresenter(RemoteTestActivity context, int ir_type, String dev_local, String room_local) {
        this.context = context;
        this.ir_type = ir_type;
        this.dev_local = dev_local;
        this.room_local = room_local;
        this.email = PreferenceUtils.getEmailAddr(context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkCounts() {
        this.count = this.addrList.size();
        KLog.d("count = " + this.count);
        if (this.count == 1) {
            this.macAddr = this.addrList.get(0);
            if (!TextUtils.isEmpty(this.macAddr)) {
                BleControl.connectMac(this.macAddr);
                return;
            } else {
                BleControl.stopDiscovery();
                return;
            }
        }
        if (this.count == 0) {
            this.context.createTimeOutDialog();
            BleControl.stopDiscovery();
        } else if (this.count > 1) {
            this.context.createMoreDeviceDialog();
            BleControl.stopDiscovery();
        }
    }

    public String getMacAddr() {
        return this.macAddr;
    }

    public void setInit(boolean init) {
        this.init = init;
    }

    public void search() {
        KLog.d("BleControl", "doDiscovery");
        BleControl.doDiscovery();
    }

    public void setMacAddr(String macAddr) {
        this.macAddr = macAddr;
    }

    public void addConnectionNotificationCenterHandler() {
        ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
        connNotifyCenter.addObserver(this.context, this.mConnectionHandler);
    }

    public void removeNotication() {
        ConnectionNotificationCenter.defaultCenter().removeObserver(this.context);
    }

    public void removeCallback() {
        this.mConnectionHandler.removeCallbacks(this.check);
    }

    public void closeConnection() {
        KLog.d("macAddr = " + this.macAddr);
        if (!TextUtils.isEmpty(this.macAddr) && BleControl.isConnectMac(this.macAddr)) {
            BleControl.disconnecttMac(this.macAddr);
        }
    }

    public void sendCMD(String cmd) {
        if (!TextUtils.isEmpty(this.macAddr)) {
            if (!BleControl.isConnectMac(this.macAddr)) {
                BleControl.connectMac(this.macAddr, false);
            } else {
                sendData(cmd);
            }
        }
    }

    private void sendData(String cmd) {
        if (!TextUtils.isEmpty(cmd) && cmd.contains(">irda")) {
            KLog.d("RemoteTestPresenter", "power = " + cmd);
            BleTools.writeOldUpdateData(this.macAddr, cmd.getBytes());
            KLog.d("RemoteTestPresenter", "send cmd");
        }
    }
}
