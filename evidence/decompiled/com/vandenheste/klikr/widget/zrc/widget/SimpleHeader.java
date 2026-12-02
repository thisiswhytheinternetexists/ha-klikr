package com.vandenheste.klikr.widget.zrc.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.Log;
import android.util.TypedValue;
import android.widget.Toast;
import com.facebook.drawee.generic.GenericDraweeHierarchyBuilder;

/* JADX INFO: loaded from: classes.dex */
public class SimpleHeader implements Headable {
    private float mCircleRadius;
    private float mFontOffset;
    private int mHeight;
    private String mMsg;
    private int mPointColor;
    private float mPointRadius;
    private int mTextColor;
    private float PI = 3.1415927f;
    private int mState = 0;
    private int mPice = 6;
    private int mTime = 0;
    private boolean isClipCanvas = true;
    private Paint mPaint = new Paint();

    public SimpleHeader(Context context) {
        this.mHeight = 0;
        this.mPointRadius = 0.0f;
        this.mCircleRadius = 0.0f;
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStyle(Paint.Style.FILL);
        int fontSize = (int) TypedValue.applyDimension(2, 20.0f, context.getResources().getDisplayMetrics());
        this.mPaint.setTextSize(fontSize);
        this.mPaint.setTextAlign(Paint.Align.CENTER);
        this.mTextColor = -1;
        this.mPointColor = -1;
        this.mFontOffset = (-(this.mPaint.getFontMetrics().top + this.mPaint.getFontMetrics().bottom)) / 2.0f;
        this.mHeight = (int) TypedValue.applyDimension(1, 45.0f, context.getResources().getDisplayMetrics());
        this.mPointRadius = TypedValue.applyDimension(1, 2.5f, context.getResources().getDisplayMetrics());
        this.mCircleRadius = this.mPointRadius * 3.5f;
    }

    public void setTextColor(int color) {
        this.mTextColor = color;
    }

    public void setCircleColor(int color) {
        this.mPointColor = color;
    }

    public void setIsClipCanvas(boolean bool) {
        this.isClipCanvas = bool;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.Headable
    public void stateChange(int state, String msg) {
        if (this.mState != state) {
            this.mTime = 0;
        }
        this.mState = state;
        this.mMsg = msg;
        Log.d("zzSTATE", state + "");
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.Headable
    public int getState() {
        return this.mState;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.Headable
    public boolean draw(Canvas canvas, int left, int top, int right, int bottom) {
        String text;
        float y;
        String text2;
        float y2;
        double d;
        double d2;
        double dSin;
        double d3;
        double d4;
        double dSin2;
        float radiusParam;
        boolean more = false;
        int width = right - left;
        int height = this.mHeight;
        int offset = bottom - top;
        canvas.save();
        if (this.isClipCanvas) {
            canvas.clipRect(left + 5, 1, right + 5, bottom - 1);
        }
        switch (this.mState) {
            case 1:
                more = true;
                this.mPaint.setColor(this.mPointColor);
                for (int i = 0; i < this.mPice; i++) {
                    int angleParam = this.mTime * 5;
                    float angle = ((-(((360 / this.mPice) * i) - angleParam)) * this.PI) / 180.0f;
                    float radius = this.mCircleRadius;
                    float x = (float) (((double) (width / 2)) + (((double) radius) * Math.cos(angle)));
                    if (offset < height) {
                        d3 = offset - (height / 2);
                        d4 = radius;
                        dSin2 = Math.sin(angle);
                    } else {
                        d3 = offset / 2;
                        d4 = radius;
                        dSin2 = Math.sin(angle);
                    }
                    float y3 = (float) (d3 + (d4 * dSin2));
                    canvas.drawCircle(x, top + y3, this.mPointRadius, this.mPaint);
                }
                this.mTime++;
                break;
            case 2:
            case 3:
                more = true;
                int time = this.mTime;
                if (time < 30) {
                    this.mPaint.setColor(this.mPointColor);
                    for (int i2 = 0; i2 < this.mPice; i2++) {
                        int angleParam2 = this.mTime * 10;
                        float angle2 = ((-(((360 / this.mPice) * i2) - angleParam2)) * this.PI) / 180.0f;
                        float radius2 = this.mCircleRadius + (time * this.mCircleRadius);
                        float x2 = (float) (((double) (width / 2)) + (((double) radius2) * Math.cos(angle2)));
                        if (offset < height) {
                            d = offset - (height / 2);
                            d2 = radius2;
                            dSin = Math.sin(angle2);
                        } else {
                            d = offset / 2;
                            d2 = radius2;
                            dSin = Math.sin(angle2);
                        }
                        float y4 = (float) (d + (d2 * dSin));
                        canvas.drawCircle(x2, top + y4, this.mPointRadius, this.mPaint);
                    }
                    this.mPaint.setColor(this.mTextColor);
                    this.mPaint.setAlpha((time * 255) / 30);
                    if (this.mMsg != null) {
                        text2 = this.mMsg;
                    } else {
                        text2 = this.mState == 2 ? "加载成功" : "加载失败";
                    }
                    if (offset < height) {
                        y2 = offset - (height / 2);
                    } else {
                        y2 = offset / 2;
                    }
                    canvas.drawText(text2, width / 2, top + y2 + this.mFontOffset, this.mPaint);
                } else {
                    this.mPaint.setColor(this.mTextColor);
                    if (this.mMsg != null) {
                        text = this.mMsg;
                    } else {
                        text = this.mState == 2 ? "加载成功" : "加载失败";
                    }
                    if (offset < height) {
                        y = offset - (height / 2);
                        this.mPaint.setAlpha((offset * 255) / height);
                    } else {
                        y = offset / 2;
                    }
                    canvas.drawText(text, width / 2, top + y + this.mFontOffset, this.mPaint);
                }
                this.mTime++;
                break;
            case 4:
            case 5:
                if (offset >= 10) {
                    this.mPaint.setColor(this.mPointColor);
                    for (int i3 = 0; i3 < this.mPice; i3++) {
                        int angleParam3 = offset < (height * 3) / 4 ? ((offset * 16) / height) - 3 : ((offset * GenericDraweeHierarchyBuilder.DEFAULT_FADE_DURATION) / height) - 217;
                        float angle3 = ((-(((360 / this.mPice) * i3) - angleParam3)) * this.PI) / 180.0f;
                        if (offset <= height) {
                            float radiusParam2 = offset / height;
                            float radiusParam3 = 1.0f - radiusParam2;
                            radiusParam = 1.0f - (radiusParam3 * radiusParam3);
                        } else {
                            radiusParam = 1.0f;
                        }
                        float radius3 = (width / 2) - (((width / 2) - this.mCircleRadius) * radiusParam);
                        float x3 = (float) (((double) (width / 2)) + (((double) radius3) * Math.cos(angle3)));
                        float y5 = (float) (((double) (offset / 2)) + (((double) radius3) * Math.sin(angle3)));
                        canvas.drawCircle(x3, top + y5, this.mPointRadius, this.mPaint);
                    }
                }
                break;
        }
        canvas.restore();
        return more;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.Headable
    public void toastResultInOtherWay(Context context, int state) {
        if (state != 2 && state == 3) {
            Toast.makeText(context, this.mMsg != null ? this.mMsg : "加载失败", 0).show();
        }
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.Headable
    public int getHeight() {
        return this.mHeight;
    }
}
