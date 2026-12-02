package com.vandenheste.klikr.utils.parsetask;

import android.content.Context;
import android.text.TextUtils;
import com.etek.bluetoothlib.util.KLog;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.utils.MyStrUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class GetInfoTask {
    public static final int LOAD_SHARE = 11;
    public static final int LOAD_USER = 10;
    private CallBack callBack;
    private boolean cancel;
    private CheckInfo checkInfo;
    private Context context;
    private ParseDataSource dataSource;
    private String email;
    private boolean isShareStart;
    private int retryCounts;
    private boolean send;
    private long startTime;
    private List<LearningBean> tempLearnList = new ArrayList();
    private List<RoomInfo> roomList = new ArrayList();
    private List<DeviceListBean> devList = new ArrayList();
    private List<LearningBean> learnList = new ArrayList();
    private List<ParseObject> roomObject = new ArrayList();
    private List<ParseObject> devObject = new ArrayList();
    private List<ParseObject> learnObject = new ArrayList();
    private int skip = 0;

    public interface CallBack {
        void refresh(int i);
    }

    public boolean isSend() {
        return this.send;
    }

    public void setSend(boolean send) {
        this.send = send;
    }

    public void setCancel(boolean cancel) {
        this.cancel = cancel;
    }

    public GetInfoTask(Context context, String email) {
        this.context = context;
        this.email = email;
        this.checkInfo = new CheckInfo(email, context);
        this.tempLearnList.clear();
    }

    public void setCallBack(CallBack callBack) {
        this.callBack = callBack;
    }

    private void init() {
        if (!this.cancel) {
            this.roomList.clear();
            this.devList.clear();
            this.learnList.clear();
            this.roomObject.clear();
            this.devObject.clear();
            this.learnObject.clear();
            this.retryCounts = 0;
            this.dataSource = new ParseDataSource();
            if (this.cancel) {
            }
        }
    }

    public void start() {
        setSend(true);
        init();
        this.startTime = System.currentTimeMillis();
        KLog.d("GetInfoTask");
        this.retryCounts = 0;
        getRoom();
    }

    private void getRoom() {
        if (!this.cancel) {
            ParseQuery<ParseObject> room = ParseQuery.getQuery("RoomInfo");
            room.setLimit(1000);
            room.whereEqualTo("user", this.email);
            room.whereEqualTo("delete", false);
            try {
                List<ParseObject> list = room.find();
                if (list == null) {
                    this.retryCounts++;
                    if (this.retryCounts < 2) {
                        getRoom();
                        return;
                    }
                    return;
                }
                this.roomObject.addAll(list);
                List<RoomInfo> roomList = new ArrayList<>();
                for (int i = 0; i < list.size(); i++) {
                    if (!this.cancel) {
                        ParseObject object = list.get(i);
                        RoomInfo roomInfo = new RoomInfo();
                        roomInfo.room_name = object.getString("room_name");
                        roomInfo.room_icon = object.getString("room_icon");
                        roomInfo.room_type = object.getInt("room_type");
                        roomInfo.room_index = object.getInt("room_index");
                        roomInfo.create_time = object.getString("create_time");
                        roomInfo.user = object.getString("user");
                        roomInfo.local_id = object.getString("local_id");
                        roomInfo.unique_id = object.getObjectId();
                        roomInfo.is_uploaded = 1;
                        roomList.add(roomInfo);
                    } else {
                        return;
                    }
                }
                this.retryCounts = 0;
                if (!this.cancel) {
                    getDeviceInfo(roomList);
                }
            } catch (ParseException e) {
                e.printStackTrace();
                this.retryCounts++;
                if (this.retryCounts < 2) {
                    getRoom();
                }
            }
        }
    }

    private void getDeviceInfo(List<RoomInfo> roomList) {
        if (!this.cancel) {
            KLog.d("roomList = " + roomList.size());
            ParseQuery<ParseObject> device = ParseQuery.getQuery("DeviceInfo");
            device.setLimit(1000);
            device.whereEqualTo("user", this.email);
            device.whereEqualTo("delete", false);
            try {
                List<ParseObject> list = device.find();
                if (list == null) {
                    this.retryCounts++;
                    if (this.retryCounts < 2) {
                        getDeviceInfo(roomList);
                        return;
                    }
                    return;
                }
                this.devObject.addAll(list);
                List<DeviceListBean> devList = new ArrayList<>();
                for (int i = 0; i < list.size(); i++) {
                    if (!this.cancel) {
                        ParseObject object = list.get(i);
                        DeviceListBean info = new DeviceListBean();
                        info.dev_name = object.getString("dev_name");
                        info.type_id = object.getInt("type_id");
                        info.create_time = object.getString("create_time");
                        info.dev_icon = object.getString("dev_icon");
                        info.ir_type = object.getInt("ir_type");
                        info.model_id = object.getInt("model_id");
                        info.dev_mac = object.getString("dev_mac");
                        info.brand = object.getString("brand");
                        info.pin_code = object.getString("pin_code");
                        info.user = object.getString("user");
                        info.room_local = object.getString("room_local");
                        info.local_id = object.getString("local_id");
                        info.unique_id = object.getObjectId();
                        info.is_uploaded = 1;
                        devList.add(info);
                    } else {
                        return;
                    }
                }
                this.retryCounts = 0;
                if (!this.cancel) {
                    getStudyCmd(roomList, devList);
                }
            } catch (ParseException e) {
                e.printStackTrace();
                this.retryCounts++;
                if (this.retryCounts < 2) {
                    getDeviceInfo(roomList);
                }
            }
        }
    }

    private void getStudyCmd(List<RoomInfo> roomList, List<DeviceListBean> devList) {
        if (!this.cancel) {
            KLog.d("devList = " + devList.size());
            ParseQuery<ParseObject> study = ParseQuery.getQuery("StudyInfo");
            study.setSkip(this.skip);
            study.setLimit(1000);
            study.whereEqualTo("user", this.email);
            study.whereEqualTo("delete", false);
            try {
                List<ParseObject> list = study.find();
                if (list == null) {
                    this.retryCounts++;
                    if (this.retryCounts < 2) {
                        getStudyCmd(roomList, devList);
                        return;
                    }
                    return;
                }
                this.learnObject.addAll(list);
                for (int i = 0; i < list.size(); i++) {
                    if (!this.cancel) {
                        ParseObject object = list.get(i);
                        LearningBean info = new LearningBean();
                        info.key_code = object.getInt("key_code");
                        info.study_cmd = object.getString("study_cmd");
                        info.key_name = object.getString("key_name");
                        info.create_time = object.getString("create_time");
                        info.study_icon = object.getString("study_icon");
                        info.dev_local = object.getString("dev_local");
                        info.user = object.getString("user");
                        info.local_id = object.getString("local_id");
                        info.unique_id = object.getObjectId();
                        info.is_uploaded = 1;
                        this.tempLearnList.add(info);
                    } else {
                        return;
                    }
                }
                long off = System.currentTimeMillis() - this.startTime;
                KLog.d("off = " + off);
                this.startTime = System.currentTimeMillis();
                Collections.sort(roomList);
                Collections.sort(devList);
                for (int i2 = 0; i2 < this.tempLearnList.size(); i2++) {
                    LearningBean bean = this.tempLearnList.get(i2);
                    bean.study_icon = MyDbUtils.getStudyIcon(this.context, bean.key_code);
                }
                if (!this.cancel) {
                    KLog.d("list.size() = " + list.size());
                    if (list.size() == 1000) {
                        this.skip += 1000;
                        getStudyCmd(roomList, devList);
                    } else {
                        reformData(roomList, devList, this.tempLearnList);
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
                this.retryCounts++;
                if (this.retryCounts < 2) {
                    getStudyCmd(roomList, devList);
                }
            }
        }
    }

    private void updateInfo(RoomInfo roomInfo, ParseObject object) {
        if (!this.cancel) {
            object.put("room_name", roomInfo.room_name);
            object.put("room_icon", roomInfo.room_icon);
            object.put("room_type", Integer.valueOf(roomInfo.room_type));
            object.put("create_time", roomInfo.create_time);
            if (!TextUtils.isEmpty(roomInfo.local_id)) {
                object.put("local_id", roomInfo.local_id);
            }
            object.put("delete", false);
            object.put("user", roomInfo.user);
            object.put("room_index", Integer.valueOf(roomInfo.room_index));
        }
    }

    private void updateInfo(DeviceListBean info, ParseObject object) {
        if (!this.cancel) {
            object.put("dev_name", info.dev_name);
            object.put("type_id", Integer.valueOf(info.type_id));
            object.put("dev_icon", info.dev_icon);
            object.put("ir_type", Integer.valueOf(info.ir_type));
            object.put("model_id", Integer.valueOf(info.model_id));
            if (!TextUtils.isEmpty(info.room_local)) {
                object.put("room_local", info.room_local);
            }
            object.put("dev_mac", info.dev_mac);
            object.put("brand", info.brand);
            object.put("pin_code", info.pin_code);
            object.put("create_time", info.create_time);
            if (!TextUtils.isEmpty(info.local_id)) {
                object.put("local_id", info.local_id);
            }
            object.put("delete", false);
            object.put("user", info.user);
        }
    }

    private void updateInfo(LearningBean info, ParseObject object) {
        if (!this.cancel) {
            object.put("key_code", Integer.valueOf(info.key_code));
            object.put("study_cmd", info.study_cmd);
            object.put("study_icon", info.study_icon);
            object.put("key_name", info.key_name);
            object.put("create_time", info.create_time);
            object.put("delete", false);
            if (!TextUtils.isEmpty(info.dev_local)) {
                object.put("dev_local", info.dev_local);
            }
            if (!TextUtils.isEmpty(info.local_id)) {
                object.put("local_id", info.local_id);
            }
            object.put("user", info.user);
        }
    }

    private void insertData() {
        if (this.dataSource.roomList != null && this.dataSource.devList != null && this.dataSource.learnList != null) {
            reformData(this.dataSource.roomList, this.dataSource.devList, this.learnList);
        }
    }

    private void reformData(List<RoomInfo> roomList, List<DeviceListBean> devList, List<LearningBean> learnList) {
        if (!this.cancel) {
            this.checkInfo.setRoomList(roomList);
            this.checkInfo.setDevList(devList);
            this.checkInfo.setLearnList(learnList);
            KLog.d("learnList = " + learnList.size());
            for (int i = 0; i < roomList.size(); i++) {
                if (!this.cancel) {
                    RoomInfo roomInfo = roomList.get(i);
                    int deleteCount = MyDbUtils.getDeleteExist(this.context, roomInfo.local_id);
                    if (deleteCount > 0) {
                        deleteParseData("RoomInfo", roomInfo.unique_id, roomInfo.local_id);
                    } else {
                        int uniqueCount = MyDbUtils.getRoomInfoUnique(this.context, roomInfo.unique_id, this.email);
                        int localCount = MyDbUtils.getRoomInfoLocal(this.context, roomInfo.local_id, this.email);
                        if (uniqueCount == 0 && localCount == 0) {
                            MyDbUtils.insertRoomInfo(roomInfo, this.context);
                        } else if (uniqueCount == 0 && localCount == 1) {
                            MyDbUtils.updateRoomUniqueByLocal(this.context, roomInfo.unique_id, roomInfo.local_id, this.email);
                        }
                    }
                } else {
                    return;
                }
            }
            reformDevInfo(devList, learnList);
        }
    }

    private void reformDevInfo(List<DeviceListBean> devList, List<LearningBean> learnList) {
        if (!this.cancel) {
            for (int i = 0; i < devList.size(); i++) {
                DeviceListBean info = devList.get(i);
                int deleteCount = MyDbUtils.getDeleteExist(this.context, info.local_id);
                int roomLocalCount = MyDbUtils.getRoomInfoLocal(this.context, info.room_local, this.email);
                if (deleteCount > 0) {
                    deleteParseData("DeviceInfo", info.unique_id, info.local_id);
                } else if (roomLocalCount != 0) {
                    int uniqueCount = MyDbUtils.getDeviceUniqueCount(this.context, info.unique_id, this.email);
                    int localCount = MyDbUtils.getDeviceLocal(this.context, info.local_id, this.email);
                    if (localCount == 1) {
                        updateLocal(info);
                    }
                    if (uniqueCount == 0 && localCount == 0) {
                        MyDbUtils.insertDeviceList(info, this.context);
                    } else if (uniqueCount == 0 && localCount == 1) {
                        MyDbUtils.updateDeviceUniqueByLocal(this.context, info.unique_id, info.local_id, this.email);
                    }
                }
            }
            reformLearnInfo(learnList);
        }
    }

    private void reformLearnInfo(List<LearningBean> learnList) {
        if (!this.cancel) {
            for (int i = 0; i < learnList.size(); i++) {
                LearningBean info = learnList.get(i);
                int deleteCount = MyDbUtils.getDeleteExist(this.context, info.local_id);
                int deviceLocalCount = MyDbUtils.getDeviceLocal(this.context, info.dev_local, this.email);
                if (deleteCount > 0) {
                    deleteParseData("StudyInfo", info.unique_id, info.local_id);
                } else if (deviceLocalCount != 0) {
                    int uniqueCount = MyDbUtils.getStudyInfoUniqueCount(this.context, info.unique_id, this.email);
                    int localCount = MyDbUtils.getStudyInfoLocal(this.context, info.local_id, this.email);
                    if (localCount == 1) {
                        updateLocal(info);
                    }
                    if (uniqueCount == 0 && localCount == 0) {
                        MyDbUtils.insertStudyKey(info, this.context);
                    } else if (uniqueCount == 0 && localCount == 1) {
                        MyDbUtils.updateStudyUniqueByLocal(this.context, info.unique_id, info.local_id, this.email);
                    }
                }
            }
            updateAll();
            long off = System.currentTimeMillis() - this.startTime;
            this.checkInfo.start();
            KLog.d("off2 = " + off);
        }
    }

    private void deleteParseData(String dataClass, String objectId, String localId) {
        if (!this.cancel && objectId != null) {
            ParseQuery<ParseObject> query = ParseQuery.getQuery(dataClass);
            try {
                ParseObject parseObject = query.get(objectId);
                if (parseObject != null) {
                    MyDbUtils.deleteSuccessState(this.context, localId);
                    parseObject.put("delete", true);
                    parseObject.saveEventually();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void updateAll() {
        if (!this.cancel) {
            List<ParseObject> allObject = new ArrayList<>();
            int i = 0;
            while (i < this.roomObject.size()) {
                ParseObject object = this.roomObject.get(i);
                String local_id = object.getString("local_id");
                if (!TextUtils.isEmpty(local_id)) {
                    int j = 0;
                    while (j < this.roomList.size()) {
                        RoomInfo bean = this.roomList.get(j);
                        if (!TextUtils.isEmpty(bean.local_id) && local_id.equals(bean.local_id)) {
                            updateInfo(bean, object);
                            this.roomObject.remove(i);
                            this.roomList.remove(j);
                            allObject.add(object);
                            i--;
                            j--;
                        }
                        j++;
                    }
                }
                i++;
            }
            int i2 = 0;
            while (i2 < this.roomObject.size()) {
                ParseObject object2 = this.roomObject.get(i2);
                String local_id2 = object2.getString("local_id");
                if (!TextUtils.isEmpty(local_id2)) {
                    int j2 = 0;
                    while (true) {
                        if (j2 < this.roomList.size()) {
                            RoomInfo bean2 = this.roomList.get(j2);
                            if (TextUtils.isEmpty(bean2.local_id) || !local_id2.equals(bean2.local_id)) {
                                j2++;
                            } else {
                                updateInfo(bean2, object2);
                                this.roomObject.remove(i2);
                                this.roomList.remove(j2);
                                allObject.add(object2);
                                i2--;
                                int i3 = j2 - 1;
                                break;
                            }
                        }
                    }
                }
                i2++;
            }
            int i4 = 0;
            while (i4 < this.devObject.size()) {
                ParseObject object3 = this.devObject.get(i4);
                String local_id3 = object3.getString("local_id");
                if (!TextUtils.isEmpty(local_id3)) {
                    int j3 = 0;
                    while (true) {
                        if (j3 < this.devList.size()) {
                            DeviceListBean bean3 = this.devList.get(j3);
                            if (TextUtils.isEmpty(bean3.local_id) || !local_id3.equals(bean3.local_id)) {
                                j3++;
                            } else {
                                updateInfo(bean3, object3);
                                this.devObject.remove(i4);
                                this.devList.remove(j3);
                                allObject.add(object3);
                                i4--;
                                int i5 = j3 - 1;
                                break;
                            }
                        }
                    }
                }
                i4++;
            }
            int i6 = 0;
            while (i6 < this.learnObject.size()) {
                ParseObject object4 = this.learnObject.get(i6);
                String local_id4 = object4.getString("local_id");
                if (!TextUtils.isEmpty(local_id4)) {
                    int j4 = 0;
                    while (true) {
                        if (j4 < this.learnList.size()) {
                            LearningBean bean4 = this.learnList.get(j4);
                            if (TextUtils.isEmpty(bean4.local_id) || !local_id4.equals(bean4.local_id)) {
                                j4++;
                            } else {
                                updateInfo(bean4, object4);
                                this.learnObject.remove(i6);
                                this.learnList.remove(j4);
                                allObject.add(object4);
                                i6--;
                                int i7 = j4 - 1;
                                break;
                            }
                        }
                    }
                }
                i6++;
            }
            KLog.d("allObject = " + allObject.size());
            try {
                ParseObject.saveAll(allObject);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    private void updateLocal(LearningBean bean) {
        LearningBean temp;
        if (!this.cancel && (temp = MyDbUtils.getKeyByLocal(this.context, bean.local_id, this.email)) != null) {
            int state = MyStrUtils.compareTime(temp.create_time, bean.create_time);
            if (state == 1) {
                MyDbUtils.updateStudyKey(this.context, bean, this.email);
                return;
            }
            if (state == 2) {
                ParseQuery<ParseObject> query = ParseQuery.getQuery("StudyInfo");
                try {
                    ParseObject parseObject = query.get(bean.unique_id);
                    if (parseObject != null) {
                        parseObject.put("study_cmd", temp.study_cmd);
                        parseObject.put("create_time", temp.create_time);
                        parseObject.save();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void updateLocal(DeviceListBean bean) {
        DeviceListBean temp;
        if (!this.cancel && (temp = MyDbUtils.getDeviceByLocal(this.context, bean.local_id, this.email)) != null) {
            int state = MyStrUtils.compareTime(temp.create_time, bean.create_time);
            if (state == 1) {
                MyDbUtils.updateDevice(this.context, bean, this.email);
                return;
            }
            if (state == 2) {
                ParseQuery<ParseObject> query = ParseQuery.getQuery("DeviceInfo");
                try {
                    ParseObject parseObject = query.get(bean.unique_id);
                    if (parseObject != null) {
                        parseObject.put("model_id", Integer.valueOf(temp.model_id));
                        parseObject.put("brand", temp.brand);
                        parseObject.put("create_time", temp.create_time);
                        parseObject.save();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
