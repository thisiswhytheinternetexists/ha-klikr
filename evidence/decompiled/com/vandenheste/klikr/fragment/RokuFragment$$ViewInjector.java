package com.vandenheste.klikr.fragment;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class RokuFragment$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, RokuFragment target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_menu, "field 'ivMenu'");
        target.ivMenu = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_edit, "field 'tvEdit'");
        target.tvEdit = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_micro, "field 'ivMicro'");
        target.ivMicro = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_rokuLeft, "field 'ivRokuLeft'");
        target.ivRokuLeft = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.iv_replay, "field 'iv_replay'");
        target.iv_replay = (ImageView) view6;
        View view7 = finder.findRequiredView(source, R.id.iv_star, "field 'ivStar'");
        target.ivStar = (ImageView) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_rewind, "field 'ivRewind'");
        target.ivRewind = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.iv_play, "field 'ivPlay'");
        target.ivPlay = (ImageView) view9;
        View view10 = finder.findRequiredView(source, R.id.iv_forward, "field 'ivForward'");
        target.ivForward = (ImageView) view10;
        View view11 = finder.findRequiredView(source, R.id.iv_ok, "field 'ivOk'");
        target.ivOk = (ImageView) view11;
        View view12 = finder.findRequiredView(source, R.id.iv_pane_up, "field 'ivPaneUp'");
        target.ivPaneUp = (ImageView) view12;
        View view13 = finder.findRequiredView(source, R.id.iv_pane_left, "field 'ivPaneLeft'");
        target.ivPaneLeft = (ImageView) view13;
        View view14 = finder.findRequiredView(source, R.id.iv_pane_right, "field 'ivPaneRight'");
        target.ivPaneRight = (ImageView) view14;
        View view15 = finder.findRequiredView(source, R.id.iv_pane_down, "field 'ivPaneDown'");
        target.ivPaneDown = (ImageView) view15;
        View view16 = finder.findRequiredView(source, R.id.rl_pane, "field 'rl_pane'");
        target.rl_pane = (RelativeLayout) view16;
    }

    public static void reset(RokuFragment target) {
        target.ivMenu = null;
        target.tvTitle = null;
        target.tvEdit = null;
        target.ivMicro = null;
        target.ivRokuLeft = null;
        target.iv_replay = null;
        target.ivStar = null;
        target.ivRewind = null;
        target.ivPlay = null;
        target.ivForward = null;
        target.ivOk = null;
        target.ivPaneUp = null;
        target.ivPaneLeft = null;
        target.ivPaneRight = null;
        target.ivPaneDown = null;
        target.rl_pane = null;
    }
}
