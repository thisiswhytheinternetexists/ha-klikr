package com.vandenheste.klikr.utils.qrcode.camera.open;

import android.hardware.Camera;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class OpenCameraInterface {
    private static final String TAG = OpenCameraInterface.class.getName();

    public static Camera open(int cameraId) {
        int numCameras = Camera.getNumberOfCameras();
        if (numCameras == 0) {
            Log.w(TAG, "No cameras!");
            return null;
        }
        boolean explicitRequest = cameraId >= 0;
        if (!explicitRequest) {
            int index = 0;
            while (index < numCameras) {
                Camera.CameraInfo cameraInfo = new Camera.CameraInfo();
                Camera.getCameraInfo(index, cameraInfo);
                if (cameraInfo.facing == 0) {
                    break;
                }
                index++;
            }
            cameraId = index;
        }
        if (cameraId < numCameras) {
            Log.i(TAG, "Opening camera #" + cameraId);
            return Camera.open(cameraId);
        }
        if (explicitRequest) {
            Log.w(TAG, "Requested camera does not exist: " + cameraId);
            return null;
        }
        Log.i(TAG, "No camera facing back; returning camera #0");
        return Camera.open(0);
    }

    public static Camera open() {
        return open(-1);
    }
}
