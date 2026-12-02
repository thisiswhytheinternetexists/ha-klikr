package com.vandenheste.klikr.presenter;

import android.app.Activity;
import android.view.View;
import com.vandenheste.klikr.iview.INameDeviceView;

/* JADX INFO: loaded from: classes.dex */
public class NameDevicePresenter {
    private Activity context;
    private INameDeviceView roomView;

    public NameDevicePresenter(INameDeviceView roomView, Activity context) {
        this.roomView = roomView;
        this.context = context;
    }

    public void showPhotoDialog() {
        View view = this.roomView.createPhotoView();
        this.roomView.showPhotoDialog(view);
    }
}
