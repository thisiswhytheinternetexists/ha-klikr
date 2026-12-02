package com.vandenheste.klikr.utils.qrcode.utils;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import com.google.zxing.Result;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.qrcode.camera.CameraManager;
import com.vandenheste.klikr.utils.qrcode.decode.DecodeThread;
import com.vandenheste.klikr.view.CaptureActivity;

/* JADX INFO: loaded from: classes.dex */
public class CaptureActivityHandler extends Handler {
    private final CaptureActivity activity;
    private final CameraManager cameraManager;
    private final DecodeThread decodeThread;
    private State state;

    private enum State {
        PREVIEW,
        SUCCESS,
        DONE
    }

    public CaptureActivityHandler(CaptureActivity activity, CameraManager cameraManager, int decodeMode) {
        this.activity = activity;
        this.decodeThread = new DecodeThread(activity, decodeMode);
        this.decodeThread.start();
        this.state = State.SUCCESS;
        this.cameraManager = cameraManager;
        cameraManager.startPreview();
        restartPreviewAndDecode();
    }

    @Override // android.os.Handler
    public void handleMessage(Message message) {
        switch (message.what) {
            case R.id.decode_failed /* 2131623941 */:
                this.state = State.PREVIEW;
                this.cameraManager.requestPreviewFrame(this.decodeThread.getHandler(), R.id.decode);
                break;
            case R.id.decode_succeeded /* 2131623942 */:
                this.state = State.SUCCESS;
                Bundle bundle = message.getData();
                this.activity.handleDecode((Result) message.obj, bundle);
                break;
            case R.id.restart_preview /* 2131623960 */:
                restartPreviewAndDecode();
                break;
            case R.id.return_scan_result /* 2131623961 */:
                this.activity.setResult(-1, (Intent) message.obj);
                this.activity.finish();
                break;
        }
    }

    public void quitSynchronously() {
        this.state = State.DONE;
        this.cameraManager.stopPreview();
        Message quit = Message.obtain(this.decodeThread.getHandler(), R.id.quit);
        quit.sendToTarget();
        try {
            this.decodeThread.join(500L);
        } catch (InterruptedException e) {
        }
        removeMessages(R.id.decode_succeeded);
        removeMessages(R.id.decode_failed);
    }

    private void restartPreviewAndDecode() {
        if (this.state == State.SUCCESS) {
            this.state = State.PREVIEW;
            this.cameraManager.requestPreviewFrame(this.decodeThread.getHandler(), R.id.decode);
        }
    }
}
