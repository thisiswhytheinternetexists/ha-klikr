package com.vandenheste.klikr.view.dialog;

import android.app.Activity;
import android.app.Dialog;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class LoadingBar {
    private Activity context;
    private Dialog dialog;
    private boolean flag = true;
    private int width;

    public LoadingBar(Activity context) {
        this.context = context;
    }

    private void createView() {
        View view = View.inflate(this.context, R.layout.loading_dialog, null);
        this.dialog = new Dialog(this.context, R.style.trans_loading);
        this.dialog.setCancelable(this.flag);
        this.dialog.setContentView(view);
    }

    public void setCancelable(boolean flag) {
        this.flag = flag;
    }

    public void show() {
        if (this.dialog == null) {
            createView();
        }
        if (this.context != null) {
            if (!this.context.isFinishing()) {
                WindowManager.LayoutParams params = this.dialog.getWindow().getAttributes();
                params.width = -2;
                params.height = -2;
                this.dialog.getWindow().setAttributes(params);
                this.dialog.show();
            }
            Log.d("MyApp", "show");
        }
    }

    public void close() {
        if (this.dialog != null && this.dialog.isShowing()) {
            this.dialog.dismiss();
        }
    }

    public void setText(String str) {
        if (this.dialog == null) {
            createView();
        }
    }
}
