package com.vandenheste.klikr.widget.mygridview;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.support.v4.view.MotionEventCompat;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Pair;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListAdapter;
import com.vandenheste.klikr.R;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

/* JADX INFO: loaded from: classes.dex */
public class DynamicGridView extends GridView {
    private static final int INVALID_ID = -1;
    private static final int MOVE_DURATION = 300;
    private static final int SMOOTH_SCROLL_AMOUNT_AT_EDGE = 8;
    private List<Long> idList;
    private int mActivePointerId;
    private boolean mCellIsMobile;
    private DynamicGridModification mCurrentModification;
    private int mDownX;
    private int mDownY;
    private OnDragListener mDragListener;
    private OnDropListener mDropListener;
    private OnEditModeChangeListener mEditModeChangeListener;
    private boolean mHoverAnimation;
    private BitmapDrawable mHoverCell;
    private Rect mHoverCellCurrentBounds;
    private Rect mHoverCellOriginalBounds;
    private boolean mIsEditMode;
    private boolean mIsEditModeEnabled;
    private boolean mIsMobileScrolling;
    private boolean mIsWaitingForScrollFinish;
    private int mLastEventX;
    private int mLastEventY;
    private AdapterView.OnItemClickListener mLocalItemClickListener;
    private long mMobileItemId;
    private View mMobileView;
    private Stack<DynamicGridModification> mModificationStack;
    private int mOverlapIfSwitchStraightLine;
    private boolean mReorderAnimation;
    private AbsListView.OnScrollListener mScrollListener;
    private int mScrollState;
    private OnSelectedItemBitmapCreationListener mSelectedItemBitmapCreationListener;
    private int mSmoothScrollAmountAtEdge;
    private int mTotalOffsetX;
    private int mTotalOffsetY;
    private boolean mUndoSupportEnabled;
    private AdapterView.OnItemClickListener mUserItemClickListener;
    private AbsListView.OnScrollListener mUserScrollListener;
    private List<ObjectAnimator> mWobbleAnimators;
    private boolean mWobbleInEditMode;

    public interface OnDragListener {
        void onDragPositionsChanged(int i, int i2);

        void onDragStarted(int i);
    }

    public interface OnDropListener {
        void onActionDrop();
    }

    public interface OnEditModeChangeListener {
        void onEditModeChanged(boolean z);
    }

    public interface OnSelectedItemBitmapCreationListener {
        void onPostSelectedItemBitmapCreation(View view, int i, long j);

        void onPreSelectedItemBitmapCreation(View view, int i, long j);
    }

    private interface SwitchCellAnimator {
        void animateSwitchCell(int i, int i2);
    }

    public DynamicGridView(Context context) {
        super(context);
        this.mTotalOffsetY = 0;
        this.mTotalOffsetX = 0;
        this.mDownX = -1;
        this.mDownY = -1;
        this.mLastEventY = -1;
        this.mLastEventX = -1;
        this.idList = new ArrayList();
        this.mMobileItemId = -1L;
        this.mCellIsMobile = false;
        this.mActivePointerId = -1;
        this.mSmoothScrollAmountAtEdge = 0;
        this.mIsWaitingForScrollFinish = false;
        this.mScrollState = 0;
        this.mIsEditMode = false;
        this.mWobbleAnimators = new LinkedList();
        this.mWobbleInEditMode = true;
        this.mIsEditModeEnabled = true;
        this.mLocalItemClickListener = new AdapterView.OnItemClickListener() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (!DynamicGridView.this.isEditMode() && DynamicGridView.this.isEnabled() && DynamicGridView.this.mUserItemClickListener != null) {
                    DynamicGridView.this.mUserItemClickListener.onItemClick(parent, view, position, id);
                }
            }
        };
        this.mScrollListener = new AbsListView.OnScrollListener() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.7
            private int mCurrentFirstVisibleItem;
            private int mCurrentScrollState;
            private int mCurrentVisibleItemCount;
            private int mPreviousFirstVisibleItem = -1;
            private int mPreviousVisibleItemCount = -1;

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                this.mCurrentFirstVisibleItem = firstVisibleItem;
                this.mCurrentVisibleItemCount = visibleItemCount;
                this.mPreviousFirstVisibleItem = this.mPreviousFirstVisibleItem == -1 ? this.mCurrentFirstVisibleItem : this.mPreviousFirstVisibleItem;
                this.mPreviousVisibleItemCount = this.mPreviousVisibleItemCount == -1 ? this.mCurrentVisibleItemCount : this.mPreviousVisibleItemCount;
                checkAndHandleFirstVisibleCellChange();
                checkAndHandleLastVisibleCellChange();
                this.mPreviousFirstVisibleItem = this.mCurrentFirstVisibleItem;
                this.mPreviousVisibleItemCount = this.mCurrentVisibleItemCount;
                if (DynamicGridView.this.isPostHoneycomb() && DynamicGridView.this.mWobbleInEditMode) {
                    updateWobbleState(visibleItemCount);
                }
                if (DynamicGridView.this.mUserScrollListener != null) {
                    DynamicGridView.this.mUserScrollListener.onScroll(view, firstVisibleItem, visibleItemCount, totalItemCount);
                }
            }

            @TargetApi(11)
            private void updateWobbleState(int visibleItemCount) {
                for (int i = 0; i < visibleItemCount; i++) {
                    View child = DynamicGridView.this.getChildAt(i);
                    if (child != null) {
                        if (DynamicGridView.this.mMobileItemId != -1 && Boolean.TRUE != child.getTag(R.id.dgv_wobble_tag)) {
                            if (i % 2 == 0) {
                                DynamicGridView.this.animateWobble(child);
                            } else {
                                DynamicGridView.this.animateWobbleInverse(child);
                            }
                            child.setTag(R.id.dgv_wobble_tag, true);
                        } else if (DynamicGridView.this.mMobileItemId == -1 && child.getRotation() != 0.0f) {
                            child.setRotation(0.0f);
                            child.setTag(R.id.dgv_wobble_tag, false);
                        }
                    }
                }
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                this.mCurrentScrollState = scrollState;
                DynamicGridView.this.mScrollState = scrollState;
                isScrollCompleted();
                if (DynamicGridView.this.mUserScrollListener != null) {
                    DynamicGridView.this.mUserScrollListener.onScrollStateChanged(view, scrollState);
                }
            }

            private void isScrollCompleted() {
                if (this.mCurrentVisibleItemCount > 0 && this.mCurrentScrollState == 0) {
                    if (!DynamicGridView.this.mCellIsMobile || !DynamicGridView.this.mIsMobileScrolling) {
                        if (DynamicGridView.this.mIsWaitingForScrollFinish) {
                            DynamicGridView.this.touchEventsEnded();
                            return;
                        }
                        return;
                    }
                    DynamicGridView.this.handleMobileCellScroll();
                }
            }

            public void checkAndHandleFirstVisibleCellChange() {
                if (this.mCurrentFirstVisibleItem != this.mPreviousFirstVisibleItem && DynamicGridView.this.mCellIsMobile && DynamicGridView.this.mMobileItemId != -1) {
                    DynamicGridView.this.updateNeighborViewsForId(DynamicGridView.this.mMobileItemId);
                    DynamicGridView.this.handleCellSwitch();
                }
            }

            public void checkAndHandleLastVisibleCellChange() {
                int currentLastVisibleItem = this.mCurrentFirstVisibleItem + this.mCurrentVisibleItemCount;
                int previousLastVisibleItem = this.mPreviousFirstVisibleItem + this.mPreviousVisibleItemCount;
                if (currentLastVisibleItem != previousLastVisibleItem && DynamicGridView.this.mCellIsMobile && DynamicGridView.this.mMobileItemId != -1) {
                    DynamicGridView.this.updateNeighborViewsForId(DynamicGridView.this.mMobileItemId);
                    DynamicGridView.this.handleCellSwitch();
                }
            }
        };
        init(context);
    }

    public DynamicGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mTotalOffsetY = 0;
        this.mTotalOffsetX = 0;
        this.mDownX = -1;
        this.mDownY = -1;
        this.mLastEventY = -1;
        this.mLastEventX = -1;
        this.idList = new ArrayList();
        this.mMobileItemId = -1L;
        this.mCellIsMobile = false;
        this.mActivePointerId = -1;
        this.mSmoothScrollAmountAtEdge = 0;
        this.mIsWaitingForScrollFinish = false;
        this.mScrollState = 0;
        this.mIsEditMode = false;
        this.mWobbleAnimators = new LinkedList();
        this.mWobbleInEditMode = true;
        this.mIsEditModeEnabled = true;
        this.mLocalItemClickListener = new AdapterView.OnItemClickListener() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (!DynamicGridView.this.isEditMode() && DynamicGridView.this.isEnabled() && DynamicGridView.this.mUserItemClickListener != null) {
                    DynamicGridView.this.mUserItemClickListener.onItemClick(parent, view, position, id);
                }
            }
        };
        this.mScrollListener = new AbsListView.OnScrollListener() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.7
            private int mCurrentFirstVisibleItem;
            private int mCurrentScrollState;
            private int mCurrentVisibleItemCount;
            private int mPreviousFirstVisibleItem = -1;
            private int mPreviousVisibleItemCount = -1;

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                this.mCurrentFirstVisibleItem = firstVisibleItem;
                this.mCurrentVisibleItemCount = visibleItemCount;
                this.mPreviousFirstVisibleItem = this.mPreviousFirstVisibleItem == -1 ? this.mCurrentFirstVisibleItem : this.mPreviousFirstVisibleItem;
                this.mPreviousVisibleItemCount = this.mPreviousVisibleItemCount == -1 ? this.mCurrentVisibleItemCount : this.mPreviousVisibleItemCount;
                checkAndHandleFirstVisibleCellChange();
                checkAndHandleLastVisibleCellChange();
                this.mPreviousFirstVisibleItem = this.mCurrentFirstVisibleItem;
                this.mPreviousVisibleItemCount = this.mCurrentVisibleItemCount;
                if (DynamicGridView.this.isPostHoneycomb() && DynamicGridView.this.mWobbleInEditMode) {
                    updateWobbleState(visibleItemCount);
                }
                if (DynamicGridView.this.mUserScrollListener != null) {
                    DynamicGridView.this.mUserScrollListener.onScroll(view, firstVisibleItem, visibleItemCount, totalItemCount);
                }
            }

            @TargetApi(11)
            private void updateWobbleState(int visibleItemCount) {
                for (int i = 0; i < visibleItemCount; i++) {
                    View child = DynamicGridView.this.getChildAt(i);
                    if (child != null) {
                        if (DynamicGridView.this.mMobileItemId != -1 && Boolean.TRUE != child.getTag(R.id.dgv_wobble_tag)) {
                            if (i % 2 == 0) {
                                DynamicGridView.this.animateWobble(child);
                            } else {
                                DynamicGridView.this.animateWobbleInverse(child);
                            }
                            child.setTag(R.id.dgv_wobble_tag, true);
                        } else if (DynamicGridView.this.mMobileItemId == -1 && child.getRotation() != 0.0f) {
                            child.setRotation(0.0f);
                            child.setTag(R.id.dgv_wobble_tag, false);
                        }
                    }
                }
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                this.mCurrentScrollState = scrollState;
                DynamicGridView.this.mScrollState = scrollState;
                isScrollCompleted();
                if (DynamicGridView.this.mUserScrollListener != null) {
                    DynamicGridView.this.mUserScrollListener.onScrollStateChanged(view, scrollState);
                }
            }

            private void isScrollCompleted() {
                if (this.mCurrentVisibleItemCount > 0 && this.mCurrentScrollState == 0) {
                    if (!DynamicGridView.this.mCellIsMobile || !DynamicGridView.this.mIsMobileScrolling) {
                        if (DynamicGridView.this.mIsWaitingForScrollFinish) {
                            DynamicGridView.this.touchEventsEnded();
                            return;
                        }
                        return;
                    }
                    DynamicGridView.this.handleMobileCellScroll();
                }
            }

            public void checkAndHandleFirstVisibleCellChange() {
                if (this.mCurrentFirstVisibleItem != this.mPreviousFirstVisibleItem && DynamicGridView.this.mCellIsMobile && DynamicGridView.this.mMobileItemId != -1) {
                    DynamicGridView.this.updateNeighborViewsForId(DynamicGridView.this.mMobileItemId);
                    DynamicGridView.this.handleCellSwitch();
                }
            }

            public void checkAndHandleLastVisibleCellChange() {
                int currentLastVisibleItem = this.mCurrentFirstVisibleItem + this.mCurrentVisibleItemCount;
                int previousLastVisibleItem = this.mPreviousFirstVisibleItem + this.mPreviousVisibleItemCount;
                if (currentLastVisibleItem != previousLastVisibleItem && DynamicGridView.this.mCellIsMobile && DynamicGridView.this.mMobileItemId != -1) {
                    DynamicGridView.this.updateNeighborViewsForId(DynamicGridView.this.mMobileItemId);
                    DynamicGridView.this.handleCellSwitch();
                }
            }
        };
        init(context);
    }

    public DynamicGridView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mTotalOffsetY = 0;
        this.mTotalOffsetX = 0;
        this.mDownX = -1;
        this.mDownY = -1;
        this.mLastEventY = -1;
        this.mLastEventX = -1;
        this.idList = new ArrayList();
        this.mMobileItemId = -1L;
        this.mCellIsMobile = false;
        this.mActivePointerId = -1;
        this.mSmoothScrollAmountAtEdge = 0;
        this.mIsWaitingForScrollFinish = false;
        this.mScrollState = 0;
        this.mIsEditMode = false;
        this.mWobbleAnimators = new LinkedList();
        this.mWobbleInEditMode = true;
        this.mIsEditModeEnabled = true;
        this.mLocalItemClickListener = new AdapterView.OnItemClickListener() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (!DynamicGridView.this.isEditMode() && DynamicGridView.this.isEnabled() && DynamicGridView.this.mUserItemClickListener != null) {
                    DynamicGridView.this.mUserItemClickListener.onItemClick(parent, view, position, id);
                }
            }
        };
        this.mScrollListener = new AbsListView.OnScrollListener() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.7
            private int mCurrentFirstVisibleItem;
            private int mCurrentScrollState;
            private int mCurrentVisibleItemCount;
            private int mPreviousFirstVisibleItem = -1;
            private int mPreviousVisibleItemCount = -1;

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                this.mCurrentFirstVisibleItem = firstVisibleItem;
                this.mCurrentVisibleItemCount = visibleItemCount;
                this.mPreviousFirstVisibleItem = this.mPreviousFirstVisibleItem == -1 ? this.mCurrentFirstVisibleItem : this.mPreviousFirstVisibleItem;
                this.mPreviousVisibleItemCount = this.mPreviousVisibleItemCount == -1 ? this.mCurrentVisibleItemCount : this.mPreviousVisibleItemCount;
                checkAndHandleFirstVisibleCellChange();
                checkAndHandleLastVisibleCellChange();
                this.mPreviousFirstVisibleItem = this.mCurrentFirstVisibleItem;
                this.mPreviousVisibleItemCount = this.mCurrentVisibleItemCount;
                if (DynamicGridView.this.isPostHoneycomb() && DynamicGridView.this.mWobbleInEditMode) {
                    updateWobbleState(visibleItemCount);
                }
                if (DynamicGridView.this.mUserScrollListener != null) {
                    DynamicGridView.this.mUserScrollListener.onScroll(view, firstVisibleItem, visibleItemCount, totalItemCount);
                }
            }

            @TargetApi(11)
            private void updateWobbleState(int visibleItemCount) {
                for (int i = 0; i < visibleItemCount; i++) {
                    View child = DynamicGridView.this.getChildAt(i);
                    if (child != null) {
                        if (DynamicGridView.this.mMobileItemId != -1 && Boolean.TRUE != child.getTag(R.id.dgv_wobble_tag)) {
                            if (i % 2 == 0) {
                                DynamicGridView.this.animateWobble(child);
                            } else {
                                DynamicGridView.this.animateWobbleInverse(child);
                            }
                            child.setTag(R.id.dgv_wobble_tag, true);
                        } else if (DynamicGridView.this.mMobileItemId == -1 && child.getRotation() != 0.0f) {
                            child.setRotation(0.0f);
                            child.setTag(R.id.dgv_wobble_tag, false);
                        }
                    }
                }
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                this.mCurrentScrollState = scrollState;
                DynamicGridView.this.mScrollState = scrollState;
                isScrollCompleted();
                if (DynamicGridView.this.mUserScrollListener != null) {
                    DynamicGridView.this.mUserScrollListener.onScrollStateChanged(view, scrollState);
                }
            }

            private void isScrollCompleted() {
                if (this.mCurrentVisibleItemCount > 0 && this.mCurrentScrollState == 0) {
                    if (!DynamicGridView.this.mCellIsMobile || !DynamicGridView.this.mIsMobileScrolling) {
                        if (DynamicGridView.this.mIsWaitingForScrollFinish) {
                            DynamicGridView.this.touchEventsEnded();
                            return;
                        }
                        return;
                    }
                    DynamicGridView.this.handleMobileCellScroll();
                }
            }

            public void checkAndHandleFirstVisibleCellChange() {
                if (this.mCurrentFirstVisibleItem != this.mPreviousFirstVisibleItem && DynamicGridView.this.mCellIsMobile && DynamicGridView.this.mMobileItemId != -1) {
                    DynamicGridView.this.updateNeighborViewsForId(DynamicGridView.this.mMobileItemId);
                    DynamicGridView.this.handleCellSwitch();
                }
            }

            public void checkAndHandleLastVisibleCellChange() {
                int currentLastVisibleItem = this.mCurrentFirstVisibleItem + this.mCurrentVisibleItemCount;
                int previousLastVisibleItem = this.mPreviousFirstVisibleItem + this.mPreviousVisibleItemCount;
                if (currentLastVisibleItem != previousLastVisibleItem && DynamicGridView.this.mCellIsMobile && DynamicGridView.this.mMobileItemId != -1) {
                    DynamicGridView.this.updateNeighborViewsForId(DynamicGridView.this.mMobileItemId);
                    DynamicGridView.this.handleCellSwitch();
                }
            }
        };
        init(context);
    }

    @Override // android.widget.AbsListView
    public void setOnScrollListener(AbsListView.OnScrollListener scrollListener) {
        this.mUserScrollListener = scrollListener;
    }

    public void setOnDropListener(OnDropListener dropListener) {
        this.mDropListener = dropListener;
    }

    public void setOnDragListener(OnDragListener dragListener) {
        this.mDragListener = dragListener;
    }

    public void startEditMode() {
        startEditMode(-1);
    }

    public void startEditMode(int position) {
        if (this.mIsEditModeEnabled) {
            requestDisallowInterceptTouchEvent(true);
            if (isPostHoneycomb() && this.mWobbleInEditMode) {
                startWobbleAnimation();
            }
            if (position != -1) {
                startDragAtPosition(position);
            }
            this.mIsEditMode = true;
            if (this.mEditModeChangeListener != null) {
                this.mEditModeChangeListener.onEditModeChanged(true);
            }
        }
    }

    public void stopEditMode() {
        this.mIsEditMode = false;
        requestDisallowInterceptTouchEvent(false);
        if (isPostHoneycomb() && this.mWobbleInEditMode) {
            stopWobble(true);
        }
        if (this.mEditModeChangeListener != null) {
            this.mEditModeChangeListener.onEditModeChanged(false);
        }
    }

    public boolean isEditModeEnabled() {
        return this.mIsEditModeEnabled;
    }

    public void setEditModeEnabled(boolean enabled) {
        this.mIsEditModeEnabled = enabled;
    }

    public void setOnEditModeChangeListener(OnEditModeChangeListener editModeChangeListener) {
        this.mEditModeChangeListener = editModeChangeListener;
    }

    public boolean isEditMode() {
        return this.mIsEditMode;
    }

    public boolean isWobbleInEditMode() {
        return this.mWobbleInEditMode;
    }

    public void setWobbleInEditMode(boolean wobbleInEditMode) {
        this.mWobbleInEditMode = wobbleInEditMode;
    }

    @Override // android.widget.AdapterView
    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        this.mUserItemClickListener = listener;
        super.setOnItemClickListener(this.mLocalItemClickListener);
    }

    public boolean isUndoSupportEnabled() {
        return this.mUndoSupportEnabled;
    }

    public void setUndoSupportEnabled(boolean undoSupportEnabled) {
        if (this.mUndoSupportEnabled != undoSupportEnabled) {
            if (undoSupportEnabled) {
                this.mModificationStack = new Stack<>();
            } else {
                this.mModificationStack = null;
            }
        }
        this.mUndoSupportEnabled = undoSupportEnabled;
    }

    public void undoLastModification() {
        if (this.mUndoSupportEnabled && this.mModificationStack != null && !this.mModificationStack.isEmpty()) {
            DynamicGridModification modification = this.mModificationStack.pop();
            undoModification(modification);
        }
    }

    public void undoAllModifications() {
        if (this.mUndoSupportEnabled && this.mModificationStack != null && !this.mModificationStack.isEmpty()) {
            while (!this.mModificationStack.isEmpty()) {
                DynamicGridModification modification = this.mModificationStack.pop();
                undoModification(modification);
            }
        }
    }

    public boolean hasModificationHistory() {
        return (!this.mUndoSupportEnabled || this.mModificationStack == null || this.mModificationStack.isEmpty()) ? false : true;
    }

    public void clearModificationHistory() {
        this.mModificationStack.clear();
    }

    public void setOnSelectedItemBitmapCreationListener(OnSelectedItemBitmapCreationListener selectedItemBitmapCreationListener) {
        this.mSelectedItemBitmapCreationListener = selectedItemBitmapCreationListener;
    }

    private void undoModification(DynamicGridModification modification) {
        for (Pair<Integer, Integer> transition : modification.getTransitions()) {
            reorderElements(((Integer) transition.second).intValue(), ((Integer) transition.first).intValue());
        }
    }

    @TargetApi(11)
    private void startWobbleAnimation() {
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            if (v != null && Boolean.TRUE != v.getTag(R.id.dgv_wobble_tag)) {
                if (i % 2 == 0) {
                    animateWobble(v);
                } else {
                    animateWobbleInverse(v);
                }
                v.setTag(R.id.dgv_wobble_tag, true);
            }
        }
    }

    @TargetApi(11)
    private void stopWobble(boolean resetRotation) {
        for (Animator wobbleAnimator : this.mWobbleAnimators) {
            wobbleAnimator.cancel();
        }
        this.mWobbleAnimators.clear();
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            if (v != null) {
                if (resetRotation) {
                    v.setRotation(0.0f);
                }
                v.setTag(R.id.dgv_wobble_tag, false);
            }
        }
    }

    @TargetApi(11)
    private void restartWobble() {
        stopWobble(false);
        startWobbleAnimation();
    }

    public void init(Context context) {
        super.setOnScrollListener(this.mScrollListener);
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        this.mSmoothScrollAmountAtEdge = (int) ((8.0f * metrics.density) + 0.5f);
        this.mOverlapIfSwitchStraightLine = getResources().getDimensionPixelSize(R.dimen.dgv_overlap_if_switch_straight_line);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @TargetApi(11)
    public void animateWobble(View v) {
        ObjectAnimator animator = createBaseWobble(v);
        animator.setFloatValues(-2.0f, 2.0f);
        animator.start();
        this.mWobbleAnimators.add(animator);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @TargetApi(11)
    public void animateWobbleInverse(View v) {
        ObjectAnimator animator = createBaseWobble(v);
        animator.setFloatValues(2.0f, -2.0f);
        animator.start();
        this.mWobbleAnimators.add(animator);
    }

    @TargetApi(11)
    private ObjectAnimator createBaseWobble(final View v) {
        if (!isPreLollipop()) {
            v.setLayerType(1, null);
        }
        ObjectAnimator animator = new ObjectAnimator();
        animator.setDuration(180L);
        animator.setRepeatMode(2);
        animator.setRepeatCount(-1);
        animator.setPropertyName("rotation");
        animator.setTarget(v);
        animator.addListener(new AnimatorListenerAdapter() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                v.setLayerType(0, null);
            }
        });
        return animator;
    }

    private void reorderElements(int originalPosition, int targetPosition) {
        if (this.mDragListener != null) {
            this.mDragListener.onDragPositionsChanged(originalPosition, targetPosition);
        }
        getAdapterInterface().reorderItems(originalPosition, targetPosition);
    }

    private int getColumnCount() {
        return getAdapterInterface().getColumnCount();
    }

    private DynamicGridAdapterInterface getAdapterInterface() {
        return (DynamicGridAdapterInterface) getAdapter();
    }

    private BitmapDrawable getAndAddHoverView(View v) {
        int w = v.getWidth();
        int h = v.getHeight();
        int top = v.getTop();
        int left = v.getLeft();
        Bitmap b = getBitmapFromView(v);
        BitmapDrawable drawable = new BitmapDrawable(getResources(), b);
        this.mHoverCellOriginalBounds = new Rect(left, top, left + w, top + h);
        this.mHoverCellCurrentBounds = new Rect(this.mHoverCellOriginalBounds);
        drawable.setBounds(this.mHoverCellCurrentBounds);
        return drawable;
    }

    private Bitmap getBitmapFromView(View v) {
        Bitmap bitmap = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        v.draw(canvas);
        return bitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNeighborViewsForId(long itemId) {
        this.idList.clear();
        int draggedPos = getPositionForID(itemId);
        for (int pos = getFirstVisiblePosition(); pos <= getLastVisiblePosition(); pos++) {
            if (draggedPos != pos && getAdapterInterface().canReorder(pos)) {
                this.idList.add(Long.valueOf(getId(pos)));
            }
        }
    }

    public int getPositionForID(long itemId) {
        View v = getViewForId(itemId);
        if (v == null) {
            return -1;
        }
        return getPositionForView(v);
    }

    public View getViewForId(long itemId) {
        int firstVisiblePosition = getFirstVisiblePosition();
        ListAdapter adapter = getAdapter();
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            int position = firstVisiblePosition + i;
            long id = adapter.getItemId(position);
            if (id == itemId) {
                return v;
            }
        }
        return null;
    }

    @Override // android.widget.AbsListView, android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction() & 255) {
            case 0:
                this.mDownX = (int) event.getX();
                this.mDownY = (int) event.getY();
                this.mActivePointerId = event.getPointerId(0);
                if (this.mIsEditMode && isEnabled()) {
                    layoutChildren();
                    int position = pointToPosition(this.mDownX, this.mDownY);
                    startDragAtPosition(position);
                } else if (!isEnabled()) {
                    return false;
                }
                break;
            case 1:
                touchEventsEnded();
                if (this.mUndoSupportEnabled && this.mCurrentModification != null && !this.mCurrentModification.getTransitions().isEmpty()) {
                    this.mModificationStack.push(this.mCurrentModification);
                    this.mCurrentModification = new DynamicGridModification();
                }
                if (this.mHoverCell != null && this.mDropListener != null) {
                    this.mDropListener.onActionDrop();
                }
                break;
            case 2:
                if (this.mActivePointerId != -1) {
                    int pointerIndex = event.findPointerIndex(this.mActivePointerId);
                    this.mLastEventY = (int) event.getY(pointerIndex);
                    this.mLastEventX = (int) event.getX(pointerIndex);
                    int deltaY = this.mLastEventY - this.mDownY;
                    int deltaX = this.mLastEventX - this.mDownX;
                    if (this.mCellIsMobile) {
                        this.mHoverCellCurrentBounds.offsetTo(this.mHoverCellOriginalBounds.left + deltaX + this.mTotalOffsetX, this.mHoverCellOriginalBounds.top + deltaY + this.mTotalOffsetY);
                        this.mHoverCell.setBounds(this.mHoverCellCurrentBounds);
                        invalidate();
                        handleCellSwitch();
                        this.mIsMobileScrolling = false;
                        handleMobileCellScroll();
                        return false;
                    }
                }
                break;
            case 3:
                touchEventsCancelled();
                if (this.mHoverCell != null && this.mDropListener != null) {
                    this.mDropListener.onActionDrop();
                }
                break;
            case 6:
                int pointerId = event.getPointerId((event.getAction() & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8);
                if (pointerId == this.mActivePointerId) {
                    touchEventsEnded();
                }
                break;
        }
        return super.onTouchEvent(event);
    }

    private void startDragAtPosition(int position) {
        this.mTotalOffsetY = 0;
        this.mTotalOffsetX = 0;
        int itemNum = position - getFirstVisiblePosition();
        View selectedView = getChildAt(itemNum);
        if (selectedView != null) {
            this.mMobileItemId = getAdapter().getItemId(position);
            if (this.mSelectedItemBitmapCreationListener != null) {
                this.mSelectedItemBitmapCreationListener.onPreSelectedItemBitmapCreation(selectedView, position, this.mMobileItemId);
            }
            this.mHoverCell = getAndAddHoverView(selectedView);
            if (this.mSelectedItemBitmapCreationListener != null) {
                this.mSelectedItemBitmapCreationListener.onPostSelectedItemBitmapCreation(selectedView, position, this.mMobileItemId);
            }
            if (isPostHoneycomb()) {
                selectedView.setVisibility(4);
            }
            this.mCellIsMobile = true;
            updateNeighborViewsForId(this.mMobileItemId);
            if (this.mDragListener != null) {
                this.mDragListener.onDragStarted(position);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMobileCellScroll() {
        this.mIsMobileScrolling = handleMobileCellScroll(this.mHoverCellCurrentBounds);
    }

    public boolean handleMobileCellScroll(Rect r) {
        int offset = computeVerticalScrollOffset();
        int height = getHeight();
        int extent = computeVerticalScrollExtent();
        int range = computeVerticalScrollRange();
        int hoverViewTop = r.top;
        int hoverHeight = r.height();
        if (hoverViewTop <= 0 && offset > 0) {
            smoothScrollBy(-this.mSmoothScrollAmountAtEdge, 0);
            return true;
        }
        if (hoverViewTop + hoverHeight < height || offset + extent >= range) {
            return false;
        }
        smoothScrollBy(this.mSmoothScrollAmountAtEdge, 0);
        return true;
    }

    @Override // android.widget.AdapterView
    public void setAdapter(ListAdapter adapter) {
        super.setAdapter(adapter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void touchEventsEnded() {
        View mobileView = getViewForId(this.mMobileItemId);
        if (mobileView != null && (this.mCellIsMobile || this.mIsWaitingForScrollFinish)) {
            this.mCellIsMobile = false;
            this.mIsWaitingForScrollFinish = false;
            this.mIsMobileScrolling = false;
            this.mActivePointerId = -1;
            if (this.mScrollState != 0) {
                this.mIsWaitingForScrollFinish = true;
                return;
            }
            this.mHoverCellCurrentBounds.offsetTo(mobileView.getLeft(), mobileView.getTop());
            if (Build.VERSION.SDK_INT > 11) {
                animateBounds(mobileView);
                return;
            }
            this.mHoverCell.setBounds(this.mHoverCellCurrentBounds);
            invalidate();
            reset(mobileView);
            return;
        }
        touchEventsCancelled();
    }

    @TargetApi(11)
    private void animateBounds(final View mobileView) {
        TypeEvaluator<Rect> sBoundEvaluator = new TypeEvaluator<Rect>() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.3
            @Override // android.animation.TypeEvaluator
            public Rect evaluate(float fraction, Rect startValue, Rect endValue) {
                return new Rect(interpolate(startValue.left, endValue.left, fraction), interpolate(startValue.top, endValue.top, fraction), interpolate(startValue.right, endValue.right, fraction), interpolate(startValue.bottom, endValue.bottom, fraction));
            }

            public int interpolate(int start, int end, float fraction) {
                return (int) (start + ((end - start) * fraction));
            }
        };
        ObjectAnimator hoverViewAnimator = ObjectAnimator.ofObject(this.mHoverCell, "bounds", sBoundEvaluator, this.mHoverCellCurrentBounds);
        hoverViewAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                DynamicGridView.this.invalidate();
            }
        });
        hoverViewAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.5
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                DynamicGridView.this.mHoverAnimation = true;
                DynamicGridView.this.updateEnableState();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                DynamicGridView.this.mHoverAnimation = false;
                DynamicGridView.this.updateEnableState();
                DynamicGridView.this.reset(mobileView);
            }
        });
        hoverViewAnimator.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reset(View mobileView) {
        this.idList.clear();
        this.mMobileItemId = -1L;
        mobileView.setVisibility(0);
        this.mHoverCell = null;
        if (isPostHoneycomb() && this.mWobbleInEditMode) {
            if (this.mIsEditMode) {
                restartWobble();
            } else {
                stopWobble(true);
            }
        }
        for (int i = 0; i < getLastVisiblePosition() - getFirstVisiblePosition(); i++) {
            View child = getChildAt(i);
            if (child != null) {
                child.setVisibility(0);
            }
        }
        invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateEnableState() {
        setEnabled((this.mHoverAnimation || this.mReorderAnimation) ? false : true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPostHoneycomb() {
        return Build.VERSION.SDK_INT >= 11;
    }

    public static boolean isPreLollipop() {
        return Build.VERSION.SDK_INT < 21;
    }

    private void touchEventsCancelled() {
        View mobileView = getViewForId(this.mMobileItemId);
        if (this.mCellIsMobile) {
            reset(mobileView);
        }
        this.mCellIsMobile = false;
        this.mIsMobileScrolling = false;
        this.mActivePointerId = -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCellSwitch() {
        SwitchCellAnimator switchCellAnimator;
        int deltaY = this.mLastEventY - this.mDownY;
        int deltaX = this.mLastEventX - this.mDownX;
        int deltaYTotal = this.mHoverCellOriginalBounds.centerY() + this.mTotalOffsetY + deltaY;
        int deltaXTotal = this.mHoverCellOriginalBounds.centerX() + this.mTotalOffsetX + deltaX;
        this.mMobileView = getViewForId(this.mMobileItemId);
        View targetView = null;
        float vX = 0.0f;
        float vY = 0.0f;
        Point mobileColumnRowPair = getColumnAndRowForView(this.mMobileView);
        for (Long id : this.idList) {
            View view = getViewForId(id.longValue());
            if (view != null) {
                Point targetColumnRowPair = getColumnAndRowForView(view);
                if ((aboveRight(targetColumnRowPair, mobileColumnRowPair) && deltaYTotal < view.getBottom() && deltaXTotal > view.getLeft()) || ((aboveLeft(targetColumnRowPair, mobileColumnRowPair) && deltaYTotal < view.getBottom() && deltaXTotal < view.getRight()) || ((belowRight(targetColumnRowPair, mobileColumnRowPair) && deltaYTotal > view.getTop() && deltaXTotal > view.getLeft()) || ((belowLeft(targetColumnRowPair, mobileColumnRowPair) && deltaYTotal > view.getTop() && deltaXTotal < view.getRight()) || ((above(targetColumnRowPair, mobileColumnRowPair) && deltaYTotal < view.getBottom() - this.mOverlapIfSwitchStraightLine) || ((below(targetColumnRowPair, mobileColumnRowPair) && deltaYTotal > view.getTop() + this.mOverlapIfSwitchStraightLine) || ((right(targetColumnRowPair, mobileColumnRowPair) && deltaXTotal > view.getLeft() + this.mOverlapIfSwitchStraightLine) || (left(targetColumnRowPair, mobileColumnRowPair) && deltaXTotal < view.getRight() - this.mOverlapIfSwitchStraightLine)))))))) {
                    float xDiff = Math.abs(DynamicGridUtils.getViewX(view) - DynamicGridUtils.getViewX(this.mMobileView));
                    float yDiff = Math.abs(DynamicGridUtils.getViewY(view) - DynamicGridUtils.getViewY(this.mMobileView));
                    if (xDiff >= vX && yDiff >= vY) {
                        vX = xDiff;
                        vY = yDiff;
                        targetView = view;
                    }
                }
            }
        }
        if (targetView != null) {
            int originalPosition = getPositionForView(this.mMobileView);
            int targetPosition = getPositionForView(targetView);
            DynamicGridAdapterInterface adapter = getAdapterInterface();
            if (targetPosition == -1 || !adapter.canReorder(originalPosition) || !adapter.canReorder(targetPosition)) {
                updateNeighborViewsForId(this.mMobileItemId);
                return;
            }
            reorderElements(originalPosition, targetPosition);
            if (this.mUndoSupportEnabled) {
                this.mCurrentModification.addTransition(originalPosition, targetPosition);
            }
            this.mDownY = this.mLastEventY;
            this.mDownX = this.mLastEventX;
            if (isPostHoneycomb() && isPreLollipop()) {
                switchCellAnimator = new KitKatSwitchCellAnimator(deltaX, deltaY);
            } else if (isPreLollipop()) {
                switchCellAnimator = new PreHoneycombCellAnimator(deltaX, deltaY);
            } else {
                switchCellAnimator = new LSwitchCellAnimator(deltaX, deltaY);
            }
            updateNeighborViewsForId(this.mMobileItemId);
            switchCellAnimator.animateSwitchCell(originalPosition, targetPosition);
        }
    }

    private class PreHoneycombCellAnimator implements SwitchCellAnimator {
        private int mDeltaX;
        private int mDeltaY;

        public PreHoneycombCellAnimator(int deltaX, int deltaY) {
            this.mDeltaX = deltaX;
            this.mDeltaY = deltaY;
        }

        @Override // com.vandenheste.klikr.widget.mygridview.DynamicGridView.SwitchCellAnimator
        public void animateSwitchCell(int originalPosition, int targetPosition) {
            DynamicGridView.this.mTotalOffsetY += this.mDeltaY;
            DynamicGridView.this.mTotalOffsetX += this.mDeltaX;
        }
    }

    private class KitKatSwitchCellAnimator implements SwitchCellAnimator {
        static final /* synthetic */ boolean $assertionsDisabled;
        private int mDeltaX;
        private int mDeltaY;

        static {
            $assertionsDisabled = !DynamicGridView.class.desiredAssertionStatus();
        }

        public KitKatSwitchCellAnimator(int deltaX, int deltaY) {
            this.mDeltaX = deltaX;
            this.mDeltaY = deltaY;
        }

        @Override // com.vandenheste.klikr.widget.mygridview.DynamicGridView.SwitchCellAnimator
        public void animateSwitchCell(int originalPosition, int targetPosition) {
            if (!$assertionsDisabled && DynamicGridView.this.mMobileView == null) {
                throw new AssertionError();
            }
            DynamicGridView.this.getViewTreeObserver().addOnPreDrawListener(new AnimateSwitchViewOnPreDrawListener(DynamicGridView.this.mMobileView, originalPosition, targetPosition));
            DynamicGridView.this.mMobileView = DynamicGridView.this.getViewForId(DynamicGridView.this.mMobileItemId);
        }

        private class AnimateSwitchViewOnPreDrawListener implements ViewTreeObserver.OnPreDrawListener {
            private final int mOriginalPosition;
            private final View mPreviousMobileView;
            private final int mTargetPosition;

            AnimateSwitchViewOnPreDrawListener(View previousMobileView, int originalPosition, int targetPosition) {
                this.mPreviousMobileView = previousMobileView;
                this.mOriginalPosition = originalPosition;
                this.mTargetPosition = targetPosition;
            }

            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                DynamicGridView.this.getViewTreeObserver().removeOnPreDrawListener(this);
                DynamicGridView.this.mTotalOffsetY += KitKatSwitchCellAnimator.this.mDeltaY;
                DynamicGridView.this.mTotalOffsetX += KitKatSwitchCellAnimator.this.mDeltaX;
                DynamicGridView.this.animateReorder(this.mOriginalPosition, this.mTargetPosition);
                this.mPreviousMobileView.setVisibility(0);
                if (DynamicGridView.this.mMobileView != null) {
                    DynamicGridView.this.mMobileView.setVisibility(4);
                    return true;
                }
                return true;
            }
        }
    }

    private class LSwitchCellAnimator implements SwitchCellAnimator {
        private int mDeltaX;
        private int mDeltaY;

        public LSwitchCellAnimator(int deltaX, int deltaY) {
            this.mDeltaX = deltaX;
            this.mDeltaY = deltaY;
        }

        @Override // com.vandenheste.klikr.widget.mygridview.DynamicGridView.SwitchCellAnimator
        public void animateSwitchCell(int originalPosition, int targetPosition) {
            DynamicGridView.this.getViewTreeObserver().addOnPreDrawListener(new AnimateSwitchViewOnPreDrawListener(originalPosition, targetPosition));
        }

        private class AnimateSwitchViewOnPreDrawListener implements ViewTreeObserver.OnPreDrawListener {
            static final /* synthetic */ boolean $assertionsDisabled;
            private final int mOriginalPosition;
            private final int mTargetPosition;

            static {
                $assertionsDisabled = !DynamicGridView.class.desiredAssertionStatus();
            }

            AnimateSwitchViewOnPreDrawListener(int originalPosition, int targetPosition) {
                this.mOriginalPosition = originalPosition;
                this.mTargetPosition = targetPosition;
            }

            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                DynamicGridView.this.getViewTreeObserver().removeOnPreDrawListener(this);
                DynamicGridView.this.mTotalOffsetY += LSwitchCellAnimator.this.mDeltaY;
                DynamicGridView.this.mTotalOffsetX += LSwitchCellAnimator.this.mDeltaX;
                DynamicGridView.this.animateReorder(this.mOriginalPosition, this.mTargetPosition);
                if (!$assertionsDisabled && DynamicGridView.this.mMobileView == null) {
                    throw new AssertionError();
                }
                DynamicGridView.this.mMobileView.setVisibility(0);
                DynamicGridView.this.mMobileView = DynamicGridView.this.getViewForId(DynamicGridView.this.mMobileItemId);
                if (!$assertionsDisabled && DynamicGridView.this.mMobileView == null) {
                    throw new AssertionError();
                }
                DynamicGridView.this.mMobileView.setVisibility(4);
                return true;
            }
        }
    }

    private boolean belowLeft(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y > mobileColumnRowPair.y && targetColumnRowPair.x < mobileColumnRowPair.x;
    }

    private boolean belowRight(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y > mobileColumnRowPair.y && targetColumnRowPair.x > mobileColumnRowPair.x;
    }

    private boolean aboveLeft(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y < mobileColumnRowPair.y && targetColumnRowPair.x < mobileColumnRowPair.x;
    }

    private boolean aboveRight(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y < mobileColumnRowPair.y && targetColumnRowPair.x > mobileColumnRowPair.x;
    }

    private boolean above(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y < mobileColumnRowPair.y && targetColumnRowPair.x == mobileColumnRowPair.x;
    }

    private boolean below(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y > mobileColumnRowPair.y && targetColumnRowPair.x == mobileColumnRowPair.x;
    }

    private boolean right(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y == mobileColumnRowPair.y && targetColumnRowPair.x > mobileColumnRowPair.x;
    }

    private boolean left(Point targetColumnRowPair, Point mobileColumnRowPair) {
        return targetColumnRowPair.y == mobileColumnRowPair.y && targetColumnRowPair.x < mobileColumnRowPair.x;
    }

    private Point getColumnAndRowForView(View view) {
        int pos = getPositionForView(view);
        int columns = getColumnCount();
        int column = pos % columns;
        int row = pos / columns;
        return new Point(column, row);
    }

    private long getId(int position) {
        return getAdapter().getItemId(position);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @TargetApi(11)
    public void animateReorder(int oldPosition, int newPosition) {
        boolean isForward = newPosition > oldPosition;
        List<Animator> resultList = new LinkedList<>();
        if (isForward) {
            for (int pos = Math.min(oldPosition, newPosition); pos < Math.max(oldPosition, newPosition); pos++) {
                View view = getViewForId(getId(pos));
                if ((pos + 1) % getColumnCount() == 0) {
                    resultList.add(createTranslationAnimations(view, (-view.getWidth()) * (getColumnCount() - 1), 0.0f, view.getHeight(), 0.0f));
                } else {
                    resultList.add(createTranslationAnimations(view, view.getWidth(), 0.0f, 0.0f, 0.0f));
                }
            }
        } else {
            for (int pos2 = Math.max(oldPosition, newPosition); pos2 > Math.min(oldPosition, newPosition); pos2--) {
                View view2 = getViewForId(getId(pos2));
                if ((getColumnCount() + pos2) % getColumnCount() == 0) {
                    resultList.add(createTranslationAnimations(view2, view2.getWidth() * (getColumnCount() - 1), 0.0f, -view2.getHeight(), 0.0f));
                } else {
                    resultList.add(createTranslationAnimations(view2, -view2.getWidth(), 0.0f, 0.0f, 0.0f));
                }
            }
        }
        AnimatorSet resultSet = new AnimatorSet();
        resultSet.playTogether(resultList);
        resultSet.setDuration(300L);
        resultSet.setInterpolator(new AccelerateDecelerateInterpolator());
        resultSet.addListener(new AnimatorListenerAdapter() { // from class: com.vandenheste.klikr.widget.mygridview.DynamicGridView.6
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                DynamicGridView.this.mReorderAnimation = true;
                DynamicGridView.this.updateEnableState();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                DynamicGridView.this.mReorderAnimation = false;
                DynamicGridView.this.updateEnableState();
            }
        });
        resultSet.start();
    }

    @TargetApi(11)
    private AnimatorSet createTranslationAnimations(View view, float startX, float endX, float startY, float endY) {
        ObjectAnimator animX = ObjectAnimator.ofFloat(view, "translationX", startX, endX);
        ObjectAnimator animY = ObjectAnimator.ofFloat(view, "translationY", startY, endY);
        AnimatorSet animSetXY = new AnimatorSet();
        animSetXY.playTogether(animX, animY);
        return animSetXY;
    }

    @Override // android.widget.AbsListView, android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (this.mHoverCell != null) {
            this.mHoverCell.draw(canvas);
        }
    }

    private static class DynamicGridModification {
        private List<Pair<Integer, Integer>> transitions = new Stack();

        DynamicGridModification() {
        }

        public boolean hasTransitions() {
            return !this.transitions.isEmpty();
        }

        public void addTransition(int oldPosition, int newPosition) {
            this.transitions.add(new Pair<>(Integer.valueOf(oldPosition), Integer.valueOf(newPosition)));
        }

        public List<Pair<Integer, Integer>> getTransitions() {
            Collections.reverse(this.transitions);
            return this.transitions;
        }
    }
}
