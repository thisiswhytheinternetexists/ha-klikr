package com.vandenheste.klikr.update;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.BluetensShell;
import com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack;
import com.etek.bluetoothlib.bluetooth.CrcTest;
import com.etek.bluetoothlib.bluetooth.EnumCmd;
import com.etek.bluetoothlib.bluetooth.TBluetensFormat;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.StrUtils;
import com.etek.bluetoothlib.util.XByteFormat;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class IRUpdateUtils {
    private static final String TAG = "IRUpdateUtils";
    private static final byte UI_INFO_OTA_FAILED = 108;
    private static final byte UI_INFO_OTA_NONE = 104;
    private static final byte UI_INFO_OTA_OVER = 107;
    private static final byte UI_INFO_OTA_START = 105;
    private static final byte UI_INFO_OTA_WRITING = 106;
    private Context context;
    private byte[] filebuffer;
    private boolean isExitControl;
    private ControlDeviceCallBack mCallBack;
    private Boolean otaStart = false;
    private int filelength = 0;
    private int sendDataLlen = 0;
    private int BLE_SEND_LEN = 16;
    String fileName = "KlickR.bin";
    private int returnValue = -1;
    TBluetensFormat mBluetensFormat = new BluetensShell();

    public IRUpdateUtils(Context context) {
        this.context = context;
    }

    public void setCallBack(ControlDeviceCallBack mCallBack) {
        this.mCallBack = mCallBack;
    }

    public void setIsExitControl(boolean isExitControl) {
        this.isExitControl = isExitControl;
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
            Log.e(TAG, "发送 OTA 命令--1");
            String _value = "-s=" + this.filelength + " -c=" + (crcdata & 65535);
            sendSerialCmd(EnumCmd.COMMAND_OTA, _value);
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

    private void sendSerialCmd(EnumCmd cmd, String value) {
        switch (cmd) {
            case COMMAND_OTA:
                byte[] sendData = this.mBluetensFormat.getFormatData(EnumCmd.COMMAND_OTA, value);
                this.mCallBack.writeData(sendData);
                break;
        }
    }

    public void displayData(byte[] readBuffer) {
        if (isReadBufferEnd(readBuffer)) {
            String result = new String(readBuffer);
            KLog.d("result = " + result);
            KLog.d("result = " + StrUtils.hexByte2String(readBuffer));
            if (result.contains("0: ok")) {
                Log.e("ota", " COMMAND_OTA sendCmdState: readBuffer:" + new String(readBuffer));
                Log.e("ota", "收到OTA返回数据:" + new String(readBuffer));
                if (this.otaStart.booleanValue()) {
                    this.otaStart = false;
                    if (this.mCallBack != null) {
                        this.isExitControl = true;
                        this.mCallBack.sendUpdateInfo(UI_INFO_OTA_OVER, this.filelength, "数据发送完毕,等待设备重启....");
                        return;
                    }
                    return;
                }
                this.otaStart = true;
                irSendFile();
                if (this.mCallBack != null) {
                    this.mCallBack.sendUpdateInfo(UI_INFO_OTA_START, this.filelength, "升级已经开始,请耐心等待(约4min)....");
                    return;
                }
                return;
            }
            if (result.contains("generial failure")) {
                this.otaStart = false;
                if (this.mCallBack != null) {
                    this.isExitControl = true;
                    this.mCallBack.sendUpdateInfo(UI_INFO_OTA_FAILED, 0, "升级失败！！！！,请重试");
                    return;
                }
                return;
            }
            if (result.contains("v.")) {
                sendToIrCmd(this.fileName);
                return;
            }
            String value = new String(readBuffer).replaceAll("\r|\n", "");
            Log.e("ota", "收到OTA返回数据:" + value);
            try {
                this.returnValue = Integer.valueOf(value).intValue();
            } catch (Exception e) {
                this.otaStart = false;
                if (this.mCallBack != null) {
                    this.isExitControl = true;
                    this.mCallBack.sendUpdateInfo(UI_INFO_OTA_FAILED, 0, "升级失败！！！！,请重试(错误数据)");
                }
            }
        }
    }

    private boolean isReadBufferEnd(byte[] readBuffer) {
        Log.e("ota", " read buffer length:" + readBuffer.length);
        if (readBuffer.length >= 2) {
            Log.e("ota", " read buffer:" + ((int) readBuffer[readBuffer.length - 2]) + " " + ((int) readBuffer[readBuffer.length - 1]));
            if (readBuffer[readBuffer.length - 2] == 13 && readBuffer[readBuffer.length - 1] == 10) {
                return true;
            }
        }
        return false;
    }

    class SendRunnable implements Runnable {
        SendRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            IRUpdateUtils.this.otaSendFile(IRUpdateUtils.this.filebuffer);
        }
    }

    public void irSendFile() {
        if (this.filelength != 0 && this.filebuffer.length != 0) {
            new Thread(new SendRunnable()).start();
        }
    }

    public boolean otaSendFile(byte[] data) {
        if (this.mCallBack == null) {
            return false;
        }
        Log.e("ota", "otaSendFile begin...：");
        int _sendBlockLen = data.length % this.BLE_SEND_LEN == 0 ? data.length / this.BLE_SEND_LEN : (data.length / this.BLE_SEND_LEN) + 1;
        int block = 0;
        if (this.mCallBack != null && _sendBlockLen >= 5) {
            this.mCallBack.sendUpdateInfo((byte) 9, _sendBlockLen, null);
        }
        int fileLen = data.length;
        int sendLen = 0;
        byte[] _buffer = new byte[16];
        if (this.mCallBack != null) {
            this.mCallBack.sendUpdateInfo(UI_INFO_OTA_START, _sendBlockLen, "升级已经开始,请耐心等待....");
        }
        while (!this.isExitControl) {
            int _len = Math.min(fileLen - sendLen, this.BLE_SEND_LEN);
            if (_len < this.BLE_SEND_LEN) {
                _buffer = new byte[_len];
            }
            System.arraycopy(data, sendLen, _buffer, 0, _len);
            if (this.mCallBack != null) {
                int tmpIndex = block * 16;
                byte[] tmp = CrcTest.formatGetOtaPack(_buffer, tmpIndex);
                while (tmpIndex - this.returnValue > 48) {
                    SystemClock.sleep(10L);
                    if (!this.otaStart.booleanValue()) {
                        break;
                    }
                }
                this.mCallBack.writeData(tmp);
                sendLen += _len;
                int block2 = block + 1;
                Log.e(TAG, "sendindex = " + sendLen + "  mapIndex=" + tmpIndex + "  sendPart=" + block);
                if (block2 % 80 == 0 && this.mCallBack != null) {
                    this.mCallBack.sendUpdateInfo(UI_INFO_OTA_WRITING, block2, "正在升级：");
                }
                block = block2;
            }
            if (block >= _sendBlockLen) {
                if (this.mCallBack != null) {
                    this.isExitControl = true;
                    this.mCallBack.sendUpdateInfo(UI_INFO_OTA_OVER, _sendBlockLen, "数据发送完毕,等待设备重启....");
                }
                Log.e("ota", "otaSendFile send end...：");
                return true;
            }
        }
        this.isExitControl = false;
        if (this.mCallBack != null) {
            this.mCallBack.sendUpdateInfo((byte) 11, 0, null);
        }
        return false;
    }
}
