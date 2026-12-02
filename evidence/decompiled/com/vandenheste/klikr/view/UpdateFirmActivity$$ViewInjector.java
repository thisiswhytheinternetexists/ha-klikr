package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class UpdateFirmActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, UpdateFirmActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.progressBar2, "field 'progressBar2'");
        target.progressBar2 = (ProgressBar) view;
        View view2 = finder.findRequiredView(source, R.id.tv_state, "field 'tvState'");
        target.tvState = (TextView) view2;
    }

    public static void reset(UpdateFirmActivity target) {
        target.progressBar2 = null;
        target.tvState = null;
    }
}
