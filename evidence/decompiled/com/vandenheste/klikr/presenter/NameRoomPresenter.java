package com.vandenheste.klikr.presenter;

import android.app.Activity;
import android.view.View;
import com.vandenheste.klikr.iview.INameRoomView;

/* JADX INFO: loaded from: classes.dex */
public class NameRoomPresenter {
    private Activity context;
    private INameRoomView roomView;

    public NameRoomPresenter(INameRoomView roomView, Activity context) {
        this.roomView = roomView;
        this.context = context;
    }

    public void showPhotoDialog() {
        View view = this.roomView.createPhotoView();
        this.roomView.showPhotoDialog(view);
    }
}
