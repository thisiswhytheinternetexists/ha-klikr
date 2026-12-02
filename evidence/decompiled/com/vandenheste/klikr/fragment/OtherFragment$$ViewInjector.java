package com.vandenheste.klikr.fragment;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class OtherFragment$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, OtherFragment target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_power, "field 'ivPower'");
        target.ivPower = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_edit, "field 'tvEdit'");
        target.tvEdit = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_micro, "field 'ivMicro'");
        target.ivMicro = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_up, "field 'ivUp'");
        target.ivUp = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.iv_down, "field 'ivDown'");
        target.ivDown = (ImageView) view6;
        View view7 = finder.findRequiredView(source, R.id.iv_red, "field 'ivRed'");
        target.ivRed = (ImageView) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_green, "field 'ivGreen'");
        target.ivGreen = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.iv_yellow, "field 'ivYellow'");
        target.ivYellow = (ImageView) view9;
        View view10 = finder.findRequiredView(source, R.id.iv_blue, "field 'ivBlue'");
        target.ivBlue = (ImageView) view10;
        View view11 = finder.findRequiredView(source, R.id.rl_pane, "field 'rl_pane'");
        target.rl_pane = (RelativeLayout) view11;
    }

    public static void reset(OtherFragment target) {
        target.ivPower = null;
        target.tvTitle = null;
        target.tvEdit = null;
        target.ivMicro = null;
        target.ivUp = null;
        target.ivDown = null;
        target.ivRed = null;
        target.ivGreen = null;
        target.ivYellow = null;
        target.ivBlue = null;
        target.rl_pane = null;
    }
}
