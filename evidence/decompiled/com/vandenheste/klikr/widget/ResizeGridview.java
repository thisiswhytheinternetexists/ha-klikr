package com.vandenheste.klikr.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.GridView;

/* JADX INFO: loaded from: classes.dex */
public class ResizeGridview extends GridView {
    public ResizeGridview(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }

    public ResizeGridview(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ResizeGridview(Context context) {
        super(context);
        init(context);
    }

    private void init(Context context) {
    }

    @Override // android.widget.GridView, android.widget.AbsListView, android.view.View
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int expandSpec = View.MeasureSpec.makeMeasureSpec(536870911, Integer.MIN_VALUE);
        super.onMeasure(widthMeasureSpec, expandSpec);
    }
}
