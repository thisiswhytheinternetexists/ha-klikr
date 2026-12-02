package com.etek.bluetoothlib.datasource;

import android.bluetooth.BluetoothGatt;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.XBluetoothGatt;
import com.etek.bluetoothlib.util.BleControl;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
public class GattDataSource {
    private static final int RUNTIME_BLUETOOTH_CONNECT_ING_TIME_OUT = 6;
    public static final int RUNTIME_BLUETOOTH_CONNECT_TICK_DEF = 60;
    public static final int RUNTIME_BLUETOOTH_CONNECT_TICK_NOT_RUN = -1;
    private static final int RUNTIME_BLUETOOTH_DISCONNECT_ING_TIME_OUT = 4;
    public static final byte RUNTIME_BLUETOOTH_MAX_CONNECT_COUNT = 3;
    private static final int RUNTIME_BLUETOOTH_TICK_TIME = 500;
    private static final String TAG = "MainService";
    private static GattDataSource mSrcObj = null;
    private ConcurrentHashMap<String, XBluetoothGatt> mGattMap = new ConcurrentHashMap<>();
    private Timer mTaskTickTimer = null;

    public int count() {
        return this.mGattMap.size();
    }

    public XBluetoothGatt itemFor(String macAddr) {
        try {
            XBluetoothGatt xBluetoothGatt = this.mGattMap.get(macAddr);
            return xBluetoothGatt;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public BluetoothGatt itemForCore(String macAddr) {
        try {
            XBluetoothGatt gat = this.mGattMap.get(macAddr);
            if (gat != null) {
                return gat.getGatt();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void addItem(String macAddr, XBluetoothGatt newItem) {
        this.mGattMap.put(macAddr, newItem);
    }

    public void addItem(String macAddr, XBluetoothGatt newItem, boolean isCountdown) {
        if (isCountdown) {
            newItem.setCountDownState(true, -1);
        } else {
            newItem.setCountDownState(false, -1);
        }
        newItem.setConnectionState(1);
        newItem.mConnOrDsconnIngTickTime = 0;
        this.mGattMap.put(macAddr, newItem);
    }

    public void removeItem(String macAddr) {
        XBluetoothGatt gat = this.mGattMap.get(macAddr);
        if (gat != null) {
            gat.onDestroyActionCheck();
        }
        this.mGattMap.remove(macAddr);
    }

    public void clear() {
        this.mGattMap.clear();
    }

    public Collection<XBluetoothGatt> allItems() {
        return this.mGattMap.values();
    }

    public static GattDataSource defaultSrc() {
        if (mSrcObj == null) {
            mSrcObj = new GattDataSource();
        }
        return mSrcObj;
    }

    public void startCountDown(XBluetoothGatt item) {
        if (item.mIsCountdown) {
            item.setCountDownState(true, 60);
        }
    }

    public void disconnectAll() {
        for (Map.Entry<String, XBluetoothGatt> entry : this.mGattMap.entrySet()) {
            Log.d(TAG, "disconnectAll addr:" + ((Object) entry.getKey()));
            XBluetoothGatt gatt = entry.getValue();
            gatt.getGatt().disconnect();
            try {
                Thread.sleep(30L);
                if (gatt.getGatt() != null) {
                    gatt.getGatt().close();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        clear();
    }

    public boolean isCountdownTimeUp(XBluetoothGatt item) {
        return item.mIsCountdown && item.getCountdownTick() == item.mDsconnectTickTime + 1;
    }

    public boolean isConnectCountOut(XBluetoothGatt item) {
        return item.mIsCountdown && item.getCountdownTick() == item.mDsconnectTickTime + 10;
    }

    public boolean isHaveConnectingGatt() {
        int count = 0;
        for (Map.Entry<String, XBluetoothGatt> entry : this.mGattMap.entrySet()) {
            XBluetoothGatt gatt = entry.getValue();
            if (gatt.isConnecting()) {
                count++;
                Log.d(TAG, "^^^^^^^^^^^^^^^^^^^ isHaveConnectingGatt  mac:" + ((Object) entry.getKey()) + " count:" + count);
            }
        }
        return count > 0;
    }

    public boolean disconnectConnectingGatt() {
        Iterator<Map.Entry<String, XBluetoothGatt>> it = this.mGattMap.entrySet().iterator();
        XBluetoothGatt maxGatt = null;
        while (it.hasNext()) {
            XBluetoothGatt gatt = it.next().getValue();
            if (gatt.isConnecting()) {
                maxGatt = gatt;
            }
        }
        Log.d(TAG, "disconnectConnectingGatt maxGatt:" + maxGatt);
        if (maxGatt == null) {
            return false;
        }
        Log.d(TAG, "disconnectConnectingGatt ******** disconnect mac:" + maxGatt.getGatt().getDevice().getAddress());
        maxGatt.setConnectionState(3);
        maxGatt.getGatt().disconnect();
        return true;
    }

    public String disconnectMaxTickTime() {
        XBluetoothGatt maxGatt = null;
        for (Map.Entry<String, XBluetoothGatt> entry : this.mGattMap.entrySet()) {
            Log.d(TAG, "disconnectMaxTickTime addr:" + ((Object) entry.getKey()));
            XBluetoothGatt gatt = entry.getValue();
            if (maxGatt == null) {
                maxGatt = gatt;
            } else if (gatt.mIsCountdown && maxGatt.getCountdownTick() < gatt.getCountdownTick()) {
                maxGatt = gatt;
            }
        }
        Log.d(TAG, "disconnectMaxTickTime maxGatt:" + maxGatt);
        if (maxGatt == null) {
            return null;
        }
        Log.d(TAG, "disconnectMaxTickTime maxGatt.getGatt().disconnect mac:" + maxGatt.getGatt().getDevice().getAddress() + " tick:" + maxGatt.getCountdownTick());
        String macAddr = maxGatt.getGatt().getDevice().getAddress();
        maxGatt.setConnectionState(3);
        maxGatt.getGatt().disconnect();
        maxGatt.mConnOrDsconnIngTickTime = 0;
        maxGatt.setmCountdownTick(maxGatt.mDsconnectTickTime + 10);
        return macAddr;
    }

    public boolean isConnectExceedMax() {
        Log.d(TAG, " *** isConnectExceedMax:" + count() + " RUNTIME_BLUETOOTH_MAX_CONNECT_COUNT:3");
        return count() >= 3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkCountdown() {
        for (Map.Entry<String, XBluetoothGatt> entry : this.mGattMap.entrySet()) {
            XBluetoothGatt gatt = entry.getValue();
            if (gatt.mIsCountdown) {
                if (gatt.getCountdownTickTimeUp()) {
                    Log.d(TAG, "!!!!!!!!!!!!!!!!!!!! checkCountdown addr:" + ((Object) entry.getKey()) + " countdown:" + gatt.getCountdownTick());
                    BleControl.disconnecttMac(entry.getKey());
                }
                gatt.setCountdownTickTimeInc();
            }
            if (gatt.isConnecting()) {
                gatt.mConnOrDsconnIngTickTime++;
                if (gatt.mConnOrDsconnIngTickTime >= 6) {
                    Log.d(TAG, "!!!!!!!!!!!!!!!!!!!! isConnecting checkCountdown addr:" + ((Object) entry.getKey()) + " mConnOrDsconnIngTickTime:" + gatt.mConnOrDsconnIngTickTime);
                    BleControl.closeMac(entry.getKey(), true);
                }
            } else if (gatt.isDisconnecting()) {
                gatt.mConnOrDsconnIngTickTime++;
                if (gatt.mConnOrDsconnIngTickTime >= 4) {
                    Log.d(TAG, "!!!!!!!!!!!!!!!!!!!! isDisconnecting  checkCountdown addr:" + ((Object) entry.getKey()) + " mConnOrDsconnIngTickTime:" + gatt.mConnOrDsconnIngTickTime);
                    BleControl.closeMac(entry.getKey(), false);
                }
            }
        }
    }

    public void setCountDownState(String macAddr, boolean isCountdown) {
        try {
            XBluetoothGatt gat = this.mGattMap.get(macAddr);
            if (gat != null) {
                if (isCountdown) {
                    gat.setCountDownState(true, 60);
                } else {
                    gat.setCountDownState(false, -1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private class TaskTickTimerTask extends TimerTask {
        private TaskTickTimerTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            GattDataSource.this.checkCountdown();
        }
    }

    public void startTaskSession() {
        if (this.mTaskTickTimer != null) {
            this.mTaskTickTimer.cancel();
            this.mTaskTickTimer = null;
        }
        this.mTaskTickTimer = new Timer();
        this.mTaskTickTimer.schedule(new TaskTickTimerTask(), 2000L, 500L);
    }

    public void stopTaskSession() {
        this.mTaskTickTimer.cancel();
        this.mTaskTickTimer = null;
    }
}
