package com.vandenheste.klikr.voice;

import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;
import com.etek.bluetoothlib.util.KLog;
import com.vandenheste.klikr.AirConUtil;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.AirConState;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.RefreshAirCond;
import com.vandenheste.klikr.event.RefreshAirUi;
import com.vandenheste.klikr.utils.PreferenceUtils;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class VoiceControlManger {
    public static final int ACTION_MISSING_STATE = 1;
    public static final int COMMAND_FAIL = 8;
    public static final int COMMAND_SENT = 7;
    public static final int DEVICE_MISSING_STATE = 2;
    public static final int DEVICE_TARGET_FLAG = 242;
    public static final int NEED_DEVICE = 2;
    public static final int NEED_ROOM_LOCATION = 3;
    public static final int NORMAL_STATE = 0;
    public static final int NO_FOUND = -1;
    public static final int NO_FUNCTION = 6;
    public static final int NO_TARGET_FLAG = 241;
    public static final int RESTART = 5;
    public static final int ROOM_MISSING_STATE = 3;
    private AirConState airState;
    private VoiceConstant constr;
    public Context ctx;
    public int devId;
    private DeviceListBean deviceBean;
    private String email;
    private String language;
    private String lastAction;
    private String lastCmd;
    private int lastDeviceType;
    private int lastKeyId;
    private int lastRoomType;
    private String lastSentence;
    private VoiceControlCallBack mVoiceControlCallBack;
    private String packageName;
    private Resources resources;
    private int targetFlag = NO_TARGET_FLAG;
    private int state = 0;

    public interface VoiceControlCallBack {
        void msgCallBack(String str, int i);

        void otherCallBack(int i);

        void sendCmd(String str, String str2);
    }

    public VoiceControlManger(Context context) {
        this.ctx = context;
        this.resources = context.getResources();
        this.packageName = context.getPackageName();
        this.email = PreferenceUtils.getEmailAddr(context);
        this.constr = new VoiceConstant(context.getApplicationContext());
        Locale locale = context.getResources().getConfiguration().locale;
        this.language = locale.getLanguage();
        KLog.d("language = " + this.language);
    }

    public void setVoiceControlCallBack(VoiceControlCallBack mVoiceControlCallBack) {
        this.mVoiceControlCallBack = mVoiceControlCallBack;
    }

    public void setTargetFlag(int targetFlag) {
        this.targetFlag = targetFlag;
    }

    public void setState(int state) {
        this.state = state;
    }

    public void setDevId(int devId) {
        this.devId = devId;
    }

    private void sendCmd(String cmd, String mac) {
        if (this.mVoiceControlCallBack != null) {
            this.mVoiceControlCallBack.sendCmd(cmd, mac);
        }
    }

    public void receiveCmdResult(int result) {
        KLog.d("result = " + result);
        if (this.lastDeviceType == 2) {
            KLog.d("RefreshAirCond");
            EventBus.getDefault().post(new RefreshAirCond());
        }
        this.state = 0;
        if (result == 7) {
            KLog.d("call");
            callBack(7);
        } else {
            KLog.d("call");
            callBack(8);
        }
    }

    private void callBack(int state, String replace) {
        changeState(state);
        if (this.mVoiceControlCallBack != null) {
            this.mVoiceControlCallBack.msgCallBack(addResultMsg(state, replace), state);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void callBack(int state) {
        changeState(state);
        if (this.mVoiceControlCallBack != null) {
            this.mVoiceControlCallBack.msgCallBack(addResultMsg(state, ""), state);
        }
    }

    private void changeState(int state) {
        switch (state) {
            case 2:
                this.state = 2;
                break;
            case 3:
                this.state = 3;
                break;
            case 5:
                this.state = 0;
                break;
            case 6:
                this.state = 0;
                break;
            case 7:
                this.state = 0;
                break;
            case 8:
                this.state = 0;
                break;
        }
    }

    private void reset() {
        Timer timer = new Timer();
        TimerTask task = new TimerTask() { // from class: com.vandenheste.klikr.voice.VoiceControlManger.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (VoiceControlManger.this.state != 0) {
                    KLog.d("call");
                    VoiceControlManger.this.callBack(5);
                }
            }
        };
        timer.schedule(task, 5000L);
    }

    public void analyzeSentence(String sentence) {
        if (TextUtils.isEmpty(sentence)) {
            KLog.d("call");
            callBack(4);
            return;
        }
        String sentence2 = sentence.toLowerCase();
        if (this.targetFlag == 241) {
            if (this.state == 0) {
                targetSearch(sentence2);
                return;
            } else if (this.state == 2) {
                targetDevice(sentence2);
                return;
            } else {
                if (this.state == 3) {
                    targetRoom(sentence2);
                    return;
                }
                return;
            }
        }
        if (this.targetFlag == 242 && this.deviceBean != null) {
            targetAction(sentence2);
        }
    }

    public void setDeviceInfo(DeviceListBean deviceBean) {
        this.deviceBean = deviceBean;
    }

    private void targetDevice(String sentence) {
        KLog.d("targetDevice");
        int deviceType = searchDevice(sentence);
        if (deviceType == -1) {
            KLog.d("call");
            callBack(5);
            return;
        }
        KLog.d("deviceType = " + deviceType);
        int deviceCount = MyDbUtils.getDeviceCountByType(this.ctx, deviceType, this.email);
        KLog.d("deviceCount = " + deviceCount);
        if (deviceCount == 0) {
            KLog.d("call");
            callBack(5);
            return;
        }
        if (deviceCount == 1) {
            DeviceListBean bean = MyDbUtils.getDeviceIdType(this.ctx, deviceType, this.email);
            if (bean == null) {
                KLog.d("call");
                callBack(5);
                return;
            }
            int keyCount = MyDbUtils.getDeviceKeyByType(this.ctx, bean.local_id, this.lastKeyId, this.email);
            KLog.d("keyCount = " + keyCount);
            if (keyCount == 1) {
                this.lastDeviceType = deviceType;
                KLog.d("connectToSend");
                connectToSend(this.lastKeyId, bean, sentence);
                changeState(5);
                return;
            }
            KLog.d("call");
            callBack(6);
            return;
        }
        if (deviceCount > 1) {
            List<RoomInfo> roomList = searchRoom(sentence);
            if (roomList == null || roomList.size() != 1) {
                this.lastDeviceType = deviceType;
                String strId = MyDbUtils.getTypeNameById(this.ctx, deviceType);
                String typeName = this.ctx.getString(this.resources.getIdentifier(strId, "string", this.packageName));
                KLog.d("strId = " + strId);
                KLog.d("typeName = " + typeName);
                KLog.d("call");
                callBack(3, typeName);
                return;
            }
            if (roomList.size() == 1) {
                this.lastDeviceType = deviceType;
                targetRoom(sentence, roomList);
            }
        }
    }

    private void targetRoom(String sentence) {
        List<RoomInfo> roomList = searchRoom(sentence);
        if (roomList == null) {
            KLog.d("call");
            callBack(5);
            return;
        }
        KLog.d("roomList.size() = " + roomList.size());
        if (roomList.size() != 1) {
            KLog.d("call");
            callBack(5);
        } else if (this.lastDeviceType != 2) {
            connectToSend(this.lastKeyId, this.lastDeviceType, roomList.get(0).local_id, sentence);
            changeState(5);
        } else {
            KLog.d("airCon");
            searchAirDevice(roomList.get(0).local_id, this.lastKeyId, this.lastSentence);
        }
    }

    private void targetRoom(String sentence, List<RoomInfo> roomList) {
        KLog.d("roomList.size() = " + roomList.size());
        if (roomList.size() != 1) {
            KLog.d("call");
            callBack(5);
            return;
        }
        if (this.lastDeviceType != 2) {
            connectToSend(this.lastKeyId, this.lastDeviceType, roomList.get(0).local_id, sentence);
        } else {
            KLog.d("airCon");
            searchAirDevice(roomList.get(0).local_id, this.lastKeyId, sentence);
        }
        changeState(5);
    }

    private void connectToSend(int keyId, DeviceListBean bean, String sentence) {
        String keyCmd = MyDbUtils.getStudyKeyCmd(this.ctx, keyId, bean.local_id, this.email);
        KLog.d("keyCmd = " + keyCmd);
        KLog.d("bean.local_id = " + bean.local_id);
        KLog.d("bean.dev_mac = " + bean.dev_mac);
        if (keyId != 1) {
            reformatCmd(0, keyCmd, bean.dev_mac);
        } else if (sentence.contains("on ") || sentence.contains(" on")) {
            reformatCmd(0, keyCmd, bean.dev_mac);
        } else {
            reformatCmd(1, keyCmd, bean.dev_mac);
        }
    }

    private void connectToSend(int keyId, int deviceType, String sentence) {
        DeviceListBean bean = MyDbUtils.getDeviceIdType(this.ctx, deviceType, this.email);
        if (bean == null) {
            KLog.d("call");
            callBack(5);
        } else {
            searchCmd(keyId, bean, sentence);
        }
    }

    private void connectToSend(int keyId, int deviceType, String room_local, String sentence) {
        DeviceListBean bean = MyDbUtils.getDeviceByRoomAndType(this.ctx, deviceType, room_local, this.email);
        if (bean == null) {
            KLog.d("call");
            callBack(5);
        } else {
            searchCmd(keyId, bean, sentence);
        }
    }

    private void searchCmd(int keyId, DeviceListBean bean, String sentence) {
        this.lastDeviceType = bean.type_id;
        String keyCmd = MyDbUtils.getStudyKeyCmd(this.ctx, keyId, bean.local_id, this.email);
        KLog.d("keyCmd = " + keyCmd);
        KLog.d("bean.local_id = " + bean.local_id);
        KLog.d("bean.dev_mac = " + bean.dev_mac);
        if (keyId != 1) {
            reformatCmd(0, keyCmd, bean.dev_mac);
        } else if (sentence.contains("on ") || sentence.contains(" on")) {
            reformatCmd(0, keyCmd, bean.dev_mac);
        } else {
            reformatCmd(1, keyCmd, bean.dev_mac);
        }
    }

    private void reformatCmd(int pos, String cmd, String macAddr) {
        if (TextUtils.isEmpty(cmd)) {
            KLog.d("call");
            callBack(6);
            return;
        }
        if (cmd.contains(">irda")) {
            String[] split = cmd.split(";");
            if (split.length == 1) {
                String cmd2 = cmd.replace(";", "");
                KLog.d("lastCmd = " + this.lastCmd);
                if (!TextUtils.isEmpty(this.lastCmd) && this.lastCmd.equals(cmd2)) {
                    sendCmd(this.lastCmd, macAddr);
                    return;
                }
                KLog.d("power = " + cmd2);
                this.lastCmd = cmd2;
                if (cmd2.contains("\r\n")) {
                    KLog.d("rrrrnnnn");
                }
                sendCmd(cmd2, macAddr);
                return;
            }
            if (split.length == 2) {
                split[pos] = split[pos].replace(";", "");
                if (!TextUtils.isEmpty(this.lastCmd) && this.lastCmd.equals(split[pos])) {
                    sendCmd(this.lastCmd, macAddr);
                    return;
                }
                KLog.d("split[pos] = " + split[pos]);
                this.lastCmd = split[pos];
                if (split[pos].contains("\r\n")) {
                    KLog.d("rrrrnnnn");
                }
                sendCmd(split[pos], macAddr);
            }
        }
    }

    private void targetAction(String sentence) {
        if (this.deviceBean.type_id == 2) {
            int airActionKey = findAirConAction(sentence);
            KLog.d("airActionKey = " + airActionKey);
            if (airActionKey == -1) {
                KLog.d("airActionKey = " + airActionKey);
                KLog.d("call");
                callBack(6);
                return;
            }
            searchAirConCmd(this.deviceBean, airActionKey, sentence);
            return;
        }
        int actionKey = getActionKey(sentence);
        if (actionKey == -1) {
            KLog.d("actionKey = " + actionKey);
            KLog.d("call");
            callBack(6);
        } else {
            KLog.d("connectToSend");
            connectToSend(actionKey, this.deviceBean.type_id, sentence);
            changeState(5);
        }
    }

    private void targetSearch(String sentence) {
        int deviceType = findDeviceTypeByAction(sentence) ? 2 : searchDevice(sentence);
        int deviceCount = MyDbUtils.getDeviceCountByType(this.ctx, deviceType, this.email);
        KLog.d("deviceType = " + deviceType);
        KLog.d("deviceCount = " + deviceCount);
        if (deviceType != 2) {
            int actionKey = getActionKey(sentence);
            KLog.d("actionKey = " + actionKey);
            if ((deviceCount == 0 && actionKey == -1) || (deviceType == -1 && actionKey == -1)) {
                KLog.d("call");
                callBack(5);
                return;
            }
            if (deviceCount == 0) {
                KLog.d("actionKey = " + actionKey);
                KLog.d("call");
                callBack(2);
                this.lastKeyId = actionKey;
                return;
            }
            if (deviceCount == 1) {
                KLog.d("actionKey = " + actionKey);
                if (actionKey == -1) {
                    KLog.d("actionKey = " + actionKey);
                    KLog.d("call");
                    callBack(6);
                    return;
                } else {
                    KLog.d("connectToSend");
                    connectToSend(actionKey, deviceType, sentence);
                    changeState(5);
                    return;
                }
            }
            if (deviceCount > 1) {
                if (actionKey == -1) {
                    KLog.d("actionKey = " + actionKey);
                    KLog.d("call");
                    callBack(6);
                    return;
                }
                List<RoomInfo> roomList = searchRoom(sentence);
                if (roomList == null || roomList.size() != 1) {
                    this.lastKeyId = actionKey;
                    this.lastDeviceType = deviceType;
                    String strId = MyDbUtils.getTypeNameById(this.ctx, deviceType);
                    String typeName = this.ctx.getString(this.resources.getIdentifier(strId, "string", this.packageName));
                    KLog.d("strId = " + strId);
                    KLog.d("typeName = " + typeName);
                    KLog.d("call");
                    callBack(3, typeName);
                    return;
                }
                if (roomList.size() == 1) {
                    this.lastKeyId = actionKey;
                    this.lastDeviceType = deviceType;
                    targetRoom(sentence, roomList);
                    return;
                }
                return;
            }
            return;
        }
        KLog.d("air cond");
        int airActionKey = findAirConAction(sentence);
        KLog.d("airActionKey = " + airActionKey);
        KLog.d("deviceCount = " + deviceCount);
        if (airActionKey == -1) {
            KLog.d("airActionKey = " + airActionKey);
            KLog.d("call");
            callBack(6);
            return;
        }
        if (deviceCount == 1) {
            KLog.d("airActionKey = " + airActionKey);
            searchAirDevice(airActionKey, sentence);
            return;
        }
        if (deviceCount > 1) {
            List<RoomInfo> roomList2 = searchRoom(sentence);
            if (roomList2 == null || roomList2.size() != 1) {
                this.lastKeyId = airActionKey;
                this.lastDeviceType = deviceType;
                String strId2 = MyDbUtils.getTypeNameById(this.ctx, deviceType);
                String typeName2 = this.ctx.getString(this.resources.getIdentifier(strId2, "string", this.packageName));
                KLog.d("strId = " + strId2);
                KLog.d("typeName = " + typeName2);
                KLog.d("call");
                this.lastSentence = sentence;
                KLog.d("lastSentence = " + this.lastSentence);
                callBack(3, typeName2);
                return;
            }
            if (roomList2.size() == 1) {
                this.lastKeyId = airActionKey;
                this.lastDeviceType = deviceType;
                targetRoom(sentence, roomList2);
                return;
            }
            return;
        }
        KLog.d("call");
        callBack(5);
    }

    private int findAirConAction(String sentence) {
        if (sentence.contains(this.constr.DEGREE)) {
            return 163;
        }
        String[] words = sentence.split(" ");
        for (int i = 0; i < words.length; i++) {
            if (this.constr.DEGREE.contains(words[i])) {
                return 163;
            }
            if (this.constr.TEMPERATURE.equals(words[i])) {
                return 161;
            }
            if (this.constr.FAN.equals(words[i])) {
                return 162;
            }
            if (this.constr.ON.equals(words[i]) || this.constr.START.equals(words[i])) {
                return 1;
            }
            if (this.constr.OFF.equals(words[i]) || this.constr.STOP.equals(words[i])) {
                return 2;
            }
        }
        return -1;
    }

    private void searchAirDevice(int key, String sentence) {
        KLog.d("searchAirDevice");
        DeviceListBean bean = MyDbUtils.getDeviceIdType(this.ctx, 2, this.email);
        KLog.d("bean = " + bean);
        KLog.d("bean.local_id = " + bean.local_id);
        searchAirConCmd(bean, key, sentence);
    }

    private void searchAirDevice(String room_local, int key, String sentence) {
        KLog.d("searchAirDevice roomId");
        DeviceListBean bean = MyDbUtils.getDeviceByRoomAndType(this.ctx, 2, room_local, this.email);
        KLog.d("bean = " + bean);
        KLog.d("bean.local_id = " + bean.local_id);
        searchAirConCmd(bean, key, sentence);
    }

    private void searchAirConCmd(DeviceListBean bean, int key, String sentence) {
        int i = 0;
        this.lastDeviceType = bean.type_id;
        if (bean == null) {
            KLog.d("call");
            callBack(5);
            return;
        }
        setAirConState(bean.local_id);
        String[] words = sentence.split(" ");
        boolean find = false;
        int keyCode = 0;
        switch (key) {
            case 1:
                find = true;
                keyCode = 1;
                this.airState.power_state = 1;
                this.lastAction = this.constr.TURN_ON_REPLY;
                break;
            case 2:
                find = true;
                keyCode = 1;
                this.airState.power_state = 0;
                this.lastAction = this.constr.TURN_OFF_REPLY;
                break;
            case 161:
                if (sentence.contains(this.constr.INCREASE_TEMPERATURE.toLowerCase()) || sentence.contains(this.constr.UP_TEMPERATURE.toLowerCase())) {
                    find = true;
                    this.lastAction = this.constr.UP_TEMPERATURE_REPLY;
                    if (this.airState.temp_state < 30) {
                        this.airState.temp_state++;
                        keyCode = 2;
                    } else {
                        this.airState.temp_state = 30;
                        keyCode = 2;
                    }
                } else if (sentence.contains(this.constr.DECREASE_TEMPERATURE.toLowerCase()) || sentence.contains(this.constr.DOWN_TEMPERATURE.toLowerCase())) {
                    find = true;
                    this.lastAction = this.constr.DOWN_TEMPERATURE_REPLY;
                    if (this.airState.temp_state > 16) {
                        AirConState airConState = this.airState;
                        airConState.temp_state--;
                        keyCode = 3;
                    } else {
                        KLog.d("call");
                        callBack(6);
                        return;
                    }
                } else if (0 == 0) {
                    KLog.d("call");
                    callBack(6);
                    return;
                }
                break;
            case 162:
                if (sentence.contains(this.constr.INCREASE_FAN.toLowerCase()) || sentence.contains(this.constr.UP_FAN.toLowerCase())) {
                    find = true;
                    this.lastAction = this.constr.UP_FAN_REPLY;
                    if (this.airState.wind_speed < 3) {
                        this.airState.wind_speed++;
                        keyCode = 5;
                    } else if (this.airState.wind_speed == 3) {
                        AirConState airConState2 = this.airState;
                        airConState2.wind_speed--;
                        keyCode = 5;
                    } else {
                        KLog.d("call");
                        callBack(6);
                        return;
                    }
                } else if (sentence.contains(this.constr.DECREASE_FAN.toLowerCase()) || sentence.contains(this.constr.DOWN_FAN.toLowerCase())) {
                    find = true;
                    this.lastAction = this.constr.DOWN_FAN_REPLY;
                    if (this.airState.wind_speed > 0) {
                        AirConState airConState3 = this.airState;
                        airConState3.wind_speed--;
                        keyCode = 5;
                    } else if (this.airState.wind_speed == 0) {
                        this.airState.wind_speed++;
                        keyCode = 5;
                    } else {
                        KLog.d("call");
                        callBack(6);
                        return;
                    }
                } else if (0 == 0) {
                    KLog.d("call");
                    callBack(6);
                    return;
                }
                break;
            case 163:
                int length = words.length;
                while (true) {
                    if (i < length) {
                        String str = words[i];
                        if (!Pattern.matches("^\\d+$", str)) {
                            i++;
                        } else {
                            find = true;
                            int temp = Integer.parseInt(str);
                            if (temp >= 16 && temp <= 30) {
                                this.lastAction = this.constr.SET_DEGREES_REPLY.replace("{temp}", temp + "");
                                if (this.airState.temp_state >= temp) {
                                    KLog.d("airState.temp_state = " + this.airState.temp_state);
                                    KLog.d("temp = " + temp);
                                    keyCode = 3;
                                    this.airState.temp_state = temp;
                                } else {
                                    keyCode = 2;
                                    KLog.d("airState.temp_state = " + this.airState.temp_state);
                                    KLog.d("temp = " + temp);
                                    this.airState.temp_state = temp;
                                }
                            } else {
                                KLog.d("call");
                                callBack(6);
                                return;
                            }
                        }
                    }
                }
                if (!find) {
                    KLog.d("call");
                    callBack(6);
                    return;
                }
                break;
        }
        if (find) {
            if (key != 2) {
                this.airState.power_state = 1;
            }
            MyDbUtils.updateAirconState(this.airState, this.ctx);
            EventBus.getDefault().post(new RefreshAirUi());
            sendAirCmd(bean, this.airState, keyCode);
        }
    }

    private void setAirConState(String dev_local) {
        KLog.d("dev_local = " + dev_local);
        this.airState = MyDbUtils.getAirconState(dev_local, this.ctx);
        if (this.airState == null) {
            KLog.d("createAirState");
            this.airState = new AirConState();
            this.airState.dev_local = dev_local;
            this.airState.power_state = 1;
            this.airState.mode_state = 1;
            this.airState.temp_state = 25;
            this.airState.wind_speed = 0;
            this.airState.wind_mode = 0;
            MyDbUtils.insertAirconState(this.airState, this.ctx);
        }
    }

    private void sendAirCmd(DeviceListBean bean, AirConState airState, int keyCode) {
        int[] param = {airState.power_state, airState.mode_state, airState.temp_state, airState.wind_speed, airState.wind_mode};
        KLog.d("updateAirconState");
        MyDbUtils.updateAirconState(airState, this.ctx);
        EventBus.getDefault().post(new RefreshAirUi());
        String cmd = AirConUtil.getInstance().getIrDAStringFromJNI(bean.brand, bean.model_id, param, keyCode);
        reformatCmd(0, cmd, bean.dev_mac);
    }

    private boolean findDeviceTypeByAction(String sentence) {
        String[] words = sentence.split(" ");
        for (int i = 0; i < words.length; i++) {
            if (this.constr.TEMPERATURE.equals(words[i]) || this.constr.FAN.equals(words[i]) || this.constr.DEGREE.equals(words[i])) {
                return true;
            }
        }
        return false;
    }

    private int getActionKey(String sentence) {
        String[] words = sentence.split(" ");
        if (!this.language.contains("zh")) {
            return -1;
        }
        if (sentence.contains(this.constr.ON)) {
            this.lastAction = this.constr.TURN_ON_REPLY;
            return 1;
        }
        if (sentence.contains(this.constr.OFF)) {
            this.lastAction = this.constr.TURN_OFF_REPLY;
            return 1;
        }
        if (sentence.contains(this.constr.VOLUME_UP) || sentence.contains(this.constr.INCREASE_VOLUME)) {
            this.lastAction = this.constr.VOLUME_UP_REPLY;
            return 3;
        }
        if (sentence.contains(this.constr.VOLUME_DOWN) || sentence.contains(this.constr.DECREASE_VOLUME)) {
            this.lastAction = this.constr.f0VOLUME_DOWNREPLY;
            return 2;
        }
        if (sentence.contains(this.constr.CHANNEL_UP) || sentence.contains(this.constr.INCREASE_CHANNEL)) {
            this.lastAction = this.constr.CHANNEL_UP_REPLY;
            return 6;
        }
        if (sentence.contains(this.constr.CHANNEL_DOWN) || sentence.contains(this.constr.DECREASE_CHANNEL)) {
            this.lastAction = this.constr.CHANNEL_DOWN_REPLY;
            return 7;
        }
        if (sentence.contains(this.constr.MUTE) || sentence.contains(this.constr.UNMUTE)) {
            this.lastAction = this.constr.MUTE_DEVICE_REPLY;
            return 12;
        }
        if (sentence.contains(this.constr.PAUSE)) {
            this.lastAction = this.constr.PAUSE_DEVICE_REPLY;
            return 51;
        }
        if (sentence.contains(this.constr.PLAY)) {
            this.lastAction = this.constr.PLAY_DEVICE_REPLY;
            return 8;
        }
        if (sentence.contains(this.constr.STOP)) {
            this.lastAction = this.constr.STOP_DEVICE_REPLY;
            return 9;
        }
        for (int i = 0; i < words.length; i++) {
            if (this.constr.ON.equals(words[i])) {
                this.lastAction = this.constr.TURN_ON_REPLY;
                return 1;
            }
            if (this.constr.OFF.equals(words[i])) {
                this.lastAction = this.constr.TURN_OFF_REPLY;
                return 1;
            }
            if (sentence.contains(this.constr.VOLUME_UP) || sentence.contains(this.constr.INCREASE_VOLUME)) {
                this.lastAction = this.constr.VOLUME_UP_REPLY;
                return 3;
            }
            if (sentence.contains(this.constr.VOLUME_DOWN) || sentence.contains(this.constr.DECREASE_VOLUME)) {
                this.lastAction = this.constr.f0VOLUME_DOWNREPLY;
                return 2;
            }
            if (sentence.contains(this.constr.CHANNEL_UP) || sentence.contains(this.constr.INCREASE_CHANNEL)) {
                this.lastAction = this.constr.CHANNEL_UP_REPLY;
                return 6;
            }
            if (sentence.contains(this.constr.CHANNEL_DOWN) || sentence.contains(this.constr.DECREASE_CHANNEL)) {
                this.lastAction = this.constr.CHANNEL_DOWN_REPLY;
                return 7;
            }
            if (sentence.contains(this.constr.MUTE) || sentence.contains(this.constr.UNMUTE)) {
                this.lastAction = this.constr.MUTE_DEVICE_REPLY;
                return 12;
            }
            if (sentence.contains(this.constr.PAUSE)) {
                this.lastAction = this.constr.PAUSE_DEVICE_REPLY;
                return 51;
            }
            if (sentence.contains(this.constr.PLAY)) {
                this.lastAction = this.constr.PLAY_DEVICE_REPLY;
                return 8;
            }
            if (sentence.contains(this.constr.STOP)) {
                this.lastAction = this.constr.STOP_DEVICE_REPLY;
                return 9;
            }
        }
        return -1;
    }

    private int searchDevice(String sentence) {
        if (sentence.contains(this.constr.APPLE_TV)) {
            return 13;
        }
        if (sentence.contains(this.constr.TV) || sentence.contains(this.constr.TELEVISION)) {
            return 1;
        }
        if (sentence.contains(this.constr.BLURAY) || sentence.contains(this.constr.BLU_RAY)) {
            return 3;
        }
        if (sentence.contains(this.constr.DVD)) {
            return 6;
        }
        if (sentence.contains(this.constr.SPEAKER) || sentence.contains(this.constr.HIFI) || sentence.contains(this.constr.SOUND_BAR) || sentence.contains(this.constr.SOUND_SYSTEM) || sentence.contains(this.constr.HI_FI)) {
            return 8;
        }
        if (sentence.contains(this.constr.CD)) {
            return 5;
        }
        if (sentence.contains(this.constr.PROJECTOR)) {
            return 7;
        }
        if (sentence.contains(this.constr.VCR) || sentence.contains(this.constr.VIDEO_PLAYER) || sentence.contains(this.constr.VIDEO_RECORDER)) {
            return 11;
        }
        if (sentence.contains(this.constr.SATELLITE_RECEIVER) || sentence.contains(this.constr.CABLE_BOX) || sentence.contains(this.constr.SET_UP_BOX)) {
            return 4;
        }
        if (sentence.contains(this.constr.ROKU)) {
            return 15;
        }
        if (sentence.contains(this.constr.AIR_CONDITIONER) || sentence.contains(this.constr.AIR_COND) || sentence.contains(this.constr.AIR_CONDITIONER2) || sentence.contains(this.constr.AIR_COND2)) {
            return 2;
        }
        if (sentence.contains(this.constr.AUDIO) || sentence.contains(this.constr.AUDIO_VIDEO)) {
            return 9;
        }
        if (!sentence.contains(this.constr.STREAM)) {
            return -1;
        }
        return 10;
    }

    private List<RoomInfo> searchRoom(String sentence) {
        int size;
        List<RoomInfo> roomList = MyDbUtils.getRoomInfoList(this.ctx, this.email);
        if (roomList != null && (size = roomList.size()) != 0) {
            List<RoomInfo> searchList = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                RoomInfo roomInfo = roomList.get(i);
                String roomName = roomInfo.room_name.toLowerCase();
                String roomTarget = getRoomTarget(roomName);
                KLog.d("sentence = " + sentence);
                KLog.d("roomName = " + roomName);
                KLog.d("roomTarget = " + roomTarget);
                if (!TextUtils.isEmpty(roomTarget) && sentence.contains(roomTarget)) {
                    KLog.d("add1");
                    searchList.add(roomInfo);
                } else if (!TextUtils.isEmpty(roomName) && sentence.contains(roomName)) {
                    KLog.d("add2");
                    searchList.add(roomInfo);
                }
            }
            return searchList;
        }
        return null;
    }

    private String getRoomTarget(String roomName) {
        if (roomName.contains(this.constr.LIVING)) {
            String target = this.constr.LIVING;
            return target;
        }
        if (roomName.contains(this.constr.DINING)) {
            String target2 = this.constr.DINING;
            return target2;
        }
        if (roomName.contains(this.constr.KITCHEN)) {
            String target3 = this.constr.KITCHEN;
            return target3;
        }
        if (roomName.contains(this.constr.BEDROOM)) {
            String target4 = this.constr.BEDROOM;
            return target4;
        }
        if (roomName.contains(this.constr.OFFICE)) {
            String target5 = this.constr.OFFICE;
            return target5;
        }
        if (roomName.contains(this.constr.BATHROOM)) {
            String target6 = this.constr.BATHROOM;
            return target6;
        }
        if (roomName.contains(this.constr.GARAGE)) {
            String target7 = this.constr.GARAGE;
            return target7;
        }
        if (roomName.contains(this.constr.BASEMENT)) {
            String target8 = this.constr.BASEMENT;
            return target8;
        }
        if (roomName.contains(this.constr.ATTIC)) {
            String target9 = this.constr.ATTIC;
            return target9;
        }
        if (roomName.contains(this.constr.LAUNDRY)) {
            String target10 = this.constr.LAUNDRY;
            return target10;
        }
        if (roomName.contains(this.constr.WARDROBE)) {
            String target11 = this.constr.WARDROBE;
            return target11;
        }
        if (!roomName.contains(this.constr.OTHER)) {
            return "";
        }
        String target12 = this.constr.OTHER;
        return target12;
    }

    private String addResultMsg(int type, String replace) {
        switch (type) {
            case 1:
                String reply = this.ctx.getString(R.string.voice_control_reply1).replace("{device name}", replace);
                return reply;
            case 2:
                String reply2 = this.ctx.getString(R.string.voice_control_reply2);
                return reply2;
            case 3:
                String reply3 = this.ctx.getString(R.string.voice_control_reply3).replace("{device name}", replace);
                return reply3;
            case 4:
                String reply4 = this.ctx.getString(R.string.voice_control_reply4);
                return reply4;
            case 5:
                String reply5 = this.ctx.getString(R.string.voicecontrol_title);
                return reply5;
            case 6:
                String reply6 = this.ctx.getString(R.string.voice_control_reply5);
                return reply6;
            case 7:
                String reply7 = createAction();
                return reply7;
            case 8:
                String reply8 = this.ctx.getString(R.string.voice_control_reply7);
                return reply8;
            default:
                return "";
        }
    }

    private String createAction() {
        try {
            String strId = MyDbUtils.getTypeNameById(this.ctx, this.lastDeviceType);
            String typeName = this.ctx.getString(this.resources.getIdentifier(strId, "string", this.packageName));
            String result = this.lastAction.replace("{device}", typeName);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
