package com.etek.bluetoothlib.datasource;

import com.facebook.appevents.AppEventsConstants;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class SystemConfigDataSource {
    public static final String FW_DEVICE_VERSION = "FW_VERSION";
    public static final String TY_ENABLED = "ENABLED";
    private static SystemConfigDataSource mSrcObj = null;
    private HashMap<String, String> mData = new HashMap<>();

    public String getValue(String keyStr) {
        return this.mData.get(keyStr);
    }

    public int getIntValue(String keyStr) {
        String str = this.mData.get(keyStr);
        if (str != null) {
            return Integer.parseInt(str);
        }
        return 0;
    }

    public boolean getBooleanValue(String keyStr) {
        String str = this.mData.get(keyStr);
        return str != null && str.equals(AppEventsConstants.EVENT_PARAM_VALUE_YES);
    }

    public void setValue(String keyStr, String strValue) {
        this.mData.put(keyStr, strValue);
    }

    private void genDefault(HashMap<String, String> newMap) {
        newMap.put("ENABLED", AppEventsConstants.EVENT_PARAM_VALUE_YES);
    }

    public static SystemConfigDataSource defaultSrc() {
        if (mSrcObj == null) {
            mSrcObj = new SystemConfigDataSource();
        }
        return mSrcObj;
    }

    private SystemConfigDataSource() {
        genDefault(this.mData);
    }
}
