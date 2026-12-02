package com.vandenheste.klikr.presenter;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.BluetensShell;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.StrUtils;
import com.etek.bluetoothlib.xlib.XLog;
import com.facebook.login.widget.ToolTipPopup;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.AddDeviceEvent;
import com.vandenheste.klikr.event.UpdateEvent;
import com.vandenheste.klikr.event.UploadData;
import com.vandenheste.klikr.iview.ILearningView;
import com.vandenheste.klikr.iview.IListView;
import com.vandenheste.klikr.model.LearningModel;
import com.vandenheste.klikr.utils.BleTools;
import com.vandenheste.klikr.utils.DrawUtils;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.view.LearningActivity;
import com.vandenheste.klikr.view.RoomDetailActivity;
import com.vandenheste.klikr.view.dialog.DialogBuilder;
import com.vandenheste.klikr.view.dialog.LoadingBar;
import com.vandenheste.klikr.view.dialog.MessageDialog;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class LearningPresenter extends EListViewPresenter<LearningBean> {
    private final int REQUEST_ENABLE_BT;
    private byte STOP_TYPE_CONNECT_FINAL;
    private byte STOP_TYPE_DEVICES_STOP;
    private byte STOP_TYPE_NONE;
    private byte STOP_TYPE_READ_DATA_FINAL;
    private byte STOP_TYPE_TIME_OVER;
    private byte STOP_TYPE_UPDATE;
    private byte STOP_TYPE_USER_STOP;
    public final String TAG;
    private List<String> addrList;
    private DeviceListBean bean;
    private BluetensShell bluetensShell;
    private LearnCallBack callBack;
    Runnable check;
    Runnable checkUpdateDevice;
    private boolean close;
    private LearningActivity context;
    private int count;
    private int currLearnTime;
    private String dev_local;
    private String email;
    private boolean fail;
    private int failCount;
    private ILearningView iLearningView;
    private boolean init;
    private int ir_type;
    private boolean isConnected;
    private boolean isFinished;
    private boolean isSending;
    private long lastSend;
    private boolean learning;
    private List<LearningBean> list;
    private LoadingBar loadingBar;
    private byte mBluetensStopType;
    private final Handler mConnectionHandler;
    private final String mNewBluetensName;
    private String macAddr;
    private LearningModel model;
    private String pinCode;
    private boolean receive;
    private int refer;
    private int shouldLearnTime;
    private boolean startLearn;
    private long timeOut;
    private int timeOutCount;
    private Runnable timeout;
    private int type;
    private String updateDeviceMac;

    public interface LearnCallBack {
        void learn();
    }

    static /* synthetic */ int access$1508(LearningPresenter x0) {
        int i = x0.timeOutCount;
        x0.timeOutCount = i + 1;
        return i;
    }

    static /* synthetic */ int access$1608(LearningPresenter x0) {
        int i = x0.failCount;
        x0.failCount = i + 1;
        return i;
    }

    static /* synthetic */ int access$2208(LearningPresenter x0) {
        int i = x0.currLearnTime;
        x0.currLearnTime = i + 1;
        return i;
    }

    public void setIsFinished(boolean isFinished) {
        this.isFinished = isFinished;
    }

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
        KLog.d("pinCode = " + pinCode);
        KLog.d("type = " + this.type);
    }

    public boolean isStartLearn() {
        return this.startLearn;
    }

    public void setStartLearn(boolean startLearn) {
        this.startLearn = startLearn;
    }

    public void setShouldLearnTime(int shouldLearnTime) {
        this.shouldLearnTime = shouldLearnTime;
    }

    public void setCurrLearnTime(int currLearnTime) {
        this.currLearnTime = currLearnTime;
    }

    public void setRefer(int refer) {
        this.refer = refer;
    }

    public LearningPresenter(ILearningView iLearningView, LearningActivity context, List<LearningBean> list, int ir_type) {
        super(iLearningView, list);
        this.isConnected = false;
        this.TAG = "LearningPresenter";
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
        this.init = false;
        this.timeOutCount = 0;
        this.check = new Runnable() { // from class: com.vandenheste.klikr.presenter.LearningPresenter.1
            @Override // java.lang.Runnable
            public void run() {
                LearningPresenter.this.checkCounts();
                LearningPresenter.this.mConnectionHandler.removeCallbacks(this);
            }
        };
        this.checkUpdateDevice = new Runnable() { // from class: com.vandenheste.klikr.presenter.LearningPresenter.2
            @Override // java.lang.Runnable
            public void run() {
                LearningPresenter.this.checkUpdateDevice();
                LearningPresenter.this.mConnectionHandler.removeCallbacks(this);
            }
        };
        this.mConnectionHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.LearningPresenter.3
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message msg) {
                if (LearningPresenter.this.close) {
                    return false;
                }
                XLog.v("LearningPresenter", "mConnectionHandler :" + msg.what);
                switch (msg.what) {
                    case 108:
                    default:
                        return false;
                    case ConnectionNotify.CONN_NOTIFY_DISCOVERY /* 1010 */:
                        XLog.e("LearningPresenter", "ConnectionNotify.CONN_NOTIFY_DISCOVERY");
                        NewDeviceDataSource mNewDevices = NewDeviceDataSource.defaultSrc();
                        int nMax = mNewDevices.count();
                        if (LearningPresenter.this.type == 0) {
                            LearningPresenter.this.addrList.clear();
                            for (int n = 0; n < nMax; n++) {
                                NewDeviceDataSource.ExtBluetoothDevice extBD = mNewDevices.itemAtIndex(n);
                                BluetoothDevice bd = extBD.bluetoothDevice;
                                String name = bd.getName();
                                String address = bd.getAddress();
                                if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(address)) {
                                    if (TextUtils.isEmpty(LearningPresenter.this.macAddr)) {
                                        int deviceListExist = MyDbUtils.getDeviceListExist(LearningPresenter.this.context, address, LearningPresenter.this.email);
                                        KLog.d("deviceListExist = " + deviceListExist);
                                        KLog.d("name = " + name);
                                        if (Constant.isSelfDeviceName(name) && deviceListExist == 0) {
                                            LearningPresenter.this.addrList.add(address);
                                        }
                                    } else {
                                        if (!BleControl.isConnectMac(LearningPresenter.this.macAddr)) {
                                            BleControl.connectMac(LearningPresenter.this.macAddr, false);
                                        }
                                        return false;
                                    }
                                }
                            }
                            if (!LearningPresenter.this.init) {
                                LearningPresenter.this.init = true;
                                LearningPresenter.this.mConnectionHandler.postDelayed(LearningPresenter.this.check, 5000L);
                            }
                        } else {
                            if (LearningPresenter.this.type != 1 || TextUtils.isEmpty(LearningPresenter.this.updateDeviceMac)) {
                                return false;
                            }
                            for (int n2 = 0; n2 < nMax; n2++) {
                                NewDeviceDataSource.ExtBluetoothDevice extBD2 = mNewDevices.itemAtIndex(n2);
                                BluetoothDevice bd2 = extBD2.bluetoothDevice;
                                String name2 = bd2.getName();
                                String address2 = bd2.getAddress();
                                KLog.d(address2 + " - " + LearningPresenter.this.updateDeviceMac);
                                if (address2.equals(LearningPresenter.this.updateDeviceMac) && Constant.isSelfDeviceName(name2)) {
                                    BleControl.connectMac(LearningPresenter.this.updateDeviceMac, false);
                                    return false;
                                }
                            }
                            LearningPresenter.this.mConnectionHandler.postDelayed(LearningPresenter.this.checkUpdateDevice, 5000L);
                        }
                        return false;
                    case 1011:
                        if (msg.arg1 == 0) {
                            KLog.d("重连");
                            LearningPresenter.this.loadingBar.show();
                            KLog.d("BleControl", "doDiscovery");
                            BleControl.doDiscovery();
                        }
                        if (msg.arg1 != 0) {
                            LearningPresenter.this.loadingBar.close();
                            BleControl.stopDiscovery();
                            LearningPresenter.this.isConnected = true;
                            LearningPresenter.this.mBluetensStopType = LearningPresenter.this.STOP_TYPE_NONE;
                            Log.d("LearningPresenter", "连接成功");
                            LearningPresenter.this.removeCallback();
                            LearningPresenter.this.timeOutCount = 0;
                            LearningPresenter.this.failCount = 0;
                            LearningBean temp = LearningPresenter.this.context.getCurrItem();
                            if (temp != null) {
                                temp.learned = false;
                            }
                            if (LearningPresenter.this.callBack == null || !LearningPresenter.this.learning) {
                                LearningPresenter.this.learning = false;
                                LearningPresenter.this.startLearning();
                            } else {
                                LearningPresenter.this.callBack.learn();
                                LearningPresenter.this.learning = false;
                            }
                        }
                        return false;
                    case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                        Bundle bundle = msg.getData();
                        if (bundle != null) {
                            if (LearningPresenter.this.isFinished) {
                                KLog.d("finish");
                                return false;
                            }
                            byte[] data = bundle.getByteArray("data");
                            String str = new String(data);
                            KLog.d("LearningPresenter", "str = " + str);
                            KLog.d("LearningPresenter", "str1 = " + StrUtils.hexByte2String(data));
                            LearningPresenter.this.isSending = false;
                            if (!str.contains("\r\n")) {
                                if (str.contains("\r")) {
                                    str = str.replace("\r", "");
                                }
                                if (str.contains("\n")) {
                                    str = str.replace("\n", "");
                                }
                                str = str + "\r\n";
                            }
                            KLog.d("LearningPresenter", "str2 = " + StrUtils.hexByte2String(data));
                            LearningBean temp2 = LearningPresenter.this.context.getCurrItem();
                            if (str.contains(">irda") && !temp2.learned) {
                                LearningPresenter.this.receive = true;
                                if (LearningPresenter.this.currLearnTime == 0) {
                                    temp2.study_cmd = "";
                                }
                                LearningPresenter.access$2208(LearningPresenter.this);
                                if (LearningPresenter.this.currLearnTime == LearningPresenter.this.shouldLearnTime) {
                                    LearningPresenter.this.startLearn = false;
                                    LearningPresenter.this.context.insertKeys(str);
                                    temp2.hasLearned = true;
                                    temp2.changed = true;
                                    temp2.hasStudyBefore = true;
                                    temp2.learned = true;
                                    temp2.create_time = MyStrUtils.getTime();
                                    temp2.learnState = 2;
                                    LearningPresenter.this.learning = false;
                                    LearningPresenter.this.context.setLearnedDevice();
                                } else {
                                    LearningPresenter.this.startLearn = false;
                                    LearningPresenter.this.context.insertKeys(str);
                                    temp2.learnState = 1;
                                    temp2.changed = true;
                                    LearningPresenter.this.context.refreshItem();
                                    LearningPresenter.this.context.refreshPressAgainHint();
                                    LearningPresenter.this.sendCmd();
                                }
                            } else if (str.contains("err") && !temp2.learned) {
                                LearningPresenter.access$1508(LearningPresenter.this);
                                if (LearningPresenter.this.timeOutCount == 2) {
                                    LearningPresenter.this.receive = true;
                                    LearningPresenter.this.startLearn = false;
                                    LearningPresenter.this.learning = false;
                                    LearningPresenter.this.context.createLearnHintDialog();
                                } else if (LearningPresenter.this.learning && LearningPresenter.this.timeOutCount < 2) {
                                    LearningPresenter.this.sendCmd();
                                }
                            } else if (str.contains("fail")) {
                                if (LearningPresenter.this.failCount < 2) {
                                    LearningPresenter.access$1608(LearningPresenter.this);
                                    if (LearningPresenter.this.failCount == 2) {
                                        DialogBuilder.showErrorDialog(LearningPresenter.this.context, new MessageDialog.DialogCallback() { // from class: com.vandenheste.klikr.presenter.LearningPresenter.3.1
                                            @Override // com.vandenheste.klikr.view.dialog.MessageDialog.DialogCallback
                                            public void click() {
                                                LearningPresenter.this.context.finish();
                                            }
                                        });
                                    }
                                }
                                LearningPresenter.this.fail = true;
                                if (LearningPresenter.this.type == 0) {
                                    BleTools.sendPin(LearningPresenter.this.context, LearningPresenter.this.macAddr);
                                } else {
                                    BleTools.sendPin(LearningPresenter.this.macAddr, LearningPresenter.this.pinCode);
                                }
                            } else if (str.contains("ok") && LearningPresenter.this.fail) {
                                LearningPresenter.this.fail = false;
                                LearningPresenter.this.sendCmd();
                            }
                        }
                        return false;
                }
            }
        });
        this.learning = false;
        this.timeout = new Runnable() { // from class: com.vandenheste.klikr.presenter.LearningPresenter.6
            @Override // java.lang.Runnable
            public void run() {
                if (System.currentTimeMillis() - LearningPresenter.this.timeOut > 5000 && !LearningPresenter.this.receive) {
                    KLog.d("timeout");
                    LearningPresenter.this.startLearn = false;
                }
            }
        };
        this.list = list;
        this.ir_type = ir_type;
        this.iLearningView = iLearningView;
        this.context = context;
        this.loadingBar = new LoadingBar(context);
        this.loadingBar.setCancelable(false);
        this.addrList = new ArrayList();
        this.email = PreferenceUtils.getEmailAddr(context);
        this.refer = 161;
    }

    public void setUpdateDeviceMac(String updateDeviceMac) {
        KLog.d("updateDeviceMac = " + updateDeviceMac);
        this.updateDeviceMac = updateDeviceMac;
        this.macAddr = updateDeviceMac;
    }

    public void setMacAddr(String macAddr) {
        KLog.d("macAddr = " + macAddr);
        this.macAddr = macAddr;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setDevLocal(String dev_local) {
        this.dev_local = dev_local;
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void initModel(IListView iListView, List<LearningBean> list) {
        this.model = new LearningModel(iListView, list);
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void getLoadData() {
        if (this.list != null) {
            this.loadingBar.show();
            this.list.clear();
            initData();
            this.iListView.refreshList();
            initState();
            this.loadingBar.close();
        }
    }

    private void initData() {
        List<LearningBean> tempList;
        if (this.type == 0) {
            List<LearningBean> panel = DrawUtils.getPanel(this.context, this.ir_type, this.dev_local);
            if (panel != null) {
                for (int i = 0; i < panel.size(); i++) {
                    LearningBean temp = panel.get(i);
                    if (temp.study_icon.contains("text:")) {
                        KLog.d(temp.study_icon);
                        temp.type = 1;
                    }
                }
                this.list.addAll(panel);
                return;
            }
            return;
        }
        if (this.type == 1 && (tempList = MyDbUtils.getStudyListByDevice(this.context, this.dev_local, this.email)) != null) {
            String dev_local = tempList.get(0).dev_local;
            String time = MyStrUtils.getTime();
            String user = tempList.get(0).user;
            int[] keysId = DrawUtils.getKeysId(this.ir_type);
            KLog.d("ir_type = " + this.ir_type);
            KLog.d("keysId = " + keysId.length);
            List<LearningBean> resortList = new ArrayList<>();
            for (int i2 : keysId) {
                LearningBean bean = MyDbUtils.getKeyList(this.context, i2);
                if (bean != null) {
                    bean.create_time = time;
                    bean.dev_local = dev_local;
                    bean.local_id = MyStrUtils.createLocalCode(bean, bean.key_name);
                    bean.user = user;
                    resortList.add(bean);
                }
            }
            KLog.d("resortList1 = " + resortList.size());
            for (int i3 = 0; i3 < resortList.size(); i3++) {
                LearningBean resortBean = resortList.get(i3);
                int j = 0;
                while (j < tempList.size()) {
                    LearningBean tempBean = tempList.get(j);
                    if (resortBean.key_code == tempBean.key_code) {
                        tempBean.copy(resortBean);
                        tempList.remove(j);
                        j--;
                    }
                    j++;
                }
                if (TextUtils.isEmpty(resortBean.study_cmd)) {
                    resortBean.isNewItem = true;
                }
            }
            KLog.d("resortList2 = " + resortList.size());
            int len = resortList.size();
            for (int i4 = 0; i4 < len; i4++) {
                LearningBean temp2 = resortList.get(i4);
                if (!TextUtils.isEmpty(temp2.study_icon) && temp2.study_icon.contains("text:")) {
                    KLog.d(temp2.study_icon);
                    temp2.type = 1;
                }
                if (!TextUtils.isEmpty(temp2.study_cmd)) {
                    temp2.learnState = 2;
                    temp2.hasStudyBefore = true;
                }
            }
            this.list.addAll(resortList);
            for (int i5 = 0; i5 < this.list.size(); i5++) {
                String study_cmd = this.list.get(i5).study_cmd;
                if (!TextUtils.isEmpty(study_cmd)) {
                    this.list.get(i5).hasLearned = true;
                }
            }
        }
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public int getTotal() {
        return 0;
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void loadMore() {
    }

    private void initState() {
        boolean first = true;
        int i = 0;
        while (true) {
            if (i >= this.list.size()) {
                break;
            }
            if (!this.list.get(i).isClick) {
                i++;
            } else {
                first = false;
                break;
            }
        }
        if (first) {
        }
    }

    public void addConnectionNotificationCenterHandler() {
        ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
        connNotifyCenter.addObserver(this.context, this.mConnectionHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkCounts() {
        this.count = this.addrList.size();
        KLog.d("count = " + this.count);
        if (this.count == 1) {
            this.macAddr = this.addrList.get(0);
            if (!TextUtils.isEmpty(this.macAddr)) {
                BleControl.connectMac(this.macAddr, false);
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

    /* JADX INFO: Access modifiers changed from: private */
    public void checkUpdateDevice() {
        if (!TextUtils.isEmpty(this.macAddr)) {
            BleControl.connectMac(this.macAddr, false);
        } else {
            BleControl.stopDiscovery();
            this.context.createTimeOutDialog();
        }
    }

    public void setInit(boolean init) {
        this.init = init;
    }

    public void checkConnection(String macAddr) {
        if (BleControl.isConnectMac(macAddr)) {
            BleControl.setConnectMacState(macAddr, false);
        } else {
            BleControl.connectMac(macAddr, false);
        }
    }

    public void changeConnection() {
        if (!TextUtils.isEmpty(this.macAddr)) {
            BleControl.setConnectMacState(this.macAddr, true);
        }
    }

    public void search() {
        KLog.d("BleControl", "doDiscovery");
        BleControl.doDiscovery();
    }

    public void setClose(boolean close) {
        this.close = close;
    }

    public void startLearning() {
        this.timeOutCount = 0;
        this.learning = true;
        sendCmd();
    }

    public void sendCmd() {
        Log.d("LearningPresenter", "sendCmd");
        if (System.currentTimeMillis() - this.lastSend > Constant.TIME_OUT) {
            this.isSending = false;
        }
        if (!this.isSending) {
            this.lastSend = System.currentTimeMillis();
            if (!TextUtils.isEmpty(this.macAddr)) {
                if (!BleControl.isConnectMac(this.macAddr)) {
                    this.callBack = new LearnCallBack() { // from class: com.vandenheste.klikr.presenter.LearningPresenter.4
                        @Override // com.vandenheste.klikr.presenter.LearningPresenter.LearnCallBack
                        public void learn() {
                            KLog.d("callBack");
                            LearningPresenter.this.startLearning();
                        }
                    };
                    this.init = false;
                    search();
                    return;
                } else {
                    KLog.d("no callBack");
                    this.callBack = null;
                    this.isSending = true;
                    BleTools.writeOldUpdateData(this.macAddr, ">sr\r\n".getBytes());
                    return;
                }
            }
            this.callBack = new LearnCallBack() { // from class: com.vandenheste.klikr.presenter.LearningPresenter.5
                @Override // com.vandenheste.klikr.presenter.LearningPresenter.LearnCallBack
                public void learn() {
                    KLog.d("callBack1 = " + LearningPresenter.this.callBack);
                    LearningPresenter.this.startLearning();
                }
            };
            this.init = false;
            search();
        }
    }

    public void closeConnection() {
        if (!TextUtils.isEmpty(this.macAddr) && BleControl.isConnectMac(this.macAddr)) {
            this.close = true;
            KLog.d("closeConnection = " + this.macAddr);
            BleControl.disconnecttMac(this.macAddr);
        }
    }

    public void removeNotication() {
        ConnectionNotificationCenter.defaultCenter().removeObserver(this.context);
    }

    public void showLoading() {
        if (this.loadingBar != null) {
            this.loadingBar.show();
        }
    }

    public void closeLoading() {
        if (this.loadingBar != null) {
            this.loadingBar.close();
        }
    }

    public void setDeviceBean(DeviceListBean temp) {
        this.bean = temp;
    }

    public void addDevice(String room_local) {
        if (!TextUtils.isEmpty(this.macAddr)) {
            String time = MyStrUtils.getTime();
            this.bean.dev_mac = this.macAddr;
            this.bean.local_id = MyStrUtils.createLocalCode(this.bean, this.bean.dev_name);
            this.bean.room_local = room_local;
            int i = 0;
            while (i < this.list.size()) {
                LearningBean temp = this.list.get(i);
                if (TextUtils.isEmpty(temp.study_cmd)) {
                    this.list.remove(i);
                    i--;
                } else {
                    temp.create_time = time;
                    temp.dev_local = this.bean.local_id;
                    temp.local_id = MyStrUtils.createLocalCode(temp, temp.key_name);
                }
                i++;
            }
            UploadData uploadData = new UploadData();
            uploadData.learnList = new ArrayList();
            uploadData.learnList.addAll(this.list);
            uploadData.deviceBean = this.bean;
            uploadData.deviceBean.dev_mac = this.macAddr;
            EventBus.getDefault().post(uploadData);
            MyDbUtils.insertDeviceList(this.bean, this.context);
            for (int i2 = 0; i2 < this.list.size(); i2++) {
                MyDbUtils.insertStudyKey(this.list.get(i2), this.context);
            }
            String pinCode = PreferenceUtils.getPinCode(this.context);
            String data = ">pin " + pinCode + "\r\n";
            BleTools.writeOldUpdateData(this.macAddr, data.getBytes());
            EventBus.getDefault().post(new AddDeviceEvent(2));
        }
    }

    public void openRoom() {
        if (this.refer != 162) {
            Intent intent = new Intent(this.context, (Class<?>) RoomDetailActivity.class);
            intent.putExtra("room_local", this.bean.room_local);
            intent.putExtra("roomName", MyDbUtils.getRoomNameByLocal(this.context, this.bean.room_local, this.email));
            intent.putExtra("lastDevLocal", MyDbUtils.getLastDevLocal(this.context, this.bean.room_local, this.email));
            intent.putExtra("firstCreate", true);
            this.context.startActivity(intent);
        }
    }

    private void startLearnTimeout() {
        this.receive = false;
        this.mConnectionHandler.removeCallbacks(this.timeout);
        this.timeOut = System.currentTimeMillis();
        this.mConnectionHandler.postDelayed(this.timeout, ToolTipPopup.DEFAULT_POPUP_DISPLAY_TIME);
    }

    public void update() {
        List<LearningBean> changeList = new ArrayList<>();
        List<LearningBean> newList = new ArrayList<>();
        String time = MyStrUtils.getTime();
        for (int i = 0; i < this.list.size(); i++) {
            LearningBean bean = this.list.get(i);
            if (bean.changed && !bean.isNewItem) {
                bean.create_time = time;
                changeList.add(bean);
            } else if (!TextUtils.isEmpty(bean.study_cmd) && bean.isNewItem) {
                newList.add(bean);
            }
        }
        for (int i2 = 0; i2 < changeList.size(); i2++) {
            MyDbUtils.updateStudyKey(this.context, changeList.get(i2), this.email);
        }
        UpdateEvent updateEvent = new UpdateEvent();
        updateEvent.learnList = new ArrayList();
        updateEvent.learnList.addAll(changeList);
        EventBus.getDefault().post(updateEvent);
        UploadData uploadData = new UploadData();
        uploadData.learnList = new ArrayList();
        uploadData.learnList.addAll(newList);
        EventBus.getDefault().post(uploadData);
        for (int i3 = 0; i3 < newList.size(); i3++) {
            MyDbUtils.insertStudyKey(newList.get(i3), this.context);
        }
    }

    public void removeCallback() {
        this.mConnectionHandler.removeCallbacks(this.check);
        this.mConnectionHandler.removeCallbacks(this.checkUpdateDevice);
    }
}
