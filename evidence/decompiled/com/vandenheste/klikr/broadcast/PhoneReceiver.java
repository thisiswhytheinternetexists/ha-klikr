package com.vandenheste.klikr.broadcast;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.Log;
import com.etek.bluetoothlib.util.KLog;
import com.facebook.internal.NativeProtocol;
import com.vandenheste.klikr.event.PauseEvent;
import com.vandenheste.klikr.utils.PreferenceUtils;
import de.greenrobot.event.EventBus;

/* JADX INFO: loaded from: classes.dex */
public class PhoneReceiver extends BroadcastReceiver {
    private static final String TAG = "PhoneReceiver";
    private static boolean incoming;
    PhoneStateListener listener = new PhoneStateListener() { // from class: com.vandenheste.klikr.broadcast.PhoneReceiver.1
        @Override // android.telephony.PhoneStateListener
        public void onCallStateChanged(int state, String incomingNumber) {
            super.onCallStateChanged(state, incomingNumber);
            switch (state) {
                case 0:
                    Log.d(PhoneReceiver.TAG, "挂断");
                    break;
                case 1:
                    Log.d(PhoneReceiver.TAG, "响铃:来电号码" + incomingNumber);
                    break;
                case 2:
                    Log.d(PhoneReceiver.TAG, "接听");
                    break;
            }
        }
    };

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        KLog.d(NativeProtocol.WEB_DIALOG_ACTION + intent.getAction());
        if (intent.getAction().equals("android.intent.action.NEW_OUTGOING_CALL")) {
            Log.d(TAG, "拨出");
        }
        Log.d(TAG, "来电");
        TelephonyManager tm = (TelephonyManager) context.getSystemService("phone");
        if (tm != null) {
            int callState = tm.getCallState();
            switch (callState) {
                case 0:
                    Log.d(TAG, "挂断");
                    off(context);
                    break;
                case 1:
                    incoming(context);
                    Log.d(TAG, "响铃:来电号码" + tm.getLine1Number());
                    break;
                case 2:
                    Log.d(TAG, "接听");
                    break;
            }
        }
    }

    private synchronized void incoming(Context context) {
        if (!incoming) {
            boolean pauseState = PreferenceUtils.getPauseState(context);
            boolean muteState = PreferenceUtils.getMuteState(context);
            if (pauseState) {
                EventBus.getDefault().post(new PauseEvent(0));
            }
            if (muteState) {
                new Thread(new Runnable() { // from class: com.vandenheste.klikr.broadcast.PhoneReceiver.2
                    @Override // java.lang.Runnable
                    public void run() {
                        SystemClock.sleep(2000L);
                        EventBus.getDefault().post(new PauseEvent(1));
                    }
                }).start();
            }
            incoming = true;
            Log.d(TAG, "come");
        }
    }

    private synchronized void off(Context context) {
        if (incoming) {
            incoming = false;
            Log.d(TAG, "off");
            boolean pauseState = PreferenceUtils.getPauseState(context);
            boolean muteState = PreferenceUtils.getMuteState(context);
            if (pauseState) {
                EventBus.getDefault().post(new PauseEvent(2));
            }
            if (muteState) {
                new Thread(new Runnable() { // from class: com.vandenheste.klikr.broadcast.PhoneReceiver.3
                    @Override // java.lang.Runnable
                    public void run() {
                        SystemClock.sleep(2000L);
                        EventBus.getDefault().post(new PauseEvent(1));
                    }
                }).start();
            }
        }
    }
}
