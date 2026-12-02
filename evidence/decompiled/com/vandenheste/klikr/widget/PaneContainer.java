package com.vandenheste.klikr.widget;

import android.content.Context;
import android.support.v4.view.ViewConfigurationCompat;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import com.etek.bluetoothlib.util.KLog;

/* JADX INFO: loaded from: classes.dex */
public class PaneContainer extends FrameLayout {
    private static final int INVALID_POINTER = -1;
    private ScrollListener listener;
    private int mActivePointerId;
    private GestureDetector mGestureDetector;
    View.OnTouchListener mGestureListener;
    private boolean mIsBeingDragged;
    private boolean mIsDragged;
    private float mLastMotionX;
    private float mLastMotionY;
    private float mLastStartX;
    private float mLastStartY;
    boolean mScrolling;
    private int mTouchSlop;
    private int startX;
    private float touchDownX;

    public interface ScrollListener {
        void scrollLeft();

        void scrollRight();
    }

    public PaneContainer(Context context) {
        super(context);
        init();
    }

    public PaneContainer(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PaneContainer(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    void init() {
        Context context = getContext();
        ViewConfiguration configuration = ViewConfiguration.get(context);
        float f = context.getResources().getDisplayMetrics().density;
        this.mTouchSlop = ViewConfigurationCompat.getScaledPagingTouchSlop(configuration);
    }

    public void setListener(ScrollListener listener) {
        this.listener = listener;
    }

    @Override // android.view.ViewGroup
    public void addView(View child) {
        super.addView(child);
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                this.touchDownX = event.getX();
                this.startX = getScrollX();
                this.mScrolling = false;
                break;
            case 1:
                System.out.println("onInterceptTouchEvent ACTION_UP");
                this.mScrolling = false;
                break;
            case 2:
                System.out.println("onInterceptTouchEvent ACTION_MOVE");
                if (Math.abs(this.touchDownX - event.getX()) >= this.mTouchSlop) {
                    this.mScrolling = true;
                } else {
                    this.mScrolling = false;
                }
                break;
        }
        return this.mScrolling;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                System.out.println("ACTION_DOWN");
                break;
            case 1:
                System.out.println("ACTION_UP");
                break;
            case 2:
                System.out.println("ACTION_MOVE");
                int offsetX = Float.valueOf(this.touchDownX - event.getX()).intValue();
                KLog.d("offsetX = " + offsetX);
                if (Math.abs(offsetX) >= this.mTouchSlop) {
                    if (offsetX > 0 && this.listener != null) {
                        this.listener.scrollRight();
                    }
                    if (offsetX < 0 && this.listener != null) {
                        this.listener.scrollLeft();
                        break;
                    }
                }
                break;
        }
        return true;
    }
}
