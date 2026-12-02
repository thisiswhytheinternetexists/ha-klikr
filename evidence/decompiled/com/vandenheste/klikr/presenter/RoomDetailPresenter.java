package com.vandenheste.klikr.presenter;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import com.alibaba.fastjson.JSONObject;
import com.etek.bluetoothlib.bluetooth.BluetensShell;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.parse.FindCallback;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.RefreshPaneEvent;
import com.vandenheste.klikr.iview.IListView;
import com.vandenheste.klikr.iview.IRoomDetailView;
import com.vandenheste.klikr.model.RoomDetailModel;
import com.vandenheste.klikr.update.CheckVersion;
import com.vandenheste.klikr.update.FileVersionManager;
import com.vandenheste.klikr.update.FirmwareUpdate;
import com.vandenheste.klikr.utils.BleTools;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.utils.thread.ConnectTask;
import com.vandenheste.klikr.view.RoomDetailActivity;
import com.vandenheste.klikr.view.UpdateFirmActivity;
import de.greenrobot.event.EventBus;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.apache.commons.cli.HelpFormatter;

/* JADX INFO: loaded from: classes.dex */
public class RoomDetailPresenter extends EListViewPresenter<DeviceListBean> implements Serializable {
    private final int REQUEST_ENABLE_BT;
    private byte STOP_TYPE_CONNECT_FINAL;
    private byte STOP_TYPE_DEVICES_STOP;
    private byte STOP_TYPE_NONE;
    private byte STOP_TYPE_READ_DATA_FINAL;
    private byte STOP_TYPE_TIME_OVER;
    private byte STOP_TYPE_UPDATE;
    private byte STOP_TYPE_USER_STOP;
    public final String TAG;
    private List<BatteryRecord> batteryList;
    private BluetensShell bluetensShell;
    private int checkBatteryCount;
    private CheckVersion checkVersion;
    Runnable connect;
    public ConnectTask.ConnectCallback connectCallback;
    private List<ConnectTask> connectList;
    private RoomDetailActivity context;
    private String curConningMac;
    private String currDeviceMac;
    private String delaySendCmd;
    private int delaySendPos;
    private String email;
    private IRoomDetailView iRoomDetailView;
    private boolean isConnected;
    private boolean isUpdating;
    private String lastCmd;
    private List<DeviceListBean> list;
    private byte mBluetensStopType;
    private final Handler mConnNotifyHandler;
    private final String mNewBluetensName;
    private RoomDetailModel model;
    private ExecutorService pool;
    private Runnable runnableRestScan;
    private boolean sendPin;
    private int sendPinCount;
    private long start;
    private int type;
    private boolean using;
    private JSONObject versionList;
    private FileVersionManager versionMgr;

    public void setIsConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    class BatteryRecord {
        public boolean getBattery;
        public String macAddress;

        BatteryRecord() {
        }
    }

    public RoomDetailPresenter(IRoomDetailView iRoomDetailView, RoomDetailActivity context, List<DeviceListBean> list) {
        super(iRoomDetailView, list);
        this.TAG = "RoomDetailPresenter";
        this.REQUEST_ENABLE_BT = 1;
        this.mNewBluetensName = Constant.KlikRName;
        this.STOP_TYPE_NONE = (byte) 0;
        this.STOP_TYPE_USER_STOP = (byte) 1;
        this.STOP_TYPE_TIME_OVER = (byte) 2;
        this.STOP_TYPE_DEVICES_STOP = (byte) 3;
        this.STOP_TYPE_CONNECT_FINAL = (byte) 4;
        this.STOP_TYPE_READ_DATA_FINAL = (byte) 5;
        this.STOP_TYPE_UPDATE = (byte) 6;
        this.mBluetensStopType = this.STOP_TYPE_NONE;
        this.using = true;
        this.isConnected = false;
        this.delaySendCmd = null;
        this.delaySendPos = 0;
        this.pool = null;
        this.connectCallback = new ConnectTask.ConnectCallback() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.1
            @Override // com.vandenheste.klikr.utils.thread.ConnectTask.ConnectCallback
            public void task(String macAddr) {
                KLog.d("connectCallback = " + macAddr);
            }
        };
        this.curConningMac = null;
        this.runnableRestScan = new Runnable() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.6
            @Override // java.lang.Runnable
            public void run() {
                RoomDetailPresenter.this.curConningMac = null;
                KLog.d("BleControl", "doDiscovery");
                BleControl.doDiscovery();
                RoomDetailPresenter.this.mConnNotifyHandler.postDelayed(RoomDetailPresenter.this.runnableRestScan, 5000L);
            }
        };
        this.mConnNotifyHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.7
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message msg) {
                if (msg.what == 1014) {
                    String mac = (String) msg.obj;
                    KLog.d("disconnect = " + mac);
                    RoomDetailPresenter.this.sendConnectStateEvent(mac, 0);
                }
                if (!RoomDetailPresenter.this.using) {
                    return false;
                }
                Log.d("RoomDetailPresenter", " mConnNotifyHandler: what:" + msg.what + " arg2:" + msg.arg2 + " arg1:" + msg.arg1);
                switch (msg.what) {
                    case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                        if (TextUtils.isEmpty(RoomDetailPresenter.this.currDeviceMac)) {
                            return false;
                        }
                        NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                        int nMax = mNewDevices.count();
                        for (int n = 0; n < nMax; n++) {
                            NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n);
                            if (extBD != null) {
                                BluetoothDevice bd = extBD.bluetoothDevice;
                                String name = bd.getName();
                                String address = bd.getAddress();
                                if (RoomDetailPresenter.this.currDeviceMac.equals(address) && Constant.isSelfDeviceName(name)) {
                                    if (!BleControl.isConnectMac(address) && !address.equals(RoomDetailPresenter.this.curConningMac)) {
                                        KLog.d("connectMac");
                                        BleControl.connectMac(address, true);
                                        RoomDetailPresenter.this.curConningMac = address;
                                        RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(RoomDetailPresenter.this.runnableRestScan);
                                        RoomDetailPresenter.this.mConnNotifyHandler.postDelayed(RoomDetailPresenter.this.runnableRestScan, 2000L);
                                    }
                                    return false;
                                }
                            }
                        }
                        return false;
                    case 1011:
                        RoomDetailPresenter.this.curConningMac = null;
                        final String mac2 = (String) msg.obj;
                        if (msg.arg1 == 0) {
                            RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(RoomDetailPresenter.this.runnableRestScan);
                            Log.d("RoomDetailPresenter", "重连");
                            KLog.d("disconnect = " + mac2);
                            if (!TextUtils.isEmpty(mac2)) {
                                if (RoomDetailPresenter.this.hasMacAddr(mac2)) {
                                    RoomDetailPresenter.this.currDeviceMac = mac2;
                                    RoomDetailPresenter.this.sendConnectStateEvent(mac2, 0);
                                    if (BleControl.checkBluetoothDeviceIsRemote(mac2)) {
                                        KLog.d("connectMac");
                                        BleControl.connectMac(mac2, true);
                                        RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(RoomDetailPresenter.this.runnableRestScan);
                                        RoomDetailPresenter.this.mConnNotifyHandler.postDelayed(RoomDetailPresenter.this.runnableRestScan, 5000L);
                                    } else {
                                        KLog.d("BleControl", "doDiscovery");
                                        BleControl.doDiscovery();
                                    }
                                } else {
                                    KLog.d("不重连");
                                    return false;
                                }
                            }
                        } else {
                            RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(RoomDetailPresenter.this.runnableRestScan);
                            BleControl.stopDiscovery();
                            RoomDetailPresenter.this.mBluetensStopType = RoomDetailPresenter.this.STOP_TYPE_NONE;
                            Log.d("RoomDetailPresenter", "连接成功 = " + mac2);
                            KLog.d(RoomDetailPresenter.this.type + "- off = " + (System.currentTimeMillis() - RoomDetailPresenter.this.start));
                            RoomDetailPresenter.this.sendPin = false;
                            RoomDetailPresenter.this.sendPinCount = 0;
                            KLog.d("sendPin");
                            RoomDetailPresenter.this.sendPin(mac2);
                            RoomDetailPresenter.this.setCheckBatteryCount(0);
                            RoomDetailPresenter.this.isConnected = true;
                            RoomDetailPresenter.this.mConnNotifyHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.7.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(this);
                                    if (!RoomDetailPresenter.this.isUpdating && RoomDetailPresenter.this.delaySendCmd != null) {
                                        RoomDetailPresenter.this.sendData(RoomDetailPresenter.this.delaySendCmd, RoomDetailPresenter.this.delaySendPos, mac2);
                                        RoomDetailPresenter.this.delaySendCmd = null;
                                        RoomDetailPresenter.this.delaySendPos = 0;
                                    }
                                }
                            }, 250L);
                            KLog.d("connect = " + mac2);
                            RoomDetailPresenter.this.sendConnectStateEvent(mac2, 1);
                        }
                        return false;
                    case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                        return RoomDetailPresenter.this.parseData(msg);
                    default:
                        return false;
                }
            }
        });
        this.connect = new Runnable() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.10
            @Override // java.lang.Runnable
            public void run() {
                if (!BleControl.isConnectMac(RoomDetailPresenter.this.currDeviceMac)) {
                    if (BleControl.checkBluetoothDeviceIsRemote(RoomDetailPresenter.this.currDeviceMac)) {
                        KLog.d("connectMac");
                        BleControl.connectMac(RoomDetailPresenter.this.currDeviceMac, true);
                        RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(RoomDetailPresenter.this.runnableRestScan);
                        RoomDetailPresenter.this.mConnNotifyHandler.postDelayed(RoomDetailPresenter.this.runnableRestScan, 2000L);
                    } else {
                        KLog.d("BleControl", "doDiscovery");
                        BleControl.doDiscovery();
                    }
                }
                RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(this);
            }
        };
        this.context = context;
        this.list = list;
        this.iRoomDetailView = iRoomDetailView;
        this.email = PreferenceUtils.getEmailAddr(context);
        this.connectList = new ArrayList();
        this.batteryList = new ArrayList();
        initUpdate();
        initBackgroundHandler();
    }

    public void setSendPin(boolean sendPin) {
        this.sendPin = sendPin;
    }

    public void initTaskList() {
        for (int i = 0; i < this.list.size(); i++) {
            DeviceListBean bean = this.list.get(i);
            ConnectTask connectTask = new ConnectTask(bean.dev_mac);
            connectTask.setCallback(this.connectCallback);
            this.connectList.add(connectTask);
        }
    }

    public void setCheckBatteryCount(int checkBatteryCount) {
        this.checkBatteryCount = checkBatteryCount;
    }

    public void startConnectTask(int pos) {
        if (pos >= 0 && pos < this.connectList.size()) {
            this.checkBatteryCount = 0;
            setCurrDeviceMac(this.list.get(pos).dev_mac);
            ConnectTask connectTask = getTask(pos);
            if (!connectTask.isRunning()) {
                runBackgroundTask(connectTask);
            }
        }
    }

    private void setConnectedTask(String macAddr) {
        for (int i = 0; i < this.connectList.size(); i++) {
            ConnectTask connectTask = this.connectList.get(i);
            String devMac = connectTask.getDevMac();
            if (!TextUtils.isEmpty(devMac) && !TextUtils.isEmpty(macAddr)) {
                if (macAddr.equalsIgnoreCase(devMac)) {
                    connectTask.setIsConnected();
                    return;
                }
            } else {
                return;
            }
        }
    }

    private ConnectTask getTask(int pos) {
        return this.connectList.get(pos);
    }

    private void initBackgroundHandler() {
        this.pool = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.SECONDS, new LinkedBlockingQueue());
        createVersionManager();
        this.versionList = this.versionMgr.getVersions();
        if (this.versionList == null) {
            this.versionList = new JSONObject();
        }
    }

    private void createVersionManager() {
        if (this.versionMgr == null) {
            this.versionMgr = new FileVersionManager(this.context);
            this.versionMgr.checkFileAvailable();
        }
    }

    public void runBackgroundTask(Runnable runnable) {
        if (this.pool != null && !this.pool.isShutdown()) {
            this.pool.submit(runnable);
        }
    }

    private void initUpdate() {
        this.checkVersion = new CheckVersion(this.context);
        this.checkVersion.setCallBack(new CheckVersion.CheckCallBack() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.2
            @Override // com.vandenheste.klikr.update.CheckVersion.CheckCallBack
            public void send(byte[] data, String macAddr) {
                BleTools.writeOldUpdateData(macAddr, data);
            }

            @Override // com.vandenheste.klikr.update.CheckVersion.CheckCallBack
            public void update(String macAddr) {
                if (RoomDetailPresenter.this.using) {
                    RoomDetailPresenter.this.isUpdating = true;
                    RoomDetailPresenter.this.changeConnection(macAddr);
                    Intent intent = new Intent(RoomDetailPresenter.this.context, (Class<?>) UpdateFirmActivity.class);
                    intent.putExtra("macAddr", macAddr);
                    RoomDetailPresenter.this.context.startActivity(intent);
                }
            }
        });
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void initModel(IListView iListView, List<DeviceListBean> list) {
        this.model = new RoomDetailModel(iListView, list);
    }

    public void getData(String room_local) {
        if (this.list != null) {
            initData(room_local);
            this.iListView.refreshList();
        }
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void getLoadData() {
    }

    private void initData(String room_local) {
        this.list.clear();
        this.batteryList.clear();
        List<DeviceListBean> temp = MyDbUtils.getDeviceList(this.context, room_local, this.email);
        if (temp != null) {
            addBackground(temp);
            this.list.addAll(temp);
        }
        for (int i = 0; i < this.list.size(); i++) {
            BatteryRecord record = new BatteryRecord();
            record.macAddress = this.list.get(i).dev_mac;
            this.batteryList.add(record);
        }
    }

    private void addBackground(List<DeviceListBean> temp) {
        for (int i = 0; i < temp.size(); i++) {
            DeviceListBean bean = temp.get(i);
            bean.background = MyDbUtils.getPaneBg(bean.type_id, this.context);
        }
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public int getTotal() {
        return 0;
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void loadMore() {
    }

    public void showItemEditor() {
        this.iRoomDetailView.backUpList(this.list);
        this.iRoomDetailView.enableItemEditor();
    }

    public void hideItemEditor() {
        this.iRoomDetailView.disableItemEditor();
    }

    public void confirmDeletion(String room_local) {
        this.iRoomDetailView.backUpList(this.list);
        List<DeviceListBean> temp = this.iRoomDetailView.getDeleteList();
        if (temp != null && temp.size() > 0) {
            deleteDeviceInfo();
            initData(room_local);
            this.iRoomDetailView.refreshAll();
        }
        hideItemEditor();
    }

    public void cancelDeletion() {
        this.iRoomDetailView.getDeleteList().clear();
        this.iRoomDetailView.recoverList(this.list);
        hideItemEditor();
        this.iRoomDetailView.recoverBottom();
    }

    private void deleteDeviceInfo() {
        List<DeviceListBean> deleteList = this.iRoomDetailView.getDeleteList();
        if (deleteList != null) {
            if (deleteList.size() > 0) {
                this.currDeviceMac = null;
                this.isConnected = false;
            }
            for (int i = 0; i < deleteList.size(); i++) {
                DeviceListBean temp = deleteList.get(i);
                KLog.d("disconnecttMac = " + temp.dev_mac);
                BleControl.disconnecttMac(temp.dev_mac);
                if (temp.ir_type == 2) {
                    MyDbUtils.deleteAirconState(this.context, temp.local_id, this.email);
                }
                if (temp.is_share == 0) {
                    deleteParseData("DeviceInfo", temp.unique_id);
                    deleteStudyData(temp.unique_id);
                }
            }
            if (this.list.size() > 0) {
                this.iRoomDetailView.setCurrPos(0);
            } else {
                this.iRoomDetailView.setCurrPos(-1);
            }
            for (int i2 = 0; i2 < deleteList.size(); i2++) {
                MyDbUtils.deleteDeviceByLocal(this.context, deleteList.get(i2).local_id, this.email);
            }
            final List<DeviceListBean> tempList = new ArrayList<>();
            tempList.addAll(deleteList);
            this.iRoomDetailView.getDeleteList().clear();
            new Thread(new Runnable() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.3
                @Override // java.lang.Runnable
                public void run() {
                    List<LearningBean> learnList = new ArrayList<>();
                    for (int i3 = 0; i3 < tempList.size(); i3++) {
                        String local_id = ((DeviceListBean) tempList.get(i3)).local_id;
                        List<LearningBean> temp2 = MyDbUtils.getStudyListByDevice(RoomDetailPresenter.this.context, local_id, RoomDetailPresenter.this.email);
                        if (temp2 != null) {
                            learnList.addAll(temp2);
                        }
                    }
                    for (int i4 = 0; i4 < learnList.size(); i4++) {
                        MyDbUtils.insertDeleteList(RoomDetailPresenter.this.context, learnList.get(i4).local_id);
                    }
                    for (int i5 = 0; i5 < tempList.size(); i5++) {
                        MyDbUtils.deleteStudyCmdByDevice(RoomDetailPresenter.this.context, ((DeviceListBean) tempList.get(i5)).local_id, RoomDetailPresenter.this.email);
                    }
                }
            }).start();
        }
    }

    private void deleteParseData(String dataClass, String objectId) {
        if (objectId != null) {
            ParseQuery<ParseObject> query = ParseQuery.getQuery(dataClass);
            query.getInBackground(objectId, new GetCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.4
                @Override // com.parse.ParseCallback2
                public void done(ParseObject parseObject, ParseException e) {
                    if (e == null && parseObject != null) {
                        parseObject.put("delete", true);
                        parseObject.saveEventually();
                    }
                }
            });
        }
    }

    private void deleteStudyData(String unique_id) {
        if (unique_id != null) {
            ParseQuery<ParseObject> query = ParseQuery.getQuery("StudyInfo");
            query.whereEqualTo("dev_unique_id", unique_id);
            query.findInBackground(new FindCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.5
                @Override // com.parse.ParseCallback2
                public void done(List<ParseObject> list, ParseException e) {
                    if (e == null && list != null) {
                        for (int i = 0; i < list.size(); i++) {
                            ParseObject temp = list.get(i);
                            temp.put("delete", true);
                        }
                        ParseObject.saveAllInBackground(list);
                    }
                }
            });
        }
    }

    public void reformList(int num, List<DeviceListBean> tempList) {
        int len = tempList.size();
        List<DeviceListBean> newList = new ArrayList<>();
        newList.addAll(tempList);
        for (int i = 0; i < len; i++) {
            DeviceListBean bean = this.list.get(i);
            if (i - num >= 0) {
                int index = i - num;
                newList.set(index, bean);
            } else {
                int index2 = (len + i) - num;
                newList.set(index2, bean);
            }
        }
        tempList.clear();
        tempList.addAll(newList);
    }

    public void setUsing(boolean using) {
        this.using = using;
    }

    public void addConnectionNotificationCenterHandler() {
        ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
        connNotifyCenter.addObserver(this.context, this.mConnNotifyHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean parseData(Message msg) {
        Bundle bundle = msg.getData();
        if (bundle != null) {
            byte[] data = bundle.getByteArray("data");
            String str = new String(data);
            KLog.d("str = " + str);
            if (TextUtils.isEmpty(str)) {
                return false;
            }
            final String mac = (String) msg.obj;
            if (!this.isUpdating) {
            }
            if (str.contains("fail") && str.contains("pin") && !this.sendPin) {
                KLog.d("sendPin");
                if (this.sendPinCount < 3) {
                    this.sendPinCount++;
                } else {
                    this.sendPin = true;
                    this.sendPinCount = 0;
                    this.iRoomDetailView.showErrorDialog(R.string.pin_error);
                }
                KLog.d("sendpin");
                sendPin(mac);
            }
            if (str.contains("ok") && str.contains("pin")) {
                if (!getBatteryRecord(mac)) {
                    this.mConnNotifyHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.8
                        @Override // java.lang.Runnable
                        public void run() {
                            RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(this);
                            BleTools.writeOldUpdateData(mac, ">bat\r\n".getBytes());
                        }
                    }, 1000L);
                }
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
                    if (!getBatteryRecord(mac)) {
                        if (num <= 2500) {
                            this.iRoomDetailView.showLowBatteryDialog(mac);
                        }
                        setBatteryRecord(mac);
                        String versionStr = getVersion(mac);
                        if (TextUtils.isEmpty(versionStr)) {
                            BleTools.writeOldUpdateData(mac, ">ver\r\n".getBytes());
                        } else {
                            int currVersion = FirmwareUpdate.myVersinStr2Int(FirmwareUpdate.FU_LOCAL_VERSION);
                            int thisVersion = FirmwareUpdate.myVersinStr2Int(versionStr.replace("\r\n", "").replace("\n", "").replace("\r", ""));
                            KLog.d(currVersion + HelpFormatter.DEFAULT_OPT_PREFIX + thisVersion);
                            if (currVersion > thisVersion) {
                                BleTools.writeOldUpdateData(mac, ">ver\r\n".getBytes());
                            }
                        }
                    }
                } else if (num == 0) {
                    this.checkBatteryCount++;
                    if (this.checkBatteryCount < 2) {
                        this.mConnNotifyHandler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.presenter.RoomDetailPresenter.9
                            @Override // java.lang.Runnable
                            public void run() {
                                RoomDetailPresenter.this.mConnNotifyHandler.removeCallbacks(this);
                                BleTools.writeOldUpdateData(mac, ">bat\r\n".getBytes());
                            }
                        }, 1000L);
                    }
                }
            } else if (!this.isUpdating && str.contains("v.")) {
                this.checkVersion.directCheckVersion(str, mac);
                if (this.versionList != null && mac != null && str != null) {
                    this.versionList.put(mac, (Object) str);
                }
            }
        }
        return false;
    }

    private String getVersion(String deviceMac) {
        if (this.versionList != null) {
            return this.versionList.getString(deviceMac);
        }
        return null;
    }

    public void sendConnectStateEvent(String macAddr, int connectState) {
        if (!TextUtils.isEmpty(macAddr)) {
            for (int i = 0; i < this.list.size(); i++) {
                DeviceListBean bean = this.list.get(i);
                if (macAddr.contains(bean.dev_mac)) {
                    KLog.d("dev_local = " + bean.local_id);
                    EventBus.getDefault().post(new RefreshPaneEvent(bean.local_id, connectState));
                    return;
                }
            }
        }
    }

    public boolean hasMacAddr(String macAddr) {
        for (int i = 0; i < this.list.size(); i++) {
            DeviceListBean bean = this.list.get(i);
            if (macAddr.contains(bean.dev_mac)) {
                return true;
            }
        }
        return false;
    }

    public void setIsUpdating(boolean isUpdating) {
        this.isUpdating = isUpdating;
    }

    public void setUpdateFinish() {
        setIsUpdating(false);
        this.checkVersion.setUpdating(false);
        this.context.finish();
    }

    public void sendCMD(String power, int pos, String macAddr) {
        KLog.d("RoomDetailPresenter", "power = " + power + " pos:" + pos);
        if (!TextUtils.isEmpty(macAddr)) {
            if (!BleControl.isConnectMac(macAddr)) {
                connectDevice(macAddr);
                this.delaySendCmd = power;
                this.delaySendPos = pos;
                return;
            }
            sendData(power, pos, macAddr);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendData(String power, int pos, String macAddr) {
        if (!TextUtils.isEmpty(power) && power.contains(">irda")) {
            String[] split = power.split(";");
            if (split.length == 1) {
                String power2 = power.replace(";", "");
                KLog.d("lastCmd = " + this.lastCmd);
                if (!TextUtils.isEmpty(this.lastCmd) && this.lastCmd.equals(power2)) {
                    BleTools.writeOldUpdateData(macAddr, ">ss\r\n".getBytes());
                    return;
                }
                KLog.d("power = " + power2);
                this.lastCmd = power2;
                if (power2.contains("\r\n")) {
                    KLog.d("rrrrnnnn");
                }
                BleTools.writeOldUpdateData(macAddr, power2.getBytes());
                return;
            }
            if (split.length == 2) {
                split[pos] = split[pos].replace(";", "");
                if (!TextUtils.isEmpty(this.lastCmd) && this.lastCmd.equals(split[pos])) {
                    BleTools.writeOldUpdateData(macAddr, ">ss\r\n".getBytes());
                    return;
                }
                KLog.d("split[pos] = " + split[pos]);
                this.lastCmd = split[pos];
                if (split[pos].contains("\r\n")) {
                    KLog.d("rrrrnnnn");
                }
                BleTools.writeOldUpdateData(macAddr, split[pos].getBytes());
            }
        }
    }

    public void sendCMD(int keyId, String dev_local, int pos, String macAddr) {
        String keyCmd = MyDbUtils.getStudyKeyCmd(this.context, keyId, dev_local, this.email);
        KLog.d("keyId = " + keyId);
        KLog.d("dev_local = " + dev_local);
        KLog.d("keyCmd = " + keyCmd);
        sendCMD(keyCmd, pos, macAddr);
    }

    public void connectDevice(String macAddr) {
        if (this.using) {
            this.start = System.currentTimeMillis();
            if (!TextUtils.isEmpty(macAddr)) {
                this.mConnNotifyHandler.removeCallbacks(this.connect);
                if (!BleControl.isConnectMac(macAddr)) {
                    this.currDeviceMac = macAddr;
                    if (!BleControl.isConnectMac(this.currDeviceMac)) {
                        this.curConningMac = null;
                        this.mConnNotifyHandler.removeCallbacks(this.runnableRestScan);
                        KLog.d("macAddr = " + macAddr);
                        if (BleControl.checkBluetoothDeviceIsRemote(macAddr)) {
                            sendConnectStateEvent(macAddr, 0);
                            KLog.d("connectMac");
                            this.type = 0;
                            BleControl.connectMac(macAddr, true);
                            this.mConnNotifyHandler.removeCallbacks(this.runnableRestScan);
                            this.mConnNotifyHandler.postDelayed(this.runnableRestScan, 5000L);
                            return;
                        }
                        KLog.d("doDiscovery");
                        sendConnectStateEvent(macAddr, 0);
                        BleControl.doDiscovery();
                        this.type = 1;
                    }
                }
            }
        }
    }

    public void removeNotication() {
        ConnectionNotificationCenter.defaultCenter().removeObserver(this.context);
    }

    public void closeConnection() {
        if (this.pool != null) {
            this.pool.shutdown();
        }
        if (this.versionList != null) {
            this.versionMgr.writeToFile(this.versionList);
        }
        this.mConnNotifyHandler.removeCallbacks(this.runnableRestScan);
        BleControl.stopDiscovery();
        for (int i = 0; i < this.list.size(); i++) {
            String dev_mac = this.list.get(i).dev_mac;
            if (!TextUtils.isEmpty(dev_mac)) {
                KLog.d("disconnecttMac = " + dev_mac);
                BleControl.disconnecttMac(dev_mac);
            }
        }
    }

    public void disconnectAll() {
        BleControl.stopDiscovery();
        for (int i = 0; i < this.list.size(); i++) {
            String dev_mac = this.list.get(i).dev_mac;
            if (!TextUtils.isEmpty(dev_mac)) {
                KLog.d("disconnecttMac = " + dev_mac);
                BleControl.disconnecttMac(dev_mac);
                sendConnectStateEvent(dev_mac, 0);
            }
        }
    }

    public void setCurrDeviceMac(String currDeviceMac) {
        this.currDeviceMac = currDeviceMac;
        this.curConningMac = null;
    }

    public void setBatteryRecord(String macAddress) {
        for (int i = 0; i < this.batteryList.size(); i++) {
            String address = this.batteryList.get(i).macAddress;
            if (address.contains(macAddress)) {
                this.batteryList.get(i).getBattery = true;
                return;
            }
        }
    }

    public boolean getBatteryRecord(String macAddress) {
        for (int i = 0; i < this.batteryList.size(); i++) {
            String address = this.batteryList.get(i).macAddress;
            if (address.contains(macAddress)) {
                return this.batteryList.get(i).getBattery;
            }
        }
        return false;
    }

    public void sendPin(String macAddress) {
        if (this.list != null) {
            for (int i = 0; i < this.list.size(); i++) {
                DeviceListBean bean = this.list.get(i);
                if (macAddress.equals(bean.dev_mac)) {
                    String pinCode = bean.pin_code;
                    String data = ">pin " + pinCode + "\r\n";
                    KLog.d("pin = " + data);
                    BleTools.writeOldUpdateData(macAddress, data.getBytes());
                }
            }
        }
    }

    public void changeConnection(String macAddr) {
        if (BleControl.isConnectMac(macAddr)) {
            BleControl.setConnectMacState(macAddr, false);
        } else {
            BleControl.connectMac(macAddr, false);
        }
    }
}
