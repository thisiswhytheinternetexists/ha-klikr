package com.vandenheste.klikr.presenter;

import android.app.Dialog;
import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack;
import com.etek.bluetoothlib.bluetooth.UpdateManager;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.XByteFormat;
import com.etek.bluetoothlib.xlib.XLog;
import com.vandenheste.klikr.update.FirmwareUpdate;
import com.vandenheste.klikr.update.IRUpdateUtils;
import com.vandenheste.klikr.utils.BleTools;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.view.UpdateActivity;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class UpdatePresenter {
    private UpdateActivity context;
    private List<BluetoothDevice> list;
    private FirmwareUpdate mFirmwareUpdate;
    private String macAddr;
    private Dialog progress1;
    private long showTime;
    private int total;
    private IRUpdateUtils updateUtils;
    private final String TAG = "UpdatePresenter";
    private final String defaultDeviceName = Constant.KlikRName;
    private boolean isFinised = false;
    private final Handler mConnectionHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.UpdatePresenter.1
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message msg) {
            XLog.v("UpdatePresenter", "mConnectionHandler :" + msg.what);
            switch (msg.what) {
                case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                    XLog.e("UpdatePresenter", "ConnectionNotify.CONN_NOTIFY_DISCOVERY");
                    NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                    int nMax = mNewDevices.count();
                    UpdatePresenter.this.list.clear();
                    for (int n = 0; n < nMax; n++) {
                        NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n);
                        BluetoothDevice bd = extBD.bluetoothDevice;
                        String name = bd.getName();
                        String address = bd.getAddress();
                        if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(address) && Constant.isSelfDeviceName(name)) {
                            UpdatePresenter.this.list.add(bd);
                        }
                    }
                    UpdatePresenter.this.context.refresh();
                    break;
                case 1011:
                    if (msg.arg1 == 0) {
                        KLog.d("重连");
                        KLog.d("BleControl", "doDiscovery");
                        BleControl.doDiscovery();
                    }
                    if (msg.arg1 != 0) {
                        UpdatePresenter.this.isFinised = false;
                        BleControl.stopDiscovery();
                        UpdatePresenter.this.closeProgress();
                        UpdatePresenter.this.mConnectionHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.UpdatePresenter.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                UpdatePresenter.this.mFirmwareUpdate.firmwareUpdateStart(PreferenceUtils.getPinCode(UpdatePresenter.this.context), UpdatePresenter.this.deviceCallBack);
                            }
                        }, 500L);
                    }
                    break;
                case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                    Bundle bundle = msg.getData();
                    if (bundle != null) {
                        byte[] data = bundle.getByteArray("data");
                        String str = new String(data);
                        Log.d("UpdatePresenter", "str = " + str);
                        if (!UpdatePresenter.this.isFinised) {
                            UpdatePresenter.this.mFirmwareUpdate.resultDataOpter(data);
                        }
                    }
                    break;
            }
            return false;
        }
    });
    private Runnable close = new Runnable() { // from class: com.vandenheste.klikr.presenter.UpdatePresenter.2
        @Override // java.lang.Runnable
        public void run() {
            if (System.currentTimeMillis() - UpdatePresenter.this.showTime < Constant.LEARN_TIME_OUT) {
                UpdatePresenter.this.mConnectionHandler.postDelayed(this, Constant.LEARN_TIME_OUT);
            } else if (UpdatePresenter.this.progress1 != null && UpdatePresenter.this.progress1.isShowing()) {
                UpdatePresenter.this.closeProgress();
            }
        }
    };
    private ControlDeviceCallBack deviceCallBack = new ControlDeviceCallBack() { // from class: com.vandenheste.klikr.presenter.UpdatePresenter.3
        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public boolean writeData(byte[] data) {
            if (data.length < 10) {
                Log.d("UpdatePresenter", " ControlDeviceCallBack writeData:" + new String(data));
            } else {
                XLog.i("UpdatePresenter", "writeData:" + XByteFormat.bytesToStr(data, 0, data.length));
            }
            String ss = new String(data);
            if (ss.contains("ota")) {
                Log.d("UpdatePresenter", ss);
            }
            BleTools.writeFirmwareUpdateData(UpdatePresenter.this.macAddr, data, 20);
            return true;
        }

        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public byte[] readData(int len) {
            return new byte[0];
        }

        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public void sendUpdateInfo(final byte state, int progress, final String msgInfo) {
            UpdatePresenter.this.context.runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.presenter.UpdatePresenter.3.1
                @Override // java.lang.Runnable
                public void run() {
                    switch (state) {
                        case 1:
                            UpdatePresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 2:
                            UpdatePresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 3:
                            UpdatePresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 4:
                            UpdatePresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 5:
                            UpdatePresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 6:
                            UpdatePresenter.this.context.setUpdateText(msgInfo);
                            break;
                    }
                }
            });
        }

        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public void responseAskWorkStateOver(UpdateManager.RestData restData) {
        }
    };
    private Runnable connect = new Runnable() { // from class: com.vandenheste.klikr.presenter.UpdatePresenter.4
        @Override // java.lang.Runnable
        public void run() {
            UpdatePresenter.this.showLoading(0);
        }
    };

    public UpdatePresenter(UpdateActivity context, List<BluetoothDevice> list) {
        this.list = list;
        this.context = context;
        this.mFirmwareUpdate = new FirmwareUpdate(context, null);
    }

    public void addConnectionNotificationCenterHandler() {
        ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
        connNotifyCenter.addObserver(this.context, this.mConnectionHandler);
    }

    public void removeNotication() {
        ConnectionNotificationCenter.defaultCenter().removeObserver(this.context);
        BleControl.stopDiscovery();
        this.mFirmwareUpdate.firmwareUpdateExit();
    }

    public void searchDevice() {
        KLog.d("BleControl", "doDiscovery");
        BleControl.doDiscovery();
    }

    public void showLoading(int id) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeProgress() {
        if (this.progress1 != null && this.progress1.isShowing()) {
            Log.d("UpdatePresenter", "close progress");
            this.progress1.dismiss();
        }
    }

    public void connectDevice(String mac) {
        if (!TextUtils.isEmpty(mac)) {
            if (!TextUtils.isEmpty(this.macAddr) && BleControl.isConnectMac(this.macAddr)) {
                BleControl.disconnecttMac(this.macAddr);
            }
            if (!BleControl.isConnectMac(mac)) {
                this.macAddr = mac;
                BleControl.connectMac(mac, false);
            }
        }
    }

    public void closeConnection() {
        if (!TextUtils.isEmpty(this.macAddr) && BleControl.isConnectMac(this.macAddr)) {
            BleControl.disconnecttMac(this.macAddr);
        }
    }
}
