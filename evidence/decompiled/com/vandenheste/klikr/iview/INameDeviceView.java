package com.vandenheste.klikr.iview;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public interface INameDeviceView {
    View createPhotoView();

    String getDeviceName();

    void showPhotoDialog(View view);
}
