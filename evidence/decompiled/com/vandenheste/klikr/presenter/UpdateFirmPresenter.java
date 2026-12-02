package com.vandenheste.klikr.presenter;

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
import com.etek.bluetoothlib.xlib.XLog;
import com.vandenheste.klikr.update.FirmwareUpdate;
import com.vandenheste.klikr.utils.BleTools;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.view.UpdateFirmActivity;
import com.vandenheste.klikr.view.dialog.LoadingBar;

/* JADX INFO: loaded from: classes.dex */
public class UpdateFirmPresenter {
    private UpdateFirmActivity context;
    private LoadingBar loadingBar;
    private FirmwareUpdate mFirmwareUpdate;
    private String macAddr;
    private long showTime;
    private boolean success;
    private final String TAG = "UpdatePresenter";
    private final String defaultDeviceName = Constant.KlikRName;
    private boolean isFinised = false;
    private final Handler mConnectionHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.UpdateFirmPresenter.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message msg) {
            XLog.v("UpdatePresenter", "mConnectionHandler :" + msg.what);
            switch (msg.what) {
                case 108:
                default:
                    return false;
                case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                    XLog.e("UpdatePresenter", "ConnectionNotify.CONN_NOTIFY_DISCOVERY");
                    NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                    int nMax = mNewDevices.count();
                    if (TextUtils.isEmpty(UpdateFirmPresenter.this.macAddr)) {
                        return false;
                    }
                    for (int n = 0; n < nMax; n++) {
                        NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n);
                        BluetoothDevice bd = extBD.bluetoothDevice;
                        String name = bd.getName();
                        String address = bd.getAddress();
                        if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(address) && Constant.isSelfDeviceName(name) && UpdateFirmPresenter.this.macAddr.contains(address)) {
                            BleControl.connectMac(UpdateFirmPresenter.this.macAddr, false);
                        }
                    }
                    return false;
                case 1011:
                    if (msg.arg1 == 0 && !UpdateFirmPresenter.this.success) {
                        UpdateFirmPresenter.this.context.showFailDialog();
                    }
                    if (msg.arg1 != 0) {
                        UpdateFirmPresenter.this.isFinised = false;
                        BleControl.stopDiscovery();
                        KLog.d("connect success");
                        UpdateFirmPresenter.this.mConnectionHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.UpdateFirmPresenter.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                UpdateFirmPresenter.this.mConnectionHandler.removeCallbacks(this);
                                UpdateFirmPresenter.this.mFirmwareUpdate.firmwareUpdateStart(PreferenceUtils.getPinCode(UpdateFirmPresenter.this.context), UpdateFirmPresenter.this.deviceCallBack);
                            }
                        }, 500L);
                    }
                    return false;
                case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                    Bundle bundle = msg.getData();
                    if (bundle != null) {
                        byte[] data = bundle.getByteArray("data");
                        String str = new String(data);
                        Log.d("UpdatePresenter", "str = " + str);
                        if (!UpdateFirmPresenter.this.isFinised) {
                            UpdateFirmPresenter.this.mFirmwareUpdate.resultDataOpter(data);
                        }
                    }
                    return false;
            }
        }
    });
    private ControlDeviceCallBack deviceCallBack = new AnonymousClass2();

    public UpdateFirmPresenter(String macAddr) {
        this.macAddr = macAddr;
    }

    public UpdateFirmPresenter(UpdateFirmActivity context) {
        this.context = context;
        this.mFirmwareUpdate = new FirmwareUpdate(context, null);
        this.loadingBar = new LoadingBar(context);
        this.loadingBar.setCancelable(false);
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
        BleControl.stopDiscovery();
        this.mFirmwareUpdate.firmwareUpdateExit();
    }

    public void searchDevice() {
        KLog.d("BleControl", "doDiscovery");
        BleControl.doDiscovery();
    }

    public void startUpdate() {
        this.mFirmwareUpdate.firmwareUpdateStart(this.deviceCallBack);
    }

    /* JADX INFO: renamed from: com.vandenheste.klikr.presenter.UpdateFirmPresenter$2, reason: invalid class name */
    class AnonymousClass2 implements ControlDeviceCallBack {
        AnonymousClass2() {
        }

        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public boolean writeData(byte[] data) {
            if (data.length < 10) {
                KLog.d(" ControlDeviceCallBack writeData:" + new String(data));
            }
            String ss = new String(data);
            if (ss.contains("ota")) {
                Log.d("UpdatePresenter", ss);
            }
            BleTools.writeSrcDataDirectUpdateData(UpdateFirmPresenter.this.macAddr, data, 20);
            return true;
        }

        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public byte[] readData(int len) {
            return new byte[0];
        }

        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public void sendUpdateInfo(final byte state, final int progress, final String msgInfo) {
            UpdateFirmPresenter.this.context.runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.presenter.UpdateFirmPresenter.2.1
                @Override // java.lang.Runnable
                public void run() {
                    switch (state) {
                        case 1:
                            UpdateFirmPresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 2:
                            UpdateFirmPresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 3:
                            UpdateFirmPresenter.this.context.setUpdateText(msgInfo);
                            break;
                        case 4:
                            UpdateFirmPresenter.this.context.refreshProgress(progress);
                            break;
                        case 5:
                            UpdateFirmPresenter.this.context.setUpdateText(msgInfo);
                            UpdateFirmPresenter.this.success = true;
                            BleControl.disconnecttMac(UpdateFirmPresenter.this.macAddr);
                            UpdateFirmPresenter.this.loadingBar.show();
                            UpdateFirmPresenter.this.mConnectionHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.UpdateFirmPresenter.2.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    UpdateFirmPresenter.this.loadingBar.close();
                                    UpdateFirmPresenter.this.mConnectionHandler.removeCallbacks(this);
                                    UpdateFirmPresenter.this.context.showSuccessDialog();
                                }
                            }, 10000L);
                            break;
                        case 6:
                            UpdateFirmPresenter.this.context.setUpdateText(msgInfo);
                            UpdateFirmPresenter.this.context.showFailDialog();
                            break;
                    }
                }
            });
        }

        @Override // com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack
        public void responseAskWorkStateOver(UpdateManager.RestData restData) {
        }
    }

    public void connectDevice(String mac) {
        if (!TextUtils.isEmpty(mac) && !BleControl.isConnectMac(mac)) {
            this.macAddr = mac;
            BleControl.connectMac(mac, false);
        }
    }

    public void closeConnection() {
        if (!TextUtils.isEmpty(this.macAddr) && BleControl.isConnectMac(this.macAddr)) {
            BleControl.disconnecttMac(this.macAddr);
        }
        this.mFirmwareUpdate.firmwareUpdateExit();
    }
}
