package com.vandenheste.klikr.widget.zrc.widget;

import android.R;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ListAdapter;
import com.vandenheste.klikr.widget.zrc.util.APIUtil;
import com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ZrcListView extends ZrcAbsListView {
    private static final float MAX_SCROLL_FACTOR = 0.33f;
    static final int NO_POSITION = -1;
    private boolean mAreAllItemsSelectable;
    Drawable mDivider;
    int mDividerHeight;
    private boolean mDividerIsOpaque;
    private Paint mDividerPaint;
    private boolean mFooterDividersEnabled;
    private ArrayList<FixedViewInfo> mFooterViewInfos;
    private boolean mHeaderDividersEnabled;
    private ArrayList<FixedViewInfo> mHeaderViewInfos;
    private boolean mIsCacheColorOpaque;
    private int mItemAnimForBottomIn;
    private int mItemAnimForTopIn;
    private boolean mItemsCanFocus;
    private final Rect mTempRect;

    public interface OnItemClickListener {
        void onItemClick(ZrcListView zrcListView, View view, int i, long j);
    }

    public interface OnItemLongClickListener {
        boolean onItemLongClick(ZrcListView zrcListView, View view, int i, long j);
    }

    public interface OnScrollListener {
        public static final int SCROLL_STATE_FLING = 2;
        public static final int SCROLL_STATE_IDLE = 0;
        public static final int SCROLL_STATE_TOUCH_SCROLL = 1;

        void onScroll(ZrcAbsListView zrcAbsListView, int i, int i2, int i3);

        void onScrollStateChanged(ZrcAbsListView zrcAbsListView, int i);
    }

    public interface OnScrollStateListener {
        public static final int DOWN = 1;
        public static final int EDGE = 0;
        public static final int UP = 2;

        void onChange(int i);
    }

    public interface OnStartListener {
        void onStart();
    }

    public ZrcListView(Context context) {
        this(context, null);
    }

    public ZrcListView(Context context, AttributeSet attrs) {
        this(context, attrs, R.attr.listViewStyle);
    }

    public ZrcListView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mTempRect = new Rect();
        this.mHeaderViewInfos = new ArrayList<>();
        this.mFooterViewInfos = new ArrayList<>();
        this.mAreAllItemsSelectable = true;
        this.mItemsCanFocus = false;
        TypedArray a = context.obtainStyledAttributes(attrs, com.vandenheste.klikr.R.styleable.ListView, defStyle, 0);
        Drawable d = a.getDrawable(1);
        if (d != null) {
            setDivider(d);
        }
        int dividerHeight = a.getDimensionPixelSize(2, 0);
        if (dividerHeight != 0) {
            setDividerHeight(dividerHeight);
        }
        this.mHeaderDividersEnabled = a.getBoolean(3, true);
        this.mFooterDividersEnabled = a.getBoolean(4, true);
        this.mItemAnimForTopIn = 0;
        this.mItemAnimForBottomIn = 0;
        a.recycle();
    }

    public int getMaxScrollAmount() {
        return (int) (MAX_SCROLL_FACTOR * (getBottom() - getTop()));
    }

    private void adjustViewsUp() {
        int childCount = getChildCount();
        if (childCount > 0) {
            View child = getChildAt(0);
            int delta = (child.getTop() - this.mListPadding.top) - this.mFirstTopOffset;
            if (this.mFirstPosition != 0) {
                delta -= this.mDividerHeight;
            }
            if (delta < 0) {
                delta = 0;
            }
            if (delta != 0) {
                offsetChildrenTopAndBottom(-delta);
            }
        }
    }

    public void addHeaderView(View v, Object data, boolean isSelectable) {
        FixedViewInfo info = new FixedViewInfo();
        info.view = v;
        info.data = data;
        info.isSelectable = isSelectable;
        this.mHeaderViewInfos.add(info);
        if (this.mAdapter != null) {
            if (!(this.mAdapter instanceof HeaderViewListAdapter)) {
                this.mAdapter = new HeaderViewListAdapter(this.mHeaderViewInfos, this.mFooterViewInfos, this.mAdapter);
            }
            if (this.mDataSetObserver != null) {
                this.mDataSetObserver.onChanged();
            }
        }
    }

    public void addHeaderView(View v) {
        addHeaderView(v, null, true);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView
    public int getHeaderViewsCount() {
        return this.mHeaderViewInfos.size();
    }

    public boolean removeHeaderView(View v) {
        if (this.mHeaderViewInfos.size() <= 0) {
            return false;
        }
        boolean result = false;
        if (this.mAdapter != null && ((HeaderViewListAdapter) this.mAdapter).removeHeader(v)) {
            if (this.mDataSetObserver != null) {
                this.mDataSetObserver.onChanged();
            }
            result = true;
        }
        removeFixedViewInfo(v, this.mHeaderViewInfos);
        return result;
    }

    private void removeFixedViewInfo(View v, ArrayList<FixedViewInfo> where) {
        int len = where.size();
        for (int i = 0; i < len; i++) {
            FixedViewInfo info = where.get(i);
            if (info.view == v) {
                where.remove(i);
                return;
            }
        }
    }

    public void addFooterView(View v, Object data, boolean isSelectable) {
        FixedViewInfo info = new FixedViewInfo();
        info.view = v;
        info.data = data;
        info.isSelectable = isSelectable;
        this.mFooterViewInfos.add(info);
        if (this.mAdapter != null) {
            if (!(this.mAdapter instanceof HeaderViewListAdapter)) {
                this.mAdapter = new HeaderViewListAdapter(this.mHeaderViewInfos, this.mFooterViewInfos, this.mAdapter);
            }
            if (this.mDataSetObserver != null) {
                this.mDataSetObserver.onChanged();
            }
        }
    }

    public void addFooterView(View v) {
        addFooterView(v, null, true);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView
    public int getFooterViewsCount() {
        return this.mFooterViewInfos.size();
    }

    public boolean removeFooterView(View v) {
        if (this.mFooterViewInfos.size() <= 0) {
            return false;
        }
        boolean result = false;
        if (this.mAdapter != null && ((HeaderViewListAdapter) this.mAdapter).removeFooter(v)) {
            if (this.mDataSetObserver != null) {
                this.mDataSetObserver.onChanged();
            }
            result = true;
        }
        removeFixedViewInfo(v, this.mFooterViewInfos);
        return result;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public ListAdapter getAdapter() {
        return this.mAdapter;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView, com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView
    public void setAdapter(ListAdapter adapter) {
        if (this.mAdapter != null && this.mDataSetObserver != null) {
            this.mAdapter.unregisterDataSetObserver(this.mDataSetObserver);
        }
        resetList();
        this.mRecycler.clear();
        if (this.mHeaderViewInfos.size() > 0 || this.mFooterViewInfos.size() > 0) {
            this.mAdapter = new HeaderViewListAdapter(this.mHeaderViewInfos, this.mFooterViewInfos, adapter);
        } else {
            this.mAdapter = adapter;
        }
        super.setAdapter(adapter);
        if (this.mAdapter != null) {
            this.mAreAllItemsSelectable = this.mAdapter.areAllItemsEnabled();
            this.mOldItemCount = this.mItemCount;
            this.mItemCount = this.mAdapter.getCount();
            checkFocus();
            this.mDataSetObserver = new ZrcAbsListView.AdapterDataSetObserver();
            this.mAdapter.registerDataSetObserver(this.mDataSetObserver);
            this.mRecycler.setViewTypeCount(this.mAdapter.getViewTypeCount());
        } else {
            this.mAreAllItemsSelectable = true;
            checkFocus();
        }
        requestLayout();
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView
    void resetList() {
        clearRecycledState(this.mHeaderViewInfos);
        clearRecycledState(this.mFooterViewInfos);
        super.resetList();
        this.mLayoutMode = 0;
    }

    private void clearRecycledState(ArrayList<FixedViewInfo> infos) {
        if (infos != null) {
            int count = infos.size();
            for (int i = 0; i < count; i++) {
                View child = infos.get(i).view;
                ZrcAbsListView.LayoutParams p = (ZrcAbsListView.LayoutParams) child.getLayoutParams();
                if (p != null) {
                    p.recycledHeaderFooter = false;
                }
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public boolean requestChildRectangleOnScreen(View child, Rect rect, boolean immediate) {
        rect.offset(child.getLeft(), child.getTop());
        rect.offset(-child.getScrollX(), -child.getScrollY());
        int height = getHeight();
        int listUnfadedTop = getScrollY();
        int listUnfadedBottom = listUnfadedTop + height;
        int childCount = getChildCount();
        int bottomOfBottomChild = getChildAt(childCount - 1).getBottom();
        int scrollYDelta = 0;
        if (rect.bottom > listUnfadedBottom && rect.top > listUnfadedTop) {
            int distanceToBottom = bottomOfBottomChild - listUnfadedBottom;
            scrollYDelta = Math.min(rect.height() > height ? 0 + (rect.top - listUnfadedTop) : 0 + (rect.bottom - listUnfadedBottom), distanceToBottom);
        } else if (rect.top < listUnfadedTop && rect.bottom < listUnfadedBottom) {
            int scrollYDelta2 = rect.height() > height ? 0 - (listUnfadedBottom - rect.bottom) : 0 - (listUnfadedTop - rect.top);
            int top = getChildAt(0).getTop();
            int deltaToTop = top - listUnfadedTop;
            scrollYDelta = Math.max(scrollYDelta2, deltaToTop);
        }
        boolean scroll = scrollYDelta != 0;
        if (scroll) {
            scrollListItemsBy(-scrollYDelta);
            positionSelector(-1, child);
            invalidate();
        }
        return scroll;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView
    void fillGap(boolean down) {
        int count = getChildCount();
        if (down) {
            int startOffset = count > 0 ? getChildAt(count - 1).getBottom() + this.mDividerHeight : this.mFirstTop + this.mListPadding.top + this.mFirstTopOffset;
            fillDown(this.mFirstPosition + count, startOffset, true);
        } else {
            int startOffset2 = count > 0 ? getChildAt(0).getTop() - this.mDividerHeight : (getHeight() - 0) - this.mLastBottomOffset;
            fillUp(this.mFirstPosition - 1, startOffset2, true);
        }
    }

    void correctTooHighOrTooLow() {
        int count = getCount();
        if (count != 0) {
            if (this.mFirstPosition == 0) {
                int dx = this.mFirstTopOffset - this.mFirstTop;
                if (dx != 0) {
                    if (dx < 0) {
                        trackMotionScroll(dx, dx);
                        return;
                    }
                } else {
                    return;
                }
            }
            if (this.mFirstPosition + count == this.mItemCount) {
                int lastBottom = getChildAt(count - 1).getBottom();
                int dx2 = (getHeight() - this.mLastBottomOffset) - lastBottom;
                if (dx2 > 0) {
                    trackMotionScroll(dx2, dx2);
                    correctTooHighOrTooLow();
                }
            }
        }
    }

    private void fillDown(int pos, int nextTop, boolean isAnim) {
        int end = getBottom() - getTop();
        while (nextTop < end && pos < this.mItemCount) {
            View child = makeAndAddView(pos, nextTop, true, this.mListPadding.left, false);
            nextTop = child.getBottom() + this.mDividerHeight;
            if (isAnim && this.mItemAnimForBottomIn != 0 && child.getVisibility() == 0) {
                child.startAnimation(AnimationUtils.loadAnimation(getContext(), this.mItemAnimForBottomIn));
            }
            pos++;
        }
    }

    private void fillUp(int pos, int nextBottom, boolean isAnim) {
        while (nextBottom > 0 && pos >= 0) {
            View child = makeAndAddView(pos, nextBottom, false, this.mListPadding.left, false);
            nextBottom = child.getTop() - this.mDividerHeight;
            if (isAnim && this.mItemAnimForTopIn != 0 && child.getVisibility() == 0) {
                child.startAnimation(AnimationUtils.loadAnimation(getContext(), this.mItemAnimForTopIn));
            }
            pos--;
        }
        this.mFirstPosition = pos + 1;
    }

    private void fillFromTop(int nextTop) {
        this.mFirstPosition = Math.min(this.mFirstPosition, this.mItemCount - 1);
        if (this.mFirstPosition < 0) {
            this.mFirstPosition = 0;
        }
        fillDown(this.mFirstPosition, nextTop, false);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView, android.view.View
    @TargetApi(11)
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthSize;
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
        int heightMode = View.MeasureSpec.getMode(heightMeasureSpec);
        int widthSize2 = View.MeasureSpec.getSize(widthMeasureSpec);
        int heightSize = View.MeasureSpec.getSize(heightMeasureSpec);
        int childWidth = 0;
        int childHeight = 0;
        int childState = 0;
        this.mItemCount = this.mAdapter == null ? 0 : this.mAdapter.getCount();
        if (this.mItemCount > 0 && (widthMode == 0 || heightMode == 0)) {
            View child = obtainView(0, this.mIsScrap);
            measureScrapChild(child, 0, widthMeasureSpec);
            childWidth = child.getMeasuredWidth();
            childHeight = child.getMeasuredHeight();
            childState = combineMeasuredStates(0, child.getMeasuredState());
            if (recycleOnMeasure() && this.mRecycler.shouldRecycleViewType(((ZrcAbsListView.LayoutParams) child.getLayoutParams()).viewType)) {
                this.mRecycler.addScrapView(child, -1);
            }
        }
        if (widthMode == 0) {
            widthSize = this.mListPadding.left + this.mListPadding.right + childWidth + getVerticalScrollbarWidth();
        } else {
            widthSize = widthSize2 | ((-16777216) & childState);
        }
        if (heightMode == 0) {
            heightSize = this.mListPadding.top + this.mListPadding.bottom + childHeight + this.mFirstTopOffset + this.mLastBottomOffset;
        }
        if (heightMode == Integer.MIN_VALUE) {
            heightSize = measureHeightOfChildren(widthMeasureSpec, 0, -1, heightSize, -1);
        }
        setMeasuredDimension(widthSize, heightSize);
        this.mWidthMeasureSpec = widthMeasureSpec;
    }

    private void measureScrapChild(View child, int position, int widthMeasureSpec) {
        int childHeightSpec;
        ZrcAbsListView.LayoutParams p = (ZrcAbsListView.LayoutParams) child.getLayoutParams();
        if (p == null) {
            p = (ZrcAbsListView.LayoutParams) generateDefaultLayoutParams();
            child.setLayoutParams(p);
        }
        p.viewType = this.mAdapter.getItemViewType(position);
        p.forceAdd = true;
        int childWidthSpec = ViewGroup.getChildMeasureSpec(widthMeasureSpec, this.mListPadding.left + this.mListPadding.right, p.width);
        int lpHeight = p.height;
        if (lpHeight > 0) {
            childHeightSpec = View.MeasureSpec.makeMeasureSpec(lpHeight, 1073741824);
        } else {
            childHeightSpec = View.MeasureSpec.makeMeasureSpec(0, 0);
        }
        child.measure(childWidthSpec, childHeightSpec);
    }

    protected boolean recycleOnMeasure() {
        return true;
    }

    final int measureHeightOfChildren(int widthMeasureSpec, int startPosition, int endPosition, int maxHeight, int disallowPartialChildPosition) {
        ListAdapter adapter = this.mAdapter;
        if (adapter == null) {
            return this.mListPadding.top + this.mListPadding.bottom + this.mFirstTopOffset + this.mLastBottomOffset;
        }
        int returnedHeight = this.mListPadding.top + this.mListPadding.bottom + this.mFirstTopOffset + this.mLastBottomOffset;
        int dividerHeight = (this.mDividerHeight <= 0 || this.mDivider == null) ? 0 : this.mDividerHeight;
        int prevHeightWithoutPartialChild = 0;
        if (endPosition == -1) {
            endPosition = adapter.getCount() - 1;
        }
        ZrcAbsListView.RecycleBin recycleBin = this.mRecycler;
        boolean recyle = recycleOnMeasure();
        boolean[] isScrap = this.mIsScrap;
        int i = startPosition;
        while (i <= endPosition) {
            View child = obtainView(i, isScrap);
            measureScrapChild(child, i, widthMeasureSpec);
            if (i > 0) {
                returnedHeight += dividerHeight;
            }
            if (recyle && recycleBin.shouldRecycleViewType(((ZrcAbsListView.LayoutParams) child.getLayoutParams()).viewType)) {
                recycleBin.addScrapView(child, -1);
            }
            returnedHeight += child.getMeasuredHeight();
            if (returnedHeight >= maxHeight) {
                return (disallowPartialChildPosition < 0 || i <= disallowPartialChildPosition || prevHeightWithoutPartialChild <= 0 || returnedHeight == maxHeight) ? maxHeight : prevHeightWithoutPartialChild;
            }
            if (disallowPartialChildPosition >= 0 && i >= disallowPartialChildPosition) {
                prevHeightWithoutPartialChild = returnedHeight;
            }
            i++;
        }
        int prevHeightWithoutPartialChild2 = returnedHeight;
        return prevHeightWithoutPartialChild2;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView
    int findMotionRow(int y) {
        int childCount = getChildCount();
        if (childCount > 0) {
            for (int i = 0; i < childCount; i++) {
                View v = getChildAt(i);
                if (y <= v.getBottom()) {
                    return this.mFirstPosition + i;
                }
            }
        }
        return -1;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView
    @TargetApi(16)
    protected void layoutChildren() {
        boolean blockLayoutRequests = this.mBlockLayoutRequests;
        if (!blockLayoutRequests) {
            this.mBlockLayoutRequests = true;
            try {
                super.layoutChildren();
                invalidate();
                int childrenTop = this.mListPadding.top + this.mFirstTopOffset;
                int childrenBottom = ((getBottom() - getTop()) - this.mListPadding.bottom) - this.mLastBottomOffset;
                int childCount = getChildCount();
                boolean dataChanged = this.mDataChanged;
                if (dataChanged) {
                    handleDataChanged();
                }
                if (this.mAdapter != null && this.mItemCount != this.mAdapter.getCount()) {
                    throw new IllegalStateException("The content of the adapter has changed but ListView did not receive a notification. Make sure the content of your adapter is not modified from a background thread, but only from the UI thread. Make sure your adapter calls notifyDataSetChanged() when its content changes. [in ListView(" + getId() + ", " + getClass() + ") with Adapter(" + this.mAdapter.getClass() + ")]");
                }
                View focusedChild = getFocusedChild();
                if (focusedChild != null) {
                    focusedChild.setHasTransientState(true);
                }
                int firstPosition = this.mFirstPosition;
                int firstTop = this.mFirstTop;
                ZrcAbsListView.RecycleBin recycleBin = this.mRecycler;
                if (dataChanged) {
                    for (int i = 0; i < childCount; i++) {
                        recycleBin.addScrapView(getChildAt(i), firstPosition + i);
                    }
                } else {
                    recycleBin.fillActiveViews(childCount, firstPosition);
                }
                detachAllViewsFromParent();
                recycleBin.removeSkippedScrap();
                switch (this.mLayoutMode) {
                    case 1:
                        this.mFirstPosition = 0;
                        fillFromTop(childrenTop);
                        break;
                    case 2:
                    default:
                        if (this.mItemCount == 0) {
                            if (this.mTouchMode != 3) {
                                scrollToAdjustViewsUpOrDown();
                            }
                        } else if (firstPosition >= this.mItemCount) {
                            this.mFirstPosition = this.mItemCount - 1;
                            View child = makeAndAddView(this.mFirstPosition, 1, false, this.mListPadding.left, false);
                            if (this.mItemAnimForTopIn != 0 && child.getVisibility() == 0) {
                                child.startAnimation(AnimationUtils.loadAnimation(getContext(), this.mItemAnimForTopIn));
                            }
                            scrollToAdjustViewsUpOrDown();
                        } else {
                            fillDown(firstPosition, firstTop, false);
                            if (this.mTouchMode != 3) {
                                scrollToAdjustViewsUpOrDown();
                            }
                        }
                        break;
                    case 3:
                        fillUp(this.mItemCount - 1, childrenBottom, false);
                        adjustViewsUp();
                        break;
                }
                recycleBin.scrapActiveViews();
                if (this.mTouchMode == 1 || this.mTouchMode == 2) {
                    View child2 = getChildAt(this.mMotionPosition - this.mFirstPosition);
                    if (child2 != null) {
                        positionSelector(this.mMotionPosition, child2);
                    }
                } else {
                    this.mSelectorRect.setEmpty();
                }
                this.mLayoutMode = 0;
                this.mDataChanged = false;
                if (this.mPositionScrollAfterLayout != null) {
                    post(this.mPositionScrollAfterLayout);
                    this.mPositionScrollAfterLayout = null;
                }
                updateScrollIndicators();
                invokeOnItemScrollListener();
            } finally {
                if (!blockLayoutRequests) {
                    this.mBlockLayoutRequests = false;
                }
            }
        }
    }

    private View makeAndAddView(int position, int y, boolean flow, int childrenLeft, boolean selected) {
        View child;
        if (!this.mDataChanged && (child = this.mRecycler.getActiveView(position)) != null) {
            setupChild(child, position, y, flow, childrenLeft, selected, true);
            return child;
        }
        View child2 = obtainView(position, this.mIsScrap);
        setupChild(child2, position, y, flow, childrenLeft, selected, this.mIsScrap[0]);
        return child2;
    }

    @TargetApi(11)
    private void setupChild(View child, int position, int y, boolean flowDown, int childrenLeft, boolean selected, boolean recycled) {
        int childHeightSpec;
        boolean isSelected = selected && shouldShowSelector();
        boolean updateChildSelected = isSelected != child.isSelected();
        int mode = this.mTouchMode;
        boolean isPressed = mode > 0 && mode < 3 && this.mMotionPosition == position;
        boolean updateChildPressed = isPressed != child.isPressed();
        boolean needToMeasure = !recycled || updateChildSelected || child.isLayoutRequested();
        ZrcAbsListView.LayoutParams p = (ZrcAbsListView.LayoutParams) child.getLayoutParams();
        if (p == null) {
            p = (ZrcAbsListView.LayoutParams) generateDefaultLayoutParams();
        }
        p.viewType = this.mAdapter.getItemViewType(position);
        if ((recycled && !p.forceAdd) || (p.recycledHeaderFooter && p.viewType == -2)) {
            attachViewToParent(child, flowDown ? -1 : 0, p);
        } else {
            p.forceAdd = false;
            if (p.viewType == -2) {
                p.recycledHeaderFooter = true;
            }
            addViewInLayout(child, flowDown ? -1 : 0, p, true);
        }
        if (updateChildSelected) {
            child.setSelected(isSelected);
        }
        if (updateChildPressed) {
            child.setPressed(isPressed);
        }
        if (needToMeasure) {
            int childWidthSpec = ViewGroup.getChildMeasureSpec(this.mWidthMeasureSpec, this.mListPadding.left + this.mListPadding.right, p.width);
            int lpHeight = p.height;
            if (lpHeight > 0) {
                childHeightSpec = View.MeasureSpec.makeMeasureSpec(lpHeight, 1073741824);
            } else {
                childHeightSpec = View.MeasureSpec.makeMeasureSpec(0, 0);
            }
            child.measure(childWidthSpec, childHeightSpec);
        } else {
            cleanupLayoutState(child);
        }
        int w = child.getMeasuredWidth();
        int h = child.getMeasuredHeight();
        int childTop = flowDown ? y : y - h;
        if (needToMeasure) {
            int childRight = childrenLeft + w;
            int childBottom = childTop + h;
            child.layout(childrenLeft, childTop, childRight, childBottom);
        } else {
            child.offsetLeftAndRight(childrenLeft - child.getLeft());
            child.offsetTopAndBottom(childTop - child.getTop());
        }
        if (this.mCachingStarted && !child.isDrawingCacheEnabled()) {
            child.setDrawingCacheEnabled(true);
        }
        if (recycled && ((ZrcAbsListView.LayoutParams) child.getLayoutParams()).scrappedFromPosition != position && APIUtil.isSupport(11)) {
            child.jumpDrawablesToCurrentState();
        }
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAdapterView, android.view.ViewGroup
    protected boolean canAnimate() {
        return super.canAnimate() && this.mItemCount > 0;
    }

    private void scrollListItemsBy(int amount) {
        int lastVisiblePosition;
        offsetChildrenTopAndBottom(amount);
        int listBottom = (getHeight() - this.mListPadding.bottom) - this.mLastBottomOffset;
        int listTop = this.mListPadding.top + this.mFirstTopOffset;
        ZrcAbsListView.RecycleBin recycleBin = this.mRecycler;
        if (amount < 0) {
            int numChildren = getChildCount();
            View last = getChildAt(numChildren - 1);
            while (last.getBottom() < listBottom && (this.mFirstPosition + numChildren) - 1 < this.mItemCount - 1) {
                last = addViewBelow(last, lastVisiblePosition);
                numChildren++;
            }
            if (last.getBottom() < listBottom) {
            }
            View first = getChildAt(0);
            while (first.getBottom() < listTop) {
                ZrcAbsListView.LayoutParams layoutParams = (ZrcAbsListView.LayoutParams) first.getLayoutParams();
                if (recycleBin.shouldRecycleViewType(layoutParams.viewType)) {
                    recycleBin.addScrapView(first, this.mFirstPosition);
                }
                detachViewFromParent(first);
                first = getChildAt(0);
                this.mFirstPosition++;
            }
            return;
        }
        View first2 = getChildAt(0);
        while (first2.getTop() > listTop && this.mFirstPosition > 0) {
            first2 = addViewAbove(first2, this.mFirstPosition);
            this.mFirstPosition--;
        }
        if (first2.getTop() > listTop) {
        }
        int lastIndex = getChildCount() - 1;
        View last2 = getChildAt(lastIndex);
        while (last2.getTop() > listBottom) {
            ZrcAbsListView.LayoutParams layoutParams2 = (ZrcAbsListView.LayoutParams) last2.getLayoutParams();
            if (recycleBin.shouldRecycleViewType(layoutParams2.viewType)) {
                recycleBin.addScrapView(last2, this.mFirstPosition + lastIndex);
            }
            detachViewFromParent(last2);
            lastIndex--;
            last2 = getChildAt(lastIndex);
        }
    }

    private View addViewAbove(View theView, int position) {
        int abovePosition = position - 1;
        View view = obtainView(abovePosition, this.mIsScrap);
        int edgeOfNewChild = theView.getTop() - this.mDividerHeight;
        setupChild(view, abovePosition, edgeOfNewChild, false, this.mListPadding.left, false, this.mIsScrap[0]);
        return view;
    }

    private View addViewBelow(View theView, int position) {
        int belowPosition = position + 1;
        View view = obtainView(belowPosition, this.mIsScrap);
        int edgeOfNewChild = theView.getBottom() + this.mDividerHeight;
        setupChild(view, belowPosition, edgeOfNewChild, true, this.mListPadding.left, false, this.mIsScrap[0]);
        return view;
    }

    public boolean getItemsCanFocus() {
        return this.mItemsCanFocus;
    }

    public void setItemsCanFocus(boolean itemsCanFocus) {
        this.mItemsCanFocus = itemsCanFocus;
        if (!itemsCanFocus) {
            setDescendantFocusability(393216);
        }
    }

    @Override // android.view.View
    public boolean isOpaque() {
        boolean retValue = (this.mCachingActive && this.mIsCacheColorOpaque && this.mDividerIsOpaque) || super.isOpaque();
        if (retValue) {
            int listTop = this.mListPadding != null ? this.mListPadding.top + this.mFirstTopOffset : getPaddingTop();
            View first = getChildAt(0);
            if (first == null || first.getTop() > listTop) {
                return false;
            }
            int listBottom = getHeight() - (this.mListPadding != null ? this.mListPadding.bottom + this.mLastBottomOffset : getPaddingBottom());
            View last = getChildAt(getChildCount() - 1);
            if (last == null || last.getBottom() < listBottom) {
                return false;
            }
            return retValue;
        }
        return retValue;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView
    public void setCacheColorHint(int color) {
        boolean opaque = (color >>> 24) == 255;
        this.mIsCacheColorOpaque = opaque;
        if (opaque) {
            if (this.mDividerPaint == null) {
                this.mDividerPaint = new Paint();
            }
            this.mDividerPaint.setColor(color);
        }
        super.setCacheColorHint(color);
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView, android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        int firstTop;
        if (this.mCachingStarted) {
            this.mCachingActive = true;
        }
        int dividerHeight = this.mDividerHeight;
        boolean drawDividers = dividerHeight > 0 && this.mDivider != null;
        if (drawDividers) {
            Rect bounds = this.mTempRect;
            bounds.left = getPaddingLeft();
            bounds.right = (getRight() - getLeft()) - getPaddingRight();
            int mBottom = getBottom();
            int mTop = getTop();
            int mScrollY = getScrollY();
            int count = getChildCount();
            int headerCount = this.mHeaderViewInfos.size();
            int itemCount = this.mItemCount;
            int footerLimit = itemCount - this.mFooterViewInfos.size();
            boolean headerDividers = this.mHeaderDividersEnabled;
            boolean footerDividers = this.mFooterDividersEnabled;
            int first = this.mFirstPosition;
            boolean areAllItemsSelectable = this.mAreAllItemsSelectable;
            ListAdapter adapter = this.mAdapter;
            boolean fillForMissingDividers = isOpaque() && !super.isOpaque();
            if (fillForMissingDividers && this.mDividerPaint == null && this.mIsCacheColorOpaque) {
                this.mDividerPaint = new Paint();
                this.mDividerPaint.setColor(getCacheColorHint());
            }
            Paint paint = this.mDividerPaint;
            int listBottom = ((mBottom - mTop) - 0) + mScrollY;
            if (getChildCount() > 0 && (firstTop = getChildAt(0).getTop()) > 0) {
                bounds.top = firstTop - dividerHeight;
                bounds.bottom = firstTop;
                drawDivider(canvas, bounds, 0);
            }
            int i = 0;
            while (i < count) {
                int itemIndex = first + i;
                boolean isHeader = itemIndex < headerCount;
                boolean isFooter = itemIndex >= footerLimit;
                if ((headerDividers || !isHeader) && (footerDividers || !isFooter)) {
                    View child = getChildAt(i);
                    int bottom = child.getBottom();
                    boolean isLastItem = i == count + (-1);
                    if (drawDividers && bottom < listBottom) {
                        int nextIndex = itemIndex + 1;
                        if (areAllItemsSelectable || ((adapter.isEnabled(itemIndex) || ((headerDividers && isHeader) || (footerDividers && isFooter))) && (isLastItem || adapter.isEnabled(nextIndex) || ((headerDividers && nextIndex < headerCount) || (footerDividers && nextIndex >= footerLimit))))) {
                            bounds.top = bottom;
                            bounds.bottom = bottom + dividerHeight;
                            drawDivider(canvas, bounds, i);
                        } else if (fillForMissingDividers) {
                            bounds.top = bottom;
                            bounds.bottom = bottom + dividerHeight;
                            canvas.drawRect(bounds, paint);
                        }
                    }
                }
                i++;
            }
        }
        super.dispatchDraw(canvas);
    }

    @Override // android.view.ViewGroup
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) {
        boolean more = super.drawChild(canvas, child, drawingTime);
        if (this.mCachingActive) {
            this.mCachingActive = false;
        }
        return more;
    }

    void drawDivider(Canvas canvas, Rect bounds, int childIndex) {
        Drawable divider = this.mDivider;
        divider.setBounds(bounds);
        divider.draw(canvas);
    }

    public Drawable getDivider() {
        return this.mDivider;
    }

    public void setDivider(Drawable divider) {
        if (divider != null) {
            this.mDividerHeight = divider.getIntrinsicHeight();
        } else {
            this.mDividerHeight = 0;
        }
        this.mDivider = divider;
        this.mDividerIsOpaque = divider == null || divider.getOpacity() == -1;
        requestLayout();
        invalidate();
    }

    public int getDividerHeight() {
        return this.mDividerHeight;
    }

    public void setDividerHeight(int height) {
        this.mDividerHeight = height;
        requestLayout();
        invalidate();
    }

    public void setHeaderDividersEnabled(boolean headerDividersEnabled) {
        this.mHeaderDividersEnabled = headerDividersEnabled;
        invalidate();
    }

    public boolean areHeaderDividersEnabled() {
        return this.mHeaderDividersEnabled;
    }

    public void setFooterDividersEnabled(boolean footerDividersEnabled) {
        this.mFooterDividersEnabled = footerDividersEnabled;
        invalidate();
    }

    public boolean areFooterDividersEnabled() {
        return this.mFooterDividersEnabled;
    }

    @Override // com.vandenheste.klikr.widget.zrc.widget.ZrcAbsListView, android.view.View
    protected void onFocusChanged(boolean gainFocus, int direction, Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        ListAdapter adapter = this.mAdapter;
        if (adapter != null && gainFocus && previouslyFocusedRect != null) {
            previouslyFocusedRect.offset(getScrollX(), getScrollY());
            if (adapter.getCount() < getChildCount() + this.mFirstPosition) {
                this.mLayoutMode = 0;
                layoutChildren();
            }
            Rect otherRect = this.mTempRect;
            int minDistance = Integer.MAX_VALUE;
            int childCount = getChildCount();
            int firstPosition = this.mFirstPosition;
            for (int i = 0; i < childCount; i++) {
                if (adapter.isEnabled(firstPosition + i)) {
                    View other = getChildAt(i);
                    other.getDrawingRect(otherRect);
                    offsetDescendantRectToMyCoords(other, otherRect);
                    int distance = getDistance(previouslyFocusedRect, otherRect, direction);
                    if (distance < minDistance) {
                        minDistance = distance;
                    }
                }
            }
        }
        requestLayout();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        int count = getChildCount();
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                addHeaderView(getChildAt(i));
            }
            removeAllViews();
        }
    }

    public void setItemAnimForTopIn(int animId) {
        this.mItemAnimForTopIn = animId;
    }

    public void setItemAnimForBottomIn(int animId) {
        this.mItemAnimForBottomIn = animId;
    }

    public void setSelection(int i) {
        this.mFirstPosition = i;
        this.mFirstTop = 0;
        layoutChildren();
        correctTooHighOrTooLow();
    }

    public class FixedViewInfo {
        public Object data;
        public boolean isSelectable;
        public View view;

        public FixedViewInfo() {
        }
    }
}
