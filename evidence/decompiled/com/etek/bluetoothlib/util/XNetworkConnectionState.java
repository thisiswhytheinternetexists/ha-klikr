package com.etek.bluetoothlib.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class XNetworkConnectionState {
    public static String TAG = "XNetworkConnectionState";

    public static boolean isInternetConnectedWithBSDSocket(Context context) {
        ConnectivityManager connectMan = (ConnectivityManager) context.getSystemService("connectivity");
        NetworkInfo networkInfo = connectMan.getNetworkInfo(1);
        NetworkInfo.State state = networkInfo.getState();
        if (NetworkInfo.State.CONNECTED != state) {
            return false;
        }
        return true;
    }

    public static void dumpAllAvialableNetworks(Context context) {
        ConnectivityManager connectMan = (ConnectivityManager) context.getSystemService("connectivity");
        NetworkInfo[] networkInfo = connectMan.getAllNetworkInfo();
        for (NetworkInfo networkInfo2 : networkInfo) {
            Log.v(TAG, networkInfo2.getTypeName());
        }
    }
}
