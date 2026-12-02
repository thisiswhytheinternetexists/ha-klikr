package com.vandenheste.klikr.fragment;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class CableFragment$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, CableFragment target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_power, "field 'ivPower'");
        target.ivPower = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.tv_title, "field 'tvTitle'");
        target.tvTitle = (TextView) view2;
        View view3 = finder.findRequiredView(source, R.id.tv_edit, "field 'tvEdit'");
        target.tvEdit = (TextView) view3;
        View view4 = finder.findRequiredView(source, R.id.iv_micro, "field 'ivMicro'");
        target.ivMicro = (ImageView) view4;
        View view5 = finder.findRequiredView(source, R.id.iv_volumeUp, "field 'ivVolumeUp'");
        target.ivVolumeUp = (ImageView) view5;
        View view6 = finder.findRequiredView(source, R.id.tv_subtitle, "field 'tvSubtitle'");
        target.tvSubtitle = (TextView) view6;
        View view7 = finder.findRequiredView(source, R.id.tv_audio, "field 'tvAudio'");
        target.tvAudio = (TextView) view7;
        View view8 = finder.findRequiredView(source, R.id.iv_channel_up, "field 'ivRemoteUp'");
        target.ivRemoteUp = (ImageView) view8;
        View view9 = finder.findRequiredView(source, R.id.iv_volumeDown, "field 'ivVolumeDown'");
        target.ivVolumeDown = (ImageView) view9;
        View view10 = finder.findRequiredView(source, R.id.iv_play, "field 'ivPlay'");
        target.ivPlay = (ImageView) view10;
        View view11 = finder.findRequiredView(source, R.id.iv_stop, "field 'ivStop'");
        target.ivStop = (ImageView) view11;
        View view12 = finder.findRequiredView(source, R.id.iv_channel_down, "field 'ivDown'");
        target.ivDown = (ImageView) view12;
        View view13 = finder.findRequiredView(source, R.id.iv_menu, "field 'ivMenu'");
        target.ivMenu = (ImageView) view13;
        View view14 = finder.findRequiredView(source, R.id.iv_restart, "field 'ivRestart'");
        target.ivRestart = (ImageView) view14;
        View view15 = finder.findRequiredView(source, R.id.iv_mute, "field 'ivMute'");
        target.ivMute = (ImageView) view15;
        View view16 = finder.findRequiredView(source, R.id.iv_num, "field 'ivNum'");
        target.ivNum = (ImageView) view16;
        View view17 = finder.findRequiredView(source, R.id.iv_ok, "field 'ivOk'");
        target.ivOk = (ImageView) view17;
        View view18 = finder.findRequiredView(source, R.id.iv_pane_up, "field 'ivPaneUp'");
        target.ivPaneUp = (ImageView) view18;
        View view19 = finder.findRequiredView(source, R.id.iv_pane_left, "field 'ivPaneLeft'");
        target.ivPaneLeft = (ImageView) view19;
        View view20 = finder.findRequiredView(source, R.id.iv_pane_right, "field 'ivPaneRight'");
        target.ivPaneRight = (ImageView) view20;
        View view21 = finder.findRequiredView(source, R.id.iv_pane_down, "field 'ivPaneDown'");
        target.ivPaneDown = (ImageView) view21;
        View view22 = finder.findRequiredView(source, R.id.rl_pane, "field 'rl_pane'");
        target.rl_pane = (RelativeLayout) view22;
    }

    public static void reset(CableFragment target) {
        target.ivPower = null;
        target.tvTitle = null;
        target.tvEdit = null;
        target.ivMicro = null;
        target.ivVolumeUp = null;
        target.tvSubtitle = null;
        target.tvAudio = null;
        target.ivRemoteUp = null;
        target.ivVolumeDown = null;
        target.ivPlay = null;
        target.ivStop = null;
        target.ivDown = null;
        target.ivMenu = null;
        target.ivRestart = null;
        target.ivMute = null;
        target.ivNum = null;
        target.ivOk = null;
        target.ivPaneUp = null;
        target.ivPaneLeft = null;
        target.ivPaneRight = null;
        target.ivPaneDown = null;
        target.rl_pane = null;
    }
}
