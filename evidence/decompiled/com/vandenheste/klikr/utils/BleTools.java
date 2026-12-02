package com.vandenheste.klikr.utils;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.XBluetoothGatt;
import com.etek.bluetoothlib.datasource.GattDataSource;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.uuid.CharacteristicUUID;
import com.etek.bluetoothlib.uuid.ServiceUUID;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public class BleTools {
    public static boolean writeOldUpdateData(String macAddr, byte[] data) {
        KLog.d("macAddr = " + macAddr);
        KLog.d("data = " + new String(data));
        return writeSrcDataDirectUpdateData(macAddr, data, 20);
    }

    public static boolean writeFirmwareUpdateData(String macAddr, byte[] data, int waitTime) {
        return writeSrcDataDirectUpdateData(macAddr, data, waitTime);
    }

    public static boolean writeSrcDataDirectUpdateData(String macAddr, byte[] data, int waitTime) {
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

    public static boolean writeSrcDataDirect(String macAddr, byte[] data, int waitTime) {
        if (data != null && data.length > 0) {
            GattDataSource mGattSrc = GattDataSource.defaultSrc();
            XBluetoothGatt gat = mGattSrc.itemFor(macAddr);
            BluetoothGatt gatt = mGattSrc.itemForCore(macAddr);
            try {
                BluetoothGattCharacteristic findCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK, CharacteristicUUID.BODY_TONER_WRITE);
                if (findCharacteristic != null) {
                    gat.writeDataDirect(findCharacteristic, data, 0);
                    return true;
                }
                return true;
            } catch (Exception e) {
                Log.e("BLT", e.toString());
                return true;
            }
        }
        return true;
    }

    public static void sendPin(Context context, String currDeviceMac) {
        String pinCode = PreferenceUtils.getPinCode(context);
        String pin = ">pin " + pinCode + "\r\n";
        KLog.d("pinCode = " + pinCode);
        writeOldUpdateData(currDeviceMac, pin.getBytes());
    }

    public static void sendPin(String currDeviceMac, String pinCode) {
        KLog.d("pinCode = " + pinCode);
        writeOldUpdateData(currDeviceMac, pinCode.getBytes());
    }
}
