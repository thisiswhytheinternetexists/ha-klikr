package com.etek.bluetoothlib.datasource;

import com.facebook.appevents.AppEventsConstants;
import java.util.ArrayList;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class DeviceRuntimeDataSource {
    public static final String BATTERY = "BATTERY";
    public static final String FW_VERSION = "FW_VERSION";
    public static final String MAC_ADDR = "MAC_ADDR";
    public static final String ON_CHARGING = "ON_CHARGING";
    public static final String ON_FINDING = "ON_FINDING";
    public static final String ON_MOVEING = "ON_MOVEING";
    public static final String ON_RESERVE_FINDING = "ON_RESERVE_FINDING";
    public static final String RSSI = "RSSI";
    public static final String SYNC_TIME = "SYNC_TIME";
    private static DeviceRuntimeDataSource mSrcObj = null;
    private ArrayList<HashMap<String, String>> mData = new ArrayList<>();

    public int count() {
        return this.mData.size();
    }

    public HashMap<String, String> itemAtIndex(int index) {
        if (index < this.mData.size()) {
            return this.mData.get(index);
        }
        return null;
    }

    public String getValue(String macAddr, String keyStr) {
        HashMap<String, String> mapItem = findItem(macAddr);
        return mapItem != null ? mapItem.get(keyStr) : "";
    }

    public int getIntValue(String macAddr, String keyStr) {
        String str;
        HashMap<String, String> mapItem = findItem(macAddr);
        if (mapItem == null || (str = mapItem.get(keyStr)) == null) {
            return 0;
        }
        return Integer.parseInt(str);
    }

    public boolean getBooleanValue(String macAddr, String keyStr) {
        String str;
        HashMap<String, String> mapItem = findItem(macAddr);
        return (mapItem == null || (str = mapItem.get(keyStr)) == null || !str.equals(AppEventsConstants.EVENT_PARAM_VALUE_YES)) ? false : true;
    }

    public void setValue(String macAddr, String keyStr, String strValue) {
        HashMap<String, String> mapItem = findItem(macAddr);
        if (mapItem != null) {
            mapItem.put(keyStr, strValue);
        }
    }

    public void addNewDevice(String macAddr) {
        if (!existDevice(macAddr)) {
            HashMap<String, String> newMap = new HashMap<>();
            newMap.put("MAC_ADDR", macAddr);
            genDefault(newMap);
            this.mData.add(newMap);
        }
    }

    public void removeDevice(String macAddr) {
        int nMax = this.mData.size();
        boolean bFind = false;
        int n = 0;
        while (true) {
            if (n >= nMax) {
                break;
            }
            HashMap<String, String> m = this.mData.get(n);
            String macAddrItem = m.get("MAC_ADDR");
            if (!macAddrItem.equalsIgnoreCase(macAddr)) {
                n++;
            } else {
                bFind = true;
                break;
            }
        }
        if (bFind) {
            this.mData.remove(n);
        }
    }

    public void clear() {
        this.mData.clear();
    }

    public boolean existDevice(String macAddr) {
        return findItem(macAddr) != null;
    }

    private HashMap<String, String> findItem(String macAddr) {
        HashMap<String, String> mapItem = null;
        for (HashMap<String, String> m : this.mData) {
            String macAddrItem = m.get("MAC_ADDR");
            if (macAddrItem.equalsIgnoreCase(macAddr)) {
                mapItem = m;
            }
        }
        return mapItem;
    }

    private void genDefault(HashMap<String, String> newMap) {
        newMap.put(BATTERY, "100");
        newMap.put("FW_VERSION", AppEventsConstants.EVENT_PARAM_VALUE_NO);
        newMap.put(RSSI, "-90");
        newMap.put(ON_FINDING, AppEventsConstants.EVENT_PARAM_VALUE_NO);
        newMap.put(ON_RESERVE_FINDING, AppEventsConstants.EVENT_PARAM_VALUE_NO);
        newMap.put(ON_MOVEING, AppEventsConstants.EVENT_PARAM_VALUE_NO);
        newMap.put(ON_CHARGING, AppEventsConstants.EVENT_PARAM_VALUE_NO);
    }

    public static DeviceRuntimeDataSource defaultSrc() {
        if (mSrcObj == null) {
            mSrcObj = new DeviceRuntimeDataSource();
        }
        return mSrcObj;
    }

    private DeviceRuntimeDataSource() {
    }
}
