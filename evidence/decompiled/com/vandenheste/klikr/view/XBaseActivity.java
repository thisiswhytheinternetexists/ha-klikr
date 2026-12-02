package com.vandenheste.klikr.view;

import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.etek.bluetoothlib.xlib.XBaseServiceActivity;

/* JADX INFO: loaded from: classes.dex */
public abstract class XBaseActivity extends XBaseServiceActivity implements View.OnClickListener {
    private View mActionView;
    private Toast toast = null;

    public abstract void initActionBar();

    public abstract void initAdatper();

    public abstract void initListener();

    public abstract void initPresenter();

    public abstract void initView();

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initPresenter();
        this.mMessenger = createMessengerToHandleMessagesFromService();
        initView();
        initActionBar();
        initListener();
        initAdatper();
    }

    public void setActionBarLayout(int layoutId) {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayOptions(16);
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowCustomEnabled(true);
            LayoutInflater inflator = (LayoutInflater) getSystemService("layout_inflater");
            this.mActionView = inflator.inflate(layoutId, (ViewGroup) null);
            ActionBar.LayoutParams layout = new ActionBar.LayoutParams(-1, -1);
            actionBar.setCustomView(this.mActionView, layout);
        }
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
