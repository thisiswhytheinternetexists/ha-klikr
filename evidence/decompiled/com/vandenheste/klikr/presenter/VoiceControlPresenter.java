package com.vandenheste.klikr.presenter;

import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.utils.BleTools;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.view.VoiceControlActivity;
import com.vandenheste.klikr.view.dialog.DialogBuilder;
import com.vandenheste.klikr.view.dialog.MessageDialog;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class VoiceControlPresenter extends BasePresenter<VoiceControlActivity> {
    private String currDeviceMac;
    private String email;
    private int failCount;
    private ArrayList<String> macList;
    private boolean send;
    Runnable stop;
    private String studyCmd;

    static /* synthetic */ int access$108(VoiceControlPresenter x0) {
        int i = x0.failCount;
        x0.failCount = i + 1;
        return i;
    }

    public VoiceControlPresenter(VoiceControlActivity context) {
        super(context);
        this.failCount = 0;
        this.macList = new ArrayList<>();
        this.send = false;
        this.stop = new Runnable() { // from class: com.vandenheste.klikr.presenter.VoiceControlPresenter.2
            @Override // java.lang.Runnable
            public void run() {
                VoiceControlPresenter.this.mConnNotifyHandler.removeCallbacks(this);
                if (!VoiceControlPresenter.this.send) {
                    KLog.d("receiveCmdCallBack");
                    BleControl.disconnecttMac(VoiceControlPresenter.this.currDeviceMac);
                    BleControl.stopDiscovery();
                    ((VoiceControlActivity) VoiceControlPresenter.this.context).receiveCmdCallBack(8);
                }
            }
        };
        initHandler();
        this.email = PreferenceUtils.getEmailAddr(context);
    }

    public void setDeviceMac(String currDeviceMac) {
        this.currDeviceMac = currDeviceMac;
        if (!this.macList.contains(currDeviceMac)) {
            this.macList.add(currDeviceMac);
        }
    }

    public void setStudyCmd(String studyCmd) {
        this.studyCmd = studyCmd;
    }

    private void initHandler() {
        setConnNotifyHandler(new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.VoiceControlPresenter.1
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message msg) {
                KLog.d(" mConnNotifyHandler: what:" + msg.what + " arg2:" + msg.arg2 + " arg1:" + msg.arg1);
                switch (msg.what) {
                    case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                        if (TextUtils.isEmpty(VoiceControlPresenter.this.currDeviceMac)) {
                            return false;
                        }
                        NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                        int nMax = mNewDevices.count();
                        for (int n = 0; n < nMax; n++) {
                            NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n);
                            BluetoothDevice bd = extBD.bluetoothDevice;
                            String name = bd.getName();
                            String address = bd.getAddress();
                            if (VoiceControlPresenter.this.currDeviceMac.equals(address) && name.contains(Constant.KlikRName)) {
                                if (!BleControl.isConnectMac(address)) {
                                    KLog.d("connectMac");
                                    BleControl.connectMac(address, true);
                                }
                                return false;
                            }
                        }
                        return false;
                    case 1011:
                        if (msg.arg1 == 0) {
                            KLog.d("重连");
                        } else {
                            BleControl.stopDiscovery();
                            KLog.d("连接成功");
                            VoiceControlPresenter.this.failCount = 0;
                            VoiceControlPresenter.this.sendPin();
                        }
                        return false;
                    case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                        Bundle bundle = msg.getData();
                        if (bundle != null) {
                            byte[] data = bundle.getByteArray("data");
                            String str = new String(data);
                            KLog.d("str = " + str);
                            if (TextUtils.isEmpty(str)) {
                                return false;
                            }
                            if (str.contains("ok") && str.contains("pin")) {
                                KLog.d("send");
                                BleTools.writeOldUpdateData(VoiceControlPresenter.this.currDeviceMac, VoiceControlPresenter.this.studyCmd.getBytes());
                            } else if (str.contains("ok") && (str.contains("irda") || str.contains("ss"))) {
                                if (!VoiceControlPresenter.this.send) {
                                    KLog.d("receiveCmdCallBack");
                                    VoiceControlPresenter.this.send = true;
                                    ((VoiceControlActivity) VoiceControlPresenter.this.context).receiveCmdCallBack(7);
                                }
                                KLog.d("finish");
                            } else if (str.contains("fail") && str.contains("pin")) {
                                VoiceControlPresenter.access$108(VoiceControlPresenter.this);
                                if (VoiceControlPresenter.this.failCount < 2) {
                                    VoiceControlPresenter.this.sendPin();
                                } else if (VoiceControlPresenter.this.failCount == 2) {
                                    DialogBuilder.showErrorDialog(VoiceControlPresenter.this.context, new MessageDialog.DialogCallback() { // from class: com.vandenheste.klikr.presenter.VoiceControlPresenter.1.1
                                        @Override // com.vandenheste.klikr.view.dialog.MessageDialog.DialogCallback
                                        public void click() {
                                        }
                                    });
                                }
                            }
                        }
                        return false;
                    default:
                        return false;
                }
            }
        }));
    }

    public void sendCmd(String cmd, String macAddr) {
        KLog.d("cmd = " + cmd);
        KLog.d("macAddr = " + macAddr);
        this.mConnNotifyHandler.removeCallbacks(this.stop);
        this.send = false;
        setDeviceMac(macAddr);
        setStudyCmd(cmd);
        if (BleControl.isConnectMac(macAddr)) {
            directSendCmd();
        } else if (BleControl.checkBluetoothDeviceIsRemote(macAddr)) {
            BleControl.connectMac(macAddr, true);
        } else {
            BleControl.doDiscovery();
        }
        this.mConnNotifyHandler.postDelayed(this.stop, 4000L);
    }

    private void directSendCmd() {
        BleTools.writeOldUpdateData(this.currDeviceMac, this.studyCmd.getBytes());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendPin() {
        if (!TextUtils.isEmpty(this.currDeviceMac)) {
            String pinCode = MyDbUtils.getPinCodeByMac(this.context, this.currDeviceMac, this.email);
            String data = ">pin " + pinCode + "\r\n";
            KLog.d("pin = " + data);
            BleTools.writeOldUpdateData(this.currDeviceMac, data.getBytes());
        }
    }

    public void disConnection() {
        for (int i = 0; i < this.macList.size(); i++) {
            String mac = this.macList.get(i);
            if (!TextUtils.isEmpty(mac)) {
                BleControl.disconnecttMac(mac);
            }
        }
    }
}
