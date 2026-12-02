package com.vandenheste.klikr.presenter;

import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;
import com.alibaba.fastjson.JSON;
import com.etek.bluetoothlib.bluetooth.BluetensShell;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.notify.ControlNotificationCenter;
import com.etek.bluetoothlib.observer.MainService;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.xlib.XLog;
import com.parse.FindCallback;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.SaveCallback;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.bean.RoomShareInfo;
import com.vandenheste.klikr.bean.ShareList;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.UpdateEvent;
import com.vandenheste.klikr.event.UploadData;
import com.vandenheste.klikr.iview.IHomeView;
import com.vandenheste.klikr.iview.IListView;
import com.vandenheste.klikr.model.HomeModel;
import com.vandenheste.klikr.utils.MyAsyncTool;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.NetworkUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.utils.parsetask.CheckInfo;
import com.vandenheste.klikr.utils.parsetask.GetInfoTask;
import com.vandenheste.klikr.view.HomeActivity;
import com.vandenheste.klikr.view.QRCreateActivity;
import com.vandenheste.klikr.view.dialog.LoadingBar;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;
import rx.Observable;
import rx.Subscriber;
import rx.android.schedulers.AndroidSchedulers;
import rx.functions.Action1;
import rx.schedulers.Schedulers;

/* JADX INFO: loaded from: classes.dex */
public class HomePresenter extends EListViewPresenter<RoomInfo> {
    private final int REQUEST_ENABLE_BT;
    private byte STOP_TYPE_CONNECT_FINAL;
    private byte STOP_TYPE_DEVICES_STOP;
    private byte STOP_TYPE_NONE;
    private byte STOP_TYPE_READ_DATA_FINAL;
    private byte STOP_TYPE_TIME_OVER;
    private byte STOP_TYPE_UPDATE;
    private byte STOP_TYPE_USER_STOP;
    private final String TAG;
    private Handler background;
    private HandlerThread backgroundThread;
    private BluetensShell bluetensShell;
    private CheckInfo checkInfo;
    private HomeActivity context;
    private String email;
    private GetInfoTask getInfoTask;
    private IHomeView iHomeView;
    private List<RoomInfo> list;
    private LoadingBar loadingBar;
    private byte mBluetensStopType;
    private final Handler mConnectionHandler;
    private Handler mControlNotifyHandler;
    private String mDefBluensMac;
    private final String mNewBluetensName;
    private HomeModel model;

    public HomePresenter(IHomeView iHomeView, List<RoomInfo> list, HomeActivity context) {
        super(iHomeView, list);
        this.TAG = "HomePresenter";
        this.REQUEST_ENABLE_BT = 1;
        this.mDefBluensMac = null;
        this.mNewBluetensName = Constant.KlikRName;
        this.mControlNotifyHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.13
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message msg) {
                XLog.v("HomePresenter", "mControlNotifyHandler sendMessageToService:" + msg.what);
                HomePresenter.this.context.sendMessageToService(msg.what, msg.arg1, msg.arg2, msg.obj, msg.getData());
                switch (msg.what) {
                    case 161:
                        if (msg.arg1 == 0 || 1 == msg.arg1) {
                        }
                        break;
                }
                return false;
            }
        });
        this.STOP_TYPE_NONE = (byte) 0;
        this.STOP_TYPE_USER_STOP = (byte) 1;
        this.STOP_TYPE_TIME_OVER = (byte) 2;
        this.STOP_TYPE_DEVICES_STOP = (byte) 3;
        this.STOP_TYPE_CONNECT_FINAL = (byte) 4;
        this.STOP_TYPE_READ_DATA_FINAL = (byte) 5;
        this.STOP_TYPE_UPDATE = (byte) 6;
        this.mBluetensStopType = this.STOP_TYPE_NONE;
        this.mConnectionHandler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.14
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message msg) {
                XLog.v("HomePresenter", "mConnectionHandler :" + msg.what);
                switch (msg.what) {
                    case 1011:
                        if (msg.arg1 == 0) {
                        }
                        break;
                    case ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED /* 1012 */:
                        Bundle bundle = msg.getData();
                        if (bundle != null) {
                            byte[] data = bundle.getByteArray("data");
                            Log.d("HomePresenter", new String(data));
                        }
                        break;
                }
                return false;
            }
        });
        this.list = list;
        this.iHomeView = iHomeView;
        this.context = context;
        this.bluetensShell = new BluetensShell();
        this.loadingBar = new LoadingBar(context);
        this.email = PreferenceUtils.getEmailAddr(context);
    }

    private void initTask() {
        this.getInfoTask = new GetInfoTask(this.context, this.email);
        this.getInfoTask.setCallBack(new GetInfoTask.CallBack() { // from class: com.vandenheste.klikr.presenter.HomePresenter.1
            @Override // com.vandenheste.klikr.utils.parsetask.GetInfoTask.CallBack
            public void refresh(int type) {
                HomePresenter.this.mConnectionHandler.post(new Runnable() { // from class: com.vandenheste.klikr.presenter.HomePresenter.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomePresenter.this.mConnectionHandler.removeCallbacks(this);
                        HomePresenter.this.initData();
                    }
                });
                KLog.d("type = " + type);
                if (type == 11) {
                    HomePresenter.this.checkInfo.start();
                }
            }
        });
        this.checkInfo = new CheckInfo(this.email, this.context);
        this.checkInfo.setCheckCallBack(new CheckInfo.CheckCallBack() { // from class: com.vandenheste.klikr.presenter.HomePresenter.2
            @Override // com.vandenheste.klikr.utils.parsetask.CheckInfo.CheckCallBack
            public void handle() {
                HomePresenter.this.mConnectionHandler.post(new Runnable() { // from class: com.vandenheste.klikr.presenter.HomePresenter.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HomePresenter.this.mConnectionHandler.removeCallbacks(this);
                        HomePresenter.this.initData();
                    }
                });
            }
        });
    }

    private void initBackgroundHandler() {
        this.backgroundThread = new HandlerThread("parseTask");
        this.backgroundThread.start();
        this.background = new Handler(this.backgroundThread.getLooper(), new Handler.Callback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.3
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message msg) {
                return false;
            }
        });
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void initModel(IListView iListView, List<RoomInfo> list) {
        this.model = new HomeModel(iListView, list);
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void getLoadData() {
        if (this.list != null) {
            initData();
        }
    }

    public synchronized void getNetworkData() {
        if (!NetworkUtils.isNetworkConnected(this.context)) {
        }
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public int getTotal() {
        return 0;
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void loadMore() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initData() {
        this.list.clear();
        String email = PreferenceUtils.getEmailAddr(this.context);
        List<RoomInfo> temp = MyDbUtils.getRoomInfoList(this.context, email);
        if (temp != null) {
            this.list.addAll(temp);
        }
        this.iListView.refreshList();
    }

    public void showItemEditor() {
        this.iHomeView.backUpList(this.list);
        this.iHomeView.enableItemEditor();
    }

    public void hideItemEditor() {
        this.iHomeView.disableItemEditor();
    }

    public void showShare() {
        this.iHomeView.enableItemShare();
        for (int i = 0; i < this.list.size(); i++) {
            this.list.get(i).isShare = false;
        }
    }

    public void initQR() {
        boolean hasShare = false;
        int i = 0;
        while (true) {
            if (i >= this.list.size()) {
                break;
            }
            if (!this.list.get(i).isShare) {
                i++;
            } else {
                hasShare = true;
                break;
            }
        }
        if (hasShare) {
            this.loadingBar.show();
            ShareList shareList = new ShareList();
            for (int i2 = 0; i2 < this.list.size(); i2++) {
                if (this.list.get(i2).isShare) {
                    if (shareList.list == null) {
                        shareList.list = new ArrayList();
                    }
                    String room_local = this.list.get(i2).local_id;
                    RoomShareInfo info = createInfo(room_local);
                    if (info != null) {
                        shareList.list.add(info);
                    }
                    this.list.get(i2).isShare = false;
                }
            }
            String json = generateJson(shareList);
            uploadInfo(json);
        }
    }

    private RoomShareInfo createInfo(String room_local) {
        RoomShareInfo shareInfo = new RoomShareInfo();
        shareInfo.roomInfo = MyDbUtils.getRoomInfo(this.context, room_local, this.email);
        shareInfo.deviceList = MyDbUtils.getDeviceList(this.context, room_local, this.email);
        if (shareInfo.deviceList != null) {
            shareInfo.learnList = new ArrayList();
            for (int i = 0; i < shareInfo.deviceList.size(); i++) {
                String dev_local = shareInfo.deviceList.get(i).local_id;
                List<LearningBean> studyList = MyDbUtils.getStudyList(this.context, dev_local, this.email);
                if (studyList != null) {
                    shareInfo.learnList.addAll(studyList);
                }
            }
        }
        if (shareInfo.roomInfo == null) {
            return null;
        }
        if (shareInfo.deviceList != null) {
            for (int i2 = 0; i2 < shareInfo.deviceList.size(); i2++) {
            }
        } else {
            shareInfo.deviceList = new ArrayList();
        }
        if (shareInfo.learnList != null) {
            for (int i3 = 0; i3 < shareInfo.learnList.size(); i3++) {
            }
            return shareInfo;
        }
        shareInfo.learnList = new ArrayList();
        return shareInfo;
    }

    private String generateJson(ShareList shareList) {
        try {
            String json = JSON.toJSONString(shareList);
            return json;
        } catch (Exception e) {
            return null;
        }
    }

    public void hideShare() {
        this.iHomeView.disableItemShare();
    }

    private void uploadInfo(String json) {
        if (json != null) {
            final String name = "share" + System.currentTimeMillis();
            KLog.d("json = " + json);
            ParseObject gameScore = new ParseObject("qrdata");
            gameScore.put("dataname", name);
            gameScore.put("datainfo", json);
            gameScore.saveInBackground(new SaveCallback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.4
                @Override // com.parse.ParseCallback1
                public void done(ParseException e) {
                    HomePresenter.this.loadingBar.close();
                    if (e == null) {
                        HomePresenter.this.createShare(name);
                    }
                    KLog.d("code = " + e.getCode() + ", msg = " + e.getMessage());
                    switch (e.getCode()) {
                        case 101:
                            HomePresenter.this.showHint(R.string.email_signin_popup_error_match);
                            break;
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createShare(String info) {
        Intent intent = new Intent(this.context, (Class<?>) QRCreateActivity.class);
        intent.putExtra("data", info);
        this.context.startActivity(intent);
    }

    public void parseJson(final String json) {
        this.loadingBar.show();
        final MyAsyncTool asyncTool = new MyAsyncTool();
        asyncTool.execute(new MyAsyncTool.AysncListenr() { // from class: com.vandenheste.klikr.presenter.HomePresenter.5
            @Override // com.vandenheste.klikr.utils.MyAsyncTool.AysncListenr
            public void background() {
                try {
                    ShareList shareList = (ShareList) JSON.parseObject(json, ShareList.class);
                    if (shareList != null && shareList.list != null) {
                        int len = shareList.list.size();
                        String email = PreferenceUtils.getEmailAddr(HomePresenter.this.context);
                        for (int i = 0; i < len; i++) {
                            RoomShareInfo shareInfo = shareList.list.get(i);
                            RoomInfo roomInfo = shareInfo.roomInfo;
                            int localCount = MyDbUtils.getRoomInfoLocal(HomePresenter.this.context, roomInfo.local_id, email);
                            roomInfo.unique_id = null;
                            roomInfo.user = email;
                            if (localCount == 0) {
                                MyDbUtils.insertRoomInfo(roomInfo, HomePresenter.this.context);
                            }
                            if (localCount == 0) {
                                for (int j = 0; j < shareInfo.deviceList.size(); j++) {
                                    DeviceListBean bean = shareInfo.deviceList.get(j);
                                    bean.user = email;
                                    bean.unique_id = null;
                                    MyDbUtils.insertDeviceList(bean, HomePresenter.this.context);
                                }
                            }
                            if (localCount != 0) {
                                List<DeviceListBean> deviceList = MyDbUtils.getDeviceList(HomePresenter.this.context, roomInfo.local_id, email);
                                if (deviceList != null) {
                                    for (int k = 0; k < shareInfo.learnList.size(); k++) {
                                        LearningBean bean2 = shareInfo.learnList.get(k);
                                        bean2.unique_id = MyDbUtils.getKeyUnique(HomePresenter.this.context, bean2.local_id, email);
                                        for (int j2 = 0; j2 < deviceList.size(); j2++) {
                                            DeviceListBean dev = deviceList.get(j2);
                                            if (bean2.dev_local.equals(dev.local_id)) {
                                                break;
                                            }
                                        }
                                        MyDbUtils.updateStudyInfo(HomePresenter.this.context, bean2, email);
                                    }
                                }
                            } else {
                                for (int k2 = 0; k2 < shareInfo.learnList.size(); k2++) {
                                    LearningBean bean3 = shareInfo.learnList.get(k2);
                                    bean3.unique_id = null;
                                    for (int j3 = 0; j3 < shareInfo.deviceList.size(); j3++) {
                                        DeviceListBean dev2 = shareInfo.deviceList.get(j3);
                                        if (bean3.dev_local.equals(dev2.local_id)) {
                                            break;
                                        }
                                    }
                                    bean3.user = email;
                                    MyDbUtils.insertStudyKey(bean3, HomePresenter.this.context);
                                }
                            }
                            UploadData uploadData = new UploadData();
                            if (localCount == 0) {
                                uploadData.info = shareInfo.roomInfo;
                                uploadData.deviceList = shareInfo.deviceList;
                                uploadData.learnList = shareInfo.learnList;
                                EventBus.getDefault().post(uploadData);
                            } else {
                                UpdateEvent event = new UpdateEvent();
                                event.learnList = shareInfo.learnList;
                                EventBus.getDefault().post(event);
                                KLog.d("UpdateEvent");
                            }
                        }
                    }
                } catch (Exception e) {
                    asyncTool.UIchange(new Runnable() { // from class: com.vandenheste.klikr.presenter.HomePresenter.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            HomePresenter.this.loadingBar.close();
                        }
                    });
                }
            }

            @Override // com.vandenheste.klikr.utils.MyAsyncTool.AysncListenr
            public void update() {
                HomePresenter.this.loadingBar.close();
                HomePresenter.this.getLoadData();
            }
        });
    }

    private void deleteShareInfo(String uniqueId, String email, final String local_id) {
        ParseQuery<ParseObject> query = new ParseQuery<>("ShareRoom");
        query.whereEqualTo("unique_id", uniqueId);
        query.whereEqualTo("user", email);
        query.findInBackground(new FindCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.6
            @Override // com.parse.ParseCallback2
            public void done(List<ParseObject> list, ParseException e) {
                if (e == null && list.size() > 0) {
                    MyDbUtils.deleteSuccessState(HomePresenter.this.context, local_id);
                    for (int i = 0; i < list.size(); i++) {
                        list.get(i).deleteInBackground();
                    }
                }
            }
        });
    }

    private void uploadShareInfo(final String email, final String uniqueId) {
        ParseQuery<ParseObject> query = new ParseQuery<>("ShareRoom");
        query.whereEqualTo("unique_id", uniqueId);
        query.whereEqualTo("user", email);
        query.findInBackground(new FindCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.7
            @Override // com.parse.ParseCallback2
            public void done(List<ParseObject> list, ParseException e) {
                if (e == null && list.size() == 0) {
                    ParseObject parseObject = new ParseObject("ShareRoom");
                    parseObject.put("user", email);
                    parseObject.put("unique_id", uniqueId);
                    parseObject.saveEventually();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showHint(int id) {
        Toast.makeText(this.context, this.context.getString(id), 0).show();
    }

    public void confirmDeletion() {
        Observable.create(new Observable.OnSubscribe<Integer>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.9
            @Override // rx.functions.Action1
            public void call(Subscriber<? super Integer> subscriber) {
                HomePresenter.this.checkRoomIndexChange();
                HomePresenter.this.deleteRoomInfo();
                subscriber.onNext(0);
            }
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Action1<Integer>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.8
            @Override // rx.functions.Action1
            public void call(Integer integer) {
                HomePresenter.this.initData();
            }
        });
        hideItemEditor();
    }

    public void cancelDeletion() {
        this.iHomeView.getDeleteList().clear();
        this.iHomeView.recoverList(this.list);
        hideItemEditor();
        this.iHomeView.refreshList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteRoomInfo() {
        List<RoomInfo> deleteList = this.iHomeView.getDeleteList();
        final List<DeviceListBean> deviceList = new ArrayList<>();
        for (int i = 0; i < deleteList.size(); i++) {
            List<DeviceListBean> temp = MyDbUtils.getDeviceList(this.context, deleteList.get(i).local_id, this.email);
            if (temp != null) {
                deviceList.addAll(temp);
                for (int j = 0; j < deviceList.size(); j++) {
                    BleControl.disconnecttMac(deviceList.get(j).dev_mac);
                }
            }
            RoomInfo info = deleteList.get(i);
            MyDbUtils.insertDeleteList(this.context, info.local_id);
            if (info.is_share == 0) {
                deleteParseData("RoomInfo", info.unique_id, info.local_id);
            } else if (info.is_share == 1) {
                deleteShareInfo(info.unique_id, info.user, info.local_id);
            }
        }
        for (int i2 = 0; i2 < deleteList.size(); i2++) {
            MyDbUtils.deleteRoomInfo(this.context, deleteList.get(i2).local_id, this.email);
            MyDbUtils.deleteDeviceListByRoom(this.context, deleteList.get(i2).local_id, this.email);
        }
        for (int i3 = 0; i3 < deviceList.size(); i3++) {
            DeviceListBean temp2 = deviceList.get(i3);
            MyDbUtils.insertDeleteList(this.context, temp2.local_id);
            if (temp2.ir_type == 2) {
                MyDbUtils.deleteAirconState(this.context, temp2.local_id, this.email);
            }
            if (temp2.is_share == 0) {
                deleteParseData("DeviceInfo", temp2.unique_id, temp2.local_id);
                deleteStudyData(temp2.unique_id);
            }
        }
        this.iHomeView.getDeleteList().clear();
        new Thread(new Runnable() { // from class: com.vandenheste.klikr.presenter.HomePresenter.10
            @Override // java.lang.Runnable
            public void run() {
                List<LearningBean> learnList = new ArrayList<>();
                for (int i4 = 0; i4 < deviceList.size(); i4++) {
                    String dev_local = ((DeviceListBean) deviceList.get(i4)).local_id;
                    List<LearningBean> temp3 = MyDbUtils.getStudyList(HomePresenter.this.context, dev_local, HomePresenter.this.email);
                    if (temp3 != null) {
                        learnList.addAll(temp3);
                    }
                }
                for (int i5 = 0; i5 < learnList.size(); i5++) {
                    MyDbUtils.insertDeleteList(HomePresenter.this.context, learnList.get(i5).local_id);
                }
                for (int i6 = 0; i6 < deviceList.size(); i6++) {
                    String dev_local2 = ((DeviceListBean) deviceList.get(i6)).local_id;
                    MyDbUtils.deleteStudyCmdByDevice(HomePresenter.this.context, dev_local2, HomePresenter.this.email);
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkRoomIndexChange() {
        for (int i = 0; i < this.list.size(); i++) {
            RoomInfo temp = this.list.get(i);
            temp.room_index = i + 1;
            int roomIndex = MyDbUtils.getRoomIndex(this.context, temp.local_id, this.email);
            if (temp.room_index != roomIndex) {
                temp.create_time = MyStrUtils.getTime();
                MyDbUtils.updateRoomIndex(this.context, temp.room_index, temp.local_id, this.email);
            }
        }
        UpdateEvent event = new UpdateEvent();
        event.roomList = new ArrayList();
        event.roomList.addAll(this.list);
        EventBus.getDefault().post(event);
    }

    private void deleteParseData(String dataClass, String objectId, final String localId) {
        if (objectId != null) {
            ParseQuery<ParseObject> query = ParseQuery.getQuery(dataClass);
            query.getInBackground(objectId, new GetCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.11
                @Override // com.parse.ParseCallback2
                public void done(ParseObject parseObject, ParseException e) {
                    if (e == null && parseObject != null) {
                        MyDbUtils.deleteSuccessState(HomePresenter.this.context, localId);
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
            query.findInBackground(new FindCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.12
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

    public void openBlueTooth() {
        BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (mBluetoothAdapter != null && !mBluetoothAdapter.isEnabled()) {
            mBluetoothAdapter.enable();
        }
    }

    public void closeBluetooth() {
        BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (mBluetoothAdapter != null && mBluetoothAdapter.isEnabled()) {
            mBluetoothAdapter.disable();
        }
    }

    private void startService() {
        Intent service = new Intent(this.context, (Class<?>) MainService.class);
        this.context.startService(service);
    }

    public void initService() {
        startService();
        Log.d("HomePresenter", "initService");
        this.context.doBindService(new Intent(this.context, (Class<?>) MainService.class));
        Log.d("HomePresenter", "doBindService");
        ConnectionNotificationCenter.defaultCenter().addObserver(this.context, this.mConnectionHandler);
        Log.d("HomePresenter", "defaultCenter");
    }

    public class IncomingHandler extends Handler {
        public IncomingHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
            connNotifyCenter.notify(msg.what, msg.arg1, msg.arg2, msg.obj, msg.getData());
            XLog.v("HomePresenter", "IncomingHandler :" + msg.what);
            switch (msg.what) {
                case 1000:
                    if (msg.arg1 == 0) {
                        Intent enableBtIntent = new Intent("android.bluetooth.adapter.action.REQUEST_ENABLE");
                        HomePresenter.this.context.startActivityForResult(enableBtIntent, 1);
                    }
                    break;
                case 1011:
                    XLog.e("HomePresenter", "CONN_NOTIFY_CONNECTION arg1:" + msg.arg1 + " " + ((String) msg.obj));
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
        Log.d("HomePresenter", "onActivityResult");
        if (requestCode == 1 && resultCode == 0) {
            Toast.makeText(this.context, R.string.bluetooth_not_enable, 1).show();
        } else {
            this.context.sendMessageToService(160, 0, 0, null, null);
        }
    }

    public void freeService() {
        ConnectionNotificationCenter.defaultCenter().removeObserver(this.context);
        this.context.doUnbindService();
        stopService();
        Log.d("HomePresenter", "freeService");
    }

    private void stopService() {
        Intent service = new Intent(this.context, (Class<?>) MainService.class);
        this.context.stopService(service);
    }

    public void closeConnection() {
        Intent intent = new Intent();
        intent.setAction(Constant.ACTION_CLOSE);
        this.context.sendBroadcast(intent);
        if (this.backgroundThread != null) {
            this.backgroundThread.getLooper().quit();
        }
    }

    public void uploadRoominfo(final RoomInfo info) {
        final ParseObject roomInfo = new ParseObject("RoomInfo");
        roomInfo.put("room_name", info.room_name);
        roomInfo.put("room_icon", info.room_icon);
        roomInfo.put("room_type", Integer.valueOf(info.room_type));
        roomInfo.put("create_time", info.create_time);
        roomInfo.put("local_id", info.local_id);
        roomInfo.put("room_index", Integer.valueOf(info.room_index));
        roomInfo.put("delete", false);
        roomInfo.put("user", PreferenceUtils.getEmailAddr(this.context));
        roomInfo.saveEventually(new SaveCallback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.15
            @Override // com.parse.ParseCallback1
            public void done(ParseException e) {
                if (e == null) {
                    info.unique_id = roomInfo.getObjectId();
                    KLog.d("roomInfo.getObjectId() = " + roomInfo.getObjectId());
                    MyDbUtils.updateRoomUnique(info.unique_id, info.local_id, HomePresenter.this.context, HomePresenter.this.email);
                }
            }
        });
    }

    public void uploadDeviceInfo(final DeviceListBean info, List<LearningBean> list) {
        KLog.d("info.local_id = " + info.local_id);
        final ParseObject deviceInfo = new ParseObject("DeviceInfo");
        deviceInfo.put("dev_name", info.dev_name);
        deviceInfo.put("type_id", Integer.valueOf(info.type_id));
        deviceInfo.put("dev_icon", info.dev_icon);
        deviceInfo.put("ir_type", Integer.valueOf(info.ir_type));
        deviceInfo.put("model_id", Integer.valueOf(info.model_id));
        deviceInfo.put("dev_mac", info.dev_mac);
        deviceInfo.put("brand", info.brand);
        deviceInfo.put("pin_code", info.pin_code);
        deviceInfo.put("create_time", info.create_time);
        deviceInfo.put("local_id", info.local_id);
        deviceInfo.put("room_local", info.room_local);
        deviceInfo.put("delete", false);
        deviceInfo.put("user", PreferenceUtils.getEmailAddr(this.context));
        deviceInfo.saveEventually(new SaveCallback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.16
            @Override // com.parse.ParseCallback1
            public void done(ParseException e) {
                if (e == null) {
                    String objectId = deviceInfo.getObjectId();
                    info.unique_id = objectId;
                    KLog.d("deviceInfo.getObjectId() = " + deviceInfo.getObjectId());
                    MyDbUtils.updateDeviceUnique(info.unique_id, info.local_id, HomePresenter.this.context, HomePresenter.this.email);
                }
            }
        });
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                LearningBean temp = list.get(i);
                uploadStudyCmdInfo(temp);
            }
        }
    }

    public void uploadDeviceInfo(final DeviceListBean info) {
        KLog.d("info.local_id = " + info.local_id);
        final ParseObject deviceInfo = new ParseObject("DeviceInfo");
        deviceInfo.put("dev_name", info.dev_name);
        deviceInfo.put("type_id", Integer.valueOf(info.type_id));
        deviceInfo.put("dev_icon", info.dev_icon);
        deviceInfo.put("ir_type", Integer.valueOf(info.ir_type));
        deviceInfo.put("model_id", Integer.valueOf(info.model_id));
        deviceInfo.put("dev_mac", info.dev_mac);
        deviceInfo.put("brand", info.brand);
        deviceInfo.put("pin_code", info.pin_code);
        deviceInfo.put("create_time", info.create_time);
        deviceInfo.put("local_id", info.local_id);
        deviceInfo.put("room_local", info.room_local);
        deviceInfo.put("delete", false);
        deviceInfo.put("user", PreferenceUtils.getEmailAddr(this.context));
        deviceInfo.saveEventually(new SaveCallback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.17
            @Override // com.parse.ParseCallback1
            public void done(ParseException e) {
                if (e == null) {
                    String objectId = deviceInfo.getObjectId();
                    info.unique_id = objectId;
                    KLog.d("deviceInfo.getObjectId() = " + deviceInfo.getObjectId());
                    MyDbUtils.updateDeviceUnique(info.unique_id, info.local_id, HomePresenter.this.context, HomePresenter.this.email);
                }
            }
        });
    }

    public void uploadStudyCmdInfo(final LearningBean info) {
        final ParseObject learnInfo = new ParseObject("StudyInfo");
        learnInfo.put("key_code", Integer.valueOf(info.key_code));
        learnInfo.put("study_cmd", info.study_cmd);
        learnInfo.put("key_name", info.key_name);
        learnInfo.put("create_time", info.create_time);
        learnInfo.put("delete", false);
        learnInfo.put("dev_local", info.dev_local);
        learnInfo.put("study_icon", info.study_icon);
        learnInfo.put("local_id", info.local_id);
        learnInfo.put("user", PreferenceUtils.getEmailAddr(this.context));
        learnInfo.saveEventually(new SaveCallback() { // from class: com.vandenheste.klikr.presenter.HomePresenter.18
            @Override // com.parse.ParseCallback1
            public void done(ParseException e) {
                if (e == null) {
                    info.unique_id = learnInfo.getObjectId();
                    MyDbUtils.updateStudykeyUnique(info.unique_id, info.local_id, HomePresenter.this.context, HomePresenter.this.email);
                }
            }
        });
    }

    public void updateStudyKey(final LearningBean bean) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("StudyInfo");
        query.getInBackground(bean.unique_id, new GetCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.19
            @Override // com.parse.ParseCallback2
            public void done(ParseObject gameScore, ParseException e) {
                if (e == null) {
                    gameScore.put("study_cmd", bean.study_cmd);
                    gameScore.put("create_time", bean.create_time);
                    gameScore.saveEventually();
                }
            }
        });
    }

    public void updateDevice(final DeviceListBean bean) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("DeviceInfo");
        query.getInBackground(bean.unique_id, new GetCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.20
            @Override // com.parse.ParseCallback2
            public void done(ParseObject gameScore, ParseException e) {
                if (e == null) {
                    gameScore.put("model_id", Integer.valueOf(bean.model_id));
                    gameScore.put("brand", bean.brand);
                    gameScore.put("create_time", bean.create_time);
                    gameScore.saveEventually();
                }
            }
        });
    }

    public void updateRoomIndex(final RoomInfo bean) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("RoomInfo");
        query.getInBackground(bean.unique_id, new GetCallback<ParseObject>() { // from class: com.vandenheste.klikr.presenter.HomePresenter.21
            @Override // com.parse.ParseCallback2
            public void done(ParseObject gameScore, ParseException e) {
                if (e == null) {
                    gameScore.put("room_index", Integer.valueOf(bean.room_index));
                    gameScore.saveEventually();
                }
            }
        });
    }
}
