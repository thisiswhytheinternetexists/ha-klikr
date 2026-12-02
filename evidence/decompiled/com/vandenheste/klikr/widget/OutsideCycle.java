package com.vandenheste.klikr.widget;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/* JADX INFO: loaded from: classes.dex */
public class OutsideCycle {
    private float endAngle;
    private int off;
    private Paint paintOut = new Paint();
    private RectF rectF;
    private float startAngle;
    private int strokeWidth;
    private int width;

    public int getOff() {
        return this.off;
    }

    public void setOff(int off) {
        this.off = off;
    }

    public int getStrokeWidth() {
        return this.strokeWidth;
    }

    public void setStrokeWidth(int strokeWidth) {
        this.strokeWidth = strokeWidth;
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int width) {
        this.width = width;
        this.strokeWidth = width / 30;
        this.paintOut.setStrokeWidth(this.strokeWidth);
        int length = (width - (this.strokeWidth / 2)) - this.off;
        this.rectF.set((this.strokeWidth / 2) + this.off, (this.strokeWidth / 2) + this.off, length, length);
    }

    public OutsideCycle() {
        this.paintOut.setAntiAlias(true);
        this.paintOut.setColor(-8531969);
        this.paintOut.setStyle(Paint.Style.STROKE);
        this.rectF = new RectF();
        this.startAngle = -180.0f;
        this.endAngle = 0.0f;
    }

    public float getEndAngle() {
        return this.endAngle;
    }

    public void addEndAngle(float temp) {
        this.endAngle += temp;
    }

    public void setEndAngle(float endAngle) {
        this.endAngle = endAngle;
    }

    public void draw(Canvas canvas) {
        canvas.drawArc(this.rectF, this.startAngle, this.endAngle, false, this.paintOut);
    }
}
