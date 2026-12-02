package com.vandenheste.klikr.fragment;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class AppleTvFragment$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, AppleTvFragment target, Object source) {
        View view = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_edit, "field 'tvEdit'");
        target.tvEdit = (TextView) view2;
        View view3 = finder.findRequiredView(source, R.id.iv_micro, "field 'ivMicro'");
        target.ivMicro = (ImageView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_menu, "field 'ivMenu'");
        target.ivMenu = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_play, "field 'ivPlay'");
        target.ivPlay = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.iv_ok, "field 'ivOk'");
        target.ivOk = (ImageView) view6;
        View view7 = finder.findRequiredView(source, R.id.iv_pane_up, "field 'ivPaneUp'");
        target.ivPaneUp = (ImageView) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_pane_left, "field 'ivPaneLeft'");
        target.ivPaneLeft = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.iv_pane_right, "field 'ivPaneRight'");
        target.ivPaneRight = (ImageView) view9;
        View view10 = finder.findRequiredView(source, R.id.iv_pane_down, "field 'ivPaneDown'");
        target.ivPaneDown = (ImageView) view10;
        View view11 = finder.findRequiredView(source, R.id.rl_pane, "field 'rl_pane'");
        target.rl_pane = (RelativeLayout) view11;
    }

    public static void reset(AppleTvFragment target) {
        target.tvTitle = null;
        target.tvEdit = null;
        target.ivMicro = null;
        target.ivMenu = null;
        target.ivPlay = null;
        target.ivOk = null;
        target.ivPaneUp = null;
        target.ivPaneLeft = null;
        target.ivPaneRight = null;
        target.ivPaneDown = null;
        target.rl_pane = null;
    }
}
