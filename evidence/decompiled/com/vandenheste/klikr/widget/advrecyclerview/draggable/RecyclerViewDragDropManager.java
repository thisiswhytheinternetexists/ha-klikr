package com.vandenheste.klikr.widget.advrecyclerview.draggable;

import android.graphics.Rect;
import android.graphics.drawable.NinePatchDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import android.support.v7.widget.RecyclerView;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import com.vandenheste.klikr.widget.advrecyclerview.event.RecyclerViewOnScrollEventDistributor;
import com.vandenheste.klikr.widget.advrecyclerview.utils.CustomRecyclerViewUtils;
import com.vandenheste.klikr.widget.advrecyclerview.utils.WrapperAdapterUtils;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes.dex */
public class RecyclerViewDragDropManager implements DraggableItemConstants {
    private static final boolean LOCAL_LOGD = false;
    private static final boolean LOCAL_LOGV = false;
    private static final float SCROLL_AMOUNT_COEFF = 25.0f;
    private static final int SCROLL_DIR_DOWN = 2;
    private static final int SCROLL_DIR_LEFT = 4;
    private static final int SCROLL_DIR_NONE = 0;
    private static final int SCROLL_DIR_RIGHT = 8;
    private static final int SCROLL_DIR_UP = 1;
    private static final float SCROLL_THRESHOLD = 0.3f;
    private static final float SCROLL_TOUCH_SLOP_MULTIPLY = 1.5f;
    private static final String TAG = "ARVDragDropManager";
    private int mActualScrollByXAmount;
    private int mActualScrollByYAmount;
    private DraggableItemWrapperAdapter mAdapter;
    private boolean mCanDragH;
    private boolean mCanDragV;
    private float mDisplayDensity;
    private int mDragMaxTouchX;
    private int mDragMaxTouchY;
    private int mDragMinTouchX;
    private int mDragMinTouchY;
    private int mDragStartTouchX;
    private int mDragStartTouchY;
    private ItemDraggableRange mDraggableRange;
    private DraggingItemDecorator mDraggingItemDecorator;
    private DraggingItemInfo mDraggingItemInfo;
    private RecyclerView.ViewHolder mDraggingItemViewHolder;
    private BaseEdgeEffectDecorator mEdgeEffectDecorator;
    private InternalHandler mHandler;
    private boolean mInScrollByMethod;
    private int mInitialTouchX;
    private int mInitialTouchY;
    private boolean mInitiateOnLongPress;
    private OnItemDragEventListener mItemDragEventListener;
    private int mLastTouchX;
    private int mLastTouchY;
    private int mOrigOverScrollMode;
    private RecyclerView mRecyclerView;
    private boolean mScrollEventRegisteredToDistributor;
    private int mScrollTouchSlop;
    private NinePatchDrawable mShadowDrawable;
    private SwapTargetItemOperator mSwapTargetItemOperator;
    private int mTouchSlop;
    public static final Interpolator DEFAULT_SWAP_TARGET_TRANSITION_INTERPOLATOR = new BasicSwapTargetTranslationInterpolator();
    public static final Interpolator DEFAULT_ITEM_SETTLE_BACK_INTO_PLACE_ANIMATION_INTERPOLATOR = new DecelerateInterpolator();
    private Interpolator mSwapTargetTranslationInterpolator = DEFAULT_SWAP_TARGET_TRANSITION_INTERPOLATOR;
    private long mInitialTouchItemId = -1;
    private boolean mInitiateOnMove = true;
    private Rect mTmpRect1 = new Rect();
    private int mItemSettleBackIntoPlaceAnimationDuration = 200;
    private Interpolator mItemSettleBackIntoPlaceAnimationInterpolator = DEFAULT_ITEM_SETTLE_BACK_INTO_PLACE_ANIMATION_INTERPOLATOR;
    private int mScrollDirMask = 0;
    private float mDragEdgeScrollSpeed = 1.0f;

    @Deprecated
    private long mDraggingItemId = -1;
    private Runnable mCheckItemSwappingRunnable = new Runnable() { // from class: com.vandenheste.klikr.widget.advrecyclerview.draggable.RecyclerViewDragDropManager.3
        @Override // java.lang.Runnable
        public void run() {
            if (RecyclerViewDragDropManager.this.mDraggingItemViewHolder != null) {
                RecyclerViewDragDropManager.this.checkItemSwapping(RecyclerViewDragDropManager.this.mRecyclerView);
            }
        }
    };
    private RecyclerView.OnItemTouchListener mInternalUseOnItemTouchListener = new RecyclerView.OnItemTouchListener() { // from class: com.vandenheste.klikr.widget.advrecyclerview.draggable.RecyclerViewDragDropManager.1
        @Override // android.support.v7.widget.RecyclerView.OnItemTouchListener
        public boolean onInterceptTouchEvent(RecyclerView rv, MotionEvent e) {
            return RecyclerViewDragDropManager.this.onInterceptTouchEvent(rv, e);
        }

        @Override // android.support.v7.widget.RecyclerView.OnItemTouchListener
        public void onTouchEvent(RecyclerView rv, MotionEvent e) {
            RecyclerViewDragDropManager.this.onTouchEvent(rv, e);
        }

        @Override // android.support.v7.widget.RecyclerView.OnItemTouchListener
        public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
            RecyclerViewDragDropManager.this.onRequestDisallowInterceptTouchEvent(disallowIntercept);
        }
    };
    private RecyclerView.OnScrollListener mInternalUseOnScrollListener = new RecyclerView.OnScrollListener() { // from class: com.vandenheste.klikr.widget.advrecyclerview.draggable.RecyclerViewDragDropManager.2
        @Override // android.support.v7.widget.RecyclerView.OnScrollListener
        public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            RecyclerViewDragDropManager.this.onScrollStateChanged(recyclerView, newState);
        }

        @Override // android.support.v7.widget.RecyclerView.OnScrollListener
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            RecyclerViewDragDropManager.this.onScrolled(recyclerView, dx, dy);
        }
    };
    private ScrollOnDraggingProcessRunnable mScrollOnDraggingProcess = new ScrollOnDraggingProcessRunnable(this);
    private int mLongPressTimeout = ViewConfiguration.getLongPressTimeout();

    public interface OnItemDragEventListener {
        void onItemDragFinished(int i, int i2, boolean z);

        void onItemDragPositionChanged(int i, int i2);

        void onItemDragStarted(int i);
    }

    public RecyclerView.Adapter createWrappedAdapter(@NonNull RecyclerView.Adapter adapter) {
        if (this.mAdapter != null) {
            throw new IllegalStateException("already have a wrapped adapter");
        }
        this.mAdapter = new DraggableItemWrapperAdapter(this, adapter);
        return this.mAdapter;
    }

    public boolean isReleased() {
        return this.mInternalUseOnItemTouchListener == null;
    }

    public void attachRecyclerView(@NonNull RecyclerView rv) {
        attachRecyclerView(rv, null);
    }

    @Deprecated
    public void attachRecyclerView(@NonNull RecyclerView rv, @Nullable RecyclerViewOnScrollEventDistributor scrollEventDistributor) {
        RecyclerView rv2;
        if (rv == null) {
            throw new IllegalArgumentException("RecyclerView cannot be null");
        }
        if (isReleased()) {
            throw new IllegalStateException("Accessing released object");
        }
        if (this.mRecyclerView != null) {
            throw new IllegalStateException("RecyclerView instance has already been set");
        }
        if (this.mAdapter == null || getDraggableItemWrapperAdapter(rv) != this.mAdapter) {
            throw new IllegalStateException("adapter is not set properly");
        }
        if (scrollEventDistributor != null && (rv2 = scrollEventDistributor.getRecyclerView()) != null && rv2 != rv) {
            throw new IllegalArgumentException("The scroll event distributor attached to different RecyclerView instance");
        }
        this.mRecyclerView = rv;
        if (scrollEventDistributor != null) {
            scrollEventDistributor.add(this.mInternalUseOnScrollListener);
            this.mScrollEventRegisteredToDistributor = true;
        } else {
            this.mRecyclerView.addOnScrollListener(this.mInternalUseOnScrollListener);
            this.mScrollEventRegisteredToDistributor = false;
        }
        this.mRecyclerView.addOnItemTouchListener(this.mInternalUseOnItemTouchListener);
        this.mDisplayDensity = this.mRecyclerView.getResources().getDisplayMetrics().density;
        this.mTouchSlop = ViewConfiguration.get(this.mRecyclerView.getContext()).getScaledTouchSlop();
        this.mScrollTouchSlop = (int) ((this.mTouchSlop * SCROLL_TOUCH_SLOP_MULTIPLY) + 0.5f);
        this.mHandler = new InternalHandler(this);
        if (supportsEdgeEffect()) {
            switch (CustomRecyclerViewUtils.getOrientation(this.mRecyclerView)) {
                case 0:
                    this.mEdgeEffectDecorator = new LeftRightEdgeEffectDecorator(this.mRecyclerView);
                    break;
                case 1:
                    this.mEdgeEffectDecorator = new TopBottomEdgeEffectDecorator(this.mRecyclerView);
                    break;
            }
            if (this.mEdgeEffectDecorator != null) {
                this.mEdgeEffectDecorator.start();
            }
        }
    }

    public void release() {
        cancelDrag(true);
        if (this.mHandler != null) {
            this.mHandler.release();
            this.mHandler = null;
        }
        if (this.mEdgeEffectDecorator != null) {
            this.mEdgeEffectDecorator.finish();
            this.mEdgeEffectDecorator = null;
        }
        if (this.mRecyclerView != null && this.mInternalUseOnItemTouchListener != null) {
            this.mRecyclerView.removeOnItemTouchListener(this.mInternalUseOnItemTouchListener);
        }
        this.mInternalUseOnItemTouchListener = null;
        if (this.mRecyclerView != null && this.mInternalUseOnScrollListener != null && this.mScrollEventRegisteredToDistributor) {
            this.mRecyclerView.removeOnScrollListener(this.mInternalUseOnScrollListener);
        }
        this.mInternalUseOnScrollListener = null;
        if (this.mScrollOnDraggingProcess != null) {
            this.mScrollOnDraggingProcess.release();
            this.mScrollOnDraggingProcess = null;
        }
        this.mAdapter = null;
        this.mRecyclerView = null;
        this.mSwapTargetTranslationInterpolator = null;
        this.mScrollEventRegisteredToDistributor = false;
    }

    public boolean isDragging() {
        return (this.mDraggingItemInfo == null || this.mHandler.isCancelDragRequested()) ? false : true;
    }

    public void setDraggingItemShadowDrawable(@Nullable NinePatchDrawable drawable) {
        this.mShadowDrawable = drawable;
    }

    public void setSwapTargetTranslationInterpolator(@Nullable Interpolator interpolator) {
        this.mSwapTargetTranslationInterpolator = interpolator;
    }

    public boolean isInitiateOnLongPressEnabled() {
        return this.mInitiateOnLongPress;
    }

    public void setInitiateOnLongPress(boolean initiateOnLongPress) {
        this.mInitiateOnLongPress = initiateOnLongPress;
    }

    public boolean isInitiateOnMoveEnabled() {
        return this.mInitiateOnMove;
    }

    public void setInitiateOnMove(boolean initiateOnMove) {
        this.mInitiateOnMove = initiateOnMove;
    }

    public void setLongPressTimeout(int longPressTimeout) {
        this.mLongPressTimeout = longPressTimeout;
    }

    public Interpolator setSwapTargetTranslationInterpolator() {
        return this.mSwapTargetTranslationInterpolator;
    }

    @Nullable
    public OnItemDragEventListener getOnItemDragEventListener() {
        return this.mItemDragEventListener;
    }

    public void setOnItemDragEventListener(@Nullable OnItemDragEventListener listener) {
        this.mItemDragEventListener = listener;
    }

    public void setDragEdgeScrollSpeed(float speed) {
        this.mDragEdgeScrollSpeed = Math.min(Math.max(speed, 0.0f), 2.0f);
    }

    public float getDragEdgeScrollSpeed() {
        return this.mDragEdgeScrollSpeed;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:4:0x0008 A[ORIG_RETURN, RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    boolean onInterceptTouchEvent(RecyclerView rv, MotionEvent e) {
        int action = MotionEventCompat.getActionMasked(e);
        switch (action) {
            case 0:
                if (!isDragging()) {
                    handleActionDown(rv, e);
                }
            case 1:
            case 3:
                handleActionUpOrCancel(action, true);
            case 2:
                if (!isDragging()) {
                    return handleActionMoveWhileNotDragging(rv, e);
                }
                handleActionMoveWhileDragging(rv, e);
                return true;
        }
    }

    void onTouchEvent(RecyclerView rv, MotionEvent e) {
        int action = MotionEventCompat.getActionMasked(e);
        if (isDragging()) {
            switch (action) {
                case 1:
                case 3:
                    handleActionUpOrCancel(action, true);
                    break;
                case 2:
                    handleActionMoveWhileDragging(rv, e);
                    break;
            }
        }
    }

    void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        if (disallowIntercept) {
            cancelDrag(true);
        }
    }

    void onScrolled(RecyclerView recyclerView, int dx, int dy) {
        if (this.mInScrollByMethod) {
            this.mActualScrollByXAmount = dx;
            this.mActualScrollByYAmount = dy;
        }
    }

    void onScrollStateChanged(RecyclerView recyclerView, int newState) {
        if (newState == 1) {
            cancelDrag(true);
        }
    }

    private boolean handleActionDown(RecyclerView rv, MotionEvent e) {
        boolean z = false;
        RecyclerView.ViewHolder holder = CustomRecyclerViewUtils.findChildViewHolderUnderWithoutTranslation(rv, e.getX(), e.getY());
        if (!checkTouchedItemState(rv, holder)) {
            return false;
        }
        int orientation = CustomRecyclerViewUtils.getOrientation(this.mRecyclerView);
        int spanCount = CustomRecyclerViewUtils.getSpanCount(this.mRecyclerView);
        int x = (int) (e.getX() + 0.5f);
        this.mLastTouchX = x;
        this.mInitialTouchX = x;
        int y = (int) (e.getY() + 0.5f);
        this.mLastTouchY = y;
        this.mInitialTouchY = y;
        this.mInitialTouchItemId = holder.getItemId();
        this.mCanDragH = orientation == 0 || (orientation == 1 && spanCount > 1);
        if (orientation == 1 || (orientation == 0 && spanCount > 1)) {
            z = true;
        }
        this.mCanDragV = z;
        if (this.mInitiateOnLongPress) {
            this.mHandler.startLongPressDetection(e, this.mLongPressTimeout);
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOnLongPress(MotionEvent e) {
        if (this.mInitiateOnLongPress) {
            checkConditionAndStartDragging(this.mRecyclerView, e, false);
        }
    }

    private void startDragging(RecyclerView rv, MotionEvent e, RecyclerView.ViewHolder holder, ItemDraggableRange range) {
        safeEndAnimation(rv, holder);
        this.mHandler.cancelLongPressDetection();
        this.mDraggingItemInfo = new DraggingItemInfo(holder, this.mLastTouchX, this.mLastTouchY);
        this.mDraggingItemViewHolder = holder;
        this.mDraggableRange = range;
        this.mOrigOverScrollMode = ViewCompat.getOverScrollMode(rv);
        ViewCompat.setOverScrollMode(rv, 2);
        this.mLastTouchX = (int) (e.getX() + 0.5f);
        this.mLastTouchY = (int) (e.getY() + 0.5f);
        int i = this.mLastTouchY;
        this.mDragMaxTouchY = i;
        this.mDragMinTouchY = i;
        this.mDragStartTouchY = i;
        int i2 = this.mLastTouchX;
        this.mDragMaxTouchX = i2;
        this.mDragMinTouchX = i2;
        this.mDragStartTouchX = i2;
        this.mScrollDirMask = 0;
        this.mRecyclerView.getParent().requestDisallowInterceptTouchEvent(true);
        startScrollOnDraggingProcess();
        this.mAdapter.onDragItemStarted(this.mDraggingItemInfo, holder, this.mDraggableRange);
        this.mAdapter.onBindViewHolder(holder, holder.getLayoutPosition());
        this.mDraggingItemDecorator = new DraggingItemDecorator(this.mRecyclerView, holder, this.mDraggableRange);
        this.mDraggingItemDecorator.setShadowDrawable(this.mShadowDrawable);
        this.mDraggingItemDecorator.start(e, this.mDraggingItemInfo);
        int layoutType = CustomRecyclerViewUtils.getLayoutType(this.mRecyclerView);
        if (supportsViewTranslation() && (layoutType == 1 || layoutType == 0)) {
            this.mSwapTargetItemOperator = new SwapTargetItemOperator(this.mRecyclerView, holder, this.mDraggableRange, this.mDraggingItemInfo);
            this.mSwapTargetItemOperator.setSwapTargetTranslationInterpolator(this.mSwapTargetTranslationInterpolator);
            this.mSwapTargetItemOperator.start();
            this.mSwapTargetItemOperator.update(this.mDraggingItemDecorator.getDraggingItemTranslationX(), this.mDraggingItemDecorator.getDraggingItemTranslationY());
        }
        if (this.mEdgeEffectDecorator != null) {
            this.mEdgeEffectDecorator.reorderToTop();
        }
        if (this.mItemDragEventListener != null) {
            this.mItemDragEventListener.onItemDragStarted(this.mAdapter.getDraggingItemInitialPosition());
        }
    }

    public void cancelDrag() {
        cancelDrag(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelDrag(boolean immediately) {
        handleActionUpOrCancel(3, false);
        if (immediately) {
            finishDragging(false);
        } else if (isDragging()) {
            this.mHandler.requestDeferredCancelDrag();
        }
    }

    private void finishDragging(boolean result) {
        if (isDragging()) {
            if (this.mHandler != null) {
                this.mHandler.removeDeferredCancelDragRequest();
            }
            if (this.mRecyclerView != null && this.mDraggingItemViewHolder != null) {
                ViewCompat.setOverScrollMode(this.mRecyclerView, this.mOrigOverScrollMode);
            }
            if (this.mDraggingItemDecorator != null) {
                this.mDraggingItemDecorator.setReturnToDefaultPositionAnimationDuration(this.mItemSettleBackIntoPlaceAnimationDuration);
                this.mDraggingItemDecorator.setReturnToDefaultPositionAnimationInterpolator(this.mItemSettleBackIntoPlaceAnimationInterpolator);
                this.mDraggingItemDecorator.finish(true);
            }
            if (this.mSwapTargetItemOperator != null) {
                this.mSwapTargetItemOperator.setReturnToDefaultPositionAnimationDuration(this.mItemSettleBackIntoPlaceAnimationDuration);
                this.mDraggingItemDecorator.setReturnToDefaultPositionAnimationInterpolator(this.mItemSettleBackIntoPlaceAnimationInterpolator);
                this.mSwapTargetItemOperator.finish(true);
            }
            if (this.mEdgeEffectDecorator != null) {
                this.mEdgeEffectDecorator.releaseBothGlows();
            }
            stopScrollOnDraggingProcess();
            if (this.mRecyclerView != null && this.mRecyclerView.getParent() != null) {
                this.mRecyclerView.getParent().requestDisallowInterceptTouchEvent(false);
            }
            if (this.mRecyclerView != null) {
                this.mRecyclerView.invalidate();
            }
            this.mDraggableRange = null;
            this.mDraggingItemDecorator = null;
            this.mSwapTargetItemOperator = null;
            this.mDraggingItemViewHolder = null;
            this.mDraggingItemInfo = null;
            this.mLastTouchX = 0;
            this.mLastTouchY = 0;
            this.mDragStartTouchX = 0;
            this.mDragStartTouchY = 0;
            this.mDragMinTouchX = 0;
            this.mDragMinTouchY = 0;
            this.mDragMaxTouchX = 0;
            this.mDragMaxTouchY = 0;
            this.mCanDragH = false;
            this.mCanDragV = false;
            int draggingItemInitialPosition = -1;
            int draggingItemCurrentPosition = -1;
            if (this.mAdapter != null) {
                draggingItemInitialPosition = this.mAdapter.getDraggingItemInitialPosition();
                draggingItemCurrentPosition = this.mAdapter.getDraggingItemCurrentPosition();
                this.mAdapter.onDragItemFinished(result);
            }
            if (this.mItemDragEventListener != null) {
                this.mItemDragEventListener.onItemDragFinished(draggingItemInitialPosition, draggingItemCurrentPosition, result);
            }
        }
    }

    private boolean handleActionUpOrCancel(int action, boolean invokeFinish) {
        boolean result = action == 1;
        if (this.mHandler != null) {
            this.mHandler.cancelLongPressDetection();
        }
        this.mInitialTouchX = 0;
        this.mInitialTouchY = 0;
        this.mLastTouchX = 0;
        this.mLastTouchY = 0;
        this.mDragStartTouchX = 0;
        this.mDragStartTouchY = 0;
        this.mDragMinTouchX = 0;
        this.mDragMinTouchY = 0;
        this.mDragMaxTouchX = 0;
        this.mDragMaxTouchY = 0;
        this.mInitialTouchItemId = -1L;
        this.mCanDragH = false;
        this.mCanDragV = false;
        if (invokeFinish && isDragging()) {
            finishDragging(result);
        }
        return true;
    }

    private boolean handleActionMoveWhileNotDragging(RecyclerView rv, MotionEvent e) {
        if (this.mInitiateOnMove) {
            return checkConditionAndStartDragging(rv, e, true);
        }
        return false;
    }

    private boolean checkConditionAndStartDragging(RecyclerView rv, MotionEvent e, boolean checkTouchSlop) {
        RecyclerView.ViewHolder holder;
        int position;
        if (this.mDraggingItemInfo != null) {
            return false;
        }
        int touchX = (int) (e.getX() + 0.5f);
        int touchY = (int) (e.getY() + 0.5f);
        this.mLastTouchX = touchX;
        this.mLastTouchY = touchY;
        if (this.mInitialTouchItemId == -1) {
            return false;
        }
        if ((checkTouchSlop && ((!this.mCanDragH || Math.abs(touchX - this.mInitialTouchX) <= this.mTouchSlop) && (!this.mCanDragV || Math.abs(touchY - this.mInitialTouchY) <= this.mTouchSlop))) || (holder = CustomRecyclerViewUtils.findChildViewHolderUnderWithoutTranslation(rv, this.mInitialTouchX, this.mInitialTouchY)) == null || (position = CustomRecyclerViewUtils.getSynchronizedPosition(holder)) == -1) {
            return false;
        }
        View view = holder.itemView;
        int translateX = (int) (ViewCompat.getTranslationX(view) + 0.5f);
        int translateY = (int) (ViewCompat.getTranslationY(view) + 0.5f);
        int viewX = touchX - (view.getLeft() + translateX);
        int viewY = touchY - (view.getTop() + translateY);
        if (!this.mAdapter.canStartDrag(holder, position, viewX, viewY)) {
            return false;
        }
        ItemDraggableRange range = this.mAdapter.getItemDraggableRange(holder, position);
        if (range == null) {
            range = new ItemDraggableRange(0, Math.max(0, this.mAdapter.getItemCount() - 1));
        }
        verifyItemDraggableRange(range, holder);
        startDragging(rv, e, holder, range);
        return true;
    }

    private void verifyItemDraggableRange(ItemDraggableRange range, RecyclerView.ViewHolder holder) {
        int end = Math.max(0, this.mAdapter.getItemCount() - 1);
        if (range.getStart() > range.getEnd()) {
            throw new IllegalStateException("Invalid range specified --- start > range (range = " + range + ")");
        }
        if (range.getStart() < 0) {
            throw new IllegalStateException("Invalid range specified --- start < 0 (range = " + range + ")");
        }
        if (range.getEnd() > end) {
            throw new IllegalStateException("Invalid range specified --- end >= count (range = " + range + ")");
        }
        if (!range.checkInRange(holder.getAdapterPosition())) {
            throw new IllegalStateException("Invalid range specified --- does not contain drag target item (range = " + range + ", position = " + holder.getAdapterPosition() + ")");
        }
    }

    private void handleActionMoveWhileDragging(RecyclerView rv, MotionEvent e) {
        this.mLastTouchX = (int) (e.getX() + 0.5f);
        this.mLastTouchY = (int) (e.getY() + 0.5f);
        this.mDragMinTouchX = Math.min(this.mDragMinTouchX, this.mLastTouchX);
        this.mDragMinTouchY = Math.min(this.mDragMinTouchY, this.mLastTouchY);
        this.mDragMaxTouchX = Math.max(this.mDragMaxTouchX, this.mLastTouchX);
        this.mDragMaxTouchY = Math.max(this.mDragMaxTouchY, this.mLastTouchY);
        updateDragDirectionMask();
        this.mDraggingItemDecorator.update(e);
        if (this.mSwapTargetItemOperator != null) {
            this.mSwapTargetItemOperator.update(this.mDraggingItemDecorator.getDraggingItemTranslationX(), this.mDraggingItemDecorator.getDraggingItemTranslationY());
        }
        checkItemSwapping(rv);
    }

    private void updateDragDirectionMask() {
        if (CustomRecyclerViewUtils.getOrientation(this.mRecyclerView) == 1) {
            if (this.mDragStartTouchY - this.mDragMinTouchY > this.mScrollTouchSlop || this.mDragMaxTouchY - this.mLastTouchY > this.mScrollTouchSlop) {
                this.mScrollDirMask |= 1;
            }
            if (this.mDragMaxTouchY - this.mDragStartTouchY > this.mScrollTouchSlop || this.mLastTouchY - this.mDragMinTouchY > this.mScrollTouchSlop) {
                this.mScrollDirMask |= 2;
                return;
            }
            return;
        }
        if (CustomRecyclerViewUtils.getOrientation(this.mRecyclerView) == 0) {
            if (this.mDragStartTouchX - this.mDragMinTouchX > this.mScrollTouchSlop || this.mDragMaxTouchX - this.mLastTouchX > this.mScrollTouchSlop) {
                this.mScrollDirMask |= 4;
            }
            if (this.mDragMaxTouchX - this.mDragStartTouchX > this.mScrollTouchSlop || this.mLastTouchX - this.mDragMinTouchX > this.mScrollTouchSlop) {
                this.mScrollDirMask |= 8;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkItemSwapping(RecyclerView rv) {
        RecyclerView.ViewHolder draggingItem = this.mDraggingItemViewHolder;
        int overlayItemLeft = this.mLastTouchX - this.mDraggingItemInfo.grabbedPositionX;
        int overlayItemTop = this.mLastTouchY - this.mDraggingItemInfo.grabbedPositionY;
        RecyclerView.ViewHolder swapTargetHolder = findSwapTargetItem(rv, draggingItem, this.mDraggingItemInfo, overlayItemLeft, overlayItemTop, this.mDraggableRange);
        if (swapTargetHolder != null && swapTargetHolder != this.mDraggingItemViewHolder) {
            int draggingItemCurrentPosition = this.mAdapter.getDraggingItemCurrentPosition();
            swapItems(rv, draggingItemCurrentPosition, draggingItem, swapTargetHolder);
        }
    }

    void handleScrollOnDragging() {
        RecyclerView rv = this.mRecyclerView;
        switch (CustomRecyclerViewUtils.getOrientation(rv)) {
            case 0:
                handleScrollOnDraggingInternal(rv, true);
                break;
            case 1:
                handleScrollOnDraggingInternal(rv, false);
                break;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:103:0x0208, code lost:
    
        r13 = r33.mDisplayDensity * 0.005f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:69:0x0170, code lost:
    
        r13 = (-r33.mDisplayDensity) * 0.005f;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void handleScrollOnDraggingInternal(RecyclerView rv, boolean horizontal) {
        int nearEdgePosition;
        int edge = horizontal ? rv.getWidth() : rv.getHeight();
        if (edge != 0) {
            float invEdge = 1.0f / edge;
            float normalizedTouchPos = (horizontal ? this.mLastTouchX : this.mLastTouchY) * invEdge;
            float centerOffset = normalizedTouchPos - 0.5f;
            float absCenterOffset = Math.abs(centerOffset);
            float acceleration = Math.max(0.0f, SCROLL_THRESHOLD - (0.5f - absCenterOffset)) * 3.3333333f;
            int mask = this.mScrollDirMask;
            DraggingItemDecorator decorator = this.mDraggingItemDecorator;
            int scrollAmount = ((int) Math.signum(centerOffset)) * ((int) ((SCROLL_AMOUNT_COEFF * this.mDragEdgeScrollSpeed * this.mDisplayDensity * acceleration) + 0.5f));
            int actualScrolledAmount = 0;
            ItemDraggableRange range = this.mDraggableRange;
            int firstVisibleChild = CustomRecyclerViewUtils.findFirstCompletelyVisibleItemPosition(this.mRecyclerView);
            int lastVisibleChild = CustomRecyclerViewUtils.findLastCompletelyVisibleItemPosition(this.mRecyclerView);
            boolean reachedToFirstHardLimit = false;
            boolean reachedToFirstSoftLimit = false;
            boolean reachedToLastHardLimit = false;
            boolean reachedToLastSoftLimit = false;
            if (firstVisibleChild != -1) {
                if (firstVisibleChild <= range.getStart()) {
                    reachedToFirstSoftLimit = true;
                }
                if (firstVisibleChild <= range.getStart() - 1) {
                    reachedToFirstHardLimit = true;
                }
            }
            if (lastVisibleChild != -1) {
                if (lastVisibleChild >= range.getEnd()) {
                    reachedToLastSoftLimit = true;
                }
                if (lastVisibleChild >= range.getEnd() + 1) {
                    reachedToLastHardLimit = true;
                }
            }
            if (scrollAmount > 0) {
                if (((horizontal ? 8 : 2) & mask) == 0) {
                    scrollAmount = 0;
                }
            } else if (scrollAmount < 0) {
                if (((horizontal ? 4 : 1) & mask) == 0) {
                    scrollAmount = 0;
                }
            }
            if ((!reachedToFirstHardLimit && scrollAmount < 0) || (!reachedToLastHardLimit && scrollAmount > 0)) {
                safeEndAnimations(rv);
                if (horizontal) {
                    actualScrolledAmount = scrollByXAndGetScrolledAmount(scrollAmount);
                } else {
                    actualScrolledAmount = scrollByYAndGetScrolledAmount(scrollAmount);
                }
                if (scrollAmount < 0) {
                    decorator.setIsScrolling(!reachedToFirstSoftLimit);
                } else {
                    decorator.setIsScrolling(!reachedToLastSoftLimit);
                }
                decorator.refresh();
                if (this.mSwapTargetItemOperator != null) {
                    this.mSwapTargetItemOperator.update(decorator.getDraggingItemTranslationX(), decorator.getDraggingItemTranslationY());
                }
            } else {
                decorator.setIsScrolling(false);
            }
            boolean actualIsScrolling = actualScrolledAmount != 0;
            if (this.mEdgeEffectDecorator != null) {
                int draggingItemTopLeft = horizontal ? decorator.getTranslatedItemPositionLeft() : decorator.getTranslatedItemPositionTop();
                int draggingItemBottomRight = horizontal ? decorator.getTranslatedItemPositionRight() : decorator.getTranslatedItemPositionBottom();
                int draggingItemCenter = (draggingItemTopLeft + draggingItemBottomRight) / 2;
                if (firstVisibleChild == 0 && lastVisibleChild == 0) {
                    nearEdgePosition = scrollAmount < 0 ? draggingItemTopLeft : draggingItemBottomRight;
                } else {
                    nearEdgePosition = draggingItemCenter < edge / 2 ? draggingItemTopLeft : draggingItemBottomRight;
                }
                float nearEdgeOffset = (nearEdgePosition * invEdge) - 0.5f;
                float absNearEdgeOffset = Math.abs(nearEdgeOffset);
                float edgeEffectPullDistance = 0.0f;
                if (absNearEdgeOffset > 0.4f && scrollAmount != 0 && !actualIsScrolling) {
                    if (nearEdgeOffset < 0.0f) {
                        if (horizontal) {
                        }
                    } else if (horizontal) {
                    }
                }
                updateEdgeEffect(edgeEffectPullDistance);
            }
            ViewCompat.postOnAnimation(this.mRecyclerView, this.mCheckItemSwappingRunnable);
        }
    }

    private void updateEdgeEffect(float distance) {
        if (distance == 0.0f) {
            this.mEdgeEffectDecorator.releaseBothGlows();
        } else if (distance < 0.0f) {
            this.mEdgeEffectDecorator.pullFirstEdge(distance);
        } else {
            this.mEdgeEffectDecorator.pullSecondEdge(distance);
        }
    }

    private int scrollByYAndGetScrolledAmount(int ry) {
        this.mActualScrollByYAmount = 0;
        this.mInScrollByMethod = true;
        this.mRecyclerView.scrollBy(0, ry);
        this.mInScrollByMethod = false;
        return this.mActualScrollByYAmount;
    }

    private int scrollByXAndGetScrolledAmount(int rx2) {
        this.mActualScrollByXAmount = 0;
        this.mInScrollByMethod = true;
        this.mRecyclerView.scrollBy(rx2, 0);
        this.mInScrollByMethod = false;
        return this.mActualScrollByXAmount;
    }

    RecyclerView getRecyclerView() {
        return this.mRecyclerView;
    }

    private void startScrollOnDraggingProcess() {
        this.mScrollOnDraggingProcess.start();
    }

    private void stopScrollOnDraggingProcess() {
        if (this.mScrollOnDraggingProcess != null) {
            this.mScrollOnDraggingProcess.stop();
        }
    }

    private void swapItems(RecyclerView rv, int draggingItemAdapterPosition, @Nullable RecyclerView.ViewHolder draggingItem, @NonNull RecyclerView.ViewHolder swapTargetHolder) {
        Rect swapTargetMargins = CustomRecyclerViewUtils.getLayoutMargins(swapTargetHolder.itemView, this.mTmpRect1);
        int toPosition = swapTargetHolder.getAdapterPosition();
        int diffPosition = Math.abs(draggingItemAdapterPosition - toPosition);
        boolean performSwapping = false;
        if (draggingItemAdapterPosition != -1 && toPosition != -1) {
            long actualDraggingItemId = rv.getAdapter().getItemId(draggingItemAdapterPosition);
            if (actualDraggingItemId == this.mDraggingItemInfo.id) {
                if (diffPosition != 0) {
                    if (diffPosition == 1 && draggingItem != null) {
                        View v1 = draggingItem.itemView;
                        View v2 = swapTargetHolder.itemView;
                        Rect m1 = this.mDraggingItemInfo.margins;
                        if (this.mCanDragH) {
                            int left = Math.min(v1.getLeft() - m1.left, v2.getLeft() - swapTargetMargins.left);
                            int right = Math.max(v1.getRight() + m1.right, v2.getRight() + swapTargetMargins.right);
                            float midPointOfTheItems = left + ((right - left) * 0.5f);
                            float midPointOfTheOverlaidItem = (this.mLastTouchX - this.mDraggingItemInfo.grabbedPositionX) + (this.mDraggingItemInfo.width * 0.5f);
                            if (toPosition < draggingItemAdapterPosition) {
                                if (midPointOfTheOverlaidItem < midPointOfTheItems) {
                                    performSwapping = true;
                                }
                            } else if (midPointOfTheOverlaidItem > midPointOfTheItems) {
                                performSwapping = true;
                            }
                        }
                        if (!performSwapping && this.mCanDragV) {
                            int top = Math.min(v1.getTop() - m1.top, v2.getTop() - swapTargetMargins.top);
                            int bottom = Math.max(v1.getBottom() + m1.bottom, v2.getBottom() + swapTargetMargins.bottom);
                            float midPointOfTheItems2 = top + ((bottom - top) * 0.5f);
                            float midPointOfTheOverlaidItem2 = (this.mLastTouchY - this.mDraggingItemInfo.grabbedPositionY) + (this.mDraggingItemInfo.height * 0.5f);
                            if (toPosition < draggingItemAdapterPosition) {
                                if (midPointOfTheOverlaidItem2 < midPointOfTheItems2) {
                                    performSwapping = true;
                                }
                            } else if (midPointOfTheOverlaidItem2 > midPointOfTheItems2) {
                                performSwapping = true;
                            }
                        }
                    } else {
                        performSwapping = true;
                    }
                }
                if (performSwapping) {
                    performSwapItems(rv, swapTargetHolder, swapTargetMargins, draggingItemAdapterPosition, toPosition);
                }
            }
        }
    }

    private void performSwapItems(RecyclerView rv, @NonNull RecyclerView.ViewHolder swapTargetHolder, Rect swapTargetMargins, int fromPosition, int toPosition) {
        View child;
        if (this.mItemDragEventListener != null) {
            this.mItemDragEventListener.onItemDragPositionChanged(fromPosition, toPosition);
        }
        RecyclerView.ViewHolder firstVisibleItem = null;
        if (rv.getChildCount() > 0 && (child = rv.getChildAt(0)) != null) {
            firstVisibleItem = rv.getChildViewHolder(child);
        }
        int prevFirstItemPosition = firstVisibleItem != null ? firstVisibleItem.getAdapterPosition() : -1;
        this.mAdapter.moveItem(fromPosition, toPosition);
        safeEndAnimations(rv);
        switch (CustomRecyclerViewUtils.getOrientation(rv)) {
            case 0:
                if (fromPosition == prevFirstItemPosition) {
                    int curLeftItemHeight = swapTargetHolder.itemView.getWidth() + swapTargetMargins.left + swapTargetMargins.right;
                    scrollByXAndGetScrolledAmount(-curLeftItemHeight);
                } else if (toPosition == prevFirstItemPosition) {
                    Rect margins = this.mDraggingItemInfo.margins;
                    int curLeftItemHeight2 = this.mDraggingItemInfo.width + margins.left + margins.right;
                    scrollByXAndGetScrolledAmount(-curLeftItemHeight2);
                }
                break;
            case 1:
                if (fromPosition == prevFirstItemPosition) {
                    int curTopItemHeight = swapTargetHolder.itemView.getHeight() + swapTargetMargins.top + swapTargetMargins.bottom;
                    scrollByYAndGetScrolledAmount(-curTopItemHeight);
                } else if (toPosition == prevFirstItemPosition) {
                    Rect margins2 = this.mDraggingItemInfo.margins;
                    int curTopItemHeight2 = this.mDraggingItemInfo.height + margins2.top + margins2.bottom;
                    scrollByYAndGetScrolledAmount(-curTopItemHeight2);
                }
                break;
        }
        safeEndAnimations(rv);
    }

    private static DraggableItemWrapperAdapter getDraggableItemWrapperAdapter(RecyclerView rv) {
        return (DraggableItemWrapperAdapter) WrapperAdapterUtils.findWrappedAdapter(rv.getAdapter(), DraggableItemWrapperAdapter.class);
    }

    private boolean checkTouchedItemState(RecyclerView rv, RecyclerView.ViewHolder holder) {
        if (!(holder instanceof DraggableItemViewHolder)) {
            return false;
        }
        int itemPosition = holder.getAdapterPosition();
        RecyclerView.Adapter adapter = rv.getAdapter();
        return itemPosition >= 0 && itemPosition < adapter.getItemCount() && holder.getItemId() == adapter.getItemId(itemPosition);
    }

    private static boolean supportsEdgeEffect() {
        return Build.VERSION.SDK_INT >= 14;
    }

    private static boolean supportsViewTranslation() {
        return Build.VERSION.SDK_INT >= 11;
    }

    private static void safeEndAnimation(RecyclerView rv, RecyclerView.ViewHolder holder) {
        RecyclerView.ItemAnimator itemAnimator = rv != null ? rv.getItemAnimator() : null;
        if (itemAnimator != null) {
            itemAnimator.endAnimation(holder);
        }
    }

    private static void safeEndAnimations(RecyclerView rv) {
        RecyclerView.ItemAnimator itemAnimator = rv != null ? rv.getItemAnimator() : null;
        if (itemAnimator != null) {
            itemAnimator.endAnimations();
        }
    }

    static RecyclerView.ViewHolder findSwapTargetItem(RecyclerView rv, RecyclerView.ViewHolder draggingItem, DraggingItemInfo draggingItemInfo, int overlayItemLeft, int overlayItemTop, ItemDraggableRange range) {
        RecyclerView.ViewHolder swapTargetHolder = null;
        if (draggingItem == null || (draggingItem.getAdapterPosition() != -1 && draggingItem.getItemId() == draggingItemInfo.id)) {
            int layoutType = CustomRecyclerViewUtils.getLayoutType(rv);
            boolean isVerticalLayout = CustomRecyclerViewUtils.extractOrientation(layoutType) == 1;
            if (isVerticalLayout) {
                overlayItemLeft = Math.min(Math.max(overlayItemLeft, rv.getPaddingLeft()), Math.max(0, (rv.getWidth() - rv.getPaddingRight()) - draggingItemInfo.width));
            } else {
                overlayItemTop = Math.min(Math.max(overlayItemTop, rv.getPaddingTop()), Math.max(0, (rv.getHeight() - rv.getPaddingBottom()) - draggingItemInfo.height));
            }
            switch (layoutType) {
                case 0:
                    swapTargetHolder = findSwapTargetItemForLinearLayoutManagerHorizontal(rv, draggingItem, draggingItemInfo, overlayItemLeft, overlayItemTop, range);
                    break;
                case 1:
                    swapTargetHolder = findSwapTargetItemForLinearLayoutManagerVertical(rv, draggingItem, draggingItemInfo, overlayItemLeft, overlayItemTop, range);
                    break;
                case 2:
                case 3:
                    swapTargetHolder = findSwapTargetItemForGridLayoutManager(rv, draggingItem, draggingItemInfo, overlayItemLeft, overlayItemTop, range, isVerticalLayout);
                    break;
            }
        }
        if (swapTargetHolder != null && range != null && !range.checkInRange(swapTargetHolder.getAdapterPosition())) {
            return null;
        }
        return swapTargetHolder;
    }

    private static RecyclerView.ViewHolder findSwapTargetItemForGridLayoutManager(RecyclerView rv, @Nullable RecyclerView.ViewHolder draggingItem, DraggingItemInfo draggingItemInfo, int overlayItemLeft, int overlayItemTop, ItemDraggableRange range, boolean vertical) {
        int cx = overlayItemLeft + (draggingItemInfo.width / 2);
        int cy = overlayItemTop + (draggingItemInfo.height / 2);
        RecyclerView.ViewHolder vh = CustomRecyclerViewUtils.findChildViewHolderUnderWithoutTranslation(rv, cx, cy);
        if (vh != null) {
            if (vh == draggingItem) {
                return null;
            }
            return vh;
        }
        int spanCount = CustomRecyclerViewUtils.getSpanCount(rv);
        int height = rv.getHeight();
        int width = rv.getWidth();
        int paddingLeft = vertical ? rv.getPaddingLeft() : 0;
        int paddingTop = !vertical ? rv.getPaddingTop() : 0;
        int paddingRight = vertical ? rv.getPaddingRight() : 0;
        int paddingBottom = !vertical ? rv.getPaddingBottom() : 0;
        int columnWidth = ((width - paddingLeft) - paddingRight) / spanCount;
        int rowHeight = ((height - paddingTop) - paddingBottom) / spanCount;
        for (int i = spanCount - 1; i >= 0; i--) {
            int cx2 = vertical ? (columnWidth * i) + paddingLeft + (columnWidth / 2) : cx;
            int cy2 = !vertical ? (rowHeight * i) + paddingTop + (rowHeight / 2) : cy;
            RecyclerView.ViewHolder vh2 = CustomRecyclerViewUtils.findChildViewHolderUnderWithoutTranslation(rv, cx2, cy2);
            if (vh2 != null) {
                int itemCount = rv.getLayoutManager().getItemCount();
                int pos = vh2.getAdapterPosition();
                if (pos == -1 || pos != itemCount - 1 || vh == draggingItem) {
                    return null;
                }
                return vh2;
            }
        }
        return null;
    }

    private static RecyclerView.ViewHolder findSwapTargetItemForLinearLayoutManagerVertical(RecyclerView rv, RecyclerView.ViewHolder draggingItem, DraggingItemInfo draggingItemInfo, int overlayItemLeft, int overlayItemTop, ItemDraggableRange range) {
        if (draggingItem == null) {
            return null;
        }
        int draggingItemPosition = draggingItem.getAdapterPosition();
        int draggingViewTop = draggingItem.itemView.getTop();
        if (overlayItemTop < draggingViewTop) {
            if (draggingItemPosition <= 0) {
                return null;
            }
            RecyclerView.ViewHolder swapTargetHolder = rv.findViewHolderForAdapterPosition(draggingItemPosition - 1);
            return swapTargetHolder;
        }
        if (overlayItemTop <= draggingViewTop || draggingItemPosition >= rv.getAdapter().getItemCount() - 1) {
            return null;
        }
        RecyclerView.ViewHolder swapTargetHolder2 = rv.findViewHolderForAdapterPosition(draggingItemPosition + 1);
        return swapTargetHolder2;
    }

    private static RecyclerView.ViewHolder findSwapTargetItemForLinearLayoutManagerHorizontal(RecyclerView rv, @Nullable RecyclerView.ViewHolder draggingItem, DraggingItemInfo draggingItemInfo, int overlayItemLeft, int overlayItemTop, ItemDraggableRange range) {
        if (draggingItem == null) {
            return null;
        }
        int draggingItemPosition = draggingItem.getAdapterPosition();
        int draggingViewLeft = draggingItem.itemView.getLeft();
        if (overlayItemLeft < draggingViewLeft) {
            if (draggingItemPosition <= 0) {
                return null;
            }
            RecyclerView.ViewHolder swapTargetHolder = rv.findViewHolderForAdapterPosition(draggingItemPosition - 1);
            return swapTargetHolder;
        }
        if (overlayItemLeft <= draggingViewLeft || draggingItemPosition >= rv.getAdapter().getItemCount() - 1) {
            return null;
        }
        RecyclerView.ViewHolder swapTargetHolder2 = rv.findViewHolderForAdapterPosition(draggingItemPosition + 1);
        return swapTargetHolder2;
    }

    public void setItemSettleBackIntoPlaceAnimationDuration(int duration) {
        this.mItemSettleBackIntoPlaceAnimationDuration = duration;
    }

    public int getItemSettleBackIntoPlaceAnimationDuration() {
        return this.mItemSettleBackIntoPlaceAnimationDuration;
    }

    public void setItemSettleBackIntoPlaceAnimationInterpolator(@Nullable Interpolator interpolator) {
        this.mItemSettleBackIntoPlaceAnimationInterpolator = interpolator;
    }

    @Nullable
    public Interpolator getItemSettleBackIntoPlaceAnimationInterpolator() {
        return this.mItemSettleBackIntoPlaceAnimationInterpolator;
    }

    void onDraggingItemViewRecycled() {
        this.mDraggingItemViewHolder = null;
        this.mDraggingItemDecorator.invalidateDraggingItem();
    }

    void onNewDraggingItemViewBound(RecyclerView.ViewHolder holder) {
        this.mDraggingItemViewHolder = holder;
        this.mDraggingItemDecorator.setDraggingItemViewHolder(holder);
    }

    private static class ScrollOnDraggingProcessRunnable implements Runnable {
        private final WeakReference<RecyclerViewDragDropManager> mHolderRef;
        private boolean mStarted;

        public ScrollOnDraggingProcessRunnable(RecyclerViewDragDropManager holder) {
            this.mHolderRef = new WeakReference<>(holder);
        }

        public void start() {
            RecyclerViewDragDropManager holder;
            RecyclerView rv;
            if (!this.mStarted && (holder = this.mHolderRef.get()) != null && (rv = holder.getRecyclerView()) != null) {
                ViewCompat.postOnAnimation(rv, this);
                this.mStarted = true;
            }
        }

        public void stop() {
            if (this.mStarted) {
                this.mStarted = false;
            }
        }

        public void release() {
            this.mHolderRef.clear();
            this.mStarted = false;
        }

        @Override // java.lang.Runnable
        public void run() {
            RecyclerViewDragDropManager holder = this.mHolderRef.get();
            if (holder != null && this.mStarted) {
                holder.handleScrollOnDragging();
                RecyclerView rv = holder.getRecyclerView();
                if (rv != null && this.mStarted) {
                    ViewCompat.postOnAnimation(rv, this);
                } else {
                    this.mStarted = false;
                }
            }
        }
    }

    private static class InternalHandler extends Handler {
        private static final int MSG_DEFERRED_CANCEL_DRAG = 2;
        private static final int MSG_LONGPRESS = 1;
        private MotionEvent mDownMotionEvent;
        private RecyclerViewDragDropManager mHolder;

        public InternalHandler(RecyclerViewDragDropManager holder) {
            this.mHolder = holder;
        }

        public void release() {
            removeCallbacks(null);
            this.mHolder = null;
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    this.mHolder.handleOnLongPress(this.mDownMotionEvent);
                    break;
                case 2:
                    this.mHolder.cancelDrag(true);
                    break;
            }
        }

        public void startLongPressDetection(MotionEvent e, int timeout) {
            cancelLongPressDetection();
            this.mDownMotionEvent = MotionEvent.obtain(e);
            sendEmptyMessageAtTime(1, e.getDownTime() + ((long) timeout));
        }

        public void cancelLongPressDetection() {
            removeMessages(1);
            if (this.mDownMotionEvent != null) {
                this.mDownMotionEvent.recycle();
                this.mDownMotionEvent = null;
            }
        }

        public void removeDeferredCancelDragRequest() {
            removeMessages(2);
        }

        public void requestDeferredCancelDrag() {
            if (!isCancelDragRequested()) {
                sendEmptyMessage(2);
            }
        }

        public boolean isCancelDragRequested() {
            return hasMessages(2);
        }
    }
}
