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
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class CheckInfo {
    private CheckCallBack checkCallBack;
    private Context context;
    private List<DeviceListBean> devList;
    private String email;
    private List<LearningBean> learnList;
    private List<RoomInfo> roomList;
    private long start;

    public interface CheckCallBack {
        void handle();
    }

    public void setRoomList(List<RoomInfo> roomList) {
        this.roomList = roomList;
    }

    public void setDevList(List<DeviceListBean> devList) {
        this.devList = devList;
    }

    public void setLearnList(List<LearningBean> learnList) {
        this.learnList = learnList;
    }

    public CheckInfo(String email, Context context) {
        this.email = email;
        this.context = context;
    }

    public void start() {
        checkRoom();
    }

    public void setCheckCallBack(CheckCallBack checkCallBack) {
        this.checkCallBack = checkCallBack;
    }

    private void checkRoom() {
        this.start = System.currentTimeMillis();
        List<RoomInfo> localRoomList = MyDbUtils.getRoomInfoList(this.context, this.email);
        if (localRoomList != null && this.roomList != null) {
            checkOwnRoom(localRoomList);
            if (this.checkCallBack != null) {
                this.checkCallBack.handle();
            }
            checkDevice();
        }
    }

    private void checkOwnRoom(List<RoomInfo> localRoomList) {
        int i = 0;
        while (i < localRoomList.size()) {
            RoomInfo bean1 = localRoomList.get(i);
            int j = 0;
            while (true) {
                if (j < this.roomList.size()) {
                    RoomInfo bean2 = this.roomList.get(j);
                    if (!bean2.local_id.equals(bean1.local_id)) {
                        j++;
                    } else {
                        localRoomList.remove(i);
                        this.roomList.remove(j);
                        int i2 = j - 1;
                        i--;
                        break;
                    }
                }
            }
            i++;
        }
        for (int i3 = 0; i3 < localRoomList.size(); i3++) {
            RoomInfo info = localRoomList.get(i3);
            if (!TextUtils.isEmpty(info.unique_id) && info.is_uploaded == 1) {
                checkDelete(info);
            } else if (info.is_uploaded == 0) {
                uploadInfo(info);
            }
        }
    }

    private void checkDevice() {
        List<DeviceListBean> localDeviceList = MyDbUtils.getAllDeviceList(this.context, this.email);
        if (localDeviceList != null && this.devList != null) {
            for (int i = 0; i < localDeviceList.size(); i++) {
                DeviceListBean bean = localDeviceList.get(i);
                int roomLocalCount = MyDbUtils.getRoomInfoLocal(this.context, bean.room_local, this.email);
                if (roomLocalCount == 0) {
                    checkDelete(bean);
                }
            }
            int i2 = 0;
            while (i2 < localDeviceList.size()) {
                DeviceListBean bean1 = localDeviceList.get(i2);
                int j = 0;
                while (true) {
                    if (j < this.devList.size()) {
                        DeviceListBean bean2 = this.devList.get(j);
                        if (!bean2.local_id.equals(bean1.local_id)) {
                            j++;
                        } else {
                            localDeviceList.remove(i2);
                            this.devList.remove(j);
                            int i3 = j - 1;
                            i2--;
                            break;
                        }
                    }
                }
                i2++;
            }
            for (int i4 = 0; i4 < localDeviceList.size(); i4++) {
                DeviceListBean info = localDeviceList.get(i4);
                if (!TextUtils.isEmpty(info.unique_id) && info.is_uploaded == 1) {
                    checkDelete(info);
                } else if (info.is_uploaded == 0) {
                    uploadInfo(info);
                }
            }
            checkKey();
        }
    }

    private void checkKey() {
        List<LearningBean> localStudyList = MyDbUtils.getAllStudyList(this.context, this.email);
        if (localStudyList != null) {
            KLog.d("studyList = " + localStudyList.size());
            int i = 0;
            while (i < localStudyList.size()) {
                LearningBean bean1 = localStudyList.get(i);
                int j = 0;
                while (true) {
                    if (j < this.learnList.size()) {
                        LearningBean bean2 = this.learnList.get(j);
                        if (!bean2.local_id.equals(bean1.local_id)) {
                            j++;
                        } else {
                            localStudyList.remove(i);
                            this.learnList.remove(j);
                            int i2 = j - 1;
                            i--;
                            break;
                        }
                    }
                }
                i++;
            }
            KLog.d("resize = " + localStudyList.size());
            for (int i3 = 0; i3 < localStudyList.size(); i3++) {
                LearningBean info = localStudyList.get(i3);
                if (!TextUtils.isEmpty(info.unique_id) && info.is_uploaded == 1) {
                    checkDelete(info);
                } else if (info.is_uploaded == 0) {
                    uploadInfo(info);
                }
            }
            KLog.d("off = " + (System.currentTimeMillis() - this.start));
        }
    }

    private void checkDelete(RoomInfo info) {
        KLog.d("room - " + info.local_id);
        MyDbUtils.deleteRoomInfo(this.context, info.local_id, this.email);
        MyDbUtils.deleteDeviceAndCmdByRoom(this.context, info.local_id, this.email);
    }

    private void checkDelete(DeviceListBean info) {
        KLog.d("dev - " + info.local_id);
        MyDbUtils.deleteDeviceByLocal(this.context, info.local_id, this.email);
        MyDbUtils.deleteStudyCmdByDevice(this.context, info.local_id, this.email);
    }

    private void checkDelete(LearningBean bean) {
        KLog.d("learn - " + bean.local_id);
        MyDbUtils.deleteStudyCmdByLocal(this.context, bean.local_id, this.email);
    }

    private void uploadShareInfo(String email, String uniqueId) {
        ParseQuery<ParseObject> query = new ParseQuery<>("ShareRoom");
        query.whereEqualTo("unique_id", uniqueId);
        query.whereEqualTo("user", email);
        try {
            List<ParseObject> list = query.find();
            if (list != null && list.size() == 0) {
                ParseObject parseObject = new ParseObject("ShareRoom");
                parseObject.put("user", email);
                parseObject.put("unique_id", uniqueId);
                parseObject.saveEventually();
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void uploadInfo(RoomInfo roomInfo) {
        ParseObject object = new ParseObject("RoomInfo");
        object.put("room_name", roomInfo.room_name);
        object.put("room_icon", roomInfo.room_icon);
        object.put("room_type", Integer.valueOf(roomInfo.room_type));
        object.put("create_time", roomInfo.create_time);
        object.put("local_id", roomInfo.local_id);
        object.put("room_index", Integer.valueOf(roomInfo.room_index));
        object.put("delete", false);
        object.put("user", roomInfo.user);
        try {
            object.save();
            roomInfo.unique_id = object.getObjectId();
            MyDbUtils.updateRoomUnique(roomInfo.unique_id, roomInfo.local_id, this.context, this.email);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void uploadInfo(DeviceListBean info) {
        ParseObject object = new ParseObject("DeviceInfo");
        object.put("dev_name", info.dev_name);
        object.put("type_id", Integer.valueOf(info.type_id));
        object.put("dev_icon", info.dev_icon);
        object.put("ir_type", Integer.valueOf(info.ir_type));
        object.put("model_id", Integer.valueOf(info.model_id));
        object.put("room_local", info.room_local);
        object.put("dev_mac", info.dev_mac);
        object.put("brand", info.brand);
        object.put("pin_code", info.pin_code);
        object.put("create_time", info.create_time);
        object.put("local_id", info.local_id);
        object.put("delete", false);
        object.put("user", info.user);
        try {
            object.save();
            info.unique_id = object.getObjectId();
            MyDbUtils.updateDeviceUnique(info.unique_id, info.local_id, this.context, this.email);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void uploadInfo(LearningBean info) {
        ParseObject object = new ParseObject("StudyInfo");
        object.put("key_code", Integer.valueOf(info.key_code));
        object.put("study_cmd", info.study_cmd);
        object.put("key_name", info.key_name);
        object.put("study_icon", info.study_icon);
        object.put("create_time", info.create_time);
        object.put("delete", false);
        object.put("dev_local", info.dev_local);
        object.put("local_id", info.local_id);
        object.put("user", info.user);
        try {
            object.save();
            info.unique_id = object.getObjectId();
            MyDbUtils.updateStudykeyUnique(info.unique_id, info.local_id, this.context, this.email);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void checkShareRoom(RoomInfo info) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("RoomInfo");
        query.whereEqualTo("local_id", info.local_id);
        try {
            List<ParseObject> list = query.find();
            if (list != null) {
                if (list.size() == 0) {
                    if (info.is_uploaded == 1) {
                        uploadShareInfo(this.email, info.unique_id);
                    }
                } else if (list.size() == 1) {
                    ParseObject object = list.get(0);
                    boolean delete = object.getBoolean("delete");
                    if (delete) {
                        deleteShareRoom(object);
                    } else if (info.is_uploaded == 0) {
                        info.unique_id = object.getObjectId();
                        MyDbUtils.updateRoomUnique(info.unique_id, info.local_id, this.context, this.email);
                    }
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void deleteShareRoom(ParseObject object) {
        ParseQuery<ParseObject> query = new ParseQuery<>("ShareRoom");
        query.whereEqualTo("unique_id", object.getObjectId());
        query.whereEqualTo("user", this.email);
        try {
            List<ParseObject> list = query.find();
            if (list != null && list.size() > 0) {
                for (int i = 0; i < list.size(); i++) {
                    ParseObject parseObject = list.get(i);
                    parseObject.deleteInBackground();
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
