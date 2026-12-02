package com.vandenheste.klikr.fragment;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.widget.CycleControlView;
import com.zhy.android.percent.support.PercentRelativeLayout;

/* JADX INFO: loaded from: classes.dex */
public class AirConFragment$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, AirConFragment target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_power, "field 'ivPower'");
        target.ivPower = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_edit, "field 'tvEdit'");
        target.tvEdit = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_micro, "field 'ivMicro'");
        target.ivMicro = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_mode_auto, "field 'ivModeAuto'");
        target.ivModeAuto = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.iv_mode_cool, "field 'ivModeCool'");
        target.ivModeCool = (ImageView) view6;
        View view7 = finder.findRequiredView(source, R.id.iv_mode_dry, "field 'ivModeDry'");
        target.ivModeDry = (ImageView) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_mode_heat, "field 'ivModeHeat'");
        target.ivModeHeat = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.iv_mode_fan, "field 'ivModeFan'");
        target.ivModeFan = (ImageView) view9;
        View view10 = finder.findRequiredView(source, R.id.tv_auto, "field 'tvAuto'");
        target.tvAuto = (TextView) view10;
        View view11 = finder.findRequiredView(source, R.id.tv_cool, "field 'tvCool'");
        target.tvCool = (TextView) view11;
        View view12 = finder.findRequiredView(source, R.id.tv_dry, "field 'tvDry'");
        target.tvDry = (TextView) view12;
        View view13 = finder.findRequiredView(source, R.id.tv_heat, "field 'tvHeat'");
        target.tvHeat = (TextView) view13;
        View view14 = finder.findRequiredView(source, R.id.tv_fan, "field 'tvFan'");
        target.tvFan = (TextView) view14;
        View view15 = finder.findRequiredView(source, R.id.tv_temperature, "field 'tvTemperature'");
        target.tvTemperature = (TextView) view15;
        View view16 = finder.findRequiredView(source, R.id.cycleView, "field 'cycleView'");
        target.cycleView = (CycleControlView) view16;
        View view17 = finder.findRequiredView(source, R.id.tv_swing, "field 'tvSwing'");
        target.tvSwing = (TextView) view17;
        View view18 = finder.findRequiredView(source, R.id.iv_swing1, "field 'ivSwing1'");
        target.ivSwing1 = (ImageView) view18;
        View view19 = finder.findRequiredView(source, R.id.iv_swing2, "field 'ivSwing2'");
        target.ivSwing2 = (ImageView) view19;
        View view20 = finder.findRequiredView(source, R.id.iv_swing3, "field 'ivSwing3'");
        target.ivSwing3 = (ImageView) view20;
        View view21 = finder.findRequiredView(source, R.id.iv_swing4, "field 'ivSwing4'");
        target.ivSwing4 = (ImageView) view21;
        View view22 = finder.findRequiredView(source, R.id.iv_swing5, "field 'ivSwing5'");
        target.ivSwing5 = (ImageView) view22;
        View view23 = finder.findRequiredView(source, R.id.view_speed1, "field 'viewSpeed1'");
        target.viewSpeed1 = view23;
        View view24 = finder.findRequiredView(source, R.id.view_speed2, "field 'viewSpeed2'");
        target.viewSpeed2 = view24;
        View view25 = finder.findRequiredView(source, R.id.view_speed3, "field 'viewSpeed3'");
        target.viewSpeed3 = view25;
        View view26 = finder.findRequiredView(source, R.id.iv_speed, "field 'ivSpeed'");
        target.ivSpeed = (ImageView) view26;
        View view27 = finder.findRequiredView(source, R.id.tv_spAuto, "field 'tv_spAuto'");
        target.tv_spAuto = (TextView) view27;
        View view28 = finder.findRequiredView(source, R.id.rl_pane, "field 'rl_pane'");
        target.rl_pane = (RelativeLayout) view28;
        View view29 = finder.findRequiredView(source, R.id.mainPane, "field 'mainPane'");
        target.mainPane = (PercentRelativeLayout) view29;
    }

    public static void reset(AirConFragment target) {
        target.ivPower = null;
        target.tvTitle = null;
        target.tvEdit = null;
        target.ivMicro = null;
        target.ivModeAuto = null;
        target.ivModeCool = null;
        target.ivModeDry = null;
        target.ivModeHeat = null;
        target.ivModeFan = null;
        target.tvAuto = null;
        target.tvCool = null;
        target.tvDry = null;
        target.tvHeat = null;
        target.tvFan = null;
        target.tvTemperature = null;
        target.cycleView = null;
        target.tvSwing = null;
        target.ivSwing1 = null;
        target.ivSwing2 = null;
        target.ivSwing3 = null;
        target.ivSwing4 = null;
        target.ivSwing5 = null;
        target.viewSpeed1 = null;
        target.viewSpeed2 = null;
        target.viewSpeed3 = null;
        target.ivSpeed = null;
        target.tv_spAuto = null;
        target.rl_pane = null;
        target.mainPane = null;
    }
}
