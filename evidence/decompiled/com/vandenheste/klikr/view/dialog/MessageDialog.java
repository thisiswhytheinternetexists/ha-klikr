package com.vandenheste.klikr.view.dialog;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.PreferenceUtils;

/* JADX INFO: loaded from: classes.dex */
public class MessageDialog {
    private Context context;
    private DialogCallback dialogCallback;
    private int dialogWidth;
    private AlertDialog msgDialog;
    private TextView tv_msg;
    private TextView tv_title;

    public interface DialogCallback {
        void click();
    }

    public void setCallback(DialogCallback dialogCallback) {
        this.dialogCallback = dialogCallback;
    }

    public MessageDialog(Context context) {
        this.context = context;
        this.dialogWidth = (int) (((double) PreferenceUtils.getScreenWidth(context)) * 0.85d);
    }

    private void create() {
        if (this.msgDialog == null) {
            View view = View.inflate(this.context, R.layout.msg_dialog, null);
            this.tv_msg = (TextView) view.findViewById(R.id.tv_msg);
            this.tv_title = (TextView) view.findViewById(R.id.tv_title);
            view.findViewById(R.id.tv_confirm).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.dialog.MessageDialog.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (MessageDialog.this.msgDialog != null) {
                        if (MessageDialog.this.dialogCallback != null) {
                            MessageDialog.this.dialogCallback.click();
                        }
                        MessageDialog.this.msgDialog.dismiss();
                    }
                }
            });
            AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
            builder.setView(view);
            this.msgDialog = builder.create();
            this.msgDialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vandenheste.klikr.view.dialog.MessageDialog.2
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    if (MessageDialog.this.dialogCallback != null) {
                        MessageDialog.this.dialogCallback.click();
                    }
                }
            });
            WindowManager.LayoutParams params = this.msgDialog.getWindow().getAttributes();
            params.width = (int) (((double) PreferenceUtils.getScreenWidth(this.context)) * 0.85d);
            params.height = -2;
            this.msgDialog.getWindow().setAttributes(params);
        }
    }

    public void show(String info) {
        create();
        this.tv_msg.setText(info);
        this.msgDialog.show();
    }

    public void setCancelable(boolean flag) {
        if (this.msgDialog != null) {
            this.msgDialog.setCancelable(flag);
        }
    }

    public void show(String title, String info) {
        Activity activity = (Activity) this.context;
        if (activity != null && !activity.isFinishing()) {
            create();
            this.tv_title.setText(title);
            this.tv_msg.setText(info);
            WindowManager.LayoutParams params = this.msgDialog.getWindow().getAttributes();
            params.width = this.dialogWidth;
            params.height = -2;
            this.msgDialog.getWindow().setAttributes(params);
            this.msgDialog.show();
        }
    }

    public void close() {
        if (this.msgDialog != null && this.msgDialog.isShowing()) {
            this.msgDialog.dismiss();
        }
    }
}
