package com.vandenheste.klikr.view;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class LearningActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, LearningActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.rv_devices, "field 'rv_devices'");
        target.rv_devices = (RecyclerView) view;
    }

    public static void reset(LearningActivity target) {
        target.rv_devices = null;
    }
}
