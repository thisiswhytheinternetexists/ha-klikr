package com.vandenheste.klikr.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.util.SparseArray;
import android.view.View;
import android.view.WindowManager;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class MyHolderUtils {
    public static <T extends View> T get(View view, int i) {
        SparseArray sparseArray = (SparseArray) view.getTag();
        if (sparseArray == null) {
            sparseArray = new SparseArray();
            view.setTag(sparseArray);
        }
        T t = (T) sparseArray.get(i);
        if (t == null) {
            T t2 = (T) view.findViewById(i);
            sparseArray.put(i, t2);
            return t2;
        }
        return t;
    }

    public static void showLoading(Dialog progress1, Context ctx) {
        Dialog progress12 = new Dialog(ctx, R.style.loadingDialog);
        progress12.setContentView(R.layout.progressbar1);
        Activity activity = (Activity) ctx;
        if (activity != null && !activity.isFinishing()) {
            progress12.show();
            WindowManager.LayoutParams params = progress12.getWindow().getAttributes();
            params.width = (int) (((double) PreferenceUtils.getScreenWidth(ctx)) * 0.45d);
            params.height = -2;
            progress12.getWindow().setAttributes(params);
        }
    }
}
