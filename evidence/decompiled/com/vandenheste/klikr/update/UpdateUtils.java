package com.vandenheste.klikr.update;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.ControlDeviceCallBack;
import com.etek.bluetoothlib.bluetooth.CrcTest;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.XByteFormat;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class UpdateUtils {
    private static final int BLE_SEND_LEN = 16;
    private static final byte UI_INFO_OTA_FAILED = 108;
    private static final byte UI_INFO_OTA_NONE = 104;
    private static final byte UI_INFO_OTA_OVER = 107;
    private static final byte UI_INFO_OTA_START = 105;
    private static final byte UI_INFO_OTA_WRITING = 106;
    private Context context;
    private ControlDeviceCallBack deviceCallBack;
    private byte[] filebuffer;
    private int filelength;
    private Handler handler;
    private ArrayList<SendFileThread> list;
    private final String TAG = "UpdatePresenter";
    private int returnValue = -1;
    private Boolean otaStart = false;
    String fileName = "KlickR.bin";

    public Boolean getOtaStart() {
        return this.otaStart;
    }

    public void setOtaStart(Boolean otaStart) {
        this.otaStart = otaStart;
    }

    public UpdateUtils(Context context) {
        this.handler = null;
        this.context = context;
        HandlerThread handlerThread = new HandlerThread("leochin.com");
        handlerThread.start();
        this.handler = new Handler(handlerThread.getLooper());
        this.list = new ArrayList<>();
    }

    public int getReturnValue() {
        return this.returnValue;
    }

    public void setReturnValue(int returnValue) {
        this.returnValue = returnValue;
    }

    public void setControlDeviceCallBack(ControlDeviceCallBack deviceCallBack) {
        this.deviceCallBack = deviceCallBack;
    }

    public boolean sendToIrCmd(String fileName, String macAddr) {
        InputStream is;
        boolean z = false;
        try {
            if (this.context == null) {
                return false;
            }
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
            Log.e("UpdatePresenter", "发送 OTA 命令--1");
            String _value = ">ota -s=" + this.filelength + " -c=" + (crcdata & 65535) + "\r\n";
            Log.d("UpdatePresenter", "deviceCallBack = " + this.deviceCallBack);
            this.deviceCallBack.writeData(_value.getBytes());
            Log.e("UpdatePresenter", "发送 OTA 命令完毕--2");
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

    /* JADX INFO: Access modifiers changed from: private */
    public void sleep(int time) {
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void printForTest(byte[] input) {
        StringBuffer sb = new StringBuffer();
        sb.append("printForTest:");
        for (byte b : input) {
            sb.append(String.format("%02X ", Byte.valueOf(b)));
        }
        KLog.d(sb.toString());
    }

    public void startUpdate() {
        this.handler.post(createUpdateRunable());
    }

    private SendFileThread createUpdateRunable() {
        SendFileThread fileThread = new SendFileThread();
        this.list.add(fileThread);
        return fileThread;
    }

    public class SendFileThread implements Runnable {
        public boolean isExitControl = false;

        public SendFileThread() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (UpdateUtils.this.filebuffer != null) {
                otaSendFile(UpdateUtils.this.filebuffer);
            }
        }

        private boolean otaSendFile(byte[] data) {
            if (UpdateUtils.this.deviceCallBack == null) {
                return false;
            }
            KLog.d("otaSendFile begin...：");
            int _sendBlockLen = data.length % 16 == 0 ? data.length / 16 : (data.length / 16) + 1;
            int block = 0;
            int fileLen = data.length;
            int sendLen = 0;
            byte[] _buffer = new byte[16];
            if (UpdateUtils.this.deviceCallBack != null) {
                UpdateUtils.this.deviceCallBack.sendUpdateInfo(UpdateUtils.UI_INFO_OTA_START, _sendBlockLen, "升级已经开始,请耐心等待");
            }
            UpdateUtils.this.sleep(1000);
            while (!this.isExitControl) {
                int _len = Math.min(fileLen - sendLen, 16);
                if (_len < 16) {
                    _buffer = new byte[_len];
                }
                System.arraycopy(data, sendLen, _buffer, 0, _len);
                if (UpdateUtils.this.deviceCallBack != null) {
                    int tmpIndex = block * 16;
                    byte[] tmp = CrcTest.formatGetOtaPack(_buffer, tmpIndex);
                    Log.e("UpdatePresenter", "20位的重构数据：");
                    UpdateUtils.this.printForTest(tmp);
                    while (tmpIndex - UpdateUtils.this.returnValue > 48) {
                        Log.i("ota", "(tmpIndex - returnValue)/16=" + ((tmpIndex - UpdateUtils.this.returnValue) / 16));
                        SystemClock.sleep(5L);
                        if (!UpdateUtils.this.otaStart.booleanValue()) {
                            break;
                        }
                    }
                    UpdateUtils.this.deviceCallBack.writeData(tmp);
                    sendLen += _len;
                    int block2 = block + 1;
                    Log.e("UpdatePresenter", "sendindex = " + sendLen + "  mapIndex=" + tmpIndex + "  sendPart=" + block);
                    if (block2 % 80 == 0 && UpdateUtils.this.deviceCallBack != null) {
                        UpdateUtils.this.deviceCallBack.sendUpdateInfo(UpdateUtils.UI_INFO_OTA_WRITING, block2, "正在升级：");
                    }
                    block = block2;
                }
                if (block >= _sendBlockLen) {
                    if (UpdateUtils.this.deviceCallBack != null) {
                        UpdateUtils.this.deviceCallBack.sendUpdateInfo(UpdateUtils.UI_INFO_OTA_OVER, _sendBlockLen, "数据发送完毕,等待设备重启....");
                    }
                    KLog.d("otaSendFile send end...：");
                    return true;
                }
            }
            this.isExitControl = false;
            if (UpdateUtils.this.deviceCallBack != null) {
                UpdateUtils.this.deviceCallBack.sendUpdateInfo((byte) 11, 0, null);
            }
            Log.d("UpdatePresenter", "isExitControl");
            return false;
        }
    }

    public void setIsExitControl() {
        int i = 0;
        while (this.list.size() > 0) {
            SendFileThread fileThread = this.list.get(i);
            fileThread.isExitControl = true;
            this.handler.removeCallbacks(fileThread);
            this.list.remove(i);
            i = (i - 1) + 1;
        }
    }
}
