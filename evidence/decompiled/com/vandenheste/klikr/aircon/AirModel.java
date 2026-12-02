package com.vandenheste.klikr.aircon;

/* JADX INFO: loaded from: classes.dex */
public class AirModel {
    public static int model;

    public static int[] getModel(int brand) {
        switch (brand) {
            case 102:
                int[] model2 = {100, 101, 102};
                return model2;
            default:
                return null;
        }
    }
}
