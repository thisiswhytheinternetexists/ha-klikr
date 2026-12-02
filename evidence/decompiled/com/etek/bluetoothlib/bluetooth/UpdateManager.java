package com.etek.bluetoothlib.bluetooth;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.MD5Util;
import com.etek.bluetoothlib.util.XByteFormat;
import com.google.android.gms.auth.api.credentials.CredentialsApi;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class UpdateManager {
    private static final String BEGIN_STR_AT = "AT+";
    public static final byte BLE_ASK_CHECK_DEF_MD5_NO = 8;
    public static final byte BLE_ASK_CHECK_DEF_MD5_YES = 7;
    public static final byte BLE_ASK_FINAL = 99;
    public static final byte BLE_ASK_GET_STATE = 1;
    public static final byte BLE_ASK_GET_STATE_OVER = 2;
    public static final byte BLE_ASK_SEND_FILE_SDEF = 5;
    public static final byte BLE_ASK_SEND_FILE_SDEF_OVER = 6;
    public static final byte BLE_ASK_SEND_FILE_SSTA = 3;
    public static final byte BLE_ASK_SEND_FILE_SSTA_OVER = 4;
    public static final byte BLE_ASK_SEND_RST = 7;
    public static final byte BLE_ASK_SEND_RST_OVER = 8;
    public static final byte BLE_ASK_STATE_NORMAL = 0;
    public static final byte BLE_NOTIFY_NOLOAD = 3;
    public static final byte BLE_NOTIFY_NONE = 0;
    public static final byte BLE_NOTIFY_SHUTDOWN = 2;
    public static final byte BLE_NOTIFY_STRENGTH = 1;
    private static final int BLE_SEND_LEN = 16;
    public static final String BLE_STATE_MD5_DEF = "dmd5";
    public static final String BLE_STATE_MD5_LAST = "lmd5";
    public static final String BLE_STATE_STR = "str";
    public static final String BLE_STATE_TICK = "tick";
    public static final byte BLE_WORK_STATE_AT_RESET = 5;
    public static final byte BLE_WORK_STATE_IS_CHNG = 6;
    public static final byte BLE_WORK_STATE_NORMAL = 0;
    public static final byte BLE_WORK_STATE_POWER_ON = 4;
    public static final byte BLE_WORK_STATE_RUNING = 1;
    public static final byte BLE_WORK_STATE_UPDATE_CAN = 3;
    public static final byte BLE_WORK_STATE_UPDATE_ISP = 2;
    private static final byte SEND_CMD_NONE = 0;
    private static final byte SEND_CMD_REPLY_OVER = 2;
    private static final byte SEND_CMD_SEND_OVER = 1;
    private static final byte SEND_CMD_UPDATE_STATE = 100;
    private static final byte UI_INFO_DEFFILE = 102;
    private static final byte UI_INFO_OTA_FAILED = 108;
    private static final byte UI_INFO_OTA_NONE = 104;
    private static final byte UI_INFO_OTA_OVER = 107;
    private static final byte UI_INFO_OTA_START = 105;
    private static final byte UI_INFO_OTA_WRITING = 106;
    private static final byte UI_INFO_RST = 103;
    private static final byte UI_INFO_VERSION = 101;
    private static final int mLocalFileVer = 102;
    private Context context;
    private byte[] filebuffer;
    private int filelength;
    private long lastSendCmdTime;
    private ControlDeviceCallBack mControlDeviceCallBack;
    private final String TAG = "UpdateManager";
    private IspUpdate mIspUpdate = null;
    private boolean isUpdate = false;
    private Map<Integer, Boolean> returnValue = new HashMap();
    private WriteFile mWriteFile = null;
    public boolean isExitControl = false;
    private boolean restBluetens = false;
    private String fileName = "KlickR2.bin";
    private RestData mRestData = new RestData();
    private BufferCache mByteBuffer = new BufferCache(1024);
    private final byte[] NOTIFY_SHUTDOWN_BYTE = "NOTIFY shutdown".getBytes();
    private final byte[] NOTIFY_STRENGTH_BYTE = "NOTIFY strength".getBytes();
    private final byte[] NOTIFY_NOLOAD_BYTE = "NOTIFY noload".getBytes();
    public TBluetensFormat mBluetensFormat = new BluetensShell();

    public static class RestData {
        private EnumCmd lastSendCmd;
        public byte mAskState;
        public byte[] mData;
        public byte mNotifyMsg;
        public int mNotifyValue;
        public EnumCmd mSendCmd;
        private byte[] mSendData;
        public String mSendName;
        public int mStr;
        public int mTickTime;
        public int mVerCode;
        public byte mWorkState;
        private byte sendCmdState = 0;

        public void clean() {
            this.sendCmdState = (byte) 0;
            this.lastSendCmd = null;
            this.mData = null;
            this.mAskState = (byte) 0;
            this.mWorkState = (byte) 0;
            this.mVerCode = 0;
            this.mStr = 0;
            this.mTickTime = 0;
            this.mNotifyMsg = (byte) 0;
            this.mNotifyValue = 0;
        }

        public void clearNotify() {
            this.mNotifyMsg = (byte) 0;
            this.mNotifyValue = 0;
        }
    }

    private void checkSendCmdCount() {
        if (this.mRestData.sendCmdState != 0 && System.currentTimeMillis() - this.lastSendCmdTime >= 3000) {
            this.mRestData.sendCmdState = (byte) 0;
        }
    }

    private boolean sendToIrCmd(String fileName) {
        InputStream is;
        boolean z = false;
        try {
            if (XByteFormat.isAssetsFileExist(this.context, fileName)) {
                is = this.context.getAssets().open(fileName);
            } else {
                is = this.context.getAssets().open("KlickR.bin");
            }
            this.filelength = is.available();
            this.filebuffer = new byte[this.filelength];
            is.read(this.filebuffer);
            short crcdata = CrcTest.CRC16_CCITT(this.filebuffer, this.filelength, 0);
            KLog.d("CRC码值：" + (crcdata & 65535));
            is.close();
            Log.e("UpdateManager", "发送 OTA 命令--1");
            String _value = "-s=" + this.filelength + " -c=" + (crcdata & 65535);
            sendSerialCmd(EnumCmd.COMMAND_OTA, _value);
            Log.e("UpdateManager", "发送 OTA 命令完毕--2");
            z = true;
            return true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return z;
        } catch (IOException e2) {
            e2.printStackTrace();
            return z;
        }
    }

    public boolean sendSerialCmd(EnumCmd cmdEnum, String value) {
        logPrintf("sendSerialCmd 1：cmdEnum: " + cmdEnum + " value: " + value + " sendCmdState:" + ((int) this.mRestData.sendCmdState));
        checkSendCmdCount();
        if (this.mControlDeviceCallBack == null || this.mRestData.sendCmdState != 0) {
            return false;
        }
        byte[] sendData = null;
        switch (cmdEnum) {
            case COMMAND_HELP:
                sendData = this.mBluetensFormat.formatSendBluetensHelpData();
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_ID:
                sendData = this.mBluetensFormat.formatSendBluetensEPKData(value);
                break;
            case COMMAND_VER:
                sendData = this.mBluetensFormat.formatSendBluetensVerData();
                break;
            case COMMAND_BAT:
                sendData = this.mBluetensFormat.getFormatData(cmdEnum, null);
                break;
            case COMMAND_CHNG:
                sendData = this.mBluetensFormat.formatSendBluetensChng();
                break;
            case COMMAND_LS:
                sendData = this.mBluetensFormat.formatSendBluetensLs(value);
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_RM:
                sendData = this.mBluetensFormat.getFormatData(cmdEnum, value);
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_CRC:
                sendData = this.mBluetensFormat.formatSendBluetensCRC(value, -1, -1);
                break;
            case COMMAND_MD5:
                sendData = this.mBluetensFormat.formatSendBluetensMD5(value, -1, -1);
                break;
            case COMMAND_PTAB:
                sendData = this.mBluetensFormat.formatSendBluetensPULS(-1);
                break;
            case COMMAND_FTAB:
                sendData = this.mBluetensFormat.formatSendBluetensFREQ(-1);
                break;
            case COMMAND_STAB:
                sendData = this.mBluetensFormat.formatSendBluetensSTR(-1);
                break;
            case COMMAND_FREQ:
                sendData = this.mBluetensFormat.formatSendBluetensFREQ(Integer.valueOf(value).intValue());
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_PULS:
                sendData = this.mBluetensFormat.formatSendBluetensPULS(Integer.valueOf(value).intValue());
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_STR:
                sendData = this.mBluetensFormat.formatSendBluetensSTR(Integer.valueOf(value).intValue());
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_INTV:
                sendData = this.mBluetensFormat.formatSendBluetensIntv(Integer.valueOf(value).intValue());
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_OSTA:
                sendData = this.mBluetensFormat.formatSendBluetensWorkData(true);
                break;
            case COMMAND_OSTO:
                sendData = this.mBluetensFormat.formatSendBluetensWorkData(false);
                break;
            case COMMAND_SSTA:
                sendData = this.mBluetensFormat.formatSendBluetensSsta(value);
                break;
            case COMMAND_OTA:
                sendData = this.mBluetensFormat.getFormatData(EnumCmd.COMMAND_OTA, value);
                printForTest(sendData);
                Log.e("UpdateManager", "发送OTA指令：" + new String(sendData));
                break;
            case COMMAND_OFF:
                sendData = this.mBluetensFormat.formatSendBluetensSwitchData(false);
                break;
            case COMMAND_ISP:
                sendData = this.mBluetensFormat.formatSendBluetensIsp();
                break;
            case COMMAND_ASK_UP:
                if (this.mIspUpdate != null) {
                    return this.mIspUpdate.sendCmd2BeginUpdate();
                }
                break;
            case COMMAND_SETDEF:
                cmdEnum = EnumCmd.COMMAND_SETDEF;
                sendData = this.mBluetensFormat.getFormatData(cmdEnum, value);
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_RST:
                this.restBluetens = true;
                cmdEnum = EnumCmd.COMMAND_RST;
                sendData = ">rst \r\n".getBytes();
                this.mRestData.sendCmdState = (byte) 1;
                break;
            case COMMAND_TICK:
                sendData = this.mBluetensFormat.getFormatData(cmdEnum, null);
                break;
            case COMMAND_STATE:
                sendData = this.mBluetensFormat.getFormatData(cmdEnum, null);
                break;
            case COMMAND_RENAME:
                sendData = this.mBluetensFormat.getFormatData(cmdEnum, value);
                break;
            case COMMAND_RST_BT:
                sendData = this.mBluetensFormat.getFormatData(cmdEnum, null);
                break;
        }
        if (sendData != null) {
            logPrintf("sendSerialCmd:" + new String(sendData));
            if (this.mControlDeviceCallBack != null && this.mControlDeviceCallBack.writeData(sendData)) {
                this.mRestData.lastSendCmd = cmdEnum;
                this.lastSendCmdTime = System.currentTimeMillis();
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logPrintf(String msg) {
        KLog.d("UpdateManager:" + msg);
    }

    public void setControlDeviceCallBack(ControlDeviceCallBack callBack) {
        this.mControlDeviceCallBack = callBack;
    }

    public void printForTest(byte[] input) {
        StringBuffer sb = new StringBuffer();
        sb.append("printForTest:");
        for (byte b : input) {
            sb.append(String.format("%02X ", Byte.valueOf(b)));
        }
        logPrintf(sb.toString());
    }

    private void opterReadData(byte[] readBuffer) {
        Map<String, String> _dataMap;
        String _md5;
        switch (this.mRestData.lastSendCmd) {
            case COMMAND_VER:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mRestData.mAskState == 1) {
                        int ver = this.mBluetensFormat.resolveBluetensVerData(readBuffer);
                        logPrintf("dispatchReceivedData ver:" + ver + " mLocalFileVer:102");
                        String versionString = new String(readBuffer);
                        if (this.mControlDeviceCallBack != null) {
                            this.mControlDeviceCallBack.sendUpdateInfo(UI_INFO_VERSION, 0, versionString.replace("\r\n", ""));
                        }
                        if (ver < 100) {
                            this.mRestData.sendCmdState = (byte) 0;
                            sendSerialCmd(EnumCmd.COMMAND_VER, null);
                        } else if (ver < 102) {
                            this.mRestData.sendCmdState = (byte) 0;
                            this.mRestData.lastSendCmd = null;
                            this.mRestData.mAskState = (byte) 2;
                            if (this.mControlDeviceCallBack != null) {
                                irOTA();
                            }
                        } else if (this.mControlDeviceCallBack != null) {
                            this.mControlDeviceCallBack.sendUpdateInfo(UI_INFO_OTA_NONE, 0, "已经是最新版本");
                        }
                    }
                }
                break;
            case COMMAND_HV:
            case COMMAND_BAT:
            case COMMAND_CS:
            case COMMAND_CRC:
            case COMMAND_PTAB:
            case COMMAND_FTAB:
            case COMMAND_FREQ:
            case COMMAND_PULS:
            case COMMAND_STR:
            case COMMAND_INTV:
            case COMMAND_OSTA:
            case COMMAND_OSTO:
            case COMMAND_SSTA:
            case COMMAND_OFF:
            default:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                }
                break;
            case COMMAND_CHNG:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mRestData.mAskState == 1) {
                        boolean isChngr = this.mBluetensFormat.resolveBluetensChng(readBuffer);
                        logPrintf("dispatchReceivedData isChngr:" + isChngr);
                        if (isChngr) {
                            this.mRestData.sendCmdState = (byte) 0;
                            this.mRestData.lastSendCmd = null;
                            this.mRestData.mWorkState = (byte) 6;
                            this.mRestData.mAskState = (byte) 2;
                            if (this.mControlDeviceCallBack != null) {
                                this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                            }
                        } else {
                            sendSerialCmd(EnumCmd.COMMAND_STATE, null);
                        }
                    }
                }
                break;
            case COMMAND_LS:
                if (isReadBufferEnd(readBuffer, "1: end of ls")) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                }
                break;
            case COMMAND_DUMP:
                if (isReadBufferEnd(readBuffer, "2: end of dump")) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mWriteFile != null) {
                        this.mWriteFile.free();
                        this.mWriteFile = null;
                    }
                } else if (this.mWriteFile != null) {
                    this.mWriteFile.writeData(readBuffer);
                }
                break;
            case COMMAND_CAT:
                if (isReadBufferEnd(readBuffer, "3: end of cat")) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mRestData.mAskState == 3 || this.mRestData.mAskState == 5) {
                        sendSerialCmd(EnumCmd.COMMAND_MD5, this.mRestData.mSendName);
                    }
                }
                break;
            case COMMAND_RM:
                if (isReadBufferEnd(readBuffer)) {
                    logPrintf(" COMMAND_RM sendCmdState:" + ((int) this.mRestData.sendCmdState) + " readBuffer:" + new String(readBuffer));
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (new String(readBuffer).contains("0: ok")) {
                        this.mControlDeviceCallBack.sendUpdateInfo(UI_INFO_DEFFILE, 0, "test_50hz.lok已删除");
                    }
                }
                break;
            case COMMAND_MD5:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if ((this.mRestData.mAskState == 3 || this.mRestData.mAskState == 5) && (_md5 = this.mBluetensFormat.resolveSendBluetensMD5(readBuffer)) != null) {
                        String _localMd5 = MD5Util.getMD5String(this.mRestData.mSendData);
                        logPrintf(" md5:" + _md5 + " localMd5:" + _localMd5);
                        if (_md5.equalsIgnoreCase(_localMd5)) {
                            Log.e("UpdateManager", "设置默认文件---1");
                            this.mRestData.mAskState = (byte) 5;
                            if (this.mRestData.mAskState == 5) {
                                this.mRestData.sendCmdState = (byte) 1;
                                this.lastSendCmdTime = 0L;
                                sendSerialCmd(EnumCmd.COMMAND_SETDEF, this.mRestData.mSendName);
                            }
                        } else {
                            this.mRestData.mAskState = BLE_ASK_FINAL;
                            if (this.mControlDeviceCallBack != null) {
                                this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                            }
                        }
                    }
                }
                break;
            case COMMAND_STAB:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mRestData.mAskState == 1) {
                        int str = this.mBluetensFormat.resolveBluetensSTab(readBuffer);
                        logPrintf(" COMMAND_STAB str:" + str + " newstr:" + new String(readBuffer));
                        this.mRestData.mStr = str;
                        this.mRestData.mAskState = (byte) 2;
                        if (this.mControlDeviceCallBack != null) {
                            this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                        }
                    }
                }
                break;
            case COMMAND_OTA:
                if (isReadBufferEnd(readBuffer)) {
                    printForTest(readBuffer);
                    Log.e("UpdateManager", "收到OTA返回数据:" + new String(readBuffer));
                    if (new String(readBuffer).contains("0: ok")) {
                        logPrintf(" COMMAND_OTA sendCmdState:" + ((int) this.mRestData.sendCmdState) + " readBuffer:" + new String(readBuffer));
                        irSendFile();
                        break;
                    } else if (new String(readBuffer).contains("generial failure") && this.mControlDeviceCallBack != null) {
                        this.isExitControl = true;
                        this.mControlDeviceCallBack.sendUpdateInfo(UI_INFO_OTA_FAILED, 0, "升级失败！！！！,请重试");
                        break;
                    }
                }
                break;
            case COMMAND_ISP:
                if (isReadBufferEnd(readBuffer, IspUpdate.CMD_SEND_ERROR_CHARGING)) {
                    this.isUpdate = false;
                }
                this.mRestData.sendCmdState = (byte) 0;
                this.mRestData.lastSendCmd = null;
                break;
            case COMMAND_ASK_UP:
                if (isReadBufferEnd(readBuffer, "Synchronized")) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    this.mRestData.mWorkState = (byte) 2;
                    this.mRestData.mAskState = (byte) 2;
                    if (this.mControlDeviceCallBack != null) {
                        this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                    }
                }
                break;
            case COMMAND_SETDEF:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mRestData.mAskState == 5) {
                        RestData restData = this.mRestData;
                        restData.mAskState = (byte) (restData.mAskState + 1);
                        if (this.mControlDeviceCallBack != null) {
                            this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                        }
                    }
                }
                break;
            case COMMAND_RST:
                if (isReadBufferEnd(readBuffer)) {
                    String reString = new String(readBuffer);
                    if (reString.contains("Manufacturing")) {
                        Log.e("UpdateManager", "进入工厂模式！！！！！！！");
                        this.mRestData.sendCmdState = (byte) 0;
                        this.mRestData.lastSendCmd = null;
                        this.mRestData.mWorkState = (byte) 0;
                        this.mRestData.mAskState = (byte) 3;
                        if (this.mRestData.mAskState == 3) {
                            RestData restData2 = this.mRestData;
                            restData2.mAskState = (byte) (restData2.mAskState + 1);
                            if (this.mControlDeviceCallBack != null) {
                                this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                            }
                        }
                    }
                }
                break;
            case COMMAND_TICK:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mRestData.mAskState == 1) {
                        int _tick = this.mBluetensFormat.resolveBluetensTick(readBuffer);
                        if (_tick > 0) {
                            this.mRestData.mTickTime = _tick;
                            this.mRestData.mWorkState = (byte) 1;
                            sendSerialCmd(EnumCmd.COMMAND_STAB, null);
                        } else {
                            this.mRestData.mTickTime = 0;
                            this.mRestData.mWorkState = (byte) 0;
                            this.mRestData.mAskState = (byte) 2;
                            if (this.mControlDeviceCallBack != null) {
                                this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                            }
                        }
                    }
                }
                break;
            case COMMAND_STATE:
                if (isReadBufferEnd(readBuffer)) {
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                    if (this.mRestData.mAskState == 1 && (_dataMap = this.mBluetensFormat.resolveBluetensState(readBuffer)) != null && _dataMap.size() > 0) {
                        try {
                            int _tick2 = Integer.valueOf(_dataMap.get(BLE_STATE_TICK)).intValue();
                            String _md52 = _dataMap.get(BLE_STATE_MD5_LAST);
                            String _localMd52 = MD5Util.getMD5String(this.mRestData.mSendData);
                            logPrintf(" BLE_ASK_CHECK_MD5 md5:" + _md52 + " localMd5:" + _localMd52 + " tick:" + _tick2);
                            if (_md52.equalsIgnoreCase(_localMd52)) {
                                try {
                                    this.mRestData.mStr = Integer.valueOf(_dataMap.get(BLE_STATE_STR).replace("\r\n", "")).intValue();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    this.mRestData.mStr = 0;
                                }
                                if (_tick2 > 0 && this.mRestData.mStr > 0) {
                                    this.mRestData.mTickTime = _tick2;
                                    this.mRestData.mWorkState = (byte) 1;
                                    logPrintf(" COMMAND_STAB str:" + this.mRestData.mStr + " mTickTime:" + _tick2);
                                    this.mRestData.mAskState = (byte) 2;
                                    if (this.mControlDeviceCallBack != null) {
                                        this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                                    }
                                } else {
                                    this.mRestData.mTickTime = 0;
                                    this.mRestData.mAskState = (byte) 7;
                                    this.mRestData.mWorkState = (byte) 0;
                                    if (this.mControlDeviceCallBack != null) {
                                        this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                                    }
                                }
                            } else {
                                this.mRestData.mTickTime = 0;
                                this.mRestData.mWorkState = (byte) 0;
                                this.mRestData.mAskState = (byte) 2;
                                if (this.mControlDeviceCallBack != null) {
                                    this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                                }
                            }
                        } catch (Exception e2) {
                            e2.printStackTrace();
                            return;
                        }
                        break;
                    }
                }
                break;
            case COMMAND_RENAME:
                if (isReadBufferEnd(readBuffer)) {
                    logPrintf(" COMMAND_RENAME sendCmdState:" + ((int) this.mRestData.sendCmdState));
                    this.mRestData.sendCmdState = (byte) 0;
                    this.mRestData.mAskState = (byte) 0;
                    this.mRestData.lastSendCmd = null;
                }
                break;
            case COMMAND_RST_BT:
                logPrintf(" COMMAND_RST_BT sendCmdState:" + ((int) this.mRestData.sendCmdState) + " readBuffer:" + new String(readBuffer));
                this.mRestData.sendCmdState = (byte) 0;
                this.mRestData.mAskState = (byte) 0;
                this.mRestData.lastSendCmd = null;
                break;
        }
    }

    private boolean isReadBufferEnd(byte[] readBuffer) {
        printForTest(readBuffer);
        logPrintf(" read buffer length:" + readBuffer.length);
        if (readBuffer.length >= 2) {
            logPrintf(" read buffer:" + ((int) readBuffer[readBuffer.length - 2]) + " " + ((int) readBuffer[readBuffer.length - 1]));
            if (readBuffer[readBuffer.length - 2] == 13 && readBuffer[readBuffer.length - 1] == 10) {
                return true;
            }
        }
        return false;
    }

    private boolean isReadBufferEnd(byte[] readBuffer, String endStr) {
        byte[] _strByte = endStr.getBytes();
        printForTest(readBuffer);
        if (readBuffer.length < _strByte.length + 2 || readBuffer[readBuffer.length - 2] != 13 || readBuffer[readBuffer.length - 1] != 10) {
            return false;
        }
        int n = 0;
        int i = (readBuffer.length - 2) - _strByte.length;
        while (i < readBuffer.length - 2) {
            int n2 = n + 1;
            if (readBuffer[i] != _strByte[n]) {
                return false;
            }
            i++;
            n = n2;
        }
        return true;
    }

    public void irSendFile() {
        if (this.filelength != 0 && this.filebuffer.length != 0) {
            new Thread(new SendRunnable()).start();
        }
    }

    class SendRunnable implements Runnable {
        SendRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            UpdateManager.this.otaSendFile(UpdateManager.this.filebuffer);
        }
    }

    public boolean otaSendFile(byte[] data) {
        if (this.mControlDeviceCallBack == null) {
            return false;
        }
        logPrintf("otaSendFile begin...：");
        int _sendBlockLen = data.length % 16 == 0 ? data.length / 16 : (data.length / 16) + 1;
        int block = 0;
        int fileLen = data.length;
        int sendLen = 0;
        byte[] _buffer = new byte[16];
        if (this.mControlDeviceCallBack != null) {
            this.mControlDeviceCallBack.sendUpdateInfo(UI_INFO_OTA_START, _sendBlockLen, "升级已经开始,请耐心等待");
        }
        sleep(CredentialsApi.CREDENTIAL_PICKER_REQUEST_CODE);
        while (!this.isExitControl) {
            int _len = Math.min(fileLen - sendLen, 16);
            if (_len < 16) {
                _buffer = new byte[_len];
            }
            System.arraycopy(data, sendLen, _buffer, 0, _len);
            if (this.mControlDeviceCallBack != null) {
                int tmpIndex = block * 16;
                byte[] tmp = CrcTest.formatGetOtaPack(_buffer, tmpIndex);
                Log.e("UpdateManager", "20位的重构数据：");
                printForTest(tmp);
                this.mControlDeviceCallBack.writeData(tmp);
                Integer intl = new Integer(tmpIndex);
                this.returnValue.put(intl, false);
                sendLen += _len;
                int block2 = block + 1;
                Log.e("UpdateManager", "sendindex = " + sendLen + "  mapIndex=" + tmpIndex + "  sendPart=" + block);
                if (block2 % 80 == 0 && this.mControlDeviceCallBack != null) {
                    this.mControlDeviceCallBack.sendUpdateInfo(UI_INFO_OTA_WRITING, block2, "正在升级：");
                }
                block = block2;
            }
            if (block >= _sendBlockLen) {
                if (this.mControlDeviceCallBack != null) {
                    this.mControlDeviceCallBack.sendUpdateInfo(UI_INFO_OTA_OVER, _sendBlockLen, "数据发送完毕,等待设备重启....");
                }
                logPrintf("otaSendFile send end...：");
                return true;
            }
        }
        this.isExitControl = false;
        if (this.mControlDeviceCallBack != null) {
            this.mControlDeviceCallBack.sendUpdateInfo((byte) 11, 0, null);
        }
        return false;
    }

    private void sleep(int time) {
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public boolean irOTA() {
        return sendToIrCmd(this.fileName);
    }

    public void setSendData(String fileName, byte[] data) {
        this.mRestData.mSendName = fileName;
        this.mRestData.mSendData = data;
    }

    /* JADX WARN: Type inference failed for: r2v3, types: [com.etek.bluetoothlib.bluetooth.UpdateManager$1] */
    public synchronized boolean askBluetensState() {
        boolean z = true;
        synchronized (this) {
            this.mRestData.mAskState = (byte) 1;
            if (this.mControlDeviceCallBack != null) {
                this.mRestData.lastSendCmd = EnumCmd.COMMAND_ASK_UP;
                new Thread() { // from class: com.etek.bluetoothlib.bluetooth.UpdateManager.1
                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        synchronized (this) {
                            try {
                                Thread.sleep(1000L);
                                if (BodyTonerCmdFormater.getPushReceivedZeroCount() < 2) {
                                    UpdateManager.this.logPrintf("askBluetensState mRestData.mAskState:" + ((int) UpdateManager.this.mRestData.mAskState));
                                    if (UpdateManager.this.mRestData.mAskState == 1) {
                                        UpdateManager.this.sendSerialCmd(EnumCmd.COMMAND_VER, null);
                                    }
                                } else {
                                    UpdateManager.this.sendCmd2ATResetWithSync(false);
                                    SystemClock.sleep(500L);
                                    while (BodyTonerCmdFormater.getPushReceivedZeroCount() > 0) {
                                        Log.d("UpdateManager", "***********************  sendCmd2ATReset ...");
                                        Log.d("UpdateManager", "------------------------- send AT+RESET ..---------------:");
                                        if (UpdateManager.this.mControlDeviceCallBack != null) {
                                            UpdateManager.this.mControlDeviceCallBack.writeData("AT+RESET\r\nAT+RESET\r\n".getBytes());
                                            byte[] _cmd = UpdateManager.this.mBluetensFormat.formatSendBluetensSwitchData(false);
                                            if (_cmd != null) {
                                                UpdateManager.this.mControlDeviceCallBack.writeData(_cmd);
                                            }
                                        }
                                        BodyTonerCmdFormater.setPushReceivedZeroCountZero();
                                        SystemClock.sleep(500L);
                                        if (UpdateManager.this.isExitControl) {
                                            return;
                                        }
                                    }
                                    UpdateManager.this.mRestData.sendCmdState = (byte) 0;
                                    UpdateManager.this.mRestData.lastSendCmd = null;
                                    UpdateManager.this.mRestData.mWorkState = (byte) 5;
                                    UpdateManager.this.mRestData.mAskState = (byte) 2;
                                    if (UpdateManager.this.mControlDeviceCallBack != null) {
                                        UpdateManager.this.mControlDeviceCallBack.responseAskWorkStateOver(UpdateManager.this.mRestData);
                                    }
                                }
                            } catch (InterruptedException e) {
                            }
                        }
                    }
                }.start();
            } else {
                z = false;
            }
        }
        return z;
    }

    public boolean sendCmd2ATResetWithSync(boolean isAskQ) {
        if (this.mControlDeviceCallBack != null) {
            if (isAskQ) {
                Log.d("UpdateManager", "------------------------- send ? ..---------------:");
                this.mControlDeviceCallBack.writeData("?".getBytes());
                SystemClock.sleep(500L);
            }
            Log.d("UpdateManager", "------------------------- send Synchronized ..---------------:");
            if (this.mControlDeviceCallBack != null) {
                this.mControlDeviceCallBack.writeData("Synchronized\r\n".getBytes());
            }
            SystemClock.sleep(500L);
            Log.d("UpdateManager", "------------------------- send AT+RESET ..---------------:");
            if (this.mControlDeviceCallBack != null) {
                return this.mControlDeviceCallBack.writeData("AT+RESET\r\nAT+RESET\r\n".getBytes());
            }
        }
        return false;
    }

    public synchronized RestData opterReplyData(byte[] readBuffer) {
        RestData restData = null;
        synchronized (this) {
            this.mRestData.mSendCmd = this.mRestData.lastSendCmd;
            if (this.mRestData.lastSendCmd == EnumCmd.COMMAND_RENAME && new String(readBuffer).startsWith("AT+NAME")) {
                this.mRestData.mSendName = new String(readBuffer).replace("AT+NAME", "").replace("\r\n", "");
                logPrintf("opterReplyData COMMAND_RENAME :" + this.mRestData.mSendName);
            } else if (isBeginStrAt(readBuffer)) {
                if (this.mRestData.mAskState != 1) {
                    clearCmdState();
                    this.mRestData.mWorkState = (byte) 4;
                    if (this.mControlDeviceCallBack != null) {
                        this.mControlDeviceCallBack.responseAskWorkStateOver(this.mRestData);
                    }
                }
            }
            if (isUpdateMode()) {
                if (readBuffer != null) {
                    if (this.mIspUpdate != null) {
                        this.mIspUpdate.resolveReadData(readBuffer);
                        this.mRestData.mData = readBuffer;
                    }
                    this.mRestData.mWorkState = (byte) 2;
                    this.mRestData.sendCmdState = (byte) 0;
                }
            } else if (isNotifyData(readBuffer)) {
                this.mRestData.sendCmdState = (byte) 0;
                restData = this.mRestData;
            } else if (!isReadDataByTick(readBuffer)) {
                if (this.mRestData.lastSendCmd != null) {
                    if (readBuffer != null) {
                        this.mRestData.mSendCmd = this.mRestData.lastSendCmd;
                        this.mRestData.mData = readBuffer;
                        opterReadData(readBuffer);
                        if (this.mRestData.mAskState != 1 && this.mRestData.mAskState != 3 && this.mRestData.mAskState != 5) {
                            if (this.mRestData.mAskState == 2 || this.mRestData.mAskState == 4 || this.mRestData.mAskState == 6 || this.mRestData.mAskState == 99) {
                                this.mRestData.mAskState = (byte) 0;
                            }
                        }
                    }
                } else {
                    this.mRestData.mData = readBuffer;
                    this.mRestData.sendCmdState = (byte) 0;
                }
            } else {
                this.mRestData.mAskState = (byte) 1;
                this.mRestData.lastSendCmd = EnumCmd.COMMAND_STATE;
                opterReadData(readBuffer);
            }
            restData = this.mRestData;
        }
        return restData;
    }

    private boolean isBeginStrAt(byte[] readBuffer) {
        return new String(readBuffer).contains(BEGIN_STR_AT);
    }

    public void clearCmdState() {
        this.mRestData.clean();
        if (this.mByteBuffer != null) {
            this.mByteBuffer.clear();
        }
        this.isUpdate = false;
        this.isExitControl = false;
    }

    public boolean isUpdateMode() {
        if (this.mIspUpdate != null) {
            return this.mIspUpdate.getIsUpdateIng();
        }
        return false;
    }

    private boolean isNotifyData(byte[] readBuffer) {
        if (readBuffer.length < this.NOTIFY_NOLOAD_BYTE.length) {
            return false;
        }
        int i = 0;
        while (i < this.NOTIFY_STRENGTH_BYTE.length && readBuffer[i] == this.NOTIFY_STRENGTH_BYTE[i]) {
            i++;
        }
        if (i >= this.NOTIFY_STRENGTH_BYTE.length) {
            this.mRestData.mNotifyMsg = (byte) 1;
            int _len = (readBuffer.length - this.NOTIFY_STRENGTH_BYTE.length) - 3;
            if (_len <= 0) {
                return false;
            }
            int _mineLen = Math.min(_len, 2);
            byte[] _data = new byte[_mineLen];
            System.arraycopy(readBuffer, this.NOTIFY_STRENGTH_BYTE.length + 1, _data, 0, _mineLen);
            if (_data[0] >= 48 && _data[0] <= 57 && _data[_data.length - 1] >= 48 && _data[_data.length - 1] <= 57) {
                this.mRestData.mNotifyValue = Integer.valueOf(new String(_data)).intValue();
            } else {
                this.mRestData.mNotifyValue = 0;
            }
            return true;
        }
        int i2 = 0;
        while (i2 < this.NOTIFY_SHUTDOWN_BYTE.length && readBuffer[i2] == this.NOTIFY_SHUTDOWN_BYTE[i2]) {
            i2++;
        }
        if (i2 >= this.NOTIFY_SHUTDOWN_BYTE.length) {
            this.mRestData.mNotifyMsg = (byte) 2;
            return true;
        }
        int i3 = 0;
        while (i3 < this.NOTIFY_NOLOAD_BYTE.length && readBuffer[i3] == this.NOTIFY_NOLOAD_BYTE[i3]) {
            i3++;
        }
        if (i3 < this.NOTIFY_NOLOAD_BYTE.length - 1) {
            return false;
        }
        this.mRestData.mNotifyMsg = (byte) 3;
        return true;
    }

    private boolean isReadDataByTick(byte[] readBuff) {
        if (readBuff != null && this.mRestData.lastSendCmd != EnumCmd.COMMAND_STATE) {
            String _readStr = new String(readBuff);
            if (_readStr.startsWith("tick=") && _readStr.contains("dmd5=")) {
                Log.d("UpdateManager", "isReadDataByTick ...");
                return true;
            }
        }
        return false;
    }
}
