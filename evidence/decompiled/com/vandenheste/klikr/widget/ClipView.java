package com.vandenheste.klikr.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class ClipView extends View {
    public ClipView(Context context) {
        super(context);
    }

    public ClipView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ClipView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        Paint paint = new Paint();
        paint.setColor(-1442840576);
        canvas.drawRect(0.0f, 0.0f, width, height / 4, paint);
        canvas.drawRect(0.0f, height / 4, (width - (height / 2)) / 2, (height * 3) / 4, paint);
        canvas.drawRect(((height / 2) + width) / 2, height / 4, width, (height * 3) / 4, paint);
        canvas.drawRect(0.0f, (height * 3) / 4, width, height, paint);
        paint.setColor(getResources().getColor(R.color.white));
        canvas.drawRect(((width - (height / 2)) / 2) - 1, (height / 4) - 1, (((height / 2) + width) / 2) + 1, height / 4, paint);
        canvas.drawRect(((width - (height / 2)) / 2) - 1, height / 4, (width - (height / 2)) / 2, (height * 3) / 4, paint);
        canvas.drawRect(((height / 2) + width) / 2, height / 4, (((height / 2) + width) / 2) + 1, (height * 3) / 4, paint);
        canvas.drawRect(((width - (height / 2)) / 2) - 1, (height * 3) / 4, (((height / 2) + width) / 2) + 1, ((height * 3) / 4) + 1, paint);
    }
}
