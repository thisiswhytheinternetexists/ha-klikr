package com.vandenheste.klikr.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.etek.bluetoothlib.util.KLog;

/* JADX INFO: loaded from: classes.dex */
public class PreferenceUtils {
    public static int getScreeHeight(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getInt("screenHeight", 0);
    }

    public static int getScreenWidth(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getInt("screenWidth", 0);
    }

    public static float getDensity(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getFloat("density", 0.0f);
    }

    public static void saveScreenInfo(Context context, int screenHeight, int screenWidth, float density) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putInt("screenHeight", screenHeight);
        edit.putInt("screenWidth", screenWidth);
        edit.putFloat("density", density);
        edit.apply();
    }

    public static void savePower(Context context, String cmd) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString("power", cmd);
        edit.apply();
    }

    public static String getPower(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getString("power", "");
    }

    public static void saveMacAddr(Context context, String macAddr) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString("macAddr", macAddr);
        edit.apply();
    }

    public static String getMacAddr(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getString("macAddr", "");
    }

    public static void saveEmailAddr(Context context, String emailAddr) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString("emailAddr", emailAddr);
        edit.apply();
    }

    public static String getEmailAddr(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getString("emailAddr", "");
    }

    public static void savePauseState(Context context, boolean pause) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putBoolean("pause", pause);
        edit.apply();
    }

    public static boolean getPauseState(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getBoolean("pause", false);
    }

    public static void saveMuteState(Context context, boolean pause) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putBoolean("mute", pause);
        edit.apply();
    }

    public static boolean getMuteState(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getBoolean("mute", false);
    }

    public static void saveIsEnableVoiceControl(Context context, boolean pause) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putBoolean("enableVoice", pause);
        edit.apply();
    }

    public static boolean getIsEnableVoiceControl(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getBoolean("enableVoice", false);
    }

    public static void saveFirstName(Context context, String emailAddr) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString("firstName", emailAddr);
        edit.apply();
    }

    public static String getFirstName(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getString("firstName", "");
    }

    public static void savePinCode(Context context, String pinCode) {
        KLog.d("pinCode = " + pinCode);
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString("pinCode", pinCode);
        edit.apply();
    }

    public static String getPinCode(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getString("pinCode", "");
    }

    public static void saveTemperatureUnit(Context context, int unit) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putInt("tUnit", unit);
        edit.apply();
    }

    public static int getTemperatureUnit(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getInt("tUnit", 0);
    }

    public static void saveCountryCode(Context context, String countryCode) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString("countryCode", countryCode);
        edit.apply();
    }

    public static String getCountryCode(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getString("countryCode", "");
    }

    public static void saveCountryName(Context context, String countryName) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString("countryName", countryName);
        edit.apply();
    }

    public static String getCountryName(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getString("countryName", "");
    }

    public static boolean getIsLogin(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        return preferences.getBoolean("isLogin", false);
    }

    public static void saveIsLogin(Context context, boolean isLogin) {
        SharedPreferences preferences = context.getSharedPreferences("deviceInfo", 0);
        SharedPreferences.Editor edit = preferences.edit();
        edit.putBoolean("isLogin", isLogin);
        edit.apply();
    }
}
