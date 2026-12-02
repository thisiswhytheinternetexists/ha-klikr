package com.vandenheste.klikr.widget;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import com.etek.bluetoothlib.util.KLog;
import com.parse.ParseException;
import com.vandenheste.klikr.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class WheelView extends HorizontalScrollView {
    private long animateTime;
    private List<Integer> backup;
    private View.OnClickListener clickListener;
    private int currentPage;
    private boolean enableEditor;
    private boolean init;
    private int off;
    private int subChildCount;
    private int temp;
    private List<WheelItem> viewList;
    private WheelClickListener wheelClickListener;
    private int width;

    public interface WheelClickListener {
        void clickEvent(View view, int i);
    }

    public WheelView(Context context) {
        super(context);
        this.clickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.widget.WheelView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int devid = ((Integer) view.getTag()).intValue();
                if (WheelView.this.wheelClickListener != null) {
                    WheelView.this.wheelClickListener.clickEvent(view, devid);
                }
            }
        };
        init();
    }

    public WheelView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.clickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.widget.WheelView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int devid = ((Integer) view.getTag()).intValue();
                if (WheelView.this.wheelClickListener != null) {
                    WheelView.this.wheelClickListener.clickEvent(view, devid);
                }
            }
        };
        init();
    }

    public WheelView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.clickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.widget.WheelView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int devid = ((Integer) view.getTag()).intValue();
                if (WheelView.this.wheelClickListener != null) {
                    WheelView.this.wheelClickListener.clickEvent(view, devid);
                }
            }
        };
        init();
    }

    private void init() {
        this.viewList = new ArrayList();
        this.backup = new ArrayList();
        this.animateTime = 600L;
    }

    @Override // android.widget.HorizontalScrollView, android.view.ViewGroup
    public void addView(View child) {
        super.addView(child);
    }

    public void setInit(boolean init) {
        this.init = init;
    }

    public void addItem() {
    }

    @Override // android.widget.HorizontalScrollView, android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (!this.init) {
            this.init = true;
            this.width = getWidth();
            this.viewList.clear();
            ViewGroup root = (ViewGroup) getChildAt(0);
            if (root != null) {
                reLayoutChild(root);
                if (this.enableEditor) {
                    enableEditorNotBackUp();
                } else {
                    disableEditor();
                }
            }
        }
    }

    private void reLayoutChild(ViewGroup root) {
        int height = getHeight();
        int margin = (this.width - (height * 3)) / 2;
        this.off = margin + height;
        this.subChildCount = root.getChildCount();
        KLog.d(" subChildCount = " + this.subChildCount);
        if (this.subChildCount == 1) {
            View childAt = root.getChildAt(0);
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) childAt.getLayoutParams();
            params.width = height;
            params.height = height;
            params.leftMargin = margin + height;
            childAt.setLayoutParams(params);
            setImageAlpha(childAt, 255);
            WheelItem bean = new WheelItem();
            bean.animator = new ObjectAnimator();
            bean.item = childAt;
            bean.position = 1;
            bean.i = 1;
            this.viewList.add(bean);
            return;
        }
        for (int i = 0; i < this.subChildCount; i++) {
            View childAt2 = root.getChildAt(i);
            FrameLayout.LayoutParams params2 = (FrameLayout.LayoutParams) childAt2.getLayoutParams();
            params2.width = height;
            params2.height = height;
            params2.leftMargin = (margin + height) * i;
            childAt2.setLayoutParams(params2);
            if (i == 1) {
                setImageAlpha(childAt2, 255);
            } else {
                setImageAlpha(childAt2, ParseException.CACHE_MISS);
            }
            WheelItem bean2 = new WheelItem();
            bean2.animator = new ObjectAnimator();
            bean2.item = childAt2;
            bean2.position = i;
            bean2.i = i + 1;
            this.viewList.add(bean2);
        }
    }

    private void setImageAlpha(View childAt, int alpha) {
        ImageView iv_item = (ImageView) childAt.findViewById(R.id.iv_item);
        if (iv_item.getImageAlpha() != alpha) {
            iv_item.setImageAlpha(alpha);
        }
    }

    @Override // android.widget.HorizontalScrollView, android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        return true;
    }

    public void smoothScrollToNextPage() {
        scrollToNextPag();
    }

    private void scrollToNextPag() {
        for (int i = 0; i < this.viewList.size(); i++) {
            scrollNextLessViews(this.viewList.get(i));
        }
    }

    public void scrollToNextPag(int times) {
        for (int i = 0; i < times; i++) {
            for (int j = 0; j < this.viewList.size(); j++) {
                WheelItem bean = this.viewList.get(j);
                if (bean.position > 0) {
                    bean.position--;
                } else {
                    bean.position = this.subChildCount - 1;
                }
            }
        }
        for (int i2 = 0; i2 < this.viewList.size(); i2++) {
            WheelItem bean2 = this.viewList.get(i2);
            View view = bean2.item;
            int pos = bean2.position;
            view.setX(this.off * pos);
            if (bean2.position == 1) {
                setImageAlpha(bean2.item, 255);
            } else {
                setImageAlpha(bean2.item, ParseException.CACHE_MISS);
            }
        }
    }

    private void scrollNextMoreViews(WheelItem bean) {
        View view = bean.item;
        if (bean.position < 3) {
            bean.position++;
            int pos = bean.position;
            ObjectAnimator objectAnimator = ObjectAnimator.ofFloat(view, "x", view.getX(), this.off * pos).setDuration(this.animateTime);
            objectAnimator.start();
            return;
        }
        if (bean.position < this.subChildCount - 1) {
            bean.position++;
        } else {
            bean.position = 0;
        }
        int pos2 = bean.position;
        ObjectAnimator objectAnimator2 = ObjectAnimator.ofFloat(view, "x", view.getX(), this.off * pos2).setDuration(this.animateTime);
        objectAnimator2.start();
    }

    private void scrollNextLessViews(WheelItem bean) {
        View view = bean.item;
        if (bean.position < this.subChildCount - 1) {
            bean.position++;
            int pos = bean.position;
            bean.animator.setTarget(view);
            bean.animator.setDuration(this.animateTime);
            bean.animator.setPropertyName("x");
            bean.animator.setFloatValues(view.getX(), this.off * pos);
            bean.animator.start();
        } else {
            bean.position = 0;
            int pos2 = bean.position;
            bean.animator.setTarget(view);
            bean.animator.setDuration(this.animateTime);
            bean.animator.setPropertyName("x");
            bean.animator.setFloatValues(view.getX(), this.off * pos2);
            bean.animator.start();
        }
        if (bean.position == 1) {
            setImageAlpha(bean.item, 255);
        } else {
            setImageAlpha(bean.item, ParseException.CACHE_MISS);
        }
    }

    public void smoothScrollToPrePage() {
        for (int i = 0; i < this.viewList.size(); i++) {
            scrollPrepageMoreViews(this.viewList.get(i));
        }
    }

    private void scrollPrepageMoreViews(WheelItem bean) {
        View view = bean.item;
        if (bean.position > 0) {
            bean.position--;
            int pos = bean.position;
            bean.animator.setTarget(view);
            bean.animator.setDuration(this.animateTime);
            bean.animator.setPropertyName("x");
            bean.animator.setFloatValues(view.getX(), this.off * pos);
            bean.animator.start();
        } else {
            bean.position = this.viewList.size() - 1;
            int pos2 = bean.position;
            bean.animator.setTarget(view);
            bean.animator.setDuration(this.animateTime);
            bean.animator.setPropertyName("x");
            bean.animator.setFloatValues(view.getX(), this.off * pos2);
            bean.animator.start();
        }
        if (bean.position == 1) {
            setImageAlpha(bean.item, 255);
        } else {
            setImageAlpha(bean.item, ParseException.CACHE_MISS);
        }
    }

    public void enableEditor() {
        this.enableEditor = true;
        ViewGroup root = (ViewGroup) getChildAt(0);
        this.backup.clear();
        if (root != null) {
            int len = root.getChildCount();
            for (int i = 0; i < len; i++) {
                View childAt = root.getChildAt(i);
                ImageView iv_cycle = (ImageView) childAt.findViewById(R.id.iv_cycle);
                if (iv_cycle != null) {
                    iv_cycle.setVisibility(0);
                }
                childAt.setOnClickListener(this.clickListener);
                KLog.d("pos = " + this.viewList.get(i).position);
                KLog.d("x = " + this.viewList.get(i).item.getX());
                this.backup.add(Integer.valueOf((int) childAt.getX()));
            }
        }
    }

    public void enableEditorNotBackUp() {
        this.enableEditor = true;
        ViewGroup root = (ViewGroup) getChildAt(0);
        if (root != null) {
            int len = root.getChildCount();
            for (int i = 0; i < len; i++) {
                View childAt = root.getChildAt(i);
                ImageView iv_cycle = (ImageView) childAt.findViewById(R.id.iv_cycle);
                if (iv_cycle != null) {
                    iv_cycle.setVisibility(0);
                }
                childAt.setOnClickListener(this.clickListener);
                KLog.d("pos = " + this.viewList.get(i).position);
                KLog.d("x = " + this.viewList.get(i).item.getX());
            }
        }
    }

    public void recover() {
        if (this.backup.size() == this.viewList.size()) {
            for (int i = 0; i < this.backup.size(); i++) {
                int x = this.backup.get(i).intValue();
                int pos = x / this.off;
                KLog.d("pos = " + pos);
                KLog.d("x = " + x);
                WheelItem item = this.viewList.get(i);
                item.position = pos;
                item.item.setX(x);
                if (pos == 1) {
                    setImageAlpha(item.item, 255);
                } else {
                    setImageAlpha(item.item, ParseException.CACHE_MISS);
                }
            }
        }
    }

    public void refreshPos() {
        int len = this.viewList.size();
        if (len >= 2) {
            for (int i = 0; i < len; i++) {
                WheelItem temp = this.viewList.get(i);
                if (temp.position < len - 1) {
                    temp.position++;
                } else {
                    temp.position = 0;
                }
                temp.item.setX(this.off * temp.position);
                if (temp.position == 1) {
                    setImageAlpha(temp.item, 255);
                } else {
                    setImageAlpha(temp.item, ParseException.CACHE_MISS);
                }
            }
        }
    }

    public void disableEditor() {
        this.enableEditor = false;
        ViewGroup root = (ViewGroup) getChildAt(0);
        if (root != null) {
            int len = root.getChildCount();
            for (int i = 0; i < len; i++) {
                View childAt = root.getChildAt(i);
                ImageView iv_cycle = (ImageView) childAt.findViewById(R.id.iv_cycle);
                if (iv_cycle != null) {
                    iv_cycle.setVisibility(8);
                }
                childAt.setOnClickListener(null);
                childAt.setClickable(false);
            }
        }
    }

    public void setWheelClickListener(WheelClickListener wheelClickListener) {
        this.wheelClickListener = wheelClickListener;
    }

    public void setCurrentItem(int realpos) {
        for (int i = 0; i < this.viewList.size(); i++) {
            WheelItem item = this.viewList.get(i);
            Object tag = item.item.getTag();
            if (tag != null) {
                ((Integer) tag).intValue();
            }
        }
    }
}
