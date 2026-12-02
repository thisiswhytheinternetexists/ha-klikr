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
import com.vandenheste.klikr.event.PowerEvent;
import com.vandenheste.klikr.event.RefreshPaneEvent;
import com.vandenheste.klikr.event.RemoteTestEvent;
import com.vandenheste.klikr.event.SwitchPaneEvent;
import com.vandenheste.klikr.event.VoiceControlEvent;
import com.vandenheste.klikr.utils.thread.PaneThreadManager;
import de.greenrobot.event.EventBus;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ProjectorFragment extends BaseFragment {
    private boolean connected;
    private String devMac;
    private String devName;

    @InjectView(R.id.iv_down)
    ImageView ivDown;

    @InjectView(R.id.iv_menu)
    ImageView ivMenu;

    @InjectView(R.id.iv_micro)
    ImageView ivMicro;

    @InjectView(R.id.iv_mute)
    ImageView ivMute;

    @InjectView(R.id.iv_num)
    ImageView ivNum;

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

    @InjectView(R.id.iv_power)
    ImageView ivPower;

    @InjectView(R.id.iv_remote_up)
    ImageView ivRemoteUp;

    @InjectView(R.id.iv_restart)
    ImageView ivRestart;

    @InjectView(R.id.iv_stop)
    ImageView ivStop;
    private String local_id;
    private int powerType;

    @InjectView(R.id.rl_pane)
    RelativeLayout rl_pane;

    @InjectView(R.id.tv_edit)
    TextView tvEdit;

    @InjectView(R.id.tv_focus)
    TextView tvFocus;

    @InjectView(R.id.tv_freeze)
    TextView tvFreeze;

    @InjectView(R.id.tv_input)
    TextView tvInput;

    @InjectView(R.id.tv_magnify)
    TextView tvMagnify;

    @InjectView(R.id.tv_title)
    TextView tvTitle;
    private View.OnClickListener container = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.ProjectorFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (!TextUtils.isEmpty(ProjectorFragment.this.devMac) && !ProjectorFragment.this.connected) {
                EventBus.getDefault().post(new ConnectEvent(ProjectorFragment.this.devMac));
            }
        }
    };
    public View.OnClickListener paneListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.ProjectorFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            switch (view.getId()) {
                case R.id.iv_power /* 2131624141 */:
                    ProjectorFragment.this.sendCmd(1);
                    EventBus.getDefault().post(new PowerEvent(ProjectorFragment.this.powerType, ProjectorFragment.this.local_id));
                    break;
                case R.id.tv_edit /* 2131624195 */:
                    EventBus.getDefault().post(new EditRemoteEvent());
                    break;
                case R.id.iv_micro /* 2131624196 */:
                    EventBus.getDefault().post(new VoiceControlEvent());
                    break;
                case R.id.iv_ok /* 2131624199 */:
                    ProjectorFragment.this.sendCmd(17, view);
                    break;
                case R.id.iv_pane_up /* 2131624200 */:
                    ProjectorFragment.this.sendCmd(13, view);
                    break;
                case R.id.iv_pane_left /* 2131624201 */:
                    ProjectorFragment.this.sendCmd(15, view);
                    break;
                case R.id.iv_pane_right /* 2131624202 */:
                    ProjectorFragment.this.sendCmd(16, view);
                    break;
                case R.id.iv_pane_down /* 2131624203 */:
                    ProjectorFragment.this.sendCmd(14, view);
                    break;
                case R.id.iv_restart /* 2131624204 */:
                    ProjectorFragment.this.sendCmd(11, view);
                    break;
                case R.id.iv_menu /* 2131624206 */:
                    ProjectorFragment.this.sendCmd(10, view);
                    break;
                case R.id.iv_play /* 2131624207 */:
                    switch (ProjectorFragment.this.playType) {
                        case 0:
                            ProjectorFragment.this.sendCmd(8, 0);
                            break;
                        case 1:
                            ProjectorFragment.this.sendCmd(51, 0);
                            break;
                        case 2:
                            ProjectorFragment.this.sendCmd(8, 1);
                            break;
                        case 3:
                            ProjectorFragment.this.sendCmd(51, 1);
                            break;
                    }
                    if (ProjectorFragment.this.playType < 1) {
                        ProjectorFragment.this.playType++;
                    } else if (ProjectorFragment.this.playType == 1) {
                        ProjectorFragment.this.playType = 0;
                    }
                    break;
                case R.id.iv_mute /* 2131624225 */:
                    ProjectorFragment.this.sendCmd(12, view);
                    break;
                case R.id.iv_num /* 2131624226 */:
                    EventBus.getDefault().post(new SwitchPaneEvent(ProjectorFragment.this.local_id));
                    break;
                case R.id.iv_stop /* 2131624231 */:
                    ProjectorFragment.this.sendCmd(9, view);
                    break;
                case R.id.iv_down /* 2131624290 */:
                    ProjectorFragment.this.sendCmd(7, view);
                    break;
                case R.id.tv_focus /* 2131624292 */:
                    ProjectorFragment.this.sendCmd(43, view);
                    break;
                case R.id.tv_magnify /* 2131624293 */:
                    ProjectorFragment.this.sendCmd(41, view);
                    break;
                case R.id.tv_input /* 2131624294 */:
                    ProjectorFragment.this.sendCmd(5, view);
                    break;
                case R.id.tv_freeze /* 2131624295 */:
                    ProjectorFragment.this.sendCmd(42, view);
                    break;
                case R.id.iv_remote_up /* 2131624296 */:
                    ProjectorFragment.this.sendCmd(6, view);
                    break;
            }
        }
    };
    private Runnable refreshPane = new Runnable() { // from class: com.vandenheste.klikr.fragment.ProjectorFragment.3
        @Override // java.lang.Runnable
        public void run() {
            ProjectorFragment.this.initUI();
        }
    };

    public static ProjectorFragment newInstance(String local_id, String devMac, String devName) {
        ProjectorFragment tvFragment = new ProjectorFragment();
        Bundle bundle = new Bundle();
        bundle.putString("local_id", local_id);
        bundle.putString("devMac", devMac);
        bundle.putString("devName", devName);
        tvFragment.setArguments(bundle);
        return tvFragment;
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
        View view = inflater.inflate(R.layout.projector_pane, container, false);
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
        this.ivRemoteUp.setImageAlpha(100);
        this.ivPlay.setImageAlpha(100);
        this.ivStop.setImageAlpha(100);
        this.ivDown.setImageAlpha(100);
        this.ivMenu.setImageAlpha(100);
        this.ivRestart.setImageAlpha(100);
        this.ivMute.setImageAlpha(100);
        this.ivNum.setImageAlpha(100);
        this.ivOk.setImageAlpha(100);
        this.ivPaneUp.setImageAlpha(100);
        this.ivPaneLeft.setImageAlpha(100);
        this.ivPaneRight.setImageAlpha(100);
        this.ivPaneDown.setImageAlpha(100);
        this.tvInput.setAlpha(0.5f);
        this.tvMagnify.setAlpha(0.5f);
        this.tvFreeze.setAlpha(0.5f);
        this.tvFocus.setAlpha(0.5f);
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
        this.tvInput.setOnClickListener(this.paneListener);
        this.tvMagnify.setOnClickListener(this.paneListener);
        this.tvFreeze.setOnClickListener(this.paneListener);
        this.ivRemoteUp.setOnClickListener(this.paneListener);
        this.tvFocus.setOnClickListener(this.paneListener);
        this.ivPlay.setOnClickListener(this.paneListener);
        this.ivStop.setOnClickListener(this.paneListener);
        this.ivDown.setOnClickListener(this.paneListener);
        this.ivMenu.setOnClickListener(this.paneListener);
        this.ivRestart.setOnClickListener(this.paneListener);
        this.ivMute.setOnClickListener(this.paneListener);
        this.ivNum.setOnClickListener(this.paneListener);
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
        EventBus.getDefault().unregister(this);
        super.onDestroyView();
        ButterKnife.reset(this);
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

    private void hide() {
        this.ivPower.setImageAlpha(100);
        this.tvEdit.setAlpha(0.4f);
        this.ivMicro.setImageAlpha(100);
        this.tvInput.setAlpha(0.4f);
        this.tvMagnify.setAlpha(0.4f);
        this.tvFreeze.setAlpha(0.4f);
        this.ivRemoteUp.setImageAlpha(100);
        this.tvFocus.setAlpha(0.4f);
        this.ivPlay.setImageAlpha(100);
        this.ivStop.setImageAlpha(100);
        this.ivDown.setImageAlpha(100);
        this.ivMenu.setImageAlpha(100);
        this.ivRestart.setImageAlpha(100);
        this.ivMute.setImageAlpha(100);
        this.ivNum.setImageAlpha(100);
        this.ivOk.setImageAlpha(100);
        this.ivPaneUp.setImageAlpha(100);
        this.ivPaneLeft.setImageAlpha(100);
        this.ivPaneRight.setImageAlpha(100);
        this.ivPaneDown.setImageAlpha(100);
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
                    case 5:
                        setAlpha(this.tvInput, alpha);
                        break;
                    case 6:
                        setAlpha(this.ivRemoteUp, alpha);
                        break;
                    case 7:
                        setAlpha(this.ivDown, alpha);
                        break;
                    case 8:
                        setAlpha(this.ivPlay, alpha);
                        break;
                    case 9:
                        setAlpha(this.ivStop, alpha);
                        break;
                    case 10:
                        setAlpha(this.ivMenu, alpha);
                        break;
                    case 11:
                        setAlpha(this.ivRestart, alpha);
                        break;
                    case 12:
                        setAlpha(this.ivMute, alpha);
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
                    case 41:
                        setAlpha(this.tvMagnify, alpha);
                        break;
                    case 42:
                        setAlpha(this.tvFreeze, alpha);
                        break;
                    case 43:
                        setAlpha(this.tvFocus, alpha);
                        break;
                }
            }
            setAlpha(this.ivMicro, 255);
            setAlpha(this.ivNum, 255);
        }
    }

    private void setAlpha(final View view, final int alpha) {
        if (view instanceof ImageView) {
            if (getActivity() != null && view != null) {
                final ImageView iv = (ImageView) view;
                getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.ProjectorFragment.4
                    @Override // java.lang.Runnable
                    public void run() {
                        if (iv.getImageAlpha() != alpha) {
                            iv.setImageAlpha(alpha);
                        }
                    }
                });
                return;
            }
            return;
        }
        final float temp = (alpha * 1.0f) / 255.0f;
        if (getActivity() != null && view != null) {
            getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.ProjectorFragment.5
                @Override // java.lang.Runnable
                public void run() {
                    if (view.getAlpha() != temp) {
                        view.setAlpha(temp);
                    }
                }
            });
        }
    }
}
