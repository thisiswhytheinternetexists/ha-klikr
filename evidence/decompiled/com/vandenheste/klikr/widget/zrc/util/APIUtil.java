package com.vandenheste.klikr.widget.zrc.util;

import android.os.Build;

/* JADX INFO: loaded from: classes.dex */
public class APIUtil {
    public static boolean isSupport(int apiNo) {
        return Build.VERSION.SDK_INT >= apiNo;
    }
}
