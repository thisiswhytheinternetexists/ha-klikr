package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.widget.DrawableToggle;
import com.zhy.android.percent.support.PercentRelativeLayout;

/* JADX INFO: loaded from: classes.dex */
public class SettingActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, SettingActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.left_menu, "field 'leftMenu'");
        target.leftMenu = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.right_menu, "field 'rightMenu'");
        target.rightMenu = (ImageView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.tv_sync, "field 'tv_sync'");
        target.tv_sync = (TextView) view4;
        View view5 = finder.findRequiredView(source, R.id.set_pause, "field 'setPause'");
        target.setPause = (DrawableToggle) view5;
        View view6 = finder.findRequiredView(source, R.id.set_mute, "field 'setMute'");
        target.setMute = (DrawableToggle) view6;
        View view7 = finder.findRequiredView(source, R.id.rl_help, "field 'rlHelp'");
        target.rlHelp = (PercentRelativeLayout) view7;
        View view8 = finder.findRequiredView(source, R.id.rl_report, "field 'rlReport'");
        target.rlReport = (PercentRelativeLayout) view8;
        View view9 = finder.findRequiredView(source, R.id.rl_rate, "field 'rlRate'");
        target.rlRate = (PercentRelativeLayout) view9;
        View view10 = finder.findRequiredView(source, R.id.rl_version, "field 'rlVersion'");
        target.rlVersion = (PercentRelativeLayout) view10;
        View view11 = finder.findRequiredView(source, R.id.rl_terms, "field 'rlTerms'");
        target.rlTerms = (PercentRelativeLayout) view11;
        View view12 = finder.findRequiredView(source, R.id.rl_logout, "field 'rlLogout'");
        target.rlLogout = (PercentRelativeLayout) view12;
        View view13 = finder.findRequiredView(source, R.id.ll_container, "field 'llContainer'");
        target.llContainer = (LinearLayout) view13;
        View view14 = finder.findRequiredView(source, R.id.rb_tempC, "field 'rb_tempC'");
        target.rb_tempC = (RadioButton) view14;
        View view15 = finder.findRequiredView(source, R.id.rb_tempF, "field 'rb_tempF'");
        target.rb_tempF = (RadioButton) view15;
        View view16 = finder.findRequiredView(source, R.id.set_voice, "field 'setVoice'");
        target.setVoice = (DrawableToggle) view16;
    }

    public static void reset(SettingActivity target) {
        target.leftMenu = null;
        target.rightMenu = null;
        target.tvTitle = null;
        target.tv_sync = null;
        target.setPause = null;
        target.setMute = null;
        target.rlHelp = null;
        target.rlReport = null;
        target.rlRate = null;
        target.rlVersion = null;
        target.rlTerms = null;
        target.rlLogout = null;
        target.llContainer = null;
        target.rb_tempC = null;
        target.rb_tempF = null;
        target.setVoice = null;
    }
}
