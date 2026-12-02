package com.vandenheste.klikr.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.Timer;
import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
public class BeatView extends View {
    private float cx;
    private float cy;
    private Paint mPaint;
    private int radius1;
    private int radius2;
    private int radius3;
    private RectF rectF1;
    private RectF rectF2;
    private int strokeWidth;
    private Timer timer;
    private int type;
    private int width;

    static /* synthetic */ int access$008(BeatView x0) {
        int i = x0.type;
        x0.type = i + 1;
        return i;
    }

    public BeatView(Context context) {
        super(context);
        init();
    }

    public BeatView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BeatView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setColor(-1);
        this.rectF1 = new RectF();
        this.rectF2 = new RectF();
        this.timer = new Timer();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        this.mPaint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(this.cx, this.cy, this.radius1, this.mPaint);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setStrokeWidth(this.strokeWidth);
        this.mPaint.setStrokeCap(Paint.Cap.ROUND);
        if (this.type > 0) {
            canvas.drawArc(this.rectF1, -45.0f, -90.0f, false, this.mPaint);
        }
        if (this.type == 2) {
            canvas.drawArc(this.rectF2, -45.0f, -90.0f, false, this.mPaint);
        }
    }

    @Override // android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) {
            this.width = getWidth();
            this.cx = this.width / 2;
            this.radius1 = this.width / 10;
            this.strokeWidth = this.width / 10;
            this.cy = this.width - (this.radius1 * 2);
            this.radius2 = this.width / 3;
            this.radius3 = (this.width * 3) / 5;
            drawArc(this.rectF1, this.cx, this.cy, this.radius2);
            drawArc(this.rectF2, this.cx, this.cy, this.radius3);
        }
    }

    private void drawArc(RectF rectF, float cx, float cy, float radius) {
        float startX = cx - radius;
        float startY = cy - radius;
        float endX = startX + (2.0f * radius);
        float endY = startY + (2.0f * radius);
        rectF.set(startX, startY, endX, endY);
    }

    public void start() {
        TimerTask task = new TimerTask() { // from class: com.vandenheste.klikr.widget.BeatView.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (BeatView.this.type >= 2) {
                    BeatView.this.type = 0;
                } else {
                    BeatView.access$008(BeatView.this);
                }
                BeatView.this.post(new Runnable() { // from class: com.vandenheste.klikr.widget.BeatView.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        BeatView.this.invalidate();
                    }
                });
            }
        };
        this.timer.schedule(task, 500L, 500L);
    }

    public void stop() {
        this.timer.cancel();
    }
}
