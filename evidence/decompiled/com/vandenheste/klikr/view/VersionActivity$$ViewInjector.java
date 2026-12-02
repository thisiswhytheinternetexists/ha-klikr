package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class VersionActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, VersionActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.left_menu, "field 'leftMenu'");
        target.leftMenu = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.right_menu, "field 'rightMenu'");
        target.rightMenu = (ImageView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.tv_version, "field 'tv_version'");
        target.tv_version = (TextView) view4;
        View view5 = finder.findRequiredView(source, R.id.tv_appVersion, "field 'tv_appVersion'");
        target.tv_appVersion = (TextView) view5;
        View view6 = finder.findRequiredView(source, R.id.ll_container, "field 'llContainer'");
        target.llContainer = (LinearLayout) view6;
    }

    public static void reset(VersionActivity target) {
        target.leftMenu = null;
        target.rightMenu = null;
        target.tvTitle = null;
        target.tv_version = null;
        target.tv_appVersion = null;
        target.llContainer = null;
    }
}
