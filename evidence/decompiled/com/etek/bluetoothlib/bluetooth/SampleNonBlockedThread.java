package com.etek.bluetoothlib.bluetooth;

import android.os.Message;
import java.util.concurrent.ArrayBlockingQueue;

/* JADX INFO: loaded from: classes.dex */
public class SampleNonBlockedThread extends Thread {
    public static final int MSG_EXIT = -2;
    public static final int QUEUE_SIZE = 10;
    protected ArrayBlockingQueue<Message> mMsgQueue;
    private boolean mJobOver = false;
    private boolean mRequestStop = false;

    public void postMessage(Message msg) {
        try {
            this.mMsgQueue.put(msg);
        } catch (Exception e) {
        }
    }

    public SampleNonBlockedThread() {
        this.mMsgQueue = null;
        this.mMsgQueue = new ArrayBlockingQueue<>(10);
    }

    protected void clearMsgContent() {
        if (this.mMsgQueue != null) {
            this.mMsgQueue.clear();
        }
    }

    public void stopWork() {
        if (!isJobOver()) {
            this.mRequestStop = true;
            Message msg = Message.obtain();
            msg.what = -2;
            msg.arg1 = 0;
            msg.arg2 = 0;
            postMessage(msg);
            try {
                join();
            } catch (Exception e) {
            }
        }
    }

    protected void setJobOver() {
        this.mJobOver = true;
    }

    public boolean isJobOver() {
        return this.mJobOver;
    }

    protected boolean stopRequestArrived() {
        Message msg = null;
        try {
            msg = this.mMsgQueue.poll();
        } catch (Exception e) {
        }
        if (msg == null || -2 != msg.what) {
            return false;
        }
        return true;
    }

    protected boolean requestStop() {
        return this.mRequestStop;
    }

    protected Message fetchMessage() {
        try {
            Message msg = this.mMsgQueue.poll();
            return msg;
        } catch (Exception e) {
            return null;
        }
    }
}
