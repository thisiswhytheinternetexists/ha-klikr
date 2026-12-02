package com.vandenheste.klikr.update;

import android.content.Context;
import android.os.SystemClock;
import com.etek.bluetoothlib.bluetooth.BluetensShell;
import com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack;
import com.etek.bluetoothlib.bluetooth.CrcTest;
import com.etek.bluetoothlib.bluetooth.EnumCmd;
import com.etek.bluetoothlib.bluetooth.TBluetensFormat;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.XByteFormat;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
public class FirmwareUpdate {
    private static final byte FU_BLE_SEND_BLOCK_MAX = 16;
    private static final int FU_CHECK_SEND_BLOCK_MAX_COUNT = 64;
    private static final int FU_CHECK_SEND_BLOCK_SIZE = 40960;
    public static final String FU_LOCAL_VERSION = "v.1.0.17";
    private static final String FU_OLD_UPDATE_VERSION = "V.1.0.5";
    private static final String FU_RESULT_CRC_ERROR = "crc error";
    private static final String FU_RESULT_GENERIAL_FAILURE = "generial failure";
    private static final String FU_RESULT_NOT_FOUND = "command not understood";
    private static final String FU_RESULT_UPDATE_OK = "0: ok";
    private static final String FU_RESULT_VERSION = "v.";
    private static final String FU_UPDATE_FILENAME = "KlickR.bin";
    public static final byte FU_UPDATE_OPTER_PING_CODE = 1;
    public static final byte FU_UPDATE_OPTER_SEND_OTA_DATA = 4;
    private static final byte FU_UPDATE_OPTER_SEND_OTA_DATA_CLICK = 1;
    private static final byte FU_UPDATE_OPTER_SEND_OTA_DATA_SEND = 0;
    public static final byte FU_UPDATE_OPTER_SEND_OTA_INFO = 3;
    public static final byte FU_UPDATE_OPTER_STATE = 0;
    public static final byte FU_UPDATE_OPTER_UPDATE_FAIL = 6;
    public static final byte FU_UPDATE_OPTER_UPDATE_SUCCESS = 5;
    public static final byte FU_UPDATE_OPTER_VERSION = 2;
    public static final byte FU_UPDATE_VERSION_EXE_IS_NO = 0;
    public static final byte FU_UPDATE_VERSION_EXE_IS_YES = 1;
    public static final byte FU_UPDATE_VERSION_GET_IS_NO = 2;
    public static final byte FU_UPDATE_VERSION_GET_IS_YES = 3;
    private static final String TAG = "FirmwareUpdate";
    private boolean isNewUpdateModle;
    private ControlDeviceCallBack mCallBack;
    private short mFileCrcCode;
    private byte[] mFilebuffer;
    private long mFilelength;
    private String mPinCode;
    private byte mFuUpdateOpterState = 0;
    private byte mFuUpdateOpterSendOtaState = 0;
    private long mSendDataOffsetIdx = 0;
    private long mResultDataOffsetIdx = 0;
    private boolean isGetVersion = false;
    private boolean isExitUpdate = false;
    private ConcurrentHashMap<Integer, Boolean> mSendIdxMap = null;
    private TBluetensFormat mBluetensFormat = new BluetensShell();

    /* JADX WARN: Removed duplicated region for block: B:9:0x006e A[Catch: FileNotFoundException -> 0x007a, IOException -> 0x007f, TRY_LEAVE, TryCatch #2 {FileNotFoundException -> 0x007a, IOException -> 0x007f, blocks: (B:4:0x0020, B:6:0x0026, B:7:0x002e, B:9:0x006e), top: B:15:0x0020 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public FirmwareUpdate(Context context, String fileName) {
        InputStream is;
        this.mFilelength = 0L;
        if (fileName != null) {
            try {
                if (XByteFormat.isAssetsFileExist(context, fileName)) {
                    is = context.getAssets().open(fileName);
                } else {
                    is = context.getAssets().open(FU_UPDATE_FILENAME);
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                return;
            } catch (IOException e2) {
                e2.printStackTrace();
                return;
            }
        }
        this.mFilelength = is.available();
        this.mFilebuffer = new byte[(int) this.mFilelength];
        is.read(this.mFilebuffer);
        this.mFileCrcCode = CrcTest.CRC16_CCITT(this.mFilebuffer, (int) this.mFilelength, 0);
        KLog.d("CRC码值：" + (this.mFileCrcCode & 65535));
        is.close();
    }

    public void setCallBack(ControlDeviceCallBack mCallBack) {
        this.mCallBack = mCallBack;
    }

    private boolean sendOtaFileInfoToIrCmd() {
        KLog.e(TAG, "发送 OTA 命令--1");
        String _value = "-s=" + this.mFilelength + " -c=" + (this.mFileCrcCode & 65535);
        return sendSerialCmd(EnumCmd.COMMAND_OTA, _value);
    }

    private boolean sendSerialCmd(EnumCmd cmd, String value) {
        switch (cmd) {
            case COMMAND_OTA:
            case COMMAND_VER:
            case COMMAND_PIN_CODE:
                byte[] sendData = this.mBluetensFormat.getFormatData(cmd, value);
                KLog.d(TAG, " sendSerialCmd: sendData:" + new String(sendData));
                if (this.mCallBack != null) {
                    return this.mCallBack.writeData(sendData);
                }
            default:
                return false;
        }
    }

    private void runUpdateWithOpterState(byte opterState) {
        switch (opterState) {
            case 0:
            case 1:
                sendSerialCmd(EnumCmd.COMMAND_PIN_CODE, this.mPinCode);
                break;
            case 2:
                sendSerialCmd(EnumCmd.COMMAND_VER, null);
                break;
            case 3:
                sendOtaFileInfoToIrCmd();
                if (this.mCallBack != null) {
                    this.mCallBack.sendUpdateInfo((byte) 3, (int) this.mFilelength, "update begin");
                }
                break;
            case 4:
                new Thread(new Runnable() { // from class: com.vandenheste.klikr.update.FirmwareUpdate.1
                    @Override // java.lang.Runnable
                    public void run() {
                        FirmwareUpdate.this.isExitUpdate = false;
                        KLog.d(FirmwareUpdate.TAG, " runSendDataTime start:");
                        FirmwareUpdate.this.runSendDataTime();
                    }
                }).start();
                break;
            case 5:
                if (this.mCallBack != null) {
                    this.mCallBack.sendUpdateInfo((byte) 5, 100, "update success!");
                }
                this.isExitUpdate = true;
                KLog.d(TAG, "************** update end:" + System.currentTimeMillis() + " : ****************");
                break;
            case 6:
                if (this.mCallBack != null) {
                    this.mCallBack.sendUpdateInfo((byte) 6, 100, "update fail!");
                }
                this.isExitUpdate = true;
                break;
        }
    }

    public boolean sendOtaUpdateData(long dataIdx) {
        if (dataIdx < this.mFilelength) {
            int _minLen = (int) Math.min(this.mFilelength - dataIdx, 16L);
            byte[] _sendData = CrcTest.formatGetOtaPack(this.mFilebuffer, dataIdx, _minLen, dataIdx);
            if (this.mCallBack != null) {
                return this.mCallBack.writeData(_sendData);
            }
        }
        return false;
    }

    private boolean runUpdateSendOtaData(byte sendDataState, long dataIdx) {
        switch (sendDataState) {
            case 0:
                return sendOtaUpdateData(dataIdx);
            default:
                return false;
        }
    }

    private byte changFuUpdateOpterState(byte oldState, boolean isSuccess) {
        switch (oldState) {
            case 0:
            case 1:
                if (isSuccess) {
                    return (byte) 2;
                }
                return (byte) 1;
            case 2:
                if (isSuccess) {
                    return (byte) 3;
                }
                return (byte) 2;
            case 3:
                if (isSuccess) {
                    return (byte) 4;
                }
                return (byte) 3;
            case 4:
                if (isSuccess) {
                    return (byte) 5;
                }
                return (byte) 6;
            case 5:
            case 6:
                return (byte) 0;
            default:
                return (byte) 0;
        }
    }

    private int calculateUpdateProgress() {
        return this.isNewUpdateModle ? (int) (((this.mSendDataOffsetIdx - ((long) (this.mSendIdxMap.size() * 16))) * 100) / this.mFilelength) : (int) ((this.mSendDataOffsetIdx * 100) / this.mFilelength);
    }

    /* JADX WARN: Removed duplicated region for block: B:36:0x00a8  */
    /* JADX WARN: Removed duplicated region for block: B:53:0x016d  */
    /* JADX WARN: Removed duplicated region for block: B:76:0x010f A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:79:0x0036 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void runSendDataTime() {
        this.mFuUpdateOpterSendOtaState = (byte) 0;
        long lastResultDataIdx = 0;
        int mapClickCount = 0;
        if (this.isNewUpdateModle) {
            if (this.mSendIdxMap == null) {
                this.mSendIdxMap = new ConcurrentHashMap<>();
            } else {
                this.mSendIdxMap.clear();
            }
        }
        while (true) {
            KLog.d(TAG, "runSendDataTime isExitUpdate:" + this.isExitUpdate);
            if (!this.isExitUpdate) {
                if (this.mSendDataOffsetIdx >= this.mFilelength) {
                    if (this.isNewUpdateModle) {
                        if (this.mFuUpdateOpterSendOtaState != 1) {
                            this.mFuUpdateOpterSendOtaState = (byte) 1;
                            mapClickCount = this.mSendIdxMap.size();
                        }
                    } else {
                        return;
                    }
                }
                switch (this.mFuUpdateOpterSendOtaState) {
                    case 0:
                        if (this.mResultDataOffsetIdx > lastResultDataIdx) {
                            lastResultDataIdx = this.mResultDataOffsetIdx;
                        }
                        int _count = 0;
                        while (this.mSendDataOffsetIdx - lastResultDataIdx >= 64) {
                            SystemClock.sleep(5L);
                            if (this.mResultDataOffsetIdx > lastResultDataIdx) {
                                lastResultDataIdx = this.mResultDataOffsetIdx;
                            }
                            if (!this.isExitUpdate) {
                                _count++;
                                if (_count >= 36) {
                                    KLog.d(TAG, "1 _count :" + _count);
                                    if (!sendOtaUpdateData(this.mSendDataOffsetIdx)) {
                                        KLog.d(TAG, "<<<< send end mSendDataOffsetIdx :" + this.mSendDataOffsetIdx);
                                        if (this.isNewUpdateModle) {
                                            this.mSendIdxMap.put(Integer.valueOf((int) this.mSendDataOffsetIdx), false);
                                        }
                                        if (this.mCallBack != null) {
                                            this.mCallBack.sendUpdateInfo((byte) 4, calculateUpdateProgress(), "update..." + calculateUpdateProgress() + "%");
                                        }
                                        this.mSendDataOffsetIdx += 16;
                                    } else {
                                        KLog.d(TAG, "1 mSendDataOffsetIdx:" + this.mSendDataOffsetIdx);
                                        return;
                                    }
                                    break;
                                }
                            } else {
                                return;
                            }
                        }
                        KLog.d(TAG, "1 _count :" + _count);
                        if (!sendOtaUpdateData(this.mSendDataOffsetIdx)) {
                        }
                        break;
                    case 1:
                        KLog.d(TAG, " FU_UPDATE_OPTER_SEND_OTA_DATA_CLICK ***** size:" + this.mSendIdxMap.size());
                        int _count2 = 0;
                        while (this.mSendIdxMap.size() >= mapClickCount) {
                            SystemClock.sleep(10L);
                            if (!this.isExitUpdate) {
                                _count2++;
                                if (_count2 >= 18) {
                                    if (this.mSendIdxMap.size() <= 0) {
                                        mapClickCount = this.mSendIdxMap.size();
                                        Iterator<Map.Entry<Integer, Boolean>> it = this.mSendIdxMap.entrySet().iterator();
                                        int count = 0;
                                        KLog.d(TAG, " *** while iter.hasNext begin...");
                                        while (true) {
                                            if (it.hasNext()) {
                                                Map.Entry<Integer, Boolean> next = it.next();
                                                int sendIdx = next.getKey().intValue();
                                                Boolean isSend = next.getValue();
                                                if (!this.isExitUpdate) {
                                                    if (!isSend.booleanValue()) {
                                                        count = 0 + 1;
                                                        if (sendOtaUpdateData(sendIdx)) {
                                                            if (!this.isExitUpdate) {
                                                                KLog.d(TAG, "2<<<< ... sendIdx:" + sendIdx);
                                                                if (this.mCallBack != null) {
                                                                    this.mCallBack.sendUpdateInfo((byte) 4, calculateUpdateProgress(), "update..." + calculateUpdateProgress() + "%");
                                                                }
                                                            }
                                                        } else {
                                                            KLog.d(TAG, "a ... mSendDataOffsetIdx:" + this.mSendDataOffsetIdx);
                                                            return;
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        KLog.d(TAG, " *** while iter.hasNext end...");
                                        KLog.d(TAG, " FU_UPDATE_OPTER_SEND_OTA_DATA_CLICK *****count:" + count);
                                        if (count != 0) {
                                            SystemClock.sleep(30L);
                                        } else {
                                            return;
                                        }
                                    } else {
                                        return;
                                    }
                                    break;
                                }
                            } else {
                                return;
                            }
                        }
                        if (this.mSendIdxMap.size() <= 0) {
                        }
                        break;
                }
            } else {
                return;
            }
        }
    }

    public void resultDataOpter(byte[] readBuffer) {
        if (isReadBufferEnd(readBuffer)) {
            String result = new String(readBuffer);
            KLog.d(TAG, "result = " + result);
            if (result != null) {
                if (result.contains(FU_RESULT_UPDATE_OK)) {
                    if (!this.isExitUpdate) {
                        KLog.d(TAG, "mFuUpdateOpterState 1= " + ((int) this.mFuUpdateOpterState));
                        if (this.mFuUpdateOpterState != 2) {
                            this.mFuUpdateOpterState = changFuUpdateOpterState(this.mFuUpdateOpterState, true);
                            KLog.d(TAG, "mFuUpdateOpterState 2= " + ((int) this.mFuUpdateOpterState));
                            runUpdateWithOpterState(this.mFuUpdateOpterState);
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (result.startsWith(FU_RESULT_VERSION)) {
                    int localVer = versinStr2Int(FU_LOCAL_VERSION);
                    int resultVer = versinStr2Int(result.replaceAll("\r|\n", ""));
                    KLog.d(TAG, " localVer: " + localVer + " == resultVer:" + resultVer);
                    if (!this.isExitUpdate) {
                        if (this.isGetVersion) {
                            if (this.mCallBack != null) {
                                if (resultVer < localVer) {
                                    this.mCallBack.sendUpdateInfo((byte) 2, 3, result.replaceAll("\r|\n", ""));
                                    return;
                                } else {
                                    this.mCallBack.sendUpdateInfo((byte) 2, 2, result.replaceAll("\r|\n", ""));
                                    return;
                                }
                            }
                            return;
                        }
                        if (resultVer < localVer) {
                            this.isNewUpdateModle = getIsNewUpdateModel(resultVer);
                            if (this.mCallBack != null) {
                                this.mCallBack.sendUpdateInfo((byte) 2, 1, result.replaceAll("\r|\n", ""));
                            }
                            this.mFuUpdateOpterState = changFuUpdateOpterState((byte) 2, true);
                            runUpdateWithOpterState(this.mFuUpdateOpterState);
                            KLog.d(TAG, "************** update begin:" + System.currentTimeMillis() + " : ****************");
                            return;
                        }
                        if (this.mCallBack != null) {
                            this.mCallBack.sendUpdateInfo((byte) 2, 0, result.replaceAll("\r|\n", ""));
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (result.contains(FU_RESULT_GENERIAL_FAILURE) || result.contains(FU_RESULT_NOT_FOUND) || result.contains(FU_RESULT_CRC_ERROR)) {
                    KLog.d(TAG, ":...");
                    this.mFuUpdateOpterState = changFuUpdateOpterState((byte) 4, false);
                    this.isExitUpdate = true;
                    runUpdateWithOpterState(this.mFuUpdateOpterState);
                    return;
                }
                int returnValue = byteDataExtractNum(readBuffer);
                KLog.e(TAG, ">>>> OTA rest: returnValue:" + returnValue);
                if (returnValue >= 0) {
                    if (returnValue <= this.mSendDataOffsetIdx) {
                        this.mResultDataOffsetIdx = returnValue;
                    }
                    if (this.isNewUpdateModle) {
                        this.mSendIdxMap.remove(Integer.valueOf(returnValue));
                        return;
                    }
                    return;
                }
                KLog.d(TAG, "....:...");
                this.mFuUpdateOpterState = changFuUpdateOpterState((byte) 4, false);
                this.isExitUpdate = true;
                runUpdateWithOpterState(this.mFuUpdateOpterState);
            }
        }
    }

    private boolean isReadBufferEnd(byte[] readBuffer) {
        KLog.e("ota", " read buffer length:" + readBuffer.length);
        if (readBuffer.length >= 2) {
            KLog.e("ota", " read buffer:" + ((int) readBuffer[readBuffer.length - 2]) + " " + ((int) readBuffer[readBuffer.length - 1]));
            if (readBuffer[readBuffer.length - 2] == 13 && readBuffer[readBuffer.length - 1] == 10) {
                return true;
            }
        }
        return false;
    }

    public static int myVersinStr2Int(String verStr) {
        int iIntValue = 0;
        String[] rs = verStr.split("\\.");
        try {
            if (rs.length == 4) {
                iIntValue = Integer.valueOf(String.format("%02d%02d%02d", Integer.valueOf(rs[1]), Integer.valueOf(rs[2]), Integer.valueOf(rs[3]))).intValue();
            } else {
                iIntValue = Integer.valueOf(verStr.replace(".", "").replace("V", "").replace("v", "")).intValue();
            }
        } catch (Exception e) {
            KLog.d("versionStr = " + verStr);
            KLog.d("rs = " + Arrays.toString(rs));
            e.printStackTrace();
        }
        return iIntValue;
    }

    public static int versinStr2Int(String verStr) {
        int iIntValue = 0;
        String[] rs = verStr.split("\\.");
        try {
            if (rs.length == 4) {
                iIntValue = Integer.valueOf(String.format("%02d%02d%02d", Integer.valueOf(rs[1]), Integer.valueOf(rs[2]), Integer.valueOf(rs[3]))).intValue();
            } else {
                iIntValue = Integer.valueOf(verStr.replaceAll(".", "").replaceAll("V", "").replaceAll("v", "")).intValue();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return iIntValue;
    }

    private boolean getIsNewUpdateModel(int resultVer) {
        return resultVer > versinStr2Int(FU_OLD_UPDATE_VERSION);
    }

    public int stringExtractNum(String str) {
        String str2 = str.trim();
        String str22 = "";
        if (str2 != null && !"".equals(str2)) {
            for (int i = 0; i < str2.length(); i++) {
                if (str2.charAt(i) >= '0' && str2.charAt(i) <= '9') {
                    str22 = str22 + str2.charAt(i);
                }
            }
        }
        if (str22.isEmpty()) {
            return -1;
        }
        return Integer.valueOf(str22).intValue();
    }

    public int byteDataExtractNum(byte[] data) {
        String str2 = "";
        if (data != null) {
            for (int i = 0; i < data.length; i++) {
                if (data[i] >= 48 && data[i] <= 57) {
                    str2 = str2 + String.format("%c", Byte.valueOf(data[i]));
                }
            }
        }
        if (str2.isEmpty()) {
            return 0;
        }
        return Integer.valueOf(str2).intValue();
    }

    public void getVersionStart(String pinCode, ControlDeviceCallBack callBack) {
        KLog.d(TAG, "getVersionStart pinCode:" + pinCode);
        this.isGetVersion = true;
        this.mPinCode = pinCode;
        this.mFuUpdateOpterState = (byte) 1;
        this.mCallBack = callBack;
        runUpdateWithOpterState(this.mFuUpdateOpterState);
    }

    public void firmwareUpdateStart(String pinCode, ControlDeviceCallBack callBack) {
        KLog.d(TAG, "firmwareUpdateStart pinCode:" + pinCode);
        this.isGetVersion = false;
        this.mPinCode = pinCode;
        this.mFuUpdateOpterState = (byte) 1;
        this.mFuUpdateOpterSendOtaState = (byte) 0;
        this.mCallBack = callBack;
        this.mSendDataOffsetIdx = 0L;
        this.mResultDataOffsetIdx = 0L;
        this.isExitUpdate = false;
        runUpdateWithOpterState(this.mFuUpdateOpterState);
    }

    public void firmwareUpdateStart(ControlDeviceCallBack callBack) {
        this.isGetVersion = false;
        this.mFuUpdateOpterState = (byte) 3;
        this.mFuUpdateOpterSendOtaState = (byte) 0;
        this.mCallBack = callBack;
        this.mSendDataOffsetIdx = 0L;
        this.mResultDataOffsetIdx = 0L;
        this.isExitUpdate = false;
        runUpdateWithOpterState(this.mFuUpdateOpterState);
    }

    public void firmwareUpdateExit() {
        KLog.d(TAG, "firmwareUpdateExit .....");
        this.isExitUpdate = true;
    }
}
