package com.etek.bluetoothlib.util;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.os.Bundle;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.XBluetoothGatt;
import com.etek.bluetoothlib.datasource.GattDataSource;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ControlNotificationCenter;
import com.etek.bluetoothlib.notify.ControlNotify;
import com.etek.bluetoothlib.uuid.CharacteristicUUID;
import com.etek.bluetoothlib.uuid.ServiceUUID;
import com.etek.bluetoothlib.xlib.XLog;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public class BleControl {
    private static final String TAG = "BleControl";
    private static BluetoothAdapter mBluetoothAdapter = null;

    public static void doDiscovery() {
        XLog.d(TAG, "doDiscovery()");
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(160, 1, 0);
    }

    public static void stopDiscovery() {
        XLog.d(TAG, "stopDiscovery()");
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(160, 0, 0);
    }

    public static void connectMac(String macAddr) {
        KLog.d("connectMac() :" + macAddr);
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(161, 1, 1, macAddr);
    }

    public static void connectMac(String macAddr, boolean isCountdown) {
        KLog.d("connectMac() :" + macAddr + " isCountdown:" + isCountdown);
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        int arg2 = 0;
        if (isCountdown) {
            arg2 = 1;
        }
        ctlNotifyCenter.notify(161, 1, arg2, macAddr);
    }

    public static void disconnecttMac(String macAddr) {
        XLog.d(TAG, "disconnecttMac() = " + macAddr);
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(161, 0, 0, macAddr);
    }

    public static void closeMac(String macAddr, boolean isReconnection) {
        XLog.d(TAG, "closeMac() = " + macAddr);
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        int arg1 = 0;
        if (isReconnection) {
            arg1 = 1;
        }
        ctlNotifyCenter.notify(ControlNotify.CTL_NOTIFY_CLOSE_BLE, arg1, 0, macAddr);
    }

    public static void disconnecttMacAll() {
        XLog.d(TAG, "disconnecttMac() ");
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(161, 2, 0, null);
    }

    public static void setConnectMacState(String macAddr, boolean isCountdown) {
        KLog.d(TAG, "setConnectMacState() ");
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        int arg2 = 0;
        if (isCountdown) {
            arg2 = 1;
        }
        ctlNotifyCenter.notify(161, 3, arg2, macAddr);
    }

    public static boolean isConnectMac(String macAddr) {
        BluetoothGatt gatt;
        GattDataSource mGattSrc = GattDataSource.defaultSrc();
        XBluetoothGatt gat = mGattSrc.itemFor(macAddr);
        XLog.v(TAG, "isConnectMac macAddr:" + macAddr + " gat:" + gat);
        if (gat == null || (gatt = mGattSrc.itemForCore(macAddr)) == null) {
            return false;
        }
        BluetoothDevice _dev = gatt.getDevice();
        if (_dev != null) {
            XLog.v(TAG, "isConnectMac macAddr:" + macAddr + " isConnected:" + gat.isConnected());
        }
        gat.setCountdownTickTimeZero();
        return gat.isConnected();
    }

    public static boolean writeSrcData(String macAddr, byte[] data) {
        if (data == null || data.length <= 0) {
            return false;
        }
        Bundle bundle = new Bundle();
        bundle.putByteArray("data", data);
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(162, 0, 0, macAddr, bundle);
        return true;
    }

    public static void setBluetoothAdapter(BluetoothAdapter bluetoothAdapter) {
        mBluetoothAdapter = bluetoothAdapter;
    }

    public static boolean checkBluetoothDeviceIsRemote(String address) {
        if (mBluetoothAdapter != null && NewDeviceDataSource.defaultSrc().containFromScan(address)) {
            Log.d(TAG, "checkBluetoothDeviceIsRemote is true...");
            return true;
        }
        Log.d(TAG, "checkBluetoothDeviceIsRemote is false...");
        return false;
    }

    public static boolean writeSrcDataDirectWithMsg(String macAddr, byte[] data, int waitTime) {
        if (data != null && data.length > 0) {
            GattDataSource mGattSrc = GattDataSource.defaultSrc();
            XBluetoothGatt gat = mGattSrc.itemFor(macAddr);
            BluetoothGatt gatt = mGattSrc.itemForCore(macAddr);
            if (gat == null) {
                return false;
            }
            gat.setCountdownTickTimeZero();
            try {
                BluetoothGattCharacteristic findCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK, CharacteristicUUID.BODY_TONER_WRITE);
                if (findCharacteristic != null) {
                    gat.writeDataDirect(findCharacteristic, data, waitTime);
                }
            } catch (Exception e) {
                Log.e("BLT", e.toString());
            }
        }
        return true;
    }

    private static final BluetoothGattCharacteristic getCharacteristicByUuid(BluetoothGatt gatt, UUID serviceUuid, UUID characteristicUuid) {
        BluetoothGattService service = gatt.getService(serviceUuid);
        if (service == null) {
            return null;
        }
        BluetoothGattCharacteristic characteristic = service.getCharacteristic(characteristicUuid);
        return characteristic;
    }
}
