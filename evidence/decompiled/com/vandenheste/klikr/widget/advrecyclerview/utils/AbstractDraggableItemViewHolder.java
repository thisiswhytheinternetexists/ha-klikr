package com.vandenheste.klikr.widget.advrecyclerview.utils;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import com.vandenheste.klikr.widget.advrecyclerview.draggable.DraggableItemViewHolder;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbstractDraggableItemViewHolder extends RecyclerView.ViewHolder implements DraggableItemViewHolder {
    private int mDragStateFlags;

    public AbstractDraggableItemViewHolder(View itemView) {
        super(itemView);
    }

    @Override // com.vandenheste.klikr.widget.advrecyclerview.draggable.DraggableItemViewHolder
    public void setDragStateFlags(int flags) {
        this.mDragStateFlags = flags;
    }

    @Override // com.vandenheste.klikr.widget.advrecyclerview.draggable.DraggableItemViewHolder
    public int getDragStateFlags() {
        return this.mDragStateFlags;
    }
}
