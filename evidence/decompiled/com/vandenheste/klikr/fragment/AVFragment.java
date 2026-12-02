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
public class AVFragment extends BaseFragment {
    private boolean connected;
    private String devMac;

    @InjectView(R.id.iv_av)
    ImageView ivAv;

    @InjectView(R.id.iv_blue)
    ImageView ivBlue;

    @InjectView(R.id.iv_cable)
    ImageView ivCable;

    @InjectView(R.id.iv_cd)
    ImageView ivCd;

    @InjectView(R.id.iv_dvd)
    ImageView ivDvd;

    @InjectView(R.id.iv_micro)
    ImageView ivMicro;

    @InjectView(R.id.iv_power)
    ImageView ivPower;

    @InjectView(R.id.iv_projector)
    ImageView ivProjector;

    @InjectView(R.id.iv_return)
    ImageView ivReturn;

    @InjectView(R.id.iv_speaker)
    ImageView ivSpeaker;

    @InjectView(R.id.iv_tv)
    ImageView ivTv;

    @InjectView(R.id.iv_vcr)
    ImageView ivVcr;
    private String local_id;
    private int powerType;

    @InjectView(R.id.rl_pane)
    RelativeLayout rl_pane;
    private String title;

    @InjectView(R.id.tv_edit)
    TextView tvEdit;

    @InjectView(R.id.tv_title)
    TextView tvTitle;
    private View.OnClickListener container = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.AVFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (!TextUtils.isEmpty(AVFragment.this.devMac) && !AVFragment.this.connected) {
                EventBus.getDefault().post(new ConnectEvent(AVFragment.this.devMac));
            }
        }
    };
    public View.OnClickListener paneListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.AVFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            switch (view.getId()) {
                case R.id.iv_power /* 2131624141 */:
                    AVFragment.this.sendCmd(1, view);
                    break;
                case R.id.tv_edit /* 2131624195 */:
                    EventBus.getDefault().post(new EditRemoteEvent());
                    break;
                case R.id.iv_micro /* 2131624196 */:
                    EventBus.getDefault().post(new VoiceControlEvent());
                    break;
                case R.id.iv_tv /* 2131624214 */:
                    AVFragment.this.sendCmd(53, view);
                    break;
                case R.id.iv_blue /* 2131624215 */:
                    AVFragment.this.sendCmd(54, view);
                    break;
                case R.id.iv_cable /* 2131624216 */:
                    AVFragment.this.sendCmd(55, view);
                    break;
                case R.id.iv_cd /* 2131624217 */:
                    AVFragment.this.sendCmd(56, view);
                    break;
                case R.id.iv_dvd /* 2131624218 */:
                    AVFragment.this.sendCmd(57, view);
                    break;
                case R.id.iv_speaker /* 2131624219 */:
                    AVFragment.this.sendCmd(58, view);
                    break;
                case R.id.iv_projector /* 2131624220 */:
                    AVFragment.this.sendCmd(59, view);
                    break;
                case R.id.iv_av /* 2131624221 */:
                    AVFragment.this.sendCmd(60, view);
                    break;
                case R.id.iv_vcr /* 2131624222 */:
                    AVFragment.this.sendCmd(61, view);
                    break;
                case R.id.iv_return /* 2131624223 */:
                    EventBus.getDefault().post(new SwitchPaneEvent(AVFragment.this.local_id));
                    break;
            }
        }
    };
    private Runnable refreshPane = new Runnable() { // from class: com.vandenheste.klikr.fragment.AVFragment.3
        @Override // java.lang.Runnable
        public void run() {
            AVFragment.this.initUI();
        }
    };

    public static AVFragment newInstance(String title, String local_id, String devMac) {
        AVFragment fragment = new AVFragment();
        Bundle bundle = new Bundle();
        bundle.putString("local_id", local_id);
        bundle.putString("title", title);
        bundle.putString("devMac", devMac);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment, android.support.v4.app.Fragment
    public void onCreate(@Nullable Bundle savedInstanceState) {
        EventBus.getDefault().register(this);
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            this.title = getArguments().getString("title");
            this.local_id = getArguments().getString("local_id");
            this.connected = getArguments().getBoolean("connected", false);
            this.devMac = getArguments().getString("devMac");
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
        View view = inflater.inflate(R.layout.av_pane, container, false);
        ButterKnife.inject(this, view);
        if (this.title != null) {
            this.tvTitle.setText(this.title);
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
        this.ivReturn.setImageAlpha(100);
        this.ivTv.setImageAlpha(100);
        this.ivBlue.setImageAlpha(100);
        this.ivCable.setImageAlpha(100);
        this.ivCd.setImageAlpha(100);
        this.ivDvd.setImageAlpha(100);
        this.ivSpeaker.setImageAlpha(100);
        this.ivProjector.setImageAlpha(100);
        this.ivAv.setImageAlpha(100);
        this.ivVcr.setImageAlpha(100);
        this.ivReturn.setOnClickListener(this.paneListener);
        setAlpha(this.ivReturn, 255);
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
        this.ivTv.setOnClickListener(this.paneListener);
        this.ivBlue.setOnClickListener(this.paneListener);
        this.ivCable.setOnClickListener(this.paneListener);
        this.ivCd.setOnClickListener(this.paneListener);
        this.ivDvd.setOnClickListener(this.paneListener);
        this.ivProjector.setOnClickListener(this.paneListener);
        this.ivSpeaker.setOnClickListener(this.paneListener);
        this.ivAv.setOnClickListener(this.paneListener);
        this.ivVcr.setOnClickListener(this.paneListener);
        this.ivReturn.setOnClickListener(this.paneListener);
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

    public void clear() {
    }

    public void onEventMainThread(RemoteTestEvent event) {
        this.test = true;
    }

    public void onEventMainThread(PowerEvent event) {
        if (event.local_id.equals(this.local_id) && !this.connected) {
            this.powerType = event.powerType;
        }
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
                    case 53:
                        setAlpha(this.ivTv, alpha);
                        break;
                    case 54:
                        setAlpha(this.ivBlue, alpha);
                        break;
                    case 55:
                        setAlpha(this.ivCable, alpha);
                        break;
                    case 56:
                        setAlpha(this.ivCd, alpha);
                        break;
                    case 57:
                        setAlpha(this.ivDvd, alpha);
                        break;
                    case 58:
                        setAlpha(this.ivSpeaker, alpha);
                        break;
                    case 59:
                        setAlpha(this.ivProjector, alpha);
                        break;
                    case 60:
                        setAlpha(this.ivAv, alpha);
                        break;
                    case 61:
                        setAlpha(this.ivVcr, alpha);
                        break;
                }
            }
            setAlpha(this.ivMicro, 255);
        }
    }

    private void setAlpha(final View view, final int alpha) {
        if (view instanceof ImageView) {
            if (getActivity() != null && view != null) {
                final ImageView iv = (ImageView) view;
                getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.AVFragment.4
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
        if (getActivity() != null && view != null) {
            final float temp = (alpha * 1.0f) / 255.0f;
            getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.AVFragment.5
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
