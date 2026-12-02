package com.vandenheste.klikr.adapter;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.VoiceReplyBean;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class VoiceControlAdapter extends MyBaseAdapter<VoiceReplyBean> {
    public VoiceControlAdapter(List<VoiceReplyBean> list, Context context) {
        super(list, context);
    }

    @Override // com.vandenheste.klikr.adapter.MyBaseAdapter
    public int getLayoutId() {
        return R.layout.voice_control_item;
    }

    @Override // com.vandenheste.klikr.adapter.MyBaseAdapter
    public void onBindView(VoiceReplyBean item, View convertView) {
        TextView tv_ply = (TextView) find(convertView, R.id.tv_reply);
        if (item.type == 0) {
            tv_ply.setGravity(3);
        } else if (item.type == 1) {
            tv_ply.setGravity(5);
        }
        tv_ply.setText(item.info);
    }
}
