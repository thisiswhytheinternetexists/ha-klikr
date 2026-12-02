package com.vandenheste.klikr.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import butterknife.InjectView;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.ConnectEvent;
import com.vandenheste.klikr.event.EditRemoteEvent;
import com.vandenheste.klikr.event.EnablePaneEvent;
import com.vandenheste.klikr.event.RefreshPaneEvent;
import com.vandenheste.klikr.event.RemoteTestEvent;
import com.vandenheste.klikr.event.VoiceControlEvent;
import com.vandenheste.klikr.utils.thread.PaneThreadManager;
import de.greenrobot.event.EventBus;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class OtherFragment extends BaseFragment {
    private boolean connected;
    private String devMac;
    private String devName;

    @InjectView(R.id.iv_blue)
    ImageView ivBlue;

    @InjectView(R.id.iv_down)
    ImageView ivDown;

    @InjectView(R.id.iv_green)
    ImageView ivGreen;

    @InjectView(R.id.iv_micro)
    ImageView ivMicro;

    @InjectView(R.id.iv_power)
    ImageView ivPower;

    @InjectView(R.id.iv_red)
    ImageView ivRed;

    @InjectView(R.id.iv_up)
    ImageView ivUp;

    @InjectView(R.id.iv_yellow)
    ImageView ivYellow;
    private String local_id;
    private int powerType;

    @InjectView(R.id.rl_pane)
    RelativeLayout rl_pane;

    @InjectView(R.id.tv_edit)
    TextView tvEdit;

    @InjectView(R.id.tv_title)
    TextView tvTitle;
    private View.OnClickListener container = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.OtherFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (!TextUtils.isEmpty(OtherFragment.this.devMac) && !OtherFragment.this.connected) {
                EventBus.getDefault().post(new ConnectEvent(OtherFragment.this.devMac));
            }
        }
    };
    public View.OnClickListener paneListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.OtherFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_power /* 2131624141 */:
                    OtherFragment.this.sendCmd(1);
                    break;
                case R.id.tv_edit /* 2131624195 */:
                    EventBus.getDefault().post(new EditRemoteEvent());
                    break;
                case R.id.iv_micro /* 2131624196 */:
                    EventBus.getDefault().post(new VoiceControlEvent());
                    break;
                case R.id.iv_blue /* 2131624215 */:
                    OtherFragment.this.sendCmd(21);
                    break;
                case R.id.iv_red /* 2131624287 */:
                    OtherFragment.this.sendCmd(18);
                    break;
                case R.id.iv_green /* 2131624288 */:
                    OtherFragment.this.sendCmd(19);
                    break;
                case R.id.iv_yellow /* 2131624289 */:
                    OtherFragment.this.sendCmd(20);
                    break;
                case R.id.iv_down /* 2131624290 */:
                    OtherFragment.this.sendCmd(14);
                    break;
                case R.id.iv_up /* 2131624291 */:
                    OtherFragment.this.sendCmd(13);
                    break;
            }
        }
    };
    private Runnable refreshPane = new Runnable() { // from class: com.vandenheste.klikr.fragment.OtherFragment.3
        @Override // java.lang.Runnable
        public void run() {
            OtherFragment.this.initUI();
        }
    };

    public static OtherFragment createFragment(String local_id, String devMac, String devName) {
        OtherFragment otherFragment = new OtherFragment();
        Bundle bundle = new Bundle();
        bundle.putString("local_id", local_id);
        bundle.putString("devMac", devMac);
        bundle.putString("devName", devName);
        otherFragment.setArguments(bundle);
        return otherFragment;
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment, android.support.v4.app.Fragment
    public void onCreate(@Nullable Bundle savedInstanceState) {
        EventBus.getDefault().register(this);
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            this.local_id = getArguments().getString("local_id");
            this.devMac = getArguments().getString("devMac");
            this.devName = getArguments().getString("devName");
            this.myDevLocal = this.local_id;
        }
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment
    public void cancelPaneClickable() {
        this.rl_pane.setVisibility(0);
    }

    @Override // android.support.v4.app.Fragment
    @Nullable
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.other_pane, container, false);
        ButterKnife.inject(this, view);
        if (!TextUtils.isEmpty(this.devName)) {
            this.tvTitle.setText(this.devName);
        }
        initAlpha();
        return view;
    }

    @Override // android.support.v4.app.Fragment
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initView();
    }

    private void initAlpha() {
        cancelPaneClickable();
        this.ivPower.setImageAlpha(100);
        this.ivMicro.setImageAlpha(100);
        this.ivUp.setImageAlpha(100);
        this.ivDown.setImageAlpha(100);
        this.ivRed.setImageAlpha(100);
        this.ivGreen.setImageAlpha(100);
        this.ivYellow.setImageAlpha(100);
        this.ivBlue.setImageAlpha(100);
    }

    private void initView() {
        this.rl_pane.setOnClickListener(this.container);
        if (!TextUtils.isEmpty(this.devMac) && BleControl.isConnectMac(this.devMac)) {
            this.currentConnectState = 1;
            this.connected = true;
            checkListener();
            initPane();
        }
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment
    public void initListener() {
        this.ivPower.setOnClickListener(this.paneListener);
        this.tvEdit.setOnClickListener(this.paneListener);
        this.ivMicro.setOnClickListener(this.paneListener);
        this.ivUp.setOnClickListener(this.paneListener);
        this.ivDown.setOnClickListener(this.paneListener);
        this.ivRed.setOnClickListener(this.paneListener);
        this.ivGreen.setOnClickListener(this.paneListener);
        this.ivYellow.setOnClickListener(this.paneListener);
        this.ivBlue.setOnClickListener(this.paneListener);
    }

    public <T extends View> T find(int i) {
        return (T) getView().findViewById(i);
    }

    @Override // android.support.v4.app.Fragment
    public void onDestroy() {
        super.onDestroy();
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment, android.support.v4.app.Fragment
    public void onDestroyView() {
        disConnect();
        EventBus.getDefault().unregister(this);
        super.onDestroyView();
        ButterKnife.reset(this);
        KLog.d("pane6");
    }

    private void disConnect() {
        if (this.disConnect && BleControl.isConnectMac(this.devMac)) {
            BleControl.disconnecttMac(this.devMac);
        }
    }

    public void onEventMainThread(RemoteTestEvent event) {
        this.test = true;
    }

    public void onEventMainThread(EnablePaneEvent event) {
        if (event.local_id.equals(this.local_id) && !this.connected) {
            checkListener();
            initPane();
        }
    }

    public void onEventMainThread(RefreshPaneEvent event) {
        if (event.local_id.equals(this.local_id)) {
            if (!this.refreshDisconnect) {
                checkListener();
                initPane();
                return;
            }
            if (event.connectState == 1) {
                this.connected = true;
                checkListener();
                initPane();
            } else {
                this.connected = false;
                initAlpha();
            }
            this.currentConnectState = event.connectState;
        }
    }

    private void initPane() {
        this.rl_pane.setVisibility(8);
        PaneThreadManager.getInstance().start(this.refreshPane);
    }

    public void initUI() {
        List<LearningBean> list = MyDbUtils.getStudyListByDevice(getActivity(), this.local_id, this.email);
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                int code = list.get(i).key_code;
                String cmd = list.get(i).study_cmd;
                int alpha = TextUtils.isEmpty(cmd) ? 100 : 255;
                switch (code) {
                    case 1:
                        setAlpha(this.ivPower, alpha);
                        break;
                    case 13:
                        setAlpha(this.ivUp, alpha);
                        break;
                    case 14:
                        setAlpha(this.ivDown, alpha);
                        break;
                    case 18:
                        setAlpha(this.ivRed, alpha);
                        break;
                    case 19:
                        setAlpha(this.ivGreen, alpha);
                        break;
                    case 20:
                        setAlpha(this.ivYellow, alpha);
                        break;
                    case 21:
                        setAlpha(this.ivBlue, alpha);
                        break;
                }
            }
            setAlpha(this.ivMicro, 255);
        }
    }

    private void setAlpha(View view, final int alpha) {
        if ((view instanceof ImageView) && getActivity() != null && view != null) {
            final ImageView iv = (ImageView) view;
            getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.OtherFragment.4
                @Override // java.lang.Runnable
                public void run() {
                    if (iv.getImageAlpha() != alpha) {
                        iv.setImageAlpha(alpha);
                    }
                }
            });
        }
    }
}
