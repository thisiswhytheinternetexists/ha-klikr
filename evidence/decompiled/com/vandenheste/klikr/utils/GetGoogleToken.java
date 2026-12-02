package com.vandenheste.klikr.utils;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import com.etek.bluetoothlib.util.KLog;
import com.google.android.gms.auth.GoogleAuthUtil;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.plus.Plus;

/* JADX INFO: loaded from: classes.dex */
public class GetGoogleToken extends AsyncTask<Void, Void, String> {
    private Context context;
    private Handler handler;
    private SuccessLitener litener;
    private GoogleApiClient mGoogleApiClient;

    public interface SuccessLitener {
        void fail();

        void success(String str);
    }

    public GetGoogleToken(GoogleApiClient mGoogleApiClient, Handler handler) {
        this.mGoogleApiClient = mGoogleApiClient;
        this.handler = handler;
    }

    public void setLitener(SuccessLitener litener) {
        this.litener = litener;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public String doInBackground(Void... params) {
        String accountname = Plus.AccountApi.getAccountName(this.mGoogleApiClient);
        try {
            String accessToken = GoogleAuthUtil.getToken(this.context, accountname, "oauth2:https://www.googleapis.com/auth/plus.login https://www.googleapis.com/auth/userinfo.email https://www.googleapis.com/auth/plus.profile.agerange.read");
            KLog.d("accessToken = " + accessToken);
            return accessToken;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void fail() {
        this.handler.post(new Runnable() { // from class: com.vandenheste.klikr.utils.GetGoogleToken.1
            @Override // java.lang.Runnable
            public void run() {
                GetGoogleToken.this.litener.fail();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(String s) {
        super.onPostExecute(s);
    }
}
