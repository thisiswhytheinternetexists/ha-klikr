package com.vandenheste.klikr.widget;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.etek.bluetoothlib.util.KLog;
import com.parse.ParseException;
import com.vandenheste.klikr.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class CustomFrameLayout extends FrameLayout {
    private long animateTime;
    private AnimatorSet animatorSet;
    private View.OnClickListener clickListener;
    private int currentPage;
    private boolean enableEditor;
    private boolean init;
    private int off;
    private int subChildCount;
    private List<WheelItem> viewList;
    private WheelClickListener wheelClickListener;
    private int width;

    public interface WheelClickListener {
        void clickEvent(View view, int i);
    }

    public CustomFrameLayout(Context context) {
        super(context);
        this.clickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.widget.CustomFrameLayout.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int devid = ((Integer) view.getTag()).intValue();
                if (CustomFrameLayout.this.wheelClickListener != null) {
                    CustomFrameLayout.this.wheelClickListener.clickEvent(view, devid);
                }
            }
        };
        init();
    }

    public CustomFrameLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.clickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.widget.CustomFrameLayout.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int devid = ((Integer) view.getTag()).intValue();
                if (CustomFrameLayout.this.wheelClickListener != null) {
                    CustomFrameLayout.this.wheelClickListener.clickEvent(view, devid);
                }
            }
        };
        init();
    }

    public CustomFrameLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.clickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.widget.CustomFrameLayout.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int devid = ((Integer) view.getTag()).intValue();
                if (CustomFrameLayout.this.wheelClickListener != null) {
                    CustomFrameLayout.this.wheelClickListener.clickEvent(view, devid);
                }
            }
        };
        init();
    }

    private void init() {
        this.animatorSet = new AnimatorSet();
        this.viewList = new ArrayList();
        this.animateTime = 500L;
    }

    public void setItem() {
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        KLog.d(" onLayout = ");
        super.onLayout(changed, l, t, r, b);
        if (!this.init) {
            this.init = true;
            this.width = getWidth();
            reLayoutChild();
            if (this.enableEditor) {
                enableEditor();
            } else {
                disableEditor();
            }
        }
    }

    private void reLayoutChild() {
        int height = getHeight();
        int margin = (this.width - (height * 3)) / 2;
        this.off = margin + height;
        this.subChildCount = getChildCount();
        if (this.subChildCount == 1) {
            View childAt = getChildAt(0);
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) childAt.getLayoutParams();
            params.width = height;
            params.height = height;
            params.leftMargin = margin + height;
            childAt.setLayoutParams(params);
            setImageAlpha(childAt, 255);
            WheelItem bean = new WheelItem();
            bean.item = childAt;
            bean.position = 1;
            bean.i = 1;
            this.viewList.add(bean);
            return;
        }
        for (int i = 0; i < this.subChildCount; i++) {
            View childAt2 = getChildAt(i);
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
            bean2.item = childAt2;
            bean2.position = i;
            bean2.i = i + 1;
            this.viewList.add(bean2);
        }
    }

    public void setInit(boolean init) {
        this.init = init;
    }

    private void setImageAlpha(View childAt, int alpha) {
        ImageView iv_item = (ImageView) childAt.findViewById(R.id.iv_item);
        if (iv_item.getImageAlpha() != alpha) {
            iv_item.setImageAlpha(alpha);
        }
    }

    public void smoothScrollToNextPage() {
        scrollToNextPag();
    }

    private void scrollToNextPag() {
        for (int i = 0; i < this.viewList.size(); i++) {
            scrollNextLessViews(this.viewList.get(i));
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
        KLog.d("view.getX()= " + view.getX());
        if (bean.position < this.subChildCount - 1) {
            bean.position++;
            int pos = bean.position;
            ObjectAnimator objectAnimator = ObjectAnimator.ofFloat(view, "x", view.getX(), this.off * pos).setDuration(this.animateTime);
            objectAnimator.start();
        } else {
            bean.position = 0;
            int pos2 = bean.position;
            ObjectAnimator objectAnimator2 = ObjectAnimator.ofFloat(view, "x", view.getX(), this.off * pos2).setDuration(this.animateTime);
            objectAnimator2.start();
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
            ObjectAnimator objectAnimator = ObjectAnimator.ofFloat(view, "x", view.getX(), this.off * pos).setDuration(this.animateTime);
            objectAnimator.start();
        } else {
            bean.position = this.viewList.size() - 1;
            int pos2 = bean.position;
            ObjectAnimator objectAnimator2 = ObjectAnimator.ofFloat(view, "x", view.getX(), this.off * pos2).setDuration(this.animateTime);
            objectAnimator2.start();
        }
        if (bean.position == 1) {
            setImageAlpha(bean.item, 255);
        } else {
            setImageAlpha(bean.item, ParseException.CACHE_MISS);
        }
    }

    public void enableEditor() {
        this.enableEditor = true;
        int len = getChildCount();
        for (int i = 0; i < len; i++) {
            View childAt = getChildAt(i);
            ImageView iv_cycle = (ImageView) childAt.findViewById(R.id.iv_cycle);
            if (iv_cycle != null) {
                iv_cycle.setVisibility(0);
            }
            childAt.setOnClickListener(this.clickListener);
        }
    }

    public void disableEditor() {
        this.enableEditor = false;
        int len = getChildCount();
        for (int i = 0; i < len; i++) {
            View childAt = getChildAt(i);
            ImageView iv_cycle = (ImageView) childAt.findViewById(R.id.iv_cycle);
            if (iv_cycle != null) {
                iv_cycle.setVisibility(8);
            }
            childAt.setOnClickListener(null);
            childAt.setClickable(false);
        }
    }

    public void setWheelClickListener(WheelClickListener wheelClickListener) {
        this.wheelClickListener = wheelClickListener;
    }
}
