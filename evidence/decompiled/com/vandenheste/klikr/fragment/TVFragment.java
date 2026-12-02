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
import com.parse.ParseException;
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
public class TVFragment extends BaseFragment {
    private boolean connected;

    @InjectView(R.id.cycle_pane)
    View cyclePane;
    private String devMac;
    private String devName;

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

    @InjectView(R.id.iv_restart)
    ImageView ivRestart;

    @InjectView(R.id.iv_stop)
    ImageView ivStop;

    @InjectView(R.id.iv_volumeDown)
    ImageView ivVolumeDown;

    @InjectView(R.id.iv_volumeUp)
    ImageView ivVolumeUp;

    @InjectView(R.id.iv_channel_down)
    ImageView iv_channel_down;

    @InjectView(R.id.iv_channel_up)
    ImageView iv_channel_up;
    private String local_id;
    private int powerType;

    @InjectView(R.id.rl_pane)
    RelativeLayout rl_pane;

    @InjectView(R.id.tv_edit)
    TextView tvEdit;

    @InjectView(R.id.tv_fav)
    TextView tvFav;

    @InjectView(R.id.tv_input)
    TextView tvInput;

    @InjectView(R.id.tv_title)
    TextView tvTitle;
    private View.OnClickListener container = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.TVFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (!TextUtils.isEmpty(TVFragment.this.devMac) && !TVFragment.this.connected) {
                EventBus.getDefault().post(new ConnectEvent(TVFragment.this.devMac));
            }
        }
    };
    public View.OnClickListener paneListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.TVFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            switch (view.getId()) {
                case R.id.iv_power /* 2131624141 */:
                    TVFragment.this.sendCmd(1, view);
                    EventBus.getDefault().post(new PowerEvent(TVFragment.this.powerType, TVFragment.this.local_id));
                    break;
                case R.id.tv_edit /* 2131624195 */:
                    EventBus.getDefault().post(new EditRemoteEvent());
                    break;
                case R.id.iv_micro /* 2131624196 */:
                    EventBus.getDefault().post(new VoiceControlEvent());
                    break;
                case R.id.iv_ok /* 2131624199 */:
                    TVFragment.this.sendCmd(17, view);
                    break;
                case R.id.iv_pane_up /* 2131624200 */:
                    TVFragment.this.sendCmd(13, view);
                    break;
                case R.id.iv_pane_left /* 2131624201 */:
                    TVFragment.this.sendCmd(15, view);
                    break;
                case R.id.iv_pane_right /* 2131624202 */:
                    TVFragment.this.sendCmd(16, view);
                    break;
                case R.id.iv_pane_down /* 2131624203 */:
                    TVFragment.this.sendCmd(14, view);
                    break;
                case R.id.iv_restart /* 2131624204 */:
                    TVFragment.this.sendCmd(11, view);
                    break;
                case R.id.iv_menu /* 2131624206 */:
                    TVFragment.this.sendCmd(10, view);
                    break;
                case R.id.iv_play /* 2131624207 */:
                    KLog.d("playType = " + TVFragment.this.playType);
                    switch (TVFragment.this.playType) {
                        case 0:
                            TVFragment.this.sendCmd(8, 0);
                            break;
                        case 1:
                            TVFragment.this.sendCmd(51, 0);
                            break;
                        case 2:
                            TVFragment.this.sendCmd(8, 1);
                            break;
                        case 3:
                            TVFragment.this.sendCmd(51, 1);
                            break;
                    }
                    if (TVFragment.this.playType < 1) {
                        TVFragment.this.playType++;
                    } else if (TVFragment.this.playType == 1) {
                        TVFragment.this.playType = 0;
                    }
                    break;
                case R.id.iv_volumeDown /* 2131624224 */:
                    TVFragment.this.sendCmd(2, view);
                    break;
                case R.id.iv_mute /* 2131624225 */:
                    TVFragment.this.sendCmd(12, view);
                    break;
                case R.id.iv_num /* 2131624226 */:
                    EventBus.getDefault().post(new SwitchPaneEvent(TVFragment.this.local_id));
                    break;
                case R.id.iv_volumeUp /* 2131624227 */:
                    TVFragment.this.sendCmd(3, view);
                    break;
                case R.id.iv_channel_up /* 2131624230 */:
                    TVFragment.this.sendCmd(6, view);
                    break;
                case R.id.iv_stop /* 2131624231 */:
                    TVFragment.this.sendCmd(9, view);
                    break;
                case R.id.iv_channel_down /* 2131624232 */:
                    TVFragment.this.sendCmd(7, view);
                    break;
                case R.id.tv_input /* 2131624294 */:
                    TVFragment.this.sendCmd(5, view);
                    break;
                case R.id.tv_fav /* 2131624333 */:
                    TVFragment.this.sendCmd(4, view);
                    break;
            }
        }
    };
    private Runnable refreshPane = new Runnable() { // from class: com.vandenheste.klikr.fragment.TVFragment.3
        @Override // java.lang.Runnable
        public void run() {
            TVFragment.this.initUI();
        }
    };

    public static TVFragment newInstance(String local_id, String devMac, String devName) {
        TVFragment tvFragment = new TVFragment();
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

    @Override // android.support.v4.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // android.support.v4.app.Fragment
    @Nullable
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.tv_pane, container, false);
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
        this.ivVolumeUp.setImageAlpha(100);
        this.iv_channel_up.setImageAlpha(100);
        this.ivVolumeDown.setImageAlpha(100);
        this.ivPlay.setImageAlpha(100);
        this.ivStop.setImageAlpha(100);
        this.iv_channel_down.setImageAlpha(100);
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
        this.tvFav.setAlpha(0.5f);
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment
    public void cancelPaneClickable() {
        this.rl_pane.setVisibility(0);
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
        this.ivVolumeUp.setOnClickListener(this.paneListener);
        this.tvInput.setOnClickListener(this.paneListener);
        this.tvFav.setOnClickListener(this.paneListener);
        this.iv_channel_up.setOnClickListener(this.paneListener);
        this.ivVolumeDown.setOnClickListener(this.paneListener);
        this.ivPlay.setOnClickListener(this.paneListener);
        this.ivStop.setOnClickListener(this.paneListener);
        this.iv_channel_down.setOnClickListener(this.paneListener);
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
                setInitListener(false);
                initAlpha();
            }
            this.currentConnectState = event.connectState;
        }
    }

    private void hide() {
        this.ivPower.setImageAlpha(ParseException.CACHE_MISS);
        this.tvEdit.setAlpha(0.4f);
        this.ivMicro.setImageAlpha(ParseException.CACHE_MISS);
        this.ivVolumeUp.setImageAlpha(ParseException.CACHE_MISS);
        this.tvInput.setAlpha(0.4f);
        this.tvFav.setAlpha(0.4f);
        this.iv_channel_up.setImageAlpha(ParseException.CACHE_MISS);
        this.ivVolumeDown.setImageAlpha(ParseException.CACHE_MISS);
        this.ivPlay.setImageAlpha(ParseException.CACHE_MISS);
        this.ivStop.setImageAlpha(ParseException.CACHE_MISS);
        this.iv_channel_down.setImageAlpha(ParseException.CACHE_MISS);
        this.ivMenu.setImageAlpha(ParseException.CACHE_MISS);
        this.ivRestart.setImageAlpha(ParseException.CACHE_MISS);
        this.ivMute.setImageAlpha(ParseException.CACHE_MISS);
        this.ivNum.setImageAlpha(ParseException.CACHE_MISS);
        this.ivOk.setImageAlpha(ParseException.CACHE_MISS);
        this.ivPaneUp.setImageAlpha(ParseException.CACHE_MISS);
        this.ivPaneLeft.setImageAlpha(ParseException.CACHE_MISS);
        this.ivPaneRight.setImageAlpha(ParseException.CACHE_MISS);
        this.ivPaneDown.setImageAlpha(ParseException.CACHE_MISS);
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
                int alpha = TextUtils.isEmpty(cmd) ? ParseException.CACHE_MISS : 255;
                switch (code) {
                    case 1:
                        setAlpha(this.ivPower, alpha);
                        break;
                    case 2:
                        setAlpha(this.ivVolumeDown, alpha);
                        break;
                    case 3:
                        setAlpha(this.ivVolumeUp, alpha);
                        break;
                    case 4:
                        setAlpha(this.tvFav, alpha);
                        break;
                    case 5:
                        setAlpha(this.tvInput, alpha);
                        break;
                    case 6:
                        setAlpha(this.iv_channel_up, alpha);
                        break;
                    case 7:
                        setAlpha(this.iv_channel_down, alpha);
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
                }
            }
            setAlpha(this.ivMicro, 255);
            setAlpha(this.ivNum, 255);
        }
    }

    private void setAlpha(final View view, final int alpha) {
        if (view instanceof ImageView) {
            final ImageView iv = (ImageView) view;
            if (getActivity() != null && view != null) {
                getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.TVFragment.4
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
            getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.TVFragment.5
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
