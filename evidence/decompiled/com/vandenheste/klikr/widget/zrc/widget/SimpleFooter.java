package com.vandenheste.klikr.widget.zrc.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.TypedValue;

/* JADX INFO: loaded from: classes.dex */
public class SimpleFooter implements Footable {
    private int mCircleColor;
    private int mHeight;
    private float PI = 3.1415927f;
    private int mPice = 6;
    private int mTime = 0;
    private Paint mPaint = new Paint();

    public SimpleFooter(Context context) {
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStyle(Paint.Style.FILL);
        int fontSize = (int) TypedValue.applyDimension(2, 20.0f, context.getResources().getDisplayMetrics());
        this.mPaint.setTextSize(fontSize);
        this.mPaint.setTextAlign(Paint.Align.CENTER);
        this.mCircleColor = -1;
        this.mHeight = (int) TypedValue.applyDimension(1, 30.0f, context.getResources().getDisplayMetrics());
    }

    public void setCircleColor(int color) {
        this.mCircleColor = color;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.Footable
    public boolean draw(Canvas canvas, int left, int top, int right, int bottom) {
        int width = right - left;
        int height = this.mHeight;
        int viewHeight = bottom - top;
        canvas.save();
        canvas.clipRect(left + 5, top + 1, right + 5, bottom - 1);
        this.mPaint.setColor(this.mCircleColor);
        for (int i = 0; i < this.mPice; i++) {
            int angleParam = this.mTime * 5;
            float angle = ((-(((360 / this.mPice) * i) - angleParam)) * this.PI) / 180.0f;
            float radius = height / 4;
            float x = (float) (((double) (width / 2)) + (((double) radius) * Math.cos(angle)));
            float y = (float) (((double) ((Math.max(height, viewHeight) / 2) + top)) + (((double) radius) * Math.sin(angle)));
            canvas.drawCircle(x, y, height / 15, this.mPaint);
        }
        this.mTime++;
        canvas.restore();
        return true;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.Footable
    public int getHeight() {
        return this.mHeight;
    }
}
