package com.vandenheste.klikr.view;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public abstract class BaseActivity2 extends Activity implements View.OnClickListener {
    private View mActionView;
    private Toast toast = null;

    public abstract void initActionBar();

    public abstract void initAdatper();

    public abstract void initListener();

    public abstract void initPresenter();

    public abstract void initView();

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initPresenter();
        initView();
        initActionBar();
        initListener();
        initAdatper();
    }

    public View getActionView() {
        return this.mActionView;
    }

    protected void showToast(String msg, int length) {
        if (this.toast == null) {
            this.toast = Toast.makeText(this, msg, length);
        } else {
            this.toast.setText(msg);
        }
        this.toast.show();
    }

    public <T extends View> T find(int i) {
        return (T) getWindow().findViewById(i);
    }

    public void fullWindow() {
        hideTitle();
        getWindow().setFlags(1024, 1024);
    }

    public void hideTitle() {
        requestWindowFeature(1);
    }
}
