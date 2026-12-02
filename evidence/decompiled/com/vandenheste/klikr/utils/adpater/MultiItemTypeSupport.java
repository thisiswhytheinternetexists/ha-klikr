package com.vandenheste.klikr.utils.adpater;

/* JADX INFO: loaded from: classes.dex */
public interface MultiItemTypeSupport<T> {
    int getItemViewType(int i, T t);

    int getLayoutId(int i, T t);

    int getViewTypeCount();
}
