package com.etek.bluetoothlib.bluetooth;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.os.Bundle;
import android.util.Log;
import com.etek.bluetoothlib.datasource.GattDataSource;
import com.etek.bluetoothlib.notify.ControlNotificationCenter;
import com.etek.bluetoothlib.observer.AckObserver;
import com.etek.bluetoothlib.uuid.CharacteristicUUID;
import com.etek.bluetoothlib.uuid.ServiceUUID;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public class BLTDeviceCommandConstants {
    public static final byte kCommandAck = 18;
    public static final byte kCommandBeginSendParaData = 11;
    public static final byte kCommandBeginSendParaDataResponse = 12;
    public static final byte kCommandDeviceDebugInfo = 32;
    public static final byte kCommandDevicePackError = 31;
    public static final byte kCommandDeviceParamDataTotalError = 30;
    public static final byte kCommandDeviceSendStopWorkingToApp = 28;
    public static final byte kCommandDeviceUploadIntensionLevel = 16;
    public static final byte kCommandEndSendParaDataResponse = 15;
    public static final byte kCommandOnOff = 9;
    public static final byte kCommandReadFlashSection = 48;
    public static final byte kCommandResponseAppCurrentStateInfo = 25;
    public static final byte kCommandResponseChooseDeviceSuccess = 4;
    public static final byte kCommandResponseReadFlashSection = 49;
    public static final byte kCommandResponseSyncFunction = 27;
    public static final byte kCommandResponseUpgradeError = 7;
    public static final byte kCommandResponseUpgradeSucess = 8;
    public static final byte kCommandResponseValidFlashCompleted = 51;
    public static final byte kCommandResponseVersion = 2;
    public static final byte kCommandSendAskDeviceCurrentStateInfo = 24;
    public static final byte kCommandSendChooseDeviceMode = 3;
    public static final byte kCommandSendGetDefaultMode = 20;
    public static final byte kCommandSendGetDefaultModeResponse = 21;
    public static final byte kCommandSendIntension = 10;
    public static final byte kCommandSendParaData = 13;
    public static final byte kCommandSendParaDataResponse = 14;
    public static final byte kCommandSendPointPlane = 17;
    public static final byte kCommandSendRedWhitePad = 26;
    public static final byte kCommandSendRepeat = 19;
    public static final byte kCommandSendSetDefaultMode = 22;
    public static final byte kCommandSendSetDefaultModeResponse = 23;
    public static final byte kCommandSendUpgradeDataPackage = 6;
    public static final byte kCommandSendUpgradeTotalInfo = 5;
    public static final byte kCommandSendVersionAsk = 1;
    public static final byte kCommandValidFlashCompleted = 50;
    public static final byte kPackHeader = 85;
    private static long sendingTimeoutRecord = 0;

    public static boolean write(String macAddr, byte[] data, int location, int length, byte ack) {
        if (-1 != ack) {
            AckObserver.defaultObserver().genNewAckObjserver(macAddr, data, location, length, ack);
        }
        AckObserver.defaultObserver().storeLatestSendingData(macAddr, data, location, length);
        Bundle bundle = new Bundle();
        byte[] formatedData = new byte[length + 4];
        formatCommand(data, location, length, formatedData);
        bundle.putByteArray("data", formatedData);
        ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
        ctlNotifyCenter.notify(162, 0, 0, macAddr, bundle);
        return true;
    }

    public static boolean writeOldUpdateData(String macAddr, byte[] data, int location, int length, byte ack) {
        if (-1 != ack) {
            AckObserver.defaultObserver().genNewAckObjserver(macAddr, data, location, length, ack);
        }
        AckObserver.defaultObserver().storeLatestSendingData(macAddr, data, location, length);
        byte[] formatedData = new byte[length + 4];
        formatCommand(data, location, length, formatedData);
        writeSrcDataDirectUpdateData(macAddr, formatedData, 30);
        return true;
    }

    public static boolean writeOldCmdDirect(String macAddr, byte[] data, int location, int length, byte ack) {
        if (-1 != ack) {
            AckObserver.defaultObserver().genNewAckObjserver(macAddr, data, location, length, ack);
        }
        AckObserver.defaultObserver().storeLatestSendingData(macAddr, data, location, length);
        byte[] formatedData = new byte[length + 4];
        formatCommand(data, location, length, formatedData);
        writeSrcDataDirect(macAddr, formatedData, 0);
        return true;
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

    public static boolean writeSrcDataDirect(String macAddr, byte[] data, int waitTime) {
        if (data != null && data.length > 0) {
            if (System.currentTimeMillis() - sendingTimeoutRecord < waitTime) {
                return false;
            }
            GattDataSource mGattSrc = GattDataSource.defaultSrc();
            XBluetoothGatt gat = mGattSrc.itemFor(macAddr);
            BluetoothGatt gatt = mGattSrc.itemForCore(macAddr);
            try {
                BluetoothGattCharacteristic findCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK, CharacteristicUUID.BODY_TONER_WRITE);
                if (findCharacteristic != null) {
                    gat.writeDataDirect(findCharacteristic, data, 0);
                }
            } catch (Exception e) {
                Log.e("BLT", e.toString());
            }
        }
        sendingTimeoutRecord = System.currentTimeMillis();
        return true;
    }

    public static boolean writeSrcDataDirectUpdateData(String macAddr, byte[] data, int waitTime) {
        if (data != null && data.length > 0) {
            GattDataSource mGattSrc = GattDataSource.defaultSrc();
            XBluetoothGatt gat = mGattSrc.itemFor(macAddr);
            BluetoothGatt gatt = mGattSrc.itemForCore(macAddr);
            try {
                BluetoothGattCharacteristic findCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK, CharacteristicUUID.BODY_TONER_WRITE);
                if (findCharacteristic != null) {
                    gat.writeDataDirect(findCharacteristic, data, waitTime);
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

    private static final BluetoothGattCharacteristic getCharacteristicByUuid(BluetoothGatt gatt, UUID serviceUuid, UUID characteristicUuid) {
        BluetoothGattService service = gatt.getService(serviceUuid);
        if (service == null) {
            return null;
        }
        BluetoothGattCharacteristic characteristic = service.getCharacteristic(characteristicUuid);
        return characteristic;
    }

    public static void pushReceived() {
    }

    public static byte btCrc(byte[] src, int pos, int len) {
        int nMax = pos + len;
        byte crc = 0;
        for (int n = pos; n < nMax; n++) {
            crc = (byte) (src[n] + crc);
        }
        return (byte) ((crc ^ (-1)) + 1);
    }

    private static void formatCommand(byte[] src, int location, int length, byte[] out) {
        out[0] = 85;
        out[1] = (byte) length;
        out[2] = (byte) (length >> 8);
        System.arraycopy(src, location, out, 3, length);
        out[length + 3] = btCrc(out, 1, length + 2);
    }
}
