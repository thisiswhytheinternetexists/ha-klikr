package com.vandenheste.klikr.widget;

import android.content.Context;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.view.MotionEvent;

/* JADX INFO: loaded from: classes.dex */
public class MyViewPager extends ViewPager {
    private boolean isCanScroll;

    public MyViewPager(Context context) {
        super(context);
        this.isCanScroll = true;
    }

    public MyViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.isCanScroll = true;
    }

    public void setScanScroll(boolean isCanScroll) {
        this.isCanScroll = isCanScroll;
    }

    @Override // android.support.v4.view.ViewPager, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (this.isCanScroll) {
            return super.onInterceptTouchEvent(ev);
        }
        return false;
    }

    @Override // android.support.v4.view.ViewPager, android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        if (this.isCanScroll) {
            return super.onTouchEvent(ev);
        }
        return false;
    }

    @Override // android.support.v4.view.ViewPager
    public void setCurrentItem(int item, boolean smoothScroll) {
        super.setCurrentItem(item, smoothScroll);
    }

    @Override // android.view.View
    public void scrollTo(int x, int y) {
        if (this.isCanScroll) {
            super.scrollTo(x, y);
        }
    }
}
