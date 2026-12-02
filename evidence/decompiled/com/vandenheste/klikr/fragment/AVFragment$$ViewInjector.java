package com.vandenheste.klikr.fragment;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class AVFragment$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, AVFragment target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_power, "field 'ivPower'");
        target.ivPower = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_edit, "field 'tvEdit'");
        target.tvEdit = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_micro, "field 'ivMicro'");
        target.ivMicro = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_tv, "field 'ivTv'");
        target.ivTv = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.iv_blue, "field 'ivBlue'");
        target.ivBlue = (ImageView) view6;
        View view7 = finder.findRequiredView(source, R.id.iv_cable, "field 'ivCable'");
        target.ivCable = (ImageView) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_cd, "field 'ivCd'");
        target.ivCd = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.iv_dvd, "field 'ivDvd'");
        target.ivDvd = (ImageView) view9;
        View view10 = finder.findRequiredView(source, R.id.iv_speaker, "field 'ivSpeaker'");
        target.ivSpeaker = (ImageView) view10;
        View view11 = finder.findRequiredView(source, R.id.iv_projector, "field 'ivProjector'");
        target.ivProjector = (ImageView) view11;
        View view12 = finder.findRequiredView(source, R.id.iv_av, "field 'ivAv'");
        target.ivAv = (ImageView) view12;
        View view13 = finder.findRequiredView(source, R.id.iv_vcr, "field 'ivVcr'");
        target.ivVcr = (ImageView) view13;
        View view14 = finder.findRequiredView(source, R.id.iv_return, "field 'ivReturn'");
        target.ivReturn = (ImageView) view14;
        View view15 = finder.findRequiredView(source, R.id.rl_pane, "field 'rl_pane'");
        target.rl_pane = (RelativeLayout) view15;
    }

    public static void reset(AVFragment target) {
        target.ivPower = null;
        target.tvTitle = null;
        target.tvEdit = null;
        target.ivMicro = null;
        target.ivTv = null;
        target.ivBlue = null;
        target.ivCable = null;
        target.ivCd = null;
        target.ivDvd = null;
        target.ivSpeaker = null;
        target.ivProjector = null;
        target.ivAv = null;
        target.ivVcr = null;
        target.ivReturn = null;
        target.rl_pane = null;
    }
}
