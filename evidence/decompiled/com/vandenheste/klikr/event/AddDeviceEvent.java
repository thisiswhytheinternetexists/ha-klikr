package com.vandenheste.klikr.event;

/* JADX INFO: loaded from: classes.dex */
public class AddDeviceEvent {
    public static final int ADD_DEVICE = 2;
    public static final int CLOSE = 0;
    public int type;

    public AddDeviceEvent(int type) {
        this.type = type;
    }
}
