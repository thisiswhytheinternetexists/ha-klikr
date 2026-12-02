package com.vandenheste.klikr.view.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.view.dialog.MessageDialog;

/* JADX INFO: loaded from: classes.dex */
public class DialogBuilder {
    public static AlertDialog createTimeoutDialog(Context context, View.OnClickListener listener, int string) {
        View view = View.inflate(context, R.layout.common_dialog, null);
        TextView tv_confirm = (TextView) view.findViewById(R.id.tv_confirm);
        TextView tv_content = (TextView) view.findViewById(R.id.tv_content);
        tv_confirm.setOnClickListener(listener);
        tv_content.setText(string);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(view);
        AlertDialog timeOutDialog = builder.create();
        WindowManager.LayoutParams params = timeOutDialog.getWindow().getAttributes();
        params.width = (int) (((double) PreferenceUtils.getScreenWidth(context)) * 0.7d);
        params.height = -2;
        timeOutDialog.getWindow().setAttributes(params);
        return timeOutDialog;
    }

    public static AlertDialog createTimeoutDialog(Context context, View.OnClickListener listener, String str) {
        View view = View.inflate(context, R.layout.common_dialog, null);
        TextView tv_confirm = (TextView) view.findViewById(R.id.tv_confirm);
        TextView tv_content = (TextView) view.findViewById(R.id.tv_content);
        tv_confirm.setOnClickListener(listener);
        tv_content.setText(str);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(view);
        AlertDialog timeOutDialog = builder.create();
        WindowManager.LayoutParams params = timeOutDialog.getWindow().getAttributes();
        params.width = (int) (((double) PreferenceUtils.getScreenWidth(context)) * 0.7d);
        params.height = -2;
        timeOutDialog.getWindow().setAttributes(params);
        return timeOutDialog;
    }

    public static AlertDialog createNormalDialog(Context context, View.OnClickListener listener, int title, int content) {
        View view = View.inflate(context, R.layout.common_dialog2, null);
        TextView tv_confirm = (TextView) view.findViewById(R.id.tv_confirm);
        TextView tv_content = (TextView) view.findViewById(R.id.tv_content);
        TextView tv_title = (TextView) view.findViewById(R.id.tv_title);
        tv_confirm.setOnClickListener(listener);
        tv_title.setText(title);
        tv_content.setText(content);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(view);
        AlertDialog timeOutDialog = builder.create();
        WindowManager.LayoutParams params = timeOutDialog.getWindow().getAttributes();
        params.width = (int) (((double) PreferenceUtils.getScreenWidth(context)) * 0.7d);
        params.height = -2;
        timeOutDialog.getWindow().setAttributes(params);
        return timeOutDialog;
    }

    public static void showErrorDialog(Context ctx, MessageDialog.DialogCallback callback) {
        MessageDialog messageDialog = new MessageDialog(ctx);
        messageDialog.setCallback(callback);
        messageDialog.show(ctx.getString(R.string.signup_popup_error_title), ctx.getString(R.string.pin_error));
    }

    public static AlertDialog createSyncDialog(Context context, View.OnClickListener listener) {
        View view = View.inflate(context, R.layout.common_dialog3, null);
        Button btn_confirm = (Button) view.findViewById(R.id.btn_confirm);
        Button btn_cancel = (Button) view.findViewById(R.id.btn_cancel);
        btn_confirm.setOnClickListener(listener);
        btn_cancel.setOnClickListener(listener);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.width = (int) (((double) PreferenceUtils.getScreenWidth(context)) * 0.7d);
        params.height = -2;
        dialog.getWindow().setAttributes(params);
        return dialog;
    }
}
