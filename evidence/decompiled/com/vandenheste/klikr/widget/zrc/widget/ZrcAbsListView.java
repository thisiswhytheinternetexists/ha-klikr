package com.vandenheste.klikr.widget.zrc.widget;

import android.R;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.v4.media.TransportMediator;
import android.support.v4.util.LongSparseArray;
import android.support.v4.util.SparseArrayCompat;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewDebug;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.widget.ListAdapter;
import android.widget.Scroller;
import com.vandenheste.klikr.widget.zrc.util.APIUtil;
import com.vandenheste.klikr.widget.zrc.widget.ZrcListView;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class ZrcAbsListView extends ZrcAdapterView<ListAdapter> implements ViewTreeObserver.OnTouchModeChangeListener {
    private static final int INVALID_POINTER = -1;
    static final int LAYOUT_FORCE_BOTTOM = 3;
    static final int LAYOUT_FORCE_TOP = 1;
    static final int LAYOUT_NORMAL = 0;
    public static final int[] NOTHING = {0};
    static final int TOUCH_MODE_DONE_WAITING = 2;
    static final int TOUCH_MODE_DOWN = 0;
    static final int TOUCH_MODE_FLING = 4;
    static final int TOUCH_MODE_INVALID = -2;
    private static final int TOUCH_MODE_OFF = 1;
    private static final int TOUCH_MODE_ON = 0;
    static final int TOUCH_MODE_RESCROLL = 5;
    static final int TOUCH_MODE_REST = -1;
    static final int TOUCH_MODE_SCROLL = 3;
    static final int TOUCH_MODE_TAP = 1;
    private static final int TOUCH_MODE_UNKNOWN = -1;
    public static final int TRANSCRIPT_MODE_ALWAYS_SCROLL = 2;
    public static final int TRANSCRIPT_MODE_DISABLED = 0;
    public static final int TRANSCRIPT_MODE_NORMAL = 1;
    private boolean isLoadMoreOn;
    private boolean isLoadingMore;
    private boolean isRefreshing;
    private int mActivePointerId;
    ListAdapter mAdapter;
    boolean mAdapterHasStableIds;
    private int mCacheColorHint;
    boolean mCachingActive;
    boolean mCachingStarted;
    private Runnable mClearScrollingCache;
    AdapterDataSetObserver mDataSetObserver;
    protected float mDensity;
    boolean mDrawSelectorOnTop;
    protected int mFirstTopOffset;
    private FlingRunnable mFlingRunnable;
    protected boolean mIsAttached;
    private boolean mIsChildViewEnabled;
    final boolean[] mIsScrap;
    protected int mLastBottomOffset;
    private int mLastScrollState;
    private int mLastTouchMode;
    int mLastY;
    int mLayoutMode;
    Rect mListPadding;
    private Runnable mLongPressRunnable;
    private int mMaximumVelocity;
    private int mMinimumVelocity;
    int mMotionCorrection;
    int mMotionPosition;
    int mMotionX;
    int mMotionY;
    private ZrcListView.OnScrollListener mOnScrollListener;
    private CheckForLongPress mPendingCheckForLongPress;
    private Runnable mPendingCheckForTap;
    private PerformClick mPerformClick;
    Runnable mPositionScrollAfterLayout;
    final RecycleBin mRecycler;
    private Runnable mResetRunnable;
    View mScrollDown;
    private int mScrollState;
    View mScrollUp;
    boolean mScrollingCacheEnabled;
    Drawable mSelector;
    int mSelectorPosition;
    Rect mSelectorRect;
    private boolean mSmoothScrollbarEnabled;
    private Rect mTouchFrame;
    int mTouchMode;
    private Runnable mTouchModeReset;
    private int mTouchSlop;
    private int mTranscriptMode;
    private float mVelocityScale;
    private VelocityTracker mVelocityTracker;
    private float mVerticalScrollFactor;
    int mWidthMeasureSpec;
    private Footable mZrcFooter;
    private Headable mZrcHeader;
    private ZrcListView.OnStartListener onLoadMoreStart;
    private ZrcListView.OnStartListener onRefreshStart;
    private ZrcListView.OnScrollStateListener onScrollStateListener;
    protected boolean showHeader;

    public interface RecyclerListener {
        void onMovedToScrapHeap(View view);
    }

    abstract void fillGap(boolean z);

    abstract int findMotionRow(int i);

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup
    public /* bridge */ /* synthetic */ void addView(View view) {
        super.addView(view);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup
    public /* bridge */ /* synthetic */ void addView(View view, int i) {
        super.addView(view, i);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup
    public /* bridge */ /* synthetic */ void addView(View view, int i, ViewGroup.LayoutParams layoutParams) {
        super.addView(view, i, layoutParams);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup, android.view.ViewManager
    public /* bridge */ /* synthetic */ void addView(View view, ViewGroup.LayoutParams layoutParams) {
        super.addView(view, layoutParams);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ int getCount() {
        return super.getCount();
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ View getEmptyView() {
        return super.getEmptyView();
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ int getFirstVisiblePosition() {
        return super.getFirstVisiblePosition();
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ Object getItemAtPosition(int i) {
        return super.getItemAtPosition(i);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ long getItemIdAtPosition(int i) {
        return super.getItemIdAtPosition(i);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ int getLastVisiblePosition() {
        return super.getLastVisiblePosition();
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ int getPositionForView(View view) {
        return super.getPositionForView(view);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup
    public /* bridge */ /* synthetic */ void removeAllViews() {
        super.removeAllViews();
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup, android.view.ViewManager
    public /* bridge */ /* synthetic */ void removeView(View view) {
        super.removeView(view);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup
    public /* bridge */ /* synthetic */ void removeViewAt(int i) {
        super.removeViewAt(i);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    @TargetApi(16)
    public /* bridge */ /* synthetic */ void setEmptyView(View view) {
        super.setEmptyView(view);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.View
    public /* bridge */ /* synthetic */ void setFocusable(boolean z) {
        super.setFocusable(z);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.View
    public /* bridge */ /* synthetic */ void setFocusableInTouchMode(boolean z) {
        super.setFocusableInTouchMode(z);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.View
    public /* bridge */ /* synthetic */ void setOnClickListener(View.OnClickListener onClickListener) {
        super.setOnClickListener(onClickListener);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ void setOnItemClickListener(ZrcListView.OnItemClickListener onItemClickListener) {
        super.setOnItemClickListener(onItemClickListener);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public /* bridge */ /* synthetic */ void setOnItemLongClickListener(ZrcListView.OnItemLongClickListener onItemLongClickListener) {
        super.setOnItemLongClickListener(onItemLongClickListener);
    }

    public ZrcAbsListView(Context context) {
        super(context);
        this.mTouchMode = -1;
        this.mLayoutMode = 0;
        this.mLastTouchMode = -1;
        this.mActivePointerId = -1;
        this.mRecycler = new RecycleBin();
        this.mIsScrap = new boolean[1];
        this.showHeader = false;
        this.mFirstTopOffset = 0;
        this.mLastBottomOffset = 0;
        this.mDensity = 0.0f;
        this.mDrawSelectorOnTop = false;
        this.mSelectorPosition = -1;
        this.mSelectorRect = new Rect();
        this.mListPadding = new Rect();
        this.mWidthMeasureSpec = 0;
        this.mSmoothScrollbarEnabled = true;
        this.mLastScrollState = 0;
        this.mVelocityScale = 1.0f;
        this.mScrollState = 0;
        this.isLoadingMore = false;
        this.isLoadMoreOn = false;
        this.isRefreshing = false;
        this.mResetRunnable = new Runnable() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.1
            @Override // java.lang.Runnable
            public void run() {
                ZrcAbsListView.this.mZrcHeader.stateChange(0, null);
            }
        };
        initAbsListView();
    }

    public ZrcAbsListView(Context context, AttributeSet attrs) {
        this(context, attrs, R.attr.absListViewStyle);
    }

    public ZrcAbsListView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mTouchMode = -1;
        this.mLayoutMode = 0;
        this.mLastTouchMode = -1;
        this.mActivePointerId = -1;
        this.mRecycler = new RecycleBin();
        this.mIsScrap = new boolean[1];
        this.showHeader = false;
        this.mFirstTopOffset = 0;
        this.mLastBottomOffset = 0;
        this.mDensity = 0.0f;
        this.mDrawSelectorOnTop = false;
        this.mSelectorPosition = -1;
        this.mSelectorRect = new Rect();
        this.mListPadding = new Rect();
        this.mWidthMeasureSpec = 0;
        this.mSmoothScrollbarEnabled = true;
        this.mLastScrollState = 0;
        this.mVelocityScale = 1.0f;
        this.mScrollState = 0;
        this.isLoadingMore = false;
        this.isLoadMoreOn = false;
        this.isRefreshing = false;
        this.mResetRunnable = new Runnable() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.1
            @Override // java.lang.Runnable
            public void run() {
                ZrcAbsListView.this.mZrcHeader.stateChange(0, null);
            }
        };
        initAbsListView();
        TypedArray a = context.obtainStyledAttributes(attrs, com.vandenheste.klikr.R.styleable.ZrcAbsListView, defStyle, 0);
        Drawable d = a.getDrawable(0);
        if (d != null) {
            setSelector(d);
        }
        this.mDrawSelectorOnTop = a.getBoolean(1, false);
        boolean scrollingCacheEnabled = a.getBoolean(3, true);
        setScrollingCacheEnabled(scrollingCacheEnabled);
        int transcriptMode = a.getInt(4, 0);
        setTranscriptMode(transcriptMode);
        int color = a.getColor(5, 0);
        setCacheColorHint(color);
        boolean smoothScrollbar = a.getBoolean(7, true);
        setSmoothScrollbarEnabled(smoothScrollbar);
        a.recycle();
    }

    static int getDistance(Rect source, Rect dest, int direction) {
        int sX;
        int sY;
        int dX;
        int dY;
        switch (direction) {
            case 1:
            case 2:
                sX = source.right + (source.width() / 2);
                sY = source.top + (source.height() / 2);
                dX = dest.left + (dest.width() / 2);
                dY = dest.top + (dest.height() / 2);
                break;
            case 17:
                sX = source.left;
                sY = source.top + (source.height() / 2);
                dX = dest.right;
                dY = dest.top + (dest.height() / 2);
                break;
            case 33:
                sX = source.left + (source.width() / 2);
                sY = source.top;
                dX = dest.left + (dest.width() / 2);
                dY = dest.bottom;
                break;
            case 66:
                sX = source.right;
                sY = source.top + (source.height() / 2);
                dX = dest.left;
                dY = dest.top + (dest.height() / 2);
                break;
            case TransportMediator.KEYCODE_MEDIA_RECORD /* 130 */:
                sX = source.left + (source.width() / 2);
                sY = source.bottom;
                dX = dest.left + (dest.width() / 2);
                dY = dest.top;
                break;
            default:
                throw new IllegalArgumentException("direction must be one of {FOCUS_UP, FOCUS_DOWN, FOCUS_LEFT, FOCUS_RIGHT, FOCUS_FORWARD, FOCUS_BACKWARD}.");
        }
        int deltaX = dX - sX;
        int deltaY = dY - sY;
        return (deltaY * deltaY) + (deltaX * deltaX);
    }

    static View retrieveFromScrap(ArrayList<View> scrapViews, int position) {
        int size = scrapViews.size();
        if (size > 0) {
            for (int i = 0; i < size; i++) {
                View view = scrapViews.get(i);
                if (((LayoutParams) view.getLayoutParams()).scrappedFromPosition == position) {
                    scrapViews.remove(i);
                    return view;
                }
            }
            return scrapViews.remove(size - 1);
        }
        return null;
    }

    @TargetApi(9)
    private void initAbsListView() {
        setClickable(true);
        setFocusableInTouchMode(true);
        setWillNotDraw(false);
        setAlwaysDrawnWithCacheEnabled(false);
        setScrollingCacheEnabled(true);
        ViewConfiguration configuration = ViewConfiguration.get(getContext());
        this.mTouchSlop = configuration.getScaledTouchSlop();
        this.mMinimumVelocity = configuration.getScaledMinimumFlingVelocity();
        this.mMaximumVelocity = configuration.getScaledMaximumFlingVelocity();
        this.mDensity = getResources().getDisplayMetrics().density;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public void setAdapter(ListAdapter adapter) {
        if (adapter != null) {
            this.mAdapterHasStableIds = this.mAdapter.hasStableIds();
        }
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public boolean performItemClick(View view, int position, long id) {
        if (1 != 0) {
            boolean handled = false | super.performItemClick(view, position, id);
            return handled;
        }
        return false;
    }

    @ViewDebug.ExportedProperty
    public boolean isSmoothScrollbarEnabled() {
        return this.mSmoothScrollbarEnabled;
    }

    public void setSmoothScrollbarEnabled(boolean enabled) {
        this.mSmoothScrollbarEnabled = enabled;
    }

    public void setOnScrollListener(ZrcListView.OnScrollListener l) {
        this.mOnScrollListener = l;
        invokeOnItemScrollListener();
    }

    void invokeOnItemScrollListener() {
        if (this.mOnScrollListener != null) {
            this.mOnScrollListener.onScroll(this, this.mFirstPosition, getChildCount(), this.mItemCount);
        }
        onScrollChanged(0, 0, 0, 0);
    }

    @ViewDebug.ExportedProperty
    public boolean isScrollingCacheEnabled() {
        return this.mScrollingCacheEnabled;
    }

    public void setScrollingCacheEnabled(boolean enabled) {
        if (this.mScrollingCacheEnabled && !enabled) {
            clearScrollingCache();
        }
        this.mScrollingCacheEnabled = enabled;
    }

    @Override // android.view.View
    public void getFocusedRect(Rect r) {
        super.getFocusedRect(r);
    }

    private void useDefaultSelector() {
        setSelector(getResources().getDrawable(R.drawable.list_selector_background));
    }

    void requestLayoutIfNecessary() {
        if (getChildCount() > 0) {
            resetList();
            requestLayout();
            invalidate();
        }
    }

    @Override // android.view.View
    protected void onFocusChanged(boolean gainFocus, int direction, Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        if (gainFocus && !isInTouchMode() && !this.mIsAttached && this.mAdapter != null) {
            this.mDataChanged = true;
            this.mOldItemCount = this.mItemCount;
            this.mItemCount = this.mAdapter.getCount();
        }
    }

    @Override // android.view.View, android.view.ViewParent
    public void requestLayout() {
        if (!this.mBlockLayoutRequests && !this.mInLayout) {
            super.requestLayout();
        }
    }

    void resetList() {
        removeAllViewsInLayout();
        this.mFirstPosition = 0;
        this.mFirstTop = this.mFirstTopOffset + this.mListPadding.top;
        this.mDataChanged = false;
        this.mPositionScrollAfterLayout = null;
        this.mSelectorPosition = -1;
        this.mSelectorRect.setEmpty();
        invalidate();
    }

    @Override // android.view.View
    protected int computeVerticalScrollExtent() {
        int count = getChildCount();
        if (count <= 0) {
            return 0;
        }
        if (this.mSmoothScrollbarEnabled) {
            int range = ((getHeight() - this.mFirstTopOffset) - this.mLastBottomOffset) * 10;
            int cnt = this.mItemCount;
            int extent = (count * range) / cnt;
            View view = getChildAt(0);
            int top = view.getTop();
            int height = view.getHeight();
            if (height > 0 && top < 0) {
                extent += ((top * range) / height) / cnt;
            }
            View view2 = getChildAt(count - 1);
            int bottom = view2.getBottom();
            int height2 = view2.getHeight();
            if (height2 > 0 && bottom > getHeight()) {
                return extent - ((((bottom - getHeight()) * range) / height2) / cnt);
            }
            return extent;
        }
        return 1;
    }

    @Override // android.view.View
    protected int computeVerticalScrollOffset() {
        int index;
        int firstPosition = this.mFirstPosition;
        int childCount = getChildCount();
        int mScrollY = getScrollY();
        if (firstPosition < 0 || childCount <= 0) {
            return 0;
        }
        if (this.mSmoothScrollbarEnabled) {
            View view = getChildAt(0);
            int top = view.getTop() - this.mFirstTopOffset;
            int height = view.getHeight();
            int range = ((getHeight() - this.mFirstTopOffset) - this.mLastBottomOffset) * 10;
            int count = this.mItemCount;
            if (height > 0) {
                return Math.max((((firstPosition * range) - ((top * range) / height)) / count) + (this.mFirstTopOffset * 10) + (mScrollY * 10), this.mFirstTopOffset * 10);
            }
            return 0;
        }
        int count2 = this.mItemCount;
        if (firstPosition == 0) {
            index = 0;
        } else if (firstPosition + childCount == count2) {
            index = count2;
        } else {
            index = firstPosition + (childCount / 2);
        }
        return (int) (firstPosition + (childCount * (index / count2)));
    }

    @Override // android.view.View
    protected int computeVerticalScrollRange() {
        if (this.mSmoothScrollbarEnabled) {
            int result = Math.max(getHeight() * 10, 0);
            return result;
        }
        int result2 = this.mItemCount;
        return result2;
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (this.mSelector == null) {
            useDefaultSelector();
        }
        Rect listPadding = this.mListPadding;
        listPadding.left = getPaddingLeft();
        listPadding.top = getPaddingTop();
        listPadding.right = getPaddingRight();
        listPadding.bottom = getPaddingBottom();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        this.mInLayout = true;
        if (changed) {
            int childCount = getChildCount();
            for (int i = 0; i < childCount; i++) {
                getChildAt(i).forceLayout();
            }
            this.mRecycler.markChildrenDirty();
        }
        layoutChildren();
        this.mInLayout = false;
    }

    protected void layoutChildren() {
    }

    void updateScrollIndicators() {
        if (this.mScrollUp != null) {
            boolean canScrollUp = this.mFirstPosition > 0;
            if (!canScrollUp && getChildCount() > 0) {
                View child = getChildAt(0);
                canScrollUp = child.getTop() < this.mListPadding.top;
            }
            this.mScrollUp.setVisibility(canScrollUp ? 0 : 4);
        }
        if (this.mScrollDown != null) {
            int count = getChildCount();
            boolean canScrollDown = this.mFirstPosition + count < this.mItemCount;
            if (!canScrollDown && count > 0) {
                View child2 = getChildAt(count - 1);
                canScrollDown = child2.getBottom() > getBottom() - this.mListPadding.bottom;
            }
            this.mScrollDown.setVisibility(canScrollDown ? 0 : 4);
        }
    }

    public int getListPaddingTop() {
        return this.mListPadding.top;
    }

    public int getListPaddingBottom() {
        return this.mListPadding.bottom;
    }

    public int getListPaddingLeft() {
        return this.mListPadding.left;
    }

    public int getListPaddingRight() {
        return this.mListPadding.right;
    }

    @TargetApi(16)
    View obtainView(int position, boolean[] isScrap) {
        View child;
        LayoutParams lp;
        isScrap[0] = false;
        View scrapView = this.mRecycler.getTransientStateView(position);
        if (scrapView == null) {
            scrapView = this.mRecycler.getScrapView(position);
        }
        if (scrapView != null) {
            child = this.mAdapter.getView(position, scrapView, this);
            if (child != scrapView) {
                this.mRecycler.addScrapView(scrapView, position);
                if (this.mCacheColorHint != 0) {
                    child.setDrawingCacheBackgroundColor(this.mCacheColorHint);
                }
            } else {
                isScrap[0] = true;
            }
        } else {
            child = this.mAdapter.getView(position, null, this);
            if (this.mCacheColorHint != 0) {
                child.setDrawingCacheBackgroundColor(this.mCacheColorHint);
            }
        }
        if (this.mAdapterHasStableIds) {
            ViewGroup.LayoutParams vlp = child.getLayoutParams();
            if (vlp == null) {
                lp = (LayoutParams) generateDefaultLayoutParams();
            } else if (!checkLayoutParams(vlp)) {
                lp = (LayoutParams) generateLayoutParams(vlp);
            } else {
                lp = (LayoutParams) vlp;
            }
            lp.itemId = this.mAdapter.getItemId(position);
            child.setLayoutParams(lp);
        }
        return child;
    }

    void positionSelector(int position, View sel) {
        if (position != -1) {
            this.mSelectorPosition = position;
        }
        Rect selectorRect = this.mSelectorRect;
        invalidate(selectorRect);
        selectorRect.set(sel.getLeft(), sel.getTop(), sel.getRight(), sel.getBottom());
        invalidate(selectorRect);
        boolean isChildViewEnabled = this.mIsChildViewEnabled;
        if (sel.isEnabled() != isChildViewEnabled) {
            this.mIsChildViewEnabled = !isChildViewEnabled;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        Headable zrcHeader = this.mZrcHeader;
        int childCount = getChildCount();
        if (zrcHeader != null) {
            int firstPosition = this.mFirstPosition;
            int firstTop = childCount == 0 ? this.mFirstTop : getChildAt(0).getTop();
            Rect listPadding = this.mListPadding;
            int viewTop = listPadding.top;
            boolean needShowHeader = firstPosition == 0 && firstTop >= viewTop;
            if (needShowHeader) {
                boolean more = zrcHeader.draw(canvas, listPadding.left, viewTop + this.mFirstTopOffset, getWidth() - listPadding.right, firstTop);
                if (more) {
                    postInvalidate(listPadding.left, listPadding.top, getWidth() - listPadding.right, firstTop);
                }
            }
        }
        Footable footer = this.mZrcFooter;
        if (childCount > 0 && ((this.isRefreshing || this.isLoadingMore) && footer != null)) {
            int firstPosition2 = this.mFirstPosition;
            if (firstPosition2 + childCount == this.mItemCount) {
                int lastBottom = getChildAt(childCount - 1).getBottom();
                Rect listPadding2 = this.mListPadding;
                boolean isTooShort = childCount == this.mItemCount && (lastBottom - this.mFirstTop) - this.mFirstTopOffset < getHeight();
                int viewBottom = getHeight() - listPadding2.bottom;
                if (lastBottom < viewBottom) {
                    boolean more2 = footer.draw(canvas, listPadding2.left, lastBottom, getWidth() - listPadding2.right, isTooShort ? lastBottom + footer.getHeight() : viewBottom - this.mLastBottomOffset);
                    if (more2) {
                        postInvalidate(listPadding2.left, listPadding2.top, getWidth() - listPadding2.right, viewBottom - this.mLastBottomOffset);
                    }
                }
            }
        }
        boolean drawSelectorOnTop = this.mDrawSelectorOnTop;
        if (!drawSelectorOnTop) {
            drawSelector(canvas);
        }
        super.dispatchDraw(canvas);
        if (drawSelectorOnTop) {
            drawSelector(canvas);
        }
    }

    @Override // android.view.View
    protected int getLeftPaddingOffset() {
        return getPaddingLeft();
    }

    @Override // android.view.View
    protected int getTopPaddingOffset() {
        return getPaddingTop();
    }

    @Override // android.view.View
    protected int getRightPaddingOffset() {
        return getPaddingRight();
    }

    @Override // android.view.View
    protected int getBottomPaddingOffset() {
        return getPaddingBottom();
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        if (getChildCount() > 0) {
            this.mDataChanged = true;
        }
    }

    boolean touchModeDrawsInPressedState() {
        switch (this.mTouchMode) {
            case 1:
            case 2:
                return true;
            default:
                return false;
        }
    }

    boolean shouldShowSelector() {
        return !isInTouchMode() || (touchModeDrawsInPressedState() && isPressed());
    }

    private void drawSelector(Canvas canvas) {
        if (!this.mSelectorRect.isEmpty()) {
            Drawable selector = this.mSelector;
            selector.setBounds(this.mSelectorRect);
            selector.draw(canvas);
        }
    }

    public void setDrawSelectorOnTop(boolean onTop) {
        this.mDrawSelectorOnTop = onTop;
    }

    public void setSelector(int resID) {
        setSelector(getResources().getDrawable(resID));
    }

    public Drawable getSelector() {
        return this.mSelector;
    }

    public void setSelector(Drawable sel) {
        if (this.mSelector != null) {
            this.mSelector.setCallback(null);
            unscheduleDrawable(this.mSelector);
        }
        this.mSelector = sel;
        sel.setCallback(this);
        updateSelectorState();
    }

    public void setScrollIndicators(View up, View down) {
        this.mScrollUp = up;
        this.mScrollDown = down;
    }

    void updateSelectorState() {
        if (this.mSelector != null) {
            if (shouldShowSelector()) {
                this.mSelector.setState(getDrawableState());
            } else {
                this.mSelector.setState(NOTHING);
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        updateSelectorState();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected int[] onCreateDrawableState(int extraSpace) {
        if (this.mIsChildViewEnabled) {
            return super.onCreateDrawableState(extraSpace);
        }
        int enabledState = ENABLED_STATE_SET[0];
        int[] state = super.onCreateDrawableState(extraSpace + 1);
        int enabledPos = -1;
        int i = state.length - 1;
        while (true) {
            if (i < 0) {
                break;
            }
            if (state[i] != enabledState) {
                i--;
            } else {
                enabledPos = i;
                break;
            }
        }
        if (enabledPos >= 0) {
            System.arraycopy(state, enabledPos + 1, state, enabledPos, (state.length - enabledPos) - 1);
            return state;
        }
        return state;
    }

    @Override // android.view.View
    public boolean verifyDrawable(Drawable dr) {
        return this.mSelector == dr || super.verifyDrawable(dr);
    }

    @Override // android.view.ViewGroup, android.view.View
    @TargetApi(11)
    public void jumpDrawablesToCurrentState() {
        super.jumpDrawablesToCurrentState();
        if (APIUtil.isSupport(11) && this.mSelector != null) {
            this.mSelector.jumpToCurrentState();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mAdapter != null && this.mDataSetObserver == null) {
            this.mDataSetObserver = new AdapterDataSetObserver();
            this.mAdapter.registerDataSetObserver(this.mDataSetObserver);
            this.mDataChanged = true;
            this.mOldItemCount = this.mItemCount;
            this.mItemCount = this.mAdapter.getCount();
        }
        setPressed(false);
        this.mIsAttached = true;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mRecycler.clear();
        if (this.mAdapter != null && this.mDataSetObserver != null) {
            this.mAdapter.unregisterDataSetObserver(this.mDataSetObserver);
            this.mDataSetObserver = null;
        }
        if (this.mClearScrollingCache != null) {
            removeCallbacks(this.mClearScrollingCache);
        }
        if (this.mPerformClick != null) {
            removeCallbacks(this.mPerformClick);
        }
        if (this.mTouchModeReset != null) {
            removeCallbacks(this.mTouchModeReset);
            this.mTouchModeReset.run();
        }
        this.mIsAttached = false;
    }

    @Override // android.view.View
    @TargetApi(14)
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        int touchMode = isInTouchMode() ? 0 : 1;
        if (!hasWindowFocus) {
            setChildrenDrawingCacheEnabled(false);
        } else if (touchMode != this.mLastTouchMode && this.mLastTouchMode != -1 && touchMode != 1) {
            this.mLayoutMode = 0;
            layoutChildren();
        }
        this.mLastTouchMode = touchMode;
    }

    @TargetApi(11)
    boolean performLongPress(View child, int longPressPosition, long longPressId) {
        boolean handled = false;
        if (this.mOnItemLongClickListener != null) {
            handled = this.mOnItemLongClickListener.onItemLongClick((ZrcListView) this, child, longPressPosition, longPressId);
        }
        if (handled) {
            performHapticFeedback(0);
        }
        return handled;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchSetPressed(boolean pressed) {
    }

    public int pointToPosition(int x, int y) {
        Rect frame = this.mTouchFrame;
        if (frame == null) {
            this.mTouchFrame = new Rect();
            frame = this.mTouchFrame;
        }
        int count = getChildCount();
        for (int i = count - 1; i >= 0; i--) {
            View child = getChildAt(i);
            if (child.getVisibility() == 0) {
                child.getHitRect(frame);
                if (frame.contains(x, y)) {
                    return this.mFirstPosition + i;
                }
            }
        }
        return -1;
    }

    public long pointToRowId(int x, int y) {
        int position = pointToPosition(x, y);
        if (position >= 0) {
            return this.mAdapter.getItemId(position);
        }
        return Long.MIN_VALUE;
    }

    private boolean startScrollIfNeeded(int x, int y) {
        View motionView;
        int deltaX = x - this.mMotionX;
        int distanceX = Math.abs(deltaX);
        int deltaY = y - this.mMotionY;
        int distanceY = Math.abs(deltaY);
        if (distanceX > this.mTouchSlop || distanceY > this.mTouchSlop) {
            if (distanceY > distanceX * 2) {
                createScrollingCache();
                this.mTouchMode = 3;
                this.mMotionCorrection = deltaY > 0 ? this.mTouchSlop : -this.mTouchSlop;
                setPressed(false);
                if (getChildCount() > 0 && (motionView = getChildAt(this.mMotionPosition - this.mFirstPosition)) != null) {
                    motionView.setPressed(false);
                }
                this.mSelectorPosition = -1;
                reportScrollStateChange(1);
                ViewParent parent = getParent();
                if (parent != null) {
                    parent.requestDisallowInterceptTouchEvent(true);
                }
                scrollIfNeeded(x, y);
                return true;
            }
            this.mTouchMode = -2;
        }
        return false;
    }

    @TargetApi(14)
    private void scrollIfNeeded(int x, int y) {
        ViewParent parent;
        int rawDeltaY = y - this.mMotionY;
        int deltaY = rawDeltaY - this.mMotionCorrection;
        int incrementalDeltaY = this.mLastY != Integer.MIN_VALUE ? y - this.mLastY : deltaY;
        if (this.mTouchMode == 3 && y != this.mLastY) {
            if (Math.abs(rawDeltaY) > this.mTouchSlop && (parent = getParent()) != null) {
                parent.requestDisallowInterceptTouchEvent(true);
            }
            boolean atEdge = false;
            if (incrementalDeltaY != 0) {
                atEdge = trackMotionScroll(deltaY, incrementalDeltaY);
            }
            if (atEdge && this.mVelocityTracker != null) {
                this.mVelocityTracker.clear();
            }
            this.mMotionX = x;
            this.mMotionY = y;
            this.mLastY = y;
        }
    }

    @Override // android.view.ViewTreeObserver.OnTouchModeChangeListener
    @TargetApi(14)
    public void onTouchModeChanged(boolean isInTouchMode) {
        if (isInTouchMode) {
            if (getHeight() > 0 && getChildCount() > 0) {
                layoutChildren();
            }
            updateSelectorState();
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        try {
            if (!isEnabled()) {
                return isClickable() || isLongClickable();
            }
            if (!this.mIsAttached) {
                return false;
            }
            initVelocityTrackerIfNotExists();
            this.mVelocityTracker.addMovement(ev);
            int actionMasked = ev.getActionMasked();
            switch (actionMasked) {
                case 0:
                    onTouchDown(ev);
                    break;
                case 1:
                    onTouchUp(ev);
                    break;
                case 2:
                    onTouchMove(ev);
                    break;
                case 3:
                    onTouchCancel();
                    break;
                case 5:
                    int index = ev.getActionIndex();
                    int id = ev.getPointerId(index);
                    int x = (int) ev.getX(index);
                    int y = (int) ev.getY(index);
                    this.mMotionCorrection = 0;
                    this.mActivePointerId = id;
                    this.mMotionX = x;
                    this.mMotionY = y;
                    int motionPosition = pointToPosition(x, y);
                    if (motionPosition >= 0) {
                        this.mMotionPosition = motionPosition;
                    }
                    this.mLastY = y;
                    break;
                case 6:
                    onSecondaryPointerUp(ev);
                    int x2 = this.mMotionX;
                    int y2 = this.mMotionY;
                    int motionPosition2 = pointToPosition(x2, y2);
                    if (motionPosition2 >= 0) {
                        this.mMotionPosition = motionPosition2;
                    }
                    this.mLastY = y2;
                    break;
            }
            return true;
        } catch (Throwable e) {
            e.printStackTrace();
            return false;
        }
    }

    private void onTouchDown(MotionEvent ev) {
        this.mActivePointerId = ev.getPointerId(0);
        int x = (int) ev.getX();
        int y = (int) ev.getY();
        int motionPosition = pointToPosition(x, y);
        if (!this.mDataChanged) {
            if (this.mTouchMode == 4 || this.mTouchMode == 5) {
                createScrollingCache();
                this.mFlingRunnable.mScroller.abortAnimation();
                this.mTouchMode = 3;
                this.mMotionCorrection = 0;
                motionPosition = findMotionRow(y);
            } else if (motionPosition >= 0 && getAdapter().isEnabled(motionPosition)) {
                this.mTouchMode = 0;
                if (this.mPendingCheckForTap == null) {
                    this.mPendingCheckForTap = new CheckForTap();
                }
                postDelayed(this.mPendingCheckForTap, ViewConfiguration.getTapTimeout());
            } else {
                createScrollingCache();
                this.mTouchMode = 3;
                this.mMotionCorrection = 0;
                motionPosition = findMotionRow(y);
            }
        }
        this.mMotionX = x;
        this.mMotionY = y;
        this.mMotionPosition = motionPosition;
        this.mLastY = Integer.MIN_VALUE;
    }

    private void onTouchMove(MotionEvent ev) {
        if (this.mTouchMode == -2) {
            this.mTouchMode = 3;
        }
        int pointerIndex = ev.findPointerIndex(this.mActivePointerId);
        if (pointerIndex == -1) {
            pointerIndex = 0;
            this.mActivePointerId = ev.getPointerId(0);
        }
        if (this.mDataChanged) {
            layoutChildren();
        }
        int x = (int) ev.getX(pointerIndex);
        int y = (int) ev.getY(pointerIndex);
        switch (this.mTouchMode) {
            case 0:
            case 1:
            case 2:
                startScrollIfNeeded(x, y);
                break;
            case 3:
                scrollIfNeeded(x, y);
                break;
        }
    }

    private void onTouchUp(MotionEvent ev) {
        Drawable d;
        switch (this.mTouchMode) {
            case 0:
            case 1:
            case 2:
                int motionPosition = this.mMotionPosition;
                final View child = getChildCount() == 0 ? null : getChildAt(motionPosition - this.mFirstPosition);
                if (child != null) {
                    if (this.mTouchMode != 0) {
                        child.setPressed(false);
                    }
                    float x = ev.getX();
                    boolean inList = x > ((float) this.mListPadding.left) && x < ((float) (getWidth() - this.mListPadding.right));
                    if (inList && !child.hasFocusable()) {
                        if (this.mPerformClick == null) {
                            this.mPerformClick = new PerformClick();
                        }
                        final PerformClick performClick = this.mPerformClick;
                        performClick.mClickMotionPosition = motionPosition;
                        performClick.rememberWindowAttachCount();
                        if (this.mTouchMode == 0 || this.mTouchMode == 1) {
                            this.mLayoutMode = 0;
                            if (!this.mDataChanged && this.mAdapter.isEnabled(motionPosition)) {
                                this.mTouchMode = 1;
                                child.setPressed(true);
                                positionSelector(this.mMotionPosition, child);
                                setPressed(true);
                                if (this.mSelector != null && (d = this.mSelector.getCurrent()) != null && (d instanceof TransitionDrawable)) {
                                    ((TransitionDrawable) d).resetTransition();
                                }
                                if (this.mTouchModeReset != null) {
                                    removeCallbacks(this.mTouchModeReset);
                                }
                                this.mTouchModeReset = new Runnable() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        ZrcAbsListView.this.mTouchModeReset = null;
                                        ZrcAbsListView.this.mTouchMode = -1;
                                        child.setPressed(false);
                                        ZrcAbsListView.this.setPressed(false);
                                        ZrcAbsListView.this.invalidate();
                                        if (!ZrcAbsListView.this.mDataChanged && ZrcAbsListView.this.mIsAttached) {
                                            performClick.run();
                                        }
                                    }
                                };
                                postDelayed(this.mTouchModeReset, ViewConfiguration.getPressedStateDuration());
                                return;
                            }
                            this.mTouchMode = -1;
                            updateSelectorState();
                            return;
                        }
                        if (!this.mDataChanged && this.mAdapter.isEnabled(motionPosition)) {
                            performClick.run();
                        }
                    }
                }
                this.mTouchMode = -1;
                updateSelectorState();
                break;
            case 3:
                if (this.mFlingRunnable == null) {
                    this.mFlingRunnable = new FlingRunnable();
                }
                if (!this.mFlingRunnable.scrollToAdjustViewsUpOrDown()) {
                    VelocityTracker velocityTracker = this.mVelocityTracker;
                    velocityTracker.computeCurrentVelocity(1000, this.mMaximumVelocity);
                    int initialVelocity = (int) (velocityTracker.getYVelocity(this.mActivePointerId) * this.mVelocityScale);
                    if (Math.abs(initialVelocity) > this.mMinimumVelocity) {
                        if (this.mFlingRunnable == null) {
                            this.mFlingRunnable = new FlingRunnable();
                        }
                        reportScrollStateChange(2);
                        this.mFlingRunnable.start(-initialVelocity);
                    } else {
                        this.mTouchMode = -1;
                        reportScrollStateChange(0);
                        if (this.mFlingRunnable != null) {
                            this.mFlingRunnable.endFling();
                        }
                    }
                }
                break;
        }
        setPressed(false);
        invalidate();
        recycleVelocityTracker();
        this.mActivePointerId = -1;
    }

    private void onTouchCancel() {
        this.mTouchMode = -1;
        setPressed(false);
        View motionView = getChildCount() == 0 ? null : getChildAt(this.mMotionPosition - this.mFirstPosition);
        if (motionView != null) {
            motionView.setPressed(false);
        }
        clearScrollingCache();
        recycleVelocityTracker();
        this.mSelectorPosition = -1;
        invalidate();
        this.mActivePointerId = -1;
        scrollToAdjustViewsUpOrDown();
    }

    protected void invalidateParentIfNeeded() {
        if (getParent() instanceof View) {
            ((View) getParent()).invalidate();
        }
    }

    @Override // android.view.View
    @TargetApi(12)
    public boolean onGenericMotionEvent(MotionEvent event) {
        if (APIUtil.isSupport(12) && (event.getSource() & 2) != 0) {
            switch (event.getAction()) {
                case 8:
                    if (this.mTouchMode == -1) {
                        float vscroll = event.getAxisValue(9);
                        if (vscroll != 0.0f) {
                            int delta = (int) (getVerticalScrollFactor() * vscroll);
                            if (!trackMotionScroll(delta, delta)) {
                                return true;
                            }
                        }
                    }
                    break;
            }
        }
        return super.onGenericMotionEvent(event);
    }

    protected float getVerticalScrollFactor() {
        if (this.mVerticalScrollFactor == 0.0f) {
            this.mVerticalScrollFactor = 64.0f * getResources().getDisplayMetrics().density;
        }
        return this.mVerticalScrollFactor;
    }

    @Override // android.view.View
    @TargetApi(14)
    public void setScrollY(int y) {
        if (APIUtil.isSupport(14)) {
            super.setScrollY(y);
        } else {
            scrollTo(getScrollX(), y);
        }
    }

    private void initOrResetVelocityTracker() {
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        } else {
            this.mVelocityTracker.clear();
        }
    }

    private void initVelocityTrackerIfNotExists() {
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
    }

    private void recycleVelocityTracker() {
        if (this.mVelocityTracker != null) {
            this.mVelocityTracker.recycle();
            this.mVelocityTracker = null;
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        if (disallowIntercept) {
            recycleVelocityTracker();
        }
        super.requestDisallowInterceptTouchEvent(disallowIntercept);
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int action = ev.getAction();
        if (!this.mIsAttached) {
            return false;
        }
        switch (action & 255) {
            case 0:
                int touchMode = this.mTouchMode;
                int x = (int) ev.getX();
                int y = (int) ev.getY();
                this.mActivePointerId = ev.getPointerId(0);
                int motionPosition = findMotionRow(y);
                if (touchMode != 4 && touchMode != 5 && motionPosition >= 0) {
                    this.mMotionPosition = motionPosition;
                    this.mTouchMode = 0;
                    clearScrollingCache();
                }
                this.mMotionX = x;
                this.mMotionY = y;
                this.mLastY = y;
                initOrResetVelocityTracker();
                this.mVelocityTracker.addMovement(ev);
                if (touchMode == 4 || touchMode == 5) {
                }
                break;
            case 1:
            case 3:
                this.mTouchMode = -1;
                this.mActivePointerId = -1;
                recycleVelocityTracker();
                reportScrollStateChange(0);
                break;
            case 2:
                if (this.mTouchMode != -2) {
                    switch (this.mTouchMode) {
                        case 0:
                            int pointerIndex = ev.findPointerIndex(this.mActivePointerId);
                            if (pointerIndex == -1) {
                                pointerIndex = 0;
                                this.mActivePointerId = ev.getPointerId(0);
                            }
                            int x2 = (int) ev.getX(pointerIndex);
                            int y2 = (int) ev.getY(pointerIndex);
                            initVelocityTrackerIfNotExists();
                            this.mVelocityTracker.addMovement(ev);
                            if (startScrollIfNeeded(x2, y2)) {
                            }
                    }
                }
                break;
            case 6:
                onSecondaryPointerUp(ev);
                break;
        }
        return false;
    }

    private void onSecondaryPointerUp(MotionEvent ev) {
        int pointerIndex = (ev.getAction() & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8;
        int pointerId = ev.getPointerId(pointerIndex);
        if (pointerId == this.mActivePointerId) {
            int newPointerIndex = pointerIndex == 0 ? 1 : 0;
            this.mMotionX = (int) ev.getX(newPointerIndex);
            this.mMotionY = (int) ev.getY(newPointerIndex);
            this.mMotionCorrection = 0;
            this.mActivePointerId = ev.getPointerId(newPointerIndex);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void addTouchables(ArrayList<View> views) {
        int count = getChildCount();
        int firstPosition = this.mFirstPosition;
        ListAdapter adapter = this.mAdapter;
        if (adapter != null) {
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (adapter.isEnabled(firstPosition + i)) {
                    views.add(child);
                }
                child.addTouchables(views);
            }
        }
    }

    void reportScrollStateChange(int newState) {
        if (newState != this.mLastScrollState && this.mOnScrollListener != null) {
            this.mLastScrollState = newState;
            this.mOnScrollListener.onScrollStateChanged(this, newState);
        }
    }

    protected void scrollToAdjustViewsUpOrDown() {
        if (this.mFlingRunnable != null) {
            this.mFlingRunnable.scrollToAdjustViewsUpOrDown();
        }
    }

    @TargetApi(11)
    public void setFriction(float friction) {
        if (this.mFlingRunnable == null) {
            this.mFlingRunnable = new FlingRunnable();
        }
        this.mFlingRunnable.mScroller.setFriction(friction);
    }

    public void setVelocityScale(float scale) {
        this.mVelocityScale = scale;
    }

    public void smoothScrollBy(int distance, int duration) {
        smoothScrollBy(distance, duration, false);
    }

    void smoothScrollBy(int distance, int duration, boolean linear) {
        if (this.mFlingRunnable == null) {
            this.mFlingRunnable = new FlingRunnable();
        }
        int firstPos = this.mFirstPosition;
        int childCount = getChildCount();
        int lastPos = firstPos + childCount;
        int topLimit = getPaddingTop();
        int bottomLimit = getHeight() - getPaddingBottom();
        if (distance == 0 || this.mItemCount == 0 || childCount == 0 || ((firstPos == 0 && getChildAt(0).getTop() == topLimit && distance < 0) || (lastPos == this.mItemCount && getChildAt(childCount - 1).getBottom() == bottomLimit && distance > 0))) {
            this.mFlingRunnable.endFling();
        } else {
            reportScrollStateChange(2);
            this.mFlingRunnable.startScroll(distance, duration, linear);
        }
    }

    private void createScrollingCache() {
        if (this.mScrollingCacheEnabled && !this.mCachingStarted && !isSupportHardwareAccelerated()) {
            setChildrenDrawnWithCacheEnabled(true);
            setChildrenDrawingCacheEnabled(true);
            this.mCachingActive = true;
            this.mCachingStarted = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    @TargetApi(11)
    public void clearScrollingCache() {
        if (!isSupportHardwareAccelerated()) {
            if (this.mClearScrollingCache == null) {
                this.mClearScrollingCache = new Runnable() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.3
                    @Override // java.lang.Runnable
                    public void run() {
                        if (ZrcAbsListView.this.mCachingStarted) {
                            ZrcAbsListView zrcAbsListView = ZrcAbsListView.this;
                            ZrcAbsListView.this.mCachingActive = false;
                            zrcAbsListView.mCachingStarted = false;
                            ZrcAbsListView.this.setChildrenDrawnWithCacheEnabled(false);
                            if ((ZrcAbsListView.this.getPersistentDrawingCache() & 2) == 0) {
                                ZrcAbsListView.this.setChildrenDrawingCacheEnabled(false);
                            }
                            if (!ZrcAbsListView.this.isAlwaysDrawnWithCacheEnabled()) {
                                ZrcAbsListView.this.invalidate();
                            }
                        }
                    }
                };
            }
            post(this.mClearScrollingCache);
        }
    }

    public void scrollListBy(int y) {
        trackMotionScroll(-y, -y);
    }

    public boolean canScrollList(int direction) {
        int childCount = getChildCount();
        if (childCount == 0) {
            return false;
        }
        int firstPosition = this.mFirstPosition;
        Rect listPadding = this.mListPadding;
        if (direction > 0) {
            int lastBottom = getChildAt(childCount - 1).getBottom();
            int lastPosition = firstPosition + childCount;
            return lastPosition < this.mItemCount || lastBottom > (getHeight() - listPadding.bottom) - this.mLastBottomOffset;
        }
        int firstTop = getChildAt(0).getTop();
        return firstPosition > 0 || firstTop < listPadding.top + this.mFirstTopOffset;
    }

    boolean trackMotionScroll(int deltaY, int incrementalDeltaY) {
        int incrementalDeltaY2;
        int childCount = getChildCount();
        int firstPosition = this.mFirstPosition;
        int firstTop = childCount == 0 ? this.mFirstTop : getChildAt(0).getTop();
        int lastBottom = childCount == 0 ? firstTop : getChildAt(childCount - 1).getBottom();
        if (firstPosition + childCount >= this.mItemCount - 1 && !this.isRefreshing && !this.isLoadingMore && this.isLoadMoreOn && this.onLoadMoreStart != null) {
            this.isLoadingMore = true;
            this.onLoadMoreStart.onStart();
        }
        if ((this.isRefreshing || this.isLoadingMore) && this.mZrcFooter != null) {
            lastBottom += this.mZrcFooter.getHeight();
        }
        int mPaddingBottom = getPaddingBottom();
        int mPaddingTop = getPaddingTop();
        Rect listPadding = this.mListPadding;
        int spaceAbove = 0 - firstTop;
        int end = getHeight() - 0;
        int spaceBelow = lastBottom - end;
        int height = (getHeight() - mPaddingBottom) - mPaddingTop;
        if (incrementalDeltaY < 0) {
            incrementalDeltaY2 = Math.max(-(height - 1), incrementalDeltaY);
        } else {
            incrementalDeltaY2 = Math.min(height - 1, incrementalDeltaY);
        }
        Headable zrcHeader = this.mZrcHeader;
        boolean isTooShort = childCount == this.mItemCount && lastBottom - firstTop < getHeight();
        int topOffset = firstTop - ((this.showHeader ? zrcHeader.getHeight() : 0) + (this.mFirstTopOffset + listPadding.top));
        int bottomOffset = isTooShort ? firstTop - listPadding.top : (lastBottom - getHeight()) + listPadding.bottom + this.mLastBottomOffset;
        boolean isOutOfTop = firstPosition == 0 && topOffset > 0;
        boolean isOutOfBottom = firstPosition + childCount == this.mItemCount && bottomOffset < 0;
        boolean cannotScrollDown = isOutOfTop && incrementalDeltaY2 > 0;
        boolean cannotScrollUp = isOutOfBottom && incrementalDeltaY2 <= 0;
        if (isTooShort && cannotScrollDown && this.mTouchMode == 5) {
            this.mTouchMode = 4;
            return true;
        }
        if (isOutOfTop || isOutOfBottom) {
            if (this.mTouchMode == 3) {
                incrementalDeltaY2 = (int) (incrementalDeltaY2 / 1.7f);
                if (zrcHeader != null && isOutOfTop) {
                    int state = zrcHeader.getState();
                    if (topOffset >= zrcHeader.getHeight()) {
                        if (state == 4 || state == 0) {
                            zrcHeader.stateChange(5, null);
                        }
                    } else if (state == 5 || state == 0) {
                        zrcHeader.stateChange(4, null);
                    }
                }
            }
            if (this.mTouchMode == 5) {
            }
            if (this.mTouchMode == 4) {
                if (cannotScrollDown) {
                    incrementalDeltaY2 = (int) (incrementalDeltaY2 / 1.7f);
                    int duration = firstTop - listPadding.top;
                    if (duration > getHeight() / 6) {
                        return true;
                    }
                } else if (cannotScrollUp && !isOutOfTop) {
                    incrementalDeltaY2 = (int) (incrementalDeltaY2 / 1.7f);
                    int duration2 = bottomOffset;
                    if (duration2 < (-getHeight()) / 6) {
                        return true;
                    }
                }
            } else if (incrementalDeltaY2 > 0) {
                int duration3 = firstTop - listPadding.top;
                if (duration3 > getHeight() / 2) {
                    return true;
                }
            } else if (incrementalDeltaY2 < 0 && !isOutOfTop) {
                int duration4 = bottomOffset;
                if (duration4 < (-getHeight()) / 2) {
                    return true;
                }
            }
            if (this.onScrollStateListener != null && this.mScrollState != 0) {
                this.mScrollState = 0;
                this.onScrollStateListener.onChange(0);
            }
        } else {
            if (zrcHeader != null && zrcHeader.getState() == 4) {
                zrcHeader.stateChange(0, null);
            }
            if (incrementalDeltaY2 > 5) {
                if (this.onScrollStateListener != null && this.mScrollState != 2) {
                    this.mScrollState = 2;
                    this.onScrollStateListener.onChange(2);
                }
            } else if (incrementalDeltaY2 < -5 && this.onScrollStateListener != null && this.mScrollState != 1) {
                this.mScrollState = 1;
                this.onScrollStateListener.onChange(1);
            }
        }
        boolean down = incrementalDeltaY2 < 0;
        int headerViewsCount = getHeaderViewsCount();
        int footerViewsStart = this.mItemCount - getFooterViewsCount();
        int start = 0;
        int count = 0;
        if (down) {
            int top = -incrementalDeltaY2;
            for (int i = 0; i < childCount; i++) {
                View child = getChildAt(i);
                if (child.getBottom() >= Math.min(0, bottomOffset) + top) {
                    break;
                }
                count++;
                int position = firstPosition + i;
                if (position >= headerViewsCount && position < footerViewsStart) {
                    this.mRecycler.addScrapView(child, position);
                }
            }
        } else {
            int bottom = getHeight() - incrementalDeltaY2;
            for (int i2 = childCount - 1; i2 >= 0; i2--) {
                View child2 = getChildAt(i2);
                if (child2.getTop() <= Math.max(0, topOffset) + bottom) {
                    break;
                }
                start = i2;
                count++;
                int position2 = firstPosition + i2;
                if (position2 >= headerViewsCount && position2 < footerViewsStart) {
                    this.mRecycler.addScrapView(child2, position2);
                }
            }
        }
        this.mBlockLayoutRequests = true;
        if (count > 0) {
            detachViewsFromParent(start, count);
            this.mRecycler.removeSkippedScrap();
        }
        if (!awakenScrollBars()) {
            invalidate();
        }
        offsetChildrenTopAndBottom(incrementalDeltaY2);
        if (down) {
            this.mFirstPosition += count;
        }
        int absIncrementalDeltaY = Math.abs(incrementalDeltaY2);
        if (spaceAbove < absIncrementalDeltaY || spaceBelow < absIncrementalDeltaY) {
            fillGap(down);
        }
        this.mFirstTop = getChildCount() == 0 ? this.mFirstTop + incrementalDeltaY2 : getChildAt(0).getTop();
        if (this.mSelectorPosition != -1) {
            int childIndex = this.mSelectorPosition - this.mFirstPosition;
            if (childIndex >= 0 && childIndex < getChildCount()) {
                positionSelector(-1, getChildAt(childIndex));
            }
        } else {
            this.mSelectorRect.setEmpty();
        }
        this.mBlockLayoutRequests = false;
        invokeOnItemScrollListener();
        return false;
    }

    public void offsetChildrenTopAndBottom(int offset) {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View v = getChildAt(i);
            v.offsetTopAndBottom(offset);
        }
    }

    int getHeaderViewsCount() {
        return 0;
    }

    int getFooterViewsCount() {
        return 0;
    }

    int findClosestMotionRow(int y) {
        int childCount = getChildCount();
        if (childCount == 0) {
            return -1;
        }
        int motionRow = findMotionRow(y);
        return motionRow == -1 ? (this.mFirstPosition + childCount) - 1 : motionRow;
    }

    public void invalidateViews() {
        this.mDataChanged = true;
        requestLayout();
        invalidate();
    }

    protected void handleDataChanged() {
        this.mRecycler.clearTransientStateViews();
        this.mSelectorPosition = -1;
    }

    @Override // android.view.ViewGroup
    protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(-1, -2, 0);
    }

    @Override // android.view.ViewGroup
    protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) {
        return new LayoutParams(p);
    }

    @Override // android.view.ViewGroup
    public LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new LayoutParams(getContext(), attrs);
    }

    @Override // android.view.ViewGroup
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof LayoutParams;
    }

    public int getTranscriptMode() {
        return this.mTranscriptMode;
    }

    public void setTranscriptMode(int mode) {
        this.mTranscriptMode = mode;
    }

    @Override // android.view.View
    public int getSolidColor() {
        return this.mCacheColorHint;
    }

    @ViewDebug.ExportedProperty(category = "drawing")
    public int getCacheColorHint() {
        return this.mCacheColorHint;
    }

    public void setCacheColorHint(int color) {
        if (color != this.mCacheColorHint) {
            this.mCacheColorHint = color;
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                getChildAt(i).setDrawingCacheBackgroundColor(color);
            }
            this.mRecycler.setCacheColorHint(color);
        }
    }

    @TargetApi(14)
    public void reclaimViews(List<View> views) {
        int childCount = getChildCount();
        RecyclerListener listener = this.mRecycler.mRecyclerListener;
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            LayoutParams lp = (LayoutParams) child.getLayoutParams();
            if (lp != null && this.mRecycler.shouldRecycleViewType(lp.viewType)) {
                views.add(child);
                if (listener != null) {
                    listener.onMovedToScrapHeap(child);
                }
            }
        }
        this.mRecycler.reclaimScrapViews(views);
        removeAllViewsInLayout();
    }

    public void startLoadMore() {
        this.isLoadingMore = false;
        this.isLoadMoreOn = true;
    }

    public void setLoadMoreSuccess() {
        this.isLoadingMore = false;
    }

    public void stopLoadMore() {
        this.isLoadingMore = false;
        this.isLoadMoreOn = false;
        if (this.mFlingRunnable != null) {
            this.mFlingRunnable.scrollToAdjustViewsUpOrDown();
        }
    }

    public void refresh() {
        post(new Runnable() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.4
            @Override // java.lang.Runnable
            public void run() {
                if (ZrcAbsListView.this.mZrcHeader != null && ZrcAbsListView.this.mZrcHeader.getState() != 1 && ZrcAbsListView.this.onRefreshStart != null && ZrcAbsListView.this.mTouchMode == -1 && ZrcAbsListView.this.mFirstPosition == 0) {
                    int newTop = ZrcAbsListView.this.mZrcHeader.getHeight() + ZrcAbsListView.this.mFirstTopOffset;
                    if (ZrcAbsListView.this.mFlingRunnable == null) {
                        ZrcAbsListView.this.mFlingRunnable = ZrcAbsListView.this.new FlingRunnable();
                    }
                    ZrcAbsListView.this.isRefreshing = true;
                    ZrcAbsListView.this.onRefreshStart.onStart();
                    ZrcAbsListView.this.showHeader = true;
                    ZrcAbsListView.this.mZrcHeader.stateChange(1, null);
                    ZrcAbsListView.this.mFlingRunnable.startScroll(ZrcAbsListView.this.mFirstTop - newTop, ((int) (Math.abs(newTop - ZrcAbsListView.this.mFirstTop) / ZrcAbsListView.this.mDensity)) + 50, true);
                    ZrcAbsListView.this.mTouchMode = 5;
                }
            }
        });
    }

    protected void setRecyclerListener(RecyclerListener listener) {
        this.mRecycler.mRecyclerListener = listener;
    }

    public void setOnRefreshStartListener(ZrcListView.OnStartListener onStart) {
        this.onRefreshStart = onStart;
    }

    public void setOnLoadMoreStartListener(ZrcListView.OnStartListener onStart) {
        this.onLoadMoreStart = onStart;
    }

    public void setOnScrollStateListener(ZrcListView.OnScrollStateListener onScrollListener) {
        this.onScrollStateListener = onScrollListener;
    }

    public void setRefreshSuccess() {
        setRefreshSuccess("刷新成功");
    }

    public void setRefreshSuccess(String msg) {
        setRefreshDone(msg, 2);
    }

    public void setRefreshFail() {
        setRefreshFail("刷新失败");
    }

    public void setRefreshFail(String msg) {
        setRefreshDone(msg, 3);
    }

    public void reset() {
        if (this.mZrcHeader != null) {
            this.mZrcHeader.stateChange(0, "");
        }
    }

    private void setRefreshDone(String msg, int state) {
        final Headable zrcHeader = this.mZrcHeader;
        if (zrcHeader != null && zrcHeader.getState() == 1) {
            this.isRefreshing = false;
            zrcHeader.stateChange(state, msg);
            int childCount = getChildCount();
            int firstTop = childCount == 0 ? this.mFirstTop : getChildAt(0).getTop();
            boolean unShownState = this.mFirstPosition > 0 || firstTop < (this.mListPadding.top + this.mFirstTopOffset) + zrcHeader.getHeight();
            postDelayed(new Runnable() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.5
                @Override // java.lang.Runnable
                public void run() {
                    if (ZrcAbsListView.this.mFlingRunnable == null) {
                        ZrcAbsListView.this.postDelayed(ZrcAbsListView.this.mResetRunnable, 500L);
                        return;
                    }
                    ZrcAbsListView.this.showHeader = false;
                    boolean hasScroll = ZrcAbsListView.this.mFlingRunnable.scrollToAdjustViewsUpOrDown();
                    if (hasScroll) {
                        ZrcAbsListView.this.postDelayed(ZrcAbsListView.this.mResetRunnable, 500L);
                    } else {
                        zrcHeader.stateChange(0, null);
                    }
                }
            }, 1000L);
            if (unShownState) {
                zrcHeader.toastResultInOtherWay(getContext(), state);
            }
        }
    }

    public Headable getHeadable() {
        return this.mZrcHeader;
    }

    public void setHeadable(Headable header) {
        this.mZrcHeader = header;
    }

    public Footable getFootable() {
        return this.mZrcFooter;
    }

    public void setFootable(Footable footer) {
        this.mZrcFooter = footer;
    }

    public void setFirstTopOffset(int offset) {
        this.mFirstTopOffset = offset;
    }

    public void setLastBottomOffset(int offset) {
        this.mLastBottomOffset = offset;
    }

    @Override // android.view.View
    public Parcelable onSaveInstanceState() {
        Parcelable superState = super.onSaveInstanceState();
        SavedState ss = new SavedState(superState);
        ss.mFirstPosition = this.mFirstPosition;
        return ss;
    }

    @Override // android.view.View
    public void onRestoreInstanceState(Parcelable state) {
        SavedState ss = (SavedState) state;
        super.onRestoreInstanceState(ss.getSuperState());
        this.mFirstPosition = ss.mFirstPosition;
        requestLayout();
        if (this.mFlingRunnable != null) {
            this.mFlingRunnable.scrollToAdjustViewsUpOrDown();
        }
    }

    static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int size) {
                return new SavedState[size];
            }
        };
        private int mFirstPosition;

        public SavedState(Parcelable arg0) {
            super(arg0);
        }

        private SavedState(Parcel in) {
            super(in);
            this.mFirstPosition = in.readInt();
        }

        @Override // android.view.View.BaseSavedState, android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel out, int flags) {
            super.writeToParcel(out, flags);
            out.writeInt(this.mFirstPosition);
        }

        public String toString() {
            return "AbsListView.SavedState{" + Integer.toHexString(System.identityHashCode(this)) + " firstPosition=" + this.mFirstPosition + "}";
        }
    }

    public static class LayoutParams extends ViewGroup.LayoutParams {
        boolean forceAdd;
        long itemId;
        boolean recycledHeaderFooter;
        int scrappedFromPosition;
        int viewType;

        public LayoutParams(Context c, AttributeSet attrs) {
            super(c, attrs);
            this.itemId = -1L;
        }

        public LayoutParams(int w, int h) {
            super(w, h);
            this.itemId = -1L;
        }

        public LayoutParams(int w, int h, int viewType) {
            super(w, h);
            this.itemId = -1L;
            this.viewType = viewType;
        }

        public LayoutParams(ViewGroup.LayoutParams source) {
            super(source);
            this.itemId = -1L;
        }
    }

    private class WindowRunnnable {
        private int mOriginalAttachCount;

        private WindowRunnnable() {
        }

        public void rememberWindowAttachCount() {
            this.mOriginalAttachCount = ZrcAbsListView.this.getWindowAttachCount();
        }

        public boolean sameWindow() {
            return ZrcAbsListView.this.getWindowAttachCount() == this.mOriginalAttachCount;
        }
    }

    private class PerformClick extends WindowRunnnable implements Runnable {
        int mClickMotionPosition;

        private PerformClick() {
            super();
        }

        @Override // java.lang.Runnable
        public void run() {
            View view;
            if (!ZrcAbsListView.this.mDataChanged) {
                ListAdapter adapter = ZrcAbsListView.this.mAdapter;
                int motionPosition = this.mClickMotionPosition;
                if (adapter != null && ZrcAbsListView.this.mItemCount > 0 && motionPosition != -1 && motionPosition < adapter.getCount() && sameWindow() && (view = ZrcAbsListView.this.getChildAt(motionPosition - ZrcAbsListView.this.mFirstPosition)) != null) {
                    ZrcAbsListView.this.performItemClick(view, motionPosition, adapter.getItemId(motionPosition));
                }
            }
        }
    }

    final class CheckForTap implements Runnable {
        CheckForTap() {
        }

        @Override // java.lang.Runnable
        public void run() {
            Drawable d;
            if (ZrcAbsListView.this.mTouchMode == 0) {
                ZrcAbsListView.this.mTouchMode = 1;
                View child = ZrcAbsListView.this.getChildAt(ZrcAbsListView.this.mMotionPosition - ZrcAbsListView.this.mFirstPosition);
                if (child != null && !child.hasFocusable()) {
                    ZrcAbsListView.this.mLayoutMode = 0;
                    if (!ZrcAbsListView.this.mDataChanged) {
                        child.setPressed(true);
                        ZrcAbsListView.this.positionSelector(ZrcAbsListView.this.mMotionPosition, child);
                        ZrcAbsListView.this.setPressed(true);
                        ZrcAbsListView.this.refreshDrawableState();
                        int longPressTimeout = ViewConfiguration.getLongPressTimeout();
                        boolean longClickable = ZrcAbsListView.this.isLongClickable();
                        if (ZrcAbsListView.this.mSelector != null && (d = ZrcAbsListView.this.mSelector.getCurrent()) != null && (d instanceof TransitionDrawable)) {
                            if (longClickable) {
                                ((TransitionDrawable) d).startTransition(longPressTimeout);
                            } else {
                                ((TransitionDrawable) d).resetTransition();
                            }
                        }
                        if (longClickable) {
                            if (ZrcAbsListView.this.mPendingCheckForLongPress == null) {
                                ZrcAbsListView.this.mPendingCheckForLongPress = new CheckForLongPress();
                            }
                            ZrcAbsListView.this.mPendingCheckForLongPress.rememberWindowAttachCount();
                            ZrcAbsListView.this.postDelayed(ZrcAbsListView.this.mPendingCheckForLongPress, longPressTimeout);
                            return;
                        }
                        ZrcAbsListView.this.mTouchMode = 2;
                        return;
                    }
                    ZrcAbsListView.this.mTouchMode = 2;
                }
            }
        }
    }

    private class CheckForLongPress extends WindowRunnnable implements Runnable {
        private CheckForLongPress() {
            super();
        }

        @Override // java.lang.Runnable
        public void run() {
            int motionPosition = ZrcAbsListView.this.mMotionPosition;
            View child = ZrcAbsListView.this.getChildAt(motionPosition - ZrcAbsListView.this.mFirstPosition);
            if (child != null) {
                int longPressPosition = ZrcAbsListView.this.mMotionPosition;
                long longPressId = ZrcAbsListView.this.mAdapter.getItemId(ZrcAbsListView.this.mMotionPosition);
                boolean handled = false;
                if (sameWindow() && !ZrcAbsListView.this.mDataChanged) {
                    handled = ZrcAbsListView.this.performLongPress(child, longPressPosition, longPressId);
                }
                if (handled) {
                    ZrcAbsListView.this.mTouchMode = -1;
                    ZrcAbsListView.this.setPressed(false);
                    child.setPressed(false);
                    return;
                }
                ZrcAbsListView.this.mTouchMode = 2;
            }
        }
    }

    private class FlingRunnable implements Runnable {
        private int mLastFlingY;
        private final Scroller mScroller;

        FlingRunnable() {
            this.mScroller = new Scroller(ZrcAbsListView.this.getContext(), new Interpolator() { // from class: com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView.FlingRunnable.1
                @Override // android.animation.TimeInterpolator
                public float getInterpolation(float t) {
                    float t2 = t - 1.0f;
                    return (t2 * t2 * t2 * t2 * t2) + 1.0f;
                }
            });
        }

        void start(int initialVelocity) {
            if (!this.mScroller.isFinished()) {
                this.mScroller.abortAnimation();
            }
            int initialY = initialVelocity < 0 ? Integer.MAX_VALUE : 0;
            this.mLastFlingY = initialY;
            this.mScroller.fling(0, initialY, 0, initialVelocity, 0, Integer.MAX_VALUE, 0, Integer.MAX_VALUE);
            ZrcAbsListView.this.mTouchMode = 4;
            ViewCompat.postOnAnimation(ZrcAbsListView.this, this);
        }

        void startScroll(int distance, int duration, boolean linear) {
            if (!this.mScroller.isFinished()) {
                this.mScroller.abortAnimation();
            }
            int initialY = distance < 0 ? Integer.MAX_VALUE : 0;
            this.mLastFlingY = initialY;
            this.mScroller.startScroll(0, initialY, 0, distance, duration);
            ZrcAbsListView.this.mTouchMode = 4;
            ViewCompat.postOnAnimation(ZrcAbsListView.this, this);
        }

        void endFling() {
            int oldTouchMode = ZrcAbsListView.this.mTouchMode;
            ZrcAbsListView.this.mTouchMode = -1;
            ZrcAbsListView.this.removeCallbacks(this);
            ZrcAbsListView.this.reportScrollStateChange(0);
            ZrcAbsListView.this.clearScrollingCache();
            this.mScroller.abortAnimation();
            if (ZrcAbsListView.this.mZrcHeader != null && oldTouchMode == 5 && ZrcAbsListView.this.mZrcHeader.getState() == 5) {
                scrollToAdjustViewsUpOrDown();
            }
        }

        boolean scrollToAdjustViewsUpOrDown() {
            int firstPosition = ZrcAbsListView.this.mFirstPosition;
            int childCount = ZrcAbsListView.this.getChildCount();
            int firstTop = childCount == 0 ? ZrcAbsListView.this.mFirstTop : ZrcAbsListView.this.getChildAt(0).getTop();
            int lastBottom = childCount == 0 ? firstTop : ZrcAbsListView.this.getChildAt(childCount - 1).getBottom();
            if (firstPosition + childCount >= ZrcAbsListView.this.mItemCount - 1 && !ZrcAbsListView.this.isRefreshing && !ZrcAbsListView.this.isLoadingMore && ZrcAbsListView.this.isLoadMoreOn && ZrcAbsListView.this.onLoadMoreStart != null) {
                ZrcAbsListView.this.isLoadingMore = true;
                ZrcAbsListView.this.onLoadMoreStart.onStart();
            }
            if (ZrcAbsListView.this.isRefreshing || ZrcAbsListView.this.isLoadingMore) {
                lastBottom += ZrcAbsListView.this.mZrcFooter.getHeight();
            }
            Rect listPadding = ZrcAbsListView.this.mListPadding;
            Headable zrcHeader = ZrcAbsListView.this.mZrcHeader;
            boolean isOnLoading = zrcHeader != null && zrcHeader.getState() == 1;
            int topOffset = firstTop - ((ZrcAbsListView.this.showHeader ? zrcHeader.getHeight() : 0) + (ZrcAbsListView.this.mFirstTopOffset + listPadding.top));
            boolean cannotScrollDown = firstPosition == 0 && topOffset > 0;
            boolean isTooShort = childCount == ZrcAbsListView.this.mItemCount && lastBottom - firstTop < ZrcAbsListView.this.getHeight();
            int bottomOffset = isTooShort ? (firstTop - listPadding.top) - ZrcAbsListView.this.mFirstTopOffset : (lastBottom - ZrcAbsListView.this.getHeight()) + listPadding.bottom + ZrcAbsListView.this.mLastBottomOffset;
            boolean cannotScrollUp = firstPosition + childCount == ZrcAbsListView.this.mItemCount && bottomOffset < 0;
            if (cannotScrollDown) {
                int duration = (ZrcAbsListView.this.mFirstTopOffset + listPadding.top) - firstTop;
                if (zrcHeader != null && ZrcAbsListView.this.onRefreshStart != null && zrcHeader.getState() == 5) {
                    if (!isOnLoading) {
                        ZrcAbsListView.this.isRefreshing = true;
                        ZrcAbsListView.this.showHeader = true;
                        zrcHeader.stateChange(1, null);
                        ZrcAbsListView.this.onRefreshStart.onStart();
                    }
                    duration += zrcHeader.getHeight();
                } else if (ZrcAbsListView.this.showHeader) {
                    duration += zrcHeader.getHeight();
                }
                startScroll(-duration, ((int) Math.abs(duration / ZrcAbsListView.this.mDensity)) + 50, true);
                ZrcAbsListView.this.mTouchMode = 5;
            } else if (cannotScrollUp) {
                int duration2 = bottomOffset;
                startScroll(duration2, ((int) Math.abs(duration2 / ZrcAbsListView.this.mDensity)) + 50, true);
                ZrcAbsListView.this.mTouchMode = 5;
            } else {
                return false;
            }
            return true;
        }

        @Override // java.lang.Runnable
        public void run() {
            int delta;
            switch (ZrcAbsListView.this.mTouchMode) {
                case 3:
                    if (this.mScroller.isFinished()) {
                        return;
                    }
                    break;
                case 4:
                case 5:
                    break;
                default:
                    endFling();
                    return;
            }
            if (ZrcAbsListView.this.mDataChanged) {
                ZrcAbsListView.this.layoutChildren();
            }
            Scroller scroller = this.mScroller;
            boolean more = scroller.computeScrollOffset();
            int y = scroller.getCurrY();
            int mPaddingBottom = ZrcAbsListView.this.getPaddingBottom();
            int mPaddingTop = ZrcAbsListView.this.getPaddingTop();
            int delta2 = this.mLastFlingY - y;
            if (delta2 > 0) {
                ZrcAbsListView.this.mMotionPosition = ZrcAbsListView.this.mFirstPosition;
                delta = Math.min(((ZrcAbsListView.this.getHeight() - mPaddingBottom) - mPaddingTop) - 1, delta2);
            } else {
                int offsetToLast = ZrcAbsListView.this.getChildCount() - 1;
                ZrcAbsListView.this.mMotionPosition = ZrcAbsListView.this.mFirstPosition + offsetToLast;
                delta = Math.max(-(((ZrcAbsListView.this.getHeight() - mPaddingBottom) - mPaddingTop) - 1), delta2);
            }
            boolean atEdge = ZrcAbsListView.this.trackMotionScroll(delta, delta);
            boolean atEnd = atEdge && delta != 0;
            int touchMode = ZrcAbsListView.this.mTouchMode;
            if (atEnd) {
                endFling();
                if (touchMode == 4) {
                    scrollToAdjustViewsUpOrDown();
                    return;
                }
                return;
            }
            if (more && !atEnd) {
                this.mLastFlingY = y;
                ViewCompat.postOnAnimation(ZrcAbsListView.this, this);
            } else {
                endFling();
                if (touchMode == 4) {
                    scrollToAdjustViewsUpOrDown();
                }
            }
        }
    }

    class AdapterDataSetObserver extends ZrcAdapterView<ListAdapter>.AdapterDataSetObserver {
        AdapterDataSetObserver() {
            super();
        }

        @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView.AdapterDataSetObserver, android.database.DataSetObserver
        public void onChanged() {
            super.onChanged();
        }

        @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView.AdapterDataSetObserver, android.database.DataSetObserver
        public void onInvalidated() {
            super.onInvalidated();
        }
    }

    class RecycleBin {
        private View[] mActiveViews = new View[0];
        private ArrayList<View> mCurrentScrap;
        private int mFirstActivePosition;
        private RecyclerListener mRecyclerListener;
        private ArrayList<View>[] mScrapViews;
        private ArrayList<View> mSkippedScrap;
        private SparseArrayCompat<View> mTransientStateViews;
        private LongSparseArray<View> mTransientStateViewsById;
        private int mViewTypeCount;

        RecycleBin() {
        }

        public void setViewTypeCount(int viewTypeCount) {
            if (viewTypeCount < 1) {
                throw new IllegalArgumentException("Can't have a viewTypeCount < 1");
            }
            ArrayList<View>[] scrapViews = new ArrayList[viewTypeCount];
            for (int i = 0; i < viewTypeCount; i++) {
                scrapViews[i] = new ArrayList<>();
            }
            this.mViewTypeCount = viewTypeCount;
            this.mCurrentScrap = scrapViews[0];
            this.mScrapViews = scrapViews;
        }

        public void markChildrenDirty() {
            if (this.mViewTypeCount == 1) {
                ArrayList<View> scrap = this.mCurrentScrap;
                int scrapCount = scrap.size();
                for (int i = 0; i < scrapCount; i++) {
                    scrap.get(i).forceLayout();
                }
            } else {
                int typeCount = this.mViewTypeCount;
                for (int i2 = 0; i2 < typeCount; i2++) {
                    ArrayList<View> scrap2 = this.mScrapViews[i2];
                    int scrapCount2 = scrap2.size();
                    for (int j = 0; j < scrapCount2; j++) {
                        scrap2.get(j).forceLayout();
                    }
                }
            }
            if (this.mTransientStateViews != null) {
                int count = this.mTransientStateViews.size();
                for (int i3 = 0; i3 < count; i3++) {
                    this.mTransientStateViews.valueAt(i3).forceLayout();
                }
            }
            if (this.mTransientStateViewsById != null) {
                int count2 = this.mTransientStateViewsById.size();
                for (int i4 = 0; i4 < count2; i4++) {
                    this.mTransientStateViewsById.valueAt(i4).forceLayout();
                }
            }
        }

        public boolean shouldRecycleViewType(int viewType) {
            return viewType >= 0;
        }

        void clear() {
            if (this.mViewTypeCount == 1) {
                ArrayList<View> scrap = this.mCurrentScrap;
                int scrapCount = scrap.size();
                for (int i = 0; i < scrapCount; i++) {
                    ZrcAbsListView.this.removeDetachedView(scrap.remove((scrapCount - 1) - i), false);
                }
            } else {
                int typeCount = this.mViewTypeCount;
                for (int i2 = 0; i2 < typeCount; i2++) {
                    ArrayList<View> scrap2 = this.mScrapViews[i2];
                    int scrapCount2 = scrap2.size();
                    for (int j = 0; j < scrapCount2; j++) {
                        ZrcAbsListView.this.removeDetachedView(scrap2.remove((scrapCount2 - 1) - j), false);
                    }
                }
            }
            if (this.mTransientStateViews != null) {
                this.mTransientStateViews.clear();
            }
            if (this.mTransientStateViewsById != null) {
                this.mTransientStateViewsById.clear();
            }
        }

        void fillActiveViews(int childCount, int firstActivePosition) {
            if (this.mActiveViews.length < childCount) {
                this.mActiveViews = new View[childCount];
            }
            this.mFirstActivePosition = firstActivePosition;
            View[] activeViews = this.mActiveViews;
            for (int i = 0; i < childCount; i++) {
                View child = ZrcAbsListView.this.getChildAt(i);
                LayoutParams lp = (LayoutParams) child.getLayoutParams();
                if (lp != null && lp.viewType != -2) {
                    activeViews[i] = child;
                }
            }
        }

        View getActiveView(int position) {
            int index = position - this.mFirstActivePosition;
            View[] activeViews = this.mActiveViews;
            if (index < 0 || index >= activeViews.length) {
                return null;
            }
            View match = activeViews[index];
            activeViews[index] = null;
            return match;
        }

        View getTransientStateView(int position) {
            int index;
            if (ZrcAbsListView.this.mAdapter != null && ZrcAbsListView.this.mAdapterHasStableIds && this.mTransientStateViewsById != null) {
                long id = ZrcAbsListView.this.mAdapter.getItemId(position);
                View result = this.mTransientStateViewsById.get(id);
                this.mTransientStateViewsById.remove(id);
                return result;
            }
            if (this.mTransientStateViews != null && (index = this.mTransientStateViews.indexOfKey(position)) >= 0) {
                View result2 = this.mTransientStateViews.valueAt(index);
                this.mTransientStateViews.removeAt(index);
                return result2;
            }
            return null;
        }

        void clearTransientStateViews() {
            if (this.mTransientStateViews != null) {
                this.mTransientStateViews.clear();
            }
            if (this.mTransientStateViewsById != null) {
                this.mTransientStateViewsById.clear();
            }
        }

        View getScrapView(int position) {
            if (this.mViewTypeCount == 1) {
                return ZrcAbsListView.retrieveFromScrap(this.mCurrentScrap, position);
            }
            int whichScrap = ZrcAbsListView.this.mAdapter.getItemViewType(position);
            if (whichScrap >= 0 && whichScrap < this.mScrapViews.length) {
                return ZrcAbsListView.retrieveFromScrap(this.mScrapViews[whichScrap], position);
            }
            return null;
        }

        @TargetApi(16)
        void addScrapView(View scrap, int position) {
            LayoutParams lp = (LayoutParams) scrap.getLayoutParams();
            if (lp != null) {
                lp.scrappedFromPosition = position;
                int viewType = lp.viewType;
                if (shouldRecycleViewType(viewType)) {
                    boolean scrapHasTransientState = Build.VERSION.SDK_INT >= 16 ? scrap.hasTransientState() : false;
                    if (scrapHasTransientState) {
                        if (ZrcAbsListView.this.mAdapter != null && ZrcAbsListView.this.mAdapterHasStableIds) {
                            if (this.mTransientStateViewsById == null) {
                                this.mTransientStateViewsById = new LongSparseArray<>();
                            }
                            this.mTransientStateViewsById.put(lp.itemId, scrap);
                            return;
                        } else if (!ZrcAbsListView.this.mDataChanged) {
                            if (this.mTransientStateViews == null) {
                                this.mTransientStateViews = new SparseArrayCompat<>();
                            }
                            this.mTransientStateViews.put(position, scrap);
                            return;
                        } else {
                            if (this.mSkippedScrap == null) {
                                this.mSkippedScrap = new ArrayList<>();
                            }
                            this.mSkippedScrap.add(scrap);
                            return;
                        }
                    }
                    if (this.mViewTypeCount == 1) {
                        this.mCurrentScrap.add(scrap);
                    } else {
                        this.mScrapViews[viewType].add(scrap);
                    }
                    if (this.mRecyclerListener != null) {
                        this.mRecyclerListener.onMovedToScrapHeap(scrap);
                    }
                }
            }
        }

        void removeSkippedScrap() {
            if (this.mSkippedScrap != null) {
                int count = this.mSkippedScrap.size();
                for (int i = 0; i < count; i++) {
                    ZrcAbsListView.this.removeDetachedView(this.mSkippedScrap.get(i), false);
                }
                this.mSkippedScrap.clear();
            }
        }

        @TargetApi(16)
        void scrapActiveViews() {
            View[] activeViews = this.mActiveViews;
            boolean hasListener = this.mRecyclerListener != null;
            boolean multipleScraps = this.mViewTypeCount > 1;
            ArrayList<View> scrapViews = this.mCurrentScrap;
            int count = activeViews.length;
            for (int i = count - 1; i >= 0; i--) {
                View victim = activeViews[i];
                if (victim != null) {
                    LayoutParams lp = (LayoutParams) victim.getLayoutParams();
                    int whichScrap = lp.viewType;
                    activeViews[i] = null;
                    boolean scrapHasTransientState = Build.VERSION.SDK_INT >= 16 ? victim.hasTransientState() : false;
                    if (!shouldRecycleViewType(whichScrap) || scrapHasTransientState) {
                        if (whichScrap != -2 && scrapHasTransientState) {
                            ZrcAbsListView.this.removeDetachedView(victim, false);
                        }
                        if (scrapHasTransientState) {
                            if (ZrcAbsListView.this.mAdapter != null && ZrcAbsListView.this.mAdapterHasStableIds) {
                                if (this.mTransientStateViewsById == null) {
                                    this.mTransientStateViewsById = new LongSparseArray<>();
                                }
                                long id = ZrcAbsListView.this.mAdapter.getItemId(this.mFirstActivePosition + i);
                                this.mTransientStateViewsById.put(id, victim);
                            } else {
                                if (this.mTransientStateViews == null) {
                                    this.mTransientStateViews = new SparseArrayCompat<>();
                                }
                                this.mTransientStateViews.put(this.mFirstActivePosition + i, victim);
                            }
                        }
                    } else {
                        if (multipleScraps) {
                            scrapViews = this.mScrapViews[whichScrap];
                        }
                        victim.onStartTemporaryDetach();
                        lp.scrappedFromPosition = this.mFirstActivePosition + i;
                        scrapViews.add(victim);
                        if (hasListener) {
                            this.mRecyclerListener.onMovedToScrapHeap(victim);
                        }
                    }
                }
            }
            pruneScrapViews();
        }

        @TargetApi(16)
        private void pruneScrapViews() {
            int maxViews = this.mActiveViews.length;
            int viewTypeCount = this.mViewTypeCount;
            ArrayList<View>[] scrapViews = this.mScrapViews;
            for (int i = 0; i < viewTypeCount; i++) {
                ArrayList<View> scrapPile = scrapViews[i];
                int size = scrapPile.size();
                int extras = size - maxViews;
                int j = 0;
                int size2 = size - 1;
                while (j < extras) {
                    ZrcAbsListView.this.removeDetachedView(scrapPile.remove(size2), false);
                    j++;
                    size2--;
                }
            }
            if (this.mTransientStateViews != null) {
                int i2 = 0;
                while (i2 < this.mTransientStateViews.size()) {
                    View v = this.mTransientStateViews.valueAt(i2);
                    if (!v.hasTransientState()) {
                        this.mTransientStateViews.removeAt(i2);
                        i2--;
                    }
                    i2++;
                }
            }
        }

        void reclaimScrapViews(List<View> views) {
            if (this.mViewTypeCount == 1) {
                views.addAll(this.mCurrentScrap);
                return;
            }
            int viewTypeCount = this.mViewTypeCount;
            ArrayList<View>[] scrapViews = this.mScrapViews;
            for (int i = 0; i < viewTypeCount; i++) {
                ArrayList<View> scrapPile = scrapViews[i];
                views.addAll(scrapPile);
            }
        }

        void setCacheColorHint(int color) {
            if (this.mViewTypeCount == 1) {
                ArrayList<View> scrap = this.mCurrentScrap;
                int scrapCount = scrap.size();
                for (int i = 0; i < scrapCount; i++) {
                    scrap.get(i).setDrawingCacheBackgroundColor(color);
                }
            } else {
                int typeCount = this.mViewTypeCount;
                for (int i2 = 0; i2 < typeCount; i2++) {
                    ArrayList<View> scrap2 = this.mScrapViews[i2];
                    int scrapCount2 = scrap2.size();
                    for (int j = 0; j < scrapCount2; j++) {
                        scrap2.get(j).setDrawingCacheBackgroundColor(color);
                    }
                }
            }
            View[] activeViews = this.mActiveViews;
            for (View victim : activeViews) {
                if (victim != null) {
                    victim.setDrawingCacheBackgroundColor(color);
                }
            }
        }
    }
}
