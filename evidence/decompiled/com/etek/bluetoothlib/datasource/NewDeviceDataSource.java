package com.etek.bluetoothlib.datasource;

import android.bluetooth.BluetoothDevice;
import android.util.Log;
import com.etek.bluetoothlib.util.StrUtils;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class NewDeviceDataSource {
    private static NewDeviceDataSource mSrcObj = null;
    private ArrayList<ExtBluetoothDevice> mExtBluetoothDevice = new ArrayList<>();
    private ArrayList<String> mScanMacAddr = new ArrayList<>();

    public class ExtBluetoothDevice {
        public BluetoothDevice bluetoothDevice;
        public Boolean isExistPinCode = getIsExistPinCodeFromScanRecord();
        public int rssi;
        public byte[] scanRecord;

        public ExtBluetoothDevice(BluetoothDevice bluetoothDevice, int rssi, byte[] scanRecord) {
            this.bluetoothDevice = bluetoothDevice;
            this.rssi = rssi;
            this.scanRecord = scanRecord;
        }

        public String getMacaddrFromScanRecord() {
            if (this.scanRecord != null) {
                int macStartIdx = 0;
                int i = 0;
                while (true) {
                    if (i >= this.scanRecord.length) {
                        break;
                    }
                    int len = this.scanRecord[i];
                    int i2 = i + 1;
                    if (i2 >= this.scanRecord.length || this.scanRecord[i2] == 0) {
                        break;
                    }
                    if ((this.scanRecord[i2] & 255) == 255) {
                        macStartIdx = i2 + 1;
                        break;
                    }
                    i = i2 + len;
                }
                if (macStartIdx != 0) {
                    byte[] _data = new byte[6];
                    int i3 = macStartIdx + 5;
                    int n = 0;
                    while (i3 >= macStartIdx) {
                        _data[n] = this.scanRecord[i3];
                        i3--;
                        n++;
                    }
                    return StrUtils.hexByte2MacString(_data);
                }
            }
            return null;
        }

        public String getNameFromScanRecord() {
            if (this.scanRecord != null) {
                int macStartIdx = 0;
                int i = 0;
                while (true) {
                    if (i >= this.scanRecord.length) {
                        break;
                    }
                    int len = this.scanRecord[i];
                    int i2 = i + 1;
                    if (i2 >= this.scanRecord.length || this.scanRecord[i2] == 0) {
                        break;
                    }
                    if ((this.scanRecord[i2] & 255) == 255) {
                        macStartIdx = i2 + 1;
                        break;
                    }
                    i = i2 + len;
                }
                if (macStartIdx != 0) {
                    int len2 = 0;
                    for (int i3 = macStartIdx + 6; i3 < this.scanRecord.length && this.scanRecord[i3] != 0; i3++) {
                        len2++;
                    }
                    if (len2 > 0) {
                        byte[] _data = new byte[len2];
                        int n = 0;
                        int i4 = macStartIdx + 6;
                        while (true) {
                            int n2 = n;
                            if (i4 < macStartIdx + 6 + len2) {
                                n = n2 + 1;
                                _data[n2] = this.scanRecord[i4];
                                i4++;
                            } else {
                                return new String(_data);
                            }
                        }
                    }
                }
            }
            return null;
        }

        public Boolean getIsExistPinCodeFromScanRecord() {
            if (this.scanRecord != null) {
                int macStartIdx = 0;
                int i = 0;
                while (true) {
                    if (i >= this.scanRecord.length) {
                        break;
                    }
                    int len = this.scanRecord[i];
                    int i2 = i + 1;
                    if (i2 >= this.scanRecord.length || this.scanRecord[i2] == 0) {
                        break;
                    }
                    if ((this.scanRecord[i2] & 255) == 255) {
                        macStartIdx = i2 + 1;
                        break;
                    }
                    i = i2 + len;
                }
                if (macStartIdx != 0) {
                    int len2 = 0;
                    for (int i3 = macStartIdx + 6; i3 < this.scanRecord.length && this.scanRecord[i3] != 0; i3++) {
                        len2++;
                    }
                    if (len2 > 0) {
                        int isPinCodeIdx = macStartIdx + 6 + len2 + 1;
                        Log.d("TESTTEST", "ispincode:" + StrUtils.hexByte2String(this.scanRecord));
                        if (isPinCodeIdx < this.scanRecord.length) {
                            Log.d("TESTTEST", "isPincode[" + isPinCodeIdx + "]: " + ((int) this.scanRecord[isPinCodeIdx]));
                            if (this.scanRecord[isPinCodeIdx] == 1) {
                                return true;
                            }
                        }
                    }
                }
            }
            return false;
        }
    }

    public int count() {
        return this.mExtBluetoothDevice.size();
    }

    public ExtBluetoothDevice itemAtIndex(int nIndex) {
        if (nIndex < this.mExtBluetoothDevice.size()) {
            return this.mExtBluetoothDevice.get(nIndex);
        }
        return null;
    }

    public ExtBluetoothDevice itemAtMacAddr(String macAddr) {
        for (ExtBluetoothDevice _bleDev : this.mExtBluetoothDevice) {
            if (_bleDev.bluetoothDevice != null && _bleDev.bluetoothDevice.getAddress().equalsIgnoreCase(macAddr)) {
                return _bleDev;
            }
        }
        return null;
    }

    public boolean contain(ExtBluetoothDevice newItem) {
        return this.mExtBluetoothDevice.contains(newItem);
    }

    public boolean contain(BluetoothDevice newItem) {
        for (ExtBluetoothDevice _bleDev : this.mExtBluetoothDevice) {
            if (_bleDev.bluetoothDevice == newItem || _bleDev.bluetoothDevice.getAddress().equalsIgnoreCase(newItem.getAddress())) {
                return true;
            }
        }
        return false;
    }

    public boolean contain(String macAddr) {
        for (ExtBluetoothDevice _bleDev : this.mExtBluetoothDevice) {
            if (_bleDev.bluetoothDevice.getAddress().equalsIgnoreCase(macAddr)) {
                return true;
            }
        }
        return false;
    }

    public boolean containFromScan(String macAddr) {
        Log.d("BleControl", " contain mac:" + macAddr + " size:" + this.mExtBluetoothDevice.size());
        for (String _macAddr : this.mScanMacAddr) {
            Log.d("BleControl", "mac:" + _macAddr + " == " + macAddr);
            if (_macAddr.equalsIgnoreCase(macAddr)) {
                return true;
            }
        }
        return false;
    }

    public void addItem(ExtBluetoothDevice newItem) {
        if (!this.mExtBluetoothDevice.contains(newItem)) {
            this.mScanMacAddr.add(newItem.bluetoothDevice.getAddress());
            this.mExtBluetoothDevice.add(newItem);
        }
    }

    public void addItem(BluetoothDevice newItem, int rssi, byte[] scanRecord) {
        if (!contain(newItem)) {
            this.mExtBluetoothDevice.add(new ExtBluetoothDevice(newItem, rssi, scanRecord));
            this.mScanMacAddr.add(newItem.getAddress());
            return;
        }
        for (ExtBluetoothDevice _bleDev : this.mExtBluetoothDevice) {
            if (_bleDev.bluetoothDevice == newItem || _bleDev.bluetoothDevice.getAddress().equalsIgnoreCase(newItem.getAddress())) {
                _bleDev.rssi = rssi;
                _bleDev.scanRecord = scanRecord;
                _bleDev.bluetoothDevice = newItem;
                _bleDev.isExistPinCode = _bleDev.getIsExistPinCodeFromScanRecord();
                return;
            }
        }
    }

    public void changItemRssi(BluetoothDevice item, int rssi, byte[] scanRecord) {
        for (ExtBluetoothDevice _bleDev : this.mExtBluetoothDevice) {
            if (_bleDev.bluetoothDevice == item || _bleDev.bluetoothDevice.getAddress().equalsIgnoreCase(item.getAddress())) {
                _bleDev.rssi = rssi;
                _bleDev.scanRecord = scanRecord;
                _bleDev.bluetoothDevice = item;
                _bleDev.isExistPinCode = _bleDev.getIsExistPinCodeFromScanRecord();
                return;
            }
        }
    }

    public void removeItem(ExtBluetoothDevice item) {
        if (!this.mExtBluetoothDevice.contains(item)) {
            this.mExtBluetoothDevice.remove(item);
        }
    }

    public void removeItem(BluetoothDevice item) {
        ExtBluetoothDevice device = null;
        Iterator<ExtBluetoothDevice> it = this.mExtBluetoothDevice.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            ExtBluetoothDevice _bleDev = it.next();
            if (_bleDev.bluetoothDevice == item) {
                device = _bleDev;
                break;
            }
        }
        if (device != null) {
            this.mExtBluetoothDevice.remove(device);
        }
    }

    public void removeItem(String macAddr) {
        ExtBluetoothDevice device = null;
        for (ExtBluetoothDevice d : this.mExtBluetoothDevice) {
            if (d.bluetoothDevice != null && macAddr.equalsIgnoreCase(d.bluetoothDevice.getAddress())) {
                device = d;
            }
        }
        if (device != null) {
            this.mExtBluetoothDevice.remove(device);
        }
    }

    public void clear() {
        Log.d("BleControl", " mExtBluetoothDevice.clear()....");
        this.mExtBluetoothDevice.clear();
    }

    public void clearScan() {
        Log.d("BleControl", " mScanMacAddr.clear()....");
        this.mScanMacAddr.clear();
    }

    public static NewDeviceDataSource defaultSrc() {
        if (mSrcObj == null) {
            mSrcObj = new NewDeviceDataSource();
        }
        return mSrcObj;
    }

    private NewDeviceDataSource() {
    }
}
