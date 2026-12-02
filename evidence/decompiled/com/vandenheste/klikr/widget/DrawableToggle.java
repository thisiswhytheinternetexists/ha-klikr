package com.vandenheste.klikr.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.widget.ToggleButton;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.PreferenceUtils;

/* JADX INFO: loaded from: classes.dex */
public class DrawableToggle extends ToggleButton {
    private int width;

    public DrawableToggle(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context, attrs);
    }

    public DrawableToggle(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public DrawableToggle(Context context) {
        super(context);
    }

    private void init(Context context, AttributeSet attrs) {
        this.width = PreferenceUtils.getScreenWidth(context);
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.DrawableRadioButton);
        int widthPx = ta.getDimensionPixelSize(0, -1);
        int heightPx = ta.getDimensionPixelSize(1, -1);
        int widthPx2 = (this.width * widthPx) / 100;
        int heightPx2 = (this.width * heightPx) / 100;
        Drawable[] drawables = getCompoundDrawables();
        Drawable drawable = null;
        int i = 0;
        while (true) {
            if (i >= drawables.length) {
                break;
            }
            if (drawables == null) {
                i++;
            } else {
                drawable = drawables[1];
                break;
            }
        }
        if (drawable != null && widthPx2 != -1 && heightPx2 != -1) {
            drawable.setBounds(0, 0, widthPx2, heightPx2);
        }
        setCompoundDrawables(drawables[0], drawables[1], drawables[2], drawables[3]);
        ta.recycle();
        setClickable(true);
    }
}
