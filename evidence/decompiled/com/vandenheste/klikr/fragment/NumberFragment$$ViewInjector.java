package com.vandenheste.klikr.fragment;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class NumberFragment$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, NumberFragment target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_power, "field 'ivPower'");
        target.ivPower = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_edit, "field 'tvEdit'");
        target.tvEdit = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_micro, "field 'ivMicro'");
        target.ivMicro = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_red, "field 'ivRed'");
        target.ivRed = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.iv_green, "field 'ivGreen'");
        target.ivGreen = (ImageView) view6;
        View view7 = finder.findRequiredView(source, R.id.iv_yellow, "field 'ivYellow'");
        target.ivYellow = (ImageView) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_blue, "field 'ivBlue'");
        target.ivBlue = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.tv_num1, "field 'tvNum1'");
        target.tvNum1 = (TextView) view9;
        View view10 = finder.findRequiredView(source, R.id.tv_num2, "field 'tvNum2'");
        target.tvNum2 = (TextView) view10;
        View view11 = finder.findRequiredView(source, R.id.tv_num3, "field 'tvNum3'");
        target.tvNum3 = (TextView) view11;
        View view12 = finder.findRequiredView(source, R.id.tv_num4, "field 'tvNum4'");
        target.tvNum4 = (TextView) view12;
        View view13 = finder.findRequiredView(source, R.id.tv_num5, "field 'tvNum5'");
        target.tvNum5 = (TextView) view13;
        View view14 = finder.findRequiredView(source, R.id.tv_num6, "field 'tvNum6'");
        target.tvNum6 = (TextView) view14;
        View view15 = finder.findRequiredView(source, R.id.tv_num7, "field 'tvNum7'");
        target.tvNum7 = (TextView) view15;
        View view16 = finder.findRequiredView(source, R.id.tv_num8, "field 'tvNum8'");
        target.tvNum8 = (TextView) view16;
        View view17 = finder.findRequiredView(source, R.id.tv_num9, "field 'tvNum9'");
        target.tvNum9 = (TextView) view17;
        View view18 = finder.findRequiredView(source, R.id.tv_custom, "field 'tvCustom'");
        target.tvCustom = (TextView) view18;
        View view19 = finder.findRequiredView(source, R.id.tv_zero, "field 'tvZero'");
        target.tvZero = (TextView) view19;
        View view20 = finder.findRequiredView(source, R.id.iv_return, "field 'ivReturn'");
        target.ivReturn = (ImageView) view20;
        View view21 = finder.findRequiredView(source, R.id.rl_pane, "field 'rl_pane'");
        target.rl_pane = (RelativeLayout) view21;
    }

    public static void reset(NumberFragment target) {
        target.ivPower = null;
        target.tvTitle = null;
        target.tvEdit = null;
        target.ivMicro = null;
        target.ivRed = null;
        target.ivGreen = null;
        target.ivYellow = null;
        target.ivBlue = null;
        target.tvNum1 = null;
        target.tvNum2 = null;
        target.tvNum3 = null;
        target.tvNum4 = null;
        target.tvNum5 = null;
        target.tvNum6 = null;
        target.tvNum7 = null;
        target.tvNum8 = null;
        target.tvNum9 = null;
        target.tvCustom = null;
        target.tvZero = null;
        target.ivReturn = null;
        target.rl_pane = null;
    }
}
