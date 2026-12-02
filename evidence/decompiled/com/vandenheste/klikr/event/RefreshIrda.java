package com.vandenheste.klikr.event;

/* JADX INFO: loaded from: classes.dex */
public class RefreshIrda {
    public String brand;
    public String local_id;
    public int modelId;

    public RefreshIrda(String local_id, int modelId, String brand) {
        this.local_id = local_id;
        this.modelId = modelId;
        this.brand = brand;
    }
}
