package com.vandenheste.klikr.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import com.vandenheste.klikr.utils.PreferenceUtils;

/* JADX INFO: loaded from: classes.dex */
public class MyProgressbar extends ProgressBar {
    private int width;

    public MyProgressbar(Context context) {
        super(context);
        init(context);
    }

    public MyProgressbar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public MyProgressbar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float density = PreferenceUtils.getDensity(context);
        this.width = (int) ((128.0f * density) / 3.0f);
        Drawable indeterminateDrawable = getIndeterminateDrawable();
        indeterminateDrawable.setBounds(0, 0, this.width, this.width);
    }

    @Override // android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        layoutParams.width = this.width;
        layoutParams.height = this.width;
        setLayoutParams(layoutParams);
    }
}
