package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class SelectStreamActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, SelectStreamActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.left_menu, "field 'leftMenu'");
        target.leftMenu = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.right_menu, "field 'rightMenu'");
        target.rightMenu = (ImageView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.et_search, "field 'etSearch'");
        target.etSearch = (EditText) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_search, "field 'ivSearch'");
        target.ivSearch = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.lv_devices, "field 'lvDevices'");
        target.lvDevices = (ListView) view6;
        View view7 = finder.findRequiredView(source, R.id.tv_notListed, "field 'tvNotListed'");
        target.tvNotListed = (TextView) view7;
    }

    public static void reset(SelectStreamActivity target) {
        target.leftMenu = null;
        target.rightMenu = null;
        target.tvTitle = null;
        target.etSearch = null;
        target.ivSearch = null;
        target.lvDevices = null;
        target.tvNotListed = null;
    }
}
