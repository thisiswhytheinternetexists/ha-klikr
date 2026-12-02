package com.etek.bluetoothlib.bluetooth;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.os.SystemClock;
import android.util.Log;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.StrUtils;
import com.etek.bluetoothlib.xlib.XData;
import com.etek.bluetoothlib.xlib.XLog;
import java.util.LinkedList;
import java.util.Queue;

/* JADX INFO: loaded from: classes.dex */
public class XBluetoothGatt {
    private static final int HIGH_SPEED_WRITE_SIZE = 20;
    private static final int INIT_WRITE_SIZE = 20;
    private static final long LIMIT_SEND_BYTES_FORCE_SLEEP = 100;
    private static final int LIMIT_WRITE_SPEED = 68;
    private static final int LOW_SPEED_WRITE_SIZE = 80;
    private static final int MAX_CHECK_SPEED_COUNT = 16;
    private static final long SENDING_TIMEOUT = 30000;
    private static final String TAG = "XBluetoothGatt";
    private static boolean bOnAction = false;
    private static long sendingTimeoutRecord = System.currentTimeMillis();
    private BluetoothGatt gattMain;
    private int mCountdownTickTime;
    private Queue<BluetoothGattDescriptor> mDescriptionWriterQueue;
    public int mDsconnectTickTime;
    public boolean mIsCountdown;
    private Queue<BluetoothGattCharacteristic> readerQueue;
    private Queue<XData> writerDataQueue;
    private Queue<BluetoothGattCharacteristic> writerQueue;
    private boolean isDirectModel = false;
    private int BEST_WRITE_SIZE = 20;
    private int nConnectionState = 0;
    private boolean bSelfAction = false;
    private long mWriteBeginAt = 0;
    private long mWriteResponseAt = 0;
    private long mSpeed = 0;
    private long mSpeedCheckCount = 0;
    private boolean mSpeedAlreadyFixed = false;
    private long mSendBytesCount = 0;
    public int mConnOrDsconnIngTickTime = 0;
    private long totalPack = 0;
    private long sendingTimeoutRecord2 = 0;

    public void setCountdownTickTimeZero() {
        this.mCountdownTickTime = 0;
    }

    public void setCountdownTickTimeInc() {
        if (this.mCountdownTickTime <= this.mDsconnectTickTime) {
            this.mCountdownTickTime++;
        }
    }

    public int getCountdownTick() {
        return this.mCountdownTickTime;
    }

    public void setmCountdownTick(int tickTime) {
        this.mCountdownTickTime = tickTime;
    }

    public boolean getCountdownTickTimeUp() {
        return this.mIsCountdown && this.mCountdownTickTime == this.mDsconnectTickTime;
    }

    public void setCountDownState(boolean isCountdown, int dsconnectTickTime) {
        this.mIsCountdown = isCountdown;
        this.mDsconnectTickTime = dsconnectTickTime;
        this.mCountdownTickTime = 0;
    }

    public XBluetoothGatt(BluetoothGatt gatt) {
        this.gattMain = null;
        this.readerQueue = null;
        this.writerQueue = null;
        this.writerDataQueue = null;
        this.mDescriptionWriterQueue = null;
        this.gattMain = gatt;
        this.readerQueue = new LinkedList();
        this.writerQueue = new LinkedList();
        this.writerDataQueue = new LinkedList();
        this.mDescriptionWriterQueue = new LinkedList();
    }

    public final BluetoothGatt getGatt() {
        return this.gattMain;
    }

    public boolean isConnected() {
        return 2 == this.nConnectionState;
    }

    public boolean isConnecting() {
        return 1 == this.nConnectionState;
    }

    public boolean isDisconnecting() {
        return 3 == this.nConnectionState;
    }

    public boolean isDisconnected() {
        return this.nConnectionState == 0;
    }

    public void setConnectionState(int nNewState) {
        this.nConnectionState = nNewState;
        if (2 == nNewState) {
            clearAll();
        }
    }

    public int getConnectionState() {
        return this.nConnectionState;
    }

    public void descriptorRequest(BluetoothGattDescriptor desc) {
        if (isConnected()) {
            this.mDescriptionWriterQueue.add(desc);
        }
    }

    public void readRequest(BluetoothGattCharacteristic characteristic) {
        if (!this.readerQueue.contains(characteristic) && isConnected()) {
            this.readerQueue.add(characteristic);
        }
    }

    public void writeRequest(BluetoothGattCharacteristic characteristic, XData data) {
        if (isConnected()) {
            this.writerQueue.add(characteristic);
            this.writerDataQueue.add(data);
        }
    }

    public void onDescriptorWriteResult(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        bOnAction = false;
        this.bSelfAction = false;
        doReadWriteAction(true, false);
    }

    public void onReadResult(BluetoothGattCharacteristic characteristic, int status) {
        this.readerQueue.remove();
        this.mSendBytesCount = 0L;
        bOnAction = false;
        this.bSelfAction = false;
        doReadWriteAction(false, false);
    }

    public void onWriteResult(BluetoothGattCharacteristic characteristic, int status) {
        bOnAction = false;
        this.bSelfAction = false;
        doReadWriteAction(true, status != 0);
    }

    public void onTimeoutCheckTick() {
        doReadWriteAction(true, false);
    }

    public void onDestroyActionCheck() {
        if (this.bSelfAction) {
            bOnAction = false;
        }
    }

    private void doReadWriteAction(boolean bPrefreRead, boolean bRewrite) {
        if (2 == this.nConnectionState) {
            if (!bOnAction || System.currentTimeMillis() - sendingTimeoutRecord >= SENDING_TIMEOUT) {
                boolean b = doWrite(bRewrite);
                if (!b) {
                    b = doRead();
                }
                bOnAction = b;
                this.bSelfAction = bOnAction;
                sendingTimeoutRecord = System.currentTimeMillis();
            }
        }
    }

    private boolean doRead() {
        if (this.readerQueue.size() <= 0) {
            return false;
        }
        XLog.v(TAG, "doRead()");
        BluetoothGattCharacteristic charac = this.readerQueue.peek();
        if (charac != null) {
            return this.gattMain.readCharacteristic(charac);
        }
        XLog.v(TAG, "null ");
        this.readerQueue.remove();
        return false;
    }

    private boolean doWrite(boolean bRewrite) {
        if (this.writerQueue.size() <= 0 || this.writerDataQueue.size() <= 0) {
            return false;
        }
        setCountdownTickTimeZero();
        BluetoothGattCharacteristic charac = this.writerQueue.peek();
        XData data = this.writerDataQueue.peek();
        if (charac != null && data != null) {
            if (data.length() > 0) {
                int nLeftSize = (int) data.length();
                XLog.i(TAG, "nLeftSize=" + nLeftSize);
                if (nLeftSize > this.BEST_WRITE_SIZE) {
                    nLeftSize = this.BEST_WRITE_SIZE;
                }
                byte[] writeData = data.subData(0, nLeftSize);
                charac.setValue(writeData);
                this.mWriteBeginAt = System.currentTimeMillis();
                boolean b = this.gattMain.writeCharacteristic(charac);
                int a = 0;
                while (!b) {
                    a++;
                    if (a > 20) {
                        break;
                    }
                    SystemClock.sleep(20L);
                    XLog.e(TAG, "Write fail!");
                    b = this.gattMain.writeCharacteristic(charac);
                }
                if (b) {
                    data.replace(0, nLeftSize, null);
                }
                return b;
            }
            this.writerQueue.remove();
            this.writerDataQueue.remove();
            BluetoothGattCharacteristic charac2 = this.writerQueue.peek();
            XData data2 = this.writerDataQueue.peek();
            if (charac2 != null && data2 != null && data2.length() > 0) {
                int nLeftSize2 = (int) data2.length();
                XLog.i(TAG, "nLeftSize=" + nLeftSize2);
                if (nLeftSize2 > this.BEST_WRITE_SIZE) {
                    nLeftSize2 = this.BEST_WRITE_SIZE;
                }
                byte[] writeData2 = data2.subData(0, nLeftSize2);
                charac2.setValue(writeData2);
                this.mWriteBeginAt = System.currentTimeMillis();
                boolean b2 = this.gattMain.writeCharacteristic(charac2);
                int a2 = 0;
                while (!b2) {
                    a2++;
                    if (a2 > 20) {
                        break;
                    }
                    SystemClock.sleep(20L);
                    XLog.e(TAG, "Write fail!");
                    b2 = this.gattMain.writeCharacteristic(charac2);
                }
                if (b2) {
                    data2.replace(0, nLeftSize2, null);
                }
                return b2;
            }
        }
        return false;
    }

    private boolean doDescriptorWrite() {
        XLog.v(TAG, "doDescriptorWrite{");
        if (this.mDescriptionWriterQueue.size() <= 0) {
            return false;
        }
        XLog.v(TAG, "doDescriptorWrite}");
        BluetoothGattDescriptor desc = this.mDescriptionWriterQueue.peek();
        if (desc != null) {
            return this.gattMain.writeDescriptor(desc);
        }
        this.mDescriptionWriterQueue.remove();
        return false;
    }

    public void clearAll() {
        if (this.readerQueue != null) {
            this.readerQueue.clear();
        }
        if (this.writerQueue != null) {
            this.writerQueue.clear();
        }
        if (this.writerDataQueue != null) {
            this.writerDataQueue.clear();
        }
        if (this.mDescriptionWriterQueue != null) {
            this.mDescriptionWriterQueue.clear();
        }
        this.bSelfAction = true;
        bOnAction = false;
    }

    public void doSpeedTestOnWriteOver() {
        if (!this.mSpeedAlreadyFixed) {
            this.mWriteResponseAt = System.currentTimeMillis();
            long curSpeed = this.mWriteResponseAt - this.mWriteBeginAt;
            this.mSpeed = (this.mSpeed + curSpeed) / 2;
            this.mSpeedCheckCount++;
            if (this.mSpeedCheckCount >= 16) {
                if (this.mSpeed < 68) {
                    this.BEST_WRITE_SIZE = 20;
                } else {
                    this.BEST_WRITE_SIZE = 80;
                }
                XLog.e(TAG, "Do the Write Speed check:" + this.BEST_WRITE_SIZE);
                this.mSpeedAlreadyFixed = true;
            }
            XLog.e(TAG, "Speed=" + curSpeed + "," + this.mSpeed);
        }
    }

    public boolean writeDataDirect(BluetoothGattCharacteristic characteristic, byte[] data, int packWaitTime) {
        int _minLen;
        int n = 0;
        boolean b = false;
        int _countSleep = 0;
        if (!this.isDirectModel) {
            this.isDirectModel = true;
        }
        if (data.length == 1 && data[0] == 63) {
            com.etek.bluetoothlib.util.BodyTonerCmdFormater.isShellAskSync = true;
        }
        Log.d(TAG, "writeDataDirect data: " + StrUtils.hexByte2String(data) + " currentTime:" + System.currentTimeMillis());
        while (n < data.length) {
            KLog.d(TAG, "writeDataDirect waitTime:" + packWaitTime + " dectime:" + (System.currentTimeMillis() - this.sendingTimeoutRecord2));
            if (System.currentTimeMillis() - this.sendingTimeoutRecord2 < packWaitTime) {
                Log.d(TAG, "writeDataDirect _countSleep:" + _countSleep);
                SystemClock.sleep(10L);
                _countSleep++;
            } else {
                if (data.length - n > 20) {
                    _minLen = 20;
                } else {
                    _minLen = data.length - n;
                }
                byte[] writeData = new byte[_minLen];
                System.arraycopy(data, n, writeData, 0, _minLen);
                StringBuilder sbAppend = new StringBuilder().append("writeDataDirect  n:").append(n).append(" _minLen:").append(_minLen).append(" totalPack:");
                long j = this.totalPack;
                this.totalPack = 1 + j;
                KLog.d(sbAppend.append(j).toString());
                characteristic.setValue(writeData);
                characteristic.setWriteType(1);
                b = this.gattMain.writeCharacteristic(characteristic);
                int _count = 0;
                while (!b) {
                    XLog.e(TAG, "Write fail!");
                    SystemClock.sleep(15L);
                    b = this.gattMain.writeCharacteristic(characteristic);
                    _count++;
                    if (_count >= 20) {
                        break;
                    }
                }
                n += _minLen;
                _countSleep = 0;
                this.sendingTimeoutRecord2 = System.currentTimeMillis();
            }
        }
        return b;
    }
}
