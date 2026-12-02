package com.etek.bluetoothlib.util;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class XByteFormat {
    static final boolean DO_SHOW_BYTES = false;

    public static void showBytes(byte[] src, int offset, int length) {
    }

    public static final String bytesToStr(byte[] src, int offset, int length) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            builder.append(String.format("%02X ", Byte.valueOf(src[offset + i])));
        }
        return builder.toString();
    }

    public static final void memset(byte[] src, int offset, int length, byte value) {
        for (int n = offset; n < length; n++) {
            src[n] = value;
        }
    }

    public static boolean isAssetsFileExist(Context cxt, String pt) {
        AssetManager am = cxt.getAssets();
        try {
            String[] names = am.list("");
            for (String str : names) {
                if (str.equals(pt.trim())) {
                    return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}
