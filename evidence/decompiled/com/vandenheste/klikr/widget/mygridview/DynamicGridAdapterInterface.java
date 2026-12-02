package com.vandenheste.klikr.widget.mygridview;

/* JADX INFO: loaded from: classes.dex */
public interface DynamicGridAdapterInterface {
    boolean canReorder(int i);

    int getColumnCount();

    void reorderItems(int i, int i2);
}
