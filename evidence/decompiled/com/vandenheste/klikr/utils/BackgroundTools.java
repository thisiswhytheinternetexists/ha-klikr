package com.vandenheste.klikr.utils;

import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public class BackgroundTools {
    public static void transDark(View view) {
        Drawable background = view.getBackground();
        background.setColorFilter(-5526613, PorterDuff.Mode.MULTIPLY);
    }
}
