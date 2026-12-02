package com.vandenheste.klikr.widget.advrecyclerview.expandable;

import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.RecyclerView.ViewHolder;
import com.vandenheste.klikr.widget.advrecyclerview.draggable.ItemDraggableRange;

/* JADX INFO: loaded from: classes.dex */
public interface ExpandableDraggableItemAdapter<GVH extends RecyclerView.ViewHolder, CVH extends RecyclerView.ViewHolder> {
    boolean onCheckChildCanStartDrag(CVH cvh, int i, int i2, int i3, int i4);

    boolean onCheckGroupCanStartDrag(GVH gvh, int i, int i2, int i3);

    ItemDraggableRange onGetChildItemDraggableRange(CVH cvh, int i, int i2);

    ItemDraggableRange onGetGroupItemDraggableRange(GVH gvh, int i);

    void onMoveChildItem(int i, int i2, int i3, int i4);

    void onMoveGroupItem(int i, int i2);
}
