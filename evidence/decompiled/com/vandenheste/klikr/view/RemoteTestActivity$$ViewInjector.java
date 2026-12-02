package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;
import com.zhy.android.percent.support.PercentRelativeLayout;

/* JADX INFO: loaded from: classes.dex */
public class RemoteTestActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, RemoteTestActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.left_menu, "field 'leftMenu'");
        target.leftMenu = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.right_menu, "field 'rightMenu'");
        target.rightMenu = (ImageView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_up, "field 'ivUp'");
        target.ivUp = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.tv_num, "field 'tvNum'");
        target.tvNum = (TextView) view5;
        View view6 = finder.findRequiredView(source, R.id.iv_down, "field 'ivDown'");
        target.ivDown = (ImageView) view6;
        View view7 = finder.findRequiredView(source, R.id.rl_pane2, "field 'rlPane2'");
        target.rlPane2 = (PercentRelativeLayout) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_power, "field 'ivPower'");
        target.ivPower = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.btn_notwork, "field 'btnNotwork'");
        target.btnNotwork = (Button) view9;
        View view10 = finder.findRequiredView(source, R.id.btn_work, "field 'btnWork'");
        target.btnWork = (Button) view10;
        View view11 = finder.findRequiredView(source, R.id.tv_counts, "field 'tv_counts'");
        target.tv_counts = (TextView) view11;
        View view12 = finder.findRequiredView(source, R.id.tv_hint, "field 'tv_hint'");
        target.tv_hint = (TextView) view12;
    }

    public static void reset(RemoteTestActivity target) {
        target.leftMenu = null;
        target.rightMenu = null;
        target.tvTitle = null;
        target.ivUp = null;
        target.tvNum = null;
        target.ivDown = null;
        target.rlPane2 = null;
        target.ivPower = null;
        target.btnNotwork = null;
        target.btnWork = null;
        target.tv_counts = null;
        target.tv_hint = null;
    }
}
