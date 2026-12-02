package com.vandenheste.klikr.view.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.PreferenceUtils;

/* JADX INFO: loaded from: classes.dex */
public class BatteryDialog {
    private Context context;
    private DialogCallback dialogCallback;
    private int dialogWidth;
    private AlertDialog msgDialog;
    private TextView tv_msg;

    public interface DialogCallback {
        void click();
    }

    public void setCallback(DialogCallback dialogCallback) {
        this.dialogCallback = dialogCallback;
    }

    public BatteryDialog(Context context) {
        this.context = context;
        this.dialogWidth = (int) (((double) PreferenceUtils.getScreenWidth(context)) * 0.85d);
    }

    private void create() {
        if (this.msgDialog == null) {
            View view = View.inflate(this.context, R.layout.low_battery_dialog, null);
            this.tv_msg = (TextView) view.findViewById(R.id.tv_msg);
            view.findViewById(R.id.tv_confirm).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.dialog.BatteryDialog.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (BatteryDialog.this.msgDialog != null) {
                        if (BatteryDialog.this.dialogCallback != null) {
                            BatteryDialog.this.dialogCallback.click();
                        }
                        BatteryDialog.this.msgDialog.dismiss();
                    }
                }
            });
            AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
            builder.setView(view);
            this.msgDialog = builder.create();
            this.msgDialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vandenheste.klikr.view.dialog.BatteryDialog.2
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    if (BatteryDialog.this.dialogCallback != null) {
                        BatteryDialog.this.dialogCallback.click();
                    }
                }
            });
            WindowManager.LayoutParams params = this.msgDialog.getWindow().getAttributes();
            params.width = (int) (((double) this.dialogWidth) * 0.85d);
            params.height = -2;
            this.msgDialog.getWindow().setAttributes(params);
        }
    }

    public void show(String deviceName, String roomName) {
        if (this.msgDialog == null || !this.msgDialog.isShowing()) {
            create();
            String hint = this.context.getString(R.string.lowbat_content);
            String hintReal = hint.replace("{device}", deviceName).replace("{room}", roomName);
            this.tv_msg.setText(hintReal);
            this.msgDialog.show();
        }
    }

    public void show(String info) {
        if (this.msgDialog == null || !this.msgDialog.isShowing()) {
            create();
            this.tv_msg.setText(info);
            this.msgDialog.show();
        }
    }
}
