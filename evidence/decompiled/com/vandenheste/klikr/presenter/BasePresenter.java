package com.vandenheste.klikr.presenter;

import android.app.Activity;
import android.os.Handler;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.vandenheste.klikr.utils.constant.Constant;

/* JADX INFO: loaded from: classes.dex */
public abstract class BasePresenter<T extends Activity> {
    public T context;
    public Handler mConnNotifyHandler;
    public final String mNewBluetensName = Constant.KlikRName;

    public BasePresenter(T context) {
        this.context = context;
    }

    protected void setConnNotifyHandler(Handler mConnNotifyHandler) {
        this.mConnNotifyHandler = mConnNotifyHandler;
    }

    public void addConnectionNotification() {
        ConnectionNotificationCenter connNotifyCenter = ConnectionNotificationCenter.defaultCenter();
        connNotifyCenter.addObserver(this.context, this.mConnNotifyHandler);
    }

    public void removeNotification() {
        ConnectionNotificationCenter.defaultCenter().removeObserver(this.context);
    }
}
