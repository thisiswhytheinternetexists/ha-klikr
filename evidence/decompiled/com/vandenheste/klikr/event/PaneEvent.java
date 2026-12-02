package com.vandenheste.klikr.event;

/* JADX INFO: loaded from: classes.dex */
public class PaneEvent {
    public int currCount;
    public int keyId;

    public PaneEvent(int keyId, int currCount) {
        this.currCount = 0;
        this.keyId = keyId;
        this.currCount = currCount;
    }

    public PaneEvent(int keyId) {
        this.currCount = 0;
        this.keyId = keyId;
    }
}
