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
public class RokuFragment extends BaseFragment {
    private boolean connected;
    private String devMac;
    private String devName;

    @InjectView(R.id.iv_forward)
    ImageView ivForward;

    @InjectView(R.id.iv_menu)
    ImageView ivMenu;

    @InjectView(R.id.iv_micro)
    ImageView ivMicro;

    @InjectView(R.id.iv_ok)
    ImageView ivOk;

    @InjectView(R.id.iv_pane_down)
    ImageView ivPaneDown;

    @InjectView(R.id.iv_pane_left)
    ImageView ivPaneLeft;

    @InjectView(R.id.iv_pane_right)
    ImageView ivPaneRight;

    @InjectView(R.id.iv_pane_up)
    ImageView ivPaneUp;

    @InjectView(R.id.iv_play)
    ImageView ivPlay;

    @InjectView(R.id.iv_rewind)
    ImageView ivRewind;

    @InjectView(R.id.iv_rokuLeft)
    ImageView ivRokuLeft;

    @InjectView(R.id.iv_star)
    ImageView ivStar;

    @InjectView(R.id.iv_replay)
    ImageView iv_replay;
    private String local_id;
    private int powerType;

    @InjectView(R.id.rl_pane)
    RelativeLayout rl_pane;

    @InjectView(R.id.tv_edit)
    TextView tvEdit;

    @InjectView(R.id.tv_title)
    TextView tvTitle;
    private View.OnClickListener container = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.RokuFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (!TextUtils.isEmpty(RokuFragment.this.devMac) && !RokuFragment.this.connected) {
                EventBus.getDefault().post(new ConnectEvent(RokuFragment.this.devMac));
            }
        }
    };
    public View.OnClickListener paneListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.RokuFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            switch (view.getId()) {
                case R.id.tv_edit /* 2131624195 */:
                    EventBus.getDefault().post(new EditRemoteEvent());
                    break;
                case R.id.iv_micro /* 2131624196 */:
                    EventBus.getDefault().post(new VoiceControlEvent());
                    break;
                case R.id.iv_rewind /* 2131624198 */:
                    RokuFragment.this.sendCmd(36, view);
                    break;
                case R.id.iv_ok /* 2131624199 */:
                    RokuFragment.this.sendCmd(17, view);
                    break;
                case R.id.iv_pane_up /* 2131624200 */:
                    RokuFragment.this.sendCmd(13, view);
                    break;
                case R.id.iv_pane_left /* 2131624201 */:
                    RokuFragment.this.sendCmd(15, view);
                    break;
                case R.id.iv_pane_right /* 2131624202 */:
                    RokuFragment.this.sendCmd(16, view);
                    break;
                case R.id.iv_pane_down /* 2131624203 */:
                    RokuFragment.this.sendCmd(14, view);
                    break;
                case R.id.iv_menu /* 2131624206 */:
                    RokuFragment.this.sendCmd(10, view);
                    break;
                case R.id.iv_play /* 2131624207 */:
                    switch (RokuFragment.this.playType) {
                        case 0:
                            RokuFragment.this.sendCmd(8, 0);
                            break;
                        case 1:
                            RokuFragment.this.sendCmd(51, 0);
                            break;
                        case 2:
                            RokuFragment.this.sendCmd(8, 1);
                            break;
                        case 3:
                            RokuFragment.this.sendCmd(51, 1);
                            break;
                    }
                    if (RokuFragment.this.playType < 1) {
                        RokuFragment.this.playType++;
                    } else if (RokuFragment.this.playType == 1) {
                        RokuFragment.this.playType = 0;
                    }
                    break;
                case R.id.iv_forward /* 2131624208 */:
                    RokuFragment.this.sendCmd(37, view);
                    break;
                case R.id.iv_rokuLeft /* 2131624302 */:
                    RokuFragment.this.sendCmd(49, view);
                    break;
                case R.id.iv_replay /* 2131624303 */:
                    RokuFragment.this.sendCmd(50, view);
                    break;
                case R.id.iv_star /* 2131624304 */:
                    RokuFragment.this.sendCmd(39, view);
                    break;
            }
        }
    };
    private Runnable refreshPane = new Runnable() { // from class: com.vandenheste.klikr.fragment.RokuFragment.3
        @Override // java.lang.Runnable
        public void run() {
            RokuFragment.this.initUI();
        }
    };

    public static RokuFragment createFragment(String local_id, String devMac, String devName) {
        RokuFragment rokuFragment = new RokuFragment();
        Bundle bundle = new Bundle();
        bundle.putString("local_id", local_id);
        bundle.putString("devMac", devMac);
        bundle.putString("devName", devName);
        rokuFragment.setArguments(bundle);
        return rokuFragment;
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
        View view = inflater.inflate(R.layout.roku_pane, container, false);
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

    private void initView() {
        this.rl_pane.setOnClickListener(this.container);
        if (!TextUtils.isEmpty(this.devMac) && BleControl.isConnectMac(this.devMac)) {
            this.currentConnectState = 1;
            this.connected = true;
            checkListener();
            initPane();
        }
    }

    private void initAlpha() {
        cancelPaneClickable();
        this.ivMenu.setImageAlpha(100);
        this.ivMicro.setImageAlpha(100);
        this.ivRokuLeft.setImageAlpha(100);
        this.iv_replay.setImageAlpha(100);
        this.ivStar.setImageAlpha(100);
        this.ivRewind.setImageAlpha(100);
        this.ivPlay.setImageAlpha(100);
        this.ivForward.setImageAlpha(100);
        this.ivOk.setImageAlpha(100);
        this.ivPaneUp.setImageAlpha(100);
        this.ivPaneLeft.setImageAlpha(100);
        this.ivPaneRight.setImageAlpha(100);
        this.ivPaneDown.setImageAlpha(100);
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment
    public void initListener() {
        this.ivMenu.setOnClickListener(this.paneListener);
        this.tvEdit.setOnClickListener(this.paneListener);
        this.ivMicro.setOnClickListener(this.paneListener);
        this.ivRokuLeft.setOnClickListener(this.paneListener);
        this.iv_replay.setOnClickListener(this.paneListener);
        this.ivStar.setOnClickListener(this.paneListener);
        this.ivRewind.setOnClickListener(this.paneListener);
        this.ivPlay.setOnClickListener(this.paneListener);
        this.ivForward.setOnClickListener(this.paneListener);
        this.ivOk.setOnClickListener(this.paneListener);
        this.ivPaneUp.setOnClickListener(this.paneListener);
        this.ivPaneLeft.setOnClickListener(this.paneListener);
        this.ivPaneRight.setOnClickListener(this.paneListener);
        this.ivPaneDown.setOnClickListener(this.paneListener);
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
    }

    private void disConnect() {
        if (this.disConnect && BleControl.isConnectMac(this.devMac)) {
            BleControl.disconnecttMac(this.devMac);
        }
    }

    public void clear() {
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
                    case 8:
                        setAlpha(this.ivPlay, alpha);
                        break;
                    case 10:
                        setAlpha(this.ivMenu, alpha);
                        break;
                    case 13:
                        setAlpha(this.ivPaneUp, alpha);
                        break;
                    case 14:
                        setAlpha(this.ivPaneDown, alpha);
                        break;
                    case 15:
                        setAlpha(this.ivPaneLeft, alpha);
                        break;
                    case 16:
                        setAlpha(this.ivPaneRight, alpha);
                        break;
                    case 17:
                        setAlpha(this.ivOk, alpha);
                        break;
                    case 36:
                        setAlpha(this.ivRewind, alpha);
                        break;
                    case 37:
                        setAlpha(this.ivForward, alpha);
                        break;
                    case 39:
                        setAlpha(this.ivStar, alpha);
                        break;
                    case 49:
                        setAlpha(this.ivRokuLeft, alpha);
                        break;
                    case 50:
                        setAlpha(this.iv_replay, alpha);
                        break;
                }
            }
            setAlpha(this.ivMicro, 255);
        }
    }

    private void setAlpha(View view, final int alpha) {
        if ((view instanceof ImageView) && getActivity() != null && view != null) {
            final ImageView iv = (ImageView) view;
            getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.RokuFragment.4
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
