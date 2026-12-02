package com.vandenheste.klikr.utils.adpater;

import android.content.Context;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class EnhancedQuickAdapter<T> extends QuickAdapter<T> {
    protected abstract void convert(BaseAdapterHelper baseAdapterHelper, T t, boolean z);

    public EnhancedQuickAdapter(Context context, int layoutResId) {
        super(context, layoutResId);
    }

    public EnhancedQuickAdapter(Context context, int layoutResId, List<T> data) {
        super(context, layoutResId, data);
    }

    @Override // com.vandenheste.klikr.utils.adpater.BaseQuickAdapter
    protected final void convert(BaseAdapterHelper helper, T item) {
        boolean itemChanged = helper.associatedObject == null || !helper.associatedObject.equals(item);
        helper.associatedObject = item;
        convert(helper, item, itemChanged);
    }
}
