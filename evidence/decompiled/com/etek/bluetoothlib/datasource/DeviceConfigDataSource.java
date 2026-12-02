package com.etek.bluetoothlib.datasource;

import android.util.Log;
import com.facebook.appevents.AppEventsConstants;
import java.util.ArrayList;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class DeviceConfigDataSource {
    public static final String DEVICE_ENABLE = "ENABLED";
    public static final String DEVICE_MAC_ADDR = "MAC_ADDR";
    public static final String DEVICE_NAME = "NAME";
    public static final String DEVICE_TAG = "TAG";
    private static DeviceConfigDataSource mSrcObj = null;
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

    public void clear() {
        this.mData.clear();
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
            Log.v("setValue", "" + keyStr + ":" + strValue);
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
        newMap.put(DEVICE_TAG, AppEventsConstants.EVENT_PARAM_VALUE_NO);
        newMap.put(DEVICE_NAME, "New Device");
        newMap.put("ENABLED", AppEventsConstants.EVENT_PARAM_VALUE_YES);
    }

    public static DeviceConfigDataSource defaultSrc() {
        if (mSrcObj == null) {
            mSrcObj = new DeviceConfigDataSource();
        }
        return mSrcObj;
    }

    private DeviceConfigDataSource() {
    }
}
