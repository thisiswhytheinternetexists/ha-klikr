package com.vandenheste.klikr.utils.thread;

import android.text.TextUtils;
import com.etek.bluetoothlib.util.BleControl;

/* JADX INFO: loaded from: classes.dex */
public class ConnectTask implements Runnable {
    private ConnectCallback callback;
    private String dev_mac;
    private boolean isConnected;
    private boolean isMacValid;
    private boolean isRunning;

    public interface ConnectCallback {
        void task(String str);
    }

    public boolean isConnected() {
        boolean zIsConnectMac = BleControl.isConnectMac(this.dev_mac);
        this.isConnected = zIsConnectMac;
        return zIsConnectMac;
    }

    public void setIsConnected() {
        if (this.isMacValid) {
            this.isConnected = BleControl.isConnectMac(this.dev_mac);
        } else {
            this.isConnected = false;
        }
    }

    public String getDevMac() {
        return this.dev_mac;
    }

    public boolean isRunning() {
        return this.isRunning;
    }

    public void setIsRunning(boolean isRunning) {
        this.isRunning = isRunning;
    }

    public void setCallback(ConnectCallback callback) {
        this.callback = callback;
    }

    public ConnectTask(String dev_mac) {
        this.dev_mac = dev_mac;
        this.isMacValid = !TextUtils.isEmpty(dev_mac);
    }

    @Override // java.lang.Runnable
    public void run() {
        this.isRunning = true;
        if (!this.isMacValid) {
            this.isRunning = false;
            return;
        }
        boolean isConnected = BleControl.isConnectMac(this.dev_mac);
        if (isConnected) {
            if (this.callback != null) {
                this.callback.task(this.dev_mac);
            }
        } else {
            BleControl.connectMac(this.dev_mac, true);
        }
        this.isRunning = false;
    }
}
