package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class VoiceControlActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, final VoiceControlActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_voice, "field 'ivVoice'");
        target.ivVoice = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.iv_back, "field 'iv_back'");
        target.iv_back = (ImageView) view2;
        View view3 = finder.findRequiredView(source, R.id.lv_msg, "field 'lvMsg'");
        target.lvMsg = (ListView) view3;
        View view4 = finder.findRequiredView(source, R.id.test, "field 'test'");
        target.test = (TextView) view4;
        View view5 = finder.findRequiredView(source, R.id.etInput, "field 'etInput'");
        target.etInput = (EditText) view5;
        View view6 = finder.findRequiredView(source, R.id.btnSend, "field 'btnSend' and method 'onClick'");
        target.btnSend = (Button) view6;
        view6.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.VoiceControlActivity$$ViewInjector.1
            @Override // android.view.View.OnClickListener
            public void onClick(View p0) {
                target.onClick();
            }
        });
    }

    public static void reset(VoiceControlActivity target) {
        target.ivVoice = null;
        target.iv_back = null;
        target.lvMsg = null;
        target.test = null;
        target.etInput = null;
        target.btnSend = null;
    }
}
