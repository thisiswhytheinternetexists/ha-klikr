package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class NameRoomActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, NameRoomActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_camera, "field 'iv_camera'");
        target.iv_camera = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.et_roomName, "field 'et_roomName'");
        target.et_roomName = (EditText) view2;
        View view3 = finder.findRequiredView(source, R.id.btn_addroom, "field 'btn_addroom'");
        target.btn_addroom = (Button) view3;
    }

    public static void reset(NameRoomActivity target) {
        target.iv_camera = null;
        target.et_roomName = null;
        target.btn_addroom = null;
    }
}
