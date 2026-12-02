package com.vandenheste.klikr.adapter;

import android.support.v4.view.PagerAdapter;
import android.view.View;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class TestAdapter extends PagerAdapter {
    private List<WeakReference<View>> views;

    public TestAdapter(List<WeakReference<View>> views) {
        this.views = views;
    }

    @Override // android.support.v4.view.PagerAdapter
    public int getCount() {
        return this.views.size();
    }

    @Override // android.support.v4.view.PagerAdapter
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }

    @Override // android.support.v4.view.PagerAdapter
    public Object instantiateItem(ViewGroup container, int position) {
        container.addView(this.views.get(position).get());
        return this.views.get(position);
    }

    @Override // android.support.v4.view.PagerAdapter
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView(this.views.get(position).get());
    }

    @Override // android.support.v4.view.PagerAdapter
    public int getItemPosition(Object item) {
        return -2;
    }
}
