package com.vandenheste.klikr.presenter;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import com.alibaba.fastjson.JSON;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.xlib.XLog;
import com.facebook.login.widget.ToolTipPopup;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.KeyCmdCollection;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.AddDeviceEvent;
import com.vandenheste.klikr.event.UploadData;
import com.vandenheste.klikr.update.CheckVersion;
import com.vandenheste.klikr.utils.BleTools;
import com.vandenheste.klikr.utils.CommonUtils;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.view.AddKlikrActivity;
import com.vandenheste.klikr.view.RoomDetailActivity;
import com.vandenheste.klikr.view.UpdateFirmActivity;
import com.vandenheste.klikr.view.dialog.DialogBuilder;
import com.vandenheste.klikr.view.dialog.MessageDialog;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AddKlikrPresenter {
    private int checkBatteryCount;
    private CheckVersion checkVersion;
    public AddKlikrActivity context;
    private int count;
    private String email;
    private int failCount;
    private boolean isReceiveInfo;
    private boolean isSearching;
    private boolean isUpdating;
    private ConnectItem lastCheckItem;
    private String macAddr;
    private boolean receive;
    private int refer;
    private int replyCounts;
    private int retryCount;
    private int type;
    private String updateDeviceMac;
    private final String mNewBluetensName = Constant.KlikRName;
    private final String TAG = "AddKlikrPresenter";
    private List<String> addrList = new ArrayList();
    private boolean init = false;
    private boolean isConnected = false;
    private List<ConnectItem> tempList = new ArrayList();
    private final Handler mConnectionHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.2
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message msg) {
            XLog.v("AddKlikrPresenter", "mConnectionHandler :" + msg.what);
            switch (msg.what) {
                case 108:
                default:
                    return false;
                case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                    XLog.e("AddKlikrPresenter", "ConnectionNotify.CONN_NOTIFY_DISCOVERY");
                    NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                    int nMax = mNewDevices.count();
                    if (AddKlikrPresenter.this.type != 0) {
                        if (AddKlikrPresenter.this.type != 1 || TextUtils.isEmpty(AddKlikrPresenter.this.updateDeviceMac)) {
                            return false;
                        }
                        for (int n = 0; n < nMax; n++) {
                            BluetoothDevice bd = mNewDevices.itemAtIndex(n).bluetoothDevice;
                            String name = bd.getName();
                            String address = bd.getAddress();
                            KLog.d(address + " - " + AddKlikrPresenter.this.updateDeviceMac);
                            if (address.equals(AddKlikrPresenter.this.updateDeviceMac) && Constant.isSelfDeviceName(name)) {
                                BleControl.stopDiscovery();
                                BleControl.connectMac(AddKlikrPresenter.this.updateDeviceMac);
                                return false;
                            }
                        }
                        AddKlikrPresenter.this.mConnectionHandler.postDelayed(AddKlikrPresenter.this.checkUpdateDevice, 10000L);
                    } else {
                        for (int n2 = 0; n2 < nMax; n2++) {
                            NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n2);
                            BluetoothDevice bd2 = extBD.bluetoothDevice;
                            int rssi = extBD.rssi;
                            String name2 = bd2.getName();
                            String address2 = bd2.getAddress();
                            if (!TextUtils.isEmpty(name2) && Constant.isSelfDeviceName(name2)) {
                                AddKlikrPresenter.this.context.addList(bd2);
                            }
                            if (!TextUtils.isEmpty(name2) && !TextUtils.isEmpty(address2)) {
                                if (TextUtils.isEmpty(AddKlikrPresenter.this.macAddr)) {
                                    int deviceListExist = MyDbUtils.getDeviceListExist(AddKlikrPresenter.this.context, address2, AddKlikrPresenter.this.email);
                                    KLog.d("deviceListExist = " + deviceListExist);
                                    KLog.d("name = " + name2);
                                    KLog.d("mac = " + address2);
                                    KLog.d("rssi = " + rssi);
                                    if (Constant.isSelfDeviceName(name2) && deviceListExist == 0) {
                                        AddKlikrPresenter.this.addMacAddress(address2);
                                    }
                                } else {
                                    BleControl.stopDiscovery();
                                    BleControl.connectMac(AddKlikrPresenter.this.macAddr);
                                    return false;
                                }
                            }
                        }
                        AddKlikrPresenter.this.context.refresh();
                        if (!AddKlikrPresenter.this.init) {
                            KLog.d("step1");
                            AddKlikrPresenter.this.init = true;
                            AddKlikrPresenter.this.mConnectionHandler.postDelayed(AddKlikrPresenter.this.check, 5000L);
                        }
                    }
                    return false;
                case 1011:
                    if (msg.arg1 == 0) {
                        if (AddKlikrPresenter.this.isSearching) {
                            return false;
                        }
                        KLog.d("重连");
                        KLog.d("BleControl", "doDiscovery");
                    }
                    if (msg.arg1 != 0) {
                        AddKlikrPresenter.this.mConnectionHandler.removeCallbacks(AddKlikrPresenter.this.check);
                        String currMacAddr = (String) msg.obj;
                        BleControl.stopDiscovery();
                        KLog.d("连接成功");
                        if (!AddKlikrPresenter.this.isSearching) {
                            AddKlikrPresenter.this.startRealConnecet(currMacAddr);
                        } else {
                            AddKlikrPresenter.this.sendCheckCmd(currMacAddr);
                        }
                    }
                    return false;
                case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                    Bundle bundle = msg.getData();
                    if (bundle != null) {
                        AddKlikrPresenter.this.isReceiveInfo = true;
                        byte[] data = bundle.getByteArray("data");
                        String str = new String(data);
                        String currMacAddr2 = (String) msg.obj;
                        KLog.d("AddKlikrPresenter", currMacAddr2 + ", str = " + str);
                        if (!TextUtils.isEmpty(str)) {
                            if (!AddKlikrPresenter.this.isSearching) {
                                AddKlikrPresenter.this.searchCompleteParse(currMacAddr2, str);
                            } else {
                                AddKlikrPresenter.this.checkPin(currMacAddr2, str);
                            }
                        } else {
                            return false;
                        }
                    }
                    return false;
            }
        }
    });
    private Runnable check = new Runnable() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.3
        @Override // java.lang.Runnable
        public void run() {
            KLog.d("step2");
            AddKlikrPresenter.this.addItem();
            BleControl.stopDiscovery();
            AddKlikrPresenter.this.isSearching = true;
            AddKlikrPresenter.this.checkAvailable();
            AddKlikrPresenter.this.mConnectionHandler.removeCallbacks(this);
        }
    };
    private Runnable checkConnection = new Runnable() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.5
        @Override // java.lang.Runnable
        public void run() {
            KLog.d("step8");
            if (AddKlikrPresenter.this.lastCheckItem != null && !AddKlikrPresenter.this.lastCheckItem.isConnected) {
                String macAddress = AddKlikrPresenter.this.lastCheckItem.macAddress;
                AddKlikrPresenter.this.deleteFailList(macAddress);
                BleControl.disconnecttMac(macAddress);
                AddKlikrPresenter.this.checkAvailable();
            }
        }
    };
    private Runnable connect = new Runnable() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.6
        @Override // java.lang.Runnable
        public void run() {
            KLog.d("reconnect = " + AddKlikrPresenter.this.macAddr);
            KLog.d("isConnected = " + AddKlikrPresenter.this.isConnected);
            AddKlikrPresenter.this.mConnectionHandler.removeCallbacks(this);
            if (!AddKlikrPresenter.this.isConnected && !TextUtils.isEmpty(AddKlikrPresenter.this.macAddr) && !BleControl.isConnectMac(AddKlikrPresenter.this.macAddr)) {
                BleControl.disconnecttMac(AddKlikrPresenter.this.macAddr);
                AddKlikrPresenter.this.context.createTimeOutDialog();
            }
        }
    };
    private Runnable checkUpdateDevice = new Runnable() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.7
        @Override // java.lang.Runnable
        public void run() {
            AddKlikrPresenter.this.checkUpdateDevice();
            AddKlikrPresenter.this.mConnectionHandler.removeCallbacks(this);
        }
    };

    public static class ConnectItem {
        public boolean isConnected;
        public String macAddress;
    }

    public AddKlikrPresenter(AddKlikrActivity context) {
        this.context = context;
        this.checkVersion = new CheckVersion(context);
        this.email = PreferenceUtils.getEmailAddr(context);
        initUpdate();
    }

    private void initUpdate() {
        this.checkVersion.setCallBack(new CheckVersion.CheckCallBack() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.1
            @Override // com.vandenheste.klikr.update.CheckVersion.CheckCallBack
            public void send(byte[] data, String macAddr) {
                BleTools.writeOldUpdateData(macAddr, data);
            }

            @Override // com.vandenheste.klikr.update.CheckVersion.CheckCallBack
            public void update(String macAddr) {
                AddKlikrPresenter.this.isUpdating = true;
                Intent intent = new Intent(AddKlikrPresenter.this.context, (Class<?>) UpdateFirmActivity.class);
                intent.putExtra("macAddr", macAddr);
                AddKlikrPresenter.this.context.startActivity(intent);
            }
        });
    }

    public void setRefer(int refer) {
        this.refer = refer;
    }

    public void setUpdateDeviceMac(String updateDeviceMac) {
        KLog.d("updateDeviceMac = " + updateDeviceMac);
        this.updateDeviceMac = updateDeviceMac;
        this.macAddr = updateDeviceMac;
        this.isSearching = true;
    }

    public String getMacAddr() {
        return this.macAddr;
    }

    public void setIsUpdating(boolean isUpdating) {
        this.isUpdating = isUpdating;
    }

    public void setUpdateFinish() {
        setIsUpdating(false);
        this.checkVersion.setUpdating(false);
        this.context.finish();
    }

    public void setMacAddr(String macAddr) {
        this.macAddr = macAddr;
    }

    public void addConnectionNotificationCenterHandler() {
        ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
        connNotifyCenter.addObserver(this.context, this.mConnectionHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addMacAddress(String macAddr) {
        if (!this.addrList.contains(macAddr)) {
            this.addrList.add(macAddr);
        }
        KLog.d("addrList = " + this.addrList.size());
    }

    private void timeOut(String currMacAddr) {
        BleControl.disconnecttMac(currMacAddr);
        this.context.createTimeOutDialog();
        this.macAddr = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addItem() {
        this.tempList.clear();
        for (int i = 0; i < this.addrList.size(); i++) {
            ConnectItem item = new ConnectItem();
            item.macAddress = this.addrList.get(i);
            this.tempList.add(item);
        }
    }

    public void changeConnection(String macAddr) {
        if (!TextUtils.isEmpty(macAddr)) {
            BleControl.setConnectMacState(macAddr, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAvailable() {
        KLog.d("step3");
        int devices = this.tempList.size();
        KLog.d("devices = " + devices);
        if (devices > 0) {
            this.lastCheckItem = this.tempList.remove(0);
            String mac = this.lastCheckItem.macAddress;
            BleControl.connectMac(mac, false);
            this.mConnectionHandler.postDelayed(this.checkConnection, ToolTipPopup.DEFAULT_POPUP_DISPLAY_TIME);
            return;
        }
        this.isSearching = false;
        this.mConnectionHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.4
            @Override // java.lang.Runnable
            public void run() {
                AddKlikrPresenter.this.checkCounts();
            }
        }, 2000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkCounts() {
        KLog.d("step5");
        this.count = this.addrList.size();
        KLog.d("count = " + this.count);
        if (this.count == 1) {
            String tempMacAddr = this.addrList.get(0);
            if (!TextUtils.isEmpty(tempMacAddr)) {
                this.mConnectionHandler.removeCallbacks(this.connect);
                BleControl.stopDiscovery();
                this.macAddr = tempMacAddr;
                KLog.d("connect = " + tempMacAddr);
                BleControl.connectMac(tempMacAddr, false);
                this.mConnectionHandler.postDelayed(this.connect, 10000L);
                return;
            }
            BleControl.stopDiscovery();
            return;
        }
        if (this.count == 0) {
            BleControl.stopDiscovery();
            this.context.createTimeOutDialog();
        } else if (this.count > 1) {
            this.context.createMoreDeviceDialog();
            BleControl.stopDiscovery();
        }
    }

    public void setInit(boolean init) {
        this.init = init;
        this.isSearching = false;
        this.checkBatteryCount = 0;
        this.mConnectionHandler.removeCallbacks(this.checkConnection);
        this.mConnectionHandler.removeCallbacks(this.connect);
        this.mConnectionHandler.removeCallbacks(this.checkUpdateDevice);
        this.context.clearList();
        this.addrList.clear();
    }

    public void search() {
        KLog.d("BleControl", "doDiscovery");
        BleControl.doDiscovery();
        this.context.clearList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkUpdateDevice() {
        if (!TextUtils.isEmpty(this.macAddr)) {
            BleControl.connectMac(this.macAddr);
        } else {
            BleControl.stopDiscovery();
            this.context.createTimeOutDialog();
        }
    }

    public void closeMission() {
        this.mConnectionHandler.removeCallbacks(this.checkConnection);
        this.mConnectionHandler.removeCallbacks(this.check);
        this.mConnectionHandler.removeCallbacks(this.connect);
        this.mConnectionHandler.removeCallbacks(this.checkUpdateDevice);
        BleControl.stopDiscovery();
        removeNotication();
    }

    public void closeConnection() {
        KLog.d("macAddr = " + this.macAddr);
        if (!TextUtils.isEmpty(this.macAddr) && BleControl.isConnectMac(this.macAddr)) {
            BleControl.disconnecttMac(this.macAddr);
        }
    }

    public void removeNotication() {
        ConnectionNotificationCenter.defaultCenter().removeObserver(this.context);
    }

    public void connectDevice(String mac) {
        if (!TextUtils.isEmpty(mac)) {
            this.isSearching = false;
            this.init = true;
            if (!BleControl.isConnectMac(mac)) {
                this.macAddr = mac;
                KLog.d("mac = " + mac);
                BleControl.connectMac(mac, false);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRealConnecet(String currMacAddr) {
        KLog.d("step6");
        this.replyCounts = 0;
        this.retryCount = 0;
        this.failCount = 0;
        this.receive = false;
        this.macAddr = currMacAddr;
        BleTools.writeOldUpdateData(currMacAddr, ">bat\r\n".getBytes());
        this.isReceiveInfo = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void searchCompleteParse(final String currMacAddr, String str) {
        this.isConnected = true;
        KLog.d("step7");
        if (str.contains("fail") && str.contains("pin")) {
            this.failCount++;
            if (this.failCount < 2) {
                BleTools.sendPin(this.context, currMacAddr);
            } else if (this.failCount == 2) {
                DialogBuilder.showErrorDialog(this.context, new MessageDialog.DialogCallback() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.8
                    @Override // com.vandenheste.klikr.view.dialog.MessageDialog.DialogCallback
                    public void click() {
                        AddKlikrPresenter.this.context.finish();
                    }
                });
                BleControl.disconnecttMac(currMacAddr);
            }
        } else if (str.contains("ok") && str.contains("pin")) {
            BleTools.writeOldUpdateData(currMacAddr, ">bat\r\n".getBytes());
        } else if (str.contains("battery") && !str.contains("fail")) {
            String battery = str.replace("battery=", "").replace(" mv", "").replace("\r\n", "");
            int num = 0;
            try {
                num = Integer.valueOf(battery).intValue();
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
            KLog.d("num = " + num);
            if (num > 0) {
                if (num <= 2500) {
                    this.context.showLowBatteryDialog();
                } else {
                    BleTools.writeOldUpdateData(currMacAddr, ">ver\r\n".getBytes());
                }
            } else if (num == 0) {
                this.checkBatteryCount++;
                if (this.checkBatteryCount < 2) {
                    this.mConnectionHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.AddKlikrPresenter.9
                        @Override // java.lang.Runnable
                        public void run() {
                            AddKlikrPresenter.this.mConnectionHandler.removeCallbacks(this);
                            BleTools.writeOldUpdateData(currMacAddr, ">bat\r\n".getBytes());
                        }
                    }, 1000L);
                }
            }
        }
        if (!this.isUpdating && str.contains("v.")) {
            this.replyCounts++;
            this.receive = true;
            if (!this.checkVersion.directCheckVersion(str, currMacAddr)) {
                KLog.d("check = true");
                this.context.learn();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCheckCmd(String currMacAddr) {
        KLog.d("step4");
        BleTools.writeOldUpdateData(currMacAddr, ">ver\r\n".getBytes());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkPin(String currMacAddr, String str) {
        KLog.d("step5");
        this.lastCheckItem.isConnected = true;
        this.mConnectionHandler.removeCallbacks(this.checkConnection);
        if ((str.contains("fail") || str.contains("ure")) && str.contains("pin")) {
            deleteFailList(currMacAddr);
        }
        BleControl.disconnecttMac(currMacAddr);
        checkAvailable();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteFailList(String currMacAddr) {
        int i = 0;
        while (i < this.addrList.size()) {
            if (this.addrList.get(i).contains(currMacAddr)) {
                this.addrList.remove(i);
                i--;
            }
            i++;
        }
    }

    public void openRoom(DeviceListBean bean) {
        if (this.refer != 162) {
            Intent intent = new Intent(this.context, (Class<?>) RoomDetailActivity.class);
            intent.putExtra("room_id", bean.local_id);
            intent.putExtra("roomName", MyDbUtils.getRoomNameByLocal(this.context, bean.room_local, this.email));
            intent.putExtra("lastDevLocal", MyDbUtils.getLastDevLocal(this.context, bean.room_local, this.email));
            intent.putExtra("firstCreate", true);
            this.context.startActivity(intent);
        }
    }

    public void addDevice(DeviceListBean bean, int ir_type, String macAddr) {
        bean.dev_mac = macAddr;
        bean.local_id = MyStrUtils.createLocalCode(bean, bean.dev_name);
        String json = null;
        if (ir_type == 7) {
            json = CommonUtils.getAssetText(this.context, "appletv.json");
        } else if (ir_type == 9) {
            json = CommonUtils.getAssetText(this.context, "roku.json");
        }
        if (json != null) {
            KeyCmdCollection collection = (KeyCmdCollection) JSON.parseObject(json, KeyCmdCollection.class);
            String time = MyStrUtils.getTime();
            if (collection != null && collection.learnList != null) {
                String email = PreferenceUtils.getEmailAddr(this.context);
                for (int i = 0; i < collection.learnList.size(); i++) {
                    LearningBean temp = collection.learnList.get(i);
                    if (temp.study_icon.contains("text:")) {
                        temp.type = 1;
                    }
                    temp.user = email;
                    temp.create_time = time;
                    temp.dev_local = bean.local_id;
                    temp.local_id = MyStrUtils.createLocalCode(temp, temp.key_name);
                }
                UploadData uploadData = new UploadData();
                uploadData.learnList = new ArrayList();
                uploadData.learnList.addAll(collection.learnList);
                uploadData.deviceBean = bean;
                uploadData.deviceBean.dev_mac = macAddr;
                EventBus.getDefault().post(uploadData);
                MyDbUtils.insertDeviceList(bean, this.context);
                for (int i2 = 0; i2 < collection.learnList.size(); i2++) {
                    MyDbUtils.insertStudyKey(collection.learnList.get(i2), this.context);
                }
                String pinCode = PreferenceUtils.getPinCode(this.context);
                String data = ">pin " + pinCode + "\r\n";
                BleTools.writeOldUpdateData(macAddr, data.getBytes());
                EventBus.getDefault().post(new AddDeviceEvent(2));
            }
        }
    }
}
