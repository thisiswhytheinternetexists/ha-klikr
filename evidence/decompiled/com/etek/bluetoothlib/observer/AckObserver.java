package com.etek.bluetoothlib.observer;

import android.os.Bundle;
import com.etek.bluetoothlib.notify.ConnectionNotificationCenter;
import com.etek.bluetoothlib.notify.ControlNotificationCenter;
import com.etek.bluetoothlib.xlib.XLog;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AckObserver {
    public static final byte ACK_CMD_FF = -1;
    private static final int DUMP_VER_SIZE = 256;
    private static final int RE_SENDING_COUNT_LIMIT = 3;
    private static final long RE_SENDING_TIMEOUT_MSEC = 6000;
    private static AckObserver mObj = null;
    private final String TAG = AckObserver.class.getSimpleName();
    private String mAddress = null;
    private boolean mActiveObserverForACK = false;
    private long mReSendingTimeoutRecord = 0;
    private int mReSendingCount = 0;
    private byte mByACKCmd = -1;
    private byte[] mOriginalDataForReSending = null;
    private byte[] mLatestSendingData = null;
    private byte[] mDumpVersionData = null;
    private ArrayList<AckCmd> mAckCmdList = new ArrayList<>();

    private class AckCmd {
        byte mAckCmd;
        String mAckObj;
        byte mReSendMaxCount;
        long mReSendTimeout;
        byte mReSendingCount;
        byte mResponseCmd;
        byte[] mSendData;

        AckCmd(byte ackCmd, byte ackResponseCmd, String ackObj, byte[] ackData, byte sendMaxCount) {
            this.mAckObj = ackObj;
            this.mSendData = ackData;
            this.mAckCmd = ackCmd;
            this.mResponseCmd = ackResponseCmd;
            if (sendMaxCount > 0) {
                this.mReSendMaxCount = sendMaxCount;
            } else {
                this.mReSendMaxCount = (byte) 3;
            }
            this.mReSendingCount = (byte) 0;
            this.mReSendTimeout = System.currentTimeMillis();
        }
    }

    public static AckObserver defaultObserver() {
        if (mObj == null) {
            mObj = new AckObserver();
        }
        return mObj;
    }

    public void reset() {
        this.mAckCmdList.clear();
    }

    private AckObserver() {
    }

    public boolean addNewAckObjserver(byte ackCmd, byte ackResponseCmd, String ackObj, byte[] ackData, byte sendMaxCount) {
        AckCmd _ackCmd = new AckCmd(ackCmd, ackResponseCmd, ackObj, ackData, sendMaxCount);
        this.mAckCmdList.add(_ackCmd);
        XLog.v(this.TAG, "-+-+-:new ack observer:ackcmd=" + ((int) ackCmd));
        return true;
    }

    public void filerAckForObserver(String objName, byte reCmd) {
        for (AckCmd _ack : this.mAckCmdList) {
            if (_ack.mResponseCmd == -1 || _ack.mResponseCmd == reCmd) {
                ConnectionNotificationCenter.defaultCenter().notify(109, _ack.mResponseCmd, 0, objName);
                XLog.v(this.TAG, "-+-+-:ack ok!" + objName + " cmd:" + ((int) _ack.mResponseCmd));
                this.mAckCmdList.remove(_ack);
                XLog.v(this.TAG, "-+-+-:remove ok!");
            }
        }
    }

    public void filerAckForObserver(String objName, byte[] src, int length) {
        if (objName != null && src.length > 0) {
            filerAckForObserver(objName, src[0]);
        }
    }

    private void tickSingeAckCmd(AckCmd ackCmd) {
        if (ackCmd.mResponseCmd != -1) {
            if (ackCmd.mReSendingCount >= ackCmd.mReSendMaxCount) {
                ConnectionNotificationCenter.defaultCenter().notify(108, ackCmd.mAckCmd, 0, ackCmd.mAckObj);
                this.mAckCmdList.remove(ackCmd);
                XLog.v(this.TAG, "-+-+-:ack timeout!");
            } else if (System.currentTimeMillis() - ackCmd.mReSendTimeout > 6000) {
                Bundle bundle = new Bundle();
                bundle.putByteArray("data", ackCmd.mSendData);
                ControlNotificationCenter ctlNotifyCenter = ControlNotificationCenter.defaultCenter();
                ctlNotifyCenter.notify(162, 0, 0, ackCmd.mAckObj, bundle);
                ackCmd.mReSendingCount = (byte) (ackCmd.mReSendingCount + 1);
                ackCmd.mReSendTimeout = System.currentTimeMillis();
            }
        }
    }

    public void tickVisitACKObserver() {
        XLog.v(this.TAG, "tickVisitACKObserver");
        for (AckCmd _ack : this.mAckCmdList) {
            tickSingeAckCmd(_ack);
        }
    }

    public boolean genNewAckObjserver(String address, byte[] dataForResending, int offset, int length, byte byAckCmd) {
        this.mAddress = address;
        this.mReSendingTimeoutRecord = System.currentTimeMillis();
        this.mReSendingCount = 0;
        this.mByACKCmd = byAckCmd;
        this.mOriginalDataForReSending = null;
        this.mOriginalDataForReSending = new byte[length];
        System.arraycopy(dataForResending, offset, this.mOriginalDataForReSending, 0, length);
        this.mActiveObserverForACK = true;
        XLog.v(this.TAG, "-+-+-:new ack observer:ackcmd=" + ((int) this.mByACKCmd));
        return true;
    }

    public boolean storeLatestSendingData(String address, byte[] data, int offset, int length) {
        this.mLatestSendingData = null;
        this.mLatestSendingData = new byte[length];
        System.arraycopy(data, offset, this.mLatestSendingData, 0, length);
        return true;
    }
}
