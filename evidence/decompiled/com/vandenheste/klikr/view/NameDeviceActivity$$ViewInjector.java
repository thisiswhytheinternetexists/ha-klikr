package com.vandenheste.klikr.view;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import butterknife.ButterKnife;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class NameDeviceActivity$$ViewInjector {
    public static void inject(ButterKnife.Finder finder, NameDeviceActivity target, Object source) {
        View view = finder.findRequiredView(source, R.id.iv_camera, "field 'iv_camera'");
        target.iv_camera = (ImageView) view;
        View view2 = finder.findRequiredView(source, R.id.et_deviceName, "field 'et_deviceName'");
        target.et_deviceName = (EditText) view2;
        View view3 = finder.findRequiredView(source, R.id.btn_addroom, "field 'btn_addroom'");
        target.btn_addroom = (Button) view3;
    }

    public static void reset(NameDeviceActivity target) {
        target.iv_camera = null;
        target.et_deviceName = null;
        target.btn_addroom = null;
    }
}
