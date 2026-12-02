package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class SignInActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, SignInActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.tv_top1, "field 'tvTop1'");
        target.tvTop1 = (TextView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_top2, "field 'tvTop2'");
        target.tvTop2 = (TextView) view2;
    }

    public static void reset(SignInActivity target) {
        target.tvTop1 = null;
        target.tvTop2 = null;
    }
}
