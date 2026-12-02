package com.vandenheste.klikr.utils;

import android.graphics.Bitmap;
import android.support.v4.util.LruCache;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class BitmapManager {
    private List<String> keyList;
    private LruCache<String, Bitmap> mMemoryCache;

    public BitmapManager() {
        init();
    }

    private void init() {
        this.keyList = new ArrayList();
        this.mMemoryCache = new LruCache<String, Bitmap>(10000) { // from class: com.vandenheste.klikr.utils.BitmapManager.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.support.v4.util.LruCache
            public int sizeOf(String key, Bitmap bitmap) {
                int rowBytes = bitmap.getRowBytes();
                int height = bitmap.getHeight();
                return rowBytes * height;
            }
        };
    }

    public void recyclePic(String pic) {
        Bitmap bitmap = getBitmapFromMemCache(pic);
        if (bitmap != null) {
            bitmap.recycle();
        }
        System.gc();
        this.mMemoryCache.remove(pic);
    }

    public void clearAll() {
        for (int i = 0; i < this.keyList.size(); i++) {
            String remove = this.keyList.remove(i);
            recyclePic(remove);
        }
    }

    public void addBitmapToMemoryCache(String key, Bitmap bitmap) {
        if (getBitmapFromMemCache(key) == null) {
            this.mMemoryCache.put(key, bitmap);
            this.keyList.add(key);
        }
    }

    public Bitmap getBitmapFromMemCache(String key) {
        return this.mMemoryCache.get(key);
    }
}
