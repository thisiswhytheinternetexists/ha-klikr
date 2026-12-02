package com.vandenheste.klikr.view;

import android.view.View;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;
import com.zhy.android.percent.support.PercentLinearLayout;

/* JADX INFO: loaded from: classes.dex */
public class SignUpActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, SignUpActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.ll_top, "field 'll_top'");
        target.ll_top = (PercentLinearLayout) view;
    }

    public static void reset(SignUpActivity target) {
        target.ll_top = null;
    }
}
