package com.vandenheste.klikr.widget.advrecyclerview.expandable;

import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.RecyclerView.ViewHolder;

/* JADX INFO: loaded from: classes.dex */
public interface BaseExpandableSwipeableItemAdapter<GVH extends RecyclerView.ViewHolder, CVH extends RecyclerView.ViewHolder> {
    int onGetChildItemSwipeReactionType(CVH cvh, int i, int i2, int i3, int i4);

    int onGetGroupItemSwipeReactionType(GVH gvh, int i, int i2, int i3);

    void onSetChildItemSwipeBackground(CVH cvh, int i, int i2, int i3);

    void onSetGroupItemSwipeBackground(GVH gvh, int i, int i2);
}
