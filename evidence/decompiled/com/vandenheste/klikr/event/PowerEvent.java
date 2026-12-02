package com.vandenheste.klikr.event;

/* JADX INFO: loaded from: classes.dex */
public class PowerEvent {
    public String local_id;
    public int powerType;

    public PowerEvent(int powerType, String local_id) {
        this.powerType = powerType;
        this.local_id = local_id;
    }
}
