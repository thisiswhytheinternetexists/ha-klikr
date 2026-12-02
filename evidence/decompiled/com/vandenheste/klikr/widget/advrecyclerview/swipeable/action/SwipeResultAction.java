package com.vandenheste.klikr.widget.advrecyclerview.swipeable.action;

/* JADX INFO: loaded from: classes.dex */
public abstract class SwipeResultAction {
    private final int mResultAction;

    protected SwipeResultAction(int resultAction) {
        this.mResultAction = resultAction;
    }

    public int getResultActionType() {
        return this.mResultAction;
    }

    public final void performAction() {
        onPerformAction();
    }

    public final void slideAnimationEnd() {
        onSlideAnimationEnd();
        onCleanUp();
    }

    protected void onPerformAction() {
    }

    protected void onSlideAnimationEnd() {
    }

    protected void onCleanUp() {
    }
}
