package com.vandenheste.klikr.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import com.parse.ParseException;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class CycleControlView extends View {
    private String MAX;
    private String MIN;
    private String TEMPERATURE;
    private int Y;
    private int cX;
    private int cY;
    private boolean clockwise;
    private float cycles;
    private boolean enable;
    private int fontHeight;
    private int fontWidth;
    private Paint mPaint;
    private Paint mTextPaint;
    private int off;
    private OutsideCycle outsideCycle;
    private boolean preClockwise;
    private ProgressLisnter progressLisnter;
    private int startX;
    private int startY;
    private int strokeWidth;
    private float tempAngle;
    private float tempCycles;
    private int tempSX;
    private int tempSY;
    private float unit;
    private int width;

    public interface ProgressLisnter {
        void finish(int i);

        void progress(int i);
    }

    public void setProgressLisnter(ProgressLisnter progressLisnter) {
        this.progressLisnter = progressLisnter;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public CycleControlView(Context context) {
        super(context);
        this.MAX = null;
        this.MIN = null;
        this.TEMPERATURE = "";
        init(context);
    }

    public CycleControlView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.MAX = null;
        this.MIN = null;
        this.TEMPERATURE = "";
        init(context);
    }

    public CycleControlView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.MAX = null;
        this.MIN = null;
        this.TEMPERATURE = "";
        init(context);
    }

    private void init(Context context) {
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setColor(1728053247);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mTextPaint = new Paint();
        this.mTextPaint.setAntiAlias(true);
        this.mTextPaint.setColor(-1);
        this.outsideCycle = new OutsideCycle();
        this.unit = 12.857142f;
        this.TEMPERATURE = context.getString(R.string.device_ac_temp);
        this.MIN = getResources().getString(R.string.device_ac_min);
        this.MAX = getResources().getString(R.string.device_ac_max);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int radius = ((((this.width / 2) - this.strokeWidth) - this.off) - (this.outsideCycle.getStrokeWidth() / 2)) - this.outsideCycle.getOff();
        canvas.drawCircle(this.cX, this.cY, radius, this.mPaint);
        this.outsideCycle.draw(canvas);
        canvas.drawText(this.MIN, 0.0f, (this.width / 2) + this.fontHeight, this.mTextPaint);
        canvas.drawText(this.MAX, this.width - this.fontWidth, (this.width / 2) + this.fontHeight, this.mTextPaint);
        canvas.drawText(this.TEMPERATURE, (this.width - getTextLength(this.TEMPERATURE)) / 2.0f, this.width / 2, this.mTextPaint);
    }

    @Override // android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) {
            this.width = getWidth();
            this.strokeWidth = this.width / ParseException.CACHE_MISS;
            this.mPaint.setStrokeWidth(this.strokeWidth);
            this.mTextPaint.setTextSize(this.width / 15);
            this.off = this.width / 25;
            this.fontWidth = (int) getTextLength(this.MAX);
            this.outsideCycle.setOff((this.fontWidth - this.off) - this.strokeWidth);
            this.outsideCycle.setWidth(this.width);
            this.fontHeight = getFontHeight();
            this.cX = this.width / 2;
            this.cY = this.width / 2;
            this.Y = ((this.fontWidth - this.off) - this.strokeWidth) + (this.width / 30);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (!this.enable) {
            return super.onTouchEvent(event);
        }
        switch (event.getAction()) {
            case 0:
                this.startX = (int) event.getX();
                this.startY = (int) event.getY();
                this.tempSX = this.startX;
                this.tempSY = this.startY;
                this.cycles = 0.0f;
                this.tempAngle = this.outsideCycle.getEndAngle();
                if (this.startY < this.Y) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                    return true;
                }
                getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case 1:
            case 3:
                if (this.startY < this.Y) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                    return true;
                }
                if (this.progressLisnter != null) {
                    int end = (int) (this.outsideCycle.getEndAngle() / this.unit);
                    this.progressLisnter.finish(end + 16);
                }
                return true;
            case 2:
                if (this.startY < this.Y) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                    return true;
                }
                int tempX = (int) event.getX();
                int tempY = (int) event.getY();
                int a = calcaulateLength(tempX - this.startX, tempY - this.startY);
                int b = calcaulateLength(tempX - this.cX, tempY - this.cY);
                int c = calcaulateLength(this.startX - this.cX, this.startY - this.cY);
                double degrees = calculateDegree(a, b, c);
                if (degrees < 90.0d) {
                    this.tempCycles = (float) (degrees / 90.0d);
                }
                if (degrees >= 90.0d) {
                    this.cycles += 1.0f;
                    this.tempCycles = 0.0f;
                    this.startX = tempX;
                    this.startY = tempY;
                }
                this.clockwise = isClockwise(this.startX, this.startY, tempX, tempY);
                if (this.clockwise) {
                    if (this.clockwise != this.preClockwise) {
                        this.preClockwise = this.clockwise;
                        this.tempCycles = 0.0f;
                        this.cycles = 0.0f;
                        this.tempAngle = this.outsideCycle.getEndAngle();
                    }
                } else if (this.clockwise != this.preClockwise) {
                    this.preClockwise = this.clockwise;
                    this.tempCycles = 0.0f;
                    this.cycles = 0.0f;
                    this.tempAngle = this.outsideCycle.getEndAngle();
                }
                if (this.clockwise) {
                    float sweep = this.tempAngle + ((this.tempCycles + this.cycles) * this.unit);
                    if (sweep <= 180.0f) {
                        this.outsideCycle.setEndAngle(sweep);
                        invalidate();
                    } else {
                        this.outsideCycle.setEndAngle(180.0f);
                    }
                } else {
                    float sweep2 = this.tempAngle + ((-(this.tempCycles + this.cycles)) * this.unit);
                    if (sweep2 >= 0.0f) {
                        this.outsideCycle.setEndAngle(sweep2);
                        invalidate();
                    } else {
                        this.outsideCycle.setEndAngle(0.0f);
                    }
                }
                int progress = (int) (this.outsideCycle.getEndAngle() / this.unit);
                if (this.progressLisnter != null) {
                    this.progressLisnter.progress(progress + 16);
                }
                return true;
            default:
                return true;
        }
    }

    @Override // android.view.View
    public boolean dispatchTouchEvent(MotionEvent event) {
        super.dispatchTouchEvent(event);
        return true;
    }

    public void setProgress(int temp) {
        this.outsideCycle.setEndAngle((temp - 16) * this.unit);
        invalidate();
    }

    private boolean isClockwise(int sX, int sY, int eX, int eY) {
        if (sX <= this.width / 2 && sY <= this.width / 2) {
            if (eX <= this.width / 2 && eY <= this.width / 2) {
                return sY - eY >= 0;
            }
            if (eX >= this.width / 2 && eY <= this.width / 2) {
                return sX - eX <= 0;
            }
        }
        if (sX >= this.width / 2 && sY <= this.width / 2) {
            if (eX >= this.width / 2 && eY <= this.width / 2) {
                return sX - eX <= 0;
            }
            if (eX >= this.width / 2 && eY >= this.width / 2) {
                return sY - eY <= 0;
            }
        }
        if (sX >= this.width / 2 && sY >= this.width / 2) {
            if (eX >= this.width / 2 && eY >= this.width / 2) {
                return sY - eY <= 0;
            }
            if (eX <= this.width / 2 && eY >= this.width / 2) {
                return sX - eX >= 0;
            }
        }
        if (sX <= this.width / 2 && sY >= this.width / 2) {
            if (eX <= this.width / 2 && eY >= this.width / 2) {
                return sX - eX >= 0;
            }
            if (eX <= this.width / 2 && eY <= this.width / 2) {
                return sY - eY >= 0;
            }
        }
        return false;
    }

    public float calculateTan(float x, float y) {
        float temp = (y - this.cY) / (x - this.cX);
        return temp;
    }

    private double calculateDegree(int a, int b, int c) {
        double aCos = Math.acos(((double) (((b * b) + (c * c)) - (a * a))) / ((2.0d * ((double) b)) * ((double) c)));
        return Math.toDegrees(aCos);
    }

    private int calcaulateLength(int xOff, int yOff) {
        int result = (xOff * xOff) + (yOff * yOff);
        return (int) Math.sqrt(result);
    }

    private float getTextLength(String displayText) {
        return this.mTextPaint.measureText(displayText);
    }

    public int getFontHeight() {
        Paint.FontMetrics fm = this.mTextPaint.getFontMetrics();
        return ((int) Math.ceil(fm.descent - fm.top)) + 2;
    }
}
