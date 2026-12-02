package com.vandenheste.klikr.event;

/* JADX INFO: loaded from: classes.dex */
public class PauseEvent {
    public static final int MUTE = 1;
    public static final int PAUSE = 0;
    public static final int PLAY = 2;
    public int type;

    public PauseEvent(int type) {
        this.type = type;
    }
}
