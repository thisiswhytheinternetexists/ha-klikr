package com.vandenheste.klikr.widget.mygridview;

import android.widget.BaseAdapter;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbstractDynamicGridAdapter extends BaseAdapter implements DynamicGridAdapterInterface {
    public static final int INVALID_ID = -1;
    private int nextStableId = 0;
    private HashMap<Object, Integer> mIdMap = new HashMap<>();

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public final boolean hasStableIds() {
        return true;
    }

    protected void addStableId(Object item) {
        HashMap<Object, Integer> map = this.mIdMap;
        int i = this.nextStableId;
        this.nextStableId = i + 1;
        map.put(item, Integer.valueOf(i));
    }

    protected void addAllStableId(List<?> items) {
        for (Object item : items) {
            addStableId(item);
        }
    }

    @Override // android.widget.Adapter
    public final long getItemId(int position) {
        if (position < 0 || position >= this.mIdMap.size()) {
            return -1L;
        }
        Object item = getItem(position);
        return this.mIdMap.get(item).intValue();
    }

    protected void clearStableIdMap() {
        this.mIdMap.clear();
    }

    protected void removeStableID(Object item) {
        this.mIdMap.remove(item);
    }
}
