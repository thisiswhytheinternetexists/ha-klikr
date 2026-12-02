package com.vandenheste.klikr.event;

/* JADX INFO: loaded from: classes.dex */
public class RefreshPaneEvent {
    public static final int CONNECTED = 1;
    public static final int DISCONNECTED = 0;
    public int connectState;
    public boolean isRelearn;
    public String local_id;

    public RefreshPaneEvent(String local_id, int connectState) {
        this.local_id = local_id;
        this.connectState = connectState;
    }

    public RefreshPaneEvent(int connectState, String local_id, boolean isRelearn) {
        this.connectState = connectState;
        this.local_id = local_id;
        this.isRelearn = isRelearn;
    }
}
