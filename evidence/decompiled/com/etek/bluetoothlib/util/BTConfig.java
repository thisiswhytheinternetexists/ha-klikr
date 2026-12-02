package com.etek.bluetoothlib.util;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes.dex */
public class BTConfig {
    public static final int CONFIG_TYPE_INTENSION = 1;
    public static final int CONFIG_TYPE_MODE = 6;
    public static final int CONFIG_TYPE_MODE_CATGORY = 7;
    public static final int CONFIG_TYPE_PAD = 2;
    public static final int CONFIG_TYPE_PLANE_POINT = 4;
    public static final int CONFIG_TYPE_REPEAT = 5;
    public static final int CONFIG_TYPE_STRONG_GENTLE = 3;
    private static final String GENTLE_STRONG_KEY = "gentle";
    private static final String INTENSION_KEY = "intension";
    private static final String PARAM_CAT_KEY = "paramcategory";
    private static final String PARAM_KEY = "paramtype";
    private static final String POINT_PLANE_KEY = "pointplane";
    private static final String PREF_NAME = "BodyTonerPref";
    private static final String RED_WHITE_PAD_KEY = "redpad";
    private static final String REPEAT_KEY = "repeat";
    private static final BTConfig btConfig = new BTConfig();
    private int mParamType = 0;
    private int mParamCategory = 0;
    private int mRedWhitePadStatus = 0;
    private int mPlanePoint = 0;
    private int mIntension = 0;
    private boolean mRepeat = false;
    private int mGentleStrong = 0;
    private boolean bDirty = false;

    public static BTConfig getInstance() {
        return btConfig;
    }

    public boolean load(Context context) {
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, 0);
        if (pref == null) {
            return false;
        }
        this.mParamType = pref.getInt(PARAM_KEY, 0);
        this.mParamCategory = pref.getInt(PARAM_CAT_KEY, 0);
        if (this.mParamCategory < 0 || this.mParamCategory > 2) {
            this.mParamCategory = 0;
        }
        this.mRedWhitePadStatus = pref.getInt(RED_WHITE_PAD_KEY, 0);
        this.mPlanePoint = pref.getInt(POINT_PLANE_KEY, 0);
        this.mIntension = pref.getInt(INTENSION_KEY, 1);
        if (this.mIntension < 0 || this.mIntension > 60) {
            this.mIntension = 0;
        }
        this.mRepeat = pref.getBoolean(REPEAT_KEY, false);
        this.mGentleStrong = pref.getInt(GENTLE_STRONG_KEY, 0);
        this.bDirty = false;
        return true;
    }

    public boolean save(Context context) {
        SharedPreferences.Editor editor;
        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, 0);
        if (pref == null || (editor = pref.edit()) == null) {
            return false;
        }
        editor.putInt(PARAM_KEY, this.mParamType);
        editor.putInt(PARAM_CAT_KEY, this.mParamCategory);
        editor.putInt(RED_WHITE_PAD_KEY, this.mRedWhitePadStatus);
        editor.putInt(POINT_PLANE_KEY, this.mPlanePoint);
        editor.putInt(INTENSION_KEY, this.mIntension);
        editor.putBoolean(REPEAT_KEY, this.mRepeat);
        editor.putInt(GENTLE_STRONG_KEY, this.mGentleStrong);
        editor.commit();
        this.bDirty = false;
        return true;
    }

    public void setParamType(int type) {
        this.mParamType = type;
        this.bDirty = true;
    }

    public int getParamType() {
        return this.mParamType;
    }

    public void setParamCategory(int nCategory) {
        this.mParamCategory = nCategory;
        this.bDirty = true;
    }

    public int getParamCategory() {
        return this.mParamCategory;
    }

    public void setRedWhitePadStatus(int status) {
        this.mRedWhitePadStatus = status;
        this.bDirty = true;
    }

    public int getRedWhitePadStatus() {
        return this.mRedWhitePadStatus;
    }

    public void setPlanePoint(int nPlanePoint) {
        this.mPlanePoint = nPlanePoint;
        this.bDirty = true;
    }

    public int getPlanePoint() {
        return this.mPlanePoint;
    }

    public void setIntension(int intension) {
        this.mIntension = intension;
        this.bDirty = true;
    }

    public int getIntension() {
        return this.mIntension;
    }

    public void setRepeat(boolean bRepeat) {
        this.mRepeat = bRepeat;
        this.bDirty = true;
    }

    public boolean getRepeat() {
        return this.mRepeat;
    }

    public void setGentleStrong(int nGentleStrong) {
        this.mGentleStrong = nGentleStrong;
    }

    public int getGentleStrong() {
        return this.mGentleStrong;
    }

    public void resetToDefault() {
        setParamType(0);
        setRedWhitePadStatus(0);
        setPlanePoint(0);
        setIntension(1);
        setRepeat(false);
    }

    protected BTConfig() {
    }
}
