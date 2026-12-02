package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;
import com.zhy.android.percent.support.PercentRelativeLayout;

/* JADX INFO: loaded from: classes.dex */
public class AddKlikrActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, AddKlikrActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.left_menu, "field 'leftMenu'");
        target.leftMenu = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.right_menu, "field 'rightMenu'");
        target.rightMenu = (ImageView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.ll_container, "field 'llContainer'");
        target.llContainer = (PercentRelativeLayout) view4;
    }

    public static void reset(AddKlikrActivity target) {
        target.leftMenu = null;
        target.rightMenu = null;
        target.tvTitle = null;
        target.llContainer = null;
    }
}
